import React, { useMemo, useRef, useState } from 'react';
import {
  ArrowLeft,
  Bell,
  BellRing,
  Camera,
  CheckCircle2,
  Clock,
  Globe,
  Info,
  Lock,
  LogOut,
  Pencil,
  Search,
  Send,
  ShieldCheck,
  Trash2,
  User,
  UserPlus,
  Users,
  Video,
  X,
} from 'lucide-react';
import {
  GroupMessage,
  HALAQAH_GROUPS,
  HalaqahGroup,
  LIVE_SESSIONS,
  LiveSessionItem,
  StudentRosterItem,
  TeacherProfile,
} from '../data/catalog';
import { clearWorkspaceToken, OFFICIAL_WORKSPACE_EMAIL } from '../lib/firebase';
import {
  createGoogleMeetSpace,
  getCreateMeetFallbackUrl,
  normalizeGoogleMeetUrl,
} from '../lib/googleWorkspace';
import { canViewSection } from '../lib/sectionVisibility';
import { OutlinedInput, OutlinedTextarea } from '../components/OutlinedField';

interface GroupsViewProps {
  groups?: HalaqahGroup[];
  liveSessions?: LiveSessionItem[];
  joinedGroupIds: string[];
  registeredLiveIds: string[];
  groupMessages: Record<string, GroupMessage[]>;
  userGender: string;
  isAdminOrCoAdmin: boolean;
  isStaff?: boolean;
  workspaceToken?: string | null;
  onConnectWorkspaceHost?: (preferredEmail?: string) => Promise<{ email: string; accessToken: string }>;
  onUpdateMeetLink?: (sessionId: string, meetLink: string) => boolean;
  studentsRoster?: StudentRosterItem[];
  teachers?: TeacherProfile[];
  onToggleJoin: (groupId: string) => void;
  onUpdateGroupDetails?: (
    groupId: string,
    patch: Partial<
      Pick<
        HalaqahGroup,
        'name' | 'description' | 'avatarUrl' | 'schedule' | 'visibility' | 'section' | 'teacher'
      >
    >
  ) => void;
  onAddGroupMember?: (
    groupId: string,
    member: { name: string; email?: string; role?: 'Admin' | 'Teacher' | 'Student' }
  ) => void;
  onRemoveGroupMember?: (groupId: string, memberId: string) => void;
  onPostMessage: (groupId: string, text: string) => void;
  onToggleLiveRegister: (sessionId: string) => void;
  onMarkAttendance?: (sessionId: string) => void;
}

type ClassesSubTab = 'groups' | 'discover' | 'live';
type SectionFilter = 'All' | 'Male' | 'Female';

function GroupAvatar({
  group,
  sizeClass = 'w-12 h-12',
  textClass = 'text-xs',
}: {
  group: HalaqahGroup;
  sizeClass?: string;
  textClass?: string;
}) {
  const src = group.avatarUrl || (group.useLogo ? '/assets/al_maqra_logo.png' : '');
  return (
    <div
      className={`relative ${sizeClass} rounded-full shrink-0 flex items-center justify-center border border-[#E2DBC4]/65 bg-[#051B12] overflow-hidden`}
    >
      {src ? (
        <img
          src={src}
          alt={group.name}
          className="w-full h-full object-cover"
          referrerPolicy="no-referrer"
        />
      ) : (
        <span className={`font-display ${textClass} font-semibold text-[#EFE7D0]`}>
          {group.initials}
        </span>
      )}
    </div>
  );
}

