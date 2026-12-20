import React, { useMemo, useState } from 'react';
import {
  ArrowLeft,
  Award,
  BarChart3,
  Bell,
  BookOpen,
  Calendar,
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  Clipboard,
  ClipboardCheck,
  CreditCard,
  ExternalLink,
  FileSpreadsheet,
  FileText,
  GraduationCap,
  HelpCircle,
  LayoutGrid,
  Link2,
  LogIn,
  MessageSquare,
  MoonStar,
  Plus,
  RefreshCw,
  Settings,
  ShieldCheck,
  Sparkles,
  Trash2,
  UserCheck,
  UserPlus,
  Users,
  Video,
  X,
} from 'lucide-react';
import {
  AssessmentRecordItem,
  HalaqahGroup,
  LiveSessionItem,
  StaffRoleType,
  TeacherProfile,
} from '../data/catalog';
import { AcademyToggleKey, AlMaqraPersistedState, JuzEntry, JuzStatus } from '../hooks/useAlMaqraState';
import { NavTabId } from '../components/NavigationChrome';
import { CreamToggle, OutlinedInput, OutlinedTextarea } from '../components/OutlinedField';
import { WorkspaceSheetsHub } from '../components/WorkspaceSheetsHub';
import { clearWorkspaceToken, OFFICIAL_WORKSPACE_EMAIL } from '../lib/firebase';
import {
  createGoogleMeetSpace,
  getCreateMeetFallbackUrl,
  normalizeGoogleMeetUrl,
} from '../lib/googleWorkspace';
import { normalizeRazorpayPaymentLink } from '../lib/razorpay';

interface RoleDashboardsViewProps {
  role: 'admin' | 'hod' | 'teacher' | 'student';
  state: AlMaqraPersistedState;
  workspaceToken: string | null;
  workspaceEmail: string | null;
  onConnectWorkspaceHost: (
    preferredEmail?: string
  ) => Promise<{ email: string; accessToken: string }>;
  completedJuzCount: number;
  inProgressJuzCount: number;
  onBack: () => void;
  onNavigate: (tab: NavTabId) => void;
  onUpdateJuz: (juzNumber: number, entry: JuzEntry) => void;
  onToggleFeature: (key: AcademyToggleKey) => void;
  onUpdateRazorpayPaymentLink: (url: string) => void;
  onAddLiveSession: (session: Omit<LiveSessionItem, 'id' | 'seatsOpen' | 'roomCode'>) => void;
  onUpdateLiveSessionMeetLink?: (sessionId: string, meetLink: string) => boolean;
  onMarkAttendance: (sessionId: string) => void;
  onAddAssessment: (record: Omit<AssessmentRecordItem, 'id' | 'recordedAt'>) => void;
  onTogglePaymentStatus: (paymentId: string) => void;
  onAddTeacherNote: (title: string, body: string) => void;
  onAddOrUpdateStaffRole: (input: {
    name: string;
    email: string;
    role: Exclude<StaffRoleType, 'admin'>;
    specialization?: string;
  }) => void;
  onRemoveStaffRole: (email: string) => void;
  onAddTeacher: (input: {
    name: string;
    email?: string;
    role: string;
    specialty: string;
    experience: string;
    bio: string;
  }) => void;
  onRemoveTeacher: (teacherId: string) => void;
  onAddGroup: (input: {
    name: string;
    code: string;
    teacher: string;
    schedule: string;
    visibility: 'PUBLIC' | 'PRIVATE';
    section: 'MALE & FEMALE' | 'MALE' | 'FEMALE';
    description?: string;
  }) => void;
  onDeleteGroup: (groupId: string) => void;
  onToggleFeedbackStatus?: (feedbackId: string) => void;
}

const ADMIN_TABS = [
  { id: 'overview', label: 'Overview', icon: LayoutGrid },
  { id: 'google-sheets', label: 'Google Sheets', icon: FileSpreadsheet },
  { id: 'roles', label: 'Roles & Access', icon: ShieldCheck },
  { id: 'students', label: 'Students', icon: Users },
  { id: 'login-info', label: 'Login Info', icon: LogIn },
  { id: 'teachers', label: 'Teachers', icon: GraduationCap },
  { id: 'courses', label: 'Courses', icon: BookOpen },
  { id: 'groups', label: 'Groups', icon: Users },
  { id: 'live-classes', label: 'Live Classes', icon: Video },
  { id: 'enrollments', label: 'Admissions', icon: UserCheck },
  { id: 'payments', label: 'Payments', icon: CreditCard },
  { id: 'invitations', label: 'Invitations', icon: UserPlus },
  { id: 'attendance', label: 'Attendance', icon: ClipboardCheck },
  { id: 'assessments', label: 'Assessments', icon: HelpCircle },
  { id: 'certificates', label: 'Certificates', icon: Award },
  { id: 'notifications', label: 'Notifications', icon: Bell },
  { id: 'feedback', label: 'Feedback', icon: MessageSquare },
  { id: 'reports', label: 'Reports', icon: BarChart3 },
  { id: 'settings', label: 'Settings', icon: Settings },
] as const;

type AdminTabId = (typeof ADMIN_TABS)[number]['id'];

const HOD_TABS = [
  { id: 'overview', label: 'Overview', icon: LayoutGrid },
  { id: 'teachers', label: 'Teachers', icon: GraduationCap },
  { id: 'live-classes', label: 'Live Classes', icon: Video },
  { id: 'attendance', label: 'Attendance', icon: ClipboardCheck },
  { id: 'assessments', label: 'Assessments', icon: HelpCircle },
  { id: 'google-sheets', label: 'Google Sheets', icon: FileSpreadsheet },
] as const;

const TEACHER_TABS = [
  { id: 'overview', label: 'Overview', icon: LayoutGrid },
  { id: 'groups', label: 'My Groups', icon: Users },
  { id: 'live-classes', label: 'Live Classes', icon: Video },
  { id: 'assessments', label: 'Assessments', icon: HelpCircle },
] as const;

const STUDENT_TABS = [
  { id: 'progress', label: 'Progress' },
  { id: 'schedule', label: 'Schedule' },
  { id: 'tests', label: 'Tests' },
  { id: 'achievements', label: 'Achievements' },
  { id: 'notes', label: 'Notes' },
  { id: 'payments', label: 'Payments' },
] as const;

function ActivitySnapshotChart({
  students,
  courses,
  enrolled,
  groups,
  classes,
  pendingReviews,
}: {
  students: number;
  courses: number;
  enrolled: number;
  groups: number;
  classes: number;
  pendingReviews: number;
}) {
  const bars = [
    { label: 'Students', value: students, tone: 'bg-[#EFE7D0]' },
    { label: 'Courses', value: courses, tone: 'bg-[#D6BF8F]' },
    { label: 'Enrolled', value: enrolled, tone: 'bg-[#EFE7D0]' },
    { label: 'Groups', value: groups, tone: 'bg-[#D6BF8F]' },
    { label: 'Classes', value: classes, tone: 'bg-[#EFE7D0]' },
  ];
  const maxVal = Math.max(...bars.map((b) => b.value), 1);

  return (
    <section className="al-card rounded-[24px] p-4 md:p-5 space-y-4">
      <div>
        <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
          Academy Activity Snapshot
        </h3>
        <p className="text-[11px] text-[#A9B8AF] mt-0.5">
          Pending Enrollment Reviews: {pendingReviews}
        </p>
      </div>

      <div className="h-[195px] flex items-end justify-between gap-2.5 px-2 pt-3">
        {bars.map((bar) => {
          const pct = Math.max(12, Math.round((bar.value / maxVal) * 100));
          return (
            <div key={bar.label} className="flex-1 flex flex-col items-center gap-2 h-full justify-end">
              <div className="w-full max-w-[44px] flex-1 flex items-end">
                <div
                  className={`w-full rounded-[8px] ${bar.tone} transition-all duration-300`}
                  style={{ height: `${pct}%` }}
                />
              </div>
              <div className="text-center leading-tight">
                <div className="font-mono-num text-[11px] font-semibold text-[#F5F2E8]">
                  {bar.value}
                </div>
                <div className="text-[10px] text-[#A9B8AF]">{bar.label}</div>
              </div>
            </div>
          );
        })}
      </div>
    </section>
  );
}

