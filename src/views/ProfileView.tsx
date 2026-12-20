import React, { useEffect, useState } from 'react';
import {
  AlarmClock,
  BellRing,
  Check,
  ChevronRight,
  Globe,
  Pencil,
  User,
  Volume2,
  X,
} from 'lucide-react';
import { AlMaqraPersistedState, UserProfileState } from '../hooks/useAlMaqraState';
import { NavTabId } from '../components/NavigationChrome';
import { CreamToggle, OutlinedInput, OutlinedSelect } from '../components/OutlinedField';
import { DobCalendarPicker } from '../components/DobCalendarPicker';
import { TRUSTED_COUNTRIES } from '../data/catalog';

interface ProfileViewProps {
  state: AlMaqraPersistedState;
  completedJuzCount: number;
  onUpdateProfile: (patch: Partial<UserProfileState>) => void;
  onNavigate: (tab: NavTabId) => void;
}

const WEEK_DAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'] as const;

function parse24HourTime(hhmm: string): { hour12: number; minute: number; period: 'AM' | 'PM' } {
  const [hRaw, mRaw] = (hhmm || '06:30').split(':');
  const h24 = Math.max(0, Math.min(23, Number(hRaw) || 6));
  const minute = Math.max(0, Math.min(59, Number(mRaw) || 30));
  const period: 'AM' | 'PM' = h24 >= 12 ? 'PM' : 'AM';
  const hour12 = h24 % 12 === 0 ? 12 : h24 % 12;
  return { hour12, minute, period };
}

function formatTo24Hour(hour12: number, minute: number, period: 'AM' | 'PM'): string {
  let h24 = hour12 % 12;
  if (period === 'PM') h24 += 12;
  return `${String(h24).padStart(2, '0')}:${String(minute).padStart(2, '0')}`;
}

function format12HourDisplay(hhmm: string): string {
  const { hour12, minute, period } = parse24HourTime(hhmm);
  return `${String(hour12).padStart(2, '0')}:${String(minute).padStart(2, '0')} ${period}`;
}

function playAlarmPreviewChime() {
  try {
    const AudioCtx =
      window.AudioContext ||
      (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return;
    const ctx = new AudioCtx();
    const notes = [523.25, 659.25, 783.99];
    notes.forEach((freq, idx) => {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(freq, ctx.currentTime + idx * 0.16);
      gain.gain.setValueAtTime(0.001, ctx.currentTime + idx * 0.16);
      gain.gain.exponentialRampToValueAtTime(0.14, ctx.currentTime + idx * 0.16 + 0.04);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + idx * 0.16 + 0.35);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start(ctx.currentTime + idx * 0.16);
      osc.stop(ctx.currentTime + idx * 0.16 + 0.38);
    });
  } catch {
    // ignore Web Audio errors on restricted devices
  }
}

