import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import express from 'express';

const PORT = Number(process.env.PORT || 3000);
const HOST = '0.0.0.0';
const IS_PROD = process.env.NODE_ENV === 'production';

function getRazorpayKeyId(): string | null {
  const raw = (process.env.RAZORPAY_KEY_ID || '').trim();
  if (/^rzp_(live|test)_[A-Za-z0-9]{8,}$/.test(raw)) {
    return raw;
  }
  return null;
}

function getRazorpayKeySecret(): string | null {
  const raw = (process.env.RAZORPAY_KEY_SECRET || '').trim();
  return raw.length >= 8 ? raw : null;
}

function getRazorpayPaymentLink(): string | null {
  const raw = (process.env.RAZORPAY_PAYMENT_LINK || '').trim();
  if (!raw) return null;
  try {
    const parsed = new URL(raw);
    const host = parsed.hostname.toLowerCase();
    const isAllowedHost =
      host === 'rzp.io' ||
      host.endsWith('.rzp.io') ||
      host === 'pages.razorpay.com' ||
      host === 'razorpay.me';
    if (parsed.protocol === 'https:' && isAllowedHost) {
      return parsed.toString();
    }
  } catch {
    return null;
  }
  return null;
}

function getRazorpayMode(keyId: string | null): 'live' | 'test' | 'preview' {
  if (!keyId) return 'preview';
  return keyId.startsWith('rzp_live_') ? 'live' : 'test';
}

function getTwaSha256Fingerprints(): string[] {
  const raw = (process.env.TWA_SHA256_FINGERPRINTS || '').trim();
  if (!raw) return [];
  return raw
    .split(',')
    .map((fp) => fp.trim().toUpperCase())
    .filter((fp) => /^([0-9A-F]{2}:){31}[0-9A-F]{2}$/.test(fp));
}

