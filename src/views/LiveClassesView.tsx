import { useMemo, useState } from 'react';
import {
  ArrowLeft,
  Bell,
  BellRing,
  CheckCircle2,
  Clock,
  ExternalLink,
  Globe,
  Link2,
  Loader2,
  Lock,
  User,
  Video,
} from 'lucide-react';
import { LIVE_SESSIONS, LiveSessionItem } from '../data/catalog';
import { clearWorkspaceToken, OFFICIAL_WORKSPACE_EMAIL } from '../lib/firebase';
import {
  createGoogleMeetSpace,
  getCreateMeetFallbackUrl,
  normalizeGoogleMeetUrl,
} from '../lib/googleWorkspace';
import { canViewSection } from '../lib/sectionVisibility';

interface LiveClassesViewProps {
  sessions?: LiveSessionItem[];
  registeredLiveIds: string[];
  userGender: string;
  isAdminOrCoAdmin: boolean;
  isStaff?: boolean;
  workspaceToken?: string | null;
  onConnectWorkspaceHost?: (preferredEmail?: string) => Promise<{ email: string; accessToken: string }>;
  onUpdateMeetLink?: (sessionId: string, meetLink: string) => boolean;
  onToggleRegister: (sessionId: string) => void;
  onMarkAttendance?: (sessionId: string) => void;
  onBack?: () => void;
}

type SectionFilter = 'All' | 'Male' | 'Female';

