import React, { useCallback, useEffect, useRef, useState } from 'react';
import { AlarmClock, Bell, LogIn, X } from 'lucide-react';
import {
  DesktopLeftSidebar,
  DockedBottomNav,
  MobileSlideDrawer,
  NavTabId,
  PAGE_TITLES,
  TopAppBar,
} from './components/NavigationChrome';
import {
  OneTimePushNotificationPopup,
  QuickActionTipsStepper,
  WhatsAppCommunityPopup,
} from './components/PostLoginPopups';
import { PWAInstallButton } from './components/PWAInstallButton';
import { OfflineIndicator } from './components/OfflineIndicator';
import { useAlMaqraState } from './hooks/useAlMaqraState';
import { HomeView } from './views/HomeView';
import { GroupsView } from './views/GroupsView';
import { CoursesView } from './views/CoursesView';
import { ProfileView } from './views/ProfileView';
import { AboutAlMaqraView } from './views/AboutAlMaqraView';
import { OnboardingWelcomeView } from './views/OnboardingWelcomeView';
import { DonationsView, FeedbackView, StudyPlansView } from './views/AcademyExtrasView';
import { RoleDashboardsView } from './views/RoleDashboardsView';
import { QuranReaderView } from './views/QuranReaderView';
import { ProgressView } from './views/ProgressView';
import { TajweedMentorView } from './views/TajweedMentorView';
import { LiveClassesView } from './views/LiveClassesView';

const MAIN_SWIPE_TABS: NavTabId[] = ['home', 'classes', 'courses', 'profile'];
const POST_LOGIN_ONBOARDING_DONE_PREFIX = 'al_maqra_post_login_onboarding_done_v1_';
const QUICK_TIPS_DONE_PREFIX = 'al_maqra_quick_tips_done_v1_';
const PUSH_PROMPT_DONE_PREFIX = 'al_maqra_push_prompted_v1_';

function hasHorizontalScrollableAncestor(target: EventTarget | null): boolean {
  let el = target instanceof HTMLElement ? target : null;
  while (el && el !== document.body) {
    const tag = el.tagName;
    if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') {
      return true;
    }
    const style = window.getComputedStyle(el);
    const overflowX = style.overflowX;
    if ((overflowX === 'auto' || overflowX === 'scroll') && el.scrollWidth > el.clientWidth + 6) {
      return true;
    }
    el = el.parentElement;
  }
  return false;
}