async function createServer() {
  const app = express();
  app.disable('x-powered-by');
  app.use(express.json({ limit: '64kb' }));

  // 0. Digital Asset Links for Android TWA (must return application/json, never SPA HTML)
  app.get('/.well-known/assetlinks.json', (_req, res) => {
    const envFingerprints = getTwaSha256Fingerprints();
    const packageName = (process.env.TWA_PACKAGE_NAME || 'com.almaqra').trim() || 'com.almaqra';
    if (envFingerprints.length > 0) {
      res.setHeader('Cache-Control', 'public, max-age=300');
      res.setHeader('Access-Control-Allow-Origin', '*');
      res.type('application/json').json([
        {
          relation: ['delegate_permission/common.handle_all_urls'],
          target: {
            namespace: 'android_app',
            package_name: packageName,
            sha256_cert_fingerprints: envFingerprints,
          },
        },
      ]);
      return;
    }

    const candidates = [
      path.resolve(process.cwd(), 'dist', '.well-known', 'assetlinks.json'),
      path.resolve(process.cwd(), 'public', '.well-known', 'assetlinks.json'),
    ];
    for (const filePath of candidates) {
      if (fs.existsSync(filePath)) {
        res.setHeader('Cache-Control', 'public, max-age=300');
        res.setHeader('Access-Control-Allow-Origin', '*');
        res.type('application/json').send(fs.readFileSync(filePath, 'utf8'));
        return;
      }
    }

    res.status(404).type('application/json').json({ error: 'assetlinks.json not found' });
  });

  // 1. Razorpay Public Status & Publishable Config (never exposes secret)
  app.get('/api/razorpay/config', (_req, res) => {
    const keyId = getRazorpayKeyId();
    const hasSecret = Boolean(getRazorpayKeySecret());
    const paymentLink = getRazorpayPaymentLink();
    const mode = getRazorpayMode(keyId);
    res.json({
      configured: Boolean(keyId),
      keyId,
      hasSecret,
      mode,
      paymentLink,
    });
  });

  // 2. Create Razorpay Order (server-side with Basic Auth when keys are configured)
  app.post('/api/razorpay/create-order', async (req, res) => {
    try {
      const body = (req.body ?? {}) as Record<string, unknown>;
      const rawAmount = Number(body.amountInr);
      if (!Number.isFinite(rawAmount) || rawAmount < 10 || rawAmount > 500000) {
        res.status(400).json({ error: 'Amount must be between ₹10 and ₹500,000.' });
        return;
      }

      const amountInr = Math.round(rawAmount);
      const amountPaise = amountInr * 100;
      const purpose =
        body.purpose === 'donation' ? 'donation' : 'course_enrollment';
      const courseTitle =
        typeof body.courseTitle === 'string' ? body.courseTitle.trim().slice(0, 100) : 'AL MAQRA';
      const planType =
        typeof body.planType === 'string' ? body.planType.trim().slice(0, 40) : 'Group';
      const studentName =
        typeof body.studentName === 'string' ? body.studentName.trim().slice(0, 80) : 'Student';

      const keyId = getRazorpayKeyId();
      const keySecret = getRazorpayKeySecret();
      const paymentLink = getRazorpayPaymentLink();
      const mode = getRazorpayMode(keyId);

      // Full live/test server-side Razorpay Order creation
      if (keyId && keySecret) {
        const receipt = `mq_${Date.now().toString(36)}_${crypto.randomBytes(3).toString('hex')}`;
        const authHeader = Buffer.from(`${keyId}:${keySecret}`).toString('base64');

        const rzpResponse = await fetch('https://api.razorpay.com/v1/orders', {
          method: 'POST',
          headers: {
            Authorization: `Basic ${authHeader}`,
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            amount: amountPaise,
            currency: 'INR',
            receipt,
            notes: {
              purpose,
              courseTitle,
              planType,
              studentName,
              academy: 'AL MAQRA',
            },
          }),
        });

        const rzpJson = (await rzpResponse.json().catch(() => ({}))) as {
          id?: string;
          amount?: number;
          currency?: string;
          error?: { description?: string };
        };

        if (!rzpResponse.ok || !rzpJson.id) {
          res.status(502).json({
            error:
              rzpJson.error?.description ||
              'Unable to create Razorpay order. Verify RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET.',
          });
          return;
        }

        res.json({
          ok: true,
          mode,
          keyId,
          orderId: rzpJson.id,
          amountPaise: rzpJson.amount ?? amountPaise,
          currency: rzpJson.currency ?? 'INR',
          paymentLink,
        });
        return;
      }

      // Publishable key only (opens real Razorpay Checkout.js without server order ID)
      if (keyId) {
        res.json({
          ok: true,
          mode,
          keyId,
          orderId: null,
          amountPaise,
          currency: 'INR',
          paymentLink,
        });
        return;
      }

      // Preview / Sandbox mode when env secrets have not been configured yet
      res.json({
        ok: true,
        mode: 'preview',
        keyId: null,
        orderId: `order_preview_${crypto.randomBytes(6).toString('hex')}`,
        amountPaise,
        currency: 'INR',
        paymentLink,
      });
    } catch {
      res.status(500).json({ error: 'Failed to initialize Razorpay checkout.' });
    }
  });

  // 3. Verify Razorpay Payment Signature (HMAC-SHA256) or Live Razorpay Payment Lookup
  app.post('/api/razorpay/verify-payment', async (req, res) => {
    try {
      const body = (req.body ?? {}) as Record<string, unknown>;
      const paymentId =
        typeof body.razorpay_payment_id === 'string' ? body.razorpay_payment_id.trim() : '';
      const orderId =
        typeof body.razorpay_order_id === 'string' ? body.razorpay_order_id.trim() : '';
      const signature =
        typeof body.razorpay_signature === 'string' ? body.razorpay_signature.trim() : '';

      if (!/^pay_[A-Za-z0-9]{6,40}$/.test(paymentId)) {
        res.status(400).json({
          verified: false,
          error: 'Invalid Razorpay Payment ID format. It must start with pay_.',
        });
        return;
      }

      const keyId = getRazorpayKeyId();
      const keySecret = getRazorpayKeySecret();

      if (keySecret) {
        if (orderId.startsWith('order_preview_')) {
          res.status(400).json({
            verified: false,
            error: 'Preview order IDs are not accepted when live/test Razorpay credentials are active.',
          });
          return;
        }

        // Case A: Standard Razorpay Checkout.js order signature verification
        if (orderId) {
          if (!signature) {
            res.status(400).json({
              verified: false,
              error: 'Missing Razorpay payment signature.',
            });
            return;
          }

          const expected = crypto
            .createHmac('sha256', keySecret)
            .update(`${orderId}|${paymentId}`)
            .digest('hex');

          const sigBuf = Buffer.from(signature, 'utf8');
          const expBuf = Buffer.from(expected, 'utf8');
          const matches =
            sigBuf.length === expBuf.length && crypto.timingSafeEqual(sigBuf, expBuf);

          if (!matches) {
            res.status(400).json({
              verified: false,
              error: 'Razorpay payment signature verification failed.',
            });
            return;
          }

          res.json({
            verified: true,
            verificationMode: 'hmac_sha256',
            paymentId,
            orderId,
          });
          return;
        }

        // Case B: Manual Razorpay Payment ID lookup (e.g. paid via Payment Link)
        if (!keyId) {
          res.status(400).json({
            verified: false,
            error: 'Order signature is required to verify this Razorpay payment.',
          });
          return;
        }

        const authHeader = Buffer.from(`${keyId}:${keySecret}`).toString('base64');
        const lookupRes = await fetch(
          `https://api.razorpay.com/v1/payments/${encodeURIComponent(paymentId)}`,
          {
            method: 'GET',
            headers: { Authorization: `Basic ${authHeader}` },
          }
        );
        const lookupJson = (await lookupRes.json().catch(() => ({}))) as {
          id?: string;
          status?: string;
          order_id?: string | null;
        };

        if (
          !lookupRes.ok ||
          lookupJson.id !== paymentId ||
          (lookupJson.status !== 'captured' && lookupJson.status !== 'authorized')
        ) {
          res.status(400).json({
            verified: false,
            error: 'Payment ID could not be verified as captured/authorized in Razorpay.',
          });
          return;
        }

        res.json({
          verified: true,
          verificationMode: 'razorpay_api_lookup',
          paymentId,
          orderId: lookupJson.order_id ?? null,
        });
        return;
      }

      // Preview / Sandbox mode (when RAZORPAY_KEY_SECRET is not configured yet)
      res.json({
        verified: true,
        verificationMode: orderId.startsWith('order_preview_') ? 'preview_checkout' : 'payment_id',
        paymentId,
        orderId: orderId || null,
      });
    } catch {
      res.status(500).json({
        verified: false,
        error: 'Unable to verify Razorpay payment right now.',
      });
    }
  });

  // Mount Vite middleware in dev or serve built static files in prod
  if (!IS_PROD) {
    // Serve a zero-WebSocket /@vite/client shim so HMR WebSocket errors never occur in iframe preview
    app.get('/@vite/client', (_req, res) => {
      res.type('application/javascript').send(`
const sheetsMap = new Map();
export function updateStyle(id, content) {
  let style = sheetsMap.get(id);
  if (!style) {
    style = document.createElement('style');
    style.setAttribute('type', 'text/css');
    style.setAttribute('data-vite-dev-id', id);
    style.textContent = content;
    document.head.appendChild(style);
    sheetsMap.set(id, style);
  } else {
    style.textContent = content;
  }
}
export function removeStyle(id) {
  const style = sheetsMap.get(id);
  if (style) {
    document.head.removeChild(style);
    sheetsMap.delete(id);
  }
}
export function createHotContext() {
  return {
    data: {},
    accept() {},
    acceptExports() {},
    dispose() {},
    prune() {},
    decline() {},
    invalidate() {},
    on() {},
    off() {},
    send() {},
  };
}
export function injectQuery(url) {
  return url;
}
export class ErrorOverlay extends HTMLElement {}
`);
    });

    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: {
        middlewareMode: true,
        hmr: false,
        ws: false,
      },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distDir = path.resolve(process.cwd(), 'dist');
    app.use(express.static(distDir, { dotfiles: 'allow' }));
    app.use((req, res) => {
      if (req.path.startsWith('/api/')) {
        res.status(404).json({ error: 'API route not found.' });
        return;
      }
      if (req.method !== 'GET') {
        res.status(405).end();
        return;
      }
      const indexFile = path.join(distDir, 'index.html');
      if (fs.existsSync(indexFile)) {
        res.sendFile(indexFile);
      } else {
        res.status(404).send('Build artifacts not found.');
      }
    });
  }

  app.listen(PORT, HOST, () => {
    console.log(`AL MAQRA server listening on http://${HOST}:${PORT}`);
  });
}

void createServer();