export function ProfileView({
  state,
  completedJuzCount,
  onUpdateProfile,
  onNavigate,
}: ProfileViewProps) {
  const { profile } = state;
  const [showEditModal, setShowEditModal] = useState(false);
  const [showAlarmModal, setShowAlarmModal] = useState(false);
  const [savedToast, setSavedToast] = useState(false);

  const [nameDraft, setNameDraft] = useState(profile.name);
  const [phoneDraft, setPhoneDraft] = useState(profile.phone);
  const [genderDraft, setGenderDraft] = useState(profile.gender);
  const [countryDraft, setCountryDraft] = useState(profile.country);
  const [dobDraft, setDobDraft] = useState(profile.dateOfBirth || '2004-04-05');
  const [goalMinDraft, setGoalMinDraft] = useState(String(profile.dailyGoalMinutes));
  const [showProgressDraft, setShowProgressDraft] = useState(profile.showProgressToGroup);
  const [remindersDraft, setRemindersDraft] = useState(profile.dailyReminderEnabled);

  useEffect(() => {
    setNameDraft(profile.name);
    setPhoneDraft(profile.phone);
    setGenderDraft(profile.gender);
    setCountryDraft(profile.country);
    setDobDraft(profile.dateOfBirth || '2004-04-05');
    setGoalMinDraft(String(profile.dailyGoalMinutes));
    setShowProgressDraft(profile.showProgressToGroup);
    setRemindersDraft(profile.dailyReminderEnabled);
  }, [
    profile.name,
    profile.phone,
    profile.gender,
    profile.country,
    profile.dateOfBirth,
    profile.dailyGoalMinutes,
    profile.showProgressToGroup,
    profile.dailyReminderEnabled,
  ]);

  // Alarm Modal Draft State
  const initialParsed = parse24HourTime(profile.reminderTime);
  const [alarmHour, setAlarmHour] = useState(initialParsed.hour12);
  const [alarmMinute, setAlarmMinute] = useState(initialParsed.minute);
  const [alarmPeriod, setAlarmPeriod] = useState<'AM' | 'PM'>(initialParsed.period);
  const [alarmDays, setAlarmDays] = useState<string[]>(
    profile.reminderDays && profile.reminderDays.length > 0
      ? profile.reminderDays
      : [...WEEK_DAYS]
  );
  const [alarmLabel, setAlarmLabel] = useState(profile.reminderLabel || 'Daily Qur’an Wird');
  const [alarmSound, setAlarmSound] = useState(profile.reminderSound ?? true);

  const openEditModal = () => {
    setNameDraft(profile.name);
    setPhoneDraft(profile.phone);
    setGenderDraft(profile.gender);
    setCountryDraft(profile.country);
    setDobDraft(profile.dateOfBirth || '2004-04-05');
    setGoalMinDraft(String(profile.dailyGoalMinutes));
    setShowProgressDraft(profile.showProgressToGroup);
    setRemindersDraft(profile.dailyReminderEnabled);
    setSavedToast(false);
    setShowEditModal(true);
  };

  const openAlarmModal = () => {
    const parsed = parse24HourTime(profile.reminderTime);
    setAlarmHour(parsed.hour12);
    setAlarmMinute(parsed.minute);
    setAlarmPeriod(parsed.period);
    setAlarmDays(
      profile.reminderDays && profile.reminderDays.length > 0
        ? profile.reminderDays
        : [...WEEK_DAYS]
    );
    setAlarmLabel(profile.reminderLabel || 'Daily Qur’an Wird');
    setAlarmSound(profile.reminderSound ?? true);
    setShowAlarmModal(true);
  };

  const toggleAlarmDay = (day: string) => {
    setAlarmDays((prev) =>
      prev.includes(day) ? (prev.length > 1 ? prev.filter((d) => d !== day) : prev) : [...prev, day]
    );
  };

  const handleSaveAlarm = (e: React.FormEvent) => {
    e.preventDefault();
    const next24 = formatTo24Hour(alarmHour, alarmMinute, alarmPeriod);
    onUpdateProfile({
      reminderTime: next24,
      reminderDays: alarmDays,
      reminderLabel: alarmLabel.trim() || 'Daily Qur’an Wird',
      reminderSound: alarmSound,
      dailyReminderEnabled: true,
    });
    setRemindersDraft(true);
    setShowAlarmModal(false);
  };

  const handleSavePersonalInfo = (e: React.FormEvent) => {
    e.preventDefault();
    onUpdateProfile({
      name: nameDraft.trim() || profile.name,
      phone: phoneDraft.trim() || profile.phone,
      gender: genderDraft,
      country: countryDraft.trim() || profile.country,
      dateOfBirth: dobDraft || '2004-04-05',
      dailyGoalMinutes: Math.max(5, Math.min(240, Number(goalMinDraft) || 20)),
      showProgressToGroup: showProgressDraft,
      dailyReminderEnabled: remindersDraft,
    });
    setSavedToast(true);
    window.setTimeout(() => {
      setSavedToast(false);
      setShowEditModal(false);
    }, 650);
  };

  return (
    <div className="space-y-4 md:space-y-5 md:max-w-2xl md:mx-auto">
      {/* Clean & Minimal Top Profile Header Card */}
      <section className="al-card rounded-[24px] md:rounded-[28px] p-4 md:p-6 space-y-4">
        <div className="flex items-center justify-between gap-3">
          <div className="flex items-center gap-3.5 min-w-0">
            <div className="w-[58px] h-[58px] md:w-[64px] md:h-[64px] rounded-full p-1 border-2 border-[#EFE7D0]/85 bg-[#082015] overflow-hidden shrink-0">
              <img
                src={profile.photoUrl || '/assets/al_maqra_logo.png'}
                alt={profile.name}
                className="w-full h-full object-cover rounded-full"
                referrerPolicy="no-referrer"
              />
            </div>

            <div className="min-w-0 space-y-0.5">
              <h2 className="font-display text-[16px] md:text-[18px] font-medium text-[#F5F2E8] truncate">
                {profile.name}
              </h2>
              <p className="text-[11.5px] text-[#A9B8AF] truncate">{profile.email}</p>
            </div>
          </div>

          <button
            type="button"
            onClick={openEditModal}
            aria-label="Edit personal information"
            className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0 cursor-pointer hover:border-[#EFE7D0]/85"
          >
            <Pencil className="w-4 h-4" />
          </button>
        </div>

        {/* 3 Target / Progress Cards: Juz Done, Streak, Daily Goal */}
        <div className="grid grid-cols-3 gap-2">
          <button
            type="button"
            onClick={() => onNavigate('progress')}
            className="al-card-inner rounded-[16px] py-2.5 px-2 text-center cursor-pointer hover:border-[#EFE7D0]/65"
          >
            <div className="text-[10px] text-[#A9B8AF]">Juz Done</div>
            <div className="mt-0.5 font-display font-mono-num text-[14px] md:text-[15px] font-medium text-[#F5F2E8]">
              {completedJuzCount}/30
            </div>
          </button>

          <button
            type="button"
            onClick={() => onNavigate('progress')}
            className="al-card-inner rounded-[16px] py-2.5 px-2 text-center cursor-pointer hover:border-[#EFE7D0]/65"
          >
            <div className="text-[10px] text-[#A9B8AF]">Streak</div>
            <div className="mt-0.5 font-display font-mono-num text-[14px] md:text-[15px] font-medium text-[#F5F2E8]">
              {profile.streakDays} d
            </div>
          </button>

          <button
            type="button"
            onClick={openEditModal}
            className="al-card-inner rounded-[16px] py-2.5 px-2 text-center cursor-pointer hover:border-[#EFE7D0]/65"
          >
            <div className="text-[10px] text-[#A9B8AF]">Daily Goal</div>
            <div className="mt-0.5 font-display font-mono-num text-[14px] md:text-[15px] font-medium text-[#F5F2E8]">
              {profile.dailyGoalMinutes} m
            </div>
          </button>
        </div>
      </section>

      {/* Account Settings (Minimal — no exposed personal details or persistent Save Changes button) */}
      <section className="space-y-2.5">
        <h3 className="font-display text-[14.5px] font-medium text-[#F5F2E8] px-0.5">
          Account Settings
        </h3>

        <button
          type="button"
          onClick={openEditModal}
          className="w-full al-pill-row rounded-[22px] px-3.5 py-3 flex items-center justify-between gap-3 text-left cursor-pointer"
        >
          <div className="flex items-center gap-3 min-w-0">
            <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
              <User className="w-4 h-4" />
            </span>
            <div className="min-w-0">
              <div className="text-[13.5px] font-medium text-[#F5F2E8]">Personal Information</div>
            </div>
          </div>
          <ChevronRight className="w-4 h-4 text-[#EFE7D0]/80 shrink-0" />
        </button>

        <div className="al-pill-row rounded-[22px] px-3.5 py-3 flex items-center justify-between gap-3">
          <button
            type="button"
            onClick={openAlarmModal}
            className="flex items-center gap-3 min-w-0 flex-1 text-left cursor-pointer"
          >
            <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
              <AlarmClock className="w-4 h-4" />
            </span>
            <div className="min-w-0 flex items-center gap-2">
              <span className="text-[13.5px] font-medium text-[#F5F2E8]">Daily Reminder</span>
              <span className="al-chip rounded-full px-2 py-0.5 font-mono-num text-[10px]">
                {format12HourDisplay(profile.reminderTime)}
              </span>
            </div>
          </button>

          <CreamToggle
            checked={profile.dailyReminderEnabled}
            onChange={() =>
              onUpdateProfile({ dailyReminderEnabled: !profile.dailyReminderEnabled })
            }
            ariaLabel="Toggle Daily Reminder Alarm"
          />
        </div>
      </section>

      {/* Edit Personal Information Modal / Dialog (Save Changes appears ONLY here) */}
      {showEditModal && (
        <div
          className="fixed inset-0 z-50 bg-[#010A06]/82 backdrop-blur-sm flex items-center justify-center p-3.5 md:p-5"
          role="dialog"
          aria-modal="true"
          aria-label="Edit Personal Information"
        >
          <div className="al-card rounded-[28px] overflow-hidden w-full max-w-[388px] md:max-w-lg border border-[#E2DBC4]/55 max-h-[90vh] flex flex-col">
            <div className="bg-[#051B12] px-4 py-3.5 flex items-center justify-between border-b border-[#E2DBC4]/18 shrink-0">
              <div className="flex items-center gap-2.5">
                <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
                  <User className="w-4 h-4" />
                </span>
                <h3 className="font-display text-[15px] font-semibold text-[#F5F2E8]">
                  Personal Information
                </h3>
              </div>
              <button
                type="button"
                onClick={() => setShowEditModal(false)}
                aria-label="Close Personal Information"
                className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <form
              onSubmit={handleSavePersonalInfo}
              className="bg-[#082015]/95 p-4 md:p-5 space-y-4 overflow-y-auto"
            >
              <OutlinedInput
                label="Display Name"
                type="text"
                value={nameDraft}
                onChange={(e) => setNameDraft(e.target.value)}
                placeholder="Your full name"
              />

              <OutlinedInput
                label="WhatsApp / Phone Number"
                type="tel"
                value={phoneDraft}
                onChange={(e) => setPhoneDraft(e.target.value)}
                placeholder="Phone number"
                className="font-mono-num"
              />

              <div className="space-y-2">
                <div className="text-xs font-medium text-[#C8D4CC] px-0.5">Gender</div>
                <div className="grid grid-cols-2 gap-2.5">
                  {(['Male', 'Female'] as const).map((g) => {
                    const active = genderDraft === g;
                    return (
                      <button
                        key={g}
                        type="button"
                        onClick={() => setGenderDraft(g)}
                        className={`h-11 rounded-[16px] px-3.5 text-xs font-medium flex items-center gap-2 cursor-pointer transition-colors ${
                          active ? 'al-btn-cream' : 'al-btn-outline'
                        }`}
                      >
                        {active && (
                          <span className="w-4 h-4 rounded-full bg-[#082015] text-[#EFE7D0] flex items-center justify-center shrink-0">
                            <Check className="w-2.5 h-2.5" />
                          </span>
                        )}
                        <span>{g}</span>
                      </button>
                    );
                  })}
                </div>
              </div>

              <OutlinedSelect
                label="Country"
                value={countryDraft}
                onChange={(e) => setCountryDraft(e.target.value)}
                leftIcon={<Globe className="w-4 h-4" />}
              >
                {TRUSTED_COUNTRIES.map((c) => (
                  <option key={c.name} value={c.name} className="bg-[#041810] text-[#F5F2E8]">
                    {c.name}
                  </option>
                ))}
              </OutlinedSelect>

              <div className="grid grid-cols-12 gap-2.5">
                <DobCalendarPicker
                  label="Date of Birth"
                  value={dobDraft}
                  onChange={setDobDraft}
                  containerClassName="col-span-7"
                />
                <OutlinedInput
                  label="Daily Goal (min)"
                  type="number"
                  min={5}
                  max={240}
                  value={goalMinDraft}
                  onChange={(e) => setGoalMinDraft(e.target.value)}
                  containerClassName="col-span-5"
                  className="font-mono-num"
                />
              </div>

              <div className="space-y-3.5 pt-1">
                <div className="flex items-center justify-between gap-3">
                  <div className="min-w-0">
                    <div className="text-[13px] font-medium text-[#F5F2E8]">
                      Show progress in class groups
                    </div>
                    <div className="text-[11px] text-[#A9B8AF]">
                      Share your learning milestones with group members
                    </div>
                  </div>
                  <CreamToggle
                    checked={showProgressDraft}
                    onChange={() => setShowProgressDraft((v) => !v)}
                    ariaLabel="Show progress in class groups"
                  />
                </div>

                <div className="flex items-center justify-between gap-3">
                  <div className="min-w-0">
                    <div className="text-[13px] font-medium text-[#F5F2E8]">
                      Class &amp; Daily Wird Reminders
                    </div>
                    <div className="text-[11px] text-[#A9B8AF]">
                      Receive study and live class reminders
                    </div>
                  </div>
                  <CreamToggle
                    checked={remindersDraft}
                    onChange={() => setRemindersDraft((v) => !v)}
                    ariaLabel="Class and Daily Wird Reminders"
                  />
                </div>
              </div>

              <button
                type="submit"
                className="w-full al-btn-cream rounded-full h-12 text-[13px] cursor-pointer mt-2"
              >
                {savedToast ? 'Changes Saved ✓' : 'Save Changes'}
              </button>
            </form>
          </div>
        </div>
      )}

      {/* Alarm-Style Daily Reminder Editor Modal */}
      {showAlarmModal && (
        <div
          className="fixed inset-0 z-50 bg-[#010A06]/82 backdrop-blur-sm flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
          aria-label="Set Daily Reminder Alarm"
        >
          <form
            onSubmit={handleSaveAlarm}
            className="al-card rounded-[28px] overflow-hidden w-full max-w-[368px] border border-[#E2DBC4]/55"
          >
            <div className="bg-[#051B12] px-4 py-3.5 flex items-center justify-between border-b border-[#E2DBC4]/18">
              <div className="flex items-center gap-2.5">
                <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
                  <BellRing className="w-4 h-4" />
                </span>
                <div>
                  <h3 className="font-display text-[15px] font-semibold text-[#F5F2E8]">
                    Daily Reminder Alarm
                  </h3>
                  <p className="text-[10.5px] text-[#A9B8AF]">Set time, repeat days &amp; chime</p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setShowAlarmModal(false)}
                aria-label="Close alarm editor"
                className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="bg-[#082015]/95 p-4 space-y-4">
              {/* Large Alarm Digital Time Display + Step Controls */}
              <div className="al-card-inner rounded-[22px] p-4 space-y-3 text-center">
                <div className="flex items-center justify-center gap-2">
                  {/* Hour Picker */}
                  <div className="flex flex-col items-center gap-1">
                    <button
                      type="button"
                      onClick={() => setAlarmHour((h) => (h === 12 ? 1 : h + 1))}
                      className="w-10 h-7 rounded-full al-btn-outline text-xs font-bold cursor-pointer"
                    >
                      +
                    </button>
                    <div className="font-display font-mono-num text-3xl font-semibold text-[#F5F2E8] w-14">
                      {String(alarmHour).padStart(2, '0')}
                    </div>
                    <button
                      type="button"
                      onClick={() => setAlarmHour((h) => (h === 1 ? 12 : h - 1))}
                      className="w-10 h-7 rounded-full al-btn-outline text-xs font-bold cursor-pointer"
                    >
                      −
                    </button>
                  </div>

                  <div className="font-display text-3xl font-semibold text-[#EFE7D0] pb-1">:</div>

                  {/* Minute Picker */}
                  <div className="flex flex-col items-center gap-1">
                    <button
                      type="button"
                      onClick={() => setAlarmMinute((m) => (m + 5) % 60)}
                      className="w-10 h-7 rounded-full al-btn-outline text-xs font-bold cursor-pointer"
                    >
                      +
                    </button>
                    <div className="font-display font-mono-num text-3xl font-semibold text-[#F5F2E8] w-14">
                      {String(alarmMinute).padStart(2, '0')}
                    </div>
                    <button
                      type="button"
                      onClick={() => setAlarmMinute((m) => (m - 5 + 60) % 60)}
                      className="w-10 h-7 rounded-full al-btn-outline text-xs font-bold cursor-pointer"
                    >
                      −
                    </button>
                  </div>

                  {/* AM / PM Toggle */}
                  <div className="flex flex-col gap-1.5 pl-1">
                    {(['AM', 'PM'] as const).map((p) => (
                      <button
                        key={p}
                        type="button"
                        onClick={() => setAlarmPeriod(p)}
                        className={`w-12 h-9 rounded-xl text-xs font-semibold cursor-pointer ${
                          alarmPeriod === p ? 'al-btn-cream' : 'al-btn-outline'
                        }`}
                      >
                        {p}
                      </button>
                    ))}
                  </div>
                </div>

                {/* Quick Alarm Presets */}
                <div className="flex flex-wrap items-center justify-center gap-1.5 pt-1">
                  {[
                    { label: 'Fajr 5:30 AM', h: 5, m: 30, p: 'AM' as const },
                    { label: 'Morning 6:30 AM', h: 6, m: 30, p: 'AM' as const },
                    { label: 'Maghrib 6:45 PM', h: 6, m: 45, p: 'PM' as const },
                    { label: 'Isha 8:30 PM', h: 8, m: 30, p: 'PM' as const },
                  ].map((preset) => (
                    <button
                      key={preset.label}
                      type="button"
                      onClick={() => {
                        setAlarmHour(preset.h);
                        setAlarmMinute(preset.m);
                        setAlarmPeriod(preset.p);
                      }}
                      className="al-chip rounded-full px-2.5 py-1 text-[10px] hover:border-[#EFE7D0] cursor-pointer"
                    >
                      {preset.label}
                    </button>
                  ))}
                </div>
              </div>

              {/* Repeat Days */}
              <div className="space-y-1.5">
                <div className="text-[11px] font-medium text-[#C8D4CC] px-0.5">Repeat Alarm On</div>
                <div className="grid grid-cols-7 gap-1">
                  {WEEK_DAYS.map((day) => {
                    const active = alarmDays.includes(day);
                    return (
                      <button
                        key={day}
                        type="button"
                        onClick={() => toggleAlarmDay(day)}
                        className={`h-9 rounded-xl text-[10.5px] font-semibold cursor-pointer ${
                          active ? 'al-btn-cream' : 'al-btn-outline'
                        }`}
                      >
                        {day.slice(0, 2)}
                      </button>
                    );
                  })}
                </div>
              </div>

              <OutlinedInput
                label="Alarm Label"
                value={alarmLabel}
                onChange={(e) => setAlarmLabel(e.target.value)}
                placeholder="e.g. Daily Qur’an Wird"
              />

              {/* Alarm Chime Sound + Test Button */}
              <div className="al-card-inner rounded-2xl px-3.5 py-2.5 flex items-center justify-between gap-2">
                <div className="flex items-center gap-2 min-w-0">
                  <Volume2 className="w-4 h-4 text-[#EFE7D0] shrink-0" />
                  <div className="min-w-0">
                    <div className="text-xs font-medium text-[#F5F2E8]">Alarm Chime</div>
                    <button
                      type="button"
                      onClick={playAlarmPreviewChime}
                      className="text-[10.5px] text-[#5AE08A] hover:underline cursor-pointer"
                    >
                      Tap to test alarm sound
                    </button>
                  </div>
                </div>
                <CreamToggle
                  checked={alarmSound}
                  onChange={() => setAlarmSound((v) => !v)}
                  ariaLabel="Toggle Alarm Chime"
                />
              </div>

              <button
                type="submit"
                className="w-full al-btn-cream rounded-full h-11 text-xs font-semibold cursor-pointer"
              >
                Save Daily Alarm ({String(alarmHour).padStart(2, '0')}:
                {String(alarmMinute).padStart(2, '0')} {alarmPeriod})
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