function ScheduleLiveClassForm({
  groups,
  teachers,
  workspaceToken,
  workspaceEmail,
  onConnectWorkspaceHost,
  onAddLiveSession,
}: {
  groups: HalaqahGroup[];
  teachers: TeacherProfile[];
  workspaceToken: string | null;
  workspaceEmail: string | null;
  onConnectWorkspaceHost: (
    preferredEmail?: string
  ) => Promise<{ email: string; accessToken: string }>;
  onAddLiveSession: (session: Omit<LiveSessionItem, 'id' | 'seatsOpen' | 'roomCode'>) => void;
}) {
  const [title, setTitle] = useState('');
  const [teacher, setTeacher] = useState(teachers[0]?.name || 'Al Shaikh Salman');
  const [teacherEmail, setTeacherEmail] = useState(teachers[0]?.email || OFFICIAL_WORKSPACE_EMAIL);
  const [courseName, setCourseName] = useState('Tajweed Basics');
  const [mins, setMins] = useState('45');
  const [dateTime, setDateTime] = useState('Tomorrow • 8:30 PM IST');
  const [meetLink, setMeetLink] = useState('');
  const [isPrivate, setIsPrivate] = useState(false);
  const [targetGroupId, setTargetGroupId] = useState('');
  const [targetSection, setTargetSection] = useState<'All' | 'Male' | 'Female'>('All');
  const [sessionStatus, setSessionStatus] = useState<'Upcoming' | 'Ongoing'>('Upcoming');
  const [publishedToast, setPublishedToast] = useState(false);
  const [meetBusy, setMeetBusy] = useState(false);
  const [meetStatusText, setMeetStatusText] = useState<string | null>(null);
  const [meetErrorText, setMeetErrorText] = useState<string | null>(null);

  const handleCreateMeet = async () => {
    setMeetBusy(true);
    setMeetErrorText(null);
    setMeetStatusText(null);
    try {
      let token = workspaceToken;
      let hostEmail = workspaceEmail || OFFICIAL_WORKSPACE_EMAIL;
      if (!token) {
        const res = await onConnectWorkspaceHost(OFFICIAL_WORKSPACE_EMAIL);
        token = res.accessToken;
        hostEmail = res.email;
      }
      try {
        const space = await createGoogleMeetSpace(token);
        setMeetLink(space.meetingUri);
        setMeetStatusText(
          `Real Google Meet room created (${space.meetingCode || 'LIVE'}) via ${hostEmail}.`
        );
      } catch {
        // Retry once with a fresh OAuth token in case the cached token expired
        clearWorkspaceToken();
        const refreshed = await onConnectWorkspaceHost(OFFICIAL_WORKSPACE_EMAIL);
        const space = await createGoogleMeetSpace(refreshed.accessToken);
        setMeetLink(space.meetingUri);
        setMeetStatusText(
          `Real Google Meet room created (${space.meetingCode || 'LIVE'}) via ${refreshed.email}.`
        );
      }
    } catch (err) {
      setMeetErrorText(
        err instanceof Error
          ? `${err.message} You can also open meet.google.com/new below and paste the generated room URL.`
          : 'Could not auto-create Google Meet space. Open meet.google.com/new below and paste the room URL.'
      );
    } finally {
      setMeetBusy(false);
    }
  };

  const handlePasteLink = async () => {
    setMeetErrorText(null);
    try {
      const clip = await navigator.clipboard.readText();
      const normalized = normalizeGoogleMeetUrl(clip);
      if (normalized) {
        setMeetLink(normalized);
        setMeetStatusText(`Valid Google Meet room attached: ${normalized.split('/').pop()}`);
      } else {
        setMeetErrorText(
          'Copy a real Google Meet room link (e.g. https://meet.google.com/abc-defg-hij), or click Create Real Meet.'
        );
      }
    } catch {
      setMeetErrorText('Clipboard access blocked. Paste the Meet link directly into the box above.');
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setMeetErrorText(null);
    const trimmedLink = meetLink.trim();
    const validMeetLink = trimmedLink ? normalizeGoogleMeetUrl(trimmedLink) : '';
    if (trimmedLink && !validMeetLink) {
      setMeetErrorText(
        'Please enter a valid Google Meet room link (e.g. https://meet.google.com/abc-defg-hij) or leave blank to attach later.'
      );
      return;
    }

    const cleanTitle = title.trim() || `${courseName} Live Session`;
    onAddLiveSession({
      title: cleanTitle,
      instructor: teacher.trim() || 'Al Shaikh Salman',
      teacherEmail: teacherEmail.trim() || OFFICIAL_WORKSPACE_EMAIL,
      dayTime: dateTime.trim() || 'Tomorrow • 8:30 PM IST',
      track: courseName.trim() || 'Tajweed Basics',
      section:
        targetSection === 'Male'
          ? 'MALE'
          : targetSection === 'Female'
            ? 'FEMALE'
            : 'MALE & FEMALE',
      meetLink: validMeetLink || '',
      durationMins: Math.max(15, Number(mins) || 45),
      groupId: targetGroupId.trim() || '0100',
      isPrivate,
      status: sessionStatus,
      attendees: [],
      expectedCount: 1,
    });
    setTitle('');
    setMeetLink('');
    setMeetStatusText(null);
    setPublishedToast(true);
    window.setTimeout(() => setPublishedToast(false), 2600);
  };

  return (
    <form onSubmit={handleSubmit} className="al-card rounded-[24px] p-4 md:p-5 space-y-3.5">
      <div>
        <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
          Schedule Google Meet Live Class
        </h3>
        <p className="text-[11px] text-[#A9B8AF] mt-0.5 leading-relaxed">
          Permanent Host: maqra.official26@gmail.com • Auto-Attendance, Join &amp; Left Time.
        </p>
      </div>

      <OutlinedInput
        type="text"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        placeholder="Session Title"
      />

      <div className="grid grid-cols-2 gap-2.5">
        <OutlinedInput
          label="Teacher"
          type="text"
          value={teacher}
          onChange={(e) => setTeacher(e.target.value)}
        />
        <OutlinedInput
          type="email"
          value={teacherEmail}
          onChange={(e) => setTeacherEmail(e.target.value)}
          placeholder="Teacher Email"
        />
      </div>

      {teachers.length > 0 && (
        <div className="flex flex-wrap gap-1.5">
          {teachers.slice(0, 6).map((t) => (
            <button
              key={t.id}
              type="button"
              onClick={() => {
                setTeacher(t.name);
                if (t.email) setTeacherEmail(t.email);
              }}
              className={`h-7 px-2.5 rounded-full text-[10.5px] font-medium cursor-pointer ${
                teacher === t.name ? 'al-btn-cream' : 'al-btn-outline'
              }`}
            >
              {t.name}
            </button>
          ))}
        </div>
      )}

      <div className="grid grid-cols-12 gap-2.5">
        <OutlinedInput
          label="Course"
          type="text"
          value={courseName}
          onChange={(e) => setCourseName(e.target.value)}
          containerClassName="col-span-8"
        />
        <OutlinedInput
          label="Mins"
          type="number"
          value={mins}
          onChange={(e) => setMins(e.target.value)}
          containerClassName="col-span-4"
          className="font-mono-num"
        />
      </div>

      <OutlinedInput
        label="Date & Time"
        type="text"
        value={dateTime}
        onChange={(e) => setDateTime(e.target.value)}
      />

      <OutlinedInput
        type="url"
        value={meetLink}
        onChange={(e) => setMeetLink(e.target.value)}
        placeholder="Real Google Meet Link (maqra.official26@gmail.com)"
      />

      <div className="grid grid-cols-2 gap-2.5">
        <button
          type="button"
          disabled={meetBusy}
          onClick={() => void handleCreateMeet()}
          className="al-btn-cream rounded-[14px] h-11 text-xs inline-flex items-center justify-center gap-1.5 cursor-pointer"
        >
          <Video className="w-3.5 h-3.5" />
          <span>{meetBusy ? 'Creating Meet...' : '1. Create Real Meet'}</span>
        </button>
        <button
          type="button"
          onClick={() => void handlePasteLink()}
          className="al-btn-outline rounded-[14px] h-11 text-xs font-medium inline-flex items-center justify-center gap-1.5 cursor-pointer"
        >
          <Clipboard className="w-3.5 h-3.5" />
          <span>2. Paste Link</span>
        </button>
      </div>

      <a
        href={getCreateMeetFallbackUrl(OFFICIAL_WORKSPACE_EMAIL)}
        target="_blank"
        rel="noopener noreferrer"
        className="w-full al-btn-outline rounded-[14px] h-10 px-4 text-[11.5px] font-medium inline-flex items-center justify-between gap-2"
      >
        <span className="truncate">
          Open meet.google.com/new ({OFFICIAL_WORKSPACE_EMAIL})
        </span>
        <ExternalLink className="w-3.5 h-3.5 text-[#EFE7D0] shrink-0" />
      </a>

      {meetStatusText && (
        <div className="rounded-[12px] border border-[#38D36E]/45 bg-[#09271A]/75 px-3 py-2 text-[11px] text-[#5AE08A]">
          {meetStatusText}
        </div>
      )}

      {meetErrorText && (
        <div className="rounded-[12px] border border-[#F07D7D]/45 bg-[#2A1111]/60 px-3 py-2 text-[11px] text-[#F5B7B1]">
          {meetErrorText}
        </div>
      )}

      <a
        href={`https://calendar.google.com/calendar/render?action=TEMPLATE&text=${encodeURIComponent(title || courseName)}&details=${encodeURIComponent(`AL MAQRA Live Class with ${teacher}. Link: ${meetLink || 'https://meet.google.com'}`)}`}
        target="_blank"
        rel="noopener noreferrer"
        className="w-full al-btn-outline rounded-[14px] h-11 px-4 text-xs font-medium inline-flex items-center gap-2"
      >
        <Calendar className="w-4 h-4 text-[#EFE7D0]" />
        <span>Add to Google Calendar</span>
      </a>

      <div className="flex items-center justify-between gap-3 pt-1">
        <div className="min-w-0">
          <div className="text-[12.5px] font-medium text-[#F5F2E8]">
            Private Meeting (Group ID + Gender)
          </div>
          <div className="text-[10.5px] text-[#A9B8AF] leading-snug">
            Visible &amp; joinable only by students matching both Group ID and Gender.
          </div>
        </div>
        <CreamToggle
          checked={isPrivate}
          onChange={() => setIsPrivate((v) => !v)}
          ariaLabel="Toggle Private Meeting"
        />
      </div>

      <OutlinedInput
        type="text"
        value={targetGroupId}
        onChange={(e) => setTargetGroupId(e.target.value)}
        placeholder="Target Group ID (e.g. GRP-01)"
      />

      <div className="flex flex-wrap gap-2">
        {groups.map((g) => (
          <button
            key={g.id}
            type="button"
            onClick={() => setTargetGroupId(g.code)}
            className={`h-8 px-3 rounded-full text-[11px] font-medium cursor-pointer ${
              targetGroupId === g.code ? 'al-btn-cream' : 'al-btn-outline'
            }`}
          >
            {g.code} • {g.name}
          </button>
        ))}
      </div>

      <div className="space-y-1.5">
        <div className="text-[11px] text-[#A9B8AF]">Target Section (Male / Female / All)</div>
        <div className="flex items-center gap-2">
          {(['All', 'Male', 'Female'] as const).map((sec) => (
            <button
              key={sec}
              type="button"
              onClick={() => setTargetSection(sec)}
              className={`h-9 px-4 rounded-full text-xs font-medium cursor-pointer ${
                targetSection === sec ? 'al-btn-cream' : 'al-btn-outline'
              }`}
            >
              {sec}
            </button>
          ))}
        </div>
      </div>

      <div className="flex items-center gap-2 pt-0.5">
        {(['Upcoming', 'Ongoing'] as const).map((st) => (
          <button
            key={st}
            type="button"
            onClick={() => setSessionStatus(st)}
            className={`h-9 px-4 rounded-full text-xs font-medium cursor-pointer ${
              sessionStatus === st ? 'al-btn-cream' : 'al-btn-outline'
            }`}
          >
            {st}
          </button>
        ))}
      </div>

      <button type="submit" className="w-full al-btn-cream rounded-full h-11 text-xs cursor-pointer">
        {publishedToast ? 'Live Class Scheduled & Synced ✓' : 'Schedule Live Class'}
      </button>
    </form>
  );
}

function RecordAssessmentForm({
  students,
  teacherName,
  onAddAssessment,
}: {
  students: { id: string; name: string }[];
  teacherName: string;
  onAddAssessment: (record: Omit<AssessmentRecordItem, 'id' | 'recordedAt'>) => void;
}) {
  const quickStudents = students.slice(0, 4);
  const [selectedStudent, setSelectedStudent] = useState(
    quickStudents[1]?.name || 'Gemklip Produc'
  );
  const [assessedFor, setAssessedFor] = useState('Tajweed Basics');
  const [recommended, setRecommended] = useState('Tajweed Basics');
  const [assignedLevel, setAssignedLevel] = useState('Beginner');
  const [score, setScore] = useState('85');
  const [remarks, setRemarks] = useState('');
  const [saved, setSaved] = useState(false);

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    onAddAssessment({
      studentName: selectedStudent,
      assessedFor: assessedFor.trim() || 'Tajweed Basics',
      recommendedCourse: recommended.trim() || 'Tajweed Basics',
      assignedLevel: assignedLevel.trim() || 'Beginner',
      scorePercent: Math.max(0, Math.min(100, Number(score) || 85)),
      remarks: remarks.trim() || 'Good Makharij clarity; continue daily revision.',
      teacherName,
    });
    setRemarks('');
    setSaved(true);
    window.setTimeout(() => setSaved(false), 2400);
  };

  return (
    <form onSubmit={handleSave} className="al-card rounded-[24px] p-4 md:p-5 space-y-3.5">
      <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
        Record Teacher Assessment
      </h3>

      <div className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5">
        {quickStudents.map((stu) => (
          <button
            key={stu.id}
            type="button"
            onClick={() => setSelectedStudent(stu.name)}
            className={`h-9 px-3.5 rounded-full text-xs font-medium shrink-0 cursor-pointer ${
              selectedStudent === stu.name ? 'al-btn-cream' : 'al-btn-outline'
            }`}
          >
            {stu.name}
          </button>
        ))}
      </div>

      <div className="grid grid-cols-2 gap-2.5">
        <OutlinedInput
          label="Assessed For"
          type="text"
          value={assessedFor}
          onChange={(e) => setAssessedFor(e.target.value)}
        />
        <OutlinedInput
          label="Recommended"
          type="text"
          value={recommended}
          onChange={(e) => setRecommended(e.target.value)}
        />
      </div>

      <div className="grid grid-cols-12 gap-2.5">
        <OutlinedInput
          label="Assigned Level"
          type="text"
          value={assignedLevel}
          onChange={(e) => setAssignedLevel(e.target.value)}
          containerClassName="col-span-7"
        />
        <OutlinedInput
          label="Score %"
          type="number"
          min={0}
          max={100}
          value={score}
          onChange={(e) => setScore(e.target.value)}
          containerClassName="col-span-5"
          className="font-mono-num"
        />
      </div>

      <OutlinedTextarea
        rows={2}
        value={remarks}
        onChange={(e) => setRemarks(e.target.value)}
        placeholder="Teacher Remarks"
      />

      <button type="submit" className="w-full al-btn-cream rounded-full h-11 text-xs cursor-pointer">
        {saved ? 'Assessment Recorded ✓' : 'Save Assessment'}
      </button>
    </form>
  );
}

