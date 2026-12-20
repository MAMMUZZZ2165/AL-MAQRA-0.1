import { useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  BellRing,
  BookOpen,
  Calendar,
  CheckCircle2,
  ExternalLink,
  Gift,
  Megaphone,
  MessageCircle,
  MessageSquare,
  Sparkles,
  Users,
  Video,
  X,
} from 'lucide-react';

export const OFFICIAL_WHATSAPP_GROUP_URL =
  'https://chat.whatsapp.com/KO6snCbqcA86GkQZMfrg4f?mode=gi_t';
export const OFFICIAL_WHATSAPP_CHANNEL_URL =
  'https://whatsapp.com/channel/0029VbCfp7UHgZWk09TcOT2l';
export const WHATSAPP_ASSISTANT_URL = 'https://wa.me/919497577616';

interface QuickTipStep {
  title: string;
  subtitle: string;
  body: string;
  badge: string;
  icon: typeof Sparkles;
}

const QUICK_ACTION_TIPS: QuickTipStep[] = [
  {
    badge: 'Tip 1 of 5 • Home Tracker',
    title: 'Log Your Daily Qur’an Recitation',
    subtitle: 'Build consistency every day',
    body: 'Tap +1 Page, +2 Pages, or +5 Verses right on the Home screen—or turn pages inside Holy Qur’an—to grow your Daily Target and 30-Juz Khatamul Qur’an progress.',
    icon: BookOpen,
  },
  {
    badge: 'Tip 2 of 5 • Easy Navigation',
    title: 'Slide Left & Right Between Pages',
    subtitle: 'Smooth WhatsApp-style swiping',
    body: 'Swipe left or right anywhere on Home, Classes, Courses, and Profile to glide smoothly between pages just like WhatsApp.',
    icon: Sparkles,
  },
  {
    badge: 'Tip 3 of 5 • Live Classes',
    title: 'Join Halaqah Groups & Google Meet',
    subtitle: 'Interactive live sessions with auto-attendance',
    body: 'Open the Classes tab to chat in your WhatsApp-style Halaqah group and join scheduled Google Meet live sessions filtered for your section.',
    icon: Video,
  },
  {
    badge: 'Tip 4 of 5 • Courses & Referrals',
    title: 'Earn ₹250 Off Your Next Fee',
    subtitle: 'Share AL MAQRA & Earn ₹250 Discount',
    body: 'Invite a friend! Once your friend completes their ₹1,000 enrollment, you earn ₹250 off your next fee.',
    icon: Gift,
  },
  {
    badge: 'Tip 5 of 5 • Profile & Alarm',
    title: 'Personal Info & Daily Reminder Alarm',
    subtitle: 'DOB calendar & custom alarm chime',
    body: 'Open Profile to set your Date of Birth with the calendar picker and schedule a custom Daily Reminder Alarm with repeat days and chime.',
    icon: Calendar,
  },
];

/**
 * 3-Option "CONNECT WITH US" WhatsApp Popup:
 * Used both right after login AND directly whenever clicking WhatsApp Assistant.
 */
