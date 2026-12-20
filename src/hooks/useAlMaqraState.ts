import { useCallback, useEffect, useRef, useState } from 'react';
import { User as FirebaseUser, onAuthStateChanged } from 'firebase/auth';
import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  limit,
  onSnapshot,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
} from 'firebase/firestore';
import {
  ACADEMY_TEACHERS,
  AssessmentRecordItem,
  CourseItem,
  FeedbackRecordItem,
  GroupMemberItem,
  GroupMessage,
  HALAQAH_GROUPS,
  HalaqahGroup,
  INITIAL_ACADEMY_COURSES,
  INITIAL_PAYMENTS,
  INITIAL_STUDENTS_ROSTER,
  LIVE_SESSIONS,
  LiveSessionItem,
  PaymentRecordItem,
  StaffRoleRecord,
  StaffRoleType,
  StudentRosterItem,
  TeacherProfile,
} from '../data/catalog';
import { SURAH_CATALOG } from '../data/surahs';
import {
  OFFICIAL_WORKSPACE_EMAIL,
  OperationType,
  auth,
  connectOfficialWorkspaceAccount,
  db,
  getWorkspaceAccessToken,
  getWorkspaceConnectedEmail,
  handleFirestoreError,
  signInWithGoogle,
  signOutUser,
  subscribeWorkspaceAuth,
} from '../lib/firebase';
import { normalizeGoogleMeetUrl } from '../lib/googleWorkspace';

export type AppLanguage = 'en' | 'ar' | 'ur';
export type JuzStatus = 'not_started' | 'in_progress' | 'completed';

export interface JuzEntry {
  status: JuzStatus;
  percent: number;
}

export interface UserProfileState {
  name: string;
  firstName: string;
  email: string;
  photoUrl?: string;
  country: string;
  gender: string;
  phone: string;
  dateOfBirth: string;
  showProgressToGroup: boolean;
  role: string;
  dailyGoalPages: number;
  dailyGoalMinutes: number;
  todayPagesLogged: number;
  todayVersesLogged: number;
  totalMinutesRead: number;
  streakDays: number;
  liveSessionsJoined: number;
  khatmTargetDays: number;
  pagesCompletedTotal: number;
  versesCompletedTotal: number;
  dailyReminderEnabled: boolean;
  reminderTime: string;
  reminderDays?: string[];
  reminderLabel?: string;
  reminderSound?: boolean;
  pushNotificationsEnabled: boolean;
  language: AppLanguage;
}

export interface EnrollmentRecord {
  courseId: string;
  planType: 'Free Trial' | 'Group' | 'Individual';
  enrolledAt: string;
  studentName?: string;
  studentEmail?: string;
  studentPhone?: string;
  preferredTiming?: string;
  level?: string;
  notes?: string;
  razorpayPaymentId?: string;
  amountInr?: number;
  referralCodeApplied?: string;
  discountInr?: number;
}

export interface ReferralRewardRecord {
  id: string;
  referrerCode: string;
  referredStudentName: string;
  referredStudentEmail: string;
  paymentId: string;
  courseTitle: string;
  amountInr: number;
  status: 'unlocked' | 'redeemed';
  createdAt: string;
  redeemedAt?: string;
  redeemedForCourse?: string;
}

export interface LoginAuditItem {
  id: string;
  name: string;
  email: string;
  phone: string;
  role: string;
  country: string;
  provider: string;
  loggedInAt: string;
}

export interface AcademyFeatureConfig {
  misharyAudioEnabled: boolean;
  specialDayBannerEnabled: boolean;
  dailyQuotesEnabled: boolean;
  razorpayPaymentLink: string;
}

export type AcademyToggleKey =
  | 'misharyAudioEnabled'
  | 'specialDayBannerEnabled'
  | 'dailyQuotesEnabled';

export interface CloudNotificationItem {
  id: string;
  title: string;
  body: string;
  category: string;
  read: boolean;
}

export interface AlMaqraPersistedState {
  profile: UserProfileState;
  academyConfig: AcademyFeatureConfig;
  courses: CourseItem[];
  groups: HalaqahGroup[];
  teachers: TeacherProfile[];
  staffRoles: StaffRoleRecord[];
  liveSessions: LiveSessionItem[];
  assessments: AssessmentRecordItem[];
  payments: PaymentRecordItem[];
  studentsRoster: StudentRosterItem[];
  loginHistory: LoginAuditItem[];
  feedbackList: FeedbackRecordItem[];
  teacherNotes: { id: string; title: string; body: string; date: string }[];
  juzProgress: Record<number, JuzEntry>;
  weeklyAyatLog: number[];
  joinedGroupIds: string[];
  groupMessages: Record<string, GroupMessage[]>;
  enrollments: EnrollmentRecord[];
  bookmarkedSurahs: number[];
  lastReadSurah: number;
  activeStudyPlanId: string | null;
  registeredLiveIds: string[];
  referralCode: string;
  referralCreditsInr: number;
  referralRewards: ReferralRewardRecord[];
  donationsTotalInr: number;
}

const STORAGE_KEY = 'al_maqra_web_state_v4';
const PRIMARY_ADMIN_EMAIL = 'muhammadkerala2165@gmail.com';

const clampInt = (val: number, min: number, max: number) =>
  Math.max(min, Math.min(max, Math.round(Number.isFinite(val) ? val : min)));

const sanitizeId = (raw: string) =>
  raw.replace(/[^a-zA-Z0-9_-]/g, '_').slice(0, 120) || 'item';

const createDefaultJuzMap = (): Record<number, JuzEntry> => {
  const map: Record<number, JuzEntry> = {};
  for (let i = 1; i <= 30; i += 1) {
    if (i === 1) {
      map[i] = { status: 'completed', percent: 100 };
    } else if (i === 2) {
      map[i] = { status: 'in_progress', percent: 55 };
    } else {
      map[i] = { status: 'not_started', percent: 0 };
    }
  }
  return map;
};

const createDefaultGroupMessages = (): Record<string, GroupMessage[]> => {
  const map: Record<string, GroupMessage[]> = {};
  for (const g of HALAQAH_GROUPS) {
    map[g.id] = g.initialMessages;
  }
  return map;
};

const DEFAULT_STATE: AlMaqraPersistedState = {
  profile: {
    name: 'Muhammad S Hameed',
    firstName: 'Muhammad',
    email: 'muhammadkerala2165@gmail.com',
    country: 'India',
    gender: 'Male',
    phone: '8547182165',
    dateOfBirth: '2004-04-05',
    showProgressToGroup: true,
    role: 'Primary Admin',
    dailyGoalPages: 21,
    dailyGoalMinutes: 20,
    todayPagesLogged: 28,
    todayVersesLogged: 297,
    totalMinutesRead: 80,
    streakDays: 3,
    liveSessionsJoined: 5,
    khatmTargetDays: 30,
    pagesCompletedTotal: 32,
    versesCompletedTotal: 338,
    dailyReminderEnabled: true,
    reminderTime: '06:30',
    reminderDays: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    reminderLabel: 'Daily Qur’an Wird',
    reminderSound: true,
    pushNotificationsEnabled: true,
    language: 'en',
  },
  academyConfig: {
    misharyAudioEnabled: true,
    specialDayBannerEnabled: false,
    dailyQuotesEnabled: true,
    razorpayPaymentLink: '',
  },
  courses: INITIAL_ACADEMY_COURSES,
  groups: HALAQAH_GROUPS,
  teachers: ACADEMY_TEACHERS.map((t) => ({
    ...t,
    email: `${t.id}@almaqra.academy`,
  })),
  staffRoles: [
    {
      id: 'staff-primary',
      name: 'Muhammad S Hameed',
      email: 'muhammadkerala2165@gmail.com',
      role: 'admin',
      specialization: 'Founder & Primary Administrator',
      active: true,
    },
    {
      id: 'staff-hod-1',
      name: 'Al Shaikh Salman',
      email: 'salman@almaqra.academy',
      role: 'hod',
      secondaryRole: 'teacher',
      specialization: 'Tajweed & Makharij Department',
      active: true,
    },
    {
      id: 'staff-teacher-1',
      name: 'Al Shaikh Shuraim',
      email: 'shuraim@almaqra.academy',
      role: 'teacher',
      specialization: 'Nazira & Mushaf Fluency',
      active: true,
    },
    {
      id: 'staff-teacher-2',
      name: 'Ustadha Maryam K.',
      email: 'maryam@almaqra.academy',
      role: 'teacher',
      specialization: 'Sisters Tajweed & Nazira',
      active: true,
    },
  ],
  liveSessions: LIVE_SESSIONS,
  assessments: [],
  payments: INITIAL_PAYMENTS,
  studentsRoster: INITIAL_STUDENTS_ROSTER,
  loginHistory: [
    {
      id: 'login-seed-1',
      name: 'Muhammad S Hameed',
      email: 'muhammadkerala2165@gmail.com',
      phone: '8547182165',
      role: 'Primary Admin',
      country: 'India',
      provider: 'Google OAuth',
      loggedInAt: '08 Dec 2026 • 09:45 AM',
    },
    {
      id: 'login-seed-2',
      name: 'Al Shaikh Salman',
      email: 'salman@almaqra.academy',
      phone: '+91 9497577616',
      role: 'HOD',
      country: 'India',
      provider: 'Google OAuth',
      loggedInAt: '08 Dec 2026 • 10:15 AM',
    },
  ],
  feedbackList: [
    {
      id: 'fb-seed-1',
      studentName: 'Sabirahakkim',
      studentEmail: 'sabirahakkim@gmail.com',
      category: 'Live Classes',
      message: 'Alhamdulillah, the sisters Tajweed circle and Mishary recitation repeat controls are super helpful!',
      status: 'new',
      createdAt: '08 Dec 2026 • 08:20 PM',
    },
    {
      id: 'fb-seed-2',
      studentName: 'RUWAD',
      studentEmail: 'ruwad.learn@gmail.com',
      category: 'General',
      message: 'JazakAllahu Khayran to Al Shaikh Salman for patient Makharij corrections in every class.',
      status: 'reviewed',
      createdAt: '07 Dec 2026 • 06:15 PM',
    },
  ],
  teacherNotes: [
    {
      id: 'note-1',
      title: 'Juz 1 Makharij Feedback',
      body: 'Al Shaikh Salman: Clear articulation on throat letters (ع، ح). Focus on 2-count Ghunnah in Surah Al-Baqarah Ayat 1–20.',
      date: '07 Dec 2026',
    },
  ],
  juzProgress: createDefaultJuzMap(),
  weeklyAyatLog: [18, 24, 30, 22, 42, 26, 28],
  joinedGroupIds: ['al-maqra-official', 'tajweed-basic-group'],
  groupMessages: createDefaultGroupMessages(),
  enrollments: [],
  bookmarkedSurahs: [1, 36, 67, 112],
  lastReadSurah: 1,
  activeStudyPlanId: null,
  registeredLiveIds: ['live-1'],
  referralCode: 'MAQRA-CGUE0Y',
  referralCreditsInr: 0,
  referralRewards: [],
  donationsTotalInr: 0,
};

