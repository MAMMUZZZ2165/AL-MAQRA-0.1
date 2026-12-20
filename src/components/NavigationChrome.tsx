import React from 'react';
import {
  Bell,
  BookOpen,
  ChevronRight,
  Folder,
  GraduationCap,
  HandHeart,
  Home,
  Info,
  LayoutGrid,
  LogIn,
  LogOut,
  Menu,
  MessageSquare,
  MessageSquareText,
  Settings,
  ShieldCheck,
  Sparkles,
  Star,
  User,
  Users,
  Video,
  X,
} from 'lucide-react';
import { PWAInstallButton } from './PWAInstallButton';

export type NavTabId =
  | 'home'
  | 'classes'
  | 'courses'
  | 'profile'
  | 'quran'
  | 'progress'
  | 'tajweed'
  | 'live'
  | 'about'
  | 'donations'
  | 'dashboard-admin'
  | 'dashboard-hod'
  | 'dashboard-teacher'
  | 'dashboard-student'
  | 'feedback'
  | 'study-plans'
  | 'onboarding';

interface NavigationChromeProps {
  activeTab: NavTabId;
  onSelectTab: (tab: NavTabId) => void;
  userName: string;
  userEmail: string;
  userPhotoUrl?: string;
  isSignedIn: boolean;
  authBusy: boolean;
  notificationCount: number;
  drawerOpen: boolean;
  onToggleDrawer: (open: boolean) => void;
  onOpenNotifications: () => void;
  onOpenQuickTips: () => void;
  onOpenWhatsAppConnect: () => void;
  onSignIn: () => void;
  onSignOut: () => void;
  misharyAudioEnabled?: boolean;
}

export const PAGE_TITLES: Record<NavTabId, string> = {
  home: 'Home',
  classes: 'Classes',
  courses: 'Courses',
  profile: 'Profile',
  quran: "Holy Qur'an",
  progress: 'Progress & Analytics',
  tajweed: 'AI Assistant',
  live: 'Live Classes',
  about: 'About AL MAQRA',
  donations: 'Donations',
  'dashboard-admin': 'Admin Dashboard',
  'dashboard-hod': 'HOD Dashboard',
  'dashboard-teacher': 'Teacher Dashboard',
  'dashboard-student': 'Student Dashboard',
  feedback: 'Feedback',
  'study-plans': 'Study Plans',
  onboarding: 'Discover AL MAQRA',
};

const PRIMARY_TABS: {
  id: NavTabId;
  label: string;
  icon: React.ComponentType<{ className?: string }>;
}[] = [
  { id: 'home', label: 'Home', icon: Home },
  { id: 'classes', label: 'Classes', icon: Users },
  { id: 'courses', label: 'Courses', icon: GraduationCap },
  { id: 'profile', label: 'Profile', icon: User },
];

function getEffectivePrimaryTab(activeTab: NavTabId): NavTabId {
  if (
    activeTab === 'home' ||
    activeTab === 'classes' ||
    activeTab === 'courses' ||
    activeTab === 'profile'
  ) {
    return activeTab;
  }
  if (activeTab === 'about' || activeTab === 'donations' || activeTab === 'study-plans') {
    return 'profile';
  }
  if (activeTab === 'live') {
    return 'classes';
  }
  return 'home';
}

interface DrawerRowItem {
  id: string;
  label: string;
  icon: React.ComponentType<{ className?: string }>;
  badge?: string;
  danger?: boolean;
  onClick: () => void;
}

function DrawerRow({ item, isActive }: { item: DrawerRowItem; isActive: boolean }) {
  const Icon = item.icon;
  return (
    <div className="relative pt-1">
      {item.badge && (
        <span className="absolute -top-1 right-3.5 z-10 px-2.5 py-0.5 rounded-full bg-[#EFE7D0] text-[#082015] text-[10px] font-semibold tracking-tight shadow-sm">
          {item.badge}
        </span>
      )}
      <button
        type="button"
        onClick={item.onClick}
        className={`w-full al-pill-row rounded-[22px] px-3 py-2.5 min-h-[52px] flex items-center justify-between gap-2.5 text-left cursor-pointer ${
          isActive ? 'border-[#EFE7D0]/85 bg-[#123828]/80' : ''
        }`}
      >
        <div className="flex items-center gap-3 min-w-0">
          <span
            className={`w-9 h-9 rounded-full flex items-center justify-center shrink-0 ${
              item.danger
                ? 'bg-[#3C1C1C]/70 border border-[#E57373]/45 text-[#E57373]'
                : 'al-icon-circle text-[#EFE7D0]'
            }`}
          >
            <Icon className="w-4 h-4" />
          </span>
          <span
            className={`text-[13.5px] font-medium truncate ${
              item.danger ? 'text-[#E58686]' : 'text-[#F5F2E8]'
            }`}
          >
            {item.label}
          </span>
        </div>
        {!item.danger && <ChevronRight className="w-4 h-4 text-[#D9C293]/85 shrink-0" />}
      </button>
    </div>
  );
}