export function GroupsView({
  groups = HALAQAH_GROUPS,
  liveSessions = LIVE_SESSIONS,
  joinedGroupIds,
  registeredLiveIds,
  groupMessages,
  userGender,
  isAdminOrCoAdmin,
  isStaff = false,
  workspaceToken = null,
  onConnectWorkspaceHost,
  onUpdateMeetLink,
  studentsRoster = [],
  teachers = [],
  onToggleJoin,
  onUpdateGroupDetails,
  onAddGroupMember,
  onRemoveGroupMember,
  onPostMessage,
  onToggleLiveRegister,
  onMarkAttendance,
}: GroupsViewProps) {
  const [subTab, setSubTab] = useState<ClassesSubTab>('groups');
  const [sectionFilter, setSectionFilter] = useState<SectionFilter>('All');
  const [search, setSearch] = useState('');
  const [activeGroupId, setActiveGroupId] = useState<string | null>(null);
  const [showGroupInfo, setShowGroupInfo] = useState(false);
  const [exitConfirmGroup, setExitConfirmGroup] = useState<HalaqahGroup | null>(null);
  const [draft, setDraft] = useState('');
  const [creatingMeetId, setCreatingMeetId] = useState<string | null>(null);
  const [attachMeetId, setAttachMeetId] = useState<string | null>(null);
  const [attachMeetDraft, setAttachMeetDraft] = useState('');
  const [meetStatusNote, setMeetStatusNote] = useState<{
    id: string;
    text: string;
    isError?: boolean;
  } | null>(null);

  const canManageMeet = isAdminOrCoAdmin || isStaff;

  const handleCreateMeetForCard = async (sessionId: string) => {
    setCreatingMeetId(sessionId);
    setMeetStatusNote(null);
    try {
      let token = workspaceToken;
      if (!token && onConnectWorkspaceHost) {
        const res = await onConnectWorkspaceHost(OFFICIAL_WORKSPACE_EMAIL);
        token = res.accessToken;
      }
      if (!token) {
        setMeetStatusNote({
          id: sessionId,
          text: `Connect ${OFFICIAL_WORKSPACE_EMAIL} or paste a meet.google.com link.`,
          isError: true,
        });
        setAttachMeetId(sessionId);
        return;
      }
      try {
        const created = await createGoogleMeetSpace(token);
        onUpdateMeetLink?.(sessionId, created.meetingUri);
        setMeetStatusNote({
          id: sessionId,
          text: `Google Meet ready: ${created.meetingCode}`,
        });
      } catch {
        if (onConnectWorkspaceHost) {
          clearWorkspaceToken();
          const refreshed = await onConnectWorkspaceHost(OFFICIAL_WORKSPACE_EMAIL);
          const created = await createGoogleMeetSpace(refreshed.accessToken);
          onUpdateMeetLink?.(sessionId, created.meetingUri);
          setMeetStatusNote({
            id: sessionId,
            text: `Google Meet ready: ${created.meetingCode}`,
          });
        } else {
          throw new Error('Authorization expired. Open meet.google.com/new and paste the room link.');
        }
      }
    } catch (err) {
      setMeetStatusNote({
        id: sessionId,
        text: err instanceof Error ? err.message : 'Unable to auto-create Meet room. Paste a link below.',
        isError: true,
      });
      setAttachMeetId(sessionId);
    } finally {
      setCreatingMeetId(null);
    }
  };

  // Admin Edit Group Form State
  const [editingGroup, setEditingGroup] = useState(false);
  const [editName, setEditName] = useState('');
  const [editDescription, setEditDescription] = useState('');
  const [editSchedule, setEditSchedule] = useState('');
  const [editTeacher, setEditTeacher] = useState('');
  const [editAvatarUrl, setEditAvatarUrl] = useState('');
  const [editVisibility, setEditVisibility] = useState<'PUBLIC' | 'PRIVATE'>('PUBLIC');
  const [editSection, setEditSection] = useState<'MALE & FEMALE' | 'MALE' | 'FEMALE'>('MALE & FEMALE');
  const avatarFileInputRef = useRef<HTMLInputElement | null>(null);

  // Admin Add Member Form State
  const [showAddMember, setShowAddMember] = useState(false);
  const [memberNameDraft, setMemberNameDraft] = useState('');
  const [memberEmailDraft, setMemberEmailDraft] = useState('');
  const [memberRoleDraft, setMemberRoleDraft] = useState<'Student' | 'Teacher' | 'Admin'>('Student');

  const allowedGroups = useMemo(
    () => groups.filter((g) => canViewSection(g.section, userGender, isAdminOrCoAdmin)),
    [groups, userGender, isAdminOrCoAdmin]
  );

  const allowedLiveSessions = useMemo(
    () => liveSessions.filter((s) => canViewSection(s.section, userGender, isAdminOrCoAdmin)),
    [liveSessions, userGender, isAdminOrCoAdmin]
  );

  const myGroups = useMemo(
    () => allowedGroups.filter((g) => joinedGroupIds.includes(g.id)),
    [allowedGroups, joinedGroupIds]
  );

  const discoverGroups = useMemo(
    () => allowedGroups.filter((g) => !joinedGroupIds.includes(g.id)),
    [allowedGroups, joinedGroupIds]
  );

  const matchesAdminSectionPill = (section: 'MALE & FEMALE' | 'MALE' | 'FEMALE') => {
    if (!isAdminOrCoAdmin || sectionFilter === 'All') return true;
    if (sectionFilter === 'Male') return section === 'MALE' || section === 'MALE & FEMALE';
    return section === 'FEMALE' || section === 'MALE & FEMALE';
  };

  const filteredGroups = useMemo(() => {
    const source = subTab === 'groups' ? myGroups : discoverGroups;
    const q = search.trim().toLowerCase();
    return source.filter((g) => {
      if (!matchesAdminSectionPill(g.section)) return false;
      if (!q) return true;
      return (
        g.name.toLowerCase().includes(q) ||
        g.code.includes(q) ||
        g.teacher.toLowerCase().includes(q)
      );
    });
  }, [subTab, myGroups, discoverGroups, sectionFilter, search, isAdminOrCoAdmin]);

  const filteredLive = useMemo(() => {
    const q = search.trim().toLowerCase();
    return allowedLiveSessions.filter((s) => {
      if (!matchesAdminSectionPill(s.section)) return false;
      if (!q) return true;
      return s.title.toLowerCase().includes(q) || s.instructor.toLowerCase().includes(q);
    });
  }, [allowedLiveSessions, sectionFilter, search, isAdminOrCoAdmin]);

  const openGroup = allowedGroups.find((g) => g.id === activeGroupId) ?? null;

  const startEditingGroup = (group: HalaqahGroup) => {
    setEditName(group.name);
    setEditDescription(group.description);
    setEditSchedule(group.schedule);
    setEditTeacher(group.teacher);
    setEditAvatarUrl(group.avatarUrl || (group.useLogo ? '/assets/al_maqra_logo.png' : ''));
    setEditVisibility(group.visibility);
    setEditSection(group.section);
    setEditingGroup(true);
  };

  const handleSaveGroupEdit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!openGroup || !onUpdateGroupDetails) return;
    onUpdateGroupDetails(openGroup.id, {
      name: editName.trim() || openGroup.name,
      description: editDescription.trim(),
      schedule: editSchedule.trim() || openGroup.schedule,
      teacher: editTeacher.trim() || openGroup.teacher,
      avatarUrl: editAvatarUrl.trim() || undefined,
      visibility: editVisibility,
      section: editSection,
    });
    setEditingGroup(false);
  };

  const handleAvatarFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file || !openGroup) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        setEditAvatarUrl(reader.result);
        onUpdateGroupDetails?.(openGroup.id, { avatarUrl: reader.result });
      }
    };
    reader.readAsDataURL(file);
  };

  const handleAddMemberSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!openGroup || !onAddGroupMember || !memberNameDraft.trim()) return;
    onAddGroupMember(openGroup.id, {
      name: memberNameDraft.trim(),
      email: memberEmailDraft.trim() || undefined,
      role: memberRoleDraft,
    });
    setMemberNameDraft('');
    setMemberEmailDraft('');
    setMemberRoleDraft('Student');
    setShowAddMember(false);
  };

  const handleSend = (e: React.FormEvent) => {
    e.preventDefault();
    if (!openGroup || !draft.trim()) return;
    onPostMessage(openGroup.id, draft);
    setDraft('');
  };

  const handleConfirmExitGroup = () => {
    if (!exitConfirmGroup) return;
    onToggleJoin(exitConfirmGroup.id);
    if (activeGroupId === exitConfirmGroup.id) {
      setShowGroupInfo(false);
      setActiveGroupId(null);
    }
    setExitConfirmGroup(null);
  };

  // WhatsApp-style Group Chat & Group Info View
  if (openGroup) {
    const messages = groupMessages[openGroup.id] ?? openGroup.initialMessages;
    const isJoined = joinedGroupIds.includes(openGroup.id);
    const members = openGroup.membersList ?? [
      { id: 'default-teacher', name: openGroup.teacher, role: 'Teacher' as const },
    ];

    if (showGroupInfo) {
      return (
        <div className="space-y-4 md:max-w-2xl md:mx-auto">
          {/* Group Info Top Bar */}
          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-3">
              <button
                type="button"
                onClick={() => {
                  setShowGroupInfo(false);
                  setEditingGroup(false);
                  setShowAddMember(false);
                }}
                aria-label="Back to Group Chat"
                className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer shrink-0"
              >
                <ArrowLeft className="w-4 h-4" />
              </button>
              <h2 className="font-display text-[17px] font-medium text-[#F5F2E8]">Group Info</h2>
            </div>

            {isAdminOrCoAdmin && !editingGroup && (
              <button
                type="button"
                onClick={() => startEditingGroup(openGroup)}
                className="al-btn-outline rounded-full px-3.5 h-9 text-xs font-medium inline-flex items-center gap-1.5 cursor-pointer"
              >
                <Pencil className="w-3.5 h-3.5" />
                <span>Edit Group</span>
              </button>
            )}
          </div>

          {/* WhatsApp Profile Header Card */}
          <section className="al-card rounded-[26px] p-5 text-center space-y-3">
            <div className="relative w-24 h-24 mx-auto">
              <GroupAvatar group={openGroup} sizeClass="w-24 h-24" textClass="text-2xl" />
              {isAdminOrCoAdmin && (
                <>
                  <input
                    ref={avatarFileInputRef}
                    type="file"
                    accept="image/*"
                    onChange={handleAvatarFileChange}
                    className="hidden"
                  />
                  <button
                    type="button"
                    onClick={() => avatarFileInputRef.current?.click()}
                    aria-label="Change group profile picture"
                    className="absolute bottom-0 right-0 w-8 h-8 rounded-full al-btn-cream flex items-center justify-center shadow-lg cursor-pointer"
                  >
                    <Camera className="w-4 h-4" />
                  </button>
                </>
              )}
            </div>

            <div className="space-y-1">
              <h3 className="font-display text-lg font-semibold text-[#F5F2E8]">
                {openGroup.name}
              </h3>
              <p className="text-xs text-[#A9B8AF]">
                Group • {openGroup.membersCount} participants • ID: {openGroup.code}
              </p>
            </div>

            <div className="flex flex-wrap items-center justify-center gap-1.5">
              <span
                className={`rounded-full px-3 py-0.5 text-[10px] font-semibold border ${
                  openGroup.visibility === 'PUBLIC'
                    ? 'border-[#38D36E]/60 text-[#38D36E] bg-[#0B2A1C]/70'
                    : 'border-[#D9C293]/60 text-[#D9C293] bg-[#222414]/60'
                }`}
              >
                {openGroup.visibility}
              </span>
              <span className="al-chip rounded-full px-3 py-0.5 text-[10px] font-medium">
                {openGroup.section}
              </span>
              <span className="al-chip rounded-full px-3 py-0.5 text-[10px]">
                {openGroup.schedule}
              </span>
            </div>
          </section>

          {/* Admin-Only Edit Group Form */}
          {isAdminOrCoAdmin && editingGroup && (
            <form
              onSubmit={handleSaveGroupEdit}
              className="al-card rounded-[24px] p-4 space-y-3 border border-[#EFE7D0]/50"
            >
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2 text-xs font-semibold text-[#EFE7D0]">
                  <ShieldCheck className="w-4 h-4" />
                  <span>Admin: Edit Group Details</span>
                </div>
                <button
                  type="button"
                  onClick={() => setEditingGroup(false)}
                  className="p-1 text-[#A9B8AF] hover:text-[#F5F2E8] cursor-pointer"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>

              <OutlinedInput
                label="Group Name"
                value={editName}
                onChange={(e) => setEditName(e.target.value)}
                required
              />

              <OutlinedTextarea
                rows={3}
                value={editDescription}
                onChange={(e) => setEditDescription(e.target.value)}
                placeholder="Write group description, rules, and class focus..."
              />

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                <OutlinedInput
                  label="Teacher / Host"
                  value={editTeacher}
                  onChange={(e) => setEditTeacher(e.target.value)}
                />
                <OutlinedInput
                  label="Class Schedule"
                  value={editSchedule}
                  onChange={(e) => setEditSchedule(e.target.value)}
                />
              </div>

              <OutlinedInput
                label="Group Profile Picture URL (or tap Camera icon above)"
                value={editAvatarUrl}
                onChange={(e) => setEditAvatarUrl(e.target.value)}
                placeholder="https://... or /assets/al_maqra_logo.png"
              />

              <div className="grid grid-cols-2 gap-2">
                {(['PUBLIC', 'PRIVATE'] as const).map((v) => (
                  <button
                    key={v}
                    type="button"
                    onClick={() => setEditVisibility(v)}
                    className={`h-10 rounded-full text-xs font-medium cursor-pointer ${
                      editVisibility === v ? 'al-btn-cream' : 'al-btn-outline'
                    }`}
                  >
                    {v}
                  </button>
                ))}
              </div>

              <div className="grid grid-cols-3 gap-2">
                {(['MALE & FEMALE', 'MALE', 'FEMALE'] as const).map((sec) => (
                  <button
                    key={sec}
                    type="button"
                    onClick={() => setEditSection(sec)}
                    className={`h-9 rounded-full text-[10.5px] font-medium cursor-pointer ${
                      editSection === sec ? 'al-btn-cream' : 'al-btn-outline'
                    }`}
                  >
                    {sec}
                  </button>
                ))}
              </div>

              <button
                type="submit"
                className="w-full al-btn-cream rounded-full h-11 text-xs font-semibold cursor-pointer"
              >
                Save Group Changes
              </button>
            </form>
          )}

          {/* Group Description */}
          <section className="al-card rounded-[24px] p-4 space-y-2">
            <div className="flex items-center justify-between gap-2">
              <div className="text-[11px] uppercase tracking-[0.1em] text-[#D9C293] font-semibold">
                Group Description
              </div>
              {isAdminOrCoAdmin && !editingGroup && (
                <button
                  type="button"
                  onClick={() => startEditingGroup(openGroup)}
                  className="text-[11px] text-[#EFE7D0] hover:underline cursor-pointer"
                >
                  Edit
                </button>
              )}
            </div>
            <p className="text-xs text-[#E2E8E4] leading-relaxed">
              {openGroup.description || 'No group description added yet.'}
            </p>
            <div className="text-[11px] text-[#A9B8AF] pt-1">
              Instructor: <span className="text-[#F5F2E8]">{openGroup.teacher}</span>
            </div>
          </section>

          {/* Participants List + Admin Add / Remove Members */}
          <section className="al-card rounded-[24px] p-4 space-y-3">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <Users className="w-4 h-4 text-[#EFE7D0]" />
                <h4 className="font-display text-sm font-medium text-[#F5F2E8]">
                  Participants ({members.length} shown • {openGroup.membersCount} total)
                </h4>
              </div>
              {isAdminOrCoAdmin && (
                <button
                  type="button"
                  onClick={() => setShowAddMember((v) => !v)}
                  className="al-btn-cream rounded-full px-3 h-8 text-[11px] font-semibold inline-flex items-center gap-1 cursor-pointer"
                >
                  <UserPlus className="w-3.5 h-3.5" />
                  <span>Add Member</span>
                </button>
              )}
            </div>

            {isAdminOrCoAdmin && showAddMember && (
              <form
                onSubmit={handleAddMemberSubmit}
                className="al-card-inner rounded-[20px] p-3.5 space-y-2.5"
              >
                <div className="text-[11px] font-medium text-[#EFE7D0]">
                  Add Participant (Admin Only)
                </div>

                {/* Quick pick from Academy Roster */}
                {(studentsRoster.length > 0 || teachers.length > 0) && (
                  <div className="flex flex-wrap gap-1.5">
                    {studentsRoster.slice(0, 6).map((stu) => (
                      <button
                        key={stu.id}
                        type="button"
                        onClick={() => {
                          onAddGroupMember?.(openGroup.id, {
                            name: stu.name,
                            email: stu.email,
                            role: 'Student',
                          });
                        }}
                        className="al-chip rounded-full px-2.5 py-1 text-[10.5px] hover:border-[#EFE7D0] cursor-pointer"
                      >
                        + {stu.name}
                      </button>
                    ))}
                  </div>
                )}

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                  <OutlinedInput
                    label="Member Name"
                    value={memberNameDraft}
                    onChange={(e) => setMemberNameDraft(e.target.value)}
                    placeholder="Full name"
                    required
                  />
                  <OutlinedInput
                    label="Email (Optional)"
                    type="email"
                    value={memberEmailDraft}
                    onChange={(e) => setMemberEmailDraft(e.target.value)}
                    placeholder="member@gmail.com"
                  />
                </div>

                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-1.5">
                    {(['Student', 'Teacher', 'Admin'] as const).map((r) => (
                      <button
                        key={r}
                        type="button"
                        onClick={() => setMemberRoleDraft(r)}
                        className={`h-8 px-3 rounded-full text-[10.5px] font-medium cursor-pointer ${
                          memberRoleDraft === r ? 'al-btn-cream' : 'al-btn-outline'
                        }`}
                      >
                        {r}
                      </button>
                    ))}
                  </div>
                  <button
                    type="submit"
                    className="al-btn-cream rounded-full px-4 h-9 text-xs font-semibold cursor-pointer"
                  >
                    Add
                  </button>
                </div>
              </form>
            )}

            <div className="space-y-2">
              {members.map((member) => (
                <div
                  key={member.id}
                  className="al-card-inner rounded-[18px] px-3.5 py-2.5 flex items-center justify-between gap-2.5"
                >
                  <div className="flex items-center gap-2.5 min-w-0">
                    <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] text-xs font-semibold shrink-0">
                      {member.name.slice(0, 2).toUpperCase()}
                    </span>
                    <div className="min-w-0">
                      <div className="text-xs font-semibold text-[#F5F2E8] truncate">
                        {member.name}
                      </div>
                      {member.email && (
                        <div className="text-[10.5px] text-[#A9B8AF] truncate">{member.email}</div>
                      )}
                    </div>
                  </div>
                  <div className="flex items-center gap-1.5 shrink-0">
                    <span
                      className={`rounded-full px-2.5 py-0.5 text-[10px] font-medium ${
                        member.role === 'Admin'
                          ? 'border border-[#38D36E]/60 bg-[#0B2A1C]/80 text-[#5AE08A]'
                          : member.role === 'Teacher'
                            ? 'border border-[#D9C293]/60 bg-[#222414]/60 text-[#EFE7D0]'
                            : 'al-chip'
                      }`}
                    >
                      {member.role}
                    </span>
                    {isAdminOrCoAdmin && onRemoveGroupMember && (
                      <button
                        type="button"
                        onClick={() => onRemoveGroupMember(openGroup.id, member.id)}
                        aria-label={`Remove ${member.name}`}
                        className="w-7 h-7 rounded-full border border-[#E57373]/45 bg-[#3C1C1C]/50 text-[#F07D7D] flex items-center justify-center cursor-pointer"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </section>

          {/* Exit / Join Group Action */}
          <section className="al-card rounded-[24px] p-4">
            {isJoined ? (
              <button
                type="button"
                onClick={() => setExitConfirmGroup(openGroup)}
                className="w-full h-11 rounded-full border border-[#E57373]/55 bg-[#3C1C1C]/65 text-[#F5B7B1] text-xs font-semibold inline-flex items-center justify-center gap-2 cursor-pointer"
              >
                <LogOut className="w-4 h-4" />
                <span>Exit Group</span>
              </button>
            ) : (
              <button
                type="button"
                onClick={() => onToggleJoin(openGroup.id)}
                className="w-full h-11 rounded-full al-btn-cream text-xs font-semibold inline-flex items-center justify-center gap-2 cursor-pointer"
              >
                <UserPlus className="w-4 h-4" />
                <span>Join Group</span>
              </button>
            )}
          </section>

          {exitConfirmGroup && (
            <ExitGroupModal
              group={exitConfirmGroup}
              onCancel={() => setExitConfirmGroup(null)}
              onConfirm={handleConfirmExitGroup}
            />
          )}
        </div>
      );
    }

    // Active WhatsApp Group Chat View
    return (
      <div className="space-y-3.5">
        <div className="al-card rounded-[24px] p-3 flex items-center justify-between gap-2">
          <div className="flex items-center gap-2.5 min-w-0 flex-1">
            <button
              type="button"
              onClick={() => setActiveGroupId(null)}
              aria-label="Back to Groups"
              className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer shrink-0"
            >
              <ArrowLeft className="w-4 h-4" />
            </button>

            <button
              type="button"
              onClick={() => setShowGroupInfo(true)}
              className="flex items-center gap-2.5 min-w-0 flex-1 text-left cursor-pointer"
            >
              <GroupAvatar group={openGroup} sizeClass="w-10 h-10" textClass="text-xs" />
              <div className="min-w-0">
                <div className="font-display text-sm font-semibold text-[#F5F2E8] truncate">
                  {openGroup.name}
                </div>
                <div className="text-[11px] text-[#A9B8AF] truncate">
                  {openGroup.membersCount} members • Tap for group info
                </div>
              </div>
            </button>
          </div>

          <div className="flex items-center gap-1.5 shrink-0">
            <button
              type="button"
              onClick={() => setShowGroupInfo(true)}
              aria-label="Group info"
              className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer"
            >
              <Info className="w-4 h-4" />
            </button>
            {isJoined ? (
              <button
                type="button"
                onClick={() => setExitConfirmGroup(openGroup)}
                className="rounded-full px-3 h-9 border border-[#E57373]/50 bg-[#3C1C1C]/55 text-[#F5B7B1] text-[11px] font-semibold inline-flex items-center gap-1 cursor-pointer"
              >
                <LogOut className="w-3.5 h-3.5" />
                <span>Exit</span>
              </button>
            ) : (
              <button
                type="button"
                onClick={() => onToggleJoin(openGroup.id)}
                className="rounded-full px-3.5 h-9 al-btn-cream text-[11px] font-semibold cursor-pointer"
              >
                Join
              </button>
            )}
          </div>
        </div>

        {/* Group Description Banner */}
        {openGroup.description && (
          <div
            onClick={() => setShowGroupInfo(true)}
            role="button"
            tabIndex={0}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') setShowGroupInfo(true);
            }}
            className="al-card-inner rounded-[18px] px-3.5 py-2.5 text-[11px] text-[#C8D4CC] flex items-center justify-between gap-2 cursor-pointer"
          >
            <span className="truncate">{openGroup.description}</span>
            <span className="text-[#EFE7D0] font-medium shrink-0">Info</span>
          </div>
        )}

        <div className="al-card rounded-[26px] p-4 flex flex-col min-h-[410px] justify-between gap-3">
          <div className="space-y-2.5 overflow-y-auto max-h-[340px] pr-0.5">
            {messages.map((msg) => (
              <div
                key={msg.id}
                className={`rounded-2xl p-3.5 ${
                  msg.role === 'Teacher'
                    ? 'bg-[#123727]/85 border border-[#EFE7D0]/35'
                    : 'al-card-inner'
                }`}
              >
                <div className="flex items-center justify-between text-[11px]">
                  <span className="font-semibold text-[#F5F2E8]">
                    {msg.sender} <span className="font-normal text-[#D9C293]">• {msg.role}</span>
                  </span>
                  <span className="text-[#A9B8AF]">{msg.timestamp}</span>
                </div>
                <p className="text-xs text-[#ECE9DE] mt-1 leading-relaxed">{msg.text}</p>
              </div>
            ))}
          </div>

          <form onSubmit={handleSend} className="flex gap-2 pt-2 border-t border-[#E2DBC4]/16">
            <input
              type="text"
              value={draft}
              onChange={(e) => setDraft(e.target.value)}
              placeholder={`Message ${openGroup.name}...`}
              className="flex-1 al-pill-row rounded-full px-3.5 h-11 text-xs text-[#F5F2E8] placeholder:text-[#9CB0A4] focus:outline-none"
            />
            <button
              type="submit"
              aria-label="Send message"
              className="w-11 h-11 rounded-full al-btn-cream flex items-center justify-center shrink-0 cursor-pointer"
            >
              <Send className="w-4 h-4" />
            </button>
          </form>
        </div>

        {exitConfirmGroup && (
          <ExitGroupModal
            group={exitConfirmGroup}
            onCancel={() => setExitConfirmGroup(null)}
            onConfirm={handleConfirmExitGroup}
          />
        )}
      </div>
    );
  }

  return (
    <div className="space-y-4 md:space-y-5">
      <div className="space-y-4 lg:space-y-0 lg:flex lg:items-center lg:justify-between lg:gap-4">
        <div className="al-pill-row rounded-full px-2.5 h-[50px] flex items-center gap-2.5 lg:w-[320px]">
          <span className="w-9 h-9 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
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

        <div className="space-y-3 md:space-y-0 md:flex md:items-center md:justify-between lg:justify-end md:gap-4">
          {/* Tabs: Groups | Discover | Live */}
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => setSubTab('groups')}
              className={`min-h-[38px] px-4 rounded-full text-xs font-medium cursor-pointer ${
                subTab === 'groups' ? 'al-btn-cream' : 'al-btn-outline'
              }`}
            >
              Groups ({myGroups.length})
            </button>
            <button
              type="button"
              onClick={() => setSubTab('discover')}
              className={`min-h-[38px] px-4 rounded-full text-xs font-medium cursor-pointer ${
                subTab === 'discover' ? 'al-btn-cream' : 'al-btn-outline'
              }`}
            >
              Discover ({discoverGroups.length})
            </button>
            <button
              type="button"
              onClick={() => setSubTab('live')}
              className={`min-h-[38px] px-4 rounded-full text-xs font-medium cursor-pointer ${
                subTab === 'live' ? 'al-btn-cream' : 'al-btn-outline'
              }`}
            >
              Live ({allowedLiveSessions.length})
            </button>
          </div>

          {/* Section Filter Row (Admin/Co-Admin sees All/Male/Female; Students/Teachers/HOD locked to own gender + Public) */}
          <div className="flex items-center gap-2">
            <span className="px-3 py-1.5 rounded-full bg-[#04170F]/80 text-[11px] font-medium text-[#C8D4CC]">
              Section:
            </span>
            {isAdminOrCoAdmin ? (
              (['All', 'Male', 'Female'] as const).map((sec) => (
                <button
                  key={sec}
                  type="button"
                  onClick={() => setSectionFilter(sec)}
                  className={`min-h-[34px] px-4 rounded-full text-xs font-medium cursor-pointer ${
                    sectionFilter === sec ? 'al-btn-cream' : 'al-btn-outline'
                  }`}
                >
                  {sec}
                </button>
              ))
            ) : (
              <span className="al-btn-cream min-h-[32px] px-3.5 rounded-full text-[11px] font-semibold inline-flex items-center">
                {userGender === 'Female' ? 'Female & Public' : 'Male & Public'}
              </span>
            )}
          </div>
        </div>
      </div>

      {/* Live Tab inside Classes (matches Screenshot 3 Live Classes cards) */}
      {subTab === 'live' ? (
        <div className="space-y-3.5 md:space-y-0 md:grid md:grid-cols-2 lg:grid-cols-3 md:gap-4">
          {filteredLive.length === 0 ? (
            <div className="al-card rounded-[24px] p-6 text-center text-xs text-[#A9B8AF] md:col-span-2 lg:col-span-3">
              No live classes scheduled for your section right now.
            </div>
          ) : (
            filteredLive.map((session) => {
              const reminderOn = registeredLiveIds.includes(session.id);
              const validMeetUrl = normalizeGoogleMeetUrl(session.meetLink);
              const isOngoing =
                Boolean(validMeetUrl) &&
                (session.status === 'Ongoing' || session.status === 'Live Now');
              const isPrivate = Boolean(session.isPrivate);
              const attendedCount = session.attendees?.length ?? 0;
              const statusLabel = session.status.toUpperCase();
              const sessionCode = session.groupId || session.roomCode.replace(/^MEET-/i, '');
              const cardNote = meetStatusNote?.id === session.id ? meetStatusNote : null;
              const showingAttach = attachMeetId === session.id;

              return (
                <article
                  key={session.id}
                  className="al-card rounded-[26px] p-4 space-y-3 flex flex-col justify-between"
                >
                  <div className="space-y-2.5">
                    <div className="flex items-start justify-between gap-2">
                      <div className="min-w-0">
                        <h3 className="font-display text-[15.5px] font-medium text-[#F5F2E8] truncate">
                          {session.title}
                        </h3>
                        <p className="text-[11.5px] text-[#A9B8AF] truncate mt-0.5">
                          {session.track}
                        </p>
                      </div>
                      <span
                        className={`rounded-full px-3 py-1 text-[10px] font-semibold tracking-wider shrink-0 ${
                          isOngoing ? 'al-btn-cream' : 'al-chip'
                        }`}
                      >
                        {statusLabel}
                      </span>
                    </div>

                    <div className="flex flex-wrap items-center gap-1.5">
                      <span
                        className={`rounded-full px-2.5 py-0.5 text-[10px] font-semibold border ${
                          isPrivate
                            ? 'border-[#D9C293]/65 text-[#EFE7D0] bg-[#1E2416]/70'
                            : 'border-[#38D36E]/60 text-[#5AE08A] bg-[#0B2A1C]/75'
                        }`}
                      >
                        {isPrivate ? 'PRIVATE' : 'PUBLIC'}
                      </span>
                      <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-medium">
                        {session.section}
                      </span>
                      {sessionCode && (
                        <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-mono-num">
                          ID: {sessionCode}
                        </span>
                      )}
                    </div>

                    <div className="space-y-1.5 text-[11.5px] text-[#C8D4CC] pt-0.5">
                      <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
                        <span className="inline-flex items-center gap-1.5">
                          <User className="w-3.5 h-3.5 text-[#EFE7D0] shrink-0" />
                          <span>{session.instructor}</span>
                        </span>
                        <span className="inline-flex items-center gap-1.5">
                          <Clock className="w-3.5 h-3.5 text-[#EFE7D0] shrink-0" />
                          <span>
                            {session.dayTime} • {session.durationMins || 45}m
                          </span>
                        </span>
                      </div>

                      <div className="flex items-center gap-1.5 text-[11px] text-[#6EE09B]">
                        {isPrivate ? (
                          <>
                            <Lock className="w-3.5 h-3.5 text-[#EFE7D0] shrink-0" />
                            <span>Private Meeting — Unlocked via your enrollment</span>
                          </>
                        ) : (
                          <>
                            <Globe className="w-3.5 h-3.5 text-[#5AE08A] shrink-0" />
                            <span>Public Meeting — Open for all signed-in learners</span>
                          </>
                        )}
                      </div>

                      {validMeetUrl ? (
                        <div className="text-[11px] text-[#EFE7D0] truncate">
                          Meet room: <span className="font-mono-num">{validMeetUrl.replace('https://', '')}</span>
                        </div>
                      ) : (
                        <div className="text-[11px] text-[#A9B8AF]">
                          {canManageMeet
                            ? `No Meet link attached yet (${OFFICIAL_WORKSPACE_EMAIL})`
                            : 'Waiting for teacher to start Google Meet'}
                        </div>
                      )}

                      {attendedCount > 0 && (
                        <div className="flex items-center gap-1.5 text-[11px] text-[#5AE08A]">
                          <CheckCircle2 className="w-3.5 h-3.5 shrink-0" />
                          <span>Auto-Attendance logged ({attendedCount} attended)</span>
                        </div>
                      )}
                    </div>

                    {cardNote && (
                      <div
                        className={`rounded-xl px-2.5 py-1.5 text-[10.5px] ${
                          cardNote.isError
                            ? 'border border-[#F07D7D]/45 bg-[#2A1111]/60 text-[#F5B7B1]'
                            : 'border border-[#38D36E]/45 bg-[#0A2C1D]/75 text-[#5AE08A]'
                        }`}
                      >
                        {cardNote.text}
                      </div>
                    )}

                    {canManageMeet && showingAttach && (
                      <div className="al-card-inner rounded-[16px] p-2.5 space-y-2">
                        <div className="flex items-center justify-between gap-2 text-[10.5px]">
                          <span className="text-[#EFE7D0]">Paste Meet URL</span>
                          <a
                            href={getCreateMeetFallbackUrl(OFFICIAL_WORKSPACE_EMAIL)}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="text-[#5AE08A] hover:underline"
                          >
                            meet.google.com/new ↗
                          </a>
                        </div>
                        <div className="flex items-center gap-1.5">
                          <input
                            type="url"
                            value={attachMeetDraft}
                            onChange={(e) => setAttachMeetDraft(e.target.value)}
                            placeholder="https://meet.google.com/abc-defg-hij"
                            className="flex-1 min-w-0 h-9 rounded-xl bg-[#041810] border border-[#E2DBC4]/35 px-2.5 text-[11px] font-mono-num text-[#F5F2E8] placeholder:text-[#8DA296] focus:outline-none focus:border-[#EFE7D0]"
                          />
                          <button
                            type="button"
                            onClick={() => {
                              const ok = onUpdateMeetLink?.(session.id, attachMeetDraft);
                              if (!ok) {
                                setMeetStatusNote({
                                  id: session.id,
                                  text: 'Enter a valid meet.google.com/abc-defg-hij link.',
                                  isError: true,
                                });
                              } else {
                                setAttachMeetId(null);
                                setAttachMeetDraft('');
                                setMeetStatusNote({
                                  id: session.id,
                                  text: 'Google Meet link saved.',
                                });
                              }
                            }}
                            className="al-btn-cream rounded-xl px-3 h-9 text-[11px] font-semibold cursor-pointer shrink-0"
                          >
                            Save
                          </button>
                        </div>
                      </div>
                    )}
                  </div>

                  <div className="space-y-2 pt-1">
                    <div className="flex items-center gap-2.5">
                      {validMeetUrl ? (
                        <a
                          href={validMeetUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                          onClick={() => onMarkAttendance?.(session.id)}
                          className="flex-1 al-btn-cream rounded-[16px] h-11 text-xs font-semibold inline-flex items-center justify-center gap-2"
                        >
                          <Video className="w-4 h-4" />
                          <span>Join Google Meet</span>
                        </a>
                      ) : canManageMeet ? (
                        <button
                          type="button"
                          disabled={creatingMeetId === session.id}
                          onClick={() => void handleCreateMeetForCard(session.id)}
                          className="flex-1 al-btn-cream rounded-[16px] h-11 text-xs font-semibold inline-flex items-center justify-center gap-2 cursor-pointer disabled:opacity-60"
                        >
                          <Video className="w-4 h-4" />
                          <span>
                            {creatingMeetId === session.id ? 'Creating Meet...' : 'Start Google Meet'}
                          </span>
                        </button>
                      ) : (
                        <button
                          type="button"
                          disabled
                          className="flex-1 al-btn-outline opacity-60 rounded-[16px] h-11 text-xs font-medium inline-flex items-center justify-center gap-2 cursor-not-allowed"
                        >
                          <Clock className="w-4 h-4" />
                          <span>Waiting for Host</span>
                        </button>
                      )}

                      <button
                        type="button"
                        onClick={() => onToggleLiveRegister(session.id)}
                        aria-label={reminderOn ? 'Disable class reminder' : 'Enable class reminder'}
                        className={`w-12 h-11 rounded-[16px] flex items-center justify-center shrink-0 cursor-pointer transition-colors ${
                          reminderOn
                            ? 'bg-[#EFE7D0]/22 border border-[#EFE7D0] text-[#EFE7D0]'
                            : 'al-btn-outline text-[#EFE7D0]'
                        }`}
                      >
                        {reminderOn ? (
                          <BellRing className="w-4 h-4" />
                        ) : (
                          <Bell className="w-4 h-4" />
                        )}
                      </button>
                    </div>

                    {canManageMeet && (
                      <div className="flex items-center justify-between text-[10.5px] px-1">
                        <button
                          type="button"
                          onClick={() => {
                            setAttachMeetId(showingAttach ? null : session.id);
                            setAttachMeetDraft(validMeetUrl || '');
                          }}
                          className="text-[#EFE7D0] hover:underline cursor-pointer"
                        >
                          {validMeetUrl ? 'Change Meet Link' : 'Paste Meet Link'}
                        </button>
                        <a
                          href={getCreateMeetFallbackUrl(OFFICIAL_WORKSPACE_EMAIL)}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="text-[#5AE08A] hover:underline"
                        >
                          New Meet ↗
                        </a>
                      </div>
                    )}
                  </div>
                </article>
              );
            })
          )}
        </div>
      ) : (
        <div className="space-y-3 md:space-y-0 md:grid md:grid-cols-2 md:gap-4">
          {filteredGroups.length === 0 ? (
            <div className="al-card rounded-[24px] p-6 text-center text-xs text-[#A9B8AF] md:col-span-2">
              No groups found for your section.
            </div>
          ) : (
            filteredGroups.map((group) => {
              const joined = joinedGroupIds.includes(group.id);
              const latestMessages = groupMessages[group.id] ?? group.initialMessages;
              const lastMsg = latestMessages[latestMessages.length - 1];
              return (
                <div
                  key={group.id}
                  onClick={() => {
                    setShowGroupInfo(false);
                    setActiveGroupId(group.id);
                  }}
                  role="button"
                  tabIndex={0}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' || e.key === ' ') {
                      e.preventDefault();
                      setShowGroupInfo(false);
                      setActiveGroupId(group.id);
                    }
                  }}
                  className="al-card rounded-[26px] p-3.5 flex items-center gap-3.5 hover:border-[#EFE7D0]/75 cursor-pointer"
                >
                  <div className="relative shrink-0">
                    <GroupAvatar group={group} sizeClass="w-12 h-12" textClass="text-xs" />
                    {group.onlineDot && (
                      <span className="absolute bottom-0 right-0 w-3 h-3 rounded-full bg-[#38D36E] border-2 border-[#03120C]" />
                    )}
                  </div>

                  <div className="flex-1 min-w-0 space-y-1">
                    <div className="flex items-center justify-between gap-2">
                      <div className="flex items-center gap-1 min-w-0">
                        <h3 className="font-display text-[15px] font-medium text-[#F5F2E8] truncate">
                          {group.name}
                        </h3>
                        {group.visibility === 'PRIVATE' && (
                          <Lock className="w-3 h-3 text-[#D9C293] shrink-0" />
                        )}
                      </div>
                      <span className="text-[11px] text-[#A9B8AF] shrink-0">
                        {lastMsg?.timestamp ?? group.timeLabel}
                      </span>
                    </div>

                    <div className="flex flex-wrap items-center gap-1">
                      <span
                        className={`rounded-full px-2 py-0.5 text-[9.5px] font-semibold border ${
                          group.visibility === 'PUBLIC'
                            ? 'border-[#38D36E]/60 text-[#38D36E] bg-[#0B2A1C]/70'
                            : 'border-[#D9C293]/60 text-[#D9C293] bg-[#222414]/60'
                        }`}
                      >
                        {group.visibility}
                      </span>
                      <span className="al-chip rounded-full px-2 py-0.5 text-[9.5px] font-medium">
                        {group.section}
                      </span>
                      <span className="al-chip rounded-full px-2 py-0.5 text-[9.5px] font-mono-num">
                        {group.code}
                      </span>
                    </div>

                    <div className="flex items-center justify-between gap-2">
                      <p className="text-xs text-[#C8D4CC] truncate">
                        {lastMsg?.text ?? group.previewText}
                      </p>
                      <div className="flex items-center gap-1.5 shrink-0">
                        {!joined && (
                          <button
                            type="button"
                            onClick={(e) => {
                              e.stopPropagation();
                              onToggleJoin(group.id);
                            }}
                            className="al-btn-cream rounded-full px-2.5 py-0.5 text-[10px] flex items-center gap-1 cursor-pointer"
                          >
                            <UserPlus className="w-3 h-3" />
                            <span>Join</span>
                          </button>
                        )}
                        <span className="al-chip rounded-full px-2 py-0.5 text-[11px] font-mono-num">
                          {group.membersCount}
                        </span>
                      </div>
                    </div>
                  </div>
                </div>
              );
            })
          )}
        </div>
      )}
    </div>
  );
}