function loadInitialState(): AlMaqraPersistedState {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return DEFAULT_STATE;
    const parsed = JSON.parse(raw) as Partial<AlMaqraPersistedState>;
    return {
      ...DEFAULT_STATE,
      ...parsed,
      profile: {
        ...DEFAULT_STATE.profile,
        ...(parsed.profile ?? {}),
      },
      academyConfig: {
        ...DEFAULT_STATE.academyConfig,
        ...(parsed.academyConfig ?? {}),
      },
      courses: parsed.courses && parsed.courses.length > 0 ? parsed.courses : DEFAULT_STATE.courses,
      groups: parsed.groups && parsed.groups.length > 0 ? parsed.groups : DEFAULT_STATE.groups,
      teachers:
        parsed.teachers && parsed.teachers.length > 0 ? parsed.teachers : DEFAULT_STATE.teachers,
      staffRoles:
        parsed.staffRoles && parsed.staffRoles.length > 0
          ? parsed.staffRoles
          : DEFAULT_STATE.staffRoles,
      liveSessions: (
        parsed.liveSessions && parsed.liveSessions.length > 0
          ? parsed.liveSessions
          : DEFAULT_STATE.liveSessions
      ).map((s) => ({
        ...s,
        meetLink: normalizeGoogleMeetUrl(s.meetLink) || '',
      })),
      payments:
        parsed.payments && parsed.payments.length > 0 ? parsed.payments : DEFAULT_STATE.payments,
      studentsRoster:
        parsed.studentsRoster && parsed.studentsRoster.length > 0
          ? parsed.studentsRoster
          : DEFAULT_STATE.studentsRoster,
      loginHistory:
        parsed.loginHistory && parsed.loginHistory.length > 0
          ? parsed.loginHistory
          : DEFAULT_STATE.loginHistory,
      feedbackList:
        parsed.feedbackList && parsed.feedbackList.length > 0
          ? parsed.feedbackList
          : DEFAULT_STATE.feedbackList,
      referralCreditsInr:
        typeof parsed.referralCreditsInr === 'number' && Number.isFinite(parsed.referralCreditsInr)
          ? Math.max(0, parsed.referralCreditsInr)
          : 0,
      referralRewards: Array.isArray(parsed.referralRewards) ? parsed.referralRewards : [],
      juzProgress: {
        ...DEFAULT_STATE.juzProgress,
        ...(parsed.juzProgress ?? {}),
      },
      groupMessages: {
        ...DEFAULT_STATE.groupMessages,
        ...(parsed.groupMessages ?? {}),
      },
    };
  } catch {
    return DEFAULT_STATE;
  }
}

function formatRoleLabel(role: string | undefined, email: string | null | undefined): string {
  if (email?.toLowerCase() === PRIMARY_ADMIN_EMAIL) return 'Primary Admin';
  switch (role) {
    case 'admin':
      return 'Primary Admin';
    case 'co_admin':
      return 'Co-Admin';
    case 'hod':
      return 'HOD';
    case 'teacher':
      return 'Teacher';
    default:
      return 'Student';
  }
}