/**
 * Top Bar:
 * - Mobile (< 768px): 100% unchanged hamburger + title + notification bell.
 * - Tablet (md: 768px–1023px): Sleek glassmorphic top bar with inline touch-friendly nav tabs + drawer + bell.
 * - Desktop (lg: 1024px+): Hidden here because DesktopLeftSidebar + DesktopWorkspaceHeader take over.
 */
export function TopAppBar({
  activeTab,
  onSelectTab,
  notificationCount,
  isSignedIn,
  authBusy,
  onToggleDrawer,
  onOpenNotifications,
  onSignIn,
}: Pick<
  NavigationChromeProps,
  | 'activeTab'
  | 'onSelectTab'
  | 'notificationCount'
  | 'isSignedIn'
  | 'authBusy'
  | 'onToggleDrawer'
  | 'onOpenNotifications'
  | 'onSignIn'
>) {
  const effectivePrimary = getEffectivePrimaryTab(activeTab);

  return (
    <header className="sticky top-0 z-30 lg:hidden al-bar-surface border-b border-[#E2DBC4]/16 px-3.5 md:px-6 h-[56px] md:h-[70px] flex items-center justify-between gap-2.5">
      <div className="flex items-center gap-2.5 min-w-0">
        <button
          type="button"
          onClick={() => onToggleDrawer(true)}
          aria-label="Open menu"
          className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer shrink-0 hover:border-[#EFE7D0]/80"
        >
          <Menu className="w-[18px] h-[18px]" />
        </button>
        <h1 className="font-display text-[17px] font-medium text-[#F5F2E8] tracking-tight truncate md:hidden">
          {PAGE_TITLES[activeTab]}
        </h1>

        {/* Tablet Brand Title */}
        <div className="hidden md:flex items-center gap-2.5 min-w-0">
          <img
            src="/assets/al_maqra_logo.png"
            alt="AL MAQRA"
            className="w-8 h-8 rounded-full border border-[#EFE7D0]/70 object-cover"
            referrerPolicy="no-referrer"
          />
          <div className="leading-tight">
            <div className="font-display text-sm font-semibold tracking-wider text-[#F5F2E8]">
              AL MAQRA
            </div>
            <div className="text-[10px] text-[#A9B8AF]">{PAGE_TITLES[activeTab]}</div>
          </div>
        </div>
      </div>

      {/* Tablet Inline Touch Navigation (md only) */}
      <nav aria-label="Tablet navigation" className="hidden md:flex items-center gap-1.5">
        {PRIMARY_TABS.map((tab) => {
          const Icon = tab.icon;
          const isActive = effectivePrimary === tab.id;
          return (
            <button
              key={tab.id}
              type="button"
              onClick={() => onSelectTab(tab.id)}
              className={`h-10 px-3.5 rounded-full text-xs font-medium inline-flex items-center gap-2 cursor-pointer transition-colors ${
                isActive ? 'al-btn-cream' : 'al-btn-outline text-[#C8D4CC]'
              }`}
            >
              <Icon className="w-3.5 h-3.5" />
              <span>{tab.label}</span>
            </button>
          );
        })}
      </nav>

      <div className="flex items-center gap-2 shrink-0">
        <PWAInstallButton variant="compact" />
        {!isSignedIn && (
          <button
            type="button"
            disabled={authBusy}
            onClick={onSignIn}
            className="hidden md:inline-flex al-btn-cream rounded-full h-9 px-3.5 text-xs items-center gap-1.5 cursor-pointer"
          >
            <LogIn className="w-3.5 h-3.5" />
            <span>Sign In</span>
          </button>
        )}

        <button
          type="button"
          onClick={onOpenNotifications}
          aria-label="Notifications"
          className="relative w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer shrink-0 hover:border-[#EFE7D0]/80 transition-colors"
        >
          <Bell className="w-[18px] h-[18px]" />
          {notificationCount > 0 && (
            <span className="absolute -top-0.5 -right-0.5 w-4 h-4 rounded-full bg-[#38D36E] text-[#03120C] text-[10px] font-bold flex items-center justify-center">
              {notificationCount}
            </span>
          )}
        </button>
      </div>
    </header>
  );
}

/**
 * Dedicated Glassmorphic Left Sidebar for Desktop / Web (lg:block only)
 */
export function DesktopLeftSidebar({
  activeTab,
  onSelectTab,
  userName,
  userEmail,
  userPhotoUrl,
  isSignedIn,
  authBusy,
  onOpenNotifications,
  onOpenQuickTips,
  onOpenWhatsAppConnect,
  onSignIn,
  onSignOut,
}: Omit<NavigationChromeProps, 'drawerOpen' | 'onToggleDrawer' | 'notificationCount'>) {
  const academyTools: {
    id: NavTabId;
    label: string;
    icon: React.ComponentType<{ className?: string }>;
  }[] = [
    { id: 'quran', label: "Holy Qur'an", icon: BookOpen },
    { id: 'progress', label: 'Progress & Analytics', icon: Star },
    { id: 'live', label: 'Live Classes', icon: Video },
    { id: 'tajweed', label: 'AI Tajweed Mentor', icon: Sparkles },
    { id: 'study-plans', label: 'Study Plans', icon: Folder },
    { id: 'donations', label: 'Donations', icon: HandHeart },
    { id: 'about', label: 'About AL MAQRA', icon: Info },
    { id: 'feedback', label: 'Feedback', icon: MessageSquareText },
  ];

  const roleItems: { id: NavTabId; label: string }[] = [
    { id: 'dashboard-admin', label: 'Admin' },
    { id: 'dashboard-hod', label: 'HOD' },
    { id: 'dashboard-teacher', label: 'Teacher' },
    { id: 'dashboard-student', label: 'Student' },
  ];

  return (
    <aside className="hidden lg:flex flex-col w-[272px] shrink-0 sticky top-6 max-h-[calc(100vh-3rem)] al-card rounded-[28px] overflow-hidden">
      {/* Brand Header */}
      <div className="px-5 pt-5 pb-4 bg-[#0D2B1F]/70 border-b border-[#E2DBC4]/18">
        <div className="flex items-center gap-3">
          <div className="w-11 h-11 rounded-full p-0.5 border border-[#EFE7D0]/80 bg-[#082015] shrink-0 overflow-hidden shadow">
            <img
              src="/assets/al_maqra_logo.png"
              alt="AL MAQRA"
              className="w-full h-full object-cover rounded-full"
              referrerPolicy="no-referrer"
            />
          </div>
          <div className="min-w-0">
            <div className="flex items-center gap-2">
              <span className="font-display text-[15px] font-bold tracking-[0.14em] text-[#F5F2E8]">
                AL MAQRA
              </span>
              <span className="font-arabic text-base text-[#E6D4AA]" dir="rtl">
                المَقرأ
              </span>
            </div>
            <p className="text-[11px] text-[#A9B8AF] truncate">Learn. Recite. Reflect.</p>
          </div>
        </div>
      </div>

      {/* Scrollable Nav Body */}
      <div className="flex-1 overflow-y-auto no-scrollbar px-3.5 py-4 space-y-5">
        {/* Primary Navigation */}
        <div className="space-y-1.5">
          <div className="px-2.5 text-[10px] font-semibold uppercase tracking-[0.12em] text-[#9CB0A4]">
            Navigation
          </div>
          {PRIMARY_TABS.map((tab) => {
            const Icon = tab.icon;
            const isActive = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => onSelectTab(tab.id)}
                className={`w-full h-11 px-3.5 rounded-[18px] flex items-center gap-3 text-[13px] font-medium transition-all cursor-pointer ${
                  isActive
                    ? 'al-btn-cream shadow-sm'
                    : 'text-[#DCE5DF] hover:bg-[#123828]/65 hover:text-[#F5F2E8]'
                }`}
              >
                <Icon className="w-4 h-4 shrink-0" />
                <span className="truncate">{tab.label}</span>
              </button>
            );
          })}
        </div>

        {/* Academy Tools */}
        <div className="space-y-1">
          <div className="px-2.5 text-[10px] font-semibold uppercase tracking-[0.12em] text-[#9CB0A4]">
            Academy
          </div>
          {academyTools.map((tool) => {
            const Icon = tool.icon;
            const isActive = activeTab === tool.id;
            return (
              <button
                key={tool.id}
                type="button"
                onClick={() => onSelectTab(tool.id)}
                className={`w-full h-9 px-3.5 rounded-[14px] flex items-center gap-2.5 text-xs font-medium transition-all cursor-pointer ${
                  isActive
                    ? 'bg-[#EFE7D0]/18 text-[#EFE7D0] border border-[#EFE7D0]/45'
                    : 'text-[#B8C6BD] hover:bg-[#123828]/55 hover:text-[#F5F2E8]'
                }`}
              >
                <Icon className="w-3.5 h-3.5 shrink-0" />
                <span className="truncate">{tool.label}</span>
              </button>
            );
          })}
          <button
            type="button"
            onClick={onOpenWhatsAppConnect}
            className="w-full h-9 px-3.5 rounded-[14px] flex items-center gap-2.5 text-xs font-medium text-[#5AE08A] hover:bg-[#123828]/55 transition-all cursor-pointer"
          >
            <MessageSquare className="w-3.5 h-3.5 shrink-0" />
            <span className="truncate">WhatsApp Assistant</span>
          </button>
        </div>

        {/* Role Portals */}
        <div className="space-y-1.5">
          <div className="px-2.5 text-[10px] font-semibold uppercase tracking-[0.12em] text-[#9CB0A4]">
            Dashboards
          </div>
          <div className="grid grid-cols-2 gap-1.5 px-1">
            {roleItems.map((r) => {
              const isActive = activeTab === r.id;
              return (
                <button
                  key={r.id}
                  type="button"
                  onClick={() => onSelectTab(r.id)}
                  className={`h-8 rounded-full text-[11px] font-medium cursor-pointer ${
                    isActive ? 'al-btn-cream' : 'al-btn-outline'
                  }`}
                >
                  {r.label}
                </button>
              );
            })}
          </div>
        </div>
      </div>

      {/* Quick Settings & Account Footer */}
      <div className="p-3.5 border-t border-[#E2DBC4]/16 bg-[#041810]/70 space-y-2.5">
        <PWAInstallButton variant="drawer" />
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-full border border-[#EFE7D0]/65 bg-[#082015] overflow-hidden shrink-0">
            <img
              src={userPhotoUrl || '/assets/al_maqra_logo.png'}
              alt={userName}
              className="w-full h-full object-cover"
              referrerPolicy="no-referrer"
            />
          </div>
          <div className="min-w-0 flex-1">
            <div className="text-xs font-semibold text-[#F5F2E8] truncate">{userName}</div>
            <div className="text-[10px] text-[#A9B8AF] truncate">
              {isSignedIn ? userEmail : 'Local mode • Sign in to sync'}
            </div>
          </div>
        </div>

        <div className="flex items-center gap-1.5">
          {isSignedIn ? (
            <button
              type="button"
              disabled={authBusy}
              onClick={onSignOut}
              className="flex-1 al-btn-outline rounded-full h-8 text-[11px] font-medium inline-flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <LogOut className="w-3 h-3 text-[#E58686]" />
              <span>Sign Out</span>
            </button>
          ) : (
            <button
              type="button"
              disabled={authBusy}
              onClick={onSignIn}
              className="flex-1 al-btn-cream rounded-full h-8 text-[11px] inline-flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <LogIn className="w-3 h-3" />
              <span>Google Sync</span>
            </button>
          )}
          <button
            type="button"
            onClick={onOpenQuickTips}
            aria-label="Quick Tips"
            className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
          >
            <Sparkles className="w-3.5 h-3.5" />
          </button>
          <button
            type="button"
            onClick={onOpenNotifications}
            aria-label="Notifications"
            className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
          >
            <Bell className="w-3.5 h-3.5" />
          </button>
          <button
            type="button"
            onClick={() => onSelectTab('profile')}
            aria-label="Settings"
            className="w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
          >
            <Settings className="w-3.5 h-3.5" />
          </button>
        </div>
      </div>
    </aside>
  );
}

export function MobileSlideDrawer({
  activeTab,
  onSelectTab,
  userName,
  userEmail,
  userPhotoUrl,
  isSignedIn,
  drawerOpen,
  onToggleDrawer,
  onOpenQuickTips,
  onOpenWhatsAppConnect,
  onSignIn,
  onSignOut,
}: Omit<NavigationChromeProps, 'onOpenNotifications' | 'notificationCount' | 'authBusy'>) {
  if (!drawerOpen) return null;

  const go = (tab: NavTabId) => {
    onSelectTab(tab);
    onToggleDrawer(false);
  };

  const learningTop: DrawerRowItem[] = [
    { id: 'live', label: 'Live Classes', icon: Video, onClick: () => go('live') },
    { id: 'tajweed', label: 'AI Assistant', icon: Sparkles, onClick: () => go('tajweed') },
    {
      id: 'whatsapp',
      label: 'WhatsApp Assistant • 9497577616',
      icon: MessageSquare,
      onClick: () => {
        onToggleDrawer(false);
        onOpenWhatsAppConnect();
      },
    },
  ];

  const learningMain: DrawerRowItem[] = [
    {
      id: 'quran',
      label: "Holy Qur'an",
      icon: BookOpen,
      onClick: () => go('quran'),
    },
    { id: 'classes', label: 'Classes', icon: Users, onClick: () => go('classes') },
    { id: 'courses', label: 'Courses', icon: GraduationCap, onClick: () => go('courses') },
    { id: 'study-plans', label: 'Study Plans', icon: Folder, onClick: () => go('study-plans') },
    { id: 'messages', label: 'Messages', icon: MessageSquare, onClick: () => go('classes') },
    { id: 'progress', label: 'Progress', icon: Star, onClick: () => go('progress') },
  ];

  const dashboards: DrawerRowItem[] = [
    {
      id: 'dashboard-admin',
      label: 'Admin Dashboard',
      icon: ShieldCheck,
      badge: 'Admin',
      onClick: () => go('dashboard-admin'),
    },
    {
      id: 'dashboard-hod',
      label: 'HOD Dashboard',
      icon: Users,
      onClick: () => go('dashboard-hod'),
    },
    {
      id: 'dashboard-teacher',
      label: 'Teacher Dashboard',
      icon: GraduationCap,
      onClick: () => go('dashboard-teacher'),
    },
    {
      id: 'dashboard-student',
      label: 'Student Dashboard',
      icon: LayoutGrid,
      onClick: () => go('dashboard-student'),
    },
  ];

  const footerItems: DrawerRowItem[] = [
    { id: 'feedback', label: 'Feedback', icon: MessageSquareText, onClick: () => go('feedback') },
    {
      id: 'tips',
      label: 'Quick Action Tips',
      icon: Sparkles,
      badge: 'Guide',
      onClick: () => {
        onToggleDrawer(false);
        onOpenQuickTips();
      },
    },
    { id: 'settings', label: 'Settings', icon: Settings, onClick: () => go('profile') },
    { id: 'about', label: 'About AL MAQRA', icon: Info, onClick: () => go('about') },
    ...(isSignedIn
      ? [
          {
            id: 'logout',
            label: 'Sign Out',
            icon: LogOut,
            danger: true,
            onClick: () => {
              onSignOut();
              go('onboarding');
            },
          },
        ]
      : [
          {
            id: 'signin',
            label: 'Sign In with Google',
            icon: LogIn,
            badge: 'Cloud Sync',
            onClick: () => {
              onToggleDrawer(false);
              onSignIn();
            },
          },
          {
            id: 'logout',
            label: 'Logout',
            icon: LogOut,
            danger: true,
            onClick: () => go('onboarding'),
          },
        ]),
  ];

  return (
    <div className="fixed inset-0 z-50 flex justify-center md:justify-start lg:hidden">
      <div
        className="fixed inset-0 bg-[#010A06]/72 backdrop-blur-sm"
        onClick={() => onToggleDrawer(false)}
      />
      <div className="relative z-10 w-full max-w-[390px] md:max-w-[340px] h-full flex pointer-events-none">
        <aside className="pointer-events-auto w-[82%] max-w-[340px] md:w-full h-full bg-[#03140E]/94 backdrop-blur-xl border-r border-[#E2DBC4]/22 shadow-2xl flex flex-col overflow-y-auto no-scrollbar pb-6">
          {/* Drawer Green Header */}
          <div className="bg-[#113325] rounded-b-[26px] px-4 pt-6 pb-5 text-center relative border-b border-[#E2DBC4]/20">
            <button
              type="button"
              onClick={() => onToggleDrawer(false)}
              aria-label="Close menu"
              className="absolute top-3.5 right-3.5 w-8 h-8 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>

            <div className="w-[74px] h-[74px] mx-auto rounded-full p-1 border-2 border-[#EFE7D0]/85 bg-[#082015] overflow-hidden shadow-lg flex items-center justify-center">
              <img
                src={userPhotoUrl || '/assets/al_maqra_logo.png'}
                alt={userName}
                className="w-full h-full object-cover rounded-full"
                referrerPolicy="no-referrer"
              />
            </div>
            <div className="mt-2.5 font-display text-[16px] font-semibold text-[#F5F2E8]">
              {userName}
            </div>
            <div className="text-[11px] text-[#A9B8AF] truncate mt-0.5">{userEmail}</div>
            <button
              type="button"
              onClick={() => go('profile')}
              className="mt-2.5 px-3.5 py-1 rounded-full al-btn-outline text-[11px] font-medium cursor-pointer"
            >
              View profile
            </button>
          </div>

          {/* Drawer Items */}
          <div className="px-3.5 pt-4 space-y-2">
            <PWAInstallButton variant="drawer" />
            <div className="text-[11px] font-medium text-[#A9B8AF] px-1">Learning</div>
            {learningTop.map((item) => (
              <DrawerRow key={item.id} item={item} isActive={activeTab === item.id} />
            ))}

            <div className="py-1">
              <div className="h-px bg-[#E2DBC4]/22" />
            </div>

            {learningMain.map((item) => (
              <DrawerRow key={item.id} item={item} isActive={activeTab === item.id} />
            ))}

            <div className="py-1">
              <div className="h-px bg-[#E2DBC4]/22" />
            </div>

            <div className="text-[11px] font-medium text-[#A9B8AF] px-1">Dashboards</div>
            {dashboards.map((item) => (
              <DrawerRow key={item.id} item={item} isActive={activeTab === item.id} />
            ))}

            <div className="py-1">
              <div className="h-px bg-[#E2DBC4]/22" />
            </div>

            {footerItems.map((item) => (
              <DrawerRow key={item.id} item={item} isActive={activeTab === item.id} />
            ))}
          </div>
        </aside>
      </div>
    </div>
  );
}

/**
 * Mobile Bottom Bar: Strictly unchanged on < 768px (block md:hidden).
 * Hidden on Tablet (md:) and Desktop (lg:).
 */
export function DockedBottomNav({
  activeTab,
  onSelectTab,
}: Pick<NavigationChromeProps, 'activeTab' | 'onSelectTab'>) {
  const effectiveActive = getEffectivePrimaryTab(activeTab);

  return (
    <div className="fixed bottom-0 left-0 right-0 z-40 flex md:hidden justify-center pointer-events-none">
      <nav
        aria-label="Primary navigation"
        className="pointer-events-auto w-full max-w-[390px] al-bar-surface border-t border-[#E2DBC4]/16 px-2 pt-1.5 pb-2"
      >
        <div className="grid grid-cols-4 gap-1">
          {PRIMARY_TABS.map((tab) => {
            const Icon = tab.icon;
            const isActive = effectiveActive === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => onSelectTab(tab.id)}
                className="flex flex-col items-center justify-center gap-1 min-h-[48px] cursor-pointer"
              >
                <span
                  className={`w-14 h-7 rounded-full flex items-center justify-center transition-colors ${
                    isActive
                      ? 'bg-[#EFE7D0] text-[#082015]'
                      : 'text-[#A9B8AF] hover:text-[#F5F2E8]'
                  }`}
                >
                  <Icon className="w-[18px] h-[18px]" />
                </span>
                <span
                  className={`text-[11px] font-medium ${
                    isActive ? 'text-[#F5F2E8]' : 'text-[#A9B8AF]'
                  }`}
                >
                  {tab.label}
                </span>
              </button>
            );
          })}
        </div>
      </nav>
    </div>
  );
}
