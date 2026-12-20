import React, { useEffect, useMemo, useState } from 'react';
import {
  ArrowLeft,
  Check,
  CheckCircle2,
  Clock,
  Copy,
  ExternalLink,
  Gift,
  GraduationCap,
  HelpCircle,
  Info,
  Lock,
  Pencil,
  Plus,
  Search,
  Share2,
  Sparkles,
  Trash2,
  User,
  Users,
  X,
} from 'lucide-react';
import { CourseItem } from '../data/catalog';
import {
  EnrollmentRecord,
  ReferralRewardRecord,
  UserProfileState,
} from '../hooks/useAlMaqraState';
import { OutlinedInput, OutlinedTextarea } from '../components/OutlinedField';
import {
  buildRazorpayPaymentUrlWithAmount,
  fetchRazorpayConfig,
  normalizeRazorpayPaymentLink,
  verifyRazorpayPayment,
} from '../lib/razorpay';

interface CoursesViewProps {
  courses: CourseItem[];
  enrollments: EnrollmentRecord[];
  referralCode: string;
  referralCreditsInr: number;
  referralRewards: ReferralRewardRecord[];
  userProfile: UserProfileState;
  razorpayPaymentLink?: string;
  onEnroll: (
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
  ) => void;
  onAddOrUpdateCourse: (course: CourseItem) => void;
  onDeleteCourse: (courseId: string) => void;
}

const REFERRAL_DISCOUNT_INR = 250;

function extractReferralCode(rawInput: string): string | null {
  const trimmed = rawInput.trim();
  if (!trimmed) return null;

  // Support full URLs like https://almaqra.academy/invite?ref=MAQRA-CGUE0Y
  try {
    if (/^https?:\/\//i.test(trimmed)) {
      const parsed = new URL(trimmed);
      const refParam = (parsed.searchParams.get('ref') || parsed.searchParams.get('referral') || '').trim();
      if (/^[A-Za-z0-9_-]{5,24}$/.test(refParam)) {
        return refParam.toUpperCase();
      }
    }
  } catch {
    // fall through to regex match
  }

  // Support query fragment like ?ref=MAQRA-CGUE0Y
  const queryMatch = /[?&](?:ref|referral)=([A-Za-z0-9_-]{5,24})/i.exec(trimmed);
  if (queryMatch) {
    return queryMatch[1].toUpperCase();
  }

  // Support direct code like MAQRA-CGUE0Y
  const codeMatch = /^(MAQRA-[A-Za-z0-9]{4,16})$/i.exec(trimmed);
  if (codeMatch) {
    return codeMatch[1].toUpperCase();
  }

  return null;
}

