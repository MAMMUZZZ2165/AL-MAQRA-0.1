export interface CourseItem {
  id: string;
  title: string;
  arabicTitle: string;
  category: 'Tajweed' | 'Nazira' | 'Hifz' | 'Maqamath' | 'Tafseer';
  mode: 'Online' | 'Offline' | 'Both';
  level: string;
  duration: string;
  schedule: string;
  groupFeeInr: number;
  individualFeeInr: number | null;
  instructor: string;
  summary: string;
  outcomes: string[];
  modulesCount: number;
}

export interface TeacherProfile {
  id: string;
  name: string;
  email?: string;
  role: string;
  specialty: string;
  experience: string;
  bio: string;
}

export type StaffRoleType = 'admin' | 'co_admin' | 'hod' | 'teacher';

export interface StaffRoleRecord {
  id: string;
  name: string;
  email: string;
  role: StaffRoleType;
  secondaryRole?: '' | 'co_admin' | 'hod' | 'teacher';
  specialization?: string;
  active: boolean;
}

export interface GroupMemberItem {
  id: string;
  name: string;
  email?: string;
  role: 'Admin' | 'Teacher' | 'Student';
}

export interface FeedbackRecordItem {
  id: string;
  studentName: string;
  studentEmail: string;
  category: string;
  message: string;
  status: 'new' | 'reviewed';
  createdAt: string;
}

export interface HalaqahGroup {
  id: string;
  code: string;
  name: string;
  initials: string;
  useLogo?: boolean;
  avatarUrl?: string;
  visibility: 'PUBLIC' | 'PRIVATE';
  section: 'MALE & FEMALE' | 'MALE' | 'FEMALE';
  teacher: string;
  schedule: string;
  timeLabel: string;
  membersCount: number;
  membersList?: GroupMemberItem[];
  previewText: string;
  description: string;
  onlineDot?: boolean;
  initialMessages: GroupMessage[];
}

export interface GroupMessage {
  id: string;
  sender: string;
  role: 'Teacher' | 'Student';
  text: string;
  timestamp: string;
}

export interface DailyWisdom {
  arabic: string;
  translation: string;
  reference: string;
}

export interface JuzMeta {
  number: number;
  arabicName: string;
  transliteration: string;
  range: string;
}

export interface LiveSessionItem {
  id: string;
  title: string;
  instructor: string;
  teacherEmail?: string;
  dayTime: string;
  track: string;
  section: 'MALE & FEMALE' | 'MALE' | 'FEMALE';
  seatsOpen: number;
  roomCode: string;
  meetLink?: string;
  durationMins?: number;
  groupId?: string;
  isPrivate?: boolean;
  attendees?: string[];
  expectedCount?: number;
  status: 'Live Now' | 'Upcoming' | 'Weekly Circle' | 'Ongoing' | 'Completed';
}

export interface StudentRosterItem {
  id: string;
  name: string;
  email: string;
  phone: string;
  country: string;
  gender: 'Male' | 'Female';
  juzDone: number;
  groupCode: string;
  status: 'Active' | 'Trial';
}

export interface PaymentRecordItem {
  id: string;
  studentName: string;
  studentEmail?: string;
  courseTitle: string;
  amountInr: number;
  method: 'Razorpay' | 'WhatsApp UPI';
  paymentId: string;
  status: 'verified' | 'pending';
  date: string;
  referredByCode?: string;
  referralRewardCredited?: boolean;
  creditRedeemedInr?: number;
}

export interface AssessmentRecordItem {
  id: string;
  studentName: string;
  assessedFor: string;
  recommendedCourse: string;
  assignedLevel: string;
  scorePercent: number;
  remarks: string;
  teacherName: string;
  recordedAt: string;
}

export interface TajweedRuleItem {
  id: string;
  category: 'Nun Sakinah' | 'Meem Sakinah' | 'Qalqalah' | 'Madd' | 'Makharij' | 'Ghunnah';
  title: string;
  arabicTerm: string;
  letters: string;
  summary: string;
  howToApply: string;
  arabicExample: string;
  transliteration: string;
  sourceRef: string;
  commonMistake: string;
}

export interface OnboardingSlide {
  badge: string;
  title: string;
  description: string;
  iconKey: 'mission' | 'vision' | 'live' | 'audio' | 'ai' | 'tracks';
}

export const ONBOARDING_SLIDES: OnboardingSlide[] = [
  {
    badge: 'OUR MISSION',
    title: 'Our Mission',
    description:
      "To help people worldwide recite the Holy Qur'an with proper Tajweed through accessible online learning in Qur'an reading, recitation, and pronunciation.",
    iconKey: 'mission',
  },
  {
    badge: 'OUR VISION',
    title: 'Our Vision',
    description:
      "To become a trusted global platform for Qur'anic education, empowering people of all ages and backgrounds to read, recite, understand, and connect with the Holy Qur'an through authentic Islamic teachings and proper Tajweed.",
    iconKey: 'vision',
  },
  {
    badge: 'LIVE CLASSES',
    title: 'Interactive Live Google Meet Sessions',
    description:
      'Join public academy sessions and dedicated male & female Halaqah groups with live attendance tracking and certified teachers.',
    iconKey: 'live',
  },
  {
    badge: 'OFFLINE AUDIO',
    title: "Mishary Rashid Full Qur'an MP3",
    description:
      'Listen to all 114 Surahs offline with Mishary Alafasy recitation, Surah download cache, and precision Ayat repeat controls.',
    iconKey: 'audio',
  },
  {
    badge: 'AI TAJWEED MENTOR',
    title: 'Instant Tajweed & Makharij Guidance',
    description:
      "Ask Tajweed rules, recitation tips, and Qur'an study questions anytime with concise, structured notes from your AI Mentor.",
    iconKey: 'ai',
  },
  {
    badge: 'ACADEMY TRACKS',
    title: 'Structured Courses & Global Community',
    description:
      "Enroll in guided Qur'an programs, track your 30-Juz progress, receive certificates, and connect with learners worldwide.",
    iconKey: 'tracks',
  },
];