function ExitGroupModal({
  group,
  onCancel,
  onConfirm,
}: {
  group: HalaqahGroup;
  onCancel: () => void;
  onConfirm: () => void;
}) {
  return (
    <div
      className="fixed inset-0 z-50 bg-[#010A06]/82 backdrop-blur-sm flex items-center justify-center p-4"
      role="dialog"
      aria-modal="true"
      aria-label="Exit Group Confirmation"
    >
      <div className="al-card rounded-[26px] p-5 w-full max-w-[348px] space-y-4 border border-[#E2DBC4]/50">
        <div className="flex items-start gap-3">
          <span className="w-10 h-10 rounded-full bg-[#3C1C1C]/75 border border-[#E57373]/50 flex items-center justify-center text-[#F07D7D] shrink-0">
            <LogOut className="w-4 h-4" />
          </span>
          <div className="space-y-1">
            <h3 className="font-display text-base font-semibold text-[#F5F2E8]">
              Exit “{group.name}”?
            </h3>
            <p className="text-xs text-[#B8C6BD] leading-relaxed">
              Are you sure you want to exit this WhatsApp-style Halaqah group? You can rejoin public
              groups anytime from Discover.
            </p>
          </div>
        </div>

        <div className="grid grid-cols-2 gap-2.5">
          <button
            type="button"
            onClick={onCancel}
            className="al-btn-outline rounded-full h-10 text-xs font-medium cursor-pointer"
          >
            Cancel
          </button>
          <button
            type="button"
            onClick={onConfirm}
            className="rounded-full h-10 bg-[#B93838] hover:bg-[#CF4444] text-[#FFF5F5] text-xs font-semibold cursor-pointer"
          >
            Exit Group
          </button>
        </div>
      </div>
    </div>
  );
}
