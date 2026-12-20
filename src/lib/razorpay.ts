export interface RazorpayConfigInfo {
  configured: boolean;
  keyId: string | null;
  hasSecret: boolean;
  mode: 'live' | 'test' | 'preview';
  paymentLink: string | null;
}

export interface RazorpayOrderResponse {
  ok: boolean;
  mode: 'live' | 'test' | 'preview';
  keyId: string | null;
  orderId: string | null;
  amountPaise: number;
  currency: string;
  paymentLink: string | null;
  error?: string;
}

export interface RazorpayVerifiedResult {
  paymentId: string;
  orderId?: string | null;
  verificationMode: string;
}

export function normalizeRazorpayPaymentLink(raw?: string | null): string | null {
  const trimmed = (raw || '').trim();
  if (!trimmed) return null;
  try {
    const parsed = new URL(trimmed);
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

/**
 * Automatically appends the payable INR amount to a Razorpay Payment Link or razorpay.me handle.
 * - https://razorpay.me/@handle -> https://razorpay.me/@handle/{amount}
 * - https://rzp.io/... or https://pages.razorpay.com/... -> sets ?amount={amount}
 */
export function buildRazorpayPaymentUrlWithAmount(
  rawUrl: string | null | undefined,
  amountInr: number
): string | null {
  const normalized = normalizeRazorpayPaymentLink(rawUrl);
  if (!normalized) return null;
  const safeAmount = Math.max(1, Math.round(Number(amountInr) || 0));
  if (!safeAmount) return normalized;

  try {
    const parsed = new URL(normalized);
    const host = parsed.hostname.toLowerCase();
    if (host === 'razorpay.me') {
      const segments = parsed.pathname.split('/').filter(Boolean);
      const handleSegment = segments[0] || '';
      if (handleSegment) {
        parsed.pathname = `/${handleSegment}/${safeAmount}`;
        parsed.search = '';
        return parsed.toString();
      }
    }
    parsed.searchParams.set('amount', String(safeAmount));
    return parsed.toString();
  } catch {
    return normalized;
  }
}

declare global {
  interface Window {
    Razorpay?: new (options: Record<string, unknown>) => {
      open: () => void;
      on: (event: string, handler: (response: { error?: { description?: string } }) => void) => void;
    };
  }
}

let razorpayScriptPromise: Promise<boolean> | null = null;

export function loadRazorpayCheckoutScript(): Promise<boolean> {
  if (typeof window === 'undefined') return Promise.resolve(false);
  if (window.Razorpay) return Promise.resolve(true);
  if (razorpayScriptPromise) return razorpayScriptPromise;

  razorpayScriptPromise = new Promise<boolean>((resolve) => {
    const script = document.createElement('script');
    script.src = 'https://checkout.razorpay.com/v1/checkout.js';
    script.async = true;
    script.onload = () => resolve(Boolean(window.Razorpay));
    script.onerror = () => {
      razorpayScriptPromise = null;
      resolve(false);
    };
    document.body.appendChild(script);
  });

  return razorpayScriptPromise;
}

export async function fetchRazorpayConfig(): Promise<RazorpayConfigInfo> {
  try {
    const res = await fetch('/api/razorpay/config');
    if (!res.ok) throw new Error('Config unavailable');
    return (await res.json()) as RazorpayConfigInfo;
  } catch {
    return {
      configured: false,
      keyId: null,
      hasSecret: false,
      mode: 'preview',
      paymentLink: null,
    };
  }
}

export async function createRazorpayOrder(input: {
  amountInr: number;
  purpose: 'course_enrollment' | 'donation';
  courseTitle: string;
  planType?: string;
  studentName: string;
}): Promise<RazorpayOrderResponse> {
  const res = await fetch('/api/razorpay/create-order', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(input),
  });
  const data = (await res.json().catch(() => ({}))) as RazorpayOrderResponse;
  if (!res.ok) {
    throw new Error(data.error || 'Could not initialize Razorpay checkout.');
  }
  return data;
}

export async function verifyRazorpayPayment(input: {
  razorpay_payment_id: string;
  razorpay_order_id?: string | null;
  razorpay_signature?: string | null;
}): Promise<RazorpayVerifiedResult> {
  const res = await fetch('/api/razorpay/verify-payment', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(input),
  });
  const data = (await res.json().catch(() => ({}))) as {
    verified?: boolean;
    paymentId?: string;
    orderId?: string | null;
    verificationMode?: string;
    error?: string;
  };
  if (!res.ok || !data.verified || !data.paymentId) {
    throw new Error(data.error || 'Razorpay payment verification failed.');
  }
  return {
    paymentId: data.paymentId,
    orderId: data.orderId,
    verificationMode: data.verificationMode || 'verified',
  };
}

/**
 * Opens official Razorpay Checkout.js when RAZORPAY_KEY_ID is configured on the server.
 * Resolves with verified payment details or throws on cancellation/error.
 */
export async function launchOfficialRazorpayCheckout(input: {
  order: RazorpayOrderResponse;
  title: string;
  description: string;
  studentName: string;
  studentEmail?: string;
  studentPhone?: string;
}): Promise<RazorpayVerifiedResult> {
  if (!input.order.keyId) {
    throw new Error('RAZORPAY_NOT_CONFIGURED');
  }

  const loaded = await loadRazorpayCheckoutScript();
  if (!loaded || !window.Razorpay) {
    throw new Error('Unable to load Razorpay Checkout script. Check your internet connection.');
  }

  return new Promise<RazorpayVerifiedResult>((resolve, reject) => {
    const RazorpayCtor = window.Razorpay!;
    const options: Record<string, unknown> = {
      key: input.order.keyId,
      amount: input.order.amountPaise,
      currency: input.order.currency || 'INR',
      name: 'AL MAQRA Academy',
      description: input.description,
      image: `${window.location.origin}/assets/al_maqra_logo.png`,
      prefill: {
        name: input.studentName,
        email: input.studentEmail || '',
        contact: input.studentPhone || '',
      },
      notes: {
        title: input.title,
        academy: 'AL MAQRA',
      },
      theme: {
        color: '#082015',
      },
      modal: {
        ondismiss: () => {
          reject(new Error('Payment cancelled before completion.'));
        },
      },
      handler: (response: {
        razorpay_payment_id: string;
        razorpay_order_id?: string;
        razorpay_signature?: string;
      }) => {
        void verifyRazorpayPayment({
          razorpay_payment_id: response.razorpay_payment_id,
          razorpay_order_id: response.razorpay_order_id || input.order.orderId,
          razorpay_signature: response.razorpay_signature,
        })
          .then(resolve)
          .catch(reject);
      },
    };

    if (input.order.orderId) {
      options.order_id = input.order.orderId;
    }

    const rzp = new RazorpayCtor(options);
    rzp.on('payment.failed', (failure) => {
      reject(new Error(failure?.error?.description || 'Razorpay payment failed. Please try again.'));
    });
    rzp.open();
  });
}