export const TRUSTED_COUNTRIES = [
  { flag: '🇮🇳', name: 'India' },
  { flag: '🇦🇪', name: 'UAE' },
  { flag: '🇸🇦', name: 'Saudi Arabia' },
  { flag: '🇶🇦', name: 'Qatar' },
  { flag: '🇰🇼', name: 'Kuwait' },
  { flag: '🇴🇲', name: 'Oman' },
  { flag: '🇬🇧', name: 'United Kingdom' },
  { flag: '🇺🇸', name: 'United States' },
  { flag: '🇨🇦', name: 'Canada' },
  { flag: '🇸🇬', name: 'Singapore' },
  { flag: '🇲🇾', name: 'Malaysia' },
  { flag: '🇦🇺', name: 'Australia' },
];

export const INITIAL_ACADEMY_COURSES: CourseItem[] = [
  {
    id: 'quran-nazirah',
    title: "QUR'AN NAZIRAH",
    arabicTitle: 'قِرَاءَة القُرْآن نَظَرًا',
    category: 'Nazira',
    mode: 'Online',
    level: 'All Levels',
    duration: 'Flexible Track',
    schedule: 'Mon, Wed, Fri • 8:00 PM',
    groupFeeInr: 1000,
    individualFeeInr: 1500,
    instructor: 'Al Shaikh shuraim',
    summary: 'Structured AL MAQRA program with dedicated teacher guidance.',
    outcomes: [
      'Smooth sight-reading of the complete Mushaf with daily correction',
      'Eliminate vowel-length, Sukoon, and Tashdeed slips',
      'Track full 30-Juz milestones with weekly teacher reviews',
    ],
    modulesCount: 30,
  },
  {
    id: 'tajweed-basic',
    title: 'TAJWEED – BASIC LEVEL',
    arabicTitle: 'أَسَاسِيَّات التَّجْوِيد',
    category: 'Tajweed',
    mode: 'Online',
    level: 'Beginner',
    duration: '12 Weeks',
    schedule: 'Mon, Wed, Fri • 8:00 PM',
    groupFeeInr: 1000,
    individualFeeInr: 2000,
    instructor: 'Al Shaikh Salman',
    summary: 'Structured AL MAQRA program with dedicated teacher guidance.',
    outcomes: [
      'Master all 17 primary articulation points (Makharij al-Huruf)',
      'Apply Izhar, Idgham, Iqlab, and Ikhfa naturally while reciting',
      'Recite Surah Al-Fatihah and Juz Amma with live teacher verification',
    ],
    modulesCount: 16,
  },
  {
    id: 'hifz-al-quran',
    title: "HIFZ AL QUR'AN",
    arabicTitle: 'حِفْظ القُرْآن الكَرِيم',
    category: 'Hifz',
    mode: 'Both',
    level: 'All Levels',
    duration: 'Multi-Stage',
    schedule: 'Mon, Wed, Fri • 8:00 PM',
    groupFeeInr: 1000,
    individualFeeInr: 2000,
    instructor: 'Al Shaikh naeem',
    summary: 'Structured AL MAQRA program with dedicated teacher guidance.',
    outcomes: [
      'Follow a disciplined Sabaq, Sabqi, and Manzil memorization routine',
      'Receive live Tajweed checks before committing verses to memory',
      'Monthly Juz fluency tests with Al Maqra certification',
    ],
    modulesCount: 30,
  },
  {
    id: 'tajweed-advanced',
    title: 'TAJWEED – ADVANCED LEVEL',
    arabicTitle: 'التَّجْوِيد المُتَقَدِّم',
    category: 'Tajweed',
    mode: 'Online',
    level: 'ADVANCED',
    duration: '16 Weeks',
    schedule: 'Mon, Wed, Fri • 8:00 PM',
    groupFeeInr: 2000,
    individualFeeInr: 2000,
    instructor: 'Al Shaikh Muhammad',
    summary: 'Structured AL MAQRA program with dedicated teacher guidance.',
    outcomes: [
      'Master all secondary Madd counts (4, 5, and 6 harakaat) and Waqf & Ibtida',
      'Study classical Jazariyyah principles toward Ijazah readiness',
      'Guided recitation verification across long Surahs',
    ],
    modulesCount: 20,
  },
  {
    id: 'maqamath-al-quran',
    title: "MAQAMATH AL QUR'AN",
    arabicTitle: 'مَقَامَات القُرْآن',
    category: 'Maqamath',
    mode: 'Online',
    level: 'All Levels',
    duration: '10 Weeks',
    schedule: 'Mon, Wed, Fri • 8:00 PM',
    groupFeeInr: 1500,
    individualFeeInr: null,
    instructor: 'Al Shaikh Qari Muhammad',
    summary: 'Structured AL MAQRA program with dedicated teacher guidance.',
    outcomes: [
      'Explore classical Arabic melodic Maqamat (Bayati, Rast, Hijaz, Nahawand)',
      'Preserve strict Tajweed precision while beautifying recitation cadence',
      'Develop breath control and smooth verse transitions',
    ],
    modulesCount: 12,
  },
  {
    id: 'tafseer-al-quran',
    title: "TAFSEER AL QUR'AN",
    arabicTitle: 'تَفْسِير القُرْآن الكَرِيم',
    category: 'Tafseer',
    mode: 'Offline',
    level: 'All Levels',
    duration: '16 Weeks',
    schedule: 'Mon, Wed, Fri • 8:00 PM',
    groupFeeInr: 1500,
    individualFeeInr: null,
    instructor: 'Al Shaikh qathami',
    summary: 'Structured AL MAQRA program with dedicated teacher guidance.',
    outcomes: [
      'Study authentic classical Tafseer themes and contexts of revelation',
      'Reflect on key Surahs and apply Qur’anic lessons to daily life',
      'Interactive Q&A circles with structured weekly study notes',
    ],
    modulesCount: 16,
  },
];