export function CoursesView({
  courses,
  enrollments,
  referralCode,
  referralCreditsInr,
  referralRewards,
  userProfile,
  razorpayPaymentLink,
  onEnroll,
  onAddOrUpdateCourse,
  onDeleteCourse,
}: CoursesViewProps) {
  const [viewMode, setViewMode] = useState<'registered' | 'browse'>('registered');
  const [deliveryFilter, setDeliveryFilter] = useState<'All' | 'Online' | 'Offline'>('All');
  const [search, setSearch] = useState('');
  const [enrollTarget, setEnrollTarget] = useState<CourseItem | null>(null);
  const [selectedPlan, setSelectedPlan] = useState<'Free Trial' | 'Group' | 'Individual'>('Group');
  const [studentNameDraft, setStudentNameDraft] = useState(userProfile.name);
  const [studentPhoneDraft, setStudentPhoneDraft] = useState(userProfile.phone);
  const [timingDraft, setTimingDraft] = useState('Evening (7:00 PM – 9:00 PM)');
  const [studentLevelDraft, setStudentLevelDraft] = useState<
    'Beginner' | 'Intermediate' | 'Hafiz / Advanced'
  >('Beginner');
  const [teacherNotesDraft, setTeacherNotesDraft] = useState('');
  const [razorpayIdDraft, setRazorpayIdDraft] = useState('');
  const [paymentCompleted, setPaymentCompleted] = useState(false);
  const [serverPaymentLink, setServerPaymentLink] = useState<string | null>(null);
  const [paymentProcessing, setPaymentProcessing] = useState(false);
  const [paymentError, setPaymentError] = useState<string | null>(null);
  const [verificationBadge, setVerificationBadge] = useState<string>('');
  const [enrollSavedBanner, setEnrollSavedBanner] = useState(false);
  const [referralInputDraft, setReferralInputDraft] = useState('');
  const [appliedReferralCode, setAppliedReferralCode] = useState<string | null>(null);
  const [referralErrorMsg, setReferralErrorMsg] = useState<string | null>(null);
  const [referralStatusMsg, setReferralStatusMsg] = useState<string | null>(null);

  useEffect(() => {
    void fetchRazorpayConfig().then((cfg) => {
      setServerPaymentLink(cfg.paymentLink);
    });
    // Pre-fill ONLY if user arrived via another student's ?ref=... URL (never own code)
    try {
      const urlRef = new URLSearchParams(window.location.search).get('ref');
      const extracted = urlRef ? extractReferralCode(`?ref=${urlRef}`) : null;
      const ownCode = referralCode.trim().toUpperCase();
      if (extracted && extracted !== ownCode) {
        setReferralInputDraft(`https://almaqra.academy/invite?ref=${extracted}`);
        setAppliedReferralCode(extracted);
        setReferralErrorMsg(null);
        setReferralStatusMsg(
          `Invited by ${extracted}. Complete your ₹1,000 enrollment so your friend unlocks ₹${REFERRAL_DISCOUNT_INR} off their next fee.`
        );
      }
    } catch {
      // ignore URL parsing errors
    }
  }, [referralCode]);

  const resolvedPaymentLink =
    normalizeRazorpayPaymentLink(razorpayPaymentLink) ||
    normalizeRazorpayPaymentLink(serverPaymentLink);

  const [editingCourse, setEditingCourse] = useState<CourseItem | null>(null);
  const [showAddForm, setShowAddForm] = useState(false);
  const [copiedRef, setCopiedRef] = useState(false);
  const [trialBooked, setTrialBooked] = useState(false);

  const [titleDraft, setTitleDraft] = useState('');
  const [instructorDraft, setInstructorDraft] = useState('');
  const [levelDraft, setLevelDraft] = useState('All Levels');
  const [scheduleDraft, setScheduleDraft] = useState('Mon, Wed, Fri • 8:00 PM');
  const [groupFeeDraft, setGroupFeeDraft] = useState('1000');
  const [indivFeeDraft, setIndivFeeDraft] = useState('2000');

  const referralUrl = `https://almaqra.academy/invite?ref=${referralCode}`;

  const visibleCourses = useMemo(() => {
    const q = search.trim().toLowerCase();
    return courses.filter((course) => {
      const isReg = enrollments.some((e) => e.courseId === course.id);
      if (viewMode === 'registered' && !isReg) return false;
      if (deliveryFilter !== 'All' && course.mode !== deliveryFilter && course.mode !== 'Both') {
        return false;
      }
      if (!q) return true;
      return (
        course.title.toLowerCase().includes(q) ||
        course.instructor.toLowerCase().includes(q) ||
        course.level.toLowerCase().includes(q)
      );
    });
  }, [courses, enrollments, viewMode, deliveryFilter, search]);

  const openEnrollmentFlow = (
    course: CourseItem,
    defaultPlan?: 'Free Trial' | 'Group' | 'Individual'
  ) => {
    const existing = enrollments.find((e) => e.courseId === course.id);
    const nextPlan = defaultPlan ?? existing?.planType ?? 'Group';
    setEnrollTarget(course);
    setSelectedPlan(nextPlan);
    setStudentNameDraft(existing?.studentName || userProfile.name);
    setStudentPhoneDraft(existing?.studentPhone || userProfile.phone);
    setTimingDraft(existing?.preferredTiming || 'Evening (7:00 PM – 9:00 PM)');
    setStudentLevelDraft(
      existing?.level === 'Intermediate' || existing?.level === 'Hafiz / Advanced'
        ? existing.level
        : 'Beginner'
    );
    setTeacherNotesDraft(existing?.notes || '');
    const existingPayId = existing?.razorpayPaymentId || '';
    setRazorpayIdDraft(existingPayId);
    setPaymentCompleted(Boolean(existingPayId && nextPlan !== 'Free Trial'));
    setPaymentProcessing(false);
    setPaymentError(null);
    setEnrollSavedBanner(false);
    setReferralErrorMsg(null);
  };

  const openCourseForm = (existing?: CourseItem) => {
    if (existing) {
      setEditingCourse(existing);
      setTitleDraft(existing.title);
      setInstructorDraft(existing.instructor);
      setLevelDraft(existing.level);
      setScheduleDraft(existing.schedule);
      setGroupFeeDraft(String(existing.groupFeeInr));
      setIndivFeeDraft(existing.individualFeeInr ? String(existing.individualFeeInr) : '');
    } else {
      setEditingCourse(null);
      setTitleDraft('');
      setInstructorDraft('Al Shaikh Salman');
      setLevelDraft('All Levels');
      setScheduleDraft('Mon, Wed, Fri • 8:00 PM');
      setGroupFeeDraft('1000');
      setIndivFeeDraft('2000');
    }
    setShowAddForm(true);
  };

  const handleSubmitCourse = (e: React.FormEvent) => {
    e.preventDefault();
    if (!titleDraft.trim()) return;
    const gFee = Math.max(0, Number(groupFeeDraft) || 1000);
    const iFee = indivFeeDraft.trim() ? Math.max(0, Number(indivFeeDraft) || 2000) : null;
    const item: CourseItem = editingCourse
      ? {
          ...editingCourse,
          title: titleDraft.trim().toUpperCase(),
          instructor: instructorDraft.trim() || 'Al Shaikh Salman',
          level: levelDraft.trim() || 'All Levels',
          schedule: scheduleDraft.trim() || 'Mon, Wed, Fri • 8:00 PM',
          groupFeeInr: gFee,
          individualFeeInr: iFee,
        }
      : {
          id: `course-${Date.now()}`,
          title: titleDraft.trim().toUpperCase(),
          arabicTitle: 'بَرْنَامَج المَقْرَأ',
          category: 'Tajweed',
          mode: 'Online',
          level: levelDraft.trim() || 'All Levels',
          duration: '12 Weeks',
          schedule: scheduleDraft.trim() || 'Mon, Wed, Fri • 8:00 PM',
          groupFeeInr: gFee,
          individualFeeInr: iFee,
          instructor: instructorDraft.trim() || 'Al Shaikh Salman',
          summary: 'Structured AL MAQRA program with dedicated teacher guidance.',
          outcomes: ['Live assessment and structured syllabus progression'],
          modulesCount: 12,
        };
    onAddOrUpdateCourse(item);
    setShowAddForm(false);
  };

  const handleCopyReferral = () => {
    navigator.clipboard?.writeText(referralUrl).catch(() => {});
    setCopiedRef(true);
    window.setTimeout(() => setCopiedRef(false), 2200);
  };

  // Full 3-Step Course Enrollment Flow (Payment required before enrolling on paid plans)
  if (enrollTarget) {
    const basePlanFee =
      selectedPlan === 'Free Trial'
        ? 0
        : selectedPlan === 'Individual'
          ? enrollTarget.individualFeeInr ?? 2000
          : enrollTarget.groupFeeInr;

    const isPaidPlan = selectedPlan !== 'Free Trial';
    const ownRefCode = referralCode.trim().toUpperCase();
    // Auto-apply ₹250 credit ONLY when the logged-in user already has an unlocked Referral Reward Credit
    const autoCreditDiscount =
      isPaidPlan && referralCreditsInr >= REFERRAL_DISCOUNT_INR
        ? Math.min(REFERRAL_DISCOUNT_INR, basePlanFee)
        : 0;
    const planFee = Math.max(0, basePlanFee - autoCreditDiscount);
    const trimmedPayId = razorpayIdDraft.trim();
    const isValidPaymentId = /^pay_[A-Za-z0-9]{6,}$/.test(trimmedPayId);
    const isPaymentVerified = !isPaidPlan || paymentCompleted || isValidPaymentId;

    const handleReferralInputChange = (nextVal: string) => {
      setReferralInputDraft(nextVal);
      if (!nextVal.trim()) {
        setAppliedReferralCode(null);
        setReferralErrorMsg(null);
        setReferralStatusMsg(null);
        return;
      }
      const extracted = extractReferralCode(nextVal);
      if (extracted && extracted === ownRefCode) {
        setAppliedReferralCode(null);
        setReferralStatusMsg(null);
        setReferralErrorMsg('You cannot use your own referral code.');
        return;
      }
      setReferralErrorMsg(null);
      if (extracted) {
        setAppliedReferralCode(extracted);
        setReferralStatusMsg(
          `Referrer ${extracted} linked! Complete your ₹${basePlanFee} enrollment so they unlock ₹${REFERRAL_DISCOUNT_INR} off their next fee.`
        );
      } else {
        setAppliedReferralCode(null);
        setReferralStatusMsg(null);
      }
    };

    const handleApplyReferralClick = () => {
      const extracted = extractReferralCode(referralInputDraft);
      if (!extracted) {
        setAppliedReferralCode(null);
        setReferralStatusMsg(null);
        setReferralErrorMsg(
          'Paste a valid AL MAQRA referral link (https://almaqra.academy/invite?ref=MAQRA-...) or code (MAQRA-...).'
        );
        return;
      }
      if (extracted === ownRefCode) {
        setAppliedReferralCode(null);
        setReferralStatusMsg(null);
        setReferralErrorMsg('You cannot use your own referral code.');
        return;
      }
      setReferralErrorMsg(null);
      setAppliedReferralCode(extracted);
      setReferralStatusMsg(
        `Referrer ${extracted} linked! Complete your ₹${basePlanFee} enrollment so they unlock ₹${REFERRAL_DISCOUNT_INR} off their next fee.`
      );
    };

    const handleSelectPlan = (planKey: 'Free Trial' | 'Group' | 'Individual') => {
      if (planKey === selectedPlan) return;
      setSelectedPlan(planKey);
      setPaymentCompleted(false);
      setRazorpayIdDraft('');
      setVerificationBadge('');
      setPaymentError(null);
      setEnrollSavedBanner(false);
    };

    const handleVerifyManualId = async () => {
      setPaymentProcessing(true);
      setPaymentError(null);
      try {
        const verified = await verifyRazorpayPayment({
          razorpay_payment_id: razorpayIdDraft.trim(),
        });
        setRazorpayIdDraft(verified.paymentId);
        setVerificationBadge('Payment ID Verified');
        setPaymentCompleted(true);
      } catch (err) {
        setPaymentError(
          err instanceof Error
            ? err.message
            : 'Enter a valid Razorpay Payment ID starting with pay_.'
        );
      } finally {
        setPaymentProcessing(false);
      }
    };

    const handleCompleteEnrollment = () => {
      if (isPaidPlan && !isPaymentVerified) {
        setPaymentError('Please complete your Razorpay payment first to unlock enrollment.');
        return;
      }
      if (!studentNameDraft.trim()) {
        setPaymentError('Please enter the student full name before enrolling.');
        return;
      }
      if (appliedReferralCode && appliedReferralCode === ownRefCode) {
        setReferralErrorMsg('You cannot use your own referral code.');
        return;
      }
      setPaymentError(null);
      onEnroll(enrollTarget.id, selectedPlan, {
        studentName: studentNameDraft.trim() || userProfile.name,
        studentPhone: studentPhoneDraft.trim() || userProfile.phone,
        preferredTiming: timingDraft.trim(),
        level: studentLevelDraft,
        notes: teacherNotesDraft.trim(),
        razorpayPaymentId: isPaidPlan ? trimmedPayId : '',
        referredByCode: appliedReferralCode || '',
        paymentVerified: isPaidPlan ? isPaymentVerified : false,
        useReferralCredit: autoCreditDiscount > 0,
      });
      setEnrollSavedBanner(true);
      window.setTimeout(() => {
        setEnrollTarget(null);
        setViewMode('registered');
      }, 1100);
    };

    return (
      <div className="space-y-4 md:max-w-2xl md:mx-auto">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={() => setEnrollTarget(null)}
            aria-label="Back to Courses"
            className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer shrink-0"
          >
            <ArrowLeft className="w-4 h-4" />
          </button>
          <div className="min-w-0">
            <h2 className="font-display text-[16px] font-semibold text-[#F5F2E8] truncate">
              {enrollTarget.title}
            </h2>
            <p className="text-[11px] text-[#A9B8AF] truncate">
              {enrollTarget.instructor} • {enrollTarget.schedule}
            </p>
          </div>
        </div>

        {/* Step 1: Choose Learning Plan */}
        <section className="al-card rounded-[24px] p-4 space-y-2.5">
          <h3 className="font-display text-[14px] font-medium text-[#F5F2E8] px-0.5">
            1. Choose Learning Plan
          </h3>

          {(
            [
              { key: 'Free Trial', label: 'Free Trial Class', price: 'Free' },
              { key: 'Group', label: 'Group Classes', price: `₹${enrollTarget.groupFeeInr}/mo` },
              {
                key: 'Individual',
                label: 'Individual Classes',
                price: `₹${enrollTarget.individualFeeInr ?? 2000}/mo`,
              },
            ] as const
          ).map((plan) => {
            const active = selectedPlan === plan.key;
            return (
              <button
                key={plan.key}
                type="button"
                onClick={() => handleSelectPlan(plan.key)}
                className={`w-full h-12 rounded-[16px] px-4 flex items-center justify-between text-[13px] cursor-pointer transition-colors ${
                  active ? 'al-btn-cream' : 'al-btn-outline'
                }`}
              >
                <span className="font-medium">{plan.label}</span>
                <span className="font-mono-num font-semibold">{plan.price}</span>
              </button>
            );
          })}
        </section>

        {/* Step 2: Student & Assessment Details */}
        <section className="al-card rounded-[24px] p-4 space-y-3.5">
          <h3 className="font-display text-[14px] font-medium text-[#F5F2E8] px-0.5">
            2. Student &amp; Assessment Details
          </h3>

          <OutlinedInput
            label="Student Full Name"
            type="text"
            value={studentNameDraft}
            onChange={(e) => setStudentNameDraft(e.target.value)}
          />

          <OutlinedInput
            label="WhatsApp / Phone Number"
            type="tel"
            value={studentPhoneDraft}
            onChange={(e) => setStudentPhoneDraft(e.target.value)}
            className="font-mono-num"
          />

          <OutlinedInput
            label="Preferred Class Timing"
            type="text"
            value={timingDraft}
            onChange={(e) => setTimingDraft(e.target.value)}
          />

          <div className="flex flex-wrap items-center gap-2 pt-0.5">
            {(['Beginner', 'Intermediate', 'Hafiz / Advanced'] as const).map((lvl) => (
              <button
                key={lvl}
                type="button"
                onClick={() => setStudentLevelDraft(lvl)}
                className={`h-9 px-3.5 rounded-full text-xs font-medium cursor-pointer ${
                  studentLevelDraft === lvl ? 'al-btn-cream' : 'al-btn-outline'
                }`}
              >
                {lvl}
              </button>
            ))}
          </div>

          <OutlinedTextarea
            rows={3}
            value={teacherNotesDraft}
            onChange={(e) => setTeacherNotesDraft(e.target.value)}
            placeholder="Goals or Notes for Teacher (Optional)"
          />
        </section>

        {/* Step 3: Pay with Razorpay (Required before Enrollment for Paid Plans) */}
        <section className="al-card rounded-[24px] p-4 space-y-3.5">
          <div className="flex items-center justify-between gap-2">
            <h3 className="font-display text-[14px] font-medium text-[#F5F2E8]">
              {isPaidPlan ? '3. Pay with Razorpay First' : '3. Confirm Free Trial'}
            </h3>
            <span
              className={`rounded-full px-3 py-0.5 text-[10px] font-semibold tracking-wider ${
                isPaidPlan && isPaymentVerified
                  ? 'border border-[#38D36E]/60 bg-[#0A2C1D]/80 text-[#5AE08A]'
                  : 'al-chip'
              }`}
            >
              {!isPaidPlan
                ? 'FREE TRIAL'
                : isPaymentVerified
                  ? 'PAID ✓'
                  : 'PAYMENT REQUIRED'}
            </span>
          </div>

          <p className="text-[11.5px] text-[#B8C6BD] leading-relaxed">
            {!isPaidPlan
              ? 'Book your complimentary teacher assessment session. Our team will share your Google Meet link on WhatsApp.'
              : isPaymentVerified
                ? `Payment of ₹${planFee} verified via Razorpay. You can now tap Complete Enrollment below to confirm your seat.`
                : `Open the official Razorpay Payment Link to pay ₹${planFee}, then enter your Razorpay Payment ID (pay_...) below to unlock enrollment.`}
          </p>

          {/* Viral Referral Box & Unlocked Credit Auto-Redeem */}
          {isPaidPlan && (
            <div className="al-card-inner rounded-[20px] p-3.5 space-y-3">
              <div className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-2 min-w-0">
                  <Gift className="w-4 h-4 text-[#EFE7D0] shrink-0" />
                  <span className="text-xs font-semibold text-[#F5F2E8] truncate">
                    Have a Referral Link?
                  </span>
                </div>
                {appliedReferralCode && (
                  <span className="rounded-full border border-[#38D36E]/60 bg-[#0A2C1D]/85 px-2.5 py-0.5 text-[10px] font-semibold text-[#5AE08A] shrink-0">
                    LINKED ✓
                  </span>
                )}
              </div>

              <div className="flex items-center gap-2">
                <OutlinedInput
                  type="text"
                  value={referralInputDraft}
                  onChange={(e) => handleReferralInputChange(e.target.value)}
                  placeholder="Paste friend's referral link or code (MAQRA-...)"
                  containerClassName="flex-1"
                  className="font-mono-num text-[12px]"
                />
                {appliedReferralCode ? (
                  <button
                    type="button"
                    onClick={() => {
                      setReferralInputDraft('');
                      setAppliedReferralCode(null);
                      setReferralErrorMsg(null);
                      setReferralStatusMsg(null);
                    }}
                    className="al-btn-outline rounded-[14px] px-3 h-12 text-xs font-medium shrink-0 cursor-pointer"
                  >
                    Remove
                  </button>
                ) : (
                  <button
                    type="button"
                    onClick={handleApplyReferralClick}
                    className="al-btn-cream rounded-[14px] px-3.5 h-12 text-xs font-semibold shrink-0 cursor-pointer"
                  >
                    Apply
                  </button>
                )}
              </div>

              {referralErrorMsg && (
                <div className="rounded-[12px] border border-[#F07D7D]/45 bg-[#2A1111]/60 px-3 py-2 text-[11px] text-[#F5B7B1]">
                  {referralErrorMsg}
                </div>
              )}

              {referralStatusMsg && !referralErrorMsg && (
                <div className="text-[11px] text-[#5AE08A] leading-relaxed">
                  {referralStatusMsg}
                </div>
              )}

              {/* Unlocked ₹250 Referral Reward Credit Auto-Application Notice */}
              {autoCreditDiscount > 0 && (
                <div className="rounded-[14px] border border-[#38D36E]/45 bg-[#0A2C1D]/75 px-3 py-2 text-[11px] text-[#5AE08A] flex items-center justify-between gap-2">
                  <span>Unlocked Referral Reward Credit auto-applied (marked Redeemed once paid)</span>
                  <span className="font-mono-num font-semibold shrink-0">-₹{autoCreditDiscount}</span>
                </div>
              )}

              {/* Fee Breakdown */}
              <div className="pt-2 border-t border-[#E2DBC4]/16 space-y-1 text-xs">
                <div className="flex items-center justify-between text-[#A9B8AF]">
                  <span>{selectedPlan} Plan Fee</span>
                  <span className="font-mono-num">₹{basePlanFee}</span>
                </div>
                {autoCreditDiscount > 0 && (
                  <div className="flex items-center justify-between text-[#5AE08A]">
                    <span>Referral Reward Credit (Auto-Applied)</span>
                    <span className="font-mono-num font-semibold">-₹{autoCreditDiscount}</span>
                  </div>
                )}
                <div className="flex items-center justify-between text-[#F5F2E8] font-semibold pt-1">
                  <span>Final Payable Amount</span>
                  <span className="font-display font-mono-num text-base text-[#EFE7D0]">
                    ₹{planFee}
                  </span>
                </div>
              </div>

              {/* User's Own Permanent Referral Link */}
              <div className="pt-2.5 border-t border-[#E2DBC4]/16 space-y-1.5">
                <div className="flex items-center justify-between gap-2">
                  <span className="text-[11px] font-medium text-[#EFE7D0]">
                    Share AL MAQRA &amp; Earn ₹{REFERRAL_DISCOUNT_INR} Discount
                  </span>
                  <span className="al-chip rounded-full px-2 py-0.5 text-[9.5px] shrink-0">
                    ₹{referralCreditsInr} Credit
                  </span>
                </div>
                <p className="text-[10.5px] text-[#A9B8AF] leading-relaxed">
                  Invite a friend! Once your friend completes their ₹1,000 enrollment, you earn ₹250 off your next fee.
                </p>
                <div className="rounded-xl bg-[#041810]/70 border border-[#E2DBC4]/30 px-3 h-9 flex items-center justify-between gap-2">
                  <span className="text-[10.5px] font-mono-num text-[#F5F2E8] truncate">
                    {referralUrl}
                  </span>
                  <button
                    type="button"
                    onClick={handleCopyReferral}
                    aria-label="Copy your referral link"
                    className="text-[#EFE7D0] text-[10.5px] font-medium inline-flex items-center gap-1 shrink-0 cursor-pointer"
                  >
                    {copiedRef ? (
                      <>
                        <Check className="w-3.5 h-3.5 text-[#38D36E]" />
                        <span className="text-[#38D36E]">Copied</span>
                      </>
                    ) : (
                      <>
                        <Copy className="w-3.5 h-3.5" />
                        <span>Copy</span>
                      </>
                    )}
                  </button>
                </div>
              </div>
            </div>
          )}

          {isPaidPlan && !isPaymentVerified && (
            <>
              {resolvedPaymentLink ? (
                <a
                  href={buildRazorpayPaymentUrlWithAmount(resolvedPaymentLink, planFee) || resolvedPaymentLink}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="w-full al-btn-cream rounded-[16px] h-12 text-[13px] font-semibold inline-flex items-center justify-center gap-2"
                >
                  <ExternalLink className="w-4 h-4" />
                  <span>Open Razorpay Payment Link (₹{planFee})</span>
                </a>
              ) : (
                <button
                  type="button"
                  onClick={() =>
                    setPaymentError(
                      'Admin: Add your Razorpay Payment Link (https://rzp.io/... or https://pages.razorpay.com/...) in Admin Dashboard → Settings.'
                    )
                  }
                  className="w-full al-btn-cream rounded-[16px] h-12 text-[13px] font-semibold inline-flex items-center justify-center gap-2 cursor-pointer"
                >
                  <ExternalLink className="w-4 h-4" />
                  <span>Open Razorpay Payment Link (₹{planFee})</span>
                </button>
              )}

              <div className="flex items-center gap-2">
                <OutlinedInput
                  type="text"
                  value={razorpayIdDraft}
                  onChange={(e) => {
                    setRazorpayIdDraft(e.target.value);
                    setPaymentError(null);
                  }}
                  placeholder="Already paid? Enter Payment ID (pay_...)"
                  containerClassName="flex-1"
                  className="font-mono-num"
                />
                <button
                  type="button"
                  disabled={paymentProcessing}
                  onClick={() => void handleVerifyManualId()}
                  className="al-btn-outline rounded-[14px] px-3.5 h-12 text-xs font-medium shrink-0 cursor-pointer"
                >
                  Verify ID
                </button>
              </div>
            </>
          )}

          {isPaidPlan && isPaymentVerified && (
            <div className="rounded-[18px] border border-[#38D36E]/45 bg-[#09271A]/75 p-3.5 flex items-center justify-between gap-3">
              <div className="flex items-center gap-2.5 min-w-0">
                <CheckCircle2 className="w-5 h-5 text-[#5AE08A] shrink-0" />
                <div className="min-w-0">
                  <div className="text-xs font-semibold text-[#F5F2E8]">
                    {verificationBadge || 'Razorpay Payment Verified'} • ₹{planFee}
                  </div>
                  <div className="text-[11px] font-mono-num text-[#A9B8AF] truncate">
                    ID: {trimmedPayId}
                  </div>
                </div>
              </div>
              <button
                type="button"
                onClick={() => {
                  setPaymentCompleted(false);
                  setRazorpayIdDraft('');
                  setVerificationBadge('');
                }}
                className="text-[11px] text-[#EFE7D0] underline shrink-0 cursor-pointer"
              >
                Change
              </button>
            </div>
          )}

          {paymentError && (
            <div className="rounded-[14px] border border-[#F07D7D]/45 bg-[#2A1111]/60 px-3.5 py-2 text-[11.5px] text-[#F5B7B1]">
              {paymentError}
            </div>
          )}

          {/* Step 4 / Final Enrollment CTA (Locked until paid on paid plans) */}
          <div className="pt-1 border-t border-[#E2DBC4]/16 space-y-2">
            <button
              type="button"
              disabled={!isPaymentVerified || enrollSavedBanner}
              onClick={handleCompleteEnrollment}
              className={`w-full rounded-[16px] h-12 text-[13px] font-semibold inline-flex items-center justify-center gap-2 transition-all ${
                isPaymentVerified
                  ? 'al-btn-cream cursor-pointer'
                  : 'al-btn-outline opacity-55 cursor-not-allowed'
              }`}
            >
              {enrollSavedBanner ? (
                <>
                  <CheckCircle2 className="w-4 h-4" />
                  <span>Enrolled Successfully &amp; Synced ✓</span>
                </>
              ) : !isPaymentVerified ? (
                <>
                  <Lock className="w-4 h-4" />
                  <span>Complete Payment First to Enroll</span>
                </>
              ) : !isPaidPlan ? (
                <span>Confirm Free Trial Enrollment</span>
              ) : (
                <>
                  <CheckCircle2 className="w-4 h-4" />
                  <span>Complete Enrollment ✓</span>
                </>
              )}
            </button>

            {isPaidPlan && !isPaymentVerified && (
              <p className="text-[10.5px] text-center text-[#A9B8AF]">
                Enrollment unlocks automatically right after your ₹{planFee} Razorpay payment succeeds.
              </p>
            )}
          </div>
        </section>

      </div>
    );
  }

  return (
    <div className="space-y-4 md:space-y-5">
      {/* Top Toolbar: Registered Courses (N) | Browse Courses (N) */}
      <div className="space-y-3.5 md:space-y-4 lg:space-y-0 lg:flex lg:items-center lg:justify-between lg:gap-4">
        <div className="grid grid-cols-2 gap-2.5 lg:w-[380px] lg:shrink-0">
          <button
            type="button"
            onClick={() => setViewMode('registered')}
            className={`min-h-[42px] rounded-full text-xs font-medium cursor-pointer ${
              viewMode === 'registered' ? 'al-btn-cream' : 'al-btn-outline'
            }`}
          >
            Registered Courses ({enrollments.length})
          </button>
          <button
            type="button"
            onClick={() => setViewMode('browse')}
            className={`min-h-[42px] rounded-full text-xs font-medium cursor-pointer ${
              viewMode === 'browse' ? 'al-btn-cream' : 'al-btn-outline'
            }`}
          >
            Browse Courses ({courses.length})
          </button>
        </div>

        {viewMode === 'browse' && (
          <div className="space-y-3.5 md:space-y-0 md:flex md:items-center md:gap-3 lg:flex-1 lg:justify-end">
            <div className="al-pill-row rounded-full px-2 h-[46px] flex items-center gap-2.5 md:flex-1 lg:max-w-[300px]">
              <span className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                <Search className="w-4 h-4" />
              </span>
              <input
                type="text"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search..."
                className="w-full bg-transparent text-[13px] text-[#F5F2E8] placeholder:text-[#9CB0A4] focus:outline-none"
              />
            </div>

            <div className="flex items-center gap-2 shrink-0">
              {(['All', 'Online', 'Offline'] as const).map((mode) => (
                <button
                  key={mode}
                  type="button"
                  onClick={() => setDeliveryFilter(mode)}
                  className={`min-h-[34px] px-4 rounded-full text-xs font-medium cursor-pointer ${
                    deliveryFilter === mode ? 'al-btn-cream' : 'al-btn-outline'
                  }`}
                >
                  {mode}
                </button>
              ))}
            </div>
          </div>
        )}
      </div>

      {/* Registered Courses Empty State Card (matches Screenshot 1) */}
      {viewMode === 'registered' && enrollments.length === 0 ? (
        <section className="al-card rounded-[28px] px-6 py-12 md:py-16 text-center space-y-4 md:max-w-xl md:mx-auto">
          <div className="w-16 h-16 mx-auto rounded-full al-icon-circle border border-[#EFE7D0]/55 flex items-center justify-center text-[#EFE7D0]">
            <GraduationCap className="w-7 h-7" />
          </div>
          <div className="space-y-2 max-w-[300px] mx-auto">
            <h2 className="font-display text-[17px] font-medium text-[#F5F2E8]">
              Registered Courses
            </h2>
            <p className="text-xs text-[#C8D4CC] leading-relaxed">
              You haven&apos;t enrolled in any AL MAQRA course yet. Explore our {courses.length}{' '}
              structured Qur&apos;an programs and book your Free Trial Class.
            </p>
          </div>
          <div className="pt-1">
            <button
              type="button"
              onClick={() => setViewMode('browse')}
              className="al-btn-cream rounded-full px-8 h-12 text-[13px] font-semibold cursor-pointer"
            >
              Browse Courses
            </button>
          </div>
        </section>
      ) : (
        <>
          {viewMode === 'browse' && (
            <>
              <div className="al-card rounded-[24px] p-3.5 md:p-4 flex items-center gap-3">
        <span className="w-9 h-9 md:w-10 md:h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
          <Info className="w-[18px] h-[18px]" />
        </span>
        <div>
          <h2 className="font-display text-[13.5px] md:text-[14px] font-medium text-[#F5F2E8]">
            Teacher Assessment &amp; Course Allocation
          </h2>
          <p className="text-[11px] text-[#B8C6BD] mt-0.5 leading-relaxed">
            Every student attends a brief teacher assessment before final course allocation so you
            begin at the exact right level.
          </p>
        </div>
      </div>

      {/* Fee Structure */}
      <section className="space-y-3">
        <h2 className="font-display text-[14.5px] font-medium text-[#F5F2E8] px-0.5">
          Fee Structure (Razorpay / WhatsApp)
        </h2>

        <div className="space-y-3 lg:space-y-0 lg:grid lg:grid-cols-3 lg:gap-4">
          <div className="al-card rounded-[22px] p-3.5 lg:p-4 flex items-center lg:flex-col lg:items-start justify-between gap-2.5">
            <div className="flex items-center lg:flex-col lg:items-start gap-3 lg:gap-2 min-w-0">
              <span className="w-9 h-9 md:w-10 md:h-10 rounded-full lg:rounded-2xl al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                <Sparkles className="w-4 h-4" />
              </span>
              <div className="min-w-0">
                <div className="font-display text-[13.5px] font-medium text-[#F5F2E8]">
                  Free Trial Class
                </div>
                <div className="text-[11px] text-[#A9B8AF] mt-0.5">
                  Includes teacher level assessment &amp; course guidance
                </div>
              </div>
            </div>
            <button
              type="button"
              onClick={() => {
                setTrialBooked(true);
                if (courses[0]) openEnrollmentFlow(courses[0], 'Free Trial');
              }}
              className="al-btn-cream rounded-full px-3.5 py-1 text-[11px] shrink-0 cursor-pointer"
            >
              {trialBooked ? 'BOOKED ✓' : 'FREE'}
            </button>
          </div>

          <div className="grid grid-cols-2 gap-3 lg:col-span-2 lg:gap-4">
            <div className="al-card rounded-[22px] p-3.5 md:p-4 space-y-1.5">
              <span className="w-9 h-9 rounded-2xl al-icon-circle flex items-center justify-center text-[#EFE7D0]">
                <Users className="w-4 h-4" />
              </span>
              <div className="font-display text-[13px] font-medium text-[#F5F2E8]">Group Classes</div>
              <div className="font-display font-mono-num text-lg md:text-xl font-semibold text-[#F5F2E8]">
                ₹1,000<span className="text-[11px] font-normal text-[#A9B8AF]">/month</span>
              </div>
              <p className="text-[11px] text-[#A9B8AF]">Small interactive Halaqah batch</p>
            </div>

            <div className="al-card rounded-[22px] p-3.5 md:p-4 space-y-1.5">
              <span className="w-9 h-9 rounded-2xl al-icon-circle flex items-center justify-center text-[#EFE7D0]">
                <User className="w-4 h-4" />
              </span>
              <div className="font-display text-[13px] font-medium text-[#F5F2E8]">
                Individual Classes
              </div>
              <div className="font-display font-mono-num text-lg md:text-xl font-semibold text-[#F5F2E8]">
                ₹2,000<span className="text-[11px] font-normal text-[#A9B8AF]">/month</span>
              </div>
              <p className="text-[11px] text-[#A9B8AF]">Dedicated 1-on-1 personal teacher</p>
            </div>
          </div>
            </div>
          </section>
            </>
          )}

      {/* Available / Registered Courses Header */}
      <div className="flex items-center justify-between gap-2 pt-1">
        <div className="flex items-center gap-1.5">
          <h2 className="font-display text-[14.5px] font-medium text-[#F5F2E8]">
            {viewMode === 'registered'
              ? `My Registered Courses (${visibleCourses.length})`
              : `Available Courses (${visibleCourses.length})`}
          </h2>
          <span className="w-6 h-6 rounded-full al-icon-circle flex items-center justify-center text-[#A9B8AF]">
            <HelpCircle className="w-3 h-3" />
          </span>
        </div>

        <button
          type="button"
          onClick={() => openCourseForm()}
          className="al-btn-outline rounded-2xl px-3.5 h-9 text-xs font-medium flex items-center gap-1 cursor-pointer"
        >
          <Plus className="w-3.5 h-3.5" />
          <span>Add Course</span>
        </button>
      </div>

      {/* Course Grid */}
      <div className="space-y-3 md:space-y-0 md:grid md:grid-cols-2 lg:grid-cols-3 md:gap-4">
        {visibleCourses.length === 0 ? (
          <div className="al-card rounded-[24px] p-6 text-center text-xs text-[#A9B8AF] md:col-span-2 lg:col-span-3">
            {viewMode === 'registered'
              ? 'No registered courses yet. Tap Enroll Now on any course.'
              : 'No courses matched your filter.'}
          </div>
        ) : (
          visibleCourses.map((course) => {
            const enrolled = enrollments.find((e) => e.courseId === course.id);
            return (
              <article
                key={course.id}
                className="al-card rounded-[24px] p-3.5 md:p-4 space-y-2.5 flex flex-col justify-between"
              >
                <div className="flex items-start justify-between gap-2">
                  <h3 className="font-display text-[14px] md:text-[15px] font-medium text-[#F5F2E8] tracking-wide">
                    {course.title}
                  </h3>
                  <div className="flex items-center gap-1.5 shrink-0">
                    <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-medium">
                      {course.level}
                    </span>
                    <button
                      type="button"
                      aria-label={`Edit ${course.title}`}
                      onClick={() => openCourseForm(course)}
                      className="p-1 text-[#EFE7D0] cursor-pointer"
                    >
                      <Pencil className="w-3.5 h-3.5" />
                    </button>
                    <button
                      type="button"
                      aria-label={`Delete ${course.title}`}
                      onClick={() => onDeleteCourse(course.id)}
                      className="p-1 text-[#F07D7D] cursor-pointer"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  </div>
                </div>

                <p className="text-xs text-[#B8C6BD]">{course.summary}</p>

                <div className="flex flex-wrap items-center gap-3 text-[11px] text-[#C8D4CC]">
                  <span className="inline-flex items-center gap-1">
                    <User className="w-3.5 h-3.5 text-[#A9B8AF]" />
                    <span>{course.instructor}</span>
                  </span>
                  <span className="inline-flex items-center gap-1">
                    <Clock className="w-3.5 h-3.5 text-[#A9B8AF]" />
                    <span>{course.schedule}</span>
                  </span>
                </div>

                <div className="pt-1 flex items-center justify-between gap-2">
                  <div className="text-xs font-medium text-[#F5F2E8]">
                    Group ₹{course.groupFeeInr}/mo
                    {course.individualFeeInr ? ` • 1-on-1 ₹${course.individualFeeInr}/mo` : ''}
                  </div>

                  <button
                    type="button"
                    onClick={() => openEnrollmentFlow(course)}
                    className="al-btn-cream rounded-full px-4 h-9 text-xs shrink-0 cursor-pointer"
                  >
                    {enrolled ? 'Enrolled ✓' : 'Enroll Now'}
                  </button>
                </div>
              </article>
            );
          })
        )}
      </div>

      {/* Share Referral Card */}
      <section className="al-card rounded-[24px] p-4 md:p-5 space-y-3">
        <div className="space-y-3 lg:flex lg:items-center lg:justify-between lg:gap-6 lg:space-y-0">
          <div className="space-y-1.5 lg:max-w-md">
            <div className="flex items-center justify-between lg:justify-start gap-2">
              <div className="flex items-center gap-2 min-w-0">
                <Gift className="w-4 h-4 text-[#EFE7D0] shrink-0" />
                <h3 className="font-display text-sm font-medium text-[#F5F2E8] truncate">
                  Share AL MAQRA &amp; Earn ₹250 Discount
                </h3>
              </div>
              <span
                className={`rounded-full px-2.5 py-0.5 text-[10px] font-semibold shrink-0 ${
                  referralCreditsInr >= 250
                    ? 'border border-[#38D36E]/60 bg-[#0A2C1D]/85 text-[#5AE08A]'
                    : 'al-chip'
                }`}
              >
                {referralCreditsInr >= 250 ? `₹${referralCreditsInr} Unlocked` : '₹0 Credit'}
              </span>
            </div>

            <p className="text-[11px] text-[#A9B8AF] leading-relaxed">
              Invite a friend! Once your friend completes their ₹1,000 enrollment, you earn ₹250 off your next fee.
            </p>
          </div>

          <div className="space-y-3 lg:space-y-0 lg:flex lg:items-center lg:gap-3 lg:flex-1 lg:max-w-lg">
            <div className="al-card-inner rounded-2xl px-3.5 h-11 flex items-center justify-between gap-2 lg:flex-1">
              <span className="text-[11px] font-mono-num text-[#F5F2E8] truncate">{referralUrl}</span>
              <button
                type="button"
                onClick={handleCopyReferral}
                aria-label="Copy referral link"
                className="text-[#EFE7D0] p-1 cursor-pointer shrink-0"
              >
                {copiedRef ? <Check className="w-4 h-4 text-[#38D36E]" /> : <Copy className="w-4 h-4" />}
              </button>
            </div>

            <button
              type="button"
              onClick={handleCopyReferral}
              className="w-full lg:w-auto lg:px-5 al-btn-cream rounded-2xl h-11 text-xs flex items-center justify-center gap-2 cursor-pointer shrink-0"
            >
              <Share2 className="w-4 h-4" />
              <span>{copiedRef ? 'Referral Link Copied!' : 'Share Referral Link'}</span>
            </button>
          </div>
        </div>

        {(() => {
          const ownRewards = referralRewards.filter(
            (r) => r.referrerCode.toUpperCase() === referralCode.trim().toUpperCase()
          );
          if (ownRewards.length === 0) return null;
          return (
            <div className="pt-2.5 border-t border-[#E2DBC4]/16 space-y-1.5">
              <div className="text-[10.5px] font-medium text-[#D9C293]">
                Your Referral Reward Credits ({ownRewards.length})
              </div>
              {ownRewards.slice(0, 4).map((rw) => (
                <div
                  key={rw.id}
                  className="al-card-inner rounded-[14px] px-3 py-2 flex items-center justify-between gap-2 text-[11px]"
                >
                  <span className="text-[#DCE5DF] truncate">
                    {rw.referredStudentName} • {rw.courseTitle}
                  </span>
                  <span
                    className={`rounded-full px-2.5 py-0.5 text-[9.5px] font-semibold shrink-0 ${
                      rw.status === 'unlocked'
                        ? 'border border-[#38D36E]/60 bg-[#0A2C1D]/85 text-[#5AE08A]'
                        : 'al-chip text-[#A9B8AF]'
                    }`}
                  >
                    {rw.status === 'unlocked' ? `₹${rw.amountInr} UNLOCKED` : 'REDEEMED'}
                  </span>
                </div>
              ))}
            </div>
          );
        })()}
      </section>
        </>
      )}

      {showAddForm && (
        <div
          className="fixed inset-0 z-50 bg-[#010A06]/78 backdrop-blur-sm flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
        >
          <form
            onSubmit={handleSubmitCourse}
            className="al-card rounded-[26px] p-5 w-full max-w-[368px] space-y-3.5"
          >
            <div className="flex items-center justify-between">
              <h3 className="font-display text-base font-semibold text-[#F5F2E8]">
                {editingCourse ? 'Edit Course' : 'Add New Course'}
              </h3>
              <button
                type="button"
                onClick={() => setShowAddForm(false)}
                className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="space-y-3">
              <OutlinedInput
                label="Course Title"
                type="text"
                required
                value={titleDraft}
                onChange={(e) => setTitleDraft(e.target.value)}
              />
              <OutlinedInput
                label="Instructor"
                type="text"
                value={instructorDraft}
                onChange={(e) => setInstructorDraft(e.target.value)}
              />
              <div className="grid grid-cols-2 gap-2.5">
                <OutlinedInput
                  label="Level"
                  type="text"
                  value={levelDraft}
                  onChange={(e) => setLevelDraft(e.target.value)}
                />
                <OutlinedInput
                  label="Schedule"
                  type="text"
                  value={scheduleDraft}
                  onChange={(e) => setScheduleDraft(e.target.value)}
                />
              </div>
              <div className="grid grid-cols-2 gap-2.5">
                <OutlinedInput
                  label="Group Fee (₹)"
                  type="number"
                  value={groupFeeDraft}
                  onChange={(e) => setGroupFeeDraft(e.target.value)}
                  className="font-mono-num"
                />
                <OutlinedInput
                  label="1-on-1 Fee (₹)"
                  type="number"
                  value={indivFeeDraft}
                  onChange={(e) => setIndivFeeDraft(e.target.value)}
                  className="font-mono-num"
                />
              </div>
            </div>

            <button
              type="submit"
              className="w-full al-btn-cream rounded-full h-11 text-xs cursor-pointer"
            >
              {editingCourse ? 'Save Course' : 'Create Course'}
            </button>
          </form>
        </div>
      )}
    </div>
  );
}
