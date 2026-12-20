import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  Bookmark,
  BookOpen,
  Check,
  ChevronDown,
  ChevronLeft,
  ChevronRight,
  ChevronUp,
  Loader2,
  Pause,
  Play,
  Plus,
  Repeat,
  Search,
  SkipBack,
  SkipForward,
  Volume2,
} from 'lucide-react';
import { AyahItem, BUNDLED_SURAHS, SURAH_CATALOG } from '../data/surahs';
import { THIRTY_JUZ_META } from '../data/catalog';

interface QuranReaderViewProps {
  selectedSurahNumber: number;
  bookmarkedSurahs: number[];
  todayPagesLogged: number;
  dailyGoalPages: number;
  pagesCompletedTotal: number;
  completedJuzCount: number;
  onSelectSurah: (surahNumber: number) => void;
  onToggleBookmark: (surahNumber: number) => void;
  onLogProgress: (pagesDelta: number, versesDelta: number) => void;
}

type RepeatMode = 1 | 2 | 3 | 5 | 0; // 0 means infinite repeat

const ARABIC_DIGITS = ['٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'];

function toArabicNumeral(n: number): string {
  return String(Math.max(0, Math.round(n)))
    .split('')
    .map((ch) => {
      const code = ch.charCodeAt(0) - 48;
      return code >= 0 && code <= 9 ? ARABIC_DIGITS[code] : ch;
    })
    .join('');
}

function pad3(n: number): string {
  return String(n).padStart(3, '0');
}

/**
 * Splits a Surah's ayat into balanced single Mushaf page chunks (~600–750 Arabic chars per page)
 * so every page fits cleanly inside one Mushaf frame.
 */
function paginateAyahsForMushaf(ayahs: AyahItem[]): AyahItem[][] {
  if (ayahs.length === 0) return [];
  const pages: AyahItem[][] = [];
  let current: AyahItem[] = [];
  let charCount = 0;

  for (const ayah of ayahs) {
    const len = ayah.arabic.length + 14;
    if (current.length >= 1 && (charCount + len > 720 || current.length >= 10)) {
      pages.push(current);
      current = [ayah];
      charCount = len;
    } else {
      current.push(ayah);
      charCount += len;
    }
  }
  if (current.length > 0) {
    pages.push(current);
  }
  return pages;
}