export const ACADEMY_TEACHERS: TeacherProfile[] = [
  {
    id: 'salman',
    name: 'Al Shaikh Salman',
    role: 'Principal & Senior Tajweed Instructor',
    specialty: 'Makharij · Classical Tajweed · Hafs an Asim',
    experience: '14+ Years Teaching',
    bio: 'Leads foundational and intermediate Tajweed cohorts with structured voice correction and step-by-step recitation coaching.',
  },
  {
    id: 'shuraim',
    name: 'Al Shaikh Shuraim',
    role: 'Nazira & Recitation Lead',
    specialty: 'Nazira Fluency · Mushaf Reading · Assessment',
    experience: '11+ Years Teaching',
    bio: 'Guides beginners and adults into smooth, confident Mushaf recitation with warm, personalized feedback.',
  },
  {
    id: 'naeem',
    name: 'Al Shaikh Naeem',
    role: 'Head of Hifz & Daura Programs',
    specialty: 'Hifz Retention · Mutashabihat · Daura',
    experience: '12+ Years Teaching',
    bio: 'Specializes in disciplined Sabaq-Sabqi-Manzil memorization plans for youth and working professionals.',
  },
  {
    id: 'muhammad',
    name: 'Al Shaikh Qari Muhammad',
    role: 'Advanced Tajweed & Maqamath Mentor',
    specialty: 'Al-Jazariyyah · Maqamath · Ijazah Prep',
    experience: '13+ Years Teaching',
    bio: 'Guides advanced students through fine acoustic articulation, classical Maqamat, and Ijazah preparation.',
  },
];

export const HALAQAH_GROUPS: HalaqahGroup[] = [
  {
    id: 'al-maqra-official',
    code: '0100',
    name: 'AL MAQRA OFFICIAL',
    initials: 'AM',
    useLogo: true,
    avatarUrl: '/assets/al_maqra_logo.png',
    visibility: 'PUBLIC',
    section: 'MALE & FEMALE',
    teacher: 'Al Shaikh Salman',
    schedule: 'Daily Announcements • 8:00 PM',
    timeLabel: '8:00 PM',
    membersCount: 19,
    membersList: [
      { id: 'gm-1', name: 'Muhammad S Hameed', email: 'muhammadkerala2165@gmail.com', role: 'Admin' },
      { id: 'gm-2', name: 'Al Shaikh Salman', email: 'salman@almaqra.academy', role: 'Teacher' },
      { id: 'gm-3', name: 'RUWAD', email: 'ruwad.learn@gmail.com', role: 'Student' },
      { id: 'gm-4', name: 'Samantha Chavez', email: 'samantha.chavez@gmail.com', role: 'Student' },
      { id: 'gm-5', name: 'Sabirahakkim', email: 'sabirahakkim@gmail.com', role: 'Student' },
    ],
    previewText: 'Hi',
    description:
      'Official AL MAQRA community circle for academy updates, Jumu’ah reminders, live Google Meet links, and cohort schedules.',
    initialMessages: [
      {
        id: 'm1',
        sender: 'Al Shaikh Salman',
        role: 'Teacher',
        text: 'Assalamu Alaikum everyone. Welcome to AL MAQRA OFFICIAL. Tonight’s public Tajweed review begins at 8:00 PM IST.',
        timestamp: '7:45 PM',
      },
      {
        id: 'm2',
        sender: 'Muhammad S Hameed',
        role: 'Student',
        text: 'Hi',
        timestamp: '8:00 PM',
      },
    ],
  },
  {
    id: 'tajweed-basic-group',
    code: '0101',
    name: 'Tajweed Basic',
    initials: 'TB',
    visibility: 'PRIVATE',
    section: 'MALE',
    teacher: 'Al Shaikh Salman',
    schedule: 'Mon, Wed, Fri • 8:00 PM',
    timeLabel: '8:00 PM',
    membersCount: 3,
    membersList: [
      { id: 'gm-6', name: 'Al Shaikh Salman', email: 'salman@almaqra.academy', role: 'Teacher' },
      { id: 'gm-7', name: 'Muhammad S Hameed', email: 'muhammadkerala2165@gmail.com', role: 'Admin' },
      { id: 'gm-8', name: 'Gemklip Produc', email: 'gemklip@gmail.com', role: 'Student' },
    ],
    previewText: 'Group created and ready for sessions.',
    description:
      'Dedicated brothers circle for Tajweed Basic Level focusing on Makharij, Nun Sakinah, and Juz Amma recitation.',
    onlineDot: true,
    initialMessages: [
      {
        id: 'm3',
        sender: 'Al Shaikh Salman',
        role: 'Teacher',
        text: 'Group created and ready for sessions.',
        timestamp: '8:00 PM',
      },
    ],
  },
  {
    id: 'sisters-nazira-circle',
    code: '0102',
    name: 'Sisters Nazira & Tajweed',
    initials: 'SN',
    visibility: 'PUBLIC',
    section: 'FEMALE',
    teacher: 'Ustadha Maryam K.',
    schedule: 'Tue, Thu, Sat • 7:30 PM',
    timeLabel: '7:30 PM',
    membersCount: 14,
    membersList: [
      { id: 'gm-9', name: 'Ustadha Maryam K.', email: 'maryam@almaqra.academy', role: 'Teacher' },
      { id: 'gm-10', name: 'Sabirahakkim', email: 'sabirahakkim@gmail.com', role: 'Student' },
      { id: 'gm-11', name: 'Amina Farooq', email: 'amina.f@gmail.com', role: 'Student' },
      { id: 'gm-12', name: 'Fatima Zahra', email: 'fatima.z@gmail.com', role: 'Student' },
    ],
    previewText: 'Open for new sisters joining Nazira fluency.',
    description:
      'Dignified, dedicated sisters Halaqah for daily Mushaf sight-reading and practical Tajweed refinement.',
    initialMessages: [
      {
        id: 'm4',
        sender: 'Ustadha Maryam K.',
        role: 'Teacher',
        text: 'Assalamu Alaikum sisters! Please review Surah Al-Mulk Ayat 1–10 ahead of Thursday’s circle.',
        timestamp: '7:30 PM',
      },
    ],
  },
];

