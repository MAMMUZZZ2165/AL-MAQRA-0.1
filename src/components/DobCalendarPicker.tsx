import { useMemo, useState } from 'react';
import { Calendar, ChevronLeft, ChevronRight, X } from 'lucide-react';

const MONTHS = [
  'January',
  'February',
  'March',
  'April',
  'May',
  'June',
  'July',
  'August',
  'September',
  'October',
  'November',
  'December',
];

const WEEKDAYS = ['Su', 'Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa'];

function parseIsoDate(value: string): { year: number; month: number; day: number } {
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec((value || '').trim());
  if (match) {
    const year = Math.max(1930, Math.min(2026, Number(match[1])));
    const month = Math.max(0, Math.min(11, Number(match[2]) - 1));
    const maxDay = new Date(year, month + 1, 0).getDate();
    const day = Math.max(1, Math.min(maxDay, Number(match[3])));
    return { year, month, day };
  }
  return { year: 2004, month: 3, day: 5 };
}

function toIsoDate(year: number, month: number, day: number): string {
  const mm = String(month + 1).padStart(2, '0');
  const dd = String(day).padStart(2, '0');
  return `${year}-${mm}-${dd}`;
}

function formatReadableDate(value: string): string {
  const { year, month, day } = parseIsoDate(value);
  return `${String(day).padStart(2, '0')} ${MONTHS[month].slice(0, 3)} ${year}`;
}

interface DobCalendarPickerProps {
  label?: string;
  value: string;
  onChange: (isoDate: string) => void;
  containerClassName?: string;
}

export function DobCalendarPicker({
  label = 'Date of Birth',
  value,
  onChange,
  containerClassName = '',
}: DobCalendarPickerProps) {
  const [open, setOpen] = useState(false);
  const parsed = useMemo(() => parseIsoDate(value), [value]);
  const [viewYear, setViewYear] = useState(parsed.year);
  const [viewMonth, setViewMonth] = useState(parsed.month);

  const years = useMemo(() => {
    const list: number[] = [];
    for (let y = 2026; y >= 1935; y -= 1) {
      list.push(y);
    }
    return list;
  }, []);

  const openCalendar = () => {
    const p = parseIsoDate(value);
    setViewYear(p.year);
    setViewMonth(p.month);
    setOpen(true);
  };

  const daysInMonth = new Date(viewYear, viewMonth + 1, 0).getDate();
  const firstWeekday = new Date(viewYear, viewMonth, 1).getDay();

  const handlePrevMonth = () => {
    if (viewMonth === 0) {
      setViewMonth(11);
      setViewYear((y) => Math.max(1935, y - 1));
    } else {
      setViewMonth((m) => m - 1);
    }
  };

  const handleNextMonth = () => {
    if (viewMonth === 11) {
      setViewMonth(0);
      setViewYear((y) => Math.min(2026, y + 1));
    } else {
      setViewMonth((m) => m + 1);
    }
  };

  const handleSelectDay = (day: number) => {
    onChange(toIsoDate(viewYear, viewMonth, day));
    setOpen(false);
  };

  return (
    <>
      <div className={`relative ${containerClassName}`}>
        {label && (
          <span className="pointer-events-none absolute -top-2 left-3.5 z-10 px-1.5 text-[10.5px] font-medium text-[#C8D4CC] bg-[#041810]/95 rounded">
            {label}
          </span>
        )}
        <button
          type="button"
          onClick={openCalendar}
          aria-label="Choose Date of Birth from Calendar"
          className="w-full h-12 rounded-[16px] bg-[#041810]/65 border border-[#E2DBC4]/45 px-3.5 flex items-center justify-between gap-2 text-left text-[13px] text-[#F5F2E8] hover:border-[#EFE7D0]/85 transition-colors cursor-pointer"
        >
          <span className="font-mono-num truncate">{formatReadableDate(value)}</span>
          <Calendar className="w-4 h-4 text-[#EFE7D0] shrink-0" />
        </button>
      </div>

      {open && (
        <div
          className="fixed inset-0 z-50 bg-[#010A06]/82 backdrop-blur-sm flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
          aria-label="Select Date of Birth"
          onClick={() => setOpen(false)}
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="al-card rounded-[26px] overflow-hidden w-full max-w-[350px] border border-[#E2DBC4]/55 page-slide-fade"
          >
            {/* Header */}
            <div className="bg-[#051B12] px-4 py-3.5 flex items-center justify-between border-b border-[#E2DBC4]/18">
              <div>
                <div className="text-[10.5px] uppercase tracking-[0.14em] text-[#D9C293] font-medium">
                  Date of Birth
                </div>
                <div className="font-display text-base font-semibold text-[#F5F2E8]">
                  {formatReadableDate(value)}
                </div>
              </div>
              <button
                type="button"
                onClick={() => setOpen(false)}
                aria-label="Close calendar"
                className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            {/* Easy Month + Year Dropdowns & Prev/Next */}
            <div className="bg-[#082015]/95 p-4 space-y-3.5">
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={handlePrevMonth}
                  aria-label="Previous month"
                  className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0 cursor-pointer"
                >
                  <ChevronLeft className="w-4 h-4" />
                </button>

                <select
                  aria-label="Select birth month"
                  value={viewMonth}
                  onChange={(e) => setViewMonth(Number(e.target.value))}
                  className="flex-1 h-9 rounded-xl bg-[#041810] border border-[#E2DBC4]/45 px-2.5 text-xs font-medium text-[#F5F2E8] focus:outline-none focus:border-[#EFE7D0]"
                >
                  {MONTHS.map((m, idx) => (
                    <option key={m} value={idx} className="bg-[#041810] text-[#F5F2E8]">
                      {m}
                    </option>
                  ))}
                </select>

                <select
                  aria-label="Select birth year"
                  value={viewYear}
                  onChange={(e) => setViewYear(Number(e.target.value))}
                  className="w-[84px] h-9 rounded-xl bg-[#041810] border border-[#E2DBC4]/45 px-2 text-xs font-mono-num font-medium text-[#F5F2E8] focus:outline-none focus:border-[#EFE7D0]"
                >
                  {years.map((y) => (
                    <option key={y} value={y} className="bg-[#041810] text-[#F5F2E8]">
                      {y}
                    </option>
                  ))}
                </select>

                <button
                  type="button"
                  onClick={handleNextMonth}
                  aria-label="Next month"
                  className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0 cursor-pointer"
                >
                  <ChevronRight className="w-4 h-4" />
                </button>
              </div>

              {/* Weekday Headers */}
              <div className="grid grid-cols-7 gap-1 text-center text-[10.5px] font-medium text-[#9CB0A4]">
                {WEEKDAYS.map((wd) => (
                  <div key={wd} className="py-1">
                    {wd}
                  </div>
                ))}
              </div>

              {/* Days Grid */}
              <div className="grid grid-cols-7 gap-1">
                {Array.from({ length: firstWeekday }).map((_, idx) => (
                  <div key={`pad-${idx}`} className="h-9" />
                ))}
                {Array.from({ length: daysInMonth }, (_, i) => i + 1).map((day) => {
                  const selected =
                    parsed.year === viewYear && parsed.month === viewMonth && parsed.day === day;
                  return (
                    <button
                      key={day}
                      type="button"
                      onClick={() => handleSelectDay(day)}
                      className={`h-9 rounded-full text-xs font-mono-num flex items-center justify-center cursor-pointer transition-colors ${
                        selected
                          ? 'al-btn-cream font-semibold'
                          : 'text-[#F5F2E8] hover:bg-[#173B2B]'
                      }`}
                    >
                      {day}
                    </button>
                  );
                })}
              </div>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