export function WhatsAppCommunityPopup({
  userName,
  mode = 'post-login',
  onContinueToTips,
  onClose,
}: {
  userName?: string;
  mode?: 'post-login' | 'connect';
  onContinueToTips?: () => void;
  onClose: () => void;
}) {
  return (
    <div
      className="fixed inset-0 z-50 bg-[#010A06]/82 backdrop-blur-sm flex items-center justify-center p-4"
      role="dialog"
      aria-modal="true"
      aria-label="Connect With AL MAQRA on WhatsApp"
    >
      <div className="al-card rounded-[28px] overflow-hidden w-full max-w-[376px] md:max-w-md border border-[#E2DBC4]/55 page-slide-fade">
        {/* Header */}
        <div className="bg-[#051B12] px-4 py-4 flex items-center justify-between gap-3 border-b border-[#E2DBC4]/18">
          <div className="flex items-center gap-3 min-w-0">
            <span className="w-10 h-10 rounded-full bg-[#153D2B] border border-[#38D36E]/55 flex items-center justify-center text-[#5AE08A] shrink-0">
              <MessageCircle className="w-5 h-5" />
            </span>
            <div className="min-w-0">
              <div className="text-[10.5px] uppercase tracking-[0.14em] text-[#5AE08A] font-semibold">
                CONNECT WITH US
              </div>
              <h2 className="font-display text-[15px] font-semibold text-[#F5F2E8] truncate">
                Stay Close to the AL MAQRA Community
              </h2>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close WhatsApp popup"
            className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer shrink-0"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Body */}
        <div className="bg-[#082015]/95 p-4 md:p-5 space-y-3.5">
          {mode === 'post-login' && userName && (
            <div className="text-[11px] font-medium text-[#EFE7D0]">
              Assalamu Alaikum, {userName.split(/\s+/)[0]}!
            </div>
          )}

          <p className="text-xs text-[#C8D4CC] leading-relaxed">
            Join our Official WhatsApp Group and follow our Official WhatsApp Channel for daily
            reminders, Jumu’ah notes, and live class broadcasts, or chat directly with our WhatsApp
            Assistant.
          </p>

          {/* 3 Direct WhatsApp Options */}
          <div className="space-y-2.5">
            <a
              href={OFFICIAL_WHATSAPP_GROUP_URL}
              target="_blank"
              rel="noopener noreferrer"
              className="w-full al-btn-cream rounded-full h-12 px-4 text-xs font-semibold flex items-center justify-between gap-2 transition-colors"
            >
              <span className="inline-flex items-center gap-2.5 min-w-0">
                <Users className="w-4 h-4 shrink-0" />
                <span className="truncate">Join Official WhatsApp Group</span>
              </span>
              <ExternalLink className="w-3.5 h-3.5 shrink-0" />
            </a>

            <a
              href={OFFICIAL_WHATSAPP_CHANNEL_URL}
              target="_blank"
              rel="noopener noreferrer"
              className="w-full al-btn-outline rounded-full h-12 px-4 text-xs font-medium flex items-center justify-between gap-2 transition-colors hover:border-[#EFE7D0]/80"
            >
              <span className="inline-flex items-center gap-2.5 min-w-0">
                <Megaphone className="w-4 h-4 text-[#EFE7D0] shrink-0" />
                <span className="truncate">Follow Official WhatsApp Channel</span>
              </span>
              <ExternalLink className="w-3.5 h-3.5 text-[#EFE7D0] shrink-0" />
            </a>

            <a
              href={WHATSAPP_ASSISTANT_URL}
              target="_blank"
              rel="noopener noreferrer"
              className="w-full rounded-full h-12 px-4 bg-[#163D2B] hover:bg-[#1C4D36] border border-[#38D36E]/55 text-[#F5F2E8] text-xs font-medium flex items-center justify-between gap-2 transition-colors"
            >
              <span className="inline-flex items-center gap-2.5 min-w-0">
                <MessageSquare className="w-4 h-4 text-[#5AE08A] shrink-0" />
                <span className="truncate">WhatsApp Assistant • 9497577616</span>
              </span>
              <ExternalLink className="w-3.5 h-3.5 text-[#5AE08A] shrink-0" />
            </a>
          </div>

          {mode === 'post-login' && onContinueToTips ? (
            <button
              type="button"
              onClick={onContinueToTips}
              className="w-full al-btn-outline rounded-full h-10 text-xs font-medium inline-flex items-center justify-center gap-2 cursor-pointer mt-1"
            >
              <span>Continue to Quick Action Tips</span>
              <ArrowRight className="w-4 h-4" />
            </button>
          ) : (
            <button
              type="button"
              onClick={onClose}
              className="w-full al-btn-outline rounded-full h-10 text-xs font-medium cursor-pointer mt-1"
            >
              Close
            </button>
          )}
        </div>
      </div>
    </div>
  );
}