export const LIVE_SESSIONS: LiveSessionItem[] = [
  {
    id: 'live-1',
    title: 'Tajweed Basic',
    instructor: 'Al Shaikh Salman',
    teacherEmail: 'salman@almaqra.academy',
    dayTime: 'Tomorrow • 8:30 PM IST',
    track: 'TAJWEED – BASIC LEVEL',
    section: 'MALE',
    seatsOpen: 6,
    roomCode: 'MEET-0101',
    meetLink: '',
    durationMins: 45,
    groupId: '0101',
    isPrivate: true,
    attendees: ['Muhammad S Hameed'],
    expectedCount: 1,
    status: 'Completed',
  },
  {
    id: 'live-2',
    title: 'tajweed basis',
    instructor: 'Al Shaikh Salman',
    teacherEmail: 'salman@almaqra.academy',
    dayTime: 'Tomorrow • 8:30 PM IST',
    track: 'TAJWEED – BASIC LEVEL',
    section: 'MALE & FEMALE',
    seatsOpen: 9,
    roomCode: 'MEET-0100',
    meetLink: '',
    durationMins: 45,
    groupId: '0100',
    isPrivate: false,
    attendees: ['RUWAD', 'Muhammad S Hameed'],
    expectedCount: 2,
    status: 'Ongoing',
  },
  {
    id: 'live-3',
    title: 'TILAWATH AL QURAN',
    instructor: 'Al Shaikh Salman',
    teacherEmail: 'salman@almaqra.academy',
    dayTime: 'Tomorrow • 8:30 PM IST',
    track: "QUR'AN NAZIRAH",
    section: 'MALE & FEMALE',
    seatsOpen: 11,
    roomCode: 'MEET-0100',
    meetLink: '',
    durationMins: 45,
    groupId: '0100',
    isPrivate: false,
    attendees: ['Samantha Chavez'],
    expectedCount: 1,
    status: 'Upcoming',
  },
  {
    id: 'live-4',
    title: 'TILAWATH AL QURAN',
    instructor: 'Al Shaikh Salman',
    teacherEmail: 'salman@almaqra.academy',
    dayTime: 'Tomorrow • 8:30 PM IST',
    track: "QUR'AN NAZIRAH",
    section: 'FEMALE',
    seatsOpen: 8,
    roomCode: 'MEET-0102',
    meetLink: '',
    durationMins: 45,
    groupId: '0102',
    isPrivate: true,
    attendees: [],
    expectedCount: 1,
    status: 'Upcoming',
  },
];

