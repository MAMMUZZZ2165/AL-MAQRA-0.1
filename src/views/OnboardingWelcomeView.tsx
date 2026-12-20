import { useEffect, useState } from 'react';
import {
  BookOpen,
  Globe,
  GraduationCap,
  Headphones,
  ShieldCheck,
  Sparkles,
  Users,
  Video,
} from 'lucide-react';
import { ONBOARDING_SLIDES, OnboardingSlide } from '../data/catalog';

interface OnboardingWelcomeViewProps {
  authBusy?: boolean;
  authError?: string | null;
  onGoogleSignIn?: () => Promise<void>;
  onContinue: () => void;
}

function SlideIcon({ iconKey }: { iconKey: OnboardingSlide['iconKey'] }) {
  switch (iconKey) {
    case 'mission':
      return <BookOpen className="w-6 h-6" />;
    case 'vision':
      return <Globe className="w-6 h-6" />;
    case 'live':
      return <Video className="w-6 h-6" />;
    case 'audio':
      return <Headphones className="w-6 h-6" />;
    case 'ai':
      return <Sparkles className="w-6 h-6" />;
    case 'tracks':
      return <GraduationCap className="w-6 h-6" />;
  }
}

export function OnboardingWelcomeView({
  authBusy = false,
  authError = null,
  onGoogleSignIn,
  onContinue,
}: OnboardingWelcomeViewProps) {
  const [slideIndex, setSlideIndex] = useState(0);

  useEffect(() => {
    const id = window.setInterval(() => {
      setSlideIndex((prev) => (prev + 1) % ONBOARDING_SLIDES.length);
    }, 5200);
    return () => window.clearInterval(id);
  }, []);

  const current = ONBOARDING_SLIDES[slideIndex];

  return (
    <div className="min-h-screen relative flex flex-col items-center justify-between px-5 py-10 max-w-lg mx-auto">
      {/* Top Centered Emblem matching Screenshots 215502–215515 */}
      <div className="text-center space-y-2 pt-2">
        <div className="w-24 h-24 mx-auto rounded-full p-1.5 bg-[#EFE7D0] shadow-xl flex items-center justify-center">
          <img
            src="/assets/al_maqra_logo.png"
            alt="AL MAQRA"
            className="w-full h-full object-cover rounded-full"
            referrerPolicy="no-referrer"
          />
        </div>
        <div className="font-arabic text-3xl text-[#F5F2E8] pt-1" dir="rtl">
          المَقرأ
        </div>
        <div className="font-display text-lg tracking-[0.26em] text-[#F5F2E8]">AL MAQRA</div>
        <div className="text-xs text-[#C8D4CC]">Learn. Recite. Reflect.</div>
      </div>

      {/* Middle Discover AL MAQRA Carousel Card */}
      <div className="w-full space-y-4 my-8">
        <div className="flex items-center justify-between px-1">
          <span className="font-display text-base font-medium text-[#F5F2E8]">
            Discover AL MAQRA
          </span>
          <span className="al-chip rounded-full px-3.5 py-1 text-xs font-mono-num">
            {slideIndex + 1} / {ONBOARDING_SLIDES.length}
          </span>
        </div>

        <div
          onClick={() => setSlideIndex((prev) => (prev + 1) % ONBOARDING_SLIDES.length)}
          role="button"
          tabIndex={0}
          onKeyDown={(e) => {
            if (e.key === 'Enter' || e.key === ' ') {
              e.preventDefault();
              setSlideIndex((prev) => (prev + 1) % ONBOARDING_SLIDES.length);
            }
          }}
          className="al-card rounded-[30px] p-7 text-center space-y-4 min-h-[270px] flex flex-col items-center justify-center cursor-pointer"
        >
          <span className="w-16 h-16 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
            <SlideIcon iconKey={current.iconKey} />
          </span>

          <span className="rounded-full bg-[#EFE7D0] text-[#082015] px-4 py-1 text-[11px] font-semibold tracking-[0.08em]">
            {current.badge}
          </span>

          <h2 className="font-display text-xl font-medium text-[#F5F2E8]">{current.title}</h2>

          <p className="text-sm text-[#C8D4CC] leading-relaxed max-w-sm">
            {current.description}
          </p>
        </div>

        {/* 6 Slide Indicator Dots */}
        <div className="flex items-center justify-center gap-2 pt-1">
          {ONBOARDING_SLIDES.map((s, idx) => (
            <button
              key={s.badge}
              type="button"
              aria-label={`Slide ${idx + 1}: ${s.title}`}
              onClick={() => setSlideIndex(idx)}
              className={`h-2 rounded-full transition-all cursor-pointer ${
                idx === slideIndex ? 'w-7 bg-[#EFE7D0]' : 'w-2 bg-[#A9B8AF]/40'
              }`}
            />
          ))}
        </div>

        <div className="flex items-center justify-center gap-1.5 text-xs text-[#C8D4CC] pt-1">
          <ShieldCheck className="w-4 h-4 text-[#EFE7D0]" />
          <span>Learn • Recite • Reflect • Free Trial Class</span>
        </div>
      </div>

      {/* Bottom Full-Width Cream CTA */}
      <div className="w-full space-y-2.5">
        {authError && (
          <p className="text-xs text-center text-[#F5B7B1]">{authError}</p>
        )}
        <button
          type="button"
          disabled={authBusy}
          onClick={() => {
            if (onGoogleSignIn) {
              void onGoogleSignIn();
            } else {
              onContinue();
            }
          }}
          className="w-full al-btn-cream rounded-full h-14 text-[15px] flex items-center justify-center gap-2.5 cursor-pointer shadow-xl"
        >
          <Users className="w-5 h-5" />
          <span>{authBusy ? 'Connecting to Google...' : 'Welcome • Continue with Google'}</span>
        </button>
        <button
          type="button"
          onClick={onContinue}
          className="w-full text-center text-xs text-[#C8D4CC] hover:text-[#EFE7D0] py-1 cursor-pointer"
        >
          Continue to Dashboard Preview
        </button>
      </div>
    </div>
  );
}
