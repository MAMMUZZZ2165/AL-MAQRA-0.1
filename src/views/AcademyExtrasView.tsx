import React, { useEffect, useState } from 'react';
import {
  ArrowLeft,
  CheckCircle2,
  ExternalLink,
  Folder,
  HandHeart,
  MessageSquare,
  MessageSquareText,
} from 'lucide-react';
import { STUDY_PLANS } from '../data/catalog';
import { OutlinedInput } from '../components/OutlinedField';
import {
  buildRazorpayPaymentUrlWithAmount,
  fetchRazorpayConfig,
  normalizeRazorpayPaymentLink,
  verifyRazorpayPayment,
} from '../lib/razorpay';

export function DonationsView({
  totalDonated,
  razorpayPaymentLink,
  onDonate,
  onBack,
}: {
  totalDonated: number;
  razorpayPaymentLink?: string;
  onDonate: (amount: number, razorpayPaymentId?: string) => void;
  onBack?: () => void;
}) {
  const [amountText, setAmountText] = useState('500');
  const [paymentIdDraft, setPaymentIdDraft] = useState('');
  const [serverPaymentLink, setServerPaymentLink] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [lastPaymentId, setLastPaymentId] = useState<string | null>(null);
  const [errorText, setErrorText] = useState<string | null>(null);

  useEffect(() => {
    void fetchRazorpayConfig().then((cfg) => {
      setServerPaymentLink(cfg.paymentLink);
    });
  }, []);

  const numericAmount = Math.max(10, Math.round(Number(amountText) || 500));
  const resolvedPaymentLink =
    normalizeRazorpayPaymentLink(razorpayPaymentLink) ||
    normalizeRazorpayPaymentLink(serverPaymentLink);

  const handleVerifyDonationId = async () => {
    setBusy(true);
    setErrorText(null);
    try {
      const verified = await verifyRazorpayPayment({
        razorpay_payment_id: paymentIdDraft.trim(),
      });
      onDonate(numericAmount, verified.paymentId);
      setLastPaymentId(verified.paymentId);
      setPaymentIdDraft('');
      window.setTimeout(() => setLastPaymentId(null), 5000);
    } catch (err) {
      setErrorText(
        err instanceof Error
          ? err.message
          : 'Enter a valid Razorpay Payment ID starting with pay_.'
      );
    } finally {
      setBusy(false);
    }
  };

  const whatsappText = encodeURIComponent(
    `Assalamu Alaikum AL MAQRA! I would like to confirm my Sadaqah Jariyah contribution of ₹${numericAmount}${lastPaymentId ? ` (Payment ID: ${lastPaymentId})` : ''} to support Qur'an education.`
  );

  return (
    <div className="space-y-4 md:max-w-xl md:mx-auto">
      {/* Header Row with Back Arrow */}
      <div className="flex items-center gap-3">
        {onBack && (
          <button
            type="button"
            onClick={onBack}
            aria-label="Back"
            className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer shrink-0"
          >
            <ArrowLeft className="w-4 h-4" />
          </button>
        )}
        <h2 className="font-display text-[17px] font-medium text-[#F5F2E8]">
          Donations • Sadaqah Jariyah
        </h2>
      </div>

      {/* Support Qur'an Education Card */}
      <section className="al-card rounded-[24px] p-4 md:p-5 space-y-2.5">
        <div className="flex items-center gap-2.5">
          <HandHeart className="w-5 h-5 text-[#EFE7D0] shrink-0" />
          <h3 className="font-display text-[16px] font-medium text-[#F5F2E8]">
            Support Qur&apos;an Education
          </h3>
        </div>
        <p className="text-xs text-[#C8D4CC] leading-relaxed">
          Sponsor deserving students who cannot afford monthly Qur&apos;an &amp; Tajweed classes.
          Every letter recited becomes ongoing charity (Sadaqah Jariyah).
        </p>
        {totalDonated > 0 && (
          <div className="al-chip rounded-full px-3 py-1 text-[11px] inline-block font-mono-num">
            Total Sadaqah Recorded: ₹{totalDonated.toLocaleString()}
          </div>
        )}
      </section>

      {/* Donate Securely via Razorpay Payment Link Card */}
      <section className="al-card rounded-[24px] p-4 md:p-5 space-y-4">
        <div className="text-[13.5px] font-medium text-[#F5F2E8]">
          Donate via Razorpay Payment Link
        </div>

        <div className="grid grid-cols-4 gap-2">
          {[250, 500, 1000, 2500].map((amt) => {
            const active = numericAmount === amt;
            return (
              <button
                key={amt}
                type="button"
                onClick={() => setAmountText(String(amt))}
                className={`h-10 rounded-[14px] font-mono-num text-xs font-semibold cursor-pointer transition-colors ${
                  active ? 'al-btn-cream' : 'al-btn-outline'
                }`}
              >
                ₹{amt}
              </button>
            );
          })}
        </div>

        <OutlinedInput
          label="Contribution Amount (INR)"
          type="number"
          min={10}
          value={amountText}
          onChange={(e) => setAmountText(e.target.value)}
          className="font-mono-num"
        />

        {errorText && (
          <div className="rounded-[14px] border border-[#F07D7D]/45 bg-[#2A1111]/60 px-3.5 py-2 text-[11.5px] text-[#F5B7B1]">
            {errorText}
          </div>
        )}

        {lastPaymentId && (
          <div className="rounded-[14px] border border-[#38D36E]/45 bg-[#09271A]/75 px-3.5 py-2 text-[11.5px] text-[#5AE08A]">
            JazakAllahu Khayran! Recorded verified contribution ({lastPaymentId}) ✓
          </div>
        )}

        <div className="space-y-2.5 pt-0.5">
          {resolvedPaymentLink ? (
            <a
              href={
                buildRazorpayPaymentUrlWithAmount(resolvedPaymentLink, numericAmount) ||
                resolvedPaymentLink
              }
              target="_blank"
              rel="noopener noreferrer"
              className="w-full al-btn-cream rounded-[16px] h-12 text-[13px] font-semibold inline-flex items-center justify-center gap-2"
            >
              <ExternalLink className="w-4 h-4" />
              <span>Open Razorpay Payment Link (₹{numericAmount})</span>
            </a>
          ) : (
            <button
              type="button"
              onClick={() =>
                setErrorText(
                  'Admin: Add your Razorpay Payment Link (https://rzp.io/... or https://pages.razorpay.com/...) in Admin Dashboard → Settings.'
                )
              }
              className="w-full al-btn-cream rounded-[16px] h-12 text-[13px] font-semibold inline-flex items-center justify-center gap-2 cursor-pointer"
            >
              <ExternalLink className="w-4 h-4" />
              <span>Open Razorpay Payment Link (₹{numericAmount})</span>
            </button>
          )}

          <div className="flex items-center gap-2">
            <OutlinedInput
              type="text"
              value={paymentIdDraft}
              onChange={(e) => {
                setPaymentIdDraft(e.target.value);
                setErrorText(null);
              }}
              placeholder="After paying, enter Payment ID (pay_...)"
              containerClassName="flex-1"
              className="font-mono-num"
            />
            <button
              type="button"
              disabled={busy}
              onClick={() => void handleVerifyDonationId()}
              className="al-btn-outline rounded-[14px] px-3.5 h-12 text-xs font-medium shrink-0 cursor-pointer"
            >
              Verify ID
            </button>
          </div>

          <a
            href={`https://wa.me/919497577616?text=${whatsappText}`}
            target="_blank"
            rel="noopener noreferrer"
            className="w-full al-btn-outline rounded-[16px] h-12 text-[13px] font-medium flex items-center justify-center gap-2"
          >
            <MessageSquare className="w-4 h-4 text-[#EFE7D0]" />
            <span>Confirm Sadaqah on WhatsApp</span>
          </a>
        </div>
      </section>
    </div>
  );
}

