import { useMemo, useState } from 'react';
import { AlertCircle, BookOpen, CheckCircle2, Sparkles } from 'lucide-react';
import { TAJWEED_RULES, TajweedRuleItem } from '../data/catalog';

interface DrillQuestion {
  promptArabic: string;
  question: string;
  options: string[];
  correctIndex: number;
  explanation: string;
}

const TAJWEED_DRILLS: DrillQuestion[] = [
  {
    promptArabic: 'مِنْ خَوْفٍ',
    question: 'Which Nun Sakinah rule applies between نْ and خ?',
    options: ['Izhar Halqi', 'Idgham with Ghunnah', 'Ikhfa Haqiqi', 'Iqlab'],
    correctIndex: 0,
    explanation:
      'Kha (خ) is a throat letter (ء ه ع ح غ خ), so Nun Sakinah is pronounced clearly (Izhar Halqi).',
  },
  {
    promptArabic: 'مِن بَعْدِ',
    question: 'What happens when Nun Sakinah is followed by Ba (ب)?',
    options: ['Izhar Halqi', 'Iqlab (hidden Meem)', 'Idgham', 'Qalqalah'],
    correctIndex: 1,
    explanation: 'Nun Sakinah followed by ب converts into a hidden Meem held for 2 counts (Iqlab).',
  },
  {
    promptArabic: 'لَمْ يَلِدْ وَلَمْ يُولَدْ',
    question: 'Which rule gives the crisp bounce on the final دْ?',
    options: ['Madd Lazim', 'Ghunnah', 'Qalqalah', 'Ikhfa Shafawi'],
    correctIndex: 2,
    explanation: 'Dal (د) is part of قُطْبُ جَدّ and takes Qalqalah Kubra when stopping.',
  },
];