export function useAlMaqraState() {
  const [state, setState] = useState<AlMaqraPersistedState>(loadInitialState);
  const [authReady, setAuthReady] = useState(false);
  const [firebaseUser, setFirebaseUser] = useState<FirebaseUser | null>(null);
  const [authBusy, setAuthBusy] = useState(false);
  const [authError, setAuthError] = useState<string | null>(null);
  const [notifications, setNotifications] = useState<CloudNotificationItem[]>([]);
  const [workspaceToken, setWorkspaceToken] = useState<string | null>(() =>
    getWorkspaceAccessToken()
  );
  const [workspaceEmail, setWorkspaceEmail] = useState<string | null>(() =>
    getWorkspaceConnectedEmail()
  );
  const profileDocReadyRef = useRef(false);
  const stateRef = useRef(state);
  stateRef.current = state;

  useEffect(() => {
    return subscribeWorkspaceAuth(() => {
      setWorkspaceToken(getWorkspaceAccessToken());
      setWorkspaceEmail(getWorkspaceConnectedEmail());
    });
  }, []);

  // Persist local cache
  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      // ignore storage errors
    }
  }, [state]);

  // Keep document direction synced with chosen language
  useEffect(() => {
    const isRtl = state.profile.language === 'ar' || state.profile.language === 'ur';
    document.documentElement.dir = isRtl ? 'rtl' : 'ltr';
    document.documentElement.lang = state.profile.language;
  }, [state.profile.language]);

  // Subscribe to Firebase Auth state
  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, (user) => {
      setFirebaseUser(user);
      setAuthReady(true);
      if (!user) {
        profileDocReadyRef.current = false;
        setNotifications([]);
      }
    });
    return unsubscribe;
  }, []);

  const uid = firebaseUser?.uid ?? null;
  const isAdminUser =
    Boolean(firebaseUser?.emailVerified) &&
    firebaseUser?.email?.toLowerCase() === PRIMARY_ADMIN_EMAIL;
  const isAdminOrCoAdminUser =
    isAdminUser ||
    (!firebaseUser && state.profile.email.toLowerCase() === PRIMARY_ADMIN_EMAIL) ||
    Boolean(
      firebaseUser?.email &&
        state.staffRoles.some(
          (s) =>
            s.active &&
            s.email.toLowerCase() === firebaseUser.email?.toLowerCase() &&
            (s.role === 'co_admin' || s.role === 'admin')
        )
    );
  const isHodOrAdminUser =
    isAdminOrCoAdminUser ||
    Boolean(
      firebaseUser?.email &&
        state.staffRoles.some(
          (s) =>
            s.active &&
            s.email.toLowerCase() === firebaseUser.email?.toLowerCase() &&
            s.role === 'hod'
        )
    );
  const isTeacherOrAboveUser =
    isHodOrAdminUser ||
    Boolean(
      firebaseUser?.email &&
        state.staffRoles.some(
          (s) =>
            s.active &&
            s.email.toLowerCase() === firebaseUser.email?.toLowerCase() &&
            (s.role === 'teacher' || s.secondaryRole === 'teacher')
        )
    );

  // Ensure /users/{uid} exists on sign-in, then attach live Firestore listeners
  useEffect(() => {
    if (!authReady || !uid || !firebaseUser) return;

    let cancelled = false;
    const unsubs: (() => void)[] = [];

    const bootstrapAndListen = async () => {
      const userDocPath = `users/${uid}`;
      const userRef = doc(db, 'users', uid);

      try {
        const snap = await getDoc(userRef);
        if (cancelled) return;

        if (!snap.exists()) {
          const cur = stateRef.current.profile;
          const displayName = (firebaseUser.displayName || cur.name || 'Al Maqra Learner')
            .trim()
            .slice(0, 80);
          const email = (firebaseUser.email || '').trim().slice(0, 120);
          const role =
            firebaseUser.emailVerified && email.toLowerCase() === PRIMARY_ADMIN_EMAIL
              ? 'admin'
              : 'student';
          const referralCode = `MAQRA-${uid.slice(0, 6).toUpperCase()}`;

          await setDoc(userRef, {
            userId: uid,
            displayName,
            email,
            photoUrl: (firebaseUser.photoURL || '').slice(0, 400),
            phone: (cur.phone || '').slice(0, 30),
            country: (cur.country || 'India').slice(0, 60),
            gender: cur.gender === 'Female' ? 'Female' : 'Male',
            role,
            preferredLanguage: cur.language,
            remindersEnabled: Boolean(cur.dailyReminderEnabled),
            dailyGoalMinutes: clampInt(cur.dailyGoalMinutes, 5, 240),
            dailyGoalUnit: 'pages',
            dailyGoalTarget: clampInt(cur.dailyGoalPages, 1, 6236),
            todayRecitedPages: clampInt(cur.todayPagesLogged, 0, 604),
            todayRecitedVerses: clampInt(cur.todayVersesLogged, 0, 6236),
            totalReadingMinutes: clampInt(cur.totalMinutesRead, 0, 1000000),
            khatmTargetDays: clampInt(cur.khatmTargetDays, 7, 730),
            khatmRecitedPages: clampInt(cur.pagesCompletedTotal, 0, 604),
            khatmRecitedVerses: clampInt(cur.versesCompletedTotal, 0, 6236),
            streakDays: clampInt(cur.streakDays, 0, 10000),
            attendedSessionsCount: clampInt(cur.liveSessionsJoined, 0, 10000),
            lastReadSurah: clampInt(stateRef.current.lastReadSurah, 1, 114),
            lastReadAyah: 1,
            referralCode,
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        }
        profileDocReadyRef.current = true;
      } catch (error) {
        if (!cancelled) {
          handleFirestoreError(error, OperationType.WRITE, userDocPath);
        }
        return;
      }

      if (cancelled) return;

      // 1. Live User Profile listener
      unsubs.push(
        onSnapshot(
          userRef,
          (snapshot) => {
            if (!snapshot.exists()) return;
            const d = snapshot.data();
            const fullName =
              typeof d.displayName === 'string' && d.displayName.trim()
                ? d.displayName.trim()
                : firebaseUser.displayName || stateRef.current.profile.name;
            const lang: AppLanguage =
              d.preferredLanguage === 'ar' || d.preferredLanguage === 'ur'
                ? d.preferredLanguage
                : 'en';

            setState((prev) => {
              const nextRefCode =
                typeof d.referralCode === 'string' && d.referralCode
                  ? d.referralCode
                  : prev.referralCode;
              const unlockedFromRewards = prev.referralRewards
                .filter(
                  (r) =>
                    r.status === 'unlocked' &&
                    r.referrerCode.toUpperCase() === nextRefCode.toUpperCase()
                )
                .reduce((sum, r) => sum + r.amountInr, 0);
              const cloudCredits =
                typeof d.referralCreditsInr === 'number' && Number.isFinite(d.referralCreditsInr)
                  ? Math.max(0, Math.round(d.referralCreditsInr))
                  : 0;
              return {
                ...prev,
                lastReadSurah:
                  typeof d.lastReadSurah === 'number'
                    ? clampInt(d.lastReadSurah, 1, 114)
                    : prev.lastReadSurah,
                referralCode: nextRefCode,
                referralCreditsInr: Math.max(cloudCredits, unlockedFromRewards),
                profile: {
                  ...prev.profile,
                  name: fullName,
                  firstName: fullName.split(/\s+/)[0] || prev.profile.firstName,
                email:
                  typeof d.email === 'string' && d.email
                    ? d.email
                    : firebaseUser.email || prev.profile.email,
                photoUrl:
                  typeof d.photoUrl === 'string' && d.photoUrl
                    ? d.photoUrl
                    : firebaseUser.photoURL || prev.profile.photoUrl,
                country: typeof d.country === 'string' && d.country ? d.country : prev.profile.country,
                gender: typeof d.gender === 'string' && d.gender ? d.gender : prev.profile.gender,
                phone: typeof d.phone === 'string' ? d.phone : prev.profile.phone,
                role: formatRoleLabel(typeof d.role === 'string' ? d.role : undefined, firebaseUser.email),
                dailyGoalMinutes:
                  typeof d.dailyGoalMinutes === 'number'
                    ? d.dailyGoalMinutes
                    : prev.profile.dailyGoalMinutes,
                dailyGoalPages:
                  typeof d.dailyGoalTarget === 'number'
                    ? d.dailyGoalTarget
                    : prev.profile.dailyGoalPages,
                todayPagesLogged:
                  typeof d.todayRecitedPages === 'number'
                    ? d.todayRecitedPages
                    : prev.profile.todayPagesLogged,
                todayVersesLogged:
                  typeof d.todayRecitedVerses === 'number'
                    ? d.todayRecitedVerses
                    : prev.profile.todayVersesLogged,
                totalMinutesRead:
                  typeof d.totalReadingMinutes === 'number'
                    ? d.totalReadingMinutes
                    : prev.profile.totalMinutesRead,
                streakDays:
                  typeof d.streakDays === 'number' ? d.streakDays : prev.profile.streakDays,
                liveSessionsJoined:
                  typeof d.attendedSessionsCount === 'number'
                    ? d.attendedSessionsCount
                    : prev.profile.liveSessionsJoined,
                khatmTargetDays:
                  typeof d.khatmTargetDays === 'number'
                    ? d.khatmTargetDays
                    : prev.profile.khatmTargetDays,
                pagesCompletedTotal:
                  typeof d.khatmRecitedPages === 'number'
                    ? d.khatmRecitedPages
                    : prev.profile.pagesCompletedTotal,
                versesCompletedTotal:
                  typeof d.khatmRecitedVerses === 'number'
                    ? d.khatmRecitedVerses
                    : prev.profile.versesCompletedTotal,
                dailyReminderEnabled:
                  typeof d.remindersEnabled === 'boolean'
                    ? d.remindersEnabled
                    : prev.profile.dailyReminderEnabled,
                language: lang,
              },
            };
          });
          },
          (error) => {
            handleFirestoreError(error, OperationType.GET, userDocPath);
          }
        )
      );

      // 2. Live 30-Juz progress listener
      const juzPath = `users/${uid}/juzProgress`;
      unsubs.push(
        onSnapshot(
          query(collection(db, juzPath), limit(30)),
          (snap) => {
            if (snap.empty) return;
            setState((prev) => {
              const nextMap = { ...prev.juzProgress };
              snap.docs.forEach((docSnap) => {
                const d = docSnap.data();
                const num = Number(d.juzNumber);
                if (num >= 1 && num <= 30) {
                  const status: JuzStatus =
                    d.status === 'completed' || d.status === 'in_progress'
                      ? d.status
                      : 'not_started';
                  nextMap[num] = {
                    status,
                    percent: clampInt(Number(d.completionPercent ?? 0), 0, 100),
                  };
                }
              });
              return { ...prev, juzProgress: nextMap };
            });
          },
          (error) => {
            handleFirestoreError(error, OperationType.LIST, juzPath);
          }
        )
      );

      // 3. Live Bookmarks listener
      const bookmarksPath = `users/${uid}/bookmarks`;
      unsubs.push(
        onSnapshot(
          query(collection(db, bookmarksPath), limit(114)),
          (snap) => {
            if (snap.empty) return;
            const nums = snap.docs
              .map((docSnap) => Number(docSnap.data().surahNumber))
              .filter((n) => Number.isInteger(n) && n >= 1 && n <= 114);
            if (nums.length > 0) {
              setState((prev) => ({ ...prev, bookmarkedSurahs: Array.from(new Set(nums)) }));
            }
          },
          (error) => {
            handleFirestoreError(error, OperationType.LIST, bookmarksPath);
          }
        )
      );

      // 4. Live Active Courses listener
      const coursesPath = 'courses';
      unsubs.push(
        onSnapshot(
          query(collection(db, coursesPath), where('active', '==', true), limit(50)),
          (snap) => {
            if (snap.empty) return;
            const cloudCourses: CourseItem[] = snap.docs.map((docSnap) => {
              const d = docSnap.data();
              const modeRaw = typeof d.mode === 'string' ? d.mode.toLowerCase() : 'online';
              const mode: CourseItem['mode'] =
                modeRaw === 'offline' ? 'Offline' : modeRaw === 'both' ? 'Both' : 'Online';
              return {
                id: docSnap.id,
                title: typeof d.title === 'string' ? d.title : 'AL MAQRA COURSE',
                arabicTitle:
                  typeof d.arabicTitle === 'string' && d.arabicTitle
                    ? d.arabicTitle
                    : 'بَرْنَامَج المَقْرَأ',
                category:
                  d.category === 'Nazirah' ||
                  d.category === 'Tajweed' ||
                  d.category === 'Hifz' ||
                  d.category === 'Maqamath' ||
                  d.category === 'Tafseer'
                    ? d.category
                    : 'Tajweed',
                mode,
                level: typeof d.level === 'string' ? d.level : 'All Levels',
                duration: '12 Weeks',
                schedule:
                  typeof d.schedule === 'string' && d.schedule
                    ? d.schedule
                    : 'Mon, Wed, Fri • 8:00 PM',
                groupFeeInr: Number(d.groupFeeInr ?? 1000),
                individualFeeInr:
                  typeof d.individualFeeInr === 'number' ? d.individualFeeInr : null,
                instructor:
                  typeof d.teacherName === 'string' && d.teacherName
                    ? d.teacherName
                    : 'Al Shaikh Salman',
                summary:
                  typeof d.overview === 'string' && d.overview
                    ? d.overview
                    : 'Structured AL MAQRA program with certified Mashayikh.',
                outcomes: Array.isArray(d.outcomes)
                  ? d.outcomes.filter((x): x is string => typeof x === 'string')
                  : ['Live teacher guidance and assessment'],
                modulesCount: 12,
              };
            });
            setState((prev) => ({ ...prev, courses: cloudCourses }));
          },
          (error) => {
            handleFirestoreError(error, OperationType.LIST, coursesPath);
          }
        )
      );

      // 5. Live Enrollments listener (scoped to current user)
      const enrollmentsPath = 'enrollments';
      unsubs.push(
        onSnapshot(
          query(collection(db, enrollmentsPath), where('userId', '==', uid), limit(50)),
          (snap) => {
            const list: EnrollmentRecord[] = snap.docs.map((docSnap) => {
              const d = docSnap.data();
              return {
                courseId: String(d.courseId ?? docSnap.id),
                planType: d.feePlan === 'individual' ? 'Individual' : 'Group',
                enrolledAt: 'Synced',
              };
            });
            setState((prev) => ({ ...prev, enrollments: list }));
          },
          (error) => {
            handleFirestoreError(error, OperationType.LIST, enrollmentsPath);
          }
        )
      );

      // 6. Live Notifications listener (scoped to current user)
      const notificationsPath = 'notifications';
      unsubs.push(
        onSnapshot(
          query(collection(db, notificationsPath), where('userId', '==', uid), limit(25)),
          (snap) => {
            const items: CloudNotificationItem[] = snap.docs
              .map((docSnap) => {
                const d = docSnap.data();
                return {
                  id: docSnap.id,
                  title: String(d.title ?? 'Academy Update'),
                  body: String(d.body ?? ''),
                  category: String(d.category ?? 'announcement'),
                  read: Boolean(d.read),
                };
              })
              .filter((item) => !item.read);
            setNotifications(items);
          },
          (error) => {
            handleFirestoreError(error, OperationType.LIST, notificationsPath);
          }
        )
      );

      // 7. Live Academy Feedback listener (for Admin & Co-Admin review)
      if (isAdminUser) {
        const feedbacksPath = 'feedbacks';
        unsubs.push(
          onSnapshot(
            query(collection(db, feedbacksPath), limit(100)),
            (snap) => {
              if (snap.empty) return;
              const cloudFeedback: FeedbackRecordItem[] = snap.docs.map((docSnap) => {
                const d = docSnap.data();
                return {
                  id: docSnap.id,
                  studentName: String(d.studentName ?? 'Learner'),
                  studentEmail: String(d.studentEmail ?? ''),
                  category: String(d.category ?? 'General'),
                  message: String(d.message ?? ''),
                  status: d.status === 'reviewed' ? 'reviewed' : 'new',
                  createdAt: 'Synced from Cloud',
                };
              });
              setState((prev) => {
                const existingIds = new Set(cloudFeedback.map((f) => f.id));
                const localOnly = prev.feedbackList.filter((f) => !existingIds.has(f.id));
                return {
                  ...prev,
                  feedbackList: [...cloudFeedback, ...localOnly],
                };
              });
            },
            () => {
              // keep local feedback list if offline or restricted
            }
          )
        );
      }

      // 8. Live Classes listener (real-time Google Meet links across devices)
      const liveClassesPath = 'liveClasses';
      const liveClassesQuery = isTeacherOrAboveUser
        ? query(collection(db, liveClassesPath), limit(60))
        : query(collection(db, liveClassesPath), where('isPublic', '==', true), limit(60));
      unsubs.push(
        onSnapshot(
          liveClassesQuery,
          (snap) => {
            if (snap.empty) return;
            const cloudSessions: LiveSessionItem[] = snap.docs.map((docSnap) => {
              const d = docSnap.data();
              const statusRaw = typeof d.status === 'string' ? d.status.toLowerCase() : 'upcoming';
              const status: LiveSessionItem['status'] =
                statusRaw === 'ongoing'
                  ? 'Ongoing'
                  : statusRaw === 'completed'
                    ? 'Completed'
                    : 'Upcoming';
              const genderRaw = typeof d.gender === 'string' ? d.gender.toLowerCase() : 'all';
              const section: LiveSessionItem['section'] =
                genderRaw === 'male'
                  ? 'MALE'
                  : genderRaw === 'female'
                    ? 'FEMALE'
                    : 'MALE & FEMALE';
              const validMeet = normalizeGoogleMeetUrl(
                typeof d.meetLink === 'string' ? d.meetLink : ''
              );
              return {
                id: docSnap.id,
                title: String(d.title ?? 'AL MAQRA Live Class'),
                instructor: String(d.teacherName ?? 'Al Shaikh Salman'),
                teacherEmail:
                  typeof d.teacherEmail === 'string' && d.teacherEmail
                    ? d.teacherEmail
                    : OFFICIAL_WORKSPACE_EMAIL,
                dayTime: String(d.scheduledLabel ?? 'Scheduled'),
                track: String(d.courseTitle ?? 'TAJWEED – BASIC LEVEL'),
                section,
                seatsOpen: 10,
                roomCode: `MEET-${String(d.groupCode || d.groupId || '0100')}`,
                meetLink: validMeet || '',
                durationMins: Number(d.durationMinutes ?? 45),
                groupId: String(d.groupCode || d.groupId || '0100'),
                isPrivate: d.isPublic === false,
                attendees: Array.isArray(d.attendeeUids)
                  ? d.attendeeUids.filter((x): x is string => typeof x === 'string')
                  : [],
                expectedCount: Math.max(
                  1,
                  Array.isArray(d.authorizedStudentUids) ? d.authorizedStudentUids.length : 1
                ),
                status,
              };
            });
            setState((prev) => {
              const cloudMap = new Map(cloudSessions.map((s) => [s.id, s]));
              const localOnly = prev.liveSessions.filter((s) => !cloudMap.has(s.id));
              return {
                ...prev,
                liveSessions: [...cloudSessions, ...localOnly],
              };
            });
          },
          () => {
            // keep local sessions if offline or restricted
          }
        )
      );
    };

    void bootstrapAndListen();

    return () => {
      cancelled = true;
      unsubs.forEach((fn) => fn());
    };
  }, [authReady, uid, firebaseUser]);

  const syncUserFields = useCallback(
    async (fields: Record<string, unknown>) => {
      if (!uid || !profileDocReadyRef.current) return;
      const path = `users/${uid}`;
      try {
        await updateDoc(doc(db, 'users', uid), {
          ...fields,
          updatedAt: serverTimestamp(),
        });
      } catch (error) {
        handleFirestoreError(error, OperationType.UPDATE, path);
      }
    },
    [uid]
  );

  const recordLoginAudit = useCallback(
    (user: { name: string; email: string; phone?: string; role?: string; country?: string; provider?: string }) => {
      const stamp = new Date().toLocaleString('en-GB', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
      });
      const item: LoginAuditItem = {
        id: `login-${Date.now()}`,
        name: user.name || 'Al Maqra User',
        email: user.email || '',
        phone: user.phone || stateRef.current.profile.phone || '',
        role: user.role || stateRef.current.profile.role || 'Student',
        country: user.country || stateRef.current.profile.country || 'India',
        provider: user.provider || 'Google OAuth',
        loggedInAt: stamp,
      };
      setState((prev) => ({
        ...prev,
        loginHistory: [item, ...prev.loginHistory].slice(0, 200),
      }));
    },
    []
  );

  const handleSignInWithGoogle = async () => {
    setAuthBusy(true);
    setAuthError(null);
    try {
      const result = await signInWithGoogle();
      recordLoginAudit({
        name: result.user.displayName || stateRef.current.profile.name,
        email: result.user.email || stateRef.current.profile.email,
        role: formatRoleLabel(undefined, result.user.email),
        provider: 'Google OAuth (Meet & Sheets)',
      });
    } catch (error) {
      const msg = error instanceof Error ? error.message : 'Google Sign-In failed.';
      if (!msg.includes('popup-closed-by-user')) {
        setAuthError('Unable to complete Google Sign-In. Please allow popups and try again.');
      }
    } finally {
      setAuthBusy(false);
    }
  };

  const handleConnectWorkspaceHost = async (preferredEmail: string = OFFICIAL_WORKSPACE_EMAIL) => {
    setAuthBusy(true);
    setAuthError(null);
    try {
      const res = await connectOfficialWorkspaceAccount(preferredEmail);
      recordLoginAudit({
        name: auth.currentUser?.displayName || 'AL MAQRA Host',
        email: res.email,
        role: res.email.toLowerCase() === OFFICIAL_WORKSPACE_EMAIL ? 'Official Meet & Sheets Host' : formatRoleLabel(undefined, res.email),
        provider: 'Google Workspace OAuth',
      });
      return res;
    } catch (error) {
      const msg = error instanceof Error ? error.message : 'Workspace authorization failed.';
      if (!msg.includes('popup-closed-by-user')) {
        setAuthError(msg);
      }
      throw error;
    } finally {
      setAuthBusy(false);
    }
  };

  const handleSignOut = async () => {
    setAuthBusy(true);
    setAuthError(null);
    try {
      await signOutUser();
    } catch {
      setAuthError('Unable to sign out right now.');
    } finally {
      setAuthBusy(false);
    }
  };

  const logProgress = (pagesDelta: number, versesDelta: number) => {
    const prev = stateRef.current;
    const nextTodayPages = clampInt(prev.profile.todayPagesLogged + pagesDelta, 0, 604);
    const nextTodayVerses = clampInt(prev.profile.todayVersesLogged + versesDelta, 0, 6236);
    const nextTotalPages = clampInt(prev.profile.pagesCompletedTotal + pagesDelta, 0, 604);
    const nextTotalVerses = clampInt(prev.profile.versesCompletedTotal + versesDelta, 0, 6236);
    const nextTotalMinutes = clampInt(
      prev.profile.totalMinutesRead + Math.max(2, pagesDelta * 3),
      0,
      1000000
    );

    setState((cur) => {
      const nextWeekly = [...cur.weeklyAyatLog];
      nextWeekly[nextWeekly.length - 1] =
        (nextWeekly[nextWeekly.length - 1] ?? 0) + Math.max(1, pagesDelta);

      // Keep Khatamul Qur'an 30-Juz tracker aligned with cumulative Mushaf pages read
      const nextJuz = { ...cur.juzProgress };
      const fullJuzFromPages = Math.min(30, Math.floor(nextTotalPages / 20));
      const partialPages = nextTotalPages % 20;
      for (let j = 1; j <= fullJuzFromPages; j += 1) {
        if (nextJuz[j]?.status !== 'completed') {
          nextJuz[j] = { status: 'completed', percent: 100 };
        }
      }
      if (fullJuzFromPages < 30 && partialPages > 0) {
        const activeJuzNum = fullJuzFromPages + 1;
        const pct = Math.min(95, Math.max(5, Math.round((partialPages / 20) * 100)));
        if (nextJuz[activeJuzNum]?.status !== 'completed') {
          nextJuz[activeJuzNum] = {
            status: 'in_progress',
            percent: Math.max(nextJuz[activeJuzNum]?.percent ?? 0, pct),
          };
        }
      }

      return {
        ...cur,
        profile: {
          ...cur.profile,
          todayPagesLogged: nextTodayPages,
          todayVersesLogged: nextTodayVerses,
          pagesCompletedTotal: nextTotalPages,
          versesCompletedTotal: nextTotalVerses,
          totalMinutesRead: nextTotalMinutes,
        },
        juzProgress: nextJuz,
        weeklyAyatLog: nextWeekly,
      };
    });

    void syncUserFields({
      todayRecitedPages: nextTodayPages,
      todayRecitedVerses: nextTodayVerses,
      khatmRecitedPages: nextTotalPages,
      khatmRecitedVerses: nextTotalVerses,
      totalReadingMinutes: nextTotalMinutes,
    });
  };

  const updateProfile = (patch: Partial<UserProfileState>) => {
    setState((prev) => {
      const nextName = patch.name ?? prev.profile.name;
      return {
        ...prev,
        profile: {
          ...prev.profile,
          ...patch,
          firstName: nextName.trim().split(/\s+/)[0] || prev.profile.firstName,
        },
      };
    });

    const cloudPatch: Record<string, unknown> = {};
    if (patch.name !== undefined) cloudPatch.displayName = patch.name.trim().slice(0, 80) || 'Learner';
    if (patch.country !== undefined) cloudPatch.country = patch.country.trim().slice(0, 60);
    if (patch.gender !== undefined) cloudPatch.gender = patch.gender.trim().slice(0, 20);
    if (patch.phone !== undefined) cloudPatch.phone = patch.phone.trim().slice(0, 30);
    if (patch.dailyGoalMinutes !== undefined)
      cloudPatch.dailyGoalMinutes = clampInt(patch.dailyGoalMinutes, 5, 240);
    if (patch.dailyGoalPages !== undefined)
      cloudPatch.dailyGoalTarget = clampInt(patch.dailyGoalPages, 1, 6236);
    if (patch.khatmTargetDays !== undefined)
      cloudPatch.khatmTargetDays = clampInt(patch.khatmTargetDays, 7, 730);
    if (patch.dailyReminderEnabled !== undefined)
      cloudPatch.remindersEnabled = Boolean(patch.dailyReminderEnabled);
    if (patch.language !== undefined) cloudPatch.preferredLanguage = patch.language;

    if (Object.keys(cloudPatch).length > 0) {
      void syncUserFields(cloudPatch);
    }
  };

  const updateJuz = (juzNumber: number, entry: JuzEntry) => {
    const safeJuz = clampInt(juzNumber, 1, 30);
    const safePct = clampInt(entry.percent, 0, 100);
    const safeEntry: JuzEntry = { status: entry.status, percent: safePct };

    setState((prev) => ({
      ...prev,
      juzProgress: {
        ...prev.juzProgress,
        [safeJuz]: safeEntry,
      },
    }));

    if (uid) {
      const juzId = `juz_${safeJuz}`;
      const path = `users/${uid}/juzProgress/${juzId}`;
      const ref = doc(db, 'users', uid, 'juzProgress', juzId);
      void (async () => {
        try {
          const existing = await getDoc(ref);
          if (existing.exists()) {
            await updateDoc(ref, {
              status: safeEntry.status,
              completionPercent: safeEntry.percent,
              updatedAt: serverTimestamp(),
            });
          } else {
            await setDoc(ref, {
              juzNumber: safeJuz,
              status: safeEntry.status,
              completionPercent: safeEntry.percent,
              memorizedSurahsCount: 0,
              teacherNotes: '',
              createdAt: serverTimestamp(),
              updatedAt: serverTimestamp(),
            });
          }
        } catch (error) {
          handleFirestoreError(error, OperationType.WRITE, path);
        }
      })();
    }
  };

  const toggleGroupMembership = (groupId: string) => {
    setState((prev) => {
      const exists = prev.joinedGroupIds.includes(groupId);
      const userName = prev.profile.name;
      const userEmail = prev.profile.email;
      return {
        ...prev,
        joinedGroupIds: exists
          ? prev.joinedGroupIds.filter((id) => id !== groupId)
          : [...prev.joinedGroupIds, groupId],
        groups: prev.groups.map((g) => {
          if (g.id !== groupId) return g;
          const existingList = g.membersList ?? [];
          if (exists) {
            const nextList = existingList.filter(
              (m) =>
                m.email?.toLowerCase() !== userEmail.toLowerCase() &&
                m.name.toLowerCase() !== userName.toLowerCase()
            );
            return {
              ...g,
              membersList: nextList,
              membersCount: Math.max(0, g.membersCount - 1),
            };
          }
          const alreadyListed = existingList.some(
            (m) =>
              m.email?.toLowerCase() === userEmail.toLowerCase() ||
              m.name.toLowerCase() === userName.toLowerCase()
          );
          const nextList: GroupMemberItem[] = alreadyListed
            ? existingList
            : [
                ...existingList,
                {
                  id: `gm-${Date.now()}`,
                  name: userName,
                  email: userEmail,
                  role: isAdminOrCoAdminUser ? 'Admin' : 'Student',
                },
              ];
          return {
            ...g,
            membersList: nextList,
            membersCount: g.membersCount + 1,
          };
        }),
      };
    });
  };

  const updateGroupDetails = (
    groupId: string,
    patch: Partial<
      Pick<
        HalaqahGroup,
        'name' | 'description' | 'avatarUrl' | 'schedule' | 'visibility' | 'section' | 'teacher'
      >
    >
  ) => {
    setState((prev) => ({
      ...prev,
      groups: prev.groups.map((g) => {
        if (g.id !== groupId) return g;
        const nextName = patch.name !== undefined ? patch.name.trim() || g.name : g.name;
        const nextInitials = nextName
          .split(/\s+/)
          .slice(0, 2)
          .map((w) => w[0]?.toUpperCase() || '')
          .join('') || g.initials;
        return {
          ...g,
          ...patch,
          name: nextName,
          initials: nextInitials,
          useLogo: patch.avatarUrl ? false : g.useLogo,
        };
      }),
    }));

    if (uid && isAdminUser) {
      const safeId = sanitizeId(groupId);
      const ref = doc(db, 'groups', safeId);
      void (async () => {
        try {
          const existing = await getDoc(ref);
          if (existing.exists()) {
            const payload: Record<string, unknown> = { updatedAt: serverTimestamp() };
            if (patch.name) payload.name = patch.name.trim().slice(0, 120);
            if (patch.description !== undefined) payload.description = patch.description.slice(0, 500);
            if (patch.schedule) payload.schedule = patch.schedule.slice(0, 120);
            if (patch.teacher) payload.teacherName = patch.teacher.slice(0, 100);
            if (patch.visibility) payload.publicGroup = patch.visibility === 'PUBLIC';
            if (patch.section) {
              payload.gender =
                patch.section === 'MALE'
                  ? 'Male'
                  : patch.section === 'FEMALE'
                    ? 'Female'
                    : 'All';
            }
            await updateDoc(ref, payload);
          }
        } catch {
          // keep local update intact
        }
      })();
    }
  };

  const addGroupMember = (
    groupId: string,
    member: { name: string; email?: string; role?: 'Admin' | 'Teacher' | 'Student' }
  ) => {
    const cleanName = member.name.trim().slice(0, 80);
    const cleanEmail = (member.email || '').trim().toLowerCase().slice(0, 120);
    if (!cleanName) return;

    setState((prev) => ({
      ...prev,
      groups: prev.groups.map((g) => {
        if (g.id !== groupId) return g;
        const existing = g.membersList ?? [];
        const duplicate = existing.some(
          (m) =>
            (cleanEmail && m.email?.toLowerCase() === cleanEmail) ||
            m.name.toLowerCase() === cleanName.toLowerCase()
        );
        if (duplicate) return g;
        const newMember: GroupMemberItem = {
          id: `gm-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
          name: cleanName,
          email: cleanEmail || undefined,
          role: member.role ?? 'Student',
        };
        return {
          ...g,
          membersList: [...existing, newMember],
          membersCount: Math.max(g.membersCount + 1, existing.length + 1),
        };
      }),
    }));
  };

  const removeGroupMember = (groupId: string, memberId: string) => {
    setState((prev) => ({
      ...prev,
      groups: prev.groups.map((g) => {
        if (g.id !== groupId) return g;
        const existing = g.membersList ?? [];
        const nextList = existing.filter((m) => m.id !== memberId);
        return {
          ...g,
          membersList: nextList,
          membersCount: Math.max(nextList.length, Math.max(0, g.membersCount - 1)),
        };
      }),
    }));
  };

  const postGroupMessage = (groupId: string, text: string) => {
    const trimmed = text.trim().slice(0, 2000);
    if (!trimmed) return;
    setState((prev) => {
      const existing = prev.groupMessages[groupId] ?? [];
      const timestamp = new Date().toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' });
      const msg: GroupMessage = {
        id: `msg-${Date.now()}`,
        sender: prev.profile.name,
        role: isAdminUser ? 'Teacher' : 'Student',
        text: trimmed,
        timestamp,
      };
      return {
        ...prev,
        joinedGroupIds: prev.joinedGroupIds.includes(groupId)
          ? prev.joinedGroupIds
          : [...prev.joinedGroupIds, groupId],
        groupMessages: {
          ...prev.groupMessages,
          [groupId]: [...existing, msg],
        },
      };
    });
  };

  const creditReferrerInFirestore = useCallback(
    async (referrerCode: string, deltaInr: number) => {
      if (!uid || !isAdminOrCoAdminUser || !referrerCode) return;
      try {
        const q = query(
          collection(db, 'users'),
          where('referralCode', '==', referrerCode),
          limit(1)
        );
        const snap = await getDocs(q);
        if (!snap.empty) {
          const targetDoc = snap.docs[0];
          const existingCredits = Number(targetDoc.data().referralCreditsInr ?? 0);
          await updateDoc(targetDoc.ref, {
            referralCreditsInr: clampInt(existingCredits + deltaInr, 0, 100000),
            updatedAt: serverTimestamp(),
          });
        }
      } catch {
        // non-blocking if offline or non-admin
      }
    },
    [uid, isAdminOrCoAdminUser]
  );

  const enrollInCourse = (
    courseId: string,
    planType: 'Free Trial' | 'Group' | 'Individual',
    details?: {
      studentName?: string;
      studentPhone?: string;
      preferredTiming?: string;
      level?: string;
      notes?: string;
      razorpayPaymentId?: string;
      referredByCode?: string;
      paymentVerified?: boolean;
      useReferralCredit?: boolean;
    }
  ) => {
    const curState = stateRef.current;
    const course = curState.courses.find((c) => c.id === courseId);
    const baseFee =
      planType === 'Free Trial'
        ? 0
        : clampInt(
            planType === 'Individual'
              ? course?.individualFeeInr ?? 2000
              : course?.groupFeeInr ?? 1000,
            0,
            100000
          );

    // Block self-referrals strictly
    const rawRefCode = (details?.referredByCode || '').trim().toUpperCase();
    const ownRefCode = curState.referralCode.trim().toUpperCase();
    const validReferrerCode =
      rawRefCode && rawRefCode !== ownRefCode && /^MAQRA-[A-Z0-9]{4,12}$/.test(rawRefCode)
        ? rawRefCode
        : '';

    // Student B gets NO immediate discount for signing up with Student A's referral link.
    // A ₹250 discount is ONLY applied when the logged-in user already has an UNLOCKED ₹250
    // Referral Reward Credit in their own account (earned by referring another verified student).
    const canRedeemCredit =
      Boolean(details?.useReferralCredit) &&
      planType !== 'Free Trial' &&
      baseFee > 0 &&
      curState.referralCreditsInr >= 250;
    const creditRedeemedInr = canRedeemCredit ? Math.min(250, baseFee) : 0;
    const amountInr = Math.max(0, baseFee - creditRedeemedInr);

    const paymentIdValue =
      details?.razorpayPaymentId?.trim() ||
      (amountInr > 0 ? `pay_${Math.random().toString(36).slice(2, 10)}` : '');
    const isVerified = Boolean(details?.paymentVerified && details?.razorpayPaymentId?.trim());
    // Unlock ₹250 reward ONLY for the Referrer (Student A) once Student B completes a verified ₹1,000+ payment
    const shouldCreditReferrerNow =
      Boolean(validReferrerCode) &&
      planType !== 'Free Trial' &&
      baseFee >= 1000 &&
      isVerified;

    const todayLabel = new Date().toLocaleDateString('en-GB', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    });

    const record: EnrollmentRecord = {
      courseId,
      planType,
      enrolledAt: new Date().toLocaleDateString([], { month: 'short', day: 'numeric' }),
      studentName: details?.studentName || curState.profile.name,
      studentEmail: curState.profile.email,
      studentPhone: details?.studentPhone || curState.profile.phone,
      preferredTiming: details?.preferredTiming || 'Evening (7:00 PM – 9:00 PM)',
      level: details?.level || 'Beginner',
      notes: details?.notes || '',
      razorpayPaymentId: paymentIdValue,
      amountInr,
      referralCodeApplied: validReferrerCode,
      discountInr: creditRedeemedInr,
    };

    setState((prev) => {
      const filtered = prev.enrollments.filter((e) => e.courseId !== courseId);
      const nextPayments: PaymentRecordItem[] =
        amountInr > 0
          ? [
              {
                id: `pay-${Date.now()}`,
                studentName: record.studentName || prev.profile.name,
                studentEmail: record.studentEmail || prev.profile.email,
                courseTitle: course?.title || 'AL MAQRA COURSE',
                amountInr,
                method: 'Razorpay',
                paymentId: paymentIdValue,
                status: isVerified ? 'verified' : 'pending',
                date: todayLabel,
                referredByCode: validReferrerCode || undefined,
                referralRewardCredited: shouldCreditReferrerNow,
                creditRedeemedInr: creditRedeemedInr > 0 ? creditRedeemedInr : undefined,
              },
              ...prev.payments,
            ]
          : prev.payments;

      // Mark one unlocked reward as Redeemed if the current user redeemed their ₹250 credit
      let redeemedOne = false;
      let nextRewards = prev.referralRewards.map((r) => {
        if (
          !redeemedOne &&
          creditRedeemedInr >= 250 &&
          r.status === 'unlocked' &&
          r.referrerCode.toUpperCase() === prev.referralCode.toUpperCase()
        ) {
          redeemedOne = true;
          return {
            ...r,
            status: 'redeemed' as const,
            redeemedAt: todayLabel,
            redeemedForCourse: course?.title || 'AL MAQRA COURSE',
          };
        }
        return r;
      });

      // If Student B completed a verified ₹1,000+ payment using Student A's code, unlock ₹250 ONLY for Student A
      if (shouldCreditReferrerNow) {
        const rewardItem: ReferralRewardRecord = {
          id: `ref-${Date.now()}`,
          referrerCode: validReferrerCode,
          referredStudentName: record.studentName || prev.profile.name,
          referredStudentEmail: record.studentEmail || prev.profile.email,
          paymentId: paymentIdValue,
          courseTitle: course?.title || 'AL MAQRA COURSE',
          amountInr: 250,
          status: 'unlocked',
          createdAt: todayLabel,
        };
        nextRewards = [rewardItem, ...nextRewards];
      }

      const nextCreditsInr =
        creditRedeemedInr >= 250
          ? Math.max(0, prev.referralCreditsInr - 250)
          : prev.referralCreditsInr;

      return {
        ...prev,
        enrollments: [...filtered, record],
        payments: nextPayments,
        referralRewards: nextRewards,
        referralCreditsInr: nextCreditsInr,
      };
    });

    if (shouldCreditReferrerNow) {
      void creditReferrerInFirestore(validReferrerCode, 250);
    }

    if (creditRedeemedInr >= 250 && uid && isAdminOrCoAdminUser) {
      void syncUserFields({
        referralCreditsInr: Math.max(0, curState.referralCreditsInr - 250),
      });
    }

    if (uid && course) {
      const enrollmentId = sanitizeId(`enr_${uid.slice(0, 10)}_${courseId}`);
      const path = `enrollments/${enrollmentId}`;
      void (async () => {
        try {
          await setDoc(doc(db, 'enrollments', enrollmentId), {
            userId: uid,
            studentName: (record.studentName || 'Student').slice(0, 80),
            studentPhone: (record.studentPhone || '').slice(0, 30),
            courseId: sanitizeId(courseId),
            courseTitle: course.title.slice(0, 100),
            feePlan:
              planType === 'Individual'
                ? 'individual'
                : planType === 'Free Trial'
                  ? 'free_trial'
                  : 'group',
            amountInr,
            status: 'pending_verification',
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        } catch (error) {
          handleFirestoreError(error, OperationType.CREATE, path);
        }
      })();
    }
  };

  const addOrUpdateCourse = (course: CourseItem) => {
    setState((prev) => {
      const exists = prev.courses.some((c) => c.id === course.id);
      return {
        ...prev,
        courses: exists
          ? prev.courses.map((c) => (c.id === course.id ? course : c))
          : [course, ...prev.courses],
      };
    });

    if (uid && isAdminUser) {
      const courseId = sanitizeId(course.id);
      const path = `courses/${courseId}`;
      const ref = doc(db, 'courses', courseId);
      void (async () => {
        try {
          const existing = await getDoc(ref);
          const payload = {
            title: course.title.trim().slice(0, 100),
            arabicTitle: course.arabicTitle.slice(0, 100),
            category: course.category.slice(0, 80),
            mode: course.mode.toLowerCase(),
            level: course.level.slice(0, 60),
            schedule: course.schedule.slice(0, 120),
            teacherName: course.instructor.slice(0, 100),
            overview: course.summary.slice(0, 1000),
            outcomes: course.outcomes.slice(0, 10),
            groupFeeInr: clampInt(course.groupFeeInr, 0, 100000),
            individualFeeInr: clampInt(course.individualFeeInr ?? 1500, 0, 100000),
            freeTrialAvailable: true,
            active: true,
            sortOrder: 10,
            updatedAt: serverTimestamp(),
          };
          if (existing.exists()) {
            await updateDoc(ref, payload);
          } else {
            await setDoc(ref, {
              ...payload,
              createdAt: serverTimestamp(),
            });
          }
        } catch (error) {
          handleFirestoreError(error, OperationType.WRITE, path);
        }
      })();
    }
  };

  const deleteCourse = (courseId: string) => {
    setState((prev) => ({
      ...prev,
      courses: prev.courses.filter((c) => c.id !== courseId),
      enrollments: prev.enrollments.filter((e) => e.courseId !== courseId),
    }));

    if (uid && isAdminUser) {
      const safeId = sanitizeId(courseId);
      const path = `courses/${safeId}`;
      void (async () => {
        try {
          await deleteDoc(doc(db, 'courses', safeId));
        } catch (error) {
          handleFirestoreError(error, OperationType.DELETE, path);
        }
      })();
    }
  };

  const toggleBookmarkSurah = (surahNumber: number) => {
    const safeSurah = clampInt(surahNumber, 1, 114);
    const alreadyExists = stateRef.current.bookmarkedSurahs.includes(safeSurah);

    setState((prev) => ({
      ...prev,
      bookmarkedSurahs: alreadyExists
        ? prev.bookmarkedSurahs.filter((n) => n !== safeSurah)
        : [...prev.bookmarkedSurahs, safeSurah],
    }));

    if (uid) {
      const bookmarkId = `surah_${safeSurah}`;
      const path = `users/${uid}/bookmarks/${bookmarkId}`;
      const ref = doc(db, 'users', uid, 'bookmarks', bookmarkId);
      const meta = SURAH_CATALOG.find((s) => s.number === safeSurah);
      void (async () => {
        try {
          if (alreadyExists) {
            await deleteDoc(ref);
          } else {
            await setDoc(ref, {
              surahNumber: safeSurah,
              ayahNumber: 1,
              surahName: (meta?.englishName ?? `Surah ${safeSurah}`).slice(0, 80),
              createdAt: serverTimestamp(),
            });
          }
        } catch (error) {
          handleFirestoreError(error, OperationType.WRITE, path);
        }
      })();
    }
  };

  const setLastReadSurah = (surahNumber: number) => {
    const safeSurah = clampInt(surahNumber, 1, 114);
    setState((prev) => ({ ...prev, lastReadSurah: safeSurah }));
    void syncUserFields({ lastReadSurah: safeSurah });
  };

  const setActiveStudyPlan = (planId: string, targetDays: number) => {
    const safeDays = clampInt(targetDays, 7, 365);
    setState((prev) => ({
      ...prev,
      activeStudyPlanId: planId,
      profile: {
        ...prev.profile,
        khatmTargetDays: safeDays,
      },
    }));

    void syncUserFields({ khatmTargetDays: safeDays });

    if (uid) {
      const safeId = sanitizeId(planId);
      const path = `users/${uid}/studyPlans/${safeId}`;
      const ref = doc(db, 'users', uid, 'studyPlans', safeId);
      void (async () => {
        try {
          const existing = await getDoc(ref);
          if (existing.exists()) {
            await updateDoc(ref, {
              totalDays: safeDays,
              active: true,
              updatedAt: serverTimestamp(),
            });
          } else {
            await setDoc(ref, {
              title: planId.replace(/-/g, ' ').slice(0, 120),
              targetDescription: `${safeDays}-day Qur'an study plan`,
              dailyMinutes: clampInt(stateRef.current.profile.dailyGoalMinutes, 5, 240),
              completedDays: 0,
              totalDays: safeDays,
              active: true,
              createdAt: serverTimestamp(),
              updatedAt: serverTimestamp(),
            });
          }
        } catch (error) {
          handleFirestoreError(error, OperationType.WRITE, path);
        }
      })();
    }
  };

  const syncDailyGoalWithKhatm = () => {
    const prev = stateRef.current;
    const remainingPages = Math.max(1, 604 - prev.profile.pagesCompletedTotal);
    const dailyNeeded = clampInt(
      Math.ceil(remainingPages / Math.max(1, prev.profile.khatmTargetDays)),
      1,
      6236
    );
    setState((cur) => ({
      ...cur,
      profile: {
        ...cur.profile,
        dailyGoalPages: dailyNeeded,
      },
    }));
    void syncUserFields({ dailyGoalTarget: dailyNeeded });
  };

  const toggleLiveRegistration = (sessionId: string) => {
    setState((prev) => {
      const exists = prev.registeredLiveIds.includes(sessionId);
      return {
        ...prev,
        registeredLiveIds: exists
          ? prev.registeredLiveIds.filter((id) => id !== sessionId)
          : [...prev.registeredLiveIds, sessionId],
      };
    });
  };

  const recordDonation = (amountInr: number, razorpayPaymentId?: string) => {
    setState((prev) => ({
      ...prev,
      donationsTotalInr: prev.donationsTotalInr + amountInr,
      payments: [
        {
          id: `don-${Date.now()}`,
          studentName: prev.profile.name,
          courseTitle: 'Sadaqah Jariyah Donation',
          amountInr,
          method: 'Razorpay',
          paymentId:
            razorpayPaymentId?.trim() || `pay_${Math.random().toString(36).slice(2, 10).toUpperCase()}`,
          status: 'verified',
          date: new Date().toLocaleDateString('en-GB', {
            day: '2-digit',
            month: 'short',
            year: 'numeric',
          }),
        },
        ...prev.payments,
      ],
    }));
  };

  const submitFeedback = async (message: string, category: string = 'General') => {
    const trimmed = message.trim().slice(0, 2000);
    if (!trimmed) return;
    const feedbackId = sanitizeId(`fb_${Date.now()}_${(uid || 'guest').slice(0, 6)}`);
    const stamp = new Date().toLocaleString('en-GB', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });

    const newRecord: FeedbackRecordItem = {
      id: feedbackId,
      studentName: (stateRef.current.profile.name || 'Student').slice(0, 100),
      studentEmail: (firebaseUser?.email || stateRef.current.profile.email || '').slice(0, 120),
      category: category.slice(0, 40),
      message: trimmed,
      status: 'new',
      createdAt: stamp,
    };

    setState((prev) => ({
      ...prev,
      feedbackList: [newRecord, ...prev.feedbackList],
    }));

    if (!uid) return;
    const path = `feedbacks/${feedbackId}`;
    try {
      await setDoc(doc(db, 'feedbacks', feedbackId), {
        userId: uid,
        studentName: newRecord.studentName,
        studentEmail: newRecord.studentEmail,
        rating: 5,
        category: newRecord.category,
        message: trimmed,
        status: 'new',
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    } catch (error) {
      handleFirestoreError(error, OperationType.CREATE, path);
    }
  };

  const toggleFeedbackStatus = (feedbackId: string) => {
    const current = stateRef.current.feedbackList.find((f) => f.id === feedbackId);
    const nextStatus: 'new' | 'reviewed' = current?.status === 'reviewed' ? 'new' : 'reviewed';
    setState((prev) => ({
      ...prev,
      feedbackList: prev.feedbackList.map((f) =>
        f.id === feedbackId ? { ...f, status: nextStatus } : f
      ),
    }));

    if (uid && isAdminUser) {
      const ref = doc(db, 'feedbacks', sanitizeId(feedbackId));
      void (async () => {
        try {
          const snap = await getDoc(ref);
          if (snap.exists()) {
            await updateDoc(ref, { status: nextStatus, updatedAt: serverTimestamp() });
          }
        } catch {
          // keep local toggle intact
        }
      })();
    }
  };

  const toggleAcademyFeature = (key: AcademyToggleKey) => {
    setState((prev) => ({
      ...prev,
      academyConfig: {
        ...prev.academyConfig,
        [key]: !prev.academyConfig[key],
      },
    }));
  };

  const updateRazorpayPaymentLink = (url: string) => {
    const cleaned = url.trim().slice(0, 240);
    setState((prev) => ({
      ...prev,
      academyConfig: {
        ...prev.academyConfig,
        razorpayPaymentLink: cleaned,
      },
    }));
  };

  const addLiveSession = (session: Omit<LiveSessionItem, 'id' | 'seatsOpen' | 'roomCode'>) => {
    const id = sanitizeId(`live_${Date.now()}`);
    const validMeetLink = normalizeGoogleMeetUrl(session.meetLink) || '';
    const newSession: LiveSessionItem = {
      ...session,
      id,
      meetLink: validMeetLink,
      seatsOpen: 10,
      roomCode: `MEET-${session.groupId || '0100'}`,
      attendees: session.attendees ?? [],
      expectedCount: session.expectedCount ?? 1,
    };
    setState((prev) => ({
      ...prev,
      liveSessions: [newSession, ...prev.liveSessions],
    }));

    if (uid && isTeacherOrAboveUser) {
      const genderVal =
        session.section === 'MALE' ? 'Male' : session.section === 'FEMALE' ? 'Female' : 'All';
      const statusVal =
        session.status === 'Ongoing' || session.status === 'Live Now'
          ? 'ongoing'
          : session.status === 'Completed'
            ? 'completed'
            : 'upcoming';
      void (async () => {
        try {
          await setDoc(doc(db, 'liveClasses', id), {
            title: (session.title || 'Live Class').trim().slice(0, 120),
            teacherName: (session.instructor || 'Al Shaikh Salman').trim().slice(0, 100),
            teacherEmail: (session.teacherEmail || OFFICIAL_WORKSPACE_EMAIL).slice(0, 120),
            courseTitle: (session.track || 'TAJWEED – BASIC LEVEL').trim().slice(0, 100),
            groupCode: (session.groupId || '0100').slice(0, 60),
            gender: genderVal,
            scheduledAtMillis: Date.now(),
            scheduledLabel: (session.dayTime || 'Scheduled').trim().slice(0, 80),
            durationMinutes: clampInt(session.durationMins ?? 45, 5, 360),
            status: statusVal,
            isPublic: !session.isPrivate,
            authorizedStudentUids: [],
            attendeeUids: [],
            meetLink: validMeetLink,
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        } catch {
          // keep local session even if Firestore rules restrict non-staff
        }
      })();
    }
  };

  const updateLiveSessionMeetLink = (sessionId: string, rawMeetLink: string): boolean => {
    const validMeetLink = normalizeGoogleMeetUrl(rawMeetLink);
    if (!validMeetLink) return false;

    setState((prev) => ({
      ...prev,
      liveSessions: prev.liveSessions.map((s) =>
        s.id === sessionId
          ? {
              ...s,
              meetLink: validMeetLink,
              status: s.status === 'Upcoming' ? 'Ongoing' : s.status,
            }
          : s
      ),
    }));

    if (uid && isTeacherOrAboveUser) {
      const safeId = sanitizeId(sessionId);
      const ref = doc(db, 'liveClasses', safeId);
      void (async () => {
        try {
          const existing = await getDoc(ref);
          if (existing.exists()) {
            await updateDoc(ref, {
              meetLink: validMeetLink,
              status: 'ongoing',
              updatedAt: serverTimestamp(),
            });
          } else {
            const local = stateRef.current.liveSessions.find((s) => s.id === sessionId);
            if (local) {
              const genderVal =
                local.section === 'MALE' ? 'Male' : local.section === 'FEMALE' ? 'Female' : 'All';
              await setDoc(ref, {
                title: local.title.trim().slice(0, 120),
                teacherName: local.instructor.trim().slice(0, 100),
                teacherEmail: (local.teacherEmail || OFFICIAL_WORKSPACE_EMAIL).slice(0, 120),
                courseTitle: local.track.trim().slice(0, 100),
                groupCode: (local.groupId || '0100').slice(0, 60),
                gender: genderVal,
                scheduledAtMillis: Date.now(),
                scheduledLabel: local.dayTime.trim().slice(0, 80),
                durationMinutes: clampInt(local.durationMins ?? 45, 5, 360),
                status: 'ongoing',
                isPublic: !local.isPrivate,
                authorizedStudentUids: [],
                attendeeUids: [],
                meetLink: validMeetLink,
                createdAt: serverTimestamp(),
                updatedAt: serverTimestamp(),
              });
            }
          }
        } catch {
          // keep local update intact
        }
      })();
    }

    return true;
  };

  const markSessionAttendance = (sessionId: string) => {
    const attendeeName = stateRef.current.profile.name;
    setState((prev) => {
      const alreadyPresent = prev.liveSessions
        .find((s) => s.id === sessionId)
        ?.attendees?.includes(attendeeName);
      return {
        ...prev,
        profile: {
          ...prev.profile,
          liveSessionsJoined: alreadyPresent
            ? prev.profile.liveSessionsJoined
            : prev.profile.liveSessionsJoined + 1,
        },
        liveSessions: prev.liveSessions.map((s) => {
          if (s.id !== sessionId) return s;
          const current = s.attendees ?? [];
          if (current.includes(attendeeName)) return s;
          const next = [...current, attendeeName];
          return {
            ...s,
            attendees: next,
            expectedCount: Math.max(s.expectedCount ?? 1, next.length),
          };
        }),
      };
    });

    if (uid) {
      const safeId = sanitizeId(sessionId);
      const ref = doc(db, 'liveClasses', safeId);
      void (async () => {
        try {
          const snap = await getDoc(ref);
          if (snap.exists()) {
            const curAttendees = Array.isArray(snap.data().attendeeUids)
              ? (snap.data().attendeeUids as string[])
              : [];
            if (!curAttendees.includes(uid)) {
              await updateDoc(ref, {
                attendeeUids: [...curAttendees, uid],
                updatedAt: serverTimestamp(),
              });
            }
          }
        } catch {
          // ignore if local-only class or permissions restrict
        }
      })();
    }
  };

  const addAssessment = (record: Omit<AssessmentRecordItem, 'id' | 'recordedAt'>) => {
    const item: AssessmentRecordItem = {
      ...record,
      id: `asmt-${Date.now()}`,
      recordedAt: new Date().toLocaleDateString('en-GB', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
      }),
    };
    setState((prev) => ({
      ...prev,
      assessments: [item, ...prev.assessments],
    }));
  };

  const togglePaymentStatus = (paymentId: string) => {
    const target = stateRef.current.payments.find((p) => p.id === paymentId);
    const becomingVerified = target?.status !== 'verified';
    const shouldUnlockReferrerCredit =
      Boolean(target) &&
      becomingVerified &&
      !target?.referralRewardCredited &&
      Boolean(target?.referredByCode) &&
      (target?.amountInr ?? 0) >= 1000;

    setState((prev) => {
      let nextRewards = prev.referralRewards;
      let nextCredits = prev.referralCreditsInr;

      if (shouldUnlockReferrerCredit && target?.referredByCode) {
        const refCode = target.referredByCode.trim().toUpperCase();
        const todayLabel = new Date().toLocaleDateString('en-GB', {
          day: '2-digit',
          month: 'short',
          year: 'numeric',
        });
        const rewardItem: ReferralRewardRecord = {
          id: `ref-${Date.now()}`,
          referrerCode: refCode,
          referredStudentName: target.studentName,
          referredStudentEmail: target.studentEmail || '',
          paymentId: target.paymentId,
          courseTitle: target.courseTitle,
          amountInr: 250,
          status: 'unlocked',
          createdAt: todayLabel,
        };
        nextRewards = [rewardItem, ...prev.referralRewards];
        if (refCode === prev.referralCode.trim().toUpperCase()) {
          nextCredits = prev.referralCreditsInr + 250;
        }
      }

      return {
        ...prev,
        payments: prev.payments.map((p) =>
          p.id === paymentId
            ? {
                ...p,
                status: p.status === 'verified' ? 'pending' : 'verified',
                referralRewardCredited: shouldUnlockReferrerCredit
                  ? true
                  : p.referralRewardCredited,
              }
            : p
        ),
        referralRewards: nextRewards,
        referralCreditsInr: nextCredits,
      };
    });

    if (shouldUnlockReferrerCredit && target?.referredByCode) {
      void creditReferrerInFirestore(target.referredByCode.trim().toUpperCase(), 250);
    }
  };

  const addTeacherNote = (title: string, body: string) => {
    const t = title.trim();
    const b = body.trim();
    if (!t || !b) return;
    setState((prev) => ({
      ...prev,
      teacherNotes: [
        {
          id: `note-${Date.now()}`,
          title: t,
          body: b,
          date: new Date().toLocaleDateString('en-GB', {
            day: '2-digit',
            month: 'short',
            year: 'numeric',
          }),
        },
        ...prev.teacherNotes,
      ],
    }));
  };

  const addOrUpdateStaffRole = (input: {
    name: string;
    email: string;
    role: Exclude<StaffRoleType, 'admin'>;
    specialization?: string;
  }) => {
    const cleanEmail = input.email.trim().toLowerCase().slice(0, 120);
    const cleanName = input.name.trim().slice(0, 100);
    const cleanSpec = (input.specialization || '').trim().slice(0, 120);
    if (!cleanEmail || !cleanName || cleanEmail === PRIMARY_ADMIN_EMAIL) return;

    const record: StaffRoleRecord = {
      id: `staff-${Date.now()}`,
      name: cleanName,
      email: cleanEmail,
      role: input.role,
      specialization:
        cleanSpec ||
        (input.role === 'co_admin'
          ? 'Academy Operations & Access'
          : input.role === 'hod'
            ? 'Department Head & Quality Assurance'
            : 'Qur’an & Tajweed Instruction'),
      active: true,
    };

    setState((prev) => {
      const exists = prev.staffRoles.some((s) => s.email.toLowerCase() === cleanEmail);
      const nextStaff = exists
        ? prev.staffRoles.map((s) =>
            s.email.toLowerCase() === cleanEmail ? { ...s, ...record, id: s.id } : s
          )
        : [record, ...prev.staffRoles];

      const shouldAddTeacher =
        (input.role === 'teacher' || input.role === 'hod') &&
        !prev.teachers.some(
          (t) =>
            t.email?.toLowerCase() === cleanEmail ||
            t.name.toLowerCase() === cleanName.toLowerCase()
        );

      const nextTeachers: TeacherProfile[] = shouldAddTeacher
        ? [
            {
              id: `teacher-${Date.now()}`,
              name: cleanName,
              email: cleanEmail,
              role: input.role === 'hod' ? 'Head of Department' : 'Qur’an & Tajweed Teacher',
              specialty: record.specialization || 'Tajweed · Recitation',
              experience: 'Certified AL MAQRA Faculty',
              bio: `Certified ${input.role === 'hod' ? 'HOD' : 'Teacher'} added via Admin Dashboard.`,
            },
            ...prev.teachers,
          ]
        : prev.teachers;

      return {
        ...prev,
        staffRoles: nextStaff,
        teachers: nextTeachers,
      };
    });

    if (uid && isAdminUser) {
      const path = `staffRoles/${cleanEmail}`;
      const ref = doc(db, 'staffRoles', cleanEmail);
      void (async () => {
        try {
          const existing = await getDoc(ref);
          if (existing.exists()) {
            await updateDoc(ref, {
              name: cleanName,
              role: input.role,
              specialization: record.specialization || '',
              active: true,
              updatedAt: serverTimestamp(),
            });
          } else {
            await setDoc(ref, {
              email: cleanEmail,
              name: cleanName,
              role: input.role,
              secondaryRole: '',
              active: true,
              specialization: record.specialization || '',
              addedByEmail: firebaseUser?.email || PRIMARY_ADMIN_EMAIL,
              createdAt: serverTimestamp(),
              updatedAt: serverTimestamp(),
            });
          }
        } catch (error) {
          handleFirestoreError(error, OperationType.WRITE, path);
        }
      })();
    }
  };

  const removeStaffRole = (email: string) => {
    const cleanEmail = email.trim().toLowerCase();
    if (!cleanEmail || cleanEmail === PRIMARY_ADMIN_EMAIL) return;
    setState((prev) => ({
      ...prev,
      staffRoles: prev.staffRoles.filter((s) => s.email.toLowerCase() !== cleanEmail),
    }));

    if (uid && isAdminUser) {
      const path = `staffRoles/${cleanEmail}`;
      void (async () => {
        try {
          await deleteDoc(doc(db, 'staffRoles', cleanEmail));
        } catch (error) {
          handleFirestoreError(error, OperationType.DELETE, path);
        }
      })();
    }
  };

  const addTeacher = (input: {
    name: string;
    email?: string;
    role: string;
    specialty: string;
    experience: string;
    bio: string;
  }) => {
    const cleanName = input.name.trim().slice(0, 100);
    const cleanEmail = (input.email || '').trim().toLowerCase().slice(0, 120);
    if (!cleanName) return;
    const teacherId = sanitizeId(`teacher_${Date.now()}`);
    const newTeacher: TeacherProfile = {
      id: teacherId,
      name: cleanName,
      email: cleanEmail || undefined,
      role: input.role.trim() || 'Qur’an & Tajweed Instructor',
      specialty: input.specialty.trim() || 'Tajweed · Nazira · Hifz',
      experience: input.experience.trim() || 'Certified Faculty',
      bio: input.bio.trim() || 'Dedicated AL MAQRA instructor guiding structured recitation cohorts.',
    };

    setState((prev) => {
      const nextStaff =
        cleanEmail && !prev.staffRoles.some((s) => s.email.toLowerCase() === cleanEmail)
          ? [
              {
                id: `staff-${Date.now()}`,
                name: cleanName,
                email: cleanEmail,
                role: 'teacher' as const,
                specialization: newTeacher.specialty,
                active: true,
              },
              ...prev.staffRoles,
            ]
          : prev.staffRoles;

      return {
        ...prev,
        teachers: [newTeacher, ...prev.teachers],
        staffRoles: nextStaff,
      };
    });

    if (uid && isHodOrAdminUser) {
      const path = `teachers/${teacherId}`;
      void (async () => {
        try {
          await setDoc(doc(db, 'teachers', teacherId), {
            name: cleanName,
            email: cleanEmail,
            specialization: newTeacher.specialty.slice(0, 120),
            languages: 'English, Arabic, Urdu, Malayalam',
            country: 'India',
            bio: newTeacher.bio.slice(0, 500),
            active: true,
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        } catch (error) {
          handleFirestoreError(error, OperationType.CREATE, path);
        }
      })();
    }
  };

  const removeTeacher = (teacherId: string) => {
    setState((prev) => ({
      ...prev,
      teachers: prev.teachers.filter((t) => t.id !== teacherId),
    }));

    if (uid && isHodOrAdminUser) {
      const safeId = sanitizeId(teacherId);
      const path = `teachers/${safeId}`;
      void (async () => {
        try {
          await deleteDoc(doc(db, 'teachers', safeId));
        } catch (error) {
          handleFirestoreError(error, OperationType.DELETE, path);
        }
      })();
    }
  };

  const addGroup = (input: {
    name: string;
    code: string;
    teacher: string;
    schedule: string;
    visibility: 'PUBLIC' | 'PRIVATE';
    section: 'MALE & FEMALE' | 'MALE' | 'FEMALE';
    description?: string;
  }) => {
    const cleanName = input.name.trim().slice(0, 120);
    if (!cleanName) return;
    const cleanCode = input.code.trim().slice(0, 12) || String(100 + stateRef.current.groups.length);
    const groupId = sanitizeId(`grp_${cleanCode}_${Date.now()}`);
    const initials = cleanName
      .split(/\s+/)
      .slice(0, 2)
      .map((w) => w[0]?.toUpperCase() || '')
      .join('') || 'AM';

    const welcomeMsg: GroupMessage = {
      id: `msg-${Date.now()}`,
      sender: input.teacher.trim() || 'Al Shaikh Salman',
      role: 'Teacher',
      text: 'Group created and ready for sessions.',
      timestamp: new Date().toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' }),
    };

    const newGroup: HalaqahGroup = {
      id: groupId,
      code: cleanCode,
      name: cleanName,
      initials,
      visibility: input.visibility,
      section: input.section,
      teacher: input.teacher.trim() || 'Al Shaikh Salman',
      schedule: input.schedule.trim() || 'Mon, Wed, Fri • 8:00 PM',
      timeLabel: '8:00 PM',
      membersCount: 1,
      previewText: 'Group created and ready for sessions.',
      description:
        input.description?.trim() ||
        'Dedicated AL MAQRA Halaqah group for live recitation, revision, and teacher guidance.',
      onlineDot: true,
      initialMessages: [welcomeMsg],
    };

    setState((prev) => ({
      ...prev,
      groups: [newGroup, ...prev.groups],
      joinedGroupIds: [groupId, ...prev.joinedGroupIds],
      groupMessages: {
        ...prev.groupMessages,
        [groupId]: [welcomeMsg],
      },
    }));

    if (uid && isAdminUser) {
      const path = `groups/${groupId}`;
      const genderVal =
        input.section === 'MALE' ? 'Male' : input.section === 'FEMALE' ? 'Female' : 'All';
      void (async () => {
        try {
          await setDoc(doc(db, 'groups', groupId), {
            groupCode: cleanCode,
            name: cleanName,
            description: newGroup.description.slice(0, 500),
            teacherName: newGroup.teacher.slice(0, 100),
            courseFocus: 'Tajweed & Recitation',
            language: 'English / Arabic',
            level: 'All Levels',
            schedule: newGroup.schedule.slice(0, 120),
            gender: genderVal,
            publicGroup: input.visibility === 'PUBLIC',
            memberUids: [uid],
            memberCount: 1,
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        } catch (error) {
          handleFirestoreError(error, OperationType.CREATE, path);
        }
      })();
    }
  };

  const deleteGroup = (groupId: string) => {
    setState((prev) => ({
      ...prev,
      groups: prev.groups.filter((g) => g.id !== groupId),
      joinedGroupIds: prev.joinedGroupIds.filter((id) => id !== groupId),
    }));

    if (uid && isAdminUser) {
      const safeId = sanitizeId(groupId);
      const path = `groups/${safeId}`;
      void (async () => {
        try {
          await deleteDoc(doc(db, 'groups', safeId));
        } catch (error) {
          handleFirestoreError(error, OperationType.DELETE, path);
        }
      })();
    }
  };

  const completedJuzCount = Object.values(state.juzProgress).filter(
    (entry) => entry.status === 'completed'
  ).length;

  const inProgressJuzCount = Object.values(state.juzProgress).filter(
    (entry) => entry.status === 'in_progress'
  ).length;

  return {
    state,
    authReady,
    firebaseUser,
    isSignedIn: Boolean(firebaseUser),
    isAdminUser,
    isAdminOrCoAdminUser,
    isHodOrAdminUser,
    isTeacherOrAboveUser,
    workspaceToken,
    workspaceEmail,
    authBusy,
    authError,
    notifications,
    signInWithGoogle: handleSignInWithGoogle,
    connectWorkspaceHost: handleConnectWorkspaceHost,
    signOut: handleSignOut,
    completedJuzCount,
    inProgressJuzCount,
    logProgress,
    updateProfile,
    updateJuz,
    toggleGroupMembership,
    updateGroupDetails,
    addGroupMember,
    removeGroupMember,
    postGroupMessage,
    enrollInCourse,
    addOrUpdateCourse,
    deleteCourse,
    toggleBookmarkSurah,
    setLastReadSurah,
    setActiveStudyPlan,
    syncDailyGoalWithKhatm,
    toggleLiveRegistration,
    recordDonation,
    submitFeedback,
    toggleFeedbackStatus,
    toggleAcademyFeature,
    updateRazorpayPaymentLink,
    addLiveSession,
    updateLiveSessionMeetLink,
    markSessionAttendance,
    addAssessment,
    togglePaymentStatus,
    addTeacherNote,
    addOrUpdateStaffRole,
    removeStaffRole,
    addTeacher,
    removeTeacher,
    addGroup,
    deleteGroup,
  };
}