export function StudyPlansView({
  activePlanId,
  onSelectPlan,
}: {
  activePlanId: string | null;
  onSelectPlan: (planId: string, targetDays: number) => void;
}) {
  return (
    <div className="space-y-3.5">
      <div className="al-card rounded-[24px] p-4 flex items-center gap-3">
        <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
          <Folder className="w-4 h-4" />
        </span>
        <div>
          <h2 className="font-display text-base font-medium text-[#F5F2E8]">Qur’an Study Plans</h2>
          <p className="text-[11px] text-[#A9B8AF]">
            Sync a Khatm or Juz ‘Amma Hifz target with your Home tracker.
          </p>
        </div>
      </div>

      <div className="space-y-3.5 md:space-y-0 md:grid md:grid-cols-2 lg:grid-cols-3 md:gap-4">
        {STUDY_PLANS.map((plan) => {
          const active = plan.id === activePlanId;
          return (
            <div key={plan.id} className="al-card rounded-[24px] p-4 space-y-2.5">
              <div className="flex items-center justify-between gap-2">
                <h3 className="font-display text-sm font-medium text-[#F5F2E8]">{plan.title}</h3>
                <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px]">{plan.pace}</span>
              </div>
              <p className="text-xs text-[#B8C6BD]">{plan.focus}</p>
              <button
                type="button"
                onClick={() => onSelectPlan(plan.id, plan.targetDays)}
                className={`w-full rounded-full h-10 text-xs font-semibold cursor-pointer ${
                  active ? 'al-btn-outline' : 'al-btn-cream'
                }`}
              >
                {active ? 'Active Plan ✓' : 'Activate Plan'}
              </button>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export function FeedbackView({
  isSignedIn,
  onSubmitFeedback,
  onSignIn,
}: {
  isSignedIn: boolean;
  onSubmitFeedback: (message: string) => Promise<void>;
  onSignIn: () => void;
}) {
  const [message, setMessage] = useState('');
  const [submitted, setSubmitted] = useState(false);
  const [saving, setSaving] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!message.trim()) return;
    setSaving(true);
    try {
      await onSubmitFeedback(message);
      setSubmitted(true);
      setMessage('');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="al-card rounded-[26px] p-5 md:p-6 md:max-w-2xl space-y-3.5">
      <div className="flex items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
            <MessageSquareText className="w-4 h-4" />
          </span>
          <div>
            <h2 className="font-display text-base font-medium text-[#F5F2E8]">Academy Feedback</h2>
            <p className="text-[11px] text-[#A9B8AF]">Share suggestions with AL MAQRA teachers.</p>
          </div>
        </div>
        {!isSignedIn && (
          <button
            type="button"
            onClick={onSignIn}
            className="al-btn-outline rounded-full px-3 py-1 text-[11px] cursor-pointer shrink-0"
          >
            Sign in to save
          </button>
        )}
      </div>

      {submitted ? (
        <div className="al-card-inner rounded-2xl p-4 text-center space-y-2">
          <CheckCircle2 className="w-7 h-7 text-[#38D36E] mx-auto" />
          <div className="text-xs font-medium text-[#F5F2E8]">
            JazakAllahu Khayran! Feedback submitted.
          </div>
        </div>
      ) : (
        <form onSubmit={(e) => void handleSubmit(e)} className="space-y-3">
          <textarea
            rows={4}
            maxLength={2000}
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            placeholder="Write your feedback..."
            className="w-full bg-[#04160F] border border-[#E2DBC4]/35 rounded-2xl p-3.5 text-xs text-[#F5F2E8] placeholder:text-[#9CB0A4] focus:outline-none"
          />
          <button
            type="submit"
            disabled={saving}
            className="w-full md:w-auto md:px-6 al-btn-cream rounded-full h-11 text-xs cursor-pointer"
          >
            {saving ? 'Submitting...' : 'Submit Feedback'}
          </button>
        </form>
      )}
    </div>
  );
}