export function QuickActionTipsStepper({
  onClose,
  onOpenWhatsApp,
}: {
  onClose: () => void;
  onOpenWhatsApp?: () => void;
}) {
  const [stepIndex, setStepIndex] = useState(0);
  const [animDir, setAnimDir] = useState<'right' | 'left'>('right');

  const current = QUICK_ACTION_TIPS[stepIndex];
  const Icon = current.icon;
  const isFirst = stepIndex === 0;
  const isLast = stepIndex === QUICK_ACTION_TIPS.length - 1;

  const goNext = () => {
    if (isLast) {
      onClose();
      return;
    }
    setAnimDir('right');
    setStepIndex((i) => Math.min(QUICK_ACTION_TIPS.length - 1, i + 1));
  };

  const goPrev = () => {
    if (isFirst) return;
    setAnimDir('left');
    setStepIndex((i) => Math.max(0, i - 1));
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-[#010A06]/80 backdrop-blur-sm flex items-center justify-center p-4"
      role="dialog"
      aria-modal="true"
      aria-label="Quick Action Tips"
    >
      <div className="al-card rounded-[28px] overflow-hidden w-full max-w-[368px] md:max-w-md border border-[#E2DBC4]/55">
        {/* Top bar */}
        <div className="bg-[#051B12] px-4 py-3.5 flex items-center justify-between gap-2 border-b border-[#E2DBC4]/18">
          <div className="flex items-center gap-2 min-w-0">
            <Sparkles className="w-4 h-4 text-[#EFE7D0] shrink-0" />
            <h2 className="font-display text-[15px] font-semibold text-[#F5F2E8] truncate">
              Quick Action Tips
            </h2>
          </div>
          <div className="flex items-center gap-2 shrink-0">
            <span className="al-chip rounded-full px-2.5 py-0.5 font-mono-num text-[10.5px]">
              {stepIndex + 1} / {QUICK_ACTION_TIPS.length}
            </span>
            <button
              type="button"
              onClick={onClose}
              aria-label="Close tips"
              className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Single Tip Slide Card (1 to 1) */}
        <div className="bg-[#082015]/95 p-5 space-y-4">
          <div
            key={stepIndex}
            className={`al-card-inner rounded-[22px] p-4 space-y-3 ${
              animDir === 'right' ? 'page-slide-from-right' : 'page-slide-from-left'
            }`}
          >
            <div className="flex items-center justify-between gap-2">
              <span className="al-chip rounded-full px-3 py-0.5 text-[10.5px] font-medium">
                {current.badge}
              </span>
              <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                <Icon className="w-4 h-4" />
              </span>
            </div>

            <div className="space-y-1">
              <h3 className="font-display text-[16px] font-semibold text-[#F5F2E8]">
                {current.title}
              </h3>
              <div className="text-[11px] text-[#D9C293] font-medium">{current.subtitle}</div>
            </div>

            <p className="text-xs text-[#C8D4CC] leading-relaxed">{current.body}</p>
          </div>

          {/* Step Dots */}
          <div className="flex items-center justify-center gap-1.5">
            {QUICK_ACTION_TIPS.map((tip, idx) => (
              <button
                key={tip.title}
                type="button"
                aria-label={`Go to tip ${idx + 1}`}
                onClick={() => {
                  setAnimDir(idx >= stepIndex ? 'right' : 'left');
                  setStepIndex(idx);
                }}
                className={`h-2 rounded-full transition-all cursor-pointer ${
                  idx === stepIndex ? 'w-6 bg-[#EFE7D0]' : 'w-2 bg-[#E2DBC4]/30'
                }`}
              />
            ))}
          </div>

          {/* Controls */}
          <div className="grid grid-cols-2 gap-2.5">
            <button
              type="button"
              onClick={isFirst ? onClose : goPrev}
              className="al-btn-outline rounded-full h-11 text-xs font-medium inline-flex items-center justify-center gap-1.5 cursor-pointer"
            >
              {isFirst ? (
                <span>Skip</span>
              ) : (
                <>
                  <ArrowLeft className="w-3.5 h-3.5" />
                  <span>Previous</span>
                </>
              )}
            </button>

            <button
              type="button"
              onClick={goNext}
              className="al-btn-cream rounded-full h-11 text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer"
            >
              {isLast ? (
                <>
                  <CheckCircle2 className="w-4 h-4" />
                  <span>Done</span>
                </>
              ) : (
                <>
                  <span>Next Tip</span>
                  <ArrowRight className="w-3.5 h-3.5" />
                </>
              )}
            </button>
          </div>

          {onOpenWhatsApp && (
            <button
              type="button"
              onClick={onOpenWhatsApp}
              className="w-full text-center text-[11px] text-[#5AE08A] hover:underline inline-flex items-center justify-center gap-1.5 cursor-pointer pt-0.5"
            >
              <MessageCircle className="w-3.5 h-3.5" />
              <span>Open Official WhatsApp Group &amp; Channel Links</span>
            </button>
          )}
        </div>
      </div>
    </div>
  );
}

/**
 * One-time Push Notifications permission popup shown once after login.
 */
export function OneTimePushNotificationPopup({
  onEnable,
  onDismiss,
}: {
  onEnable: () => void;
  onDismiss: () => void;
}) {
  const handleAllow = () => {
    if (typeof window !== 'undefined' && 'Notification' in window) {
      void window.Notification.requestPermission().catch(() => {});
    }
    onEnable();
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-[#010A06]/82 backdrop-blur-sm flex items-center justify-center p-4"
      role="dialog"
      aria-modal="true"
      aria-label="Enable Push Notifications"
    >
      <div className="al-card rounded-[28px] overflow-hidden w-full max-w-[356px] border border-[#E2DBC4]/55 page-slide-fade">
        <div className="bg-[#051B12] px-4 py-4 flex items-center justify-between gap-2 border-b border-[#E2DBC4]/18">
          <div className="flex items-center gap-2.5">
            <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
              <BellRing className="w-4 h-4" />
            </span>
            <h2 className="font-display text-[15px] font-semibold text-[#F5F2E8]">
              Push Notifications
            </h2>
          </div>
          <button
            type="button"
            onClick={onDismiss}
            aria-label="Close push notifications prompt"
            className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="bg-[#082015]/95 p-5 text-center space-y-4">
          <div className="w-14 h-14 mx-auto rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
            <BellRing className="w-6 h-6" />
          </div>
          <div className="space-y-1.5">
            <h3 className="font-display text-base font-medium text-[#F5F2E8]">
              Never Miss a Live Class or Daily Wird
            </h3>
            <p className="text-xs text-[#B8C6BD] leading-relaxed">
              Allow AL MAQRA push notifications for live Google Meet reminders, teacher notes, and
              daily recitation alarms.
            </p>
          </div>
          <div className="grid grid-cols-2 gap-2.5">
            <button
              type="button"
              onClick={onDismiss}
              className="al-btn-outline rounded-full h-11 text-xs font-medium cursor-pointer"
            >
              Not Now
            </button>
            <button
              type="button"
              onClick={handleAllow}
              className="al-btn-cream rounded-full h-11 text-xs font-semibold cursor-pointer"
            >
              Allow Alerts
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