export const INITIAL_STUDENTS_ROSTER: StudentRosterItem[] = [
  { id: 'stu-1', name: 'Muhammad S Hameed', email: 'muhammadkerala2165@gmail.com', phone: '8547182165', country: 'India', gender: 'Male', juzDone: 1, groupCode: '0100', status: 'Active' },
  { id: 'stu-2', name: 'Gemklip Produc', email: 'gemklip@gmail.com', phone: '9497577616', country: 'India', gender: 'Male', juzDone: 2, groupCode: '0101', status: 'Active' },
  { id: 'stu-3', name: 'zenvycart cart', email: 'zenvycart@gmail.com', phone: '9847122301', country: 'UAE', gender: 'Male', juzDone: 1, groupCode: '0101', status: 'Active' },
  { id: 'stu-4', name: 'Sabirahakkim', email: 'sabirahakkim@gmail.com', phone: '9745210048', country: 'India', gender: 'Female', juzDone: 4, groupCode: '0102', status: 'Active' },
  { id: 'stu-5', name: 'Samantha Chavez', email: 'samantha.chavez@gmail.com', phone: '9012345611', country: 'United States', gender: 'Female', juzDone: 3, groupCode: '0100', status: 'Active' },
  { id: 'stu-6', name: 'RUWAD', email: 'ruwad.learn@gmail.com', phone: '9544332211', country: 'Saudi Arabia', gender: 'Male', juzDone: 2, groupCode: '0100', status: 'Active' },
  { id: 'stu-7', name: 'Amina Farooq', email: 'amina.f@gmail.com', phone: '9895120045', country: 'Qatar', gender: 'Female', juzDone: 5, groupCode: '0102', status: 'Active' },
  { id: 'stu-8', name: 'Yusuf Kareem', email: 'yusuf.kareem@gmail.com', phone: '9745001122', country: 'United Kingdom', gender: 'Male', juzDone: 6, groupCode: '0101', status: 'Active' },
  { id: 'stu-9', name: 'Fatima Zahra', email: 'fatima.z@gmail.com', phone: '9846234410', country: 'India', gender: 'Female', juzDone: 8, groupCode: '0102', status: 'Active' },
  { id: 'stu-10', name: 'Ibrahim Najeeb', email: 'ibrahim.n@gmail.com', phone: '9715044221', country: 'UAE', gender: 'Male', juzDone: 1, groupCode: '0100', status: 'Trial' },
  { id: 'stu-11', name: 'Zainab Rasheed', email: 'zainab.r@gmail.com', phone: '9655011234', country: 'Kuwait', gender: 'Female', juzDone: 3, groupCode: '0102', status: 'Active' },
  { id: 'stu-12', name: 'Bilal Ahmad', email: 'bilal.ahmad@gmail.com', phone: '9447112299', country: 'India', gender: 'Male', juzDone: 4, groupCode: '0101', status: 'Active' },
  { id: 'stu-13', name: 'Hafsa Siddiqui', email: 'hafsa.s@gmail.com', phone: '9689112233', country: 'Oman', gender: 'Female', juzDone: 7, groupCode: '0102', status: 'Active' },
  { id: 'stu-14', name: 'Umar Faruq', email: 'umar.f@gmail.com', phone: '6590112244', country: 'Singapore', gender: 'Male', juzDone: 2, groupCode: '0100', status: 'Active' },
  { id: 'stu-15', name: 'Khadija Salim', email: 'khadija.s@gmail.com', phone: '6012334455', country: 'Malaysia', gender: 'Female', juzDone: 9, groupCode: '0102', status: 'Active' },
  { id: 'stu-16', name: 'Hamza Tariq', email: 'hamza.t@gmail.com', phone: '4165550192', country: 'Canada', gender: 'Male', juzDone: 1, groupCode: '0101', status: 'Trial' },
  { id: 'stu-17', name: 'Mariam Nasser', email: 'mariam.n@gmail.com', phone: '6141234567', country: 'Australia', gender: 'Female', juzDone: 5, groupCode: '0102', status: 'Active' },
  { id: 'stu-18', name: 'Anas Basheer', email: 'anas.b@gmail.com', phone: '9946112233', country: 'India', gender: 'Male', juzDone: 3, groupCode: '0100', status: 'Active' },
  { id: 'stu-19', name: 'Safiyya Mansoor', email: 'safiyya.m@gmail.com', phone: '9847998811', country: 'India', gender: 'Female', juzDone: 2, groupCode: '0102', status: 'Active' },
];

export const INITIAL_PAYMENTS: PaymentRecordItem[] = [
  { id: 'pay-1', studentName: 'Sabirahakkim', courseTitle: "QUR'AN NAZIRAH", amountInr: 1500, method: 'Razorpay', paymentId: 'pay_Q7x9KmL201', status: 'verified', date: '08 Dec 2026' },
  { id: 'pay-2', studentName: 'Gemklip Produc', courseTitle: 'TAJWEED – BASIC LEVEL', amountInr: 1000, method: 'Razorpay', paymentId: 'pay_Q7x9KmL202', status: 'pending', date: '08 Dec 2026' },
  { id: 'pay-3', studentName: 'zenvycart cart', courseTitle: "HIFZ AL QUR'AN", amountInr: 1000, method: 'Razorpay', paymentId: 'pay_Q7x9KmL203', status: 'pending', date: '07 Dec 2026' },
  { id: 'pay-4', studentName: 'RUWAD', courseTitle: 'TAJWEED – BASIC LEVEL', amountInr: 2000, method: 'WhatsApp UPI', paymentId: 'upi_88201491', status: 'pending', date: '07 Dec 2026' },
  { id: 'pay-5', studentName: 'Samantha Chavez', courseTitle: "QUR'AN NAZIRAH", amountInr: 1000, method: 'Razorpay', paymentId: 'pay_Q7x9KmL205', status: 'pending', date: '06 Dec 2026' },
  { id: 'pay-6', studentName: 'Amina Farooq', courseTitle: "MAQAMATH AL QUR'AN", amountInr: 1500, method: 'Razorpay', paymentId: 'pay_Q7x9KmL206', status: 'pending', date: '05 Dec 2026' },
  { id: 'pay-7', studentName: 'Yusuf Kareem', courseTitle: 'TAJWEED – ADVANCED LEVEL', amountInr: 2000, method: 'Razorpay', paymentId: 'pay_Q7x9KmL207', status: 'pending', date: '04 Dec 2026' },
];

