import {
  Globe,
  Headphones,
  Smile,
  Sparkles,
  Video,
} from 'lucide-react';
import { NavTabId } from '../components/NavigationChrome';

interface AboutAlMaqraViewProps {
  onNavigate: (tab: NavTabId) => void;
}

export function AboutAlMaqraView({ onNavigate }: AboutAlMaqraViewProps) {
  return (
    <div className="space-y-4 md:space-y-5">
      <div className="space-y-4 lg:space-y-0 lg:grid lg:grid-cols-12 lg:gap-5">
      <section className="al-card rounded-[28px] p-5 md:p-6 text-center space-y-3 lg:col-span-5 flex flex-col justify-center">
        <span className="inline-block self-center al-chip rounded-full px-3.5 py-1 text-[10px] font-medium tracking-[0.1em] uppercase">
          TRADITION MEETS NEXT-GEN EDTECH
        </span>

        <div className="w-20 h-20 mx-auto rounded-full p-1 bg-[#EFE7D0] shadow-xl flex items-center justify-center">
          <img
            src="/assets/al_maqra_logo.png"
            alt="AL MAQRA"
            className="w-full h-full object-cover rounded-full"
            referrerPolicy="no-referrer"
          />
        </div>

        <div className="font-arabic text-2xl text-[#EFE7D0]" dir="rtl">
          المَقرأ
        </div>

        <h2 className="font-display text-xl font-medium text-[#F5F2E8]">About AL MAQRA</h2>

        <p className="text-xs text-[#C8D4CC] leading-relaxed">
          AL MAQRA unites time-honored classical Qur’anic scholarship (Talaqqi & Ijazah
          methodology) with intelligent mobile learning tools—empowering children, adults, and
          Huffaz to perfect every letter with reverence and clarity.
        </p>
      </section>

      <section className="al-card rounded-[28px] p-5 md:p-6 space-y-3 lg:col-span-7 flex flex-col justify-center">
        <div className="flex items-center gap-3">
          <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
            <Globe className="w-4 h-4" />
          </span>
          <div>
            <div className="text-[10px] uppercase tracking-[0.1em] text-[#C8D4CC]">
              OUR ROOTS & GLOBAL VISION
            </div>
            <h3 className="font-display text-[17px] font-medium text-[#F5F2E8]">
              Borderless Qur’anic Mastery
            </h3>
          </div>
        </div>

        <p className="text-xs text-[#F5F2E8]/92 leading-relaxed">
          Rooted in Kerala’s rich heritage of authentic Qur’an teaching and expanding globally
          across continents, AL MAQRA removes every geographical barrier to structured Tajweed
          Basics, Tajweed Advanced, Qur’an Nazira, Qur’an Hifz, and Qur’an Daura.
        </p>

        <p className="text-xs text-[#B8C6BD] leading-relaxed">
          Every learner begins with a personalized teacher assessment interview—ensuring dignified
          gender-segregated classrooms, accurate level placement, and heartfelt mentorship.
        </p>
      </section>
      </div>

      <section className="al-card rounded-[28px] p-5 md:p-6 space-y-3">
        <div>
          <div className="text-[10px] uppercase tracking-[0.1em] text-[#C8D4CC]">
            NEXT-GEN TECHNOLOGY
          </div>
          <h3 className="font-display text-[17px] font-medium text-[#F5F2E8] mt-0.5">
            Built for Precision & Engagement
          </h3>
        </div>

        <div className="space-y-2.5 md:space-y-0 md:grid md:grid-cols-2 md:gap-3">
          {[
            {
              title: 'AI Voice Recitation Correction',
              desc: 'Real-time word-by-word Green, Yellow, and Red Tajweed feedback as you recite aloud.',
              icon: Headphones,
              tab: 'quran' as NavTabId,
            },
            {
              title: "Interactive Colorful Kids' Qaida",
              desc: 'Playful Alif–Ya flashcards, Harakat, Tanween, and Ghunnah/Shaddah audio mastery for young learners.',
              icon: Smile,
              tab: 'tajweed' as NavTabId,
            },
            {
              title: 'Instant AI Tajweed Assistant',
              desc: 'Fast streaming guidance on Makharij, Sifaat, Madd rules, and daily memorization schedules.',
              icon: Sparkles,
              tab: 'tajweed' as NavTabId,
            },
            {
              title: 'Live Halaqah Classrooms',
              desc: 'Dedicated Google Meet classrooms with automatic join/leave attendance tracking and segregated circles.',
              icon: Video,
              tab: 'classes' as NavTabId,
            },
          ].map((item) => {
            const Icon = item.icon;
            return (
              <button
                key={item.title}
                type="button"
                onClick={() => onNavigate(item.tab)}
                className="w-full al-card-inner rounded-[20px] p-3.5 flex items-center gap-3 text-left cursor-pointer"
              >
                <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                  <Icon className="w-4 h-4" />
                </span>
                <div>
                  <div className="font-display text-[13.5px] font-medium text-[#F5F2E8]">
                    {item.title}
                  </div>
                  <p className="text-[11px] text-[#B8C6BD] mt-0.5 leading-relaxed">{item.desc}</p>
                </div>
              </button>
            );
          })}
        </div>
      </section>
    </div>
  );
}