export function App() {
  const {
    state,
    authReady,
    firebaseUser,
    isSignedIn,
    isAdminOrCoAdminUser,
    isTeacherOrAboveUser,
    workspaceToken,
    workspaceEmail,
    authBusy,
    authError,
    notifications,
    signInWithGoogle,
    connectWorkspaceHost,
    signOut,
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
  } = useAlMaqraState();

  const [showSplash, setShowSplash] = useState(true);
  const [activeTab, setActiveTab] = useState<NavTabId>('home');
  const [slideDirection, setSlideDirection] = useState<'right' | 'left' | 'fade'>('fade');
  const [slideNonce, setSlideNonce] = useState(0);
  const [dragOffsetX, setDragOffsetX] = useState(0);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [showNotifications, setShowNotifications] = useState(false);
  const [showWhatsAppPopup, setShowWhatsAppPopup] = useState(false);
  const [showWhatsAppConnect, setShowWhatsAppConnect] = useState(false);
  const [showQuickTips, setShowQuickTips] = useState(false);
  const [showOneTimePushPopup, setShowOneTimePushPopup] = useState(false);
  const [ringingAlarmLabel, setRingingAlarmLabel] = useState<string | null>(null);

  const touchStartRef = useRef<{ x: number; y: number; ignore: boolean } | null>(null);
  const prevUidRef = useRef<string | null>(null);
  const lastAlarmKeyRef = useRef<string>('');

  useEffect(() => {
    const timer = window.setTimeout(() => setShowSplash(false), 1250);
    return () => window.clearTimeout(timer);
  }, []);

  // Daily Reminder Alarm watcher (checks every 20s and rings chime + banner at scheduled alarm minute)
  useEffect(() => {
    if (!state.profile.dailyReminderEnabled) return;
    const DAY_NAMES = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
    const checkAlarm = () => {
      const now = new Date();
      const dayName = DAY_NAMES[now.getDay()];
      const activeDays = state.profile.reminderDays ?? DAY_NAMES;
      if (!activeDays.includes(dayName)) return;
      const hhmm = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
      const alarmKey = `${now.toDateString()}_${hhmm}`;
      if (hhmm === state.profile.reminderTime && lastAlarmKeyRef.current !== alarmKey) {
        lastAlarmKeyRef.current = alarmKey;
        setRingingAlarmLabel(state.profile.reminderLabel || 'Daily Qur’an Wird');
      }
    };
    checkAlarm();
    const id = window.setInterval(checkAlarm, 20000);
    return () => window.clearInterval(id);
  }, [
    state.profile.dailyReminderEnabled,
    state.profile.reminderTime,
    state.profile.reminderDays,
    state.profile.reminderLabel,
  ]);

  // Show Official WhatsApp Group & Channel popup + Quick Action Tips + Push Notifications strictly ONE TIME per account after login
  useEffect(() => {
    if (!authReady || showSplash) return;
    const currentUid = firebaseUser?.uid ?? null;
    if (!currentUid) {
      prevUidRef.current = null;
      return;
    }

    if (prevUidRef.current !== currentUid) {
      prevUidRef.current = currentUid;
      const onboardingKey = `${POST_LOGIN_ONBOARDING_DONE_PREFIX}${currentUid}`;
      try {
        if (!window.localStorage.getItem(onboardingKey)) {
          window.localStorage.setItem(onboardingKey, '1');
          setShowWhatsAppPopup(true);
        }
      } catch {
        // ignore storage errors
      }
    }
  }, [authReady, firebaseUser?.uid, showSplash]);

  const maybeShowQuickTipsOnceAfterWhatsApp = () => {
    const uidKey = firebaseUser?.uid || state.profile.email || 'default';
    const storageKey = `${QUICK_TIPS_DONE_PREFIX}${uidKey}`;
    try {
      if (!window.localStorage.getItem(storageKey)) {
        window.localStorage.setItem(storageKey, '1');
        setShowQuickTips(true);
        return;
      }
    } catch {
      // ignore storage errors
    }
    maybePromptPushOnceAfterLogin();
  };

  const maybePromptPushOnceAfterLogin = () => {
    const uidKey = firebaseUser?.uid || state.profile.email || 'default';
    const storageKey = `${PUSH_PROMPT_DONE_PREFIX}${uidKey}`;
    try {
      if (!window.localStorage.getItem(storageKey)) {
        window.localStorage.setItem(storageKey, '1');
        setShowOneTimePushPopup(true);
      }
    } catch {
      // ignore storage errors
    }
  };

  const handleSignInWithFlow = async () => {
    await signInWithGoogle();
  };

  const navigateToTab = useCallback(
    (nextTab: NavTabId, forcedDirection?: 'right' | 'left' | 'fade') => {
      if (nextTab === activeTab) return;
      if (forcedDirection) {
        setSlideDirection(forcedDirection);
      } else {
        const curIdx = MAIN_SWIPE_TABS.indexOf(activeTab);
        const nextIdx = MAIN_SWIPE_TABS.indexOf(nextTab);
        if (curIdx !== -1 && nextIdx !== -1) {
          setSlideDirection(nextIdx > curIdx ? 'right' : 'left');
        } else {
          setSlideDirection('fade');
        }
      }
      setSlideNonce((n) => n + 1);
      setActiveTab(nextTab);
      window.scrollTo({ top: 0, behavior: 'smooth' });
    },
    [activeTab]
  );

  const handleOpenSurah = (surahNumber: number) => {
    setLastReadSurah(surahNumber);
    navigateToTab('quran', 'right');
  };

  const handleTouchStart = (e: React.TouchEvent<HTMLElement>) => {
    if (e.touches.length !== 1) return;
    const t = e.touches[0];
    touchStartRef.current = {
      x: t.clientX,
      y: t.clientY,
      ignore: hasHorizontalScrollableAncestor(e.target),
    };
    setDragOffsetX(0);
  };

  const handleTouchMove = (e: React.TouchEvent<HTMLElement>) => {
    const start = touchStartRef.current;
    if (!start || start.ignore || e.touches.length !== 1) return;
    const t = e.touches[0];
    const dx = t.clientX - start.x;
    const dy = t.clientY - start.y;

    // Only apply horizontal WhatsApp-style drag when clearly swiping sideways
    if (Math.abs(dx) > 14 && Math.abs(dx) > Math.abs(dy) * 1.25) {
      const clamped = Math.max(-52, Math.min(52, dx * 0.32));
      setDragOffsetX(clamped);
    }
  };

  const handleTouchEnd = (e: React.TouchEvent<HTMLElement>) => {
    const start = touchStartRef.current;
    touchStartRef.current = null;
    setDragOffsetX(0);

    if (!start || start.ignore || e.changedTouches.length !== 1) return;
    const t = e.changedTouches[0];
    const dx = t.clientX - start.x;
    const dy = t.clientY - start.y;

    if (Math.abs(dx) < 56 || Math.abs(dx) < Math.abs(dy) * 1.35) return;

    const mainIdx = MAIN_SWIPE_TABS.indexOf(activeTab);
    if (mainIdx !== -1) {
      if (dx < 0 && mainIdx < MAIN_SWIPE_TABS.length - 1) {
        // Swiped left -> go to next page (slides in from right)
        navigateToTab(MAIN_SWIPE_TABS[mainIdx + 1], 'right');
      } else if (dx > 0 && mainIdx > 0) {
        // Swiped right -> go to previous page (slides in from left)
        navigateToTab(MAIN_SWIPE_TABS[mainIdx - 1], 'left');
      }
      return;
    }

    // On secondary screens, swiping right slides cleanly back to Home/Profile
    if (dx > 0) {
      const backTarget: NavTabId =
        activeTab === 'donations' || activeTab === 'about' || activeTab === 'feedback'
          ? 'profile'
          : 'home';
      navigateToTab(backTarget, 'left');
    }
  };

  const isRoleDashboard =
    activeTab === 'dashboard-admin' ||
    activeTab === 'dashboard-hod' ||
    activeTab === 'dashboard-teacher' ||
    activeTab === 'dashboard-student';

  // Direct Animated Logo Splash Screen (no static white launch screen)
  if (showSplash) {
    return (
      <div
        onClick={() => setShowSplash(false)}
        className="relative min-h-screen bg-[#02110C] text-[#F5F2E8] flex items-center justify-center cursor-pointer select-none overflow-hidden"
      >
        <div className="silk-canvas" aria-hidden="true" />
        <div className="relative z-10 flex flex-col items-center text-center px-6">
          <div className="relative flex items-center justify-center">
            <div
              className="absolute w-[174px] h-[174px] rounded-full border border-[#EFE7D0]/30 splash-halo-animate"
              aria-hidden="true"
            />
            <div className="w-[144px] h-[144px] rounded-full border border-[#E2DBC4]/50 flex items-center justify-center p-3 splash-emblem-animate">
              <div className="w-full h-full rounded-full bg-[#EFE7D0] p-1.5 shadow-[0_14px_46px_rgba(0,0,0,0.62)] flex items-center justify-center overflow-hidden">
                <img
                  src="/assets/al_maqra_logo.png"
                  alt="AL MAQRA"
                  className="w-full h-full object-cover rounded-full"
                />
              </div>
            </div>
          </div>
          <div className="splash-text-animate flex flex-col items-center">
            <div className="mt-6 font-arabic text-[32px] leading-none text-[#EFE7D0]" dir="rtl">
              المَقرأ
            </div>
            <div className="mt-2.5 font-display text-[17px] tracking-[0.26em] font-medium text-[#F5F2E8]">
              AL MAQRA
            </div>
            <p className="mt-1.5 text-xs text-[#C8D4CC] tracking-wide">Learn. Recite. Reflect.</p>
          </div>
        </div>
      </div>
    );
  }

  if (activeTab === 'onboarding') {
    return (
      <div className="relative min-h-screen text-[#F5F2E8]">
        <div className="silk-canvas" aria-hidden="true" />
        <div className="relative z-10 w-full max-w-[390px] md:max-w-2xl mx-auto min-h-screen sm:border-x sm:border-[#E2DBC4]/20 md:border-x-0 shadow-[0_0_80px_rgba(0,0,0,0.72)] md:shadow-none">
          <OnboardingWelcomeView
            authBusy={authBusy}
            authError={authError}
            onGoogleSignIn={async () => {
              await handleSignInWithFlow();
              navigateToTab('home', 'fade');
            }}
            onContinue={() => navigateToTab('home', 'fade')}
          />
        </div>
      </div>
    );
  }

  const pageAnimClass =
    slideDirection === 'right'
      ? 'page-slide-from-right'
      : slideDirection === 'left'
        ? 'page-slide-from-left'
        : 'page-slide-fade';

  return (
    <div className="relative min-h-screen text-[#F5F2E8]">
      {/* Flowing Dark Emerald & Champagne-Gold Silk Background */}
      <div className="silk-canvas" aria-hidden="true" />

      {/*
        Responsive Viewport Shell:
        - Mobile (<768px): Compact small phone layout (max-w-[390px]) matching screenshots
        - Tablet (768px–1023px): Expanded max-w-3xl container with sleek top bar
        - Desktop (1024px+): Full max-w-7xl dashboard with dedicated glassmorphic Left Sidebar
      */}
      <div className="relative z-10 w-full max-w-[390px] md:max-w-3xl lg:max-w-7xl mx-auto min-h-screen flex flex-col lg:flex-row lg:items-start lg:gap-6 lg:px-6 lg:py-6 sm:border-x sm:border-[#E2DBC4]/20 md:border-x-0 shadow-[0_0_80px_rgba(0,0,0,0.72)] md:shadow-none">
        {/* Desktop Glassmorphic Left Sidebar (lg+) */}
        <DesktopLeftSidebar
          activeTab={activeTab}
          onSelectTab={(tab) => navigateToTab(tab)}
          userName={state.profile.name}
          userEmail={state.profile.email}
          userPhotoUrl={state.profile.photoUrl}
          isSignedIn={isSignedIn}
          authBusy={authBusy}
          misharyAudioEnabled={state.academyConfig.misharyAudioEnabled}
          onOpenNotifications={() => setShowNotifications(true)}
          onOpenQuickTips={() => setShowQuickTips(true)}
          onOpenWhatsAppConnect={() => setShowWhatsAppConnect(true)}
          onSignIn={() => void handleSignInWithFlow()}
          onSignOut={() => void signOut()}
        />

        {/* Right / Main Column */}
        <div className="flex-1 min-w-0 flex flex-col min-h-screen lg:min-h-0">
          {/* Mobile + Tablet Top Bar (hidden on lg+, and hidden on mobile inside full-header Role Dashboards) */}
          <div className={isRoleDashboard ? 'hidden md:block lg:hidden' : 'lg:hidden'}>
            <TopAppBar
              activeTab={activeTab}
              onSelectTab={(tab) => navigateToTab(tab)}
              notificationCount={notifications.length}
              isSignedIn={isSignedIn}
              authBusy={authBusy}
              onToggleDrawer={setDrawerOpen}
              onOpenNotifications={() => setShowNotifications(true)}
              onSignIn={() => void handleSignInWithFlow()}
            />
          </div>

          {/* Desktop Workspace Header Bar (lg+ only) */}
          <header className="hidden lg:flex items-center justify-between gap-4 al-card rounded-[24px] px-6 h-[68px] mb-6">
            <div>
              <h1 className="font-display text-lg font-semibold text-[#F5F2E8]">
                {PAGE_TITLES[activeTab]}
              </h1>
              <p className="text-xs text-[#A9B8AF]">
                AL MAQRA Online Qur’an &amp; Tajweed Academy
              </p>
            </div>

            <div className="flex items-center gap-2.5">
              <PWAInstallButton variant="pill" />
              {!isSignedIn ? (
                <button
                  type="button"
                  disabled={authBusy}
                  onClick={() => void handleSignInWithFlow()}
                  className="al-btn-cream rounded-full h-10 px-4 text-xs inline-flex items-center gap-2 cursor-pointer"
                >
                  <LogIn className="w-3.5 h-3.5" />
                  <span>{authBusy ? 'Signing in...' : 'Sign in with Google'}</span>
                </button>
              ) : (
                <button
                  type="button"
                  onClick={() => navigateToTab('profile')}
                  className="al-pill-row rounded-full pl-1.5 pr-3.5 h-10 inline-flex items-center gap-2.5 cursor-pointer"
                >
                  <img
                    src={state.profile.photoUrl || '/assets/al_maqra_logo.png'}
                    alt={state.profile.name}
                    className="w-7 h-7 rounded-full object-cover border border-[#EFE7D0]/70"
                    referrerPolicy="no-referrer"
                  />
                  <span className="text-xs font-medium text-[#F5F2E8]">
                    {state.profile.firstName}
                  </span>
                </button>
              )}

              <button
                type="button"
                onClick={() => setShowNotifications(true)}
                aria-label="Notifications"
                className="relative w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer hover:border-[#EFE7D0]/80"
              >
                <Bell className="w-[18px] h-[18px]" />
                {notifications.length > 0 && (
                  <span className="absolute -top-0.5 -right-0.5 w-4 h-4 rounded-full bg-[#38D36E] text-[#03120C] text-[10px] font-bold flex items-center justify-center">
                    {notifications.length}
                  </span>
                )}
              </button>
            </div>
          </header>

          {authError && (
            <div className="mx-3.5 md:mx-6 lg:mx-0 mt-3 lg:mt-0 lg:mb-4 al-card-inner rounded-2xl px-4 py-2.5 text-xs text-[#F5B7B1] border-[#E57373]/40">
              {authError}
            </div>
          )}

          {/* Main Content Area with WhatsApp-style Left & Right Swipe + Slide Animation */}
          <main
            onTouchStart={handleTouchStart}
            onTouchMove={handleTouchMove}
            onTouchEnd={handleTouchEnd}
            onTouchCancel={() => {
              touchStartRef.current = null;
              setDragOffsetX(0);
            }}
            className={`flex-1 px-3.5 md:px-6 lg:px-0 overflow-x-clip ${
              isRoleDashboard ? 'pt-0 pb-10 md:pt-6 lg:pt-0' : 'pt-3.5 pb-20 md:pt-6 md:pb-12 lg:pt-0 lg:pb-10'
            }`}
          >
            <div
              key={`${activeTab}-${slideNonce}`}
              className={pageAnimClass}
              style={
                dragOffsetX !== 0
                  ? {
                      transform: `translate3d(${dragOffsetX}px, 0, 0)`,
                      transition: 'none',
                    }
                  : undefined
              }
            >
            {activeTab === 'home' && (
              <HomeView
                state={state}
                completedJuzCount={completedJuzCount}
                onNavigate={(tab) => navigateToTab(tab)}
                onOpenSurah={handleOpenSurah}
                onLogProgress={logProgress}
                onUpdateDailyGoal={(pages) => updateProfile({ dailyGoalPages: pages })}
                onUpdateKhatmDays={(days) => updateProfile({ khatmTargetDays: days })}
                onSyncDailyGoal={syncDailyGoalWithKhatm}
                onOpenWhatsAppConnect={() => setShowWhatsAppConnect(true)}
              />
            )}

            {activeTab === 'classes' && (
              <GroupsView
                groups={state.groups}
                liveSessions={state.liveSessions}
                joinedGroupIds={state.joinedGroupIds}
                registeredLiveIds={state.registeredLiveIds}
                groupMessages={state.groupMessages}
                userGender={state.profile.gender}
                isAdminOrCoAdmin={isAdminOrCoAdminUser}
                isStaff={isTeacherOrAboveUser}
                workspaceToken={workspaceToken}
                onConnectWorkspaceHost={connectWorkspaceHost}
                onUpdateMeetLink={updateLiveSessionMeetLink}
                studentsRoster={state.studentsRoster}
                teachers={state.teachers}
                onToggleJoin={toggleGroupMembership}
                onUpdateGroupDetails={updateGroupDetails}
                onAddGroupMember={addGroupMember}
                onRemoveGroupMember={removeGroupMember}
                onPostMessage={postGroupMessage}
                onToggleLiveRegister={toggleLiveRegistration}
                onMarkAttendance={markSessionAttendance}
              />
            )}

            {activeTab === 'courses' && (
              <CoursesView
                courses={state.courses}
                enrollments={state.enrollments}
                referralCode={state.referralCode}
                referralCreditsInr={state.referralCreditsInr}
                referralRewards={state.referralRewards}
                userProfile={state.profile}
                razorpayPaymentLink={state.academyConfig.razorpayPaymentLink}
                onEnroll={enrollInCourse}
                onAddOrUpdateCourse={addOrUpdateCourse}
                onDeleteCourse={deleteCourse}
              />
            )}

            {activeTab === 'profile' && (
              <ProfileView
                state={state}
                completedJuzCount={completedJuzCount}
                onUpdateProfile={updateProfile}
                onNavigate={(tab) => navigateToTab(tab)}
              />
            )}

            {activeTab === 'about' && <AboutAlMaqraView onNavigate={(tab) => navigateToTab(tab)} />}

            {activeTab === 'quran' && (
              <QuranReaderView
                selectedSurahNumber={state.lastReadSurah}
                bookmarkedSurahs={state.bookmarkedSurahs}
                todayPagesLogged={state.profile.todayPagesLogged}
                dailyGoalPages={state.profile.dailyGoalPages}
                pagesCompletedTotal={state.profile.pagesCompletedTotal}
                completedJuzCount={completedJuzCount}
                onSelectSurah={setLastReadSurah}
                onToggleBookmark={toggleBookmarkSurah}
                onLogProgress={logProgress}
              />
            )}

            {activeTab === 'progress' && (
              <ProgressView
                state={state}
                completedJuzCount={completedJuzCount}
                inProgressJuzCount={inProgressJuzCount}
                onUpdateJuz={updateJuz}
              />
            )}

            {activeTab === 'tajweed' && <TajweedMentorView />}

            {activeTab === 'live' && (
              <LiveClassesView
                sessions={state.liveSessions}
                registeredLiveIds={state.registeredLiveIds}
                userGender={state.profile.gender}
                isAdminOrCoAdmin={isAdminOrCoAdminUser}
                isStaff={isTeacherOrAboveUser}
                workspaceToken={workspaceToken}
                onConnectWorkspaceHost={connectWorkspaceHost}
                onUpdateMeetLink={updateLiveSessionMeetLink}
                onToggleRegister={toggleLiveRegistration}
                onMarkAttendance={markSessionAttendance}
                onBack={() => navigateToTab('home', 'left')}
              />
            )}

            {activeTab === 'donations' && (
              <DonationsView
                totalDonated={state.donationsTotalInr}
                razorpayPaymentLink={state.academyConfig.razorpayPaymentLink}
                onDonate={recordDonation}
                onBack={() => navigateToTab('profile', 'left')}
              />
            )}

            {activeTab === 'study-plans' && (
              <StudyPlansView
                activePlanId={state.activeStudyPlanId}
                onSelectPlan={(id, days) => {
                  setActiveStudyPlan(id, days);
                  navigateToTab('home', 'left');
                }}
              />
            )}

            {activeTab === 'feedback' && (
              <FeedbackView
                isSignedIn={isSignedIn}
                onSubmitFeedback={submitFeedback}
                onSignIn={() => void handleSignInWithFlow()}
              />
            )}

            {isRoleDashboard && (
              <RoleDashboardsView
                role={
                  activeTab === 'dashboard-admin'
                    ? 'admin'
                    : activeTab === 'dashboard-hod'
                      ? 'hod'
                      : activeTab === 'dashboard-teacher'
                        ? 'teacher'
                        : 'student'
                }
                state={state}
                workspaceToken={workspaceToken}
                workspaceEmail={workspaceEmail}
                onConnectWorkspaceHost={connectWorkspaceHost}
                completedJuzCount={completedJuzCount}
                inProgressJuzCount={inProgressJuzCount}
                onBack={() => navigateToTab('home', 'left')}
                onNavigate={(tab) => navigateToTab(tab)}
                onUpdateJuz={updateJuz}
                onToggleFeature={toggleAcademyFeature}
                onUpdateRazorpayPaymentLink={updateRazorpayPaymentLink}
                onAddLiveSession={addLiveSession}
                onUpdateLiveSessionMeetLink={updateLiveSessionMeetLink}
                onMarkAttendance={markSessionAttendance}
                onAddAssessment={addAssessment}
                onTogglePaymentStatus={togglePaymentStatus}
                onAddTeacherNote={addTeacherNote}
                onAddOrUpdateStaffRole={addOrUpdateStaffRole}
                onRemoveStaffRole={removeStaffRole}
                onAddTeacher={addTeacher}
                onRemoveTeacher={removeTeacher}
                onAddGroup={addGroup}
                onDeleteGroup={deleteGroup}
                onToggleFeedbackStatus={toggleFeedbackStatus}
              />
            )}
            </div>
          </main>
        </div>
      </div>

      {/* Slide-Over Mobile / Tablet Drawer (hidden on lg+) */}
      <MobileSlideDrawer
        activeTab={activeTab}
        onSelectTab={(tab) => navigateToTab(tab)}
        userName={state.profile.name}
        userEmail={state.profile.email}
        userPhotoUrl={state.profile.photoUrl}
        isSignedIn={isSignedIn}
        misharyAudioEnabled={state.academyConfig.misharyAudioEnabled}
        drawerOpen={drawerOpen}
        onToggleDrawer={setDrawerOpen}
        onOpenQuickTips={() => setShowQuickTips(true)}
        onOpenWhatsAppConnect={() => setShowWhatsAppConnect(true)}
        onSignIn={() => void handleSignInWithFlow()}
        onSignOut={() => void signOut()}
      />

      {/* Docked Mobile Bottom Bar (hidden inside full-screen role dashboards on mobile, and hidden on md+) */}
      {!isRoleDashboard && (
        <DockedBottomNav activeTab={activeTab} onSelectTab={(tab) => navigateToTab(tab)} />
      )}

      {/* Notifications Modal */}
      {showNotifications && (
        <div
          className="fixed inset-0 z-50 bg-[#010A06]/78 backdrop-blur-sm flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
        >
          <div className="al-card rounded-[26px] overflow-hidden w-full max-w-[366px] md:max-w-md border border-[#E2DBC4]/55">
            <div className="bg-[#051B12] px-4 py-3.5 flex items-center justify-between gap-3 border-b border-[#E2DBC4]/16">
              <div className="flex items-center gap-3">
                <span className="w-10 h-10 rounded-full bg-[#243B30] flex items-center justify-center text-[#F5F2E8]">
                  <Bell className="w-4 h-4" />
                </span>
                <div>
                  <h2 className="font-display text-[15px] font-medium text-[#F5F2E8]">
                    Notifications
                  </h2>
                  <p className="text-[11px] text-[#A9B8AF]">
                    {notifications.length} active • Auto-clears after 1 min
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setShowNotifications(false)}
                aria-label="Close notifications"
                className="p-2 text-[#F5F2E8] hover:text-[#EFE7D0] cursor-pointer"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {notifications.length === 0 ? (
              <div className="bg-[#0A2218]/92 px-6 py-11 text-center space-y-3">
                <div className="w-14 h-14 mx-auto rounded-full bg-[#1C3227] border border-[#E2DBC4]/45 flex items-center justify-center text-[#F5F2E8]">
                  <Bell className="w-6 h-6" />
                </div>
                <h3 className="font-display text-base font-medium text-[#F5F2E8]">
                  All Caught Up!
                </h3>
                <p className="text-xs text-[#A9B8AF] leading-relaxed">
                  Class alerts, teacher reminders, and academy updates appear here and automatically
                  clear after 1 minute.
                </p>
              </div>
            ) : (
              <div className="bg-[#0A2218]/92 p-4 space-y-2.5 max-h-[340px] overflow-y-auto">
                {notifications.map((n) => (
                  <div key={n.id} className="al-card-inner rounded-2xl p-3.5 space-y-1">
                    <div className="text-xs font-semibold text-[#F5F2E8]">{n.title}</div>
                    <p className="text-[11px] text-[#C8D4CC] leading-relaxed">{n.body}</p>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* Post-Login Popup 1 (One-Time): Official WhatsApp Group, Channel & Assistant -> leads into One-Time Quick Action Tips */}
      {showWhatsAppPopup && (
        <WhatsAppCommunityPopup
          userName={state.profile.name}
          mode="post-login"
          onContinueToTips={() => {
            setShowWhatsAppPopup(false);
            maybeShowQuickTipsOnceAfterWhatsApp();
          }}
          onClose={() => {
            setShowWhatsAppPopup(false);
            maybeShowQuickTipsOnceAfterWhatsApp();
          }}
        />
      )}

      {/* Direct WhatsApp Assistant 3-Option Popup (triggered from WhatsApp Assistant button) */}
      {showWhatsAppConnect && (
        <WhatsAppCommunityPopup
          mode="connect"
          onClose={() => setShowWhatsAppConnect(false)}
        />
      )}

      {/* Post-Login Popup 2: Quick Action Tips (1-to-1 Stepper) -> leads into One-Time Push Notifications popup */}
      {showQuickTips && (
        <QuickActionTipsStepper
          onClose={() => {
            setShowQuickTips(false);
            maybePromptPushOnceAfterLogin();
          }}
          onOpenWhatsApp={() => {
            setShowQuickTips(false);
            setShowWhatsAppConnect(true);
          }}
        />
      )}

      {/* Post-Login Popup 3: One-Time Push Notifications Prompt */}
      {showOneTimePushPopup && (
        <OneTimePushNotificationPopup
          onEnable={() => {
            updateProfile({ pushNotificationsEnabled: true });
            setShowOneTimePushPopup(false);
          }}
          onDismiss={() => {
            updateProfile({ pushNotificationsEnabled: false });
            setShowOneTimePushPopup(false);
          }}
        />
      )}

      {/* Active Daily Reminder Alarm Banner */}
      {ringingAlarmLabel && (
        <div
          className="fixed inset-0 z-50 bg-[#010A06]/82 backdrop-blur-sm flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
          aria-label="Daily Qur'an Alarm"
        >
          <div className="al-card rounded-[28px] p-5 w-full max-w-[348px] text-center space-y-4 border border-[#EFE7D0]/60">
            <div className="w-16 h-16 mx-auto rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0]">
              <AlarmClock className="w-7 h-7" />
            </div>
            <div className="space-y-1">
              <div className="text-[11px] uppercase tracking-[0.14em] text-[#5AE08A] font-semibold">
                AL MAQRA Daily Alarm
              </div>
              <h3 className="font-display text-lg font-semibold text-[#F5F2E8]">
                {ringingAlarmLabel}
              </h3>
              <p className="text-xs text-[#C8D4CC]">
                Time for your daily Qur&apos;an recitation &amp; Wird.
              </p>
            </div>
            <div className="grid grid-cols-2 gap-2.5">
              <button
                type="button"
                onClick={() => setRingingAlarmLabel(null)}
                className="al-btn-outline rounded-full h-11 text-xs font-medium cursor-pointer"
              >
                Dismiss
              </button>
              <button
                type="button"
                onClick={() => {
                  setRingingAlarmLabel(null);
                  navigateToTab('quran', 'right');
                }}
                className="al-btn-cream rounded-full h-11 text-xs font-semibold cursor-pointer"
              >
                Open Holy Qur&apos;an
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Offline Connectivity Indicator */}
      <OfflineIndicator />
    </div>
  );
}

export default App;