export const DAILY_WISDOMS: DailyWisdom[] = [
  {
    arabic: 'وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا',
    translation: "And recite the Qur'an with measured recitation.",
    reference: 'Surah Al-Muzzammil 73:4',
  },
  {
    arabic: 'خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ',
    translation: "The best among you are those who learn the Qur'an and teach it.",
    reference: 'Sahih al-Bukhari 5027',
  },
  {
    arabic: 'وَلَقَدْ يَسَّرْنَا الْقُرْآنَ لِلذِّكْرِ فَهَلْ مِن مُّدَّكِرٍ',
    translation:
      "And We have certainly made the Qur'an easy for remembrance, so is there any who will remember?",
    reference: 'Surah Al-Qamar 54:17',
  },
];

export const THIRTY_JUZ_META: JuzMeta[] = [
  { number: 1, arabicName: 'الم', transliteration: 'Alif Lam Meem', range: 'Al-Fatihah 1 – Al-Baqarah 141' },
  { number: 2, arabicName: 'سَيَقُولُ', transliteration: 'Sayaqool', range: 'Al-Baqarah 142 – 252' },
  { number: 3, arabicName: 'تِلْكَ الرُّسُلُ', transliteration: 'Tilkal Rusul', range: 'Al-Baqarah 253 – Aal-E-Imran 92' },
  { number: 4, arabicName: 'لَنْ تَنَالُوا', transliteration: 'Lan Tana Loo', range: 'Aal-E-Imran 93 – An-Nisa 23' },
  { number: 5, arabicName: 'وَالْمُحْصَنَاتُ', transliteration: 'Wal Mohsanat', range: 'An-Nisa 24 – 147' },
  { number: 6, arabicName: 'لَا يُحِبُّ اللَّهُ', transliteration: 'La Yuhibbullah', range: "An-Nisa 148 – Al-Ma'idah 81" },
  { number: 7, arabicName: 'وَإِذَا سَمِعُوا', transliteration: 'Wa Iza Samiu', range: "Al-Ma'idah 82 – Al-An'am 110" },
  { number: 8, arabicName: 'وَلَوْ أَنَّنَا', transliteration: 'Wa Lau Annana', range: "Al-An'am 111 – Al-A'raf 87" },
  { number: 9, arabicName: 'قَالَ الْمَلَأُ', transliteration: 'Qalal Malao', range: "Al-A'raf 88 – Al-Anfal 40" },
  { number: 10, arabicName: 'وَاعْلَمُوا', transliteration: "Wa A'lamu", range: 'Al-Anfal 41 – At-Tawbah 92' },
  { number: 11, arabicName: 'يَعْتَذِرُونَ', transliteration: 'Yatazeroon', range: 'At-Tawbah 93 – Hud 5' },
  { number: 12, arabicName: 'وَمَا مِنْ دَابَّةٍ', transliteration: "Wa Mamin Da'abat", range: 'Hud 6 – Yusuf 52' },
  { number: 13, arabicName: 'وَمَا أُبَرِّئُ', transliteration: 'Wa Ma Ubrioo', range: 'Yusuf 53 – Ibrahim 52' },
  { number: 14, arabicName: 'رُبَمَا', transliteration: 'Rubama', range: 'Al-Hijr 1 – An-Nahl 128' },
  { number: 15, arabicName: 'سُبْحَانَ الَّذِي', transliteration: 'Subhanallazi', range: 'Al-Isra 1 – Al-Kahf 74' },
  { number: 16, arabicName: 'قَالَ أَلَمْ', transliteration: 'Qal Alam', range: 'Al-Kahf 75 – Ta-Ha 135' },
  { number: 17, arabicName: 'اقْتَرَبَ', transliteration: 'Aqtarabo', range: 'Al-Anbiya 1 – Al-Hajj 78' },
  { number: 18, arabicName: 'قَدْ أَفْلَحَ', transliteration: 'Qadd Aflaha', range: "Al-Mu'minun 1 – Al-Furqan 20" },
  { number: 19, arabicName: 'وَقَالَ الَّذِينَ', transliteration: 'Wa Qalallazina', range: 'Al-Furqan 21 – An-Naml 55' },
  { number: 20, arabicName: 'أَمَّنْ خَلَقَ', transliteration: "A'man Khalaq", range: 'An-Naml 56 – Al-Ankabut 45' },
  { number: 21, arabicName: 'اتْلُ مَا أُوحِيَ', transliteration: 'Utlu Ma Oohi', range: 'Al-Ankabut 46 – Al-Ahzab 30' },
  { number: 22, arabicName: 'وَمَنْ يَقْنُتْ', transliteration: 'Wa Manyaqnut', range: 'Al-Ahzab 31 – Ya-Sin 27' },
  { number: 23, arabicName: 'وَمَا لِيَ', transliteration: 'Wa Mali', range: 'Ya-Sin 28 – Az-Zumar 31' },
  { number: 24, arabicName: 'فَمَنْ أَظْلَمُ', transliteration: 'Faman Azlam', range: 'Az-Zumar 32 – Fussilat 46' },
  { number: 25, arabicName: 'إِلَيْهِ يُرَدُّ', transliteration: 'Elahe Yuruddo', range: 'Fussilat 47 – Al-Jathiyah 37' },
  { number: 26, arabicName: 'حم', transliteration: "Ha'a Meem", range: 'Al-Ahqaf 1 – Adh-Dhariyat 30' },
  { number: 27, arabicName: 'قَالَ فَمَا خَطْبُكُمْ', transliteration: 'Qala Fama Khatbukum', range: 'Adh-Dhariyat 31 – Al-Hadid 29' },
  { number: 28, arabicName: 'قَدْ سَمِعَ اللَّهُ', transliteration: 'Qadd Sami Allah', range: 'Al-Mujadila 1 – At-Tahrim 12' },
  { number: 29, arabicName: 'تَبَارَكَ الَّذِي', transliteration: 'Tabarakallazi', range: 'Al-Mulk 1 – Al-Mursalat 50' },
  { number: 30, arabicName: 'عَمَّ', transliteration: 'Amma Yatasa’aloon', range: 'An-Naba 1 – An-Nas 6' },
];

