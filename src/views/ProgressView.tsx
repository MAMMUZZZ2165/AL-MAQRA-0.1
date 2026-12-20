import { useMemo, useState } from 'react';
import { BarChart3, BookOpen, CheckCircle2, Flame, Sparkles, X } from 'lucide-react';
import { THIRTY_JUZ_META } from '../data/catalog';
import { AlMaqraPersistedState, JuzEntry, JuzStatus } from '../hooks/useAlMaqraState';

interface ProgressViewProps {
  state: AlMaqraPersistedState;
  completedJuzCount: number;
  inProgressJuzCount: number;
  onUpdateJuz: (juzNumber: number, entry: JuzEntry) => void;
}

type AnalyticsTab = 'reading' | 'juz' | 'regularity';
type RangeMode = 'week' | 'juz-1-7' | 'juz-24-30';

const WEEK_DAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];

export function ProgressView({
  state,
  completedJuzCount,
  inProgressJuzCount,
  onUpdateJuz,
}: ProgressViewProps) {
  const [activeTab, setActiveTab] = useState<AnalyticsTab>('reading');
  const [rangeMode, setRangeMode] = useState<RangeMode>('week');
  const [selectedBarIdx, setSelectedBarIdx] = useState<number>(4);
  const [editingJuz, setEditingJuz] = useState<number | null>(null);
  const [draftStatus, setDraftStatus] = useState<JuzStatus>('in_progress');
  const [draftPercent, setDraftPercent] = useState<number>(50);

  const chartSeries = useMemo(() => {
    if (activeTab === 'juz' || rangeMode !== 'week') {
      const start = rangeMode === 'juz-24-30' ? 24 : 1;
      return Array.from({ length: 7 }, (_, i) => {
        const juzNum = start + i;
        const entry = state.juzProgress[juzNum] ?? { status: 'not_started', percent: 0 };
        return {
          label: `J${juzNum}`,
          value: entry.percent,
          detail: `Juz ${juzNum} • ${entry.percent}%`,
        };
      });
    }

    if (activeTab === 'regularity') {
      const todayPct = Math.min(
        100,
        Math.round((state.profile.todayPagesLogged / Math.max(1, state.profile.dailyGoalPages)) * 100)
      );
      const scores = [82, 95, 74, 88, 100, 90, todayPct];
      return WEEK_DAYS.map((day, idx) => ({
        label: day,
        value: scores[idx] ?? 70,
        detail: `${day} • ${scores[idx]}% consistency`,
      }));
    }

    return WEEK_DAYS.map((day, idx) => {
      const pages = state.weeklyAyatLog[idx] ?? 0;
      return {
        label: day,
        value: pages,
        detail: `${day} • ${pages} pages`,
      };
    });
  }, [
    activeTab,
    rangeMode,
    state.juzProgress,
    state.profile.dailyGoalPages,
    state.profile.todayPagesLogged,
    state.weeklyAyatLog,
  ]);

  const maxBarValue = Math.max(10, ...chartSeries.map((d) => d.value));
  const avgMetric = Math.round(
    chartSeries.reduce((acc, item) => acc + item.value, 0) / Math.max(1, chartSeries.length)
  );
  const metricSuffix =
    activeTab === 'reading' && rangeMode === 'week'
      ? 'avg pg / day'
      : activeTab === 'regularity'
      ? '% consistency'
      : '% Juz mastery';

  const openJuzEditor = (juzNumber: number) => {
    const current = state.juzProgress[juzNumber] ?? { status: 'not_started', percent: 0 };
    setEditingJuz(juzNumber);
    setDraftStatus(current.status);
    setDraftPercent(current.percent);
  };

  const saveJuzEdit = () => {
    if (editingJuz === null) return;
    const normalizedPercent =
      draftStatus === 'completed'
        ? 100
        : draftStatus === 'not_started'
        ? 0
        : Math.max(5, draftPercent);
    onUpdateJuz(editingJuz, { status: draftStatus, percent: normalizedPercent });
    setEditingJuz(null);
  };

  const editingMeta =
    editingJuz !== null ? THIRTY_JUZ_META.find((j) => j.number === editingJuz) : null;

  return (
    <div className="space-y-4 md:space-y-5">
      <div className="space-y-4 lg:space-y-0 lg:grid lg:grid-cols-12 lg:gap-5 lg:items-stretch">
      <section className="al-card rounded-[26px] p-4 md:p-5 space-y-4 lg:col-span-7 flex flex-col justify-between">
        <div className="grid grid-cols-3 gap-2">
          {(
            [
              { id: 'reading', label: 'Recitation' },
              { id: 'juz', label: 'Juz' },
              { id: 'regularity', label: 'Regularity' },
            ] as const
          ).map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setActiveTab(tab.id)}
              className={`min-h-[38px] rounded-full px-2 text-xs font-medium cursor-pointer ${
                activeTab === tab.id ? 'al-btn-cream' : 'al-btn-outline'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        <div className="flex items-center justify-between gap-2">
          <div>
            <div className="flex items-baseline gap-1.5">
              <span className="font-display font-mono-num text-2xl font-semibold text-[#F5F2E8]">
                {avgMetric}
              </span>
              <span className="text-[11px] text-[#A9B8AF]">{metricSuffix}</span>
            </div>
            <div className="text-[11px] text-[#D9C293]">
              {chartSeries[selectedBarIdx]?.detail ?? chartSeries[0].detail}
            </div>
          </div>

          <select
            aria-label="Select chart period"
            value={rangeMode}
            onChange={(e) => setRangeMode(e.target.value as RangeMode)}
            className="rounded-full bg-[#EFE7D0] text-[#082015] text-[11px] font-semibold px-3 h-8 cursor-pointer"
          >
            <option value="week">This Week</option>
            <option value="juz-1-7">Juz 1 – 7</option>
            <option value="juz-24-30">Juz 24 – 30</option>
          </select>
        </div>

        <div className="al-card-inner rounded-[20px] p-3.5">
          <div className="h-[156px] flex items-end justify-between gap-2 pt-2">
            {chartSeries.map((bar, idx) => {
              const heightPct = Math.max(18, Math.round((bar.value / maxBarValue) * 100));
              const isSelected = idx === selectedBarIdx;
              return (
                <button
                  key={bar.label}
                  type="button"
                  onClick={() => setSelectedBarIdx(idx)}
                  aria-label={bar.detail}
                  className="flex-1 h-full flex flex-col items-center justify-end gap-1.5 cursor-pointer"
                >
                  <span
                    className={`text-[10px] font-mono-num ${
                      isSelected ? 'text-[#EFE7D0] font-semibold' : 'text-[#A9B8AF]'
                    }`}
                  >
                    {bar.value}
                  </span>
                  <div className="w-full max-w-[30px] flex-1 flex items-end">
                    <div
                      className={`w-full rounded-t-[10px] rounded-b-[7px] transition-all duration-300 ${
                        isSelected
                          ? 'bg-[#EFE7D0]'
                          : 'bg-[#1D3E2E]/70 border border-[#E2DBC4]/35'
                      }`}
                      style={{ height: `${heightPct}%` }}
                    />
                  </div>
                  <span
                    className={`text-[10px] ${
                      isSelected ? 'text-[#F5F2E8] font-medium' : 'text-[#A9B8AF]'
                    }`}
                  >
                    {bar.label}
                  </span>
                </button>
              );
            })}
          </div>
        </div>
      </section>

      {/* 2-Column Breakdown */}
      <section className="grid grid-cols-2 gap-3 md:gap-4 lg:col-span-5">
        <div className="al-card rounded-[24px] p-4 flex flex-col justify-between min-h-[210px]">
          <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
            <Sparkles className="w-4 h-4" />
          </span>

          <svg viewBox="0 0 180 78" className="w-full h-20 overflow-visible" aria-hidden="true">
            <defs>
              <linearGradient id="alWaveFillMobile" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stopColor="#EFE7D0" stopOpacity="0.32" />
                <stop offset="100%" stopColor="#EFE7D0" stopOpacity="0.02" />
              </linearGradient>
            </defs>
            <path
              d="M0 58 C20 55, 28 36, 48 42 C68 48, 78 16, 98 20 C118 24, 128 54, 146 36 C158 24, 168 34, 180 28 L180 78 L0 78 Z"
              fill="url(#alWaveFillMobile)"
            />
            <path
              d="M0 58 C20 55, 28 36, 48 42 C68 48, 78 16, 98 20 C118 24, 128 54, 146 36 C158 24, 168 34, 180 28"
              fill="none"
              stroke="#EFE7D0"
              strokeWidth="2.2"
              strokeLinecap="round"
            />
            <circle cx="98" cy="20" r="4" fill="#38D36E" stroke="#03120C" strokeWidth="2" />
          </svg>

          <div>
            <div className="text-[11px] text-[#A9B8AF]">Khatm Pages</div>
            <div className="font-display font-mono-num text-xl font-semibold text-[#F5F2E8]">
              {state.profile.pagesCompletedTotal}{' '}
              <span className="text-[11px] font-normal text-[#A9B8AF]">/ 604</span>
            </div>
          </div>
        </div>

        <div className="flex flex-col gap-3">
          <div className="al-card rounded-[22px] p-3.5 flex-1 flex flex-col justify-between">
            <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
              <Flame className="w-4 h-4" />
            </span>
            <div>
              <div className="text-[11px] text-[#A9B8AF]">Daily Streak</div>
              <div className="font-display font-mono-num text-xl font-semibold text-[#F5F2E8]">
                {state.profile.streakDays}{' '}
                <span className="text-[11px] font-normal text-[#A9B8AF]">days</span>
              </div>
            </div>
          </div>

          <div className="al-card rounded-[22px] p-3.5 flex-1 flex flex-col justify-between">
            <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
              <BarChart3 className="w-4 h-4" />
            </span>
            <div>
              <div className="text-[11px] text-[#A9B8AF]">Reading Time</div>
              <div className="font-display font-mono-num text-xl font-semibold text-[#F5F2E8]">
                {state.profile.totalMinutesRead}{' '}
                <span className="text-[11px] font-normal text-[#A9B8AF]">min</span>
              </div>
            </div>
          </div>
        </div>
      </section>
      </div>

      {/* 3-Column Mobile, 5-Col Tablet, 6-Col Desktop 30-Juz Grid */}
      <section className="al-card rounded-[26px] p-4 md:p-5 space-y-3">
        <div>
          <h2 className="font-display text-[15px] font-medium text-[#F5F2E8]">30-Juz Progress</h2>
          <p className="text-[11px] text-[#A9B8AF] mt-0.5">
            {completedJuzCount} Done • {inProgressJuzCount} Active — tap any Juz to edit
          </p>
        </div>

        <div className="grid grid-cols-3 md:grid-cols-5 lg:grid-cols-6 gap-2 md:gap-2.5">
          {THIRTY_JUZ_META.map((juz) => {
            const entry = state.juzProgress[juz.number] ?? { status: 'not_started', percent: 0 };
            const isCompleted = entry.status === 'completed';
            return (
              <button
                key={juz.number}
                type="button"
                onClick={() => openJuzEditor(juz.number)}
                className={`al-card-inner rounded-[16px] p-2.5 text-left cursor-pointer ${
                  isCompleted ? 'border-[#38D36E]/65 bg-[#0C2E1E]/75' : ''
                }`}
              >
                <div className="flex items-center justify-between gap-1">
                  <span className="font-mono-num text-[10px] font-semibold text-[#D9C293]">
                    Juz {juz.number}
                  </span>
                  {isCompleted ? (
                    <CheckCircle2 className="w-3.5 h-3.5 text-[#38D36E]" />
                  ) : (
                    <span className="font-mono-num text-[10px] text-[#A9B8AF]">
                      {entry.percent}%
                    </span>
                  )}
                </div>
                <div className="mt-1 font-arabic text-base text-[#F5F2E8] truncate" dir="rtl">
                  {juz.arabicName}
                </div>
                <div className="mt-1.5 h-1 rounded-full bg-[#1C2C24] overflow-hidden">
                  <div
                    className={`h-full rounded-full ${
                      isCompleted ? 'bg-[#38D36E]' : 'bg-[#EFE7D0]'
                    }`}
                    style={{ width: `${entry.percent}%` }}
                  />
                </div>
              </button>
            );
          })}
        </div>
      </section>

      {editingJuz !== null && editingMeta && (
        <div
          className="fixed inset-0 z-50 bg-[#010A06]/78 backdrop-blur-sm flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
        >
          <div className="al-card rounded-[26px] p-5 w-full max-w-[388px] space-y-4">
            <div className="flex items-start justify-between gap-2">
              <div>
                <div className="text-[11px] text-[#D9C293]">
                  Juz {editingMeta.number} • {editingMeta.transliteration}
                </div>
                <h3 className="font-display text-lg font-medium text-[#F5F2E8]">
                  Update Juz Progress
                </h3>
                <p className="text-[11px] text-[#A9B8AF]">{editingMeta.range}</p>
              </div>
              <button
                type="button"
                onClick={() => setEditingJuz(null)}
                className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="grid grid-cols-3 gap-2">
              {(
                [
                  { id: 'not_started', label: 'Not Started', pct: 0 },
                  { id: 'in_progress', label: 'Active', pct: Math.max(25, draftPercent || 50) },
                  { id: 'completed', label: 'Completed', pct: 100 },
                ] as const
              ).map((opt) => (
                <button
                  key={opt.id}
                  type="button"
                  onClick={() => {
                    setDraftStatus(opt.id);
                    setDraftPercent(opt.pct);
                  }}
                  className={`min-h-[38px] rounded-full text-[11px] font-medium cursor-pointer ${
                    draftStatus === opt.id ? 'al-btn-cream' : 'al-btn-outline'
                  }`}
                >
                  {opt.label}
                </button>
              ))}
            </div>

            <div className="space-y-1.5">
              <div className="flex items-center justify-between text-xs">
                <span className="text-[#A9B8AF]">Completion</span>
                <span className="font-mono-num text-[#EFE7D0] font-semibold">{draftPercent}%</span>
              </div>
              <input
                type="range"
                min={0}
                max={100}
                step={5}
                value={draftPercent}
                onChange={(e) => {
                  const v = Number(e.target.value);
                  setDraftPercent(v);
                  setDraftStatus(v === 100 ? 'completed' : v === 0 ? 'not_started' : 'in_progress');
                }}
                className="w-full accent-[#EFE7D0] cursor-pointer"
              />
            </div>

            <button
              type="button"
              onClick={saveJuzEdit}
              className="w-full al-btn-cream rounded-full h-11 text-xs flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <BookOpen className="w-4 h-4" />
              <span>Save Juz Milestone</span>
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