export function TajweedMentorView() {
  const [selectedCategory, setSelectedCategory] = useState<'All' | TajweedRuleItem['category']>(
    'All'
  );
  const [selectedRuleId, setSelectedRuleId] = useState<string>(TAJWEED_RULES[0].id);
  const [drillIdx, setDrillIdx] = useState(0);
  const [pickedOption, setPickedOption] = useState<number | null>(null);

  const filteredRules = useMemo(() => {
    if (selectedCategory === 'All') return TAJWEED_RULES;
    return TAJWEED_RULES.filter((r) => r.category === selectedCategory);
  }, [selectedCategory]);

  const activeRule =
    filteredRules.find((r) => r.id === selectedRuleId) ?? filteredRules[0] ?? TAJWEED_RULES[0];

  const activeDrill = TAJWEED_DRILLS[drillIdx];

  return (
    <div className="space-y-4">
      <div className="flex gap-2 overflow-x-auto no-scrollbar pb-0.5">
        {(
          ['All', 'Nun Sakinah', 'Meem Sakinah', 'Qalqalah', 'Madd', 'Makharij', 'Ghunnah'] as const
        ).map((cat) => (
          <button
            key={cat}
            type="button"
            onClick={() => setSelectedCategory(cat)}
            className={`min-h-[34px] px-3.5 rounded-full text-xs font-medium cursor-pointer shrink-0 ${
              selectedCategory === cat ? 'al-btn-cream' : 'al-btn-outline'
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {/* Horizontal Scrollable Rule Chips */}
      <div className="flex gap-2 overflow-x-auto no-scrollbar pb-0.5">
        {filteredRules.map((rule) => {
          const isActive = rule.id === activeRule.id;
          return (
            <button
              key={rule.id}
              type="button"
              onClick={() => setSelectedRuleId(rule.id)}
              className={`min-w-[164px] text-left rounded-[18px] p-3 shrink-0 cursor-pointer ${
                isActive ? 'al-btn-cream' : 'al-card-inner text-[#F5F2E8]'
              }`}
            >
              <div className="font-arabic text-sm text-right" dir="rtl">
                {rule.arabicTerm}
              </div>
              <div className="font-display font-medium text-xs mt-1 truncate">{rule.title}</div>
            </button>
          );
        })}
      </div>

      <div className="space-y-4 lg:space-y-0 lg:grid lg:grid-cols-12 lg:gap-5 lg:items-start">
      <section className="al-card rounded-[26px] p-4 md:p-5 space-y-4 lg:col-span-7">
        <div className="flex items-start justify-between gap-2 pb-3 border-b border-[#E2DBC4]/16">
          <div>
            <div className="text-[11px] font-medium text-[#D9C293] flex items-center gap-1">
              <Sparkles className="w-3.5 h-3.5" />
              <span>{activeRule.category}</span>
            </div>
            <h2 className="font-display text-lg font-medium text-[#F5F2E8] mt-0.5">
              {activeRule.title}
            </h2>
          </div>
          <span className="font-arabic text-xl text-[#E6D4AA] shrink-0" dir="rtl">
            {activeRule.arabicTerm}
          </span>
        </div>

        <div className="al-card-inner rounded-[20px] p-4 space-y-1.5 text-center">
          <div className="text-[10px] uppercase tracking-wider text-[#D9C293]">
            Qur’anic Examples
          </div>
          <p className="font-quran text-2xl leading-[2.05] text-[#F5F2E8]" dir="rtl">
            {activeRule.arabicExample}
          </p>
          <p className="text-[11px] text-[#C8D4CC]">{activeRule.transliteration}</p>
          <p className="text-[10px] text-[#A9B8AF]">{activeRule.sourceRef}</p>
        </div>

        <div className="space-y-3">
          <div className="al-card-inner rounded-[20px] p-3.5 space-y-1">
            <div className="text-xs font-semibold text-[#EFE7D0] flex items-center gap-1.5">
              <BookOpen className="w-3.5 h-3.5" />
              <span>How to Articulate</span>
            </div>
            <p className="text-xs text-[#D6E0D9] leading-relaxed">{activeRule.howToApply}</p>
          </div>

          <div className="al-card-inner rounded-[20px] p-3.5 space-y-1">
            <div className="text-xs font-semibold text-[#EFE7D0] flex items-center gap-1.5">
              <AlertCircle className="w-3.5 h-3.5" />
              <span>Common Mistake</span>
            </div>
            <p className="text-xs text-[#D6E0D9] leading-relaxed">{activeRule.commonMistake}</p>
          </div>
        </div>
      </section>

      <section className="al-card rounded-[26px] p-4 md:p-5 space-y-3 lg:col-span-5">
        <div className="flex items-center justify-between gap-2">
          <div>
            <h3 className="font-display text-sm font-medium text-[#F5F2E8]">
              Quick Recognition Check
            </h3>
            <p className="text-[11px] text-[#A9B8AF]">
              Question {drillIdx + 1} of {TAJWEED_DRILLS.length}
            </p>
          </div>
          <button
            type="button"
            onClick={() => {
              setDrillIdx((prev) => (prev + 1) % TAJWEED_DRILLS.length);
              setPickedOption(null);
            }}
            className="al-btn-outline rounded-full px-3 py-1 text-[11px] cursor-pointer"
          >
            Next
          </button>
        </div>

        <div className="al-card-inner rounded-[20px] p-3.5 text-center">
          <p className="font-quran text-2xl text-[#E6D4AA]" dir="rtl">
            {activeDrill.promptArabic}
          </p>
          <p className="text-xs text-[#F5F2E8] mt-1.5">{activeDrill.question}</p>
        </div>

        <div className="space-y-2">
          {activeDrill.options.map((opt, idx) => {
            const answered = pickedOption !== null;
            const isCorrect = idx === activeDrill.correctIndex;
            const isPicked = idx === pickedOption;
            return (
              <button
                key={opt}
                type="button"
                onClick={() => setPickedOption(idx)}
                className={`w-full min-h-[42px] px-3.5 rounded-2xl text-left text-xs font-medium cursor-pointer flex items-center justify-between gap-2 ${
                  answered && isCorrect
                    ? 'al-btn-cream'
                    : answered && isPicked && !isCorrect
                    ? 'bg-[#4A1C1C]/80 border border-[#E57373]/70 text-[#F5F2E8]'
                    : 'al-btn-outline'
                }`}
              >
                <span>{opt}</span>
                {answered && isCorrect && <CheckCircle2 className="w-4 h-4 shrink-0" />}
              </button>
            );
          })}
        </div>

        {pickedOption !== null && (
          <div className="al-card-inner rounded-2xl p-3 text-xs text-[#F5F2E8]">
            {activeDrill.explanation}
          </div>
        )}
      </section>
      </div>
    </div>
  );
}