function AttendanceList({
  sessions,
  onMarkAttendance,
}: {
  sessions: LiveSessionItem[];
  onMarkAttendance: (sessionId: string) => void;
}) {
  const [expandedId, setExpandedId] = useState<string | null>(null);

  return (
    <div className="space-y-3 md:grid md:grid-cols-2 md:gap-4 md:space-y-0">
      {sessions.map((session) => {
        const attendees = session.attendees ?? [];
        const expected = Math.max(session.expectedCount ?? 1, attendees.length);
        const expanded = expandedId === session.id;
        return (
          <div key={session.id} className="al-card rounded-[22px] p-4 space-y-2">
            <div className="flex items-start justify-between gap-2">
              <div className="min-w-0">
                <div className="font-display text-[14.5px] font-medium text-[#F5F2E8] truncate">
                  {session.title}
                </div>
                <div className="text-[11px] text-[#A9B8AF] mt-0.5">
                  {session.instructor} • {session.dayTime}
                </div>
                <div className="text-[11px] text-[#C8D4CC] mt-1.5">
                  {attendees.length > 0
                    ? `Present: ${attendees.join(', ')}`
                    : 'No attendees marked yet.'}
                </div>
              </div>

              <button
                type="button"
                onClick={() => setExpandedId(expanded ? null : session.id)}
                className="flex items-center gap-1.5 shrink-0 cursor-pointer"
              >
                <span className="al-chip rounded-full px-3 py-0.5 font-mono-num text-[11px] font-medium">
                  {attendees.length}/{expected}
                </span>
                {expanded ? (
                  <ChevronUp className="w-4 h-4 text-[#EFE7D0]" />
                ) : (
                  <ChevronDown className="w-4 h-4 text-[#EFE7D0]" />
                )}
              </button>
            </div>

            {expanded && (
              <div className="pt-2 border-t border-[#E2DBC4]/16 flex flex-wrap items-center justify-between gap-2">
                <span className="text-[11px] text-[#A9B8AF]">
                  Room: {normalizeGoogleMeetUrl(session.meetLink)?.replace('https://', '') || 'Meet link pending'} • {session.section}
                </span>
                <div className="flex items-center gap-2">
                  {normalizeGoogleMeetUrl(session.meetLink) && (
                    <a
                      href={normalizeGoogleMeetUrl(session.meetLink) || '#'}
                      target="_blank"
                      rel="noopener noreferrer"
                      onClick={() => onMarkAttendance(session.id)}
                      className="al-btn-outline rounded-full px-3 h-8 text-[11px] inline-flex items-center gap-1"
                    >
                      <Video className="w-3 h-3" />
                      <span>Join Meet</span>
                    </a>
                  )}
                  <button
                    type="button"
                    onClick={() => onMarkAttendance(session.id)}
                    className="al-btn-cream rounded-full px-3 h-8 text-[11px] cursor-pointer"
                  >
                    Mark Me Present
                  </button>
                </div>
              </div>
            )}
          </div>
        );
      })}
    </div>
  );
}