export function LiveClassesView({
  sessions = LIVE_SESSIONS,
  registeredLiveIds,
  userGender,
  isAdminOrCoAdmin,
  isStaff = false,
  workspaceToken = null,
  onConnectWorkspaceHost,
  onUpdateMeetLink,
  onToggleRegister,
  onMarkAttendance,
  onBack,
}: LiveClassesViewProps) {
  const [sectionFilter, setSectionFilter] = useState<SectionFilter>('All');
  const [creatingForId, setCreatingForId] = useState<string | null>(null);
  const [attachSessionId, setAttachSessionId] = useState<string | null>(null);
  const [attachDraft, setAttachDraft] = useState('');
  const [meetNotice, setMeetNotice] = useState<{ id: string; text: string; isError?: boolean } | null>(
    null
  );

  const canManageMeet = isAdminOrCoAdmin || isStaff;

  const handleGenerateRealMeet = async (sessionId: string) => {
    setCreatingForId(sessionId);
    setMeetNotice(null);
    try {
      let token = workspaceToken;
      if (!token && onConnectWorkspaceHost) {
        const res = await onConnectWorkspaceHost(OFFICIAL_WORKSPACE_EMAIL);
        token = res.accessToken;
      }
      if (!token) {
        setMeetNotice({
          id: sessionId,
          text: `Connect ${OFFICIAL_WORKSPACE_EMAIL} or paste a meet.google.com link below.`,
          isError: true,
        });
        setAttachSessionId(sessionId);
        return;
      }
      try {
        const created = await createGoogleMeetSpace(token);
        onUpdateMeetLink?.(sessionId, created.meetingUri);
        setMeetNotice({
          id: sessionId,
          text: `Live Google Meet created: ${created.meetingCode}`,
        });
      } catch {
        // Retry once with a fresh OAuth token in case cached token expired
        if (onConnectWorkspaceHost) {
          clearWorkspaceToken();
          const refreshed = await onConnectWorkspaceHost(OFFICIAL_WORKSPACE_EMAIL);
          const created = await createGoogleMeetSpace(refreshed.accessToken);
          onUpdateMeetLink?.(sessionId, created.meetingUri);
          setMeetNotice({
            id: sessionId,
            text: `Live Google Meet created: ${created.meetingCode}`,
          });
        } else {
          throw new Error('Meet API authorization expired. Paste a link from meet.google.com/new.');
        }
      }
    } catch (err) {
      setMeetNotice({
        id: sessionId,
        text:
          err instanceof Error
            ? `${err.message} — You can also tap "New Meet" and paste the link.`
            : 'Unable to auto-create Meet room. Tap "New Meet" and paste the link.',
        isError: true,
      });
      setAttachSessionId(sessionId);
    } finally {
      setCreatingForId(null);
    }
  };

  const handleSaveManualMeet = (sessionId: string) => {
    const normalized = normalizeGoogleMeetUrl(attachDraft);
    if (!normalized) {
      setMeetNotice({
        id: sessionId,
        text: 'Enter a real Google Meet link like https://meet.google.com/abc-defg-hij',
        isError: true,
      });
      return;
    }
    onUpdateMeetLink?.(sessionId, normalized);
    setAttachSessionId(null);
    setAttachDraft('');
    setMeetNotice({
      id: sessionId,
      text: `Google Meet room attached: ${normalized.split('/').pop()}`,
    });
  };

  const visibleSessions = useMemo(() => {
    return sessions.filter((session) => {
      if (!canViewSection(session.section, userGender, isAdminOrCoAdmin)) {
        return false;
      }
      if (!isAdminOrCoAdmin || sectionFilter === 'All') return true;
      if (sectionFilter === 'Male') {
        return session.section === 'MALE' || session.section === 'MALE & FEMALE';
      }
      return session.section === 'FEMALE' || session.section === 'MALE & FEMALE';
    });
  }, [sessions, userGender, isAdminOrCoAdmin, sectionFilter]);

  return (
    <div className="space-y-4">
      {/* Header Row & Section Filter Bar */}
      <div className="space-y-3">
        {onBack && (
          <div className="flex items-center gap-3 md:hidden">
            <button
              type="button"
              onClick={onBack}
              aria-label="Back"
              className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] cursor-pointer shrink-0"
            >
              <ArrowLeft className="w-4 h-4" />
            </button>
            <h2 className="font-display text-[17px] font-medium text-[#F5F2E8]">Live Classes</h2>
          </div>
        )}

        <div className="flex flex-wrap items-center gap-2">
          <span className="text-xs font-medium text-[#C8D4CC] pr-0.5">Section:</span>
          {isAdminOrCoAdmin ? (
            (['All', 'Male', 'Female'] as const).map((sec) => (
              <button
                key={sec}
                type="button"
                onClick={() => setSectionFilter(sec)}
                className={`min-h-[34px] px-4 rounded-full text-xs font-medium cursor-pointer transition-colors ${
                  sectionFilter === sec ? 'al-btn-cream' : 'al-btn-outline'
                }`}
              >
                {sec}
              </button>
            ))
          ) : (
            <span className="al-btn-cream min-h-[32px] px-4 rounded-full text-[11px] font-semibold inline-flex items-center">
              {userGender === 'Female' ? 'Female & Public Meetings' : 'Male & Public Meetings'}
            </span>
          )}
        </div>
      </div>

      {/* Live Class Cards */}
      {visibleSessions.length === 0 ? (
        <div className="al-card rounded-[26px] p-6 text-center text-xs text-[#A9B8AF]">
          No live Google Meet classes scheduled for your section right now.
        </div>
      ) : (
        <div className="space-y-3.5 md:space-y-0 md:grid md:grid-cols-2 lg:grid-cols-3 md:gap-4">
          {visibleSessions.map((session) => {
            const reminderEnabled = registeredLiveIds.includes(session.id);
            const validMeetUrl = normalizeGoogleMeetUrl(session.meetLink);
            const isOngoing =
              Boolean(validMeetUrl) &&
              (session.status === 'Ongoing' || session.status === 'Live Now');
            const isPrivate = Boolean(session.isPrivate);
            const attendedCount = session.attendees?.length ?? 0;
            const statusLabel = session.status.toUpperCase();
            const sessionCode = session.groupId || session.roomCode.replace(/^MEET-/i, '');
            const isBusy = creatingForId === session.id;
            const showingAttach = attachSessionId === session.id;
            const cardNotice = meetNotice?.id === session.id ? meetNotice : null;

            return (
              <article
                key={session.id}
                className="al-card rounded-[26px] p-4 md:p-5 space-y-3 flex flex-col justify-between"
              >
                <div className="space-y-2.5">
                  {/* Title + Status Pill */}
                  <div className="flex items-start justify-between gap-2.5">
                    <div className="min-w-0">
                      <h3 className="font-display text-[16px] font-medium text-[#F5F2E8] truncate">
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

                  {/* Chips: PRIVATE/PUBLIC • SECTION • ID */}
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

                  {/* Instructor + Time + Duration */}
                  <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-[11.5px] text-[#DCE5DF] pt-0.5">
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

                  {/* Privacy Description */}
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

                  {/* Verified Google Meet Link Indicator */}
                  {validMeetUrl ? (
                    <div className="text-[11px] text-[#EFE7D0] truncate">
                      Google Meet ready: <span className="font-mono-num">{validMeetUrl.replace('https://', '')}</span>
                    </div>
                  ) : (
                    <div className="text-[11px] text-[#A9B8AF]">
                      {canManageMeet
                        ? `No Google Meet room linked yet (${OFFICIAL_WORKSPACE_EMAIL})`
                        : 'Waiting for teacher to start Google Meet room'}
                    </div>
                  )}

                  {/* Auto-Attendance Logged */}
                  {attendedCount > 0 && (
                    <div className="flex items-center gap-1.5 text-[11px] text-[#5AE08A]">
                      <CheckCircle2 className="w-3.5 h-3.5 shrink-0" />
                      <span>Auto-Attendance logged ({attendedCount} attended)</span>
                    </div>
                  )}

                  {cardNotice && (
                    <div
                      className={`rounded-xl px-3 py-1.5 text-[10.5px] ${
                        cardNotice.isError
                          ? 'border border-[#F07D7D]/45 bg-[#2A1111]/60 text-[#F5B7B1]'
                          : 'border border-[#38D36E]/45 bg-[#0A2C1D]/75 text-[#5AE08A]'
                      }`}
                    >
                      {cardNotice.text}
                    </div>
                  )}

                  {/* Staff Inline Paste / Attach Meet Link Box */}
                  {canManageMeet && showingAttach && (
                    <div className="al-card-inner rounded-[16px] p-2.5 space-y-2">
                      <div className="flex items-center justify-between gap-2">
                        <span className="text-[10.5px] text-[#EFE7D0] font-medium">
                          Paste real Meet URL
                        </span>
                        <a
                          href={getCreateMeetFallbackUrl(OFFICIAL_WORKSPACE_EMAIL)}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="text-[10.5px] text-[#5AE08A] hover:underline inline-flex items-center gap-1"
                        >
                          <span>Open meet.google.com/new</span>
                          <ExternalLink className="w-3 h-3" />
                        </a>
                      </div>
                      <div className="flex items-center gap-1.5">
                        <input
                          type="url"
                          value={attachDraft}
                          onChange={(e) => setAttachDraft(e.target.value)}
                          placeholder="https://meet.google.com/abc-defg-hij"
                          className="flex-1 min-w-0 h-9 rounded-xl bg-[#041810] border border-[#E2DBC4]/35 px-2.5 text-[11px] font-mono-num text-[#F5F2E8] placeholder:text-[#8DA296] focus:outline-none focus:border-[#EFE7D0]"
                        />
                        <button
                          type="button"
                          onClick={() => handleSaveManualMeet(session.id)}
                          className="al-btn-cream rounded-xl px-3 h-9 text-[11px] font-semibold cursor-pointer shrink-0"
                        >
                          Save
                        </button>
                      </div>
                    </div>
                  )}
                </div>

                {/* Bottom Action Row */}
                <div className="space-y-2 pt-1">
                  <div className="flex items-center gap-2.5">
                    {validMeetUrl ? (
                      <a
                        href={validMeetUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        onClick={() => onMarkAttendance?.(session.id)}
                        className="flex-1 al-btn-cream rounded-[16px] h-12 text-[13px] font-semibold inline-flex items-center justify-center gap-2"
                      >
                        <Video className="w-4 h-4" />
                        <span>Join Google Meet</span>
                      </a>
                    ) : canManageMeet ? (
                      <button
                        type="button"
                        disabled={isBusy}
                        onClick={() => void handleGenerateRealMeet(session.id)}
                        className="flex-1 al-btn-cream rounded-[16px] h-12 text-[12.5px] font-semibold inline-flex items-center justify-center gap-2 cursor-pointer disabled:opacity-60"
                      >
                        {isBusy ? (
                          <Loader2 className="w-4 h-4 animate-spin" />
                        ) : (
                          <Video className="w-4 h-4" />
                        )}
                        <span>{isBusy ? 'Creating Meet...' : 'Start Google Meet'}</span>
                      </button>
                    ) : (
                      <button
                        type="button"
                        disabled
                        className="flex-1 al-btn-outline opacity-60 rounded-[16px] h-12 text-[12px] font-medium inline-flex items-center justify-center gap-2 cursor-not-allowed"
                      >
                        <Clock className="w-4 h-4" />
                        <span>Waiting for Host</span>
                      </button>
                    )}

                    <button
                      type="button"
                      onClick={() => onToggleRegister(session.id)}
                      aria-label={
                        reminderEnabled ? 'Disable class reminder' : 'Enable class reminder'
                      }
                      className={`w-14 h-12 rounded-[16px] flex items-center justify-center shrink-0 cursor-pointer transition-colors ${
                        reminderEnabled
                          ? 'bg-[#EFE7D0]/22 border border-[#EFE7D0] text-[#EFE7D0]'
                          : 'al-btn-outline text-[#EFE7D0]'
                      }`}
                    >
                      {reminderEnabled ? (
                        <BellRing className="w-4 h-4" />
                      ) : (
                        <Bell className="w-4 h-4" />
                      )}
                    </button>
                  </div>

                  {canManageMeet && (
                    <div className="flex items-center justify-between gap-2 text-[10.5px] text-[#A9B8AF] px-1">
                      <button
                        type="button"
                        onClick={() => {
                          setAttachSessionId(showingAttach ? null : session.id);
                          setAttachDraft(validMeetUrl || '');
                        }}
                        className="inline-flex items-center gap-1 text-[#EFE7D0] hover:underline cursor-pointer"
                      >
                        <Link2 className="w-3 h-3" />
                        <span>{validMeetUrl ? 'Change Meet Link' : 'Paste Meet Link'}</span>
                      </button>
                      <a
                        href={getCreateMeetFallbackUrl(OFFICIAL_WORKSPACE_EMAIL)}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="inline-flex items-center gap-1 text-[#5AE08A] hover:underline"
                      >
                        <span>New Meet</span>
                        <ExternalLink className="w-3 h-3" />
                      </a>
                    </div>
                  )}
                </div>
              </article>
            );
          })}
        </div>
      )}
    </div>
  );
}
