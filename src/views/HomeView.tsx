import React, { useEffect, useMemo, useState } from 'react';
import {
  ArrowRight,
  BookOpen,
  Clock,
  Flag,
  Flame,
  Globe,
  HandHeart,
  Headphones,
  LayoutGrid,
  MessageSquare,
  MoonStar,
  RefreshCw,
  Search,
  SlidersHorizontal,
  Sparkles,
  Target,
  Video,
} from 'lucide-react';
import { DAILY_WISDOMS, TRUSTED_COUNTRIES } from '../data/catalog';
import { SURAH_CATALOG } from '../data/surahs';
import { AlMaqraPersistedState } from '../hooks/useAlMaqraState';
import { NavTabId } from '../components/NavigationChrome';

interface HomeViewProps {
  state: AlMaqraPersistedState;
  completedJuzCount: number;
  onNavigate: (tab: NavTabId) => void;
  onOpenSurah: (surahNumber: number) => void;
  onLogProgress: (pagesDelta: number, versesDelta: number) => void;
  onUpdateDailyGoal: (pages: number) => void;
  onUpdateKhatmDays: (days: number) => void;
  onSyncDailyGoal: () => void;
  onOpenWhatsAppConnect: () => void;
}

export function HomeView({
  state,
  completedJuzCount,
  onNavigate,
  onOpenSurah,
  onLogProgress,
  onUpdateDailyGoal,
  onUpdateKhatmDays,
  onSyncDailyGoal,
  onOpenWhatsAppConnect,
}: HomeViewProps) {
  const [query, setQuery] = useState('');
  const [wisdomIndex, setWisdomIndex] = useState(1);
  const [editingGoal, setEditingGoal] = useState(false);
  const [goalDraft, setGoalDraft] = useState(String(state.profile.dailyGoalPages));
  const [editingKhatm, setEditingKhatm] = useState(false);
  const [khatmDraft, setKhatmDraft] = useState(String(state.profile.khatmTargetDays));

  useEffect(() => {
    const timer = window.setInterval(() => {
      setWisdomIndex((prev) => (prev + 1) % DAILY_WISDOMS.length);
    }, 6500);
    return () => window.clearInterval(timer);
  }, []);

  const todayFormatted = useMemo(() => {
    return new Date().toLocaleDateString('en-GB', {
      day: '2-digit',
      month: 'long',
      year: 'numeric',
    });
  }, []);

  const searchResults = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return null;
    const courses = state.courses
      .filter(
        (c) =>
          c.title.toLowerCase().includes(q) ||
          c.instructor.toLowerCase().includes(q) ||
          c.summary.toLowerCase().includes(q)
      )
      .slice(0, 3);
    const surahs = SURAH_CATALOG.filter(
      (s) =>
        s.englishName.toLowerCase().includes(q) ||
        s.name.includes(q) ||
        String(s.number) === q
    ).slice(0, 3);
    return { courses, surahs };
  }, [query, state.courses]);

  const { profile } = state;
  const dailyPct = Math.min(
    100,
    Math.round((profile.todayPagesLogged / Math.max(1, profile.dailyGoalPages)) * 100)
  );
  const goalMet = profile.todayPagesLogged >= profile.dailyGoalPages;
  const khatmPct = Math.min(100, Math.round((profile.pagesCompletedTotal / 604) * 100));
  const remainingPages = Math.max(0, 604 - profile.pagesCompletedTotal);
  const dailyPacePages = Math.max(
    1,
    Math.ceil(remainingPages / Math.max(1, profile.khatmTargetDays))
  );
  const dailyPaceAyat = Math.round(
    (6236 - profile.versesCompletedTotal) / Math.max(1, profile.khatmTargetDays)
  );
  const currentJuz = Math.min(30, Math.max(1, Math.ceil((profile.pagesCompletedTotal + 1) / 20)));

  const targetDateLabel = useMemo(() => {
    const dt = new Date();
    dt.setDate(dt.getDate() + Math.max(1, profile.khatmTargetDays - 1));
    return dt.toLocaleDateString('en-US', { month: 'short', day: '2-digit' });
  }, [profile.khatmTargetDays]);

  const ringRadius = 40;
  const ringCircumference = 2 * Math.PI * ringRadius;
  const ringOffset = ringCircumference - (dailyPct / 100) * ringCircumference;

  const activeWisdom = DAILY_WISDOMS[wisdomIndex];

  const handleSaveGoal = (e: React.FormEvent) => {
    e.preventDefault();
    const num = Number(goalDraft);
    if (Number.isFinite(num) && num >= 1 && num <= 100) {
      onUpdateDailyGoal(Math.round(num));
    }
    setEditingGoal(false);
  };

  const handleSaveKhatm = (e: React.FormEvent) => {
    e.preventDefault();
    const num = Number(khatmDraft);
    if (Number.isFinite(num) && num >= 7 && num <= 365) {
      onUpdateKhatmDays(Math.round(num));
    }
    setEditingKhatm(false);
  };

  return (
    <div className="space-y-4 md:space-y-6">
      {/* Greeting + Search Row (stacked on mobile, side-by-side on desktop) */}
      <div className="space-y-3.5 md:space-y-5 lg:space-y-0 lg:flex lg:items-end lg:justify-between lg:gap-6">
        {/* Greeting */}
        <div>
          <h2 className="font-display text-[22px] md:text-[28px] font-semibold leading-tight text-[#F5F2E8]">
            Welcome back, {profile.firstName}!
          </h2>
          <p className="text-[12.5px] md:text-sm text-[#C8D4CC] mt-1">
            Let’s continue your journey of Quran recitation
          </p>
          <p className="text-[11px] text-[#9CB0A4] mt-0.5">Today is {todayFormatted}</p>
        </div>

        {/* Search Pill */}
        <div className="relative lg:w-[400px] lg:shrink-0">
          <div className="al-pill-row rounded-full px-2 h-[46px] md:h-[52px] flex items-center gap-2.5">
            <span className="w-8 h-8 md:w-9 md:h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
              <Search className="w-4 h-4" />
            </span>
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Search courses, AI mentor, live classes..."
              className="w-full bg-transparent text-[13px] text-[#F5F2E8] placeholder:text-[#9CB0A4] focus:outline-none"
            />
            {query && (
              <button
                type="button"
                onClick={() => setQuery('')}
                className="text-xs text-[#EFE7D0] px-2 cursor-pointer"
              >
                Clear
              </button>
            )}
          </div>

          {searchResults && (
            <div className="absolute left-0 right-0 top-14 z-30 al-card rounded-[24px] p-3.5 space-y-2.5">
              {searchResults.courses.length === 0 && searchResults.surahs.length === 0 ? (
                <p className="text-xs text-[#A9B8AF] text-center py-2">
                  No courses or Surahs matched “{query}”.
                </p>
              ) : (
                <>
                  {searchResults.courses.map((c) => (
                    <button
                      key={c.id}
                      type="button"
                      onClick={() => {
                        setQuery('');
                        onNavigate('courses');
                      }}
                      className="w-full flex items-center justify-between px-3 py-2 rounded-2xl hover:bg-[#EFE7D0]/10 text-left cursor-pointer"
                    >
                      <div>
                        <div className="text-xs font-medium text-[#F5F2E8]">{c.title}</div>
                        <div className="text-[11px] text-[#A9B8AF]">{c.instructor}</div>
                      </div>
                      <ArrowRight className="w-4 h-4 text-[#EFE7D0]" />
                    </button>
                  ))}
                  {searchResults.surahs.map((s) => (
                    <button
                      key={s.number}
                      type="button"
                      onClick={() => {
                        setQuery('');
                        onOpenSurah(s.number);
                      }}
                      className="w-full flex items-center justify-between px-3 py-2 rounded-2xl hover:bg-[#EFE7D0]/10 text-left cursor-pointer"
                    >
                      <span className="text-xs text-[#F5F2E8]">
                        {s.number}. {s.englishName}
                      </span>
                      <span className="font-arabic text-base text-[#EFE7D0]">{s.name}</span>
                    </button>
                  ))}
                </>
              )}
            </div>
          )}
        </div>
      </div>

      {/* Optional Special Day Banner (controlled live from Admin Dashboard) */}
      {state.academyConfig.specialDayBannerEnabled && (
        <section className="al-card rounded-[24px] p-3.5 md:p-4 flex items-center justify-between gap-3 border-[#EFE7D0]/65">
          <div className="flex items-center gap-3 min-w-0">
            <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
              <MoonStar className="w-5 h-5" />
            </span>
            <div className="min-w-0">
              <div className="text-[10px] uppercase tracking-[0.14em] text-[#D9C293] font-semibold">
                Special Islamic Day
              </div>
              <div className="font-display text-[14px] font-semibold text-[#F5F2E8] truncate">
                Jumu’ah Mubarak • Recite Surah Al-Kahf
              </div>
            </div>
          </div>
          <button
            type="button"
            onClick={() => onOpenSurah(18)}
            className="al-btn-cream rounded-full px-3.5 h-8 text-[11px] shrink-0 cursor-pointer"
          >
            Read Kahf
          </button>
        </section>
      )}

      {/* Quick access 2x2 */}
      <section className="space-y-3">
        <div className="flex items-center justify-between px-0.5">
          <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">Quick access</h3>
          <button
            type="button"
            onClick={() => onNavigate('progress')}
            className="text-xs font-medium text-[#EFE7D0] cursor-pointer"
          >
            Analytics
          </button>
        </div>

        <div className="grid grid-cols-2 md:grid-cols-2 lg:grid-cols-4 gap-3 md:gap-4">
          <button
            type="button"
            onClick={() => onNavigate('tajweed')}
            className="al-card rounded-[24px] p-3.5 min-h-[136px] flex flex-col justify-between text-left hover:border-[#EFE7D0]/75 cursor-pointer"
          >
            <div className="flex items-start justify-between gap-1.5">
              <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                <Sparkles className="w-[18px] h-[18px]" />
              </span>
              <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-medium">
                AI Mentor
              </span>
            </div>
            <div>
              <div className="font-display text-[14px] font-medium text-[#F5F2E8]">
                AI Assistant
              </div>
              <div className="text-[11px] text-[#A9B8AF] mt-0.5">Tajweed Mentor</div>
            </div>
          </button>

          <button
            type="button"
            onClick={onOpenWhatsAppConnect}
            className="al-card rounded-[24px] p-3.5 min-h-[136px] flex flex-col justify-between text-left hover:border-[#EFE7D0]/75 cursor-pointer"
          >
            <div className="flex items-start justify-between gap-1.5">
              <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                <MessageSquare className="w-[18px] h-[18px]" />
              </span>
              <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-medium">
                Connect
              </span>
            </div>
            <div>
              <div className="font-display text-[14px] font-medium text-[#F5F2E8]">
                WhatsApp Assistant
              </div>
              <div className="text-[11px] font-mono-num text-[#A9B8AF] mt-0.5">9497577616</div>
            </div>
          </button>

          <button
            type="button"
            onClick={() => onNavigate('dashboard-student')}
            className="al-card rounded-[24px] p-3.5 min-h-[136px] flex flex-col justify-between text-left hover:border-[#EFE7D0]/75 cursor-pointer"
          >
            <div className="flex items-start justify-between gap-1.5">
              <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                <LayoutGrid className="w-[18px] h-[18px]" />
              </span>
              <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-medium">
                Portal
              </span>
            </div>
            <div>
              <div className="font-display text-[14px] font-medium text-[#F5F2E8]">
                Student Dashboard
              </div>
              <div className="text-[11px] text-[#A9B8AF] mt-0.5">Enrolled & Tasks</div>
            </div>
          </button>

          <button
            type="button"
            onClick={() => onNavigate('donations')}
            className="al-card rounded-[24px] p-3.5 min-h-[136px] flex flex-col justify-between text-left hover:border-[#EFE7D0]/75 cursor-pointer"
          >
            <div className="flex items-start justify-between gap-1.5">
              <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                <HandHeart className="w-[18px] h-[18px]" />
              </span>
              <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-medium">
                Sadaqah
              </span>
            </div>
            <div>
              <div className="font-display text-[14px] font-medium text-[#F5F2E8]">Donations</div>
              <div className="text-[11px] text-[#A9B8AF] mt-0.5">Sadaqah Jariyah</div>
            </div>
          </button>
        </div>
      </section>

      {/* Qur'an Daily & Khatm Targets */}
      <section className="space-y-3.5">
        <div className="flex items-center justify-between px-0.5">
          <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
            Qur’an Daily & Khatm Targets
          </h3>
          <button
            type="button"
            onClick={() => onNavigate('progress')}
            className="text-xs font-medium text-[#EFE7D0] cursor-pointer"
          >
            Progress
          </button>
        </div>

        {/* Today's Stats inside Qur'an Daily & Khatm Targets */}
        <div className="al-card rounded-[24px] md:rounded-[28px] p-3.5 md:p-5 space-y-3">
          <div className="flex items-center justify-between px-0.5">
            <h4 className="font-display text-[14.5px] font-medium text-[#F5F2E8]">Today’s Stats</h4>
            <button
              type="button"
              onClick={() => onNavigate('progress')}
              className="text-xs font-medium text-[#EFE7D0] cursor-pointer"
            >
              View more
            </button>
          </div>

          <div className="grid grid-cols-2 md:grid-cols-2 lg:grid-cols-4 gap-3 md:gap-4">
            <button
              type="button"
              onClick={() => onNavigate('progress')}
              className="al-card-inner rounded-[20px] p-3.5 min-h-[124px] flex flex-col justify-between text-left hover:border-[#EFE7D0]/65 cursor-pointer"
            >
              <div className="flex items-start justify-between gap-1.5">
                <div>
                  <div className="text-[11px] text-[#A9B8AF]">Juz Progress</div>
                  <div className="mt-0.5 font-display font-mono-num text-[20px] font-semibold text-[#F5F2E8]">
                    {completedJuzCount}/30
                  </div>
                </div>
                <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                  <BookOpen className="w-4 h-4" />
                </span>
              </div>
              <span className="al-chip rounded-full px-3 py-0.5 text-[11px] font-medium self-start">
                On Track
              </span>
            </button>

            <button
              type="button"
              onClick={() => onNavigate('progress')}
              className="al-card-inner rounded-[20px] p-3.5 min-h-[124px] flex flex-col justify-between text-left hover:border-[#EFE7D0]/65 cursor-pointer"
            >
              <div className="flex items-start justify-between gap-1.5">
                <div>
                  <div className="text-[11px] text-[#A9B8AF]">Daily Streak</div>
                  <div className="mt-0.5 font-display font-mono-num text-[20px] font-semibold text-[#F5F2E8]">
                    {profile.streakDays} days
                  </div>
                </div>
                <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                  <Flame className="w-4 h-4" />
                </span>
              </div>
              <span className="al-chip rounded-full px-3 py-0.5 text-[11px] font-medium self-start">
                Strong
              </span>
            </button>

            <button
              type="button"
              onClick={() => onNavigate('quran')}
              className="al-card-inner rounded-[20px] p-3.5 min-h-[124px] flex flex-col justify-between text-left hover:border-[#EFE7D0]/65 cursor-pointer"
            >
              <div className="flex items-start justify-between gap-1.5">
                <div>
                  <div className="text-[11px] text-[#A9B8AF]">Daily Goal</div>
                  <div className="mt-0.5 font-display font-mono-num text-[19px] font-semibold text-[#F5F2E8]">
                    {profile.todayPagesLogged}/{profile.dailyGoalPages} pg
                  </div>
                </div>
                <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                  <Clock className="w-4 h-4" />
                </span>
              </div>
              <span className="al-chip rounded-full px-3 py-0.5 text-[11px] font-medium self-start">
                {goalMet ? 'Achieved' : `${dailyPct}% Done`}
              </span>
            </button>

            <button
              type="button"
              onClick={() => onNavigate('live')}
              className="al-card-inner rounded-[20px] p-3.5 min-h-[124px] flex flex-col justify-between text-left hover:border-[#EFE7D0]/65 cursor-pointer"
            >
              <div className="flex items-start justify-between gap-1.5">
                <div>
                  <div className="text-[11px] text-[#A9B8AF]">Live Sessions</div>
                  <div className="mt-0.5 font-display font-mono-num text-[19px] font-semibold text-[#F5F2E8]">
                    {profile.liveSessionsJoined} joined
                  </div>
                </div>
                <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                  <Video className="w-4 h-4" />
                </span>
              </div>
              <span className="al-chip rounded-full px-3 py-0.5 text-[11px] font-medium self-start">
                Schedule
              </span>
            </button>
          </div>
        </div>

        <div className="space-y-3.5 md:space-y-0 md:grid md:grid-cols-2 md:gap-4">
          {/* Daily Progress Card */}
          <div className="al-card rounded-[26px] p-4 md:p-5 space-y-3.5 flex flex-col justify-between">
          <div className="flex items-start justify-between gap-2">
            <div className="flex items-center gap-2.5 min-w-0">
              <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                <Target className="w-[18px] h-[18px]" />
              </span>
              <div className="min-w-0">
                <div className="font-display text-[15px] font-medium text-[#F5F2E8]">
                  Daily Progress
                </div>
                <div className="text-[11px] text-[#38D36E] truncate">
                  {goalMet
                    ? 'MashaAllah! Daily recitation target achieved'
                    : `${Math.max(0, profile.dailyGoalPages - profile.todayPagesLogged)} pages remaining today`}
                </div>
              </div>
            </div>

            <button
              type="button"
              onClick={() => {
                setGoalDraft(String(profile.dailyGoalPages));
                setEditingGoal((prev) => !prev);
              }}
              className="al-btn-outline rounded-full px-3 py-1.5 text-[11px] font-medium flex items-center gap-1 shrink-0 cursor-pointer"
            >
              <SlidersHorizontal className="w-3 h-3" />
              <span>Set Goal</span>
            </button>
          </div>

          {editingGoal && (
            <form
              onSubmit={handleSaveGoal}
              className="al-card-inner rounded-2xl p-2.5 flex items-center gap-2"
            >
              <input
                type="number"
                min={1}
                max={100}
                value={goalDraft}
                onChange={(e) => setGoalDraft(e.target.value)}
                className="w-16 bg-[#03120C] border border-[#E2DBC4]/40 rounded-xl px-2 py-1 text-xs font-mono-num text-[#F5F2E8]"
              />
              <span className="text-[11px] text-[#A9B8AF] flex-1">pages / day</span>
              <button
                type="submit"
                className="al-btn-cream rounded-full px-3.5 py-1 text-xs cursor-pointer"
              >
                Save
              </button>
            </form>
          )}

          <div className="flex items-center gap-4">
            <div className="relative w-[94px] h-[94px] shrink-0 flex items-center justify-center">
              <svg className="w-full h-full -rotate-90" viewBox="0 0 96 96">
                <circle
                  cx="48"
                  cy="48"
                  r={ringRadius}
                  fill="none"
                  stroke="rgba(226,219,196,0.16)"
                  strokeWidth="8"
                />
                <circle
                  cx="48"
                  cy="48"
                  r={ringRadius}
                  fill="none"
                  stroke="#38D36E"
                  strokeWidth="8"
                  strokeLinecap="round"
                  strokeDasharray={ringCircumference}
                  strokeDashoffset={ringOffset}
                />
              </svg>
              <div className="absolute inset-0 flex flex-col items-center justify-center">
                <span className="font-mono-num text-base font-semibold text-[#F5F2E8]">
                  {dailyPct}%
                </span>
                <span className="text-[10px] text-[#A9B8AF]">Today</span>
              </div>
            </div>

            <div className="min-w-0 space-y-1.5">
              <div className="font-display font-mono-num text-[21px] font-semibold text-[#F5F2E8]">
                {profile.todayPagesLogged} / {profile.dailyGoalPages} Pages
              </div>
              <div className="text-[11px] text-[#A9B8AF]">
                Recited: {profile.todayVersesLogged} verses • {profile.todayPagesLogged} pages
              </div>
              <div className="flex flex-wrap items-center gap-1.5">
                <span className="al-chip rounded-full px-2.5 py-0.5 text-[11px] inline-flex items-center gap-1">
                  <Flame className="w-3 h-3 text-[#EFE7D0]" />
                  <span>{profile.streakDays}d streak</span>
                </span>
                {goalMet && (
                  <span className="rounded-full bg-[#EFE7D0] text-[#082015] px-2.5 py-0.5 text-[11px] font-semibold">
                    Goal Met ✓
                  </span>
                )}
              </div>
            </div>
          </div>

          <div className="flex items-center gap-1.5 pt-0.5">
            <button
              type="button"
              onClick={() => onLogProgress(1, 15)}
              className="al-btn-outline rounded-full px-2.5 h-9 text-[11px] font-medium cursor-pointer whitespace-nowrap"
            >
              +1 Page
            </button>
            <button
              type="button"
              onClick={() => onLogProgress(2, 30)}
              className="al-btn-outline rounded-full px-2.5 h-9 text-[11px] font-medium cursor-pointer whitespace-nowrap"
            >
              +2 Pages
            </button>
            <button
              type="button"
              onClick={() => onLogProgress(0, 5)}
              className="al-btn-outline rounded-full px-2.5 h-9 text-[11px] font-medium cursor-pointer whitespace-nowrap"
            >
              +5 Verses
            </button>
            <button
              type="button"
              onClick={() => onNavigate('quran')}
              className="al-btn-cream rounded-full px-3 h-9 text-[11px] flex items-center gap-1 cursor-pointer ml-auto whitespace-nowrap"
            >
              <Headphones className="w-3 h-3" />
              <span>Recite</span>
            </button>
          </div>
        </div>

          {/* Full Qur'an Complete Target */}
          <div className="al-card rounded-[26px] p-4 md:p-5 space-y-3.5 flex flex-col justify-between">
          <div className="flex items-start justify-between gap-2">
            <div className="flex items-center gap-2.5 min-w-0">
              <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                <Flag className="w-[18px] h-[18px]" />
              </span>
              <div className="min-w-0">
                <div className="font-display text-[15px] font-medium text-[#F5F2E8] truncate">
                  Full Qur’an Complete Target
                </div>
                <div className="text-[11px] text-[#A9B8AF] mt-0.5">
                  {profile.khatmTargetDays}-Day Khatm Plan • Juz {currentJuz} of 30
                </div>
              </div>
            </div>

            <button
              type="button"
              onClick={() => {
                setKhatmDraft(String(profile.khatmTargetDays));
                setEditingKhatm((prev) => !prev);
              }}
              className="al-btn-outline rounded-full px-3 py-1.5 text-[11px] font-medium flex items-center gap-1 shrink-0 cursor-pointer"
            >
              <BookOpen className="w-3 h-3" />
              <span>Set Target</span>
            </button>
          </div>

          {editingKhatm && (
            <form
              onSubmit={handleSaveKhatm}
              className="al-card-inner rounded-2xl p-2.5 flex items-center gap-2"
            >
              <input
                type="number"
                min={7}
                max={365}
                value={khatmDraft}
                onChange={(e) => setKhatmDraft(e.target.value)}
                className="w-16 bg-[#03120C] border border-[#E2DBC4]/40 rounded-xl px-2 py-1 text-xs font-mono-num text-[#F5F2E8]"
              />
              <span className="text-[11px] text-[#A9B8AF] flex-1">days Khatm plan</span>
              <button
                type="submit"
                className="al-btn-cream rounded-full px-3.5 py-1 text-xs cursor-pointer"
              >
                Save
              </button>
            </form>
          )}

          <div>
            <div className="flex items-center justify-between text-xs mb-1.5">
              <span className="text-[#F5F2E8] font-medium">{khatmPct}% Complete</span>
              <span className="font-mono-num text-[11px] text-[#C8D4CC]">
                {profile.pagesCompletedTotal} / 604 Pages
              </span>
            </div>
            <div className="h-2.5 rounded-full bg-[#1C2C24] border border-[#E2DBC4]/28 overflow-hidden">
              <div
                className="h-full rounded-full bg-[#EFE7D0]"
                style={{ width: `${Math.max(4, khatmPct)}%` }}
              />
            </div>
          </div>

          <div className="grid grid-cols-3 gap-2">
            <div className="al-card-inner rounded-2xl p-2.5">
              <div className="text-[10px] text-[#A9B8AF]">Verses</div>
              <div className="font-mono-num text-sm font-semibold text-[#F5F2E8] mt-0.5">
                {profile.versesCompletedTotal}
              </div>
              <div className="text-[10px] text-[#A9B8AF]">of 6,236</div>
            </div>
            <div className="al-card-inner rounded-2xl p-2.5">
              <div className="text-[10px] text-[#A9B8AF]">Daily Pace</div>
              <div className="font-mono-num text-sm font-semibold text-[#F5F2E8] mt-0.5">
                {dailyPacePages} pg
              </div>
              <div className="text-[10px] text-[#A9B8AF]">{dailyPaceAyat} ayat/d</div>
            </div>
            <div className="al-card-inner rounded-2xl p-2.5">
              <div className="text-[10px] text-[#A9B8AF]">Target Date</div>
              <div className="font-mono-num text-sm font-semibold text-[#F5F2E8] mt-0.5">
                {targetDateLabel}
              </div>
              <div className="text-[10px] text-[#A9B8AF]">
                {Math.max(1, profile.khatmTargetDays - 1)}d left
              </div>
            </div>
          </div>

          <div className="flex items-center justify-between gap-2">
            <span className="text-[11px] text-[#A9B8AF]">{remainingPages} pages remaining</span>
            <button
              type="button"
              onClick={onSyncDailyGoal}
              className="al-btn-outline rounded-full px-3 py-1.5 text-[11px] font-medium flex items-center gap-1 cursor-pointer"
            >
              <RefreshCw className="w-3 h-3" />
              <span>Sync Daily Goal</span>
            </button>
          </div>
        </div>
        </div>
      </section>

      {/* Featured academy + Quotes: stacked on mobile, side-by-side on desktop */}
      <div
        className={`space-y-4 md:space-y-5 lg:space-y-0 ${
          state.academyConfig.dailyQuotesEnabled ? 'lg:grid lg:grid-cols-12 lg:gap-5 lg:items-stretch' : ''
        }`}
      >
        {/* Featured academy */}
        <section
          className={`space-y-2.5 flex flex-col ${
            state.academyConfig.dailyQuotesEnabled ? 'lg:col-span-5' : ''
          }`}
        >
        <div className="flex items-center justify-between px-0.5">
          <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">Featured academy</h3>
          <button
            type="button"
            onClick={() => onNavigate('courses')}
            className="text-xs font-medium text-[#EFE7D0] cursor-pointer"
          >
            Courses
          </button>
        </div>

        <div className="al-card rounded-[24px] md:rounded-[26px] p-4 md:p-5 flex-1 flex items-center justify-between gap-3">
          <div className="space-y-1.5">
            <h4 className="font-display text-[17px] md:text-[19px] font-medium leading-snug text-[#F5F2E8]">
              Structured Qur’an Learning
            </h4>
            <p className="text-xs text-[#B8C6BD] leading-relaxed">
              Personalised recitation & Tajweed with certified Mashayikh
            </p>
            <div className="flex flex-wrap gap-1.5 pt-1">
              <span className="al-chip rounded-full px-3 py-1 text-[11px]">1-on-1 & Group</span>
              <span className="al-chip rounded-full px-3 py-1 text-[11px]">Live Classes</span>
            </div>
          </div>

          <button
            type="button"
            onClick={() => onNavigate('courses')}
            aria-label="Explore Courses"
            className="w-11 h-11 md:w-12 md:h-12 rounded-full al-btn-cream flex items-center justify-center shrink-0 cursor-pointer shadow-lg"
          >
            <ArrowRight className="w-5 h-5" />
          </button>
        </div>
      </section>

      {/* About Studying Qur'an & Tajweed Quotes (toggleable via Admin / HOD Dashboard) */}
      {state.academyConfig.dailyQuotesEnabled && (
        <section className="space-y-2.5 lg:col-span-7 flex flex-col">
          <div className="flex items-center justify-between px-0.5">
            <h3 className="font-display text-[14px] font-medium text-[#F5F2E8]">
              About Studying Qur’an & Tajweed Quotes
            </h3>
            <span className="al-chip rounded-full px-2.5 py-0.5 text-[11px] font-mono-num">
              {wisdomIndex + 1}/{DAILY_WISDOMS.length}
            </span>
          </div>

          <div className="al-card rounded-[24px] md:rounded-[26px] p-4 md:p-5 flex-1 flex flex-col justify-center text-center space-y-2.5">
            <p className="font-quran text-2xl leading-[1.9] text-[#E6D4AA]" dir="rtl">
              {activeWisdom.arabic}
            </p>
            <p className="text-[13px] text-[#F5F2E8] leading-relaxed">“{activeWisdom.translation}”</p>
            <p className="text-[11px] text-[#A9B8AF]">{activeWisdom.reference}</p>
          </div>

          <div className="flex items-center justify-center gap-1.5">
            {DAILY_WISDOMS.map((item, idx) => (
              <button
                key={item.reference}
                type="button"
                aria-label={`Quote ${idx + 1}`}
                onClick={() => setWisdomIndex(idx)}
                className={`h-1.5 rounded-full transition-all cursor-pointer ${
                  idx === wisdomIndex ? 'w-5 bg-[#EFE7D0]' : 'w-1.5 bg-[#A9B8AF]/40'
                }`}
              />
            ))}
          </div>
        </section>
      )}
      </div>

      {/* Trusted By Students Worldwide */}
      <section className="al-card rounded-[28px] p-5 md:p-6 text-center space-y-3.5">
        <div className="w-11 h-11 mx-auto rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
          <Globe className="w-5 h-5" />
        </div>
        <div className="space-y-1">
          <h3 className="font-display text-sm tracking-[0.06em] font-medium text-[#F5F2E8]">
            TRUSTED BY STUDENTS WORLDWIDE
          </h3>
          <div className="text-[10px] tracking-[0.16em] text-[#C8D4CC] uppercase">
            LEARN. RECITE. REFLECT.
          </div>
          <p className="text-xs text-[#A9B8AF]">
            Learn Qur’an reading, Tajweed rules, recitation & pronunciation wherever you are.
          </p>
        </div>

        <div className="flex flex-wrap items-center justify-center gap-2 pt-1">
          {TRUSTED_COUNTRIES.map((country) => (
            <span
              key={country.name}
              className="al-chip rounded-full px-3 py-1.5 text-[11px] font-medium inline-flex items-center gap-1"
            >
              <span>{country.flag}</span>
              <span>{country.name}</span>
            </span>
          ))}
        </div>
      </section>
    </div>
  );
}