export const TAJWEED_RULES: TajweedRuleItem[] = [
  {
    id: 'izhar',
    category: 'Nun Sakinah',
    title: 'Izhar Halqi (Clear Pronunciation)',
    arabicTerm: 'الإِظْهَار الحَلْقِي',
    letters: 'ء  ه  ع  ح  غ  خ',
    summary: 'Pronounce the Nun Sakinah or Tanween crisply from its makhraj without nasal prolongation when followed by any of the 6 throat letters.',
    howToApply: 'Touch the tip of the tongue cleanly to the upper gum ridge for Nun, release smoothly without bouncing, and move directly into the throat letter.',
    arabicExample: 'مِنْ خَوْفٍ  ·  أَنْعَمْتَ  ·  سَمِيعٌ عَلِيمٌ',
    transliteration: "Min khawf · An'amta · Samee'un 'Aleem",
    sourceRef: 'Surah Quraysh 106:4 · Al-Fatihah 1:7',
    commonMistake: 'Holding a long Ghunnah before the throat letter or adding a slight pause after Nun.',
  },
  {
    id: 'idgham',
    category: 'Nun Sakinah',
    title: 'Idgham (Merging With & Without Ghunnah)',
    arabicTerm: 'الإِدْغَام',
    letters: 'ي  ر  م  ل  و  ن  (يَرْمَلُون)',
    summary: 'Merge Nun Sakinah or Tanween into the following letter: with 2-count Ghunnah for ي ن م و, and completely without Ghunnah for ل and ر.',
    howToApply: 'For يَنْمُو, let nasal resonance flow cleanly for 2 harakaat as letters blend. For ل and ر, pronounce a doubled Lam or Ra with no nasal sound.',
    arabicExample: 'مَن يَعْمَلْ  ·  مِن رَّبِّهِمْ  ·  هُدًى لِّلْمُتَّقِينَ',
    transliteration: 'May-ya’mal · Mir-rabbihim · Hudal-lil-muttaqeen',
    sourceRef: 'Surah Az-Zalzalah 99:7 · Al-Baqarah 2:2',
    commonMistake: 'Applying Idgham inside a single word such as دُنْيَا or صِنْوَان.',
  },
  {
    id: 'ikhfa',
    category: 'Nun Sakinah',
    title: 'Ikhfa Haqiqi (Concealed Nasalization)',
    arabicTerm: 'الإِخْفَاء الحَقِيقِي',
    letters: '15 letters (ت ث ج د ذ ز س ش ص ض ط ظ ف ق ك)',
    summary: 'Conceal the Nun sound between Izhar and Idgham with a 2-count Ghunnah while positioning the tongue near the upcoming letter.',
    howToApply: 'Hover the tongue close to the next letter without pressing on the Nun makhraj. Make Ghunnah heavy before heavy letters and light before light letters.',
    arabicExample: 'مِنْ قَبْلِ  ·  كُنتُمْ  ·  أَنزَلْنَا',
    transliteration: 'Min qabli · Kuntum · Anzalna',
    sourceRef: 'Surah Al-Baqarah 2:4 · Al-Qadr 97:1',
    commonMistake: 'Touching the tongue tip to the gum ridge, turning Ikhfa into Izhar.',
  },
  {
    id: 'iqlab',
    category: 'Nun Sakinah',
    title: 'Iqlab (Conversion to Meem)',
    arabicTerm: 'الإِقْلَاب',
    letters: 'ب',
    summary: 'When Nun Sakinah or Tanween is followed by Ba (ب), convert the Nun sound into a hidden Meem held with a 2-count nasal Ghunnah.',
    howToApply: 'Bring the lips together gently without squeezing tightly, sustain the nasal hum for 2 counts, then release smoothly into the Ba.',
    arabicExample: 'مِن بَعْدِ  ·  سَمِيعٌ بَصِيرٌ',
    transliteration: "Mim-ba'di · Samee'um-baseer",
    sourceRef: 'Surah Al-Baqarah 2:27 · Al-Isra 17:1',
    commonMistake: 'Pressing the lips too hard or leaving a gap that weakens the Meem conversion.',
  },
  {
    id: 'meem-sakinah',
    category: 'Meem Sakinah',
    title: 'Ikhfa Shafawi & Idgham Shafawi',
    arabicTerm: 'أَحْكَام المِيم السَّاكِنَة',
    letters: 'ب (Ikhfa) · م (Idgham) · Others (Izhar)',
    summary: 'Meem Sakinah carries a 2-count Ghunnah before Ba and before another Meem, and is pronounced clearly before all other letters.',
    howToApply: 'Be extra vigilant for Izhar Shafawi before Waw (و) or Fa (ف) so you do not conceal the Meem.',
    arabicExample: 'تَرْمِيهِم بِحِجَارَةٍ  ·  لَهُم مَّغْفِرَةٌ  ·  هُمْ فِيهَا',
    transliteration: 'Tarmeehim-bihijarah · Lahum-maghfirah · Hum feeha',
    sourceRef: 'Surah Al-Fil 105:4 · Al-Mulk 67:12',
    commonMistake: 'Holding Ghunnah when Meem Sakinah meets Fa (ف) or Waw (و).',
  },
  {
    id: 'qalqalah',
    category: 'Qalqalah',
    title: 'Qalqalah (Echoing Bounce)',
    arabicTerm: 'القَلْقَلَة',
    letters: 'ق  ط  ب  ج  د  (قُطْبُ جَدّ)',
    summary: 'Produce a crisp, unvoweled echoing release when one of the 5 Qalqalah letters carries a Sukoon.',
    howToApply: 'Separate the two organs of articulation quickly without adding a vowel sound after the letter.',
    arabicExample: 'قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ  ·  لَمْ يَلِدْ وَلَمْ يُولَدْ',
    transliteration: 'Qul a’oodhu bi-rabbil-falaq · Lam yalid wa lam yoolad',
    sourceRef: 'Surah Al-Falaq 113:1 · Al-Ikhlas 112:3',
    commonMistake: 'Turning the bounce into an extra vowel or exaggerating mid-word Qalqalah.',
  },
  {
    id: 'madd',
    category: 'Madd',
    title: 'Madd Tabee’i, Muttasil & Lazim',
    arabicTerm: 'أَحْكَام المَدّ',
    letters: 'ا  و  ي  (after matching vowels)',
    summary: 'Balance elongation counts consistently: 2 harakaat for natural Madd, 4–5 for Muttasil/Munfasil, and 6 for Madd Lazim.',
    howToApply: 'Measure harakaat steadily according to your recitation speed so elongations remain proportional.',
    arabicExample: 'وَلَا الضَّالِّينَ  ·  إِذَا جَاءَ نَصْرُ اللَّهِ',
    transliteration: 'Wa lad-daaaalleen (6) · Idha jaaa’a nasrullah (4–5)',
    sourceRef: 'Surah Al-Fatihah 1:7 · An-Nasr 110:1',
    commonMistake: 'Shortening the natural 2-count Madd or nasalizing the open vowel.',
  },
  {
    id: 'makharij',
    category: 'Makharij',
    title: 'The 5 Major Articulation Regions',
    arabicTerm: 'مَخَارِج الحُرُوف الخَمْسَة',
    letters: 'Al-Jawf · Al-Halq · Al-Lisan · Ash-Shafatan · Al-Khayshum',
    summary: 'Every Arabic letter originates from one of five anatomical zones: empty cavity, throat, tongue, lips, and nasal passage.',
    howToApply: 'Test any consonant by placing a Hamzah with Fathah before it and Sukoon on the letter (أَقْ ، أَعْ ، أَضْ).',
    arabicExample: 'أَءْ · أَعْ · أَحْ · أَضْ · أَمْ',
    transliteration: "A' · A'a · Ah · Ad · Am",
    sourceRef: 'Muqaddimah al-Jazariyyah — Bab al-Makharij',
    commonMistake: 'Confusing middle-throat ع / ح with soft English "a" / "h" sounds.',
  },
  {
    id: 'ghunnah',
    category: 'Ghunnah',
    title: 'Nun & Meem Mushaddadah',
    arabicTerm: 'النُّون وَالمِيم المُشَدَّدَتَان',
    letters: 'نّ  ·  مّ',
    summary: 'Whenever Nun or Meem carries a Shaddah, sustain the fullest level of nasal resonance for 2 full harakaat.',
    howToApply: 'Direct the vibration cleanly through Al-Khayshum (nasal passage) rather than rushing past.',
    arabicExample: 'إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ  ·  عَمَّ يَتَسَاءَلُونَ',
    transliteration: "Innaa a'taynaka al-kawthar · 'Amma yatasa'aloon",
    sourceRef: 'Surah Al-Kawthar 108:1 · An-Naba 78:1',
    commonMistake: 'Skipping the 2-count hold on نّ and مّ during faster recitation.',
  },
];

export const STUDY_PLANS = [
  {
    id: 'khatm-30',
    title: '30-Day Khatm Plan',
    pace: '20 pages / 204 ayat daily',
    focus: '4 pages after each obligatory prayer for a steady 30-day completion.',
    targetDays: 30,
  },
  {
    id: 'khatm-60',
    title: '60-Day Reflective Khatm',
    pace: '10 pages daily',
    focus: 'Balances Uthmani recitation with English translation reflection.',
    targetDays: 60,
  },
  {
    id: 'juz-amma-hifz',
    title: "Juz 'Amma 45-Day Hifz",
    pace: '10–12 Ayat daily + Friday revision',
    focus: 'Structured Sabaq & Sabqi routine starting from Surah An-Nas upward.',
    targetDays: 45,
  },
];