export function QuranReaderView({
  selectedSurahNumber,
  bookmarkedSurahs,
  todayPagesLogged,
  dailyGoalPages,
  pagesCompletedTotal,
  completedJuzCount,
  onSelectSurah,
  onToggleBookmark,
  onLogProgress,
}: QuranReaderViewProps) {
  const [pickerOpen, setPickerOpen] = useState(false);
  const [search, setSearch] = useState('');
  const [onlyBookmarks, setOnlyBookmarks] = useState(false);
  const [ayahs, setAyahs] = useState<AyahItem[]>(BUNDLED_SURAHS[selectedSurahNumber] ?? []);
  const [loading, setLoading] = useState(false);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [showTranslation, setShowTranslation] = useState(false);
  const [autoTrackOnSlide, setAutoTrackOnSlide] = useState(true);
  const [pageIndex, setPageIndex] = useState(0);
  const [pageAnimDir, setPageAnimDir] = useState<'right' | 'left' | 'fade'>('fade');
  const [pageDragX, setPageDragX] = useState(0);
  const [progressToast, setProgressToast] = useState<string | null>(null);
  const loggedPagesRef = useRef<Set<string>>(new Set());
  const mushafTouchRef = useRef<{ x: number; y: number } | null>(null);

  // Mishary Alafasy Per-Ayah Audio + Repeat Ayat State
  const audioRef = useRef<HTMLAudioElement | null>(null);
  const [activeAyahNum, setActiveAyahNum] = useState<number>(1);
  const [isPlaying, setIsPlaying] = useState(false);
  const [repeatMode, setRepeatMode] = useState<RepeatMode>(1);
  const [repeatPlayedCount, setRepeatPlayedCount] = useState(1);
  const [audioProgress, setAudioProgress] = useState(0);
  const [audioDuration, setAudioDuration] = useState(0);
  const [audioError, setAudioError] = useState<string | null>(null);

  const selectedMeta =
    SURAH_CATALOG.find((s) => s.number === selectedSurahNumber) ?? SURAH_CATALOG[0];
  const juzMeta =
    THIRTY_JUZ_META.find((j) => j.number === selectedMeta.juz) ?? THIRTY_JUZ_META[0];

  const mushafPages = useMemo(() => paginateAyahsForMushaf(ayahs), [ayahs]);
  const safePageIndex = Math.min(pageIndex, Math.max(0, mushafPages.length - 1));
  const currentPageAyahs = mushafPages[safePageIndex] ?? [];

  // Approximate traditional Madani/Indopak Mushaf page number
  const estimatedMushafPage = Math.min(
    604,
    Math.max(1, (selectedMeta.juz - 1) * 20 + safePageIndex + 1)
  );

  const filteredSurahs = useMemo(() => {
    const q = search.trim().toLowerCase();
    return SURAH_CATALOG.filter((s) => {
      if (onlyBookmarks && !bookmarkedSurahs.includes(s.number)) return false;
      if (!q) return true;
      return (
        s.englishName.toLowerCase().includes(q) ||
        s.name.includes(q) ||
        String(s.number) === q
      );
    });
  }, [search, onlyBookmarks, bookmarkedSurahs]);

  // Load Surah Ayat
  useEffect(() => {
    let cancelled = false;
    setPageIndex(0);
    setPageAnimDir('fade');
    setActiveAyahNum(1);
    setRepeatPlayedCount(1);
    setAudioError(null);

    const bundled = BUNDLED_SURAHS[selectedSurahNumber];
    if (bundled) {
      setAyahs(bundled);
      setLoadError(null);
      setLoading(false);
      return;
    }

    setLoading(true);
    setLoadError(null);
    fetch(
      `https://api.alquran.cloud/v1/surah/${selectedSurahNumber}/editions/quran-uthmani,en.sahih`
    )
      .then((res) => {
        if (!res.ok) throw new Error('Unable to load');
        return res.json();
      })
      .then((json) => {
        if (cancelled) return;
        const arabicEdition = json?.data?.[0]?.ayahs ?? [];
        const englishEdition = json?.data?.[1]?.ayahs ?? [];
        const merged: AyahItem[] = arabicEdition.map(
          (item: { numberInSurah: number; text: string }, idx: number) => ({
            numberInSurah: item.numberInSurah,
            arabic: item.text,
            translation: englishEdition[idx]?.text ?? '',
          })
        );
        setAyahs(merged);
        setLoading(false);
      })
      .catch(() => {
        if (cancelled) return;
        setLoading(false);
        setLoadError('Live Surah text unavailable offline. Open Al-Fatihah or Qul Surahs.');
        setAyahs([]);
      });

    return () => {
      cancelled = true;
    };
  }, [selectedSurahNumber]);

  // Stop audio when switching Surah
  useEffect(() => {
    if (audioRef.current) {
      audioRef.current.pause();
      audioRef.current.currentTime = 0;
    }
    setIsPlaying(false);
    setAudioProgress(0);
    setAudioDuration(0);
  }, [selectedSurahNumber]);

  const ayahAudioUrl = `https://everyayah.com/data/Alafasy_128kbps/${pad3(
    selectedSurahNumber
  )}${pad3(Math.max(1, activeAyahNum))}.mp3`;

  // Sync audio playback when activeAyahNum changes while playing
  useEffect(() => {
    const audio = audioRef.current;
    if (!audio) return;
    audio.load();
    setAudioProgress(0);
    setAudioDuration(0);
    if (isPlaying) {
      audio
        .play()
        .then(() => setAudioError(null))
        .catch(() => {
          setIsPlaying(false);
          setAudioError('Tap Play to resume Mishary Alafasy recitation.');
        });
    }
  }, [ayahAudioUrl]);

  // Keep pageIndex synced with activeAyahNum when audio advances across pages
  useEffect(() => {
    if (mushafPages.length === 0) return;
    const ownerPage = mushafPages.findIndex((pg) =>
      pg.some((a) => a.numberInSurah === activeAyahNum)
    );
    if (ownerPage !== -1 && ownerPage !== safePageIndex) {
      setPageAnimDir(ownerPage > safePageIndex ? 'right' : 'left');
      setPageIndex(ownerPage);
    }
  }, [activeAyahNum]);

  const showToast = (msg: string) => {
    setProgressToast(msg);
    window.setTimeout(() => setProgressToast(null), 2400);
  };

  const recordPageCompleted = (surahNum: number, pIdx: number, versesInPage: number) => {
    const key = `${surahNum}-${pIdx}`;
    if (loggedPagesRef.current.has(key)) return;
    loggedPagesRef.current.add(key);
    onLogProgress(1, Math.max(1, versesInPage));
    showToast(`+1 Page (${versesInPage} ayat) added to Daily Target & Khatm ✓`);
  };

  const goToNextPage = () => {
    if (autoTrackOnSlide && currentPageAyahs.length > 0) {
      recordPageCompleted(selectedSurahNumber, safePageIndex, currentPageAyahs.length);
    }
    if (safePageIndex < mushafPages.length - 1) {
      setPageAnimDir('right');
      setPageIndex(safePageIndex + 1);
    } else if (selectedSurahNumber < 114) {
      setPageAnimDir('right');
      onSelectSurah(selectedSurahNumber + 1);
    } else {
      showToast('You reached the end of the Holy Qur’an! MashaAllah!');
    }
  };

  const goToPrevPage = () => {
    if (safePageIndex > 0) {
      setPageAnimDir('left');
      setPageIndex(safePageIndex - 1);
    } else if (selectedSurahNumber > 1) {
      setPageAnimDir('left');
      onSelectSurah(selectedSurahNumber - 1);
    }
  };

  // Mushaf Box Touch Swipe (stops propagation so outer App tab swipe doesn't trigger)
  const handleMushafTouchStart = (e: React.TouchEvent<HTMLDivElement>) => {
    e.stopPropagation();
    if (e.touches.length !== 1) return;
    mushafTouchRef.current = { x: e.touches[0].clientX, y: e.touches[0].clientY };
    setPageDragX(0);
  };

  const handleMushafTouchMove = (e: React.TouchEvent<HTMLDivElement>) => {
    e.stopPropagation();
    const start = mushafTouchRef.current;
    if (!start || e.touches.length !== 1) return;
    const dx = e.touches[0].clientX - start.x;
    const dy = e.touches[0].clientY - start.y;
    if (Math.abs(dx) > 10 && Math.abs(dx) > Math.abs(dy) * 1.15) {
      setPageDragX(Math.max(-56, Math.min(56, dx * 0.38)));
    }
  };

  const handleMushafTouchEnd = (e: React.TouchEvent<HTMLDivElement>) => {
    e.stopPropagation();
    const start = mushafTouchRef.current;
    mushafTouchRef.current = null;
    setPageDragX(0);
    if (!start || e.changedTouches.length !== 1) return;
    const dx = e.changedTouches[0].clientX - start.x;
    const dy = e.changedTouches[0].clientY - start.y;
    if (Math.abs(dx) < 42 || Math.abs(dx) < Math.abs(dy) * 1.2) return;

    // Swipe left -> Next page; Swipe right -> Previous page
    if (dx < 0) {
      goToNextPage();
    } else {
      goToPrevPage();
    }
  };

  const togglePlayAudio = () => {
    const audio = audioRef.current;
    if (!audio) return;
    if (isPlaying) {
      audio.pause();
      setIsPlaying(false);
    } else {
      setAudioError(null);
      audio
        .play()
        .then(() => setIsPlaying(true))
        .catch(() => {
          setIsPlaying(false);
          setAudioError('Audio stream unavailable right now. Check connection and try again.');
        });
    }
  };

  const handleAudioEnded = () => {
    const audio = audioRef.current;
    if (!audio) return;

    // Infinite repeat on current Ayah
    if (repeatMode === 0) {
      audio.currentTime = 0;
      setRepeatPlayedCount((c) => c + 1);
      void audio.play().catch(() => setIsPlaying(false));
      return;
    }

    // Finite repeat (2x, 3x, 5x) on current Ayah
    if (repeatPlayedCount < repeatMode) {
      audio.currentTime = 0;
      setRepeatPlayedCount((c) => c + 1);
      void audio.play().catch(() => setIsPlaying(false));
      return;
    }

    // Advance to next Ayah in Surah
    setRepeatPlayedCount(1);
    const maxAyah = ayahs.length || selectedMeta.ayahCount;
    if (activeAyahNum < maxAyah) {
      setActiveAyahNum((prev) => prev + 1);
    } else {
      setIsPlaying(false);
    }
  };

  const playSpecificAyah = (ayahNumber: number) => {
    setActiveAyahNum(ayahNumber);
    setRepeatPlayedCount(1);
    setIsPlaying(true);
    setAudioError(null);
  };

  const formatTime = (sec: number) => {
    if (!Number.isFinite(sec) || sec <= 0) return '0:00';
    const m = Math.floor(sec / 60);
    const s = Math.floor(sec % 60);
    return `${m}:${s < 10 ? '0' : ''}${s}`;
  };

  const handleManualLogPage = () => {
    const count = Math.max(5, currentPageAyahs.length || 10);
    onLogProgress(1, count);
    showToast(`+1 Page (${count} ayat) added to Daily Target & Khatm ✓`);
  };

  const isBookmarked = bookmarkedSurahs.includes(selectedSurahNumber);
  const dailyPct = Math.min(100, Math.round((todayPagesLogged / Math.max(1, dailyGoalPages)) * 100));
  const khatmPct = Math.min(100, Math.round((pagesCompletedTotal / 604) * 100));

  const pageSlideClass =
    pageAnimDir === 'right'
      ? 'page-slide-from-right'
      : pageAnimDir === 'left'
        ? 'page-slide-from-left'
        : 'page-slide-fade';

  return (
    <div className="space-y-3.5 lg:space-y-0 lg:grid lg:grid-cols-12 lg:gap-5 lg:items-start">
      {/* Left Sidebar (Mobile top / Desktop sticky left): Surah Picker, Mishary Audio + Repeat Ayat, Daily & Khatm Progress */}
      <div className="space-y-3.5 lg:col-span-4 lg:sticky lg:top-6">
        {/* Surah Selector + Quick Actions */}
        <div className="al-card rounded-[24px] p-3.5 md:p-4 space-y-3">
          <button
            type="button"
            onClick={() => setPickerOpen((prev) => !prev)}
            className="w-full flex items-center justify-between gap-2 text-left cursor-pointer"
          >
            <div className="min-w-0">
              <div className="text-[11px] text-[#D9C293]">
                Surah {selectedMeta.number} of 114 • Juz {selectedMeta.juz} •{' '}
                {selectedMeta.ayahCount} Ayat
              </div>
              <div className="flex items-baseline gap-2 mt-0.5">
                <span className="font-display text-lg font-medium text-[#F5F2E8] truncate">
                  {selectedMeta.englishName}
                </span>
                <span className="font-arabic text-xl text-[#E6D4AA] shrink-0">
                  {selectedMeta.name}
                </span>
              </div>
            </div>
            <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
              {pickerOpen ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
            </span>
          </button>

          {pickerOpen && (
            <div className="pt-2 border-t border-[#E2DBC4]/16 space-y-2.5">
              <div className="flex items-center gap-2">
                <div className="flex-1 al-pill-row rounded-full px-3 h-10 flex items-center gap-2">
                  <Search className="w-3.5 h-3.5 text-[#EFE7D0] shrink-0" />
                  <input
                    type="text"
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    placeholder="Find Surah..."
                    className="w-full bg-transparent text-xs text-[#F5F2E8] placeholder:text-[#9CB0A4] focus:outline-none"
                  />
                </div>
                <button
                  type="button"
                  onClick={() => setOnlyBookmarks((prev) => !prev)}
                  className={`h-10 px-3 rounded-full text-[11px] font-medium cursor-pointer ${
                    onlyBookmarks ? 'al-btn-cream' : 'al-btn-outline'
                  }`}
                >
                  Saved ({bookmarkedSurahs.length})
                </button>
              </div>

              <div className="max-h-[220px] overflow-y-auto space-y-1 pr-0.5">
                {filteredSurahs.map((s) => (
                  <button
                    key={s.number}
                    type="button"
                    onClick={() => {
                      onSelectSurah(s.number);
                      setPickerOpen(false);
                    }}
                    className={`w-full flex items-center justify-between px-3 py-2 rounded-2xl text-left cursor-pointer ${
                      s.number === selectedSurahNumber
                        ? 'bg-[#EFE7D0] text-[#082015]'
                        : 'hover:bg-[#EFE7D0]/10 text-[#F5F2E8]'
                    }`}
                  >
                    <span className="text-xs font-medium">
                      {s.number}. {s.englishName}
                    </span>
                    <span className="font-arabic text-base">{s.name}</span>
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Mishary Alafasy Per-Ayah Audio + Repeat Ayat Player */}
          <div className="al-card-inner rounded-[20px] p-3 space-y-2.5">
            <audio
              ref={audioRef}
              src={ayahAudioUrl}
              preload="none"
              onTimeUpdate={(e) => setAudioProgress(e.currentTarget.currentTime)}
              onLoadedMetadata={(e) => setAudioDuration(e.currentTarget.duration)}
              onEnded={handleAudioEnded}
              onError={() => {
                if (isPlaying) {
                  setIsPlaying(false);
                  setAudioError('Unable to load Ayah audio. Check your connection.');
                }
              }}
            />

            <div className="flex items-center justify-between gap-2">
              <span className="text-[11px] font-semibold text-[#EFE7D0] inline-flex items-center gap-1.5 truncate">
                <Volume2 className="w-3.5 h-3.5 shrink-0" />
                <span className="truncate">Mishary Alafasy • Ayah {activeAyahNum}</span>
              </span>
              <span className="font-mono-num text-[10px] text-[#A9B8AF] shrink-0">
                {formatTime(audioProgress)} / {formatTime(audioDuration)}
              </span>
            </div>

            <div className="flex items-center gap-2">
              <button
                type="button"
                aria-label="Previous Ayah"
                disabled={activeAyahNum <= 1}
                onClick={() => {
                  setRepeatPlayedCount(1);
                  setActiveAyahNum((a) => Math.max(1, a - 1));
                }}
                className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] disabled:opacity-40 cursor-pointer shrink-0"
              >
                <SkipBack className="w-3.5 h-3.5" />
              </button>

              <button
                type="button"
                onClick={togglePlayAudio}
                aria-label={isPlaying ? 'Pause recitation' : 'Play recitation'}
                className="w-10 h-10 rounded-full al-btn-cream flex items-center justify-center shrink-0 cursor-pointer"
              >
                {isPlaying ? <Pause className="w-4 h-4" /> : <Play className="w-4 h-4 ml-0.5" />}
              </button>

              <button
                type="button"
                aria-label="Next Ayah"
                disabled={activeAyahNum >= (ayahs.length || selectedMeta.ayahCount)}
                onClick={() => {
                  setRepeatPlayedCount(1);
                  setActiveAyahNum((a) => Math.min(ayahs.length || selectedMeta.ayahCount, a + 1));
                }}
                className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] disabled:opacity-40 cursor-pointer shrink-0"
              >
                <SkipForward className="w-3.5 h-3.5" />
              </button>

              <input
                type="range"
                aria-label="Audio progress"
                min={0}
                max={audioDuration || 100}
                value={audioProgress}
                onChange={(e) => {
                  const next = Number(e.target.value);
                  if (audioRef.current) audioRef.current.currentTime = next;
                  setAudioProgress(next);
                }}
                className="flex-1 accent-[#EFE7D0] cursor-pointer"
              />
            </div>

            {/* Repeat Ayat Selector */}
            <div className="flex items-center justify-between gap-2 pt-1 border-t border-[#E2DBC4]/14">
              <span className="text-[10.5px] text-[#C8D4CC] inline-flex items-center gap-1 shrink-0">
                <Repeat className="w-3 h-3 text-[#EFE7D0]" />
                <span>
                  Repeat Ayat
                  {isPlaying && repeatMode !== 1
                    ? ` (${repeatPlayedCount}/${repeatMode === 0 ? '∞' : repeatMode})`
                    : ''}
                </span>
              </span>
              <div className="flex items-center gap-1">
                {([1, 2, 3, 5, 0] as RepeatMode[]).map((mode) => (
                  <button
                    key={mode}
                    type="button"
                    onClick={() => {
                      setRepeatMode(mode);
                      setRepeatPlayedCount(1);
                    }}
                    className={`h-6 px-2 rounded-full font-mono-num text-[10px] font-semibold cursor-pointer ${
                      repeatMode === mode ? 'al-btn-cream' : 'al-btn-outline'
                    }`}
                  >
                    {mode === 0 ? '∞' : `${mode}x`}
                  </button>
                ))}
              </div>
            </div>

            {audioError && (
              <div className="text-[10.5px] text-[#F5B7B1]">{audioError}</div>
            )}
          </div>

          {/* Quick Controls: Save, English, Auto-Log + Manual +1 Page */}
          <div className="flex flex-wrap items-center gap-1.5">
            <button
              type="button"
              onClick={() => onToggleBookmark(selectedSurahNumber)}
              className={`h-8 px-3 rounded-full text-[11px] font-medium flex items-center gap-1 cursor-pointer ${
                isBookmarked ? 'al-btn-cream' : 'al-btn-outline'
              }`}
            >
              <Bookmark className={`w-3 h-3 ${isBookmarked ? 'fill-current' : ''}`} />
              <span>{isBookmarked ? 'Saved' : 'Save'}</span>
            </button>
            <button
              type="button"
              onClick={() => setShowTranslation((prev) => !prev)}
              className={`h-8 px-3 rounded-full text-[11px] font-medium cursor-pointer ${
                showTranslation ? 'al-btn-cream' : 'al-btn-outline'
              }`}
            >
              English
            </button>
            <button
              type="button"
              onClick={() => setAutoTrackOnSlide((prev) => !prev)}
              className={`h-8 px-3 rounded-full text-[11px] font-medium cursor-pointer ${
                autoTrackOnSlide ? 'al-btn-cream' : 'al-btn-outline'
              }`}
            >
              {autoTrackOnSlide ? 'Auto-Track ✓' : 'Auto-Track Off'}
            </button>
            <button
              type="button"
              onClick={handleManualLogPage}
              className="ml-auto h-8 px-3 rounded-full al-btn-cream text-[11px] font-semibold flex items-center gap-1 cursor-pointer"
            >
              <Plus className="w-3 h-3" />
              <span>+1 Page</span>
            </button>
          </div>
        </div>

        {/* Daily Target & Khatamul Qur'an Live Progress Box */}
        <div className="al-card rounded-[24px] p-3.5 md:p-4 space-y-2.5">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2 text-xs font-semibold text-[#F5F2E8]">
              <BookOpen className="w-4 h-4 text-[#EFE7D0]" />
              <span>Daily Target &amp; Khatamul Qur’an</span>
            </div>
            <span className="al-chip rounded-full px-2.5 py-0.5 font-mono-num text-[10px]">
              {completedJuzCount}/30 Juz
            </span>
          </div>

          <div className="space-y-1">
            <div className="flex items-center justify-between text-[11px]">
              <span className="text-[#A9B8AF]">Daily Target</span>
              <span className="font-mono-num text-[#EFE7D0] font-medium">
                {todayPagesLogged} / {dailyGoalPages} pages ({dailyPct}%)
              </span>
            </div>
            <div className="h-2 rounded-full bg-[#041810] border border-[#E2DBC4]/20 overflow-hidden">
              <div
                className="h-full rounded-full bg-[#EFE7D0] transition-all duration-300"
                style={{ width: `${dailyPct}%` }}
              />
            </div>
          </div>

          <div className="space-y-1">
            <div className="flex items-center justify-between text-[11px]">
              <span className="text-[#A9B8AF]">Khatamul Qur’an Progress</span>
              <span className="font-mono-num text-[#5AE08A] font-medium">
                {pagesCompletedTotal} / 604 pages ({khatmPct}%)
              </span>
            </div>
            <div className="h-2 rounded-full bg-[#041810] border border-[#E2DBC4]/20 overflow-hidden">
              <div
                className="h-full rounded-full bg-[#38D36E] transition-all duration-300"
                style={{ width: `${khatmPct}%` }}
              />
            </div>
          </div>

          {progressToast && (
            <div className="rounded-xl bg-[#0A2C1D]/85 border border-[#38D36E]/55 px-3 py-1.5 text-[11px] text-[#5AE08A] flex items-center gap-1.5">
              <Check className="w-3.5 h-3.5 shrink-0" />
              <span>{progressToast}</span>
            </div>
          )}
        </div>
      </div>

      {/* Right Column: Classic Single-Page Mushaf Box (Slide Left/Right to Turn Pages) */}
      <div className="space-y-3 lg:col-span-8">
        {loading ? (
          <div className="al-card rounded-[24px] p-12 flex flex-col items-center gap-2 text-[#A9B8AF]">
            <Loader2 className="w-6 h-6 animate-spin text-[#EFE7D0]" />
            <p className="text-xs">Loading Surah {selectedMeta.englishName}...</p>
          </div>
        ) : loadError ? (
          <div className="al-card rounded-[24px] p-6 text-center space-y-3">
            <p className="text-xs text-[#F5F2E8]">{loadError}</p>
            <button
              type="button"
              onClick={() => onSelectSurah(1)}
              className="al-btn-cream rounded-full px-4 py-1.5 text-xs cursor-pointer"
            >
              Open Al-Fatihah
            </button>
          </div>
        ) : (
          <>
            {/* Classic Single-Page Mushaf Frame (matches Screenshot 2) */}
            <div
              onTouchStart={handleMushafTouchStart}
              onTouchMove={handleMushafTouchMove}
              onTouchEnd={handleMushafTouchEnd}
              onTouchCancel={() => {
                mushafTouchRef.current = null;
                setPageDragX(0);
              }}
              className="rounded-[20px] bg-[#FDFBF5] text-[#141414] p-2.5 sm:p-4 shadow-[0_14px_40px_rgba(0,0,0,0.55)] border border-[#D7CBB0] overflow-hidden select-none"
            >
              <div
                key={`${selectedSurahNumber}-${safePageIndex}`}
                className={pageSlideClass}
                style={
                  pageDragX !== 0
                    ? { transform: `translate3d(${pageDragX}px, 0, 0)`, transition: 'none' }
                    : undefined
                }
              >
                {/* Mushaf Top Margin Header: Surah Name Left | Arabic Page Number Center | Juz Name Right */}
                <div
                  className="flex items-center justify-between px-1.5 pb-1.5 font-arabic text-[15px] sm:text-[17px] font-semibold text-[#1E1E1E]"
                  dir="ltr"
                >
                  <span className="truncate">
                    {selectedMeta.name} {toArabicNumeral(selectedMeta.number)}
                  </span>
                  <span className="font-arabic text-[16px] sm:text-[18px] tracking-wide px-2">
                    {toArabicNumeral(estimatedMushafPage)}
                  </span>
                  <span className="truncate text-right" dir="rtl">
                    {juzMeta.arabicName} {toArabicNumeral(juzMeta.number)}
                  </span>
                </div>

                {/* Double-Line Traditional Mushaf Page Box */}
                <div className="border-[2.5px] border-[#1A1A1A] p-[3px] bg-[#FFFDF8]">
                  <div className="border border-[#1A1A1A] px-3 py-3 sm:px-5 sm:py-4 min-h-[430px] sm:min-h-[500px] flex flex-col justify-between">
                    <div>
                      {safePageIndex === 0 &&
                        selectedSurahNumber !== 1 &&
                        selectedSurahNumber !== 9 && (
                          <div
                            className="text-center pb-2.5 mb-2.5 border-b border-[#1A1A1A]/35 font-quran text-[22px] sm:text-[26px] text-[#141414]"
                            dir="rtl"
                          >
                            بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ
                          </div>
                        )}

                      {/* Ruled Mushaf Script Lines (Tap any Ayah to play Mishary audio) */}
                      <div
                        dir="rtl"
                        className="font-quran text-right text-[23px] sm:text-[28px] leading-[2.35] text-[#111111] tracking-normal"
                        style={{
                          backgroundImage:
                            'repeating-linear-gradient(to bottom, transparent 0px, transparent calc(2.35em - 1px), rgba(26,26,26,0.22) calc(2.35em - 1px), rgba(26,26,26,0.22) 2.35em)',
                        }}
                      >
                        {currentPageAyahs.map((ayah) => {
                          const isActiveAyah = ayah.numberInSurah === activeAyahNum;
                          return (
                            <span
                              key={ayah.numberInSurah}
                              onClick={() => playSpecificAyah(ayah.numberInSurah)}
                              role="button"
                              tabIndex={0}
                              onKeyDown={(e) => {
                                if (e.key === 'Enter' || e.key === ' ') {
                                  e.preventDefault();
                                  playSpecificAyah(ayah.numberInSurah);
                                }
                              }}
                              title={`Play Ayah ${ayah.numberInSurah} (Mishary Alafasy)`}
                              className={`cursor-pointer rounded px-1 transition-colors ${
                                isActiveAyah
                                  ? 'bg-[#EFE2BC] text-[#082015]'
                                  : 'hover:bg-[#F4ECDA]/80'
                              }`}
                            >
                              {ayah.arabic}{' '}
                              <span
                                className={`inline-flex items-center justify-center w-6 h-6 sm:w-7 sm:h-7 rounded-full border-[1.5px] text-[12px] sm:text-[13px] font-arabic mx-1 align-middle leading-none ${
                                  isActiveAyah
                                    ? 'border-[#0B6E3A] bg-[#0B6E3A] text-white'
                                    : 'border-[#B92B27] text-[#1B1B1B] bg-[#FFFDF8]'
                                }`}
                              >
                                {toArabicNumeral(ayah.numberInSurah)}
                              </span>{' '}
                            </span>
                          );
                        })}
                      </div>
                    </div>

                    {/* Subtle Footer Reference inside Mushaf Box */}
                    <div className="pt-3 mt-3 border-t border-[#1A1A1A]/25 flex items-center justify-between text-[10.5px] text-[#4A4A4A]">
                      <span>
                        {selectedMeta.englishName} • Page {safePageIndex + 1} of{' '}
                        {Math.max(1, mushafPages.length)}
                      </span>
                      <span className="font-arabic text-xs text-[#222222]" dir="rtl">
                        مَنزِل {toArabicNumeral(Math.min(7, Math.ceil(selectedMeta.juz / 4.3)))}
                      </span>
                    </div>
                  </div>
                </div>

                {/* Bottom Tajweed Waqf Legend Bar (matching Screenshot 2) */}
                <div className="grid grid-cols-3 gap-1.5 pt-2.5 text-center" dir="ltr">
                  <div className="rounded-lg border border-[#1E8E4E] bg-[#F2FBF5] px-1.5 py-1">
                    <div className="font-arabic text-[11px] font-bold text-[#146C38] leading-tight">
                      لا صل صلے
                    </div>
                    <div className="text-[8.5px] sm:text-[9.5px] font-bold tracking-tight text-[#111111] uppercase">
                      DO NOT STOP
                    </div>
                  </div>
                  <div className="rounded-lg border border-[#E58A28] bg-[#FFF8F0] px-1.5 py-1">
                    <div className="font-arabic text-[11px] font-bold text-[#C26A0E] leading-tight">
                      ز ص ق قف وقفة
                    </div>
                    <div className="text-[8.5px] sm:text-[9.5px] font-bold tracking-tight text-[#111111] uppercase">
                      STOP WHEN NECESSARY
                    </div>
                  </div>
                  <div className="rounded-lg border border-[#C62828] bg-[#FFF3F3] px-1.5 py-1">
                    <div className="font-arabic text-[11px] font-bold text-[#A51D1D] leading-tight">
                      ه م ط ج
                    </div>
                    <div className="text-[8.5px] sm:text-[9.5px] font-bold tracking-tight text-[#111111] uppercase">
                      STOP
                    </div>
                  </div>
                </div>
              </div>
            </div>

            {/* Slide / Page Navigation Bar */}
            <div className="al-card rounded-[22px] p-2.5 flex items-center justify-between gap-2">
              <button
                type="button"
                onClick={goToPrevPage}
                disabled={safePageIndex === 0 && selectedSurahNumber <= 1}
                className="al-btn-outline rounded-full h-10 px-3.5 text-xs font-medium inline-flex items-center gap-1 disabled:opacity-40 cursor-pointer"
              >
                <ChevronLeft className="w-4 h-4" />
                <span>Prev</span>
              </button>

              <div className="text-center min-w-0">
                <div className="text-xs font-semibold text-[#F5F2E8] font-mono-num">
                  Page {safePageIndex + 1} / {Math.max(1, mushafPages.length)}
                </div>
                <div className="text-[10px] text-[#A9B8AF] truncate">
                  Slide left/right on page • Tap Ayah to listen
                </div>
              </div>

              <button
                type="button"
                onClick={goToNextPage}
                className="al-btn-cream rounded-full h-10 px-3.5 text-xs font-semibold inline-flex items-center gap-1 cursor-pointer"
              >
                <span>
                  {safePageIndex < mushafPages.length - 1 ? 'Next Page' : 'Next Surah'}
                </span>
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>

            {/* Optional English Translation Box */}
            {showTranslation && currentPageAyahs.length > 0 && (
              <div className="al-card rounded-[24px] p-4 space-y-2.5">
                <div className="text-[11px] uppercase tracking-[0.1em] text-[#D9C293] font-semibold">
                  English Translation (Page {safePageIndex + 1})
                </div>
                <div className="space-y-2">
                  {currentPageAyahs.map((ayah) => (
                    <div
                      key={`tr-${ayah.numberInSurah}`}
                      className={`rounded-2xl px-3 py-2 text-xs leading-relaxed ${
                        ayah.numberInSurah === activeAyahNum
                          ? 'bg-[#123727]/85 border border-[#EFE7D0]/45 text-[#F5F2E8]'
                          : 'al-card-inner text-[#C8D4CC]'
                      }`}
                    >
                      <span className="font-mono-num font-semibold text-[#EFE7D0] mr-1.5">
                        {ayah.numberInSurah}.
                      </span>
                      {ayah.translation || 'Translation available online.'}
                    </div>
                  ))}
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}