function TeachersManagerPanel({
  teachers,
  headingSubtitle,
  onAddTeacher,
  onRemoveTeacher,
}: {
  teachers: TeacherProfile[];
  headingSubtitle: string;
  onAddTeacher: (input: {
    name: string;
    email?: string;
    role: string;
    specialty: string;
    experience: string;
    bio: string;
  }) => void;
  onRemoveTeacher: (teacherId: string) => void;
}) {
  const [teacherName, setTeacherName] = useState('');
  const [teacherEmail, setTeacherEmail] = useState('');
  const [teacherTitle, setTeacherTitle] = useState('Senior Tajweed Teacher');
  const [teacherSpecialty, setTeacherSpecialty] = useState('Tajweed · Nazira · Hifz');
  const [teacherExp, setTeacherExp] = useState('8+ years experience');
  const [teacherBio, setTeacherBio] = useState('');
  const [teacherSavedBanner, setTeacherSavedBanner] = useState(false);

  return (
    <div className="space-y-4 lg:grid lg:grid-cols-12 lg:gap-5 lg:space-y-0 lg:items-start">
      <form
        onSubmit={(e) => {
          e.preventDefault();
          if (!teacherName.trim()) return;
          onAddTeacher({
            name: teacherName.trim(),
            email: teacherEmail.trim(),
            role: teacherTitle.trim() || 'Qur’an & Tajweed Instructor',
            specialty: teacherSpecialty.trim() || 'Tajweed · Nazira · Hifz',
            experience: teacherExp.trim() || 'Certified Faculty',
            bio: teacherBio.trim(),
          });
          setTeacherName('');
          setTeacherEmail('');
          setTeacherBio('');
          setTeacherSavedBanner(true);
          window.setTimeout(() => setTeacherSavedBanner(false), 2400);
        }}
        className="al-card rounded-[24px] p-4 md:p-5 space-y-3.5 lg:col-span-5"
      >
        <div>
          <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
            Add New Teacher
          </h3>
          <p className="text-[11px] text-[#A9B8AF] mt-0.5">{headingSubtitle}</p>
        </div>

        <OutlinedInput
          label="Teacher Full Name"
          type="text"
          required
          value={teacherName}
          onChange={(e) => setTeacherName(e.target.value)}
          placeholder="e.g. Ustadh Yusuf Al-Madani"
        />

        <OutlinedInput
          label="Teacher Email"
          type="email"
          value={teacherEmail}
          onChange={(e) => setTeacherEmail(e.target.value)}
          placeholder="teacher@almaqra.academy"
        />

        <div className="grid grid-cols-2 gap-2.5">
          <OutlinedInput
            label="Title / Role"
            type="text"
            value={teacherTitle}
            onChange={(e) => setTeacherTitle(e.target.value)}
          />
          <OutlinedInput
            label="Experience"
            type="text"
            value={teacherExp}
            onChange={(e) => setTeacherExp(e.target.value)}
          />
        </div>

        <OutlinedInput
          label="Specialty"
          type="text"
          value={teacherSpecialty}
          onChange={(e) => setTeacherSpecialty(e.target.value)}
        />

        <OutlinedTextarea
          rows={2}
          value={teacherBio}
          onChange={(e) => setTeacherBio(e.target.value)}
          placeholder="Short Teacher Bio / Ijazah Details (Optional)"
        />

        <button
          type="submit"
          className="w-full al-btn-cream rounded-full h-11 text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer"
        >
          <Plus className="w-4 h-4" />
          <span>{teacherSavedBanner ? 'Teacher Added & Synced ✓' : 'Add Teacher'}</span>
        </button>
      </form>

      <div className="space-y-3 lg:col-span-7">
        <div className="flex items-center justify-between px-1">
          <span className="font-display text-sm font-medium text-[#F5F2E8]">
            Academy Teachers ({teachers.length})
          </span>
        </div>

        <div className="space-y-3 md:grid md:grid-cols-2 md:gap-3.5 md:space-y-0">
          {teachers.map((t) => (
            <div key={t.id} className="al-card rounded-[22px] p-4 space-y-1.5">
              <div className="flex items-start justify-between gap-2">
                <div className="min-w-0">
                  <div className="font-display text-sm font-semibold text-[#F5F2E8] truncate">
                    {t.name}
                  </div>
                  <div className="text-xs text-[#D9C293]">{t.role}</div>
                </div>
                <button
                  type="button"
                  onClick={() => onRemoveTeacher(t.id)}
                  aria-label={`Remove ${t.name}`}
                  className="p-1.5 text-[#F07D7D] hover:text-[#FCA5A5] cursor-pointer shrink-0"
                >
                  <Trash2 className="w-3.5 h-3.5" />
                </button>
              </div>
              {t.email && <div className="text-[10.5px] text-[#9CB0A4] truncate">{t.email}</div>}
              <p className="text-[11px] text-[#A9B8AF]">{t.specialty}</p>
              <p className="text-[10.5px] text-[#C8D4CC] leading-relaxed">{t.bio}</p>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export function RoleDashboardsView({
  role,
  state,
  workspaceToken,
  workspaceEmail,
  onConnectWorkspaceHost,
  completedJuzCount,
  inProgressJuzCount,
  onBack,
  onNavigate,
  onUpdateJuz,
  onToggleFeature,
  onUpdateRazorpayPaymentLink,
  onAddLiveSession,
  onMarkAttendance,
  onAddAssessment,
  onTogglePaymentStatus,
  onAddTeacherNote,
  onAddOrUpdateStaffRole,
  onRemoveStaffRole,
  onAddTeacher,
  onRemoveTeacher,
  onAddGroup,
  onDeleteGroup,
  onToggleFeedbackStatus,
}: RoleDashboardsViewProps) {
  const [studentTab, setStudentTab] =
    useState<(typeof STUDENT_TABS)[number]['id']>('progress');
  const [teacherTab, setTeacherTab] =
    useState<(typeof TEACHER_TABS)[number]['id']>('overview');
  const [hodTab, setHodTab] = useState<(typeof HOD_TABS)[number]['id']>('overview');
  const [adminTab, setAdminTab] = useState<AdminTabId>('overview');

  const [selectedJuz, setSelectedJuz] = useState<number>(2);
  const [editingJuz, setEditingJuz] = useState<number | null>(null);
  const [syncing, setSyncing] = useState(false);
  const [attendanceFlashId, setAttendanceFlashId] = useState<string | null>(null);
  const [noteTitle, setNoteTitle] = useState('');
  const [noteBody, setNoteBody] = useState('');

  // Admin: Add Co-Admin / HOD / Teacher Role form state
  const [staffName, setStaffName] = useState('');
  const [staffEmail, setStaffEmail] = useState('');
  const [staffRole, setStaffRole] = useState<Exclude<StaffRoleType, 'admin'>>('co_admin');
  const [staffSpec, setStaffSpec] = useState('');
  const [staffSavedBanner, setStaffSavedBanner] = useState(false);

  // Admin: Create Group form state
  const [groupName, setGroupName] = useState('');
  const [groupCode, setGroupCode] = useState('');
  const [groupTeacher, setGroupTeacher] = useState(state.teachers[0]?.name || 'Al Shaikh Salman');
  const [groupSchedule, setGroupSchedule] = useState('Mon, Wed, Fri • 8:00 PM');
  const [groupVisibility, setGroupVisibility] = useState<'PUBLIC' | 'PRIVATE'>('PUBLIC');
  const [groupSection, setGroupSection] = useState<'MALE & FEMALE' | 'MALE' | 'FEMALE'>(
    'MALE & FEMALE'
  );
  const [groupDesc, setGroupDesc] = useState('');
  const [groupSavedBanner, setGroupSavedBanner] = useState(false);

  // Admin: Razorpay Payment Link settings
  const [razorpayLinkDraft, setRazorpayLinkDraft] = useState(
    state.academyConfig.razorpayPaymentLink || ''
  );
  const [razorpayLinkFeedback, setRazorpayLinkFeedback] = useState<string | null>(null);

  const handleSync = () => {
    setSyncing(true);
    window.setTimeout(() => setSyncing(false), 750);
  };

  const verifiedRevenue = useMemo(
    () =>
      state.payments
        .filter((p) => p.status === 'verified')
        .reduce((sum, p) => sum + p.amountInr, 0),
    [state.payments]
  );

  const pendingPaymentsCount = useMemo(
    () => state.payments.filter((p) => p.status === 'pending').length,
    [state.payments]
  );

  const enrolledCountDisplay = Math.max(4, state.enrollments.length + 4);
  const remainingJuzCount = Math.max(0, 30 - completedJuzCount - inProgressJuzCount);

  // =========================================================================
  // 1. STUDENT DASHBOARD (matches Screenshots 224158, 224202, 224207)
  // =========================================================================
  if (role === 'student') {
    const memPages = Math.max(20, completedJuzCount * 20);
    const estAyahs = Math.max(208, completedJuzCount * 208);
    const estLetters = estAyahs * 42;
    const hasanat = estLetters * 10;

    return (
      <div className="space-y-4">
        {/* Top Student Header */}
        <div className="al-bar-surface -mx-3.5 md:mx-0 md:rounded-[24px] md:border md:border-[#E2DBC4]/22 px-3.5 md:px-5 pt-2.5">
          <div className="flex items-center gap-3 pb-3">
            <button
              type="button"
              onClick={onBack}
              aria-label="Back"
              className="p-1.5 text-[#EFE7D0] cursor-pointer"
            >
              <ArrowLeft className="w-5 h-5" />
            </button>
            <div className="w-10 h-10 rounded-full border border-[#EFE7D0]/80 overflow-hidden bg-[#082015] shrink-0">
              <img
                src={state.profile.photoUrl || '/assets/al_maqra_logo.png'}
                alt={state.profile.name}
                className="w-full h-full object-cover"
                referrerPolicy="no-referrer"
              />
            </div>
            <div className="min-w-0">
              <h2 className="font-display text-[16px] font-medium text-[#F5F2E8] truncate">
                Student Dashboard
              </h2>
              <p className="text-[11px] text-[#A9B8AF] truncate">
                {state.profile.name} • {completedJuzCount}/30 Juz • ₹{state.referralCreditsInr} credit
              </p>
            </div>
          </div>

          {/* Underline Tab Bar */}
          <div className="flex items-center gap-1 overflow-x-auto no-scrollbar border-b border-[#E2DBC4]/16">
            {STUDENT_TABS.map((t) => {
              const active = studentTab === t.id;
              return (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => setStudentTab(t.id)}
                  className={`px-3.5 py-2.5 text-xs font-medium whitespace-nowrap border-b-2 transition-colors cursor-pointer ${
                    active
                      ? 'border-[#EFE7D0] text-[#F5F2E8]'
                      : 'border-transparent text-[#9CB0A4] hover:text-[#F5F2E8]'
                  }`}
                >
                  {t.label}
                </button>
              );
            })}
          </div>
        </div>

        {/* PROGRESS TAB */}
        {studentTab === 'progress' && (
          <div className="space-y-4 lg:grid lg:grid-cols-12 lg:gap-5 lg:space-y-0 lg:items-start">
            {/* 30-Juz Qur'an Tracker */}
            <section className="al-card rounded-[24px] p-4 space-y-3.5 lg:col-span-7">
              <div className="flex items-center justify-between gap-2">
                <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
                  30–Juz Qur&apos;an Tracker
                </h3>
                <button
                  type="button"
                  onClick={() => setEditingJuz(selectedJuz)}
                  className="al-btn-outline rounded-[14px] px-3.5 h-9 text-xs font-medium cursor-pointer"
                >
                  Update Juz
                </button>
              </div>

              <div className="flex flex-wrap items-center gap-1.5">
                <span className="rounded-full border border-[#38D36E]/60 bg-[#0A2C1D]/70 px-2.5 py-0.5 text-[10.5px] font-medium text-[#5AE08A]">
                  Completed ({completedJuzCount})
                </span>
                <span className="rounded-full border border-[#D9C293]/60 bg-[#232A19]/70 px-2.5 py-0.5 text-[10.5px] font-medium text-[#E6D4AA]">
                  In progress ({inProgressJuzCount})
                </span>
                <span className="al-chip rounded-full px-2.5 py-0.5 text-[10.5px] font-medium">
                  Remaining ({remainingJuzCount})
                </span>
              </div>

              <div className="grid grid-cols-6 gap-2">
                {Array.from({ length: 30 }, (_, idx) => idx + 1).map((num) => {
                  const entry = state.juzProgress[num] ?? { status: 'not_started', percent: 0 };
                  const isSelected = selectedJuz === num;
                  const cls = isSelected
                    ? 'bg-[#EFE7D0] text-[#082015] border-[#EFE7D0] font-semibold'
                    : entry.status === 'completed'
                      ? 'bg-[#0C3523]/80 text-[#F5F2E8] border-[#38D36E]/65'
                      : entry.status === 'in_progress'
                        ? 'bg-[#263224]/80 text-[#E6D4AA] border-[#D9C293]/55'
                        : 'bg-[#041810]/65 text-[#F5F2E8] border-[#E2DBC4]/35';
                  return (
                    <button
                      key={num}
                      type="button"
                      onClick={() => setSelectedJuz(num)}
                      onDoubleClick={() => setEditingJuz(num)}
                      className={`h-11 rounded-[12px] border font-mono-num text-xs flex items-center justify-center cursor-pointer transition-colors ${cls}`}
                    >
                      {num}
                    </button>
                  );
                })}
              </div>
            </section>

            {/* Learning & Recitation Statistics 3x3 */}
            <section className="al-card rounded-[24px] p-4 space-y-3 lg:col-span-5">
              <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
                Learning &amp; Recitation Statistics
              </h3>
              <div className="grid grid-cols-3 gap-2">
                {[
                  { value: `${state.profile.totalMinutesRead}m`, label: 'Reading Time' },
                  { value: String(state.profile.liveSessionsJoined), label: 'Attended' },
                  { value: String(state.assessments.length), label: 'Tests' },
                  { value: String(memPages), label: 'Mem. Pages' },
                  { value: String(Math.floor(completedJuzCount / 3)), label: 'Mem. Surahs' },
                  { value: `${completedJuzCount}/30`, label: 'Mem. Juz' },
                  { value: String(estAyahs), label: 'Est. Ayahs' },
                  { value: String(estLetters), label: 'Est. Letters' },
                  { value: String(hasanat), label: 'Hasanat' },
                ].map((stat) => (
                  <div
                    key={stat.label}
                    className="al-card-inner rounded-[14px] py-3 px-2 text-center"
                  >
                    <div className="font-mono-num text-[14px] font-semibold text-[#F5F2E8]">
                      {stat.value}
                    </div>
                    <div className="text-[10px] text-[#A9B8AF] mt-0.5 truncate">{stat.label}</div>
                  </div>
                ))}
              </div>
            </section>
          </div>
        )}

        {/* SCHEDULE TAB (matches Screenshot_20261208_224202) */}
        {studentTab === 'schedule' && (
          <div className="space-y-3.5">
            <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
              {[
                {
                  title: 'My Courses',
                  sub: `${state.enrollments.length} enrolled`,
                  icon: GraduationCap,
                  onClick: () => onNavigate('courses'),
                },
                {
                  title: 'My Class Groups',
                  sub: `${state.joinedGroupIds.length} joined`,
                  icon: Users,
                  onClick: () => onNavigate('classes'),
                },
                {
                  title: 'Study Plans',
                  sub: `${state.activeStudyPlanId ? 1 : 0} active plan(s)`,
                  icon: BookOpen,
                  onClick: () => onNavigate('study-plans'),
                },
                {
                  title: 'Alerts',
                  sub: 'All caught up',
                  icon: Bell,
                  onClick: () => onNavigate('home'),
                },
              ].map((tile) => {
                const Icon = tile.icon;
                return (
                  <button
                    key={tile.title}
                    type="button"
                    onClick={tile.onClick}
                    className="al-card rounded-[22px] p-4 min-h-[118px] flex flex-col justify-between text-left cursor-pointer hover:border-[#EFE7D0]/70"
                  >
                    <span className="w-10 h-10 rounded-[12px] al-icon-circle flex items-center justify-center text-[#EFE7D0]">
                      <Icon className="w-[18px] h-[18px]" />
                    </span>
                    <div>
                      <div className="font-display text-[13.5px] font-medium text-[#F5F2E8]">
                        {tile.title}
                      </div>
                      <div className="text-[11px] text-[#A9B8AF] mt-0.5">{tile.sub}</div>
                    </div>
                  </button>
                );
              })}
            </div>

            <div className="al-card rounded-[22px] p-4 space-y-2">
              <span className="w-10 h-10 rounded-[12px] al-icon-circle flex items-center justify-center text-[#EFE7D0]">
                <Calendar className="w-[18px] h-[18px]" />
              </span>
              <div>
                <div className="font-display text-[14px] font-medium text-[#F5F2E8]">
                  Full Timetable &amp; Enrollments
                </div>
                <div className="text-[11px] text-[#A9B8AF]">
                  {state.liveSessions.length} live class(es) scheduled
                </div>
              </div>
            </div>

            <div className="space-y-3 md:grid md:grid-cols-2 md:gap-4 md:space-y-0">
              {state.liveSessions.map((session) => {
                const flashed = attendanceFlashId === session.id;
                const badgeText = session.status.toUpperCase();
                const validMeetUrl = normalizeGoogleMeetUrl(session.meetLink);
                return (
                  <div key={session.id} className="al-card rounded-[22px] p-4 space-y-3">
                    <div className="flex items-start justify-between gap-2">
                      <div className="min-w-0">
                        <div className="font-display text-[14.5px] font-medium text-[#F5F2E8] truncate">
                          {session.title}
                        </div>
                        <div className="text-[11px] text-[#A9B8AF] mt-0.5">
                          {session.instructor} • {session.dayTime}
                        </div>
                      </div>
                      <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-semibold tracking-wider shrink-0">
                        {badgeText}
                      </span>
                    </div>

                    {validMeetUrl ? (
                      <a
                        href={validMeetUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        onClick={() => {
                          onMarkAttendance(session.id);
                          setAttendanceFlashId(session.id);
                          window.setTimeout(() => setAttendanceFlashId(null), 2400);
                        }}
                        className="w-full al-btn-cream rounded-[14px] h-11 text-xs inline-flex items-center justify-center gap-2"
                      >
                        <Video className="w-4 h-4" />
                        <span>
                          {flashed
                            ? 'Auto-Attendance Marked ✓'
                            : 'Join Google Meet & Auto-Attendance'}
                        </span>
                      </a>
                    ) : (
                      <button
                        type="button"
                        disabled
                        className="w-full al-btn-outline opacity-60 rounded-[14px] h-11 text-xs inline-flex items-center justify-center gap-2 cursor-not-allowed"
                      >
                        <Video className="w-4 h-4" />
                        <span>Waiting for Teacher to Start Google Meet</span>
                      </button>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        )}

        {/* TESTS TAB (matches Screenshot_20261208_224207) */}
        {studentTab === 'tests' && (
          <div className="space-y-3">
            {state.assessments.length === 0 ? (
              <div className="al-card rounded-[24px] py-14 px-6 text-center space-y-2.5">
                <HelpCircle className="w-10 h-10 text-[#9CB0A4] mx-auto" />
                <div className="font-display text-base font-medium text-[#F5F2E8]">
                  No tests yet
                </div>
                <p className="text-xs text-[#A9B8AF] max-w-xs mx-auto">
                  Your teacher&apos;s Tajweed &amp; Hifz assessments will appear here.
                </p>
              </div>
            ) : (
              state.assessments.map((asmt) => (
                <div key={asmt.id} className="al-card rounded-[22px] p-4 space-y-2">
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <div className="font-display text-sm font-semibold text-[#F5F2E8]">
                        {asmt.assessedFor} • {asmt.assignedLevel}
                      </div>
                      <div className="text-[11px] text-[#A9B8AF]">
                        {asmt.teacherName} • {asmt.recordedAt}
                      </div>
                    </div>
                    <span className="al-btn-cream rounded-full px-3 py-0.5 font-mono-num text-xs">
                      {asmt.scorePercent}%
                    </span>
                  </div>
                  <p className="text-xs text-[#C8D4CC]">{asmt.remarks}</p>
                </div>
              ))
            )}
          </div>
        )}

        {/* ACHIEVEMENTS TAB */}
        {studentTab === 'achievements' && (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {[
              {
                title: 'First Juz Completed',
                desc: 'Completed full recitation verification of Juz 1.',
                unlocked: completedJuzCount >= 1,
              },
              {
                title: '3-Day Recitation Streak',
                desc: 'Maintained daily Mushaf wird consistently.',
                unlocked: state.profile.streakDays >= 3,
              },
              {
                title: 'Live Halaqah Participant',
                desc: 'Attended 5 interactive live Google Meet classes.',
                unlocked: state.profile.liveSessionsJoined >= 5,
              },
              {
                title: 'Hafiz Milestone (5 Juz)',
                desc: 'Complete 5 Juz in the 30-Juz tracker.',
                unlocked: completedJuzCount >= 5,
              },
            ].map((badge) => (
              <div key={badge.title} className="al-card rounded-[22px] p-4 flex items-center gap-3">
                <span className="w-11 h-11 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                  <Award className="w-5 h-5" />
                </span>
                <div className="min-w-0 flex-1">
                  <div className="text-sm font-medium text-[#F5F2E8]">{badge.title}</div>
                  <div className="text-[11px] text-[#A9B8AF]">{badge.desc}</div>
                </div>
                <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px]">
                  {badge.unlocked ? 'Unlocked ✓' : 'Locked'}
                </span>
              </div>
            ))}
          </div>
        )}

        {/* NOTES TAB */}
        {studentTab === 'notes' && (
          <div className="space-y-3">
            {state.teacherNotes.map((note) => (
              <div key={note.id} className="al-card rounded-[22px] p-4 space-y-1.5">
                <div className="flex items-center justify-between gap-2">
                  <div className="font-display text-sm font-medium text-[#F5F2E8] flex items-center gap-2">
                    <FileText className="w-4 h-4 text-[#EFE7D0]" />
                    <span>{note.title}</span>
                  </div>
                  <span className="text-[10.5px] text-[#A9B8AF]">{note.date}</span>
                </div>
                <p className="text-xs text-[#C8D4CC] leading-relaxed">{note.body}</p>
              </div>
            ))}
          </div>
        )}

        {/* PAYMENTS TAB */}
        {studentTab === 'payments' && (
          <div className="space-y-3">
            {state.enrollments.length === 0 ? (
              <div className="al-card rounded-[22px] p-6 text-center space-y-2.5">
                <CreditCard className="w-8 h-8 text-[#9CB0A4] mx-auto" />
                <div className="text-sm font-medium text-[#F5F2E8]">No payments recorded yet</div>
                <p className="text-xs text-[#A9B8AF]">
                  Enroll in any AL MAQRA course via Razorpay to see receipts here.
                </p>
                <button
                  type="button"
                  onClick={() => onNavigate('courses')}
                  className="al-btn-cream rounded-full px-5 h-9 text-xs cursor-pointer"
                >
                  Browse Courses
                </button>
              </div>
            ) : (
              state.enrollments.map((enr) => {
                const course = state.courses.find((c) => c.id === enr.courseId);
                return (
                  <div key={enr.courseId} className="al-card rounded-[22px] p-4 flex items-center justify-between gap-3">
                    <div>
                      <div className="text-sm font-medium text-[#F5F2E8]">
                        {course?.title || enr.courseId}
                      </div>
                      <div className="text-[11px] text-[#A9B8AF]">
                        {enr.planType} • {enr.enrolledAt}
                        {enr.razorpayPaymentId ? ` • ${enr.razorpayPaymentId}` : ''}
                      </div>
                    </div>
                    <span className="al-chip rounded-full px-3 py-1 font-mono-num text-xs">
                      {enr.amountInr ? `₹${enr.amountInr}` : 'Free'}
                    </span>
                  </div>
                );
              })
            )}
          </div>
        )}

        {/* Update Juz Modal */}
        {editingJuz !== null && (
          <div
            className="fixed inset-0 z-50 bg-[#010A06]/78 backdrop-blur-sm flex items-center justify-center p-4"
            role="dialog"
            aria-modal="true"
          >
            <div className="al-card rounded-[26px] p-5 w-full max-w-[340px] space-y-3.5">
              <div className="flex items-center justify-between">
                <h3 className="font-display text-base font-semibold text-[#F5F2E8]">
                  Update Juz {editingJuz}
                </h3>
                <button
                  type="button"
                  onClick={() => setEditingJuz(null)}
                  className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>
              <div className="space-y-2">
                {(
                  [
                    { status: 'completed' as JuzStatus, percent: 100, label: 'Completed (100%)' },
                    { status: 'in_progress' as JuzStatus, percent: 50, label: 'In Progress (50%)' },
                    { status: 'not_started' as JuzStatus, percent: 0, label: 'Not Started (0%)' },
                  ] as const
                ).map((opt) => (
                  <button
                    key={opt.status}
                    type="button"
                    onClick={() => {
                      onUpdateJuz(editingJuz, { status: opt.status, percent: opt.percent });
                      setEditingJuz(null);
                    }}
                    className={`w-full h-11 rounded-2xl text-xs font-medium cursor-pointer ${
                      (state.juzProgress[editingJuz]?.status ?? 'not_started') === opt.status
                        ? 'al-btn-cream'
                        : 'al-btn-outline'
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>
          </div>
        )}
      </div>
    );
  }

  // =========================================================================
  // 2. TEACHER DASHBOARD (matches Screenshot_20261208_224147)
  // =========================================================================
  if (role === 'teacher') {
    return (
      <div className="space-y-4">
        <div className="al-bar-surface -mx-3.5 md:mx-0 md:rounded-[24px] md:border md:border-[#E2DBC4]/22 px-3.5 md:px-5 py-3 space-y-3">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={onBack}
              aria-label="Back"
              className="p-1.5 text-[#EFE7D0] cursor-pointer"
            >
              <ArrowLeft className="w-5 h-5" />
            </button>
            <GraduationCap className="w-5 h-5 text-[#EFE7D0] shrink-0" />
            <div className="min-w-0">
              <h2 className="font-display text-[16px] font-medium text-[#F5F2E8]">
                Teacher Dashboard
              </h2>
              <p className="text-[11px] text-[#A9B8AF] truncate">{state.profile.name}</p>
            </div>
          </div>

          <div className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5">
            {TEACHER_TABS.map((t) => {
              const Icon = t.icon;
              const active = teacherTab === t.id;
              return (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => setTeacherTab(t.id)}
                  className={`h-9 px-3.5 rounded-full text-xs font-medium inline-flex items-center gap-1.5 shrink-0 cursor-pointer ${
                    active ? 'al-btn-cream' : 'al-btn-outline'
                  }`}
                >
                  <Icon className="w-3.5 h-3.5" />
                  <span>{t.label}</span>
                </button>
              );
            })}
          </div>
        </div>

        {teacherTab === 'overview' && (
          <div className="space-y-4">
            <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
              {[
                { label: 'My Groups', value: String(state.groups.length) },
                { label: 'Live Classes', value: String(state.liveSessions.length) },
                { label: 'Students', value: String(state.studentsRoster.length) },
                { label: 'Assessments', value: String(state.assessments.length) },
              ].map((kpi) => (
                <div key={kpi.label} className="al-card rounded-[20px] p-4 space-y-1.5">
                  <div className="text-[11px] text-[#A9B8AF]">{kpi.label}</div>
                  <div className="font-display font-mono-num text-[22px] font-semibold text-[#F5F2E8]">
                    {kpi.value}
                  </div>
                </div>
              ))}
            </div>

            <section className="al-card rounded-[24px] p-4 space-y-2.5">
              <h3 className="font-display text-[14.5px] font-medium text-[#F5F2E8] pb-1">
                Assigned Courses ({state.courses.length})
              </h3>
              <div className="divide-y divide-[#E2DBC4]/20">
                {state.courses.map((course) => (
                  <div
                    key={course.id}
                    className="py-2.5 flex items-center justify-between gap-2"
                  >
                    <span className="text-[13px] font-medium text-[#F5F2E8] tracking-wide truncate">
                      {course.title}
                    </span>
                    <span className="al-chip rounded-full px-3 py-0.5 text-[10.5px] font-medium shrink-0">
                      {course.level}
                    </span>
                  </div>
                ))}
              </div>
            </section>
          </div>
        )}

        {teacherTab === 'groups' && (
          <div className="space-y-3 md:grid md:grid-cols-2 md:gap-4 md:space-y-0">
            {state.groups.map((g) => (
              <div key={g.id} className="al-card rounded-[22px] p-4 space-y-2">
                <div className="flex items-center justify-between gap-2">
                  <div className="font-display text-sm font-semibold text-[#F5F2E8]">{g.name}</div>
                  <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-mono-num">
                    ID {g.code}
                  </span>
                </div>
                <p className="text-xs text-[#A9B8AF]">
                  {g.teacher} • {g.schedule} • {g.membersCount} students
                </p>
                <button
                  type="button"
                  onClick={() => onNavigate('classes')}
                  className="al-btn-cream rounded-full px-4 h-9 text-xs cursor-pointer"
                >
                  Open Group Chat
                </button>
              </div>
            ))}
          </div>
        )}

        {teacherTab === 'live-classes' && (
          <div className="space-y-4 lg:grid lg:grid-cols-12 lg:gap-5 lg:space-y-0 lg:items-start">
            <div className="lg:col-span-6">
              <ScheduleLiveClassForm
                groups={state.groups}
                teachers={state.teachers}
                workspaceToken={workspaceToken}
                workspaceEmail={workspaceEmail}
                onConnectWorkspaceHost={onConnectWorkspaceHost}
                onAddLiveSession={onAddLiveSession}
              />
            </div>
            <div className="lg:col-span-6">
              <AttendanceList sessions={state.liveSessions} onMarkAttendance={onMarkAttendance} />
            </div>
          </div>
        )}

        {teacherTab === 'assessments' && (
          <div className="space-y-4 md:max-w-xl">
            <RecordAssessmentForm
              students={state.studentsRoster}
              teacherName={state.profile.name}
              onAddAssessment={onAddAssessment}
            />
          </div>
        )}
      </div>
    );
  }

  // =========================================================================
  // 3. HOD DASHBOARD (matches Screenshots 224113, 224120, 224128, 224133)
  // =========================================================================
  if (role === 'hod') {
    const activeHodLabel = HOD_TABS.find((t) => t.id === hodTab)?.label ?? 'Overview';

    return (
      <div className="space-y-4">
        <div className="al-bar-surface -mx-3.5 md:mx-0 md:rounded-[24px] md:border md:border-[#E2DBC4]/22 px-3.5 md:px-5 py-3 space-y-3">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2.5 min-w-0">
              <button
                type="button"
                onClick={onBack}
                aria-label="Back"
                className="p-1.5 text-[#EFE7D0] cursor-pointer"
              >
                <ArrowLeft className="w-5 h-5" />
              </button>
              <ShieldCheck className="w-5 h-5 text-[#EFE7D0] shrink-0" />
              <div className="min-w-0">
                <h2 className="font-display text-[16px] font-medium text-[#F5F2E8]">
                  HOD Dashboard
                </h2>
                <p className="text-[11px] text-[#A9B8AF]">{activeHodLabel}</p>
              </div>
            </div>

            <button
              type="button"
              onClick={handleSync}
              className="al-btn-outline rounded-[14px] px-3.5 h-9 text-xs font-medium inline-flex items-center gap-1.5 cursor-pointer shrink-0"
            >
              <RefreshCw className={`w-3.5 h-3.5 ${syncing ? 'animate-spin' : ''}`} />
              <span>Sync</span>
            </button>
          </div>

          <div className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5">
            {HOD_TABS.map((t) => {
              const Icon = t.icon;
              const active = hodTab === t.id;
              return (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => setHodTab(t.id)}
                  className={`h-9 px-3.5 rounded-full text-xs font-medium inline-flex items-center gap-1.5 shrink-0 cursor-pointer ${
                    active ? 'al-btn-cream' : 'al-btn-outline'
                  }`}
                >
                  <Icon className="w-3.5 h-3.5" />
                  <span>{t.label}</span>
                </button>
              );
            })}
          </div>
        </div>

        {hodTab === 'overview' && (
          <div className="space-y-4">
            <div className="al-card rounded-[24px] p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3 min-w-0">
                <Sparkles className="w-5 h-5 text-[#EFE7D0] shrink-0" />
                <div className="min-w-0">
                  <div className="text-[13.5px] font-medium text-[#F5F2E8]">
                    Daily Qur&apos;an Quotes (Home)
                  </div>
                  <div className="text-[11px] text-[#A9B8AF]">
                    {state.academyConfig.dailyQuotesEnabled
                      ? "ON — Auto-sliding Qur'an & Tajweed quotes visible on Home"
                      : 'OFF — Hidden from Home page'}
                  </div>
                </div>
              </div>
              <CreamToggle
                checked={state.academyConfig.dailyQuotesEnabled}
                onChange={() => onToggleFeature('dailyQuotesEnabled')}
                ariaLabel="Toggle Daily Quran Quotes"
              />
            </div>

            <div className="grid grid-cols-2 lg:grid-cols-3 gap-3">
              {[
                { label: 'Students', value: String(state.studentsRoster.length) },
                { label: 'Enrollments', value: String(enrolledCountDisplay) },
                { label: 'Verified Revenue', value: `₹${verifiedRevenue}` },
                { label: 'Pending Verify', value: String(pendingPaymentsCount) },
                { label: 'Active Groups', value: String(state.groups.length) },
                { label: 'Live Sessions', value: String(state.liveSessions.length) },
              ].map((kpi) => (
                <div key={kpi.label} className="al-card rounded-[20px] p-4 space-y-1.5">
                  <div className="text-[11px] text-[#A9B8AF]">{kpi.label}</div>
                  <div className="font-display font-mono-num text-[22px] font-semibold text-[#F5F2E8]">
                    {kpi.value}
                  </div>
                </div>
              ))}
            </div>

            <ActivitySnapshotChart
              students={state.studentsRoster.length}
              courses={state.courses.length}
              enrolled={enrolledCountDisplay}
              groups={state.groups.length}
              classes={state.liveSessions.length}
              pendingReviews={1}
            />
          </div>
        )}

        {hodTab === 'teachers' && (
          <TeachersManagerPanel
            teachers={state.teachers}
            headingSubtitle="HOD can onboard new teachers directly. They appear immediately in Classes, Groups, Live Meet scheduling, and Google Sheets."
            onAddTeacher={onAddTeacher}
            onRemoveTeacher={onRemoveTeacher}
          />
        )}

        {hodTab === 'live-classes' && (
          <div className="md:max-w-xl md:mx-auto">
            <ScheduleLiveClassForm
              groups={state.groups}
              teachers={state.teachers}
              workspaceToken={workspaceToken}
              workspaceEmail={workspaceEmail}
              onConnectWorkspaceHost={onConnectWorkspaceHost}
              onAddLiveSession={onAddLiveSession}
            />
          </div>
        )}

        {hodTab === 'google-sheets' && (
          <WorkspaceSheetsHub
            state={state}
            workspaceToken={workspaceToken}
            workspaceEmail={workspaceEmail}
            onConnectWorkspaceHost={onConnectWorkspaceHost}
          />
        )}

        {hodTab === 'attendance' && (
          <AttendanceList sessions={state.liveSessions} onMarkAttendance={onMarkAttendance} />
        )}

        {hodTab === 'assessments' && (
          <div className="space-y-4 md:max-w-xl md:mx-auto">
            <RecordAssessmentForm
              students={state.studentsRoster}
              teacherName={state.profile.name}
              onAddAssessment={onAddAssessment}
            />
            {state.assessments.length > 0 && (
              <div className="space-y-2.5">
                {state.assessments.map((a) => (
                  <div key={a.id} className="al-card rounded-[20px] p-3.5 flex items-center justify-between gap-2">
                    <div>
                      <div className="text-xs font-semibold text-[#F5F2E8]">
                        {a.studentName} • {a.assessedFor}
                      </div>
                      <div className="text-[11px] text-[#A9B8AF]">
                        {a.assignedLevel} • {a.remarks}
                      </div>
                    </div>
                    <span className="al-btn-cream rounded-full px-3 py-0.5 font-mono-num text-xs">
                      {a.scorePercent}%
                    </span>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}
      </div>
    );
  }

  // =========================================================================
  // 4. ADMIN DASHBOARD (matches Screenshots 224030, 224040, 224045, 224051, 224055)
  // =========================================================================
  const activeAdminLabel = ADMIN_TABS.find((t) => t.id === adminTab)?.label ?? 'Overview';

  return (
    <div className="space-y-4">
      {/* Header + Scrollable All-Tabs Pill Strip */}
      <div className="al-bar-surface -mx-3.5 md:mx-0 md:rounded-[24px] md:border md:border-[#E2DBC4]/22 px-3.5 md:px-5 py-3 space-y-3">
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2.5 min-w-0">
            <button
              type="button"
              onClick={onBack}
              aria-label="Back"
              className="p-1.5 text-[#EFE7D0] cursor-pointer"
            >
              <ArrowLeft className="w-5 h-5" />
            </button>
            <ShieldCheck className="w-5 h-5 text-[#EFE7D0] shrink-0" />
            <div className="min-w-0">
              <h2 className="font-display text-[16px] font-medium text-[#F5F2E8]">
                Admin Dashboard
              </h2>
              <p className="text-[11px] text-[#A9B8AF]">{activeAdminLabel}</p>
            </div>
          </div>

          <button
            type="button"
            onClick={handleSync}
            className="al-btn-outline rounded-[14px] px-3.5 h-9 text-xs font-medium inline-flex items-center gap-1.5 cursor-pointer shrink-0"
          >
            <RefreshCw className={`w-3.5 h-3.5 ${syncing ? 'animate-spin' : ''}`} />
            <span>Sync</span>
          </button>
        </div>

        <div className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5">
          {ADMIN_TABS.map((t) => {
            const Icon = t.icon;
            const active = adminTab === t.id;
            return (
              <button
                key={t.id}
                type="button"
                onClick={() => setAdminTab(t.id)}
                className={`h-9 px-3.5 rounded-full text-xs font-medium inline-flex items-center gap-1.5 shrink-0 cursor-pointer ${
                  active ? 'al-btn-cream' : 'al-btn-outline'
                }`}
              >
                <Icon className="w-3.5 h-3.5" />
                <span>{t.label}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* ADMIN OVERVIEW */}
      {adminTab === 'overview' && (
        <div className="space-y-3.5">
          {/* 3 Live Academy Feature Toggle Cards */}
          <div className="space-y-3 lg:grid lg:grid-cols-3 lg:gap-4 lg:space-y-0">
            <div className="al-card rounded-[22px] p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3 min-w-0">
                <BookOpen className="w-5 h-5 text-[#EFE7D0] shrink-0" />
                <div className="min-w-0">
                  <div className="text-[13px] font-medium text-[#F5F2E8]">
                    Mishary Qur&apos;an Offline MP3 Audio
                  </div>
                  <div className="text-[10.5px] text-[#A9B8AF]">
                    {state.academyConfig.misharyAudioEnabled
                      ? 'ON — Visible in Side Panel for offline listening'
                      : 'OFF — Hidden from Side Panel'}
                  </div>
                </div>
              </div>
              <CreamToggle
                checked={state.academyConfig.misharyAudioEnabled}
                onChange={() => onToggleFeature('misharyAudioEnabled')}
                ariaLabel="Toggle Mishary Offline MP3 Audio"
              />
            </div>

            <div className="al-card rounded-[22px] p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3 min-w-0">
                <MoonStar className="w-5 h-5 text-[#EFE7D0] shrink-0" />
                <div className="min-w-0">
                  <div className="text-[13px] font-medium text-[#F5F2E8]">
                    Special Day Banner (Home)
                  </div>
                  <div className="text-[10.5px] text-[#A9B8AF]">
                    {state.academyConfig.specialDayBannerEnabled
                      ? 'ON — Special Islamic day banner visible on Home'
                      : 'OFF — Hidden from the Home page'}
                  </div>
                </div>
              </div>
              <CreamToggle
                checked={state.academyConfig.specialDayBannerEnabled}
                onChange={() => onToggleFeature('specialDayBannerEnabled')}
                ariaLabel="Toggle Special Day Banner"
              />
            </div>

            <div className="al-card rounded-[22px] p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3 min-w-0">
                <Sparkles className="w-5 h-5 text-[#EFE7D0] shrink-0" />
                <div className="min-w-0">
                  <div className="text-[13px] font-medium text-[#F5F2E8]">
                    Daily Qur&apos;an Quotes (Home)
                  </div>
                  <div className="text-[10.5px] text-[#A9B8AF]">
                    {state.academyConfig.dailyQuotesEnabled
                      ? "ON — Auto-sliding Qur'an & Tajweed quotes visible on Home"
                      : 'OFF — Hidden from Home page'}
                  </div>
                </div>
              </div>
              <CreamToggle
                checked={state.academyConfig.dailyQuotesEnabled}
                onChange={() => onToggleFeature('dailyQuotesEnabled')}
                ariaLabel="Toggle Daily Quran Quotes"
              />
            </div>
          </div>

          {/* 6 KPI Cards */}
          <div className="grid grid-cols-2 lg:grid-cols-3 gap-3">
            {[
              { label: 'Students', value: String(state.studentsRoster.length) },
              { label: 'Enrollments', value: String(enrolledCountDisplay) },
              { label: 'Verified Revenue', value: `₹${verifiedRevenue}` },
              { label: 'Pending Verify', value: String(pendingPaymentsCount) },
              { label: 'Active Groups', value: String(state.groups.length) },
              { label: 'Live Sessions', value: String(state.liveSessions.length) },
            ].map((kpi) => (
              <div key={kpi.label} className="al-card rounded-[20px] p-4 space-y-1.5">
                <div className="text-[11px] text-[#A9B8AF]">{kpi.label}</div>
                <div className="font-display font-mono-num text-[22px] font-semibold text-[#F5F2E8]">
                  {kpi.value}
                </div>
              </div>
            ))}
          </div>

          <ActivitySnapshotChart
            students={state.studentsRoster.length}
            courses={state.courses.length}
            enrolled={enrolledCountDisplay}
            groups={state.groups.length}
            classes={state.liveSessions.length}
            pendingReviews={1}
          />
        </div>
      )}

      {/* ADMIN GOOGLE SHEETS & MEET HUB */}
      {adminTab === 'google-sheets' && (
        <WorkspaceSheetsHub
          state={state}
          workspaceToken={workspaceToken}
          workspaceEmail={workspaceEmail}
          onConnectWorkspaceHost={onConnectWorkspaceHost}
        />
      )}

      {/* ADMIN LIVE CLASSES */}
      {adminTab === 'live-classes' && (
        <div className="space-y-4 lg:grid lg:grid-cols-12 lg:gap-5 lg:space-y-0 lg:items-start">
          <div className="lg:col-span-6">
            <ScheduleLiveClassForm
              groups={state.groups}
              teachers={state.teachers}
              workspaceToken={workspaceToken}
              workspaceEmail={workspaceEmail}
              onConnectWorkspaceHost={onConnectWorkspaceHost}
              onAddLiveSession={onAddLiveSession}
            />
          </div>
          <div className="lg:col-span-6">
            <AttendanceList sessions={state.liveSessions} onMarkAttendance={onMarkAttendance} />
          </div>
        </div>
      )}

      {/* ADMIN ATTENDANCE */}
      {adminTab === 'attendance' && (
        <AttendanceList sessions={state.liveSessions} onMarkAttendance={onMarkAttendance} />
      )}

      {/* ADMIN ASSESSMENTS */}
      {adminTab === 'assessments' && (
        <div className="md:max-w-xl">
          <RecordAssessmentForm
            students={state.studentsRoster}
            teacherName={state.profile.name}
            onAddAssessment={onAddAssessment}
          />
        </div>
      )}

      {/* ADMIN PAYMENTS (Interactive Verify/Pending updating KPIs live!) */}
      {adminTab === 'payments' && (
        <div className="space-y-3 md:grid md:grid-cols-2 md:gap-4 md:space-y-0">
          {state.payments.map((pay) => (
            <div key={pay.id} className="al-card rounded-[22px] p-4 flex items-center justify-between gap-3">
              <div className="min-w-0">
                <div className="text-sm font-medium text-[#F5F2E8] truncate">{pay.studentName}</div>
                <div className="text-[11px] text-[#A9B8AF] truncate">
                  {pay.courseTitle} • {pay.method}
                </div>
                <div className="text-[10.5px] font-mono-num text-[#9CB0A4] mt-0.5">
                  {pay.paymentId} • {pay.date}
                </div>
              </div>
              <div className="text-right space-y-1.5 shrink-0">
                <div className="font-mono-num text-sm font-semibold text-[#F5F2E8]">
                  ₹{pay.amountInr}
                </div>
                <button
                  type="button"
                  onClick={() => onTogglePaymentStatus(pay.id)}
                  className={`rounded-full px-3 py-1 text-[10.5px] font-semibold cursor-pointer ${
                    pay.status === 'verified' ? 'al-btn-cream' : 'al-btn-outline'
                  }`}
                >
                  {pay.status === 'verified' ? 'Verified ✓' : 'Verify Now'}
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* ADMIN STUDENTS */}
      {adminTab === 'students' && (
        <div className="space-y-2.5 md:grid md:grid-cols-2 lg:grid-cols-3 md:gap-3.5 md:space-y-0">
          {state.studentsRoster.map((stu) => (
            <div key={stu.id} className="al-card rounded-[20px] p-3.5 flex items-center justify-between gap-2">
              <div className="min-w-0">
                <div className="text-[13px] font-medium text-[#F5F2E8] truncate">{stu.name}</div>
                <div className="text-[10.5px] text-[#A9B8AF] truncate">
                  {stu.country} • {stu.gender} • Group {stu.groupCode}
                </div>
              </div>
              <span className="al-chip rounded-full px-2.5 py-0.5 font-mono-num text-[10.5px] shrink-0">
                {stu.juzDone}/30 Juz
              </span>
            </div>
          ))}
        </div>
      )}

      {/* ADMIN ROLES & ACCESS (Add Co-Admin, HOD, Teacher) */}
      {adminTab === 'roles' && (
        <div className="space-y-4 lg:grid lg:grid-cols-12 lg:gap-5 lg:space-y-0 lg:items-start">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              if (!staffName.trim() || !staffEmail.trim()) return;
              onAddOrUpdateStaffRole({
                name: staffName.trim(),
                email: staffEmail.trim(),
                role: staffRole,
                specialization: staffSpec.trim(),
              });
              setStaffName('');
              setStaffEmail('');
              setStaffSpec('');
              setStaffSavedBanner(true);
              window.setTimeout(() => setStaffSavedBanner(false), 2400);
            }}
            className="al-card rounded-[24px] p-4 md:p-5 space-y-3.5 lg:col-span-5"
          >
            <div>
              <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
                Add Co-Admin, HOD or Teacher
              </h3>
              <p className="text-[11px] text-[#A9B8AF] mt-0.5">
                Assign staff roles by email. Teachers &amp; HODs are also added to faculty automatically.
              </p>
            </div>

            <div className="space-y-1.5">
              <div className="text-[11px] text-[#A9B8AF]">Select Staff Role</div>
              <div className="grid grid-cols-3 gap-2">
                {(
                  [
                    { id: 'co_admin', label: 'Co-Admin' },
                    { id: 'hod', label: 'HOD' },
                    { id: 'teacher', label: 'Teacher' },
                  ] as const
                ).map((r) => (
                  <button
                    key={r.id}
                    type="button"
                    onClick={() => setStaffRole(r.id)}
                    className={`h-9 rounded-full text-xs font-medium cursor-pointer ${
                      staffRole === r.id ? 'al-btn-cream' : 'al-btn-outline'
                    }`}
                  >
                    {r.label}
                  </button>
                ))}
              </div>
            </div>

            <OutlinedInput
              label="Full Name"
              type="text"
              required
              value={staffName}
              onChange={(e) => setStaffName(e.target.value)}
              placeholder="e.g. Ustadh Ibrahim"
            />

            <OutlinedInput
              label="Email Address"
              type="email"
              required
              value={staffEmail}
              onChange={(e) => setStaffEmail(e.target.value)}
              placeholder="name@almaqra.academy"
            />

            <OutlinedInput
              label="Department / Specialization"
              type="text"
              value={staffSpec}
              onChange={(e) => setStaffSpec(e.target.value)}
              placeholder="e.g. Tajweed & Hifz Supervision"
            />

            <button
              type="submit"
              className="w-full al-btn-cream rounded-full h-11 text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <Plus className="w-4 h-4" />
              <span>
                {staffSavedBanner
                  ? 'Role Assigned & Synced ✓'
                  : `Add ${staffRole === 'co_admin' ? 'Co-Admin' : staffRole === 'hod' ? 'HOD' : 'Teacher'}`}
              </span>
            </button>
          </form>

          <div className="space-y-2.5 lg:col-span-7">
            <div className="flex items-center justify-between px-1">
              <span className="font-display text-sm font-medium text-[#F5F2E8]">
                Staff Directory ({state.staffRoles.length})
              </span>
              <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px]">
                {state.staffRoles.filter((s) => s.role === 'co_admin').length} Co-Admin •{' '}
                {state.staffRoles.filter((s) => s.role === 'hod').length} HOD •{' '}
                {state.staffRoles.filter((s) => s.role === 'teacher').length} Teachers
              </span>
            </div>

            <div className="space-y-2.5 md:grid md:grid-cols-2 md:gap-3 md:space-y-0">
              {state.staffRoles.map((staff) => {
                const isPrimary = staff.role === 'admin';
                const roleLabel =
                  staff.role === 'admin'
                    ? 'Primary Admin'
                    : staff.role === 'co_admin'
                      ? 'Co-Admin'
                      : staff.role === 'hod'
                        ? 'HOD'
                        : 'Teacher';
                return (
                  <div key={staff.email} className="al-card rounded-[22px] p-4 space-y-2.5">
                    <div className="flex items-start justify-between gap-2">
                      <div className="min-w-0">
                        <div className="text-sm font-medium text-[#F5F2E8] truncate">
                          {staff.name}
                        </div>
                        <div className="text-[11px] text-[#A9B8AF] truncate">{staff.email}</div>
                        {staff.specialization && (
                          <div className="text-[10.5px] text-[#D9C293] mt-0.5 truncate">
                            {staff.specialization}
                          </div>
                        )}
                      </div>
                      <span className="al-btn-cream rounded-full px-2.5 py-0.5 text-[10px] shrink-0">
                        {roleLabel}
                      </span>
                    </div>

                    {!isPrimary && (
                      <div className="pt-2 border-t border-[#E2DBC4]/16 flex items-center justify-between gap-2">
                        <div className="flex items-center gap-1">
                          {(
                            [
                              { id: 'co_admin', label: 'Co-Admin' },
                              { id: 'hod', label: 'HOD' },
                              { id: 'teacher', label: 'Teacher' },
                            ] as const
                          ).map((r) => (
                            <button
                              key={r.id}
                              type="button"
                              onClick={() =>
                                onAddOrUpdateStaffRole({
                                  name: staff.name,
                                  email: staff.email,
                                  role: r.id,
                                  specialization: staff.specialization,
                                })
                              }
                              className={`px-2.5 h-7 rounded-full text-[10px] font-medium cursor-pointer ${
                                staff.role === r.id ? 'al-btn-cream' : 'al-btn-outline'
                              }`}
                            >
                              {r.label}
                            </button>
                          ))}
                        </div>
                        <button
                          type="button"
                          onClick={() => onRemoveStaffRole(staff.email)}
                          aria-label={`Remove ${staff.name}`}
                          className="p-1.5 text-[#F07D7D] hover:text-[#FCA5A5] cursor-pointer shrink-0"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {/* ADMIN TEACHERS (Add & Manage Teachers) */}
      {adminTab === 'teachers' && (
        <TeachersManagerPanel
          teachers={state.teachers}
          headingSubtitle="New teachers immediately appear in faculty listings, groups, live class scheduling, and Google Sheets."
          onAddTeacher={onAddTeacher}
          onRemoveTeacher={onRemoveTeacher}
        />
      )}

      {/* ADMIN COURSES */}
      {adminTab === 'courses' && (
        <div className="al-card rounded-[22px] p-4 space-y-3">
          <div className="flex items-center justify-between">
            <span className="font-display text-sm font-medium text-[#F5F2E8]">
              Academy Courses ({state.courses.length})
            </span>
            <button
              type="button"
              onClick={() => onNavigate('courses')}
              className="al-btn-cream rounded-full px-3.5 h-8 text-xs cursor-pointer"
            >
              Manage in Courses
            </button>
          </div>
          <div className="divide-y divide-[#E2DBC4]/16">
            {state.courses.map((c) => (
              <div key={c.id} className="py-2.5 flex items-center justify-between gap-2 text-xs">
                <span className="text-[#F5F2E8] font-medium">{c.title}</span>
                <span className="font-mono-num text-[#A9B8AF]">₹{c.groupFeeInr}/mo</span>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* ADMIN GROUPS (Create & Manage Halaqah Groups) */}
      {adminTab === 'groups' && (
        <div className="space-y-4 lg:grid lg:grid-cols-12 lg:gap-5 lg:space-y-0 lg:items-start">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              if (!groupName.trim()) return;
              onAddGroup({
                name: groupName.trim(),
                code: groupCode.trim() || String(100 + state.groups.length),
                teacher: groupTeacher.trim() || state.teachers[0]?.name || 'Al Shaikh Salman',
                schedule: groupSchedule.trim() || 'Mon, Wed, Fri • 8:00 PM',
                visibility: groupVisibility,
                section: groupSection,
                description: groupDesc.trim(),
              });
              setGroupName('');
              setGroupCode('');
              setGroupDesc('');
              setGroupSavedBanner(true);
              window.setTimeout(() => setGroupSavedBanner(false), 2400);
            }}
            className="al-card rounded-[24px] p-4 md:p-5 space-y-3.5 lg:col-span-5"
          >
            <div>
              <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
                Create New Halaqah Group
              </h3>
              <p className="text-[11px] text-[#A9B8AF] mt-0.5">
                Created groups immediately appear in Classes and Live Class group targeting.
              </p>
            </div>

            <div className="grid grid-cols-12 gap-2.5">
              <OutlinedInput
                label="Group Name"
                type="text"
                required
                value={groupName}
                onChange={(e) => setGroupName(e.target.value)}
                placeholder="e.g. Hifz Evening Circle"
                containerClassName="col-span-8"
              />
              <OutlinedInput
                label="Group ID"
                type="text"
                value={groupCode}
                onChange={(e) => setGroupCode(e.target.value)}
                placeholder={String(100 + state.groups.length)}
                containerClassName="col-span-4"
                className="font-mono-num"
              />
            </div>

            <OutlinedInput
              label="Assigned Teacher"
              type="text"
              value={groupTeacher}
              onChange={(e) => setGroupTeacher(e.target.value)}
            />

            {state.teachers.length > 0 && (
              <div className="flex flex-wrap gap-1.5">
                {state.teachers.slice(0, 6).map((t) => (
                  <button
                    key={t.id}
                    type="button"
                    onClick={() => setGroupTeacher(t.name)}
                    className={`h-7 px-2.5 rounded-full text-[10.5px] font-medium cursor-pointer ${
                      groupTeacher === t.name ? 'al-btn-cream' : 'al-btn-outline'
                    }`}
                  >
                    {t.name}
                  </button>
                ))}
              </div>
            )}

            <OutlinedInput
              label="Class Schedule"
              type="text"
              value={groupSchedule}
              onChange={(e) => setGroupSchedule(e.target.value)}
            />

            <div className="grid grid-cols-2 gap-2.5">
              <div className="space-y-1.5">
                <div className="text-[11px] text-[#A9B8AF]">Visibility</div>
                <div className="grid grid-cols-2 gap-1.5">
                  {(['PUBLIC', 'PRIVATE'] as const).map((vis) => (
                    <button
                      key={vis}
                      type="button"
                      onClick={() => setGroupVisibility(vis)}
                      className={`h-8 rounded-full text-[10.5px] font-medium cursor-pointer ${
                        groupVisibility === vis ? 'al-btn-cream' : 'al-btn-outline'
                      }`}
                    >
                      {vis}
                    </button>
                  ))}
                </div>
              </div>

              <div className="space-y-1.5">
                <div className="text-[11px] text-[#A9B8AF]">Section</div>
                <div className="flex flex-wrap gap-1">
                  {(
                    [
                      { val: 'MALE & FEMALE', label: 'All' },
                      { val: 'MALE', label: 'Male' },
                      { val: 'FEMALE', label: 'Female' },
                    ] as const
                  ).map((sec) => (
                    <button
                      key={sec.val}
                      type="button"
                      onClick={() => setGroupSection(sec.val)}
                      className={`h-8 px-2.5 rounded-full text-[10.5px] font-medium cursor-pointer ${
                        groupSection === sec.val ? 'al-btn-cream' : 'al-btn-outline'
                      }`}
                    >
                      {sec.label}
                    </button>
                  ))}
                </div>
              </div>
            </div>

            <OutlinedTextarea
              rows={2}
              value={groupDesc}
              onChange={(e) => setGroupDesc(e.target.value)}
              placeholder="Group Description & Recitation Focus (Optional)"
            />

            <button
              type="submit"
              className="w-full al-btn-cream rounded-full h-11 text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <Plus className="w-4 h-4" />
              <span>{groupSavedBanner ? 'Group Created & Synced ✓' : 'Create Group'}</span>
            </button>
          </form>

          <div className="space-y-3 lg:col-span-7">
            <div className="flex items-center justify-between px-1">
              <span className="font-display text-sm font-medium text-[#F5F2E8]">
                Active Halaqah Groups ({state.groups.length})
              </span>
            </div>

            <div className="space-y-3 md:grid md:grid-cols-2 md:gap-3.5 md:space-y-0">
              {state.groups.map((g) => (
                <div key={g.id} className="al-card rounded-[22px] p-4 space-y-2.5">
                  <div className="flex items-start justify-between gap-2">
                    <div className="min-w-0">
                      <div className="text-sm font-medium text-[#F5F2E8] truncate">{g.name}</div>
                      <div className="text-[11px] text-[#D9C293] mt-0.5 truncate">{g.teacher}</div>
                    </div>
                    <span className="al-chip rounded-full px-2.5 py-0.5 font-mono-num text-[10px] shrink-0">
                      ID {g.code}
                    </span>
                  </div>

                  <div className="text-[11px] text-[#A9B8AF]">
                    {g.visibility} • {g.section} • {g.membersCount} members
                  </div>
                  <div className="text-[10.5px] text-[#9CB0A4]">{g.schedule}</div>

                  <div className="pt-1 flex items-center justify-between gap-2">
                    <button
                      type="button"
                      onClick={() => onNavigate('classes')}
                      className="al-btn-outline rounded-full px-3.5 h-8 text-[11px] font-medium cursor-pointer"
                    >
                      Open in Classes
                    </button>
                    <button
                      type="button"
                      onClick={() => onDeleteGroup(g.id)}
                      aria-label={`Delete ${g.name}`}
                      className="p-1.5 text-[#F07D7D] hover:text-[#FCA5A5] cursor-pointer"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* ADMIN LOGIN INFO */}
      {adminTab === 'login-info' && (
        <div className="space-y-3">
          <div className="al-card rounded-[22px] p-4 flex flex-wrap items-center justify-between gap-2">
            <div>
              <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
                Login Audit Log ({state.loginHistory.length})
              </h3>
              <p className="text-[11px] text-[#A9B8AF]">
                All Google sign-ins, emails, numbers, and timestamps synced to Google Sheets.
              </p>
            </div>
            <button
              type="button"
              onClick={() => setAdminTab('google-sheets')}
              className="al-btn-cream rounded-full px-3.5 h-9 text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
            >
              <FileSpreadsheet className="w-3.5 h-3.5" />
              <span>Export Logins to Sheets</span>
            </button>
          </div>

          <div className="space-y-2.5 md:grid md:grid-cols-2 md:gap-3.5 md:space-y-0">
            {state.loginHistory.map((item) => (
              <div key={item.id} className="al-card rounded-[20px] p-3.5 space-y-1">
                <div className="flex items-center justify-between gap-2">
                  <div className="text-xs font-semibold text-[#F5F2E8] truncate">{item.name}</div>
                  <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] shrink-0">
                    {item.role}
                  </span>
                </div>
                <div className="text-[11px] text-[#D9C293] truncate">{item.email}</div>
                <div className="text-[10.5px] text-[#A9B8AF] font-mono-num">
                  {item.phone || 'No phone'} • {item.country} • {item.provider}
                </div>
                <div className="text-[10px] text-[#9CB0A4]">{item.loggedInAt}</div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* ADMIN ADMISSIONS / ENROLLMENTS */}
      {adminTab === 'enrollments' && (
        <div className="space-y-3">
          <div className="al-card rounded-[22px] p-4 flex flex-wrap items-center justify-between gap-2">
            <div>
              <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
                Course Admissions ({state.enrollments.length})
              </h3>
              <p className="text-[11px] text-[#A9B8AF]">
                Student names, emails, phone numbers, courses, and verified Razorpay IDs.
              </p>
            </div>
            <button
              type="button"
              onClick={() => setAdminTab('google-sheets')}
              className="al-btn-cream rounded-full px-3.5 h-9 text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
            >
              <FileSpreadsheet className="w-3.5 h-3.5" />
              <span>Save Admissions to Sheets</span>
            </button>
          </div>

          {state.enrollments.length === 0 ? (
            <div className="al-card rounded-[22px] p-6 text-center text-xs text-[#A9B8AF]">
              No new admissions recorded yet. Paid enrollments appear here immediately after Razorpay verification.
            </div>
          ) : (
            <div className="space-y-2.5 md:grid md:grid-cols-2 md:gap-3.5 md:space-y-0">
              {state.enrollments.map((enr) => {
                const course = state.courses.find((c) => c.id === enr.courseId);
                return (
                  <div key={`${enr.courseId}-${enr.enrolledAt}`} className="al-card rounded-[20px] p-4 space-y-1.5">
                    <div className="flex items-start justify-between gap-2">
                      <div className="min-w-0">
                        <div className="text-sm font-medium text-[#F5F2E8] truncate">
                          {enr.studentName || state.profile.name}
                        </div>
                        <div className="text-[11px] text-[#D9C293] truncate">
                          {course?.title || enr.courseId} • {enr.planType}
                        </div>
                      </div>
                      <span className="al-btn-cream rounded-full px-2.5 py-0.5 font-mono-num text-[10.5px] shrink-0">
                        {enr.amountInr ? `₹${enr.amountInr}` : 'Free'}
                      </span>
                    </div>
                    <div className="text-[11px] text-[#A9B8AF] truncate">
                      {enr.studentEmail || state.profile.email} • {enr.studentPhone || state.profile.phone}
                    </div>
                    <div className="text-[10.5px] font-mono-num text-[#9CB0A4]">
                      {enr.razorpayPaymentId || 'FREE_TRIAL'} • {enr.enrolledAt}
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      )}

      {/* ADMIN ACADEMY FEEDBACK VIEW */}
      {adminTab === 'feedback' && (
        <div className="space-y-3.5">
          <div className="al-card rounded-[24px] p-4 flex flex-wrap items-center justify-between gap-2">
            <div>
              <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
                Academy Feedback ({state.feedbackList.length})
              </h3>
              <p className="text-[11px] text-[#A9B8AF]">
                Student &amp; parent suggestions submitted via the Academy Feedback page.
              </p>
            </div>
            <span className="al-chip rounded-full px-3 py-1 text-[10.5px] font-mono-num">
              {state.feedbackList.filter((f) => f.status === 'new').length} New
            </span>
          </div>

          {state.feedbackList.length === 0 ? (
            <div className="al-card rounded-[24px] p-6 text-center text-xs text-[#A9B8AF]">
              No Academy Feedback submissions yet.
            </div>
          ) : (
            <div className="space-y-3 md:grid md:grid-cols-2 md:gap-3.5 md:space-y-0">
              {state.feedbackList.map((fb) => {
                const isReviewed = fb.status === 'reviewed';
                return (
                  <article
                    key={fb.id}
                    className="al-card rounded-[22px] p-4 space-y-2.5 flex flex-col justify-between"
                  >
                    <div className="space-y-2">
                      <div className="flex items-start justify-between gap-2">
                        <div className="min-w-0">
                          <div className="text-sm font-semibold text-[#F5F2E8] truncate">
                            {fb.studentName}
                          </div>
                          <div className="text-[11px] text-[#D9C293] truncate">
                            {fb.studentEmail || 'AL MAQRA Learner'}
                          </div>
                        </div>
                        <span
                          className={`rounded-full px-2.5 py-0.5 text-[10px] font-semibold shrink-0 border ${
                            isReviewed
                              ? 'border-[#38D36E]/60 bg-[#0B2A1C]/75 text-[#5AE08A]'
                              : 'border-[#EFE7D0]/65 bg-[#EFE7D0]/15 text-[#EFE7D0]'
                          }`}
                        >
                          {isReviewed ? 'REVIEWED' : 'NEW'}
                        </span>
                      </div>

                      <p className="text-xs text-[#DCE5DF] leading-relaxed al-card-inner rounded-2xl p-3">
                        {fb.message}
                      </p>
                    </div>

                    <div className="flex items-center justify-between gap-2 pt-1">
                      <div className="text-[10.5px] text-[#9CB0A4]">
                        {fb.category} • {fb.createdAt}
                      </div>
                      <button
                        type="button"
                        onClick={() => onToggleFeedbackStatus?.(fb.id)}
                        className={`rounded-full px-3 h-8 text-[11px] font-semibold cursor-pointer ${
                          isReviewed ? 'al-btn-outline' : 'al-btn-cream'
                        }`}
                      >
                        {isReviewed ? 'Mark New' : 'Mark Reviewed ✓'}
                      </button>
                    </div>
                  </article>
                );
              })}
            </div>
          )}
        </div>
      )}

      {(adminTab === 'invitations' ||
        adminTab === 'certificates' ||
        adminTab === 'notifications' ||
        adminTab === 'reports' ||
        adminTab === 'settings') && (
        <div className="al-card rounded-[24px] p-4 md:p-5 space-y-3.5">
          <div className="flex items-center justify-between gap-2">
            <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
              {activeAdminLabel}
            </h3>
            <span className="al-chip rounded-full px-3 py-0.5 text-[10.5px]">Live Synced</span>
          </div>

          {adminTab === 'invitations' && (
            <div className="space-y-3">
              <div className="al-card-inner rounded-2xl p-3.5 space-y-1.5">
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2 min-w-0">
                    <Link2 className="w-4 h-4 text-[#EFE7D0] shrink-0" />
                    <span className="font-mono-num text-xs text-[#F5F2E8] truncate">
                      https://almaqra.academy/invite?ref={state.referralCode}
                    </span>
                  </div>
                  <span className="text-[11px] text-[#38D36E] shrink-0">
                    ₹{state.referralCreditsInr} Credit
                  </span>
                </div>
                <p className="text-[11px] text-[#A9B8AF] leading-relaxed">
                  Invite a friend! Once your friend completes their ₹1,000 enrollment, you earn ₹250 off your next fee.
                </p>
              </div>

              {state.referralRewards.length === 0 ? (
                <div className="al-card-inner rounded-2xl p-4 text-center text-xs text-[#A9B8AF]">
                  No referral rewards unlocked yet. When a referred student completes a verified ₹1,000 payment, the referrer&apos;s ₹250 reward appears here.
                </div>
              ) : (
                <div className="space-y-2">
                  {state.referralRewards.map((rw) => (
                    <div
                      key={rw.id}
                      className="al-card-inner rounded-2xl p-3 flex items-center justify-between gap-2 text-xs"
                    >
                      <div className="min-w-0">
                        <div className="text-[#F5F2E8] font-medium truncate">
                          Referrer: <span className="font-mono-num">{rw.referrerCode}</span> • ₹{rw.amountInr}
                        </div>
                        <div className="text-[10.5px] text-[#A9B8AF] truncate">
                          Referred {rw.referredStudentName} ({rw.courseTitle}) • {rw.createdAt}
                        </div>
                      </div>
                      <span
                        className={`rounded-full px-2.5 py-0.5 text-[10px] font-semibold shrink-0 ${
                          rw.status === 'unlocked'
                            ? 'border border-[#38D36E]/60 bg-[#0A2C1D]/85 text-[#5AE08A]'
                            : 'al-chip text-[#A9B8AF]'
                        }`}
                      >
                        {rw.status === 'unlocked' ? 'UNLOCKED' : 'REDEEMED'}
                      </span>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {adminTab === 'notifications' && (
            <form
              onSubmit={(e) => {
                e.preventDefault();
                onAddTeacherNote(noteTitle || 'Academy Broadcast', noteBody || 'Class starts at 8:30 PM IST.');
                setNoteTitle('');
                setNoteBody('');
              }}
              className="space-y-3"
            >
              <OutlinedInput
                label="Announcement Title"
                value={noteTitle}
                onChange={(e) => setNoteTitle(e.target.value)}
                placeholder="e.g. Friday Tajweed Circle"
              />
              <OutlinedTextarea
                rows={2}
                value={noteBody}
                onChange={(e) => setNoteBody(e.target.value)}
                placeholder="Message to students & teachers..."
              />
              <button type="submit" className="al-btn-cream rounded-full px-5 h-10 text-xs cursor-pointer">
                Publish Announcement
              </button>
            </form>
          )}

          {adminTab !== 'invitations' && adminTab !== 'notifications' && (
            <div className="space-y-2 text-xs text-[#C8D4CC]">
              <div className="al-card-inner rounded-2xl p-3 flex items-center justify-between">
                <span>Active Academy Records</span>
                <span className="font-mono-num text-[#F5F2E8] font-semibold">
                  {state.studentsRoster.length} learners • {state.courses.length} courses
                </span>
              </div>
              <div className="al-card-inner rounded-2xl p-3 flex items-center justify-between">
                <span>Google Meet &amp; Sheets Official Host</span>
                <span className="font-mono-num text-[#EFE7D0]">{OFFICIAL_WORKSPACE_EMAIL}</span>
              </div>
              <div className="al-card-inner rounded-2xl p-3 flex items-center justify-between">
                <span>Cloud Database &amp; Workspace Sync</span>
                <span className="inline-flex items-center gap-1 text-[#38D36E]">
                  <CheckCircle2 className="w-3.5 h-3.5" /> Connected
                </span>
              </div>
              {adminTab === 'settings' && (
                <div className="space-y-3 pt-2 border-t border-[#E2DBC4]/16">
                  <form
                    onSubmit={(e) => {
                      e.preventDefault();
                      const trimmed = razorpayLinkDraft.trim();
                      if (!trimmed) {
                        onUpdateRazorpayPaymentLink('');
                        setRazorpayLinkFeedback('Razorpay Payment Link cleared.');
                        return;
                      }
                      const valid = normalizeRazorpayPaymentLink(trimmed);
                      if (!valid) {
                        setRazorpayLinkFeedback(
                          'Enter a valid HTTPS Razorpay link (https://rzp.io/..., https://pages.razorpay.com/..., or https://razorpay.me/...).'
                        );
                        return;
                      }
                      onUpdateRazorpayPaymentLink(valid);
                      setRazorpayLinkDraft(valid);
                      setRazorpayLinkFeedback('Razorpay Payment Link saved ✓');
                    }}
                    className="space-y-2.5"
                  >
                    <OutlinedInput
                      label="Razorpay Payment Link (https://rzp.io/...)"
                      type="url"
                      value={razorpayLinkDraft}
                      onChange={(e) => {
                        setRazorpayLinkDraft(e.target.value);
                        setRazorpayLinkFeedback(null);
                      }}
                      placeholder="https://rzp.io/l/your-payment-page"
                    />
                    {razorpayLinkFeedback && (
                      <div className="text-[11px] text-[#EFE7D0]">{razorpayLinkFeedback}</div>
                    )}
                    <button
                      type="submit"
                      className="w-full al-btn-cream rounded-full h-10 text-xs font-semibold cursor-pointer"
                    >
                      Save Razorpay Payment Link
                    </button>
                  </form>

                  <button
                    type="button"
                    onClick={() => setAdminTab('google-sheets')}
                    className="w-full al-btn-outline rounded-full h-10 text-xs font-medium cursor-pointer"
                  >
                    Open Google Sheets, Meet &amp; Razorpay Hub
                  </button>
                </div>
              )}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
