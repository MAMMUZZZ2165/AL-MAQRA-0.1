import { useEffect, useState } from 'react';
import {
  CheckCircle2,
  CreditCard,
  ExternalLink,
  FileSpreadsheet,
  FolderSync,
  RefreshCw,
  ShieldAlert,
  ShieldCheck,
  X,
} from 'lucide-react';
import { AlMaqraPersistedState } from '../hooks/useAlMaqraState';
import { OFFICIAL_WORKSPACE_EMAIL } from '../lib/firebase';
import {
  DriveSpreadsheetFile,
  MASTER_SPREADSHEET_TITLE,
  SHEET_CATEGORIES,
  SheetCategoryKey,
  buildRowsForCategory,
  listAcademySpreadsheets,
  syncAllIndividualSheetFiles,
  syncMasterAcademySpreadsheet,
  syncSingleCategorySheetFile,
} from '../lib/googleWorkspace';
import { RazorpayConfigInfo, fetchRazorpayConfig } from '../lib/razorpay';

interface WorkspaceSheetsHubProps {
  state: AlMaqraPersistedState;
  workspaceToken: string | null;
  workspaceEmail: string | null;
  onConnectWorkspaceHost: (
    preferredEmail?: string
  ) => Promise<{ email: string; accessToken: string }>;
}

type PendingConfirmation =
  | {
      kind: 'master';
      title: string;
      description: string;
      fileNames: string[];
      rowCount: number;
    }
  | {
      kind: 'single';
      categoryKey: SheetCategoryKey;
      title: string;
      description: string;
      fileNames: string[];
      rowCount: number;
    }
  | {
      kind: 'all_separate';
      title: string;
      description: string;
      fileNames: string[];
      rowCount: number;
    };

function GoogleLogoSvg() {
  return (
    <svg viewBox="0 0 48 48" className="w-4 h-4 shrink-0" aria-hidden="true">
      <path
        fill="#EA4335"
        d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"
      />
      <path
        fill="#4285F4"
        d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"
      />
      <path
        fill="#FBBC05"
        d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"
      />
      <path
        fill="#34A853"
        d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"
      />
    </svg>
  );
}

export function WorkspaceSheetsHub({
  state,
  workspaceToken,
  workspaceEmail,
  onConnectWorkspaceHost,
}: WorkspaceSheetsHubProps) {
  const [busyAction, setBusyAction] = useState<string | null>(null);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [masterSheetUrl, setMasterSheetUrl] = useState<string | null>(null);
  const [categoryUrls, setCategoryUrls] = useState<Partial<Record<SheetCategoryKey, string>>>({});
  const [driveFiles, setDriveFiles] = useState<DriveSpreadsheetFile[]>([]);
  const [pendingConfirm, setPendingConfirm] = useState<PendingConfirmation | null>(null);
  const [rzpConfig, setRzpConfig] = useState<RazorpayConfigInfo | null>(null);

  useEffect(() => {
    void fetchRazorpayConfig().then(setRzpConfig);
  }, []);

  const isOfficialAccount =
    workspaceEmail?.toLowerCase() === OFFICIAL_WORKSPACE_EMAIL.toLowerCase();

  const totalRecordCount = SHEET_CATEGORIES.reduce((sum, cat) => {
    const rows = buildRowsForCategory(cat.key, state);
    return sum + Math.max(0, rows.length - 1);
  }, 0);

  const ensureToken = async (): Promise<string> => {
    if (workspaceToken) return workspaceToken;
    const res = await onConnectWorkspaceHost(OFFICIAL_WORKSPACE_EMAIL);
    return res.accessToken;
  };

  const handleConnectClick = async () => {
    setBusyAction('connect');
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      const res = await onConnectWorkspaceHost(OFFICIAL_WORKSPACE_EMAIL);
      setStatusMessage(`Connected Google Meet & Sheets as ${res.email}.`);
      const files = await listAcademySpreadsheets(res.accessToken);
      setDriveFiles(files);
    } catch (err) {
      setErrorMessage(
        err instanceof Error ? err.message : 'Unable to connect Google Workspace account.'
      );
    } finally {
      setBusyAction(null);
    }
  };

  const handleRefreshDriveFiles = async () => {
    setBusyAction('list');
    setErrorMessage(null);
    try {
      const token = await ensureToken();
      const files = await listAcademySpreadsheets(token);
      setDriveFiles(files);
      setStatusMessage(`Found ${files.length} AL MAQRA Google Sheet file(s) in Drive.`);
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Failed to list Google Drive files.');
    } finally {
      setBusyAction(null);
    }
  };

  const executeConfirmedSync = async () => {
    if (!pendingConfirm) return;
    const job = pendingConfirm;
    setPendingConfirm(null);
    setBusyAction(job.kind === 'single' ? job.categoryKey : job.kind);
    setErrorMessage(null);
    setStatusMessage(null);

    try {
      const token = await ensureToken();
      if (job.kind === 'master') {
        const res = await syncMasterAcademySpreadsheet(token, state);
        setMasterSheetUrl(res.spreadsheetUrl);
        setStatusMessage(
          `Saved ${res.totalRows} record(s) across ${res.tabsSynced} tabs to "${res.title}".`
        );
      } else if (job.kind === 'single') {
        const res = await syncSingleCategorySheetFile(token, job.categoryKey, state);
        setCategoryUrls((prev) => ({ ...prev, [res.categoryKey]: res.spreadsheetUrl }));
        setStatusMessage(`Saved ${res.rowCount} record(s) to "${res.fileName}".`);
      } else {
        const list = await syncAllIndividualSheetFiles(token, state);
        const map: Partial<Record<SheetCategoryKey, string>> = {};
        for (const item of list) {
          map[item.categoryKey] = item.spreadsheetUrl;
        }
        setCategoryUrls((prev) => ({ ...prev, ...map }));
        setStatusMessage(`Saved all ${list.length} separate Google Sheet files to Drive.`);
      }
      const files = await listAcademySpreadsheets(token).catch(() => null);
      if (files) setDriveFiles(files);
    } catch (err) {
      setErrorMessage(
        err instanceof Error
          ? err.message
          : 'Google Sheets sync failed. Re-connect your Google account and try again.'
      );
    } finally {
      setBusyAction(null);
    }
  };

  return (
    <div className="space-y-4">
      {/* Account Connection & Razorpay Status */}
      <div className="space-y-3 lg:grid lg:grid-cols-12 lg:gap-4 lg:space-y-0">
        <section className="al-card rounded-[24px] p-4 md:p-5 space-y-3 lg:col-span-8">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div className="flex items-start gap-3 min-w-0">
              <span className="w-10 h-10 rounded-full al-icon-circle flex items-center justify-center text-[#EFE7D0] shrink-0">
                <FileSpreadsheet className="w-5 h-5" />
              </span>
              <div className="min-w-0">
                <h3 className="font-display text-[15px] font-medium text-[#F5F2E8]">
                  Google Sheets &amp; Meet Official Account
                </h3>
                <p className="text-[11px] text-[#A9B8AF] mt-0.5 leading-relaxed">
                  Target Host:{' '}
                  <span className="text-[#EFE7D0] font-medium">{OFFICIAL_WORKSPACE_EMAIL}</span> •
                  Save Logins, Admissions, Emails, Phone Numbers, Courses, Payments, Teachers &amp;
                  Groups directly into Google Sheets.
                </p>
              </div>
            </div>

            <span
              className={`rounded-full px-3 py-1 text-[10.5px] font-semibold shrink-0 ${
                workspaceToken && isOfficialAccount
                  ? 'border border-[#38D36E]/60 bg-[#0A2C1D]/80 text-[#5AE08A]'
                  : workspaceToken
                    ? 'border border-[#D9C293]/60 bg-[#232A19]/80 text-[#E6D4AA]'
                    : 'al-chip'
              }`}
            >
              {workspaceToken
                ? isOfficialAccount
                  ? 'Connected: Official Host ✓'
                  : `Connected: ${workspaceEmail}`
                : 'Not Connected'}
            </span>
          </div>

          <div className="flex flex-wrap items-center gap-2.5 pt-1">
            <button
              type="button"
              disabled={busyAction !== null}
              onClick={() => void handleConnectClick()}
              className="rounded-full bg-[#FFFFFF] text-[#1F1F1F] hover:bg-[#F5F2E8] px-4 h-10 text-xs font-semibold inline-flex items-center gap-2 shadow-sm cursor-pointer transition-colors"
            >
              <GoogleLogoSvg />
              <span>
                {busyAction === 'connect'
                  ? 'Connecting...'
                  : workspaceToken && isOfficialAccount
                    ? `Reconnect ${OFFICIAL_WORKSPACE_EMAIL}`
                    : `Sign in with Google (${OFFICIAL_WORKSPACE_EMAIL})`}
              </span>
            </button>

            {workspaceToken && (
              <button
                type="button"
                disabled={busyAction !== null}
                onClick={() => void handleRefreshDriveFiles()}
                className="al-btn-outline rounded-full px-3.5 h-10 text-xs font-medium inline-flex items-center gap-1.5 cursor-pointer"
              >
                <RefreshCw className={`w-3.5 h-3.5 ${busyAction === 'list' ? 'animate-spin' : ''}`} />
                <span>Refresh Saved Sheets</span>
              </button>
            )}
          </div>

          {workspaceToken && !isOfficialAccount && (
            <div className="rounded-[14px] border border-[#D9C293]/45 bg-[#232A19]/60 px-3.5 py-2 text-[11px] text-[#E6D4AA]">
              Currently signed in as <strong>{workspaceEmail}</strong>. To save sheets directly
              inside <strong>{OFFICIAL_WORKSPACE_EMAIL}</strong>&apos;s Google Drive, click the
              Google button above and choose <strong>{OFFICIAL_WORKSPACE_EMAIL}</strong>.
            </div>
          )}
        </section>

        {/* Razorpay Server Connection Status */}
        <section className="al-card rounded-[24px] p-4 md:p-5 space-y-2.5 lg:col-span-4">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <CreditCard className="w-4 h-4 text-[#EFE7D0]" />
              <h3 className="font-display text-[14px] font-medium text-[#F5F2E8]">
                Razorpay Gateway
              </h3>
            </div>
            <span
              className={`rounded-full px-2.5 py-0.5 text-[10px] font-semibold uppercase ${
                rzpConfig?.configured
                  ? 'border border-[#38D36E]/60 bg-[#0A2C1D]/80 text-[#5AE08A]'
                  : 'al-chip'
              }`}
            >
              {rzpConfig?.mode === 'live'
                ? 'LIVE'
                : rzpConfig?.mode === 'test'
                  ? 'TEST MODE'
                  : 'PREVIEW'}
            </span>
          </div>
          <p className="text-[11px] text-[#A9B8AF] leading-relaxed">
            {rzpConfig?.configured
              ? `Connected (${rzpConfig.keyId}) with server-side ${rzpConfig.hasSecret ? 'HMAC-SHA256 signature verification' : 'Checkout.js'}.`
              : 'Add RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET in Settings → Secrets to switch from Preview Checkout to real Razorpay charges.'}
          </p>
        </section>
      </div>

      {statusMessage && (
        <div className="rounded-[16px] border border-[#38D36E]/45 bg-[#09271A]/80 px-4 py-3 text-xs text-[#5AE08A] flex items-center gap-2">
          <CheckCircle2 className="w-4 h-4 shrink-0" />
          <span>{statusMessage}</span>
        </div>
      )}

      {errorMessage && (
        <div className="rounded-[16px] border border-[#F07D7D]/45 bg-[#2A1111]/70 px-4 py-3 text-xs text-[#F5B7B1] flex items-center gap-2">
          <ShieldAlert className="w-4 h-4 shrink-0" />
          <span>{errorMessage}</span>
        </div>
      )}

      {/* Master Workbook + All Separate Files Actions */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5">
        <div className="al-card rounded-[24px] p-4 space-y-3">
          <div className="flex items-start justify-between gap-2">
            <div>
              <h4 className="font-display text-sm font-semibold text-[#F5F2E8]">
                Master Academy Workbook (10 Tabs)
              </h4>
              <p className="text-[11px] text-[#A9B8AF] mt-0.5">
                Saves all {totalRecordCount} records across Logins, Admissions, Students, Courses,
                Payments, Teachers, Groups, Roles, Meet Classes &amp; Assessments in one workbook.
              </p>
            </div>
            <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-mono-num shrink-0">
              10 Tabs
            </span>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              disabled={busyAction !== null}
              onClick={() =>
                setPendingConfirm({
                  kind: 'master',
                  title: 'Save All Data to Master Google Sheet?',
                  description: `This will create or overwrite all 10 tabs inside "${MASTER_SPREADSHEET_TITLE}" in Google Drive (${workspaceEmail || OFFICIAL_WORKSPACE_EMAIL}).`,
                  fileNames: [MASTER_SPREADSHEET_TITLE],
                  rowCount: totalRecordCount,
                })
              }
              className="al-btn-cream rounded-full px-4 h-10 text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
            >
              <FolderSync className={`w-3.5 h-3.5 ${busyAction === 'master' ? 'animate-spin' : ''}`} />
              <span>
                {busyAction === 'master' ? 'Syncing Master Sheet...' : 'Sync Master Workbook'}
              </span>
            </button>

            {masterSheetUrl && (
              <a
                href={masterSheetUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="al-btn-outline rounded-full px-3.5 h-10 text-xs font-medium inline-flex items-center gap-1.5"
              >
                <ExternalLink className="w-3.5 h-3.5" />
                <span>Open Sheet</span>
              </a>
            )}
          </div>
        </div>

        <div className="al-card rounded-[24px] p-4 space-y-3">
          <div className="flex items-start justify-between gap-2">
            <div>
              <h4 className="font-display text-sm font-semibold text-[#F5F2E8]">
                Separate Google Sheet Files (Each Category)
              </h4>
              <p className="text-[11px] text-[#A9B8AF] mt-0.5">
                Creates or updates {SHEET_CATEGORIES.length} separate standalone Google Sheet files
                — one dedicated file per data category in Drive.
              </p>
            </div>
            <span className="al-chip rounded-full px-2.5 py-0.5 text-[10px] font-mono-num shrink-0">
              {SHEET_CATEGORIES.length} Files
            </span>
          </div>

          <button
            type="button"
            disabled={busyAction !== null}
            onClick={() =>
              setPendingConfirm({
                kind: 'all_separate',
                title: `Save All ${SHEET_CATEGORIES.length} Separate Google Sheet Files?`,
                description: `This will create or overwrite ${SHEET_CATEGORIES.length} separate Google Sheet files in Google Drive (${workspaceEmail || OFFICIAL_WORKSPACE_EMAIL}).`,
                fileNames: SHEET_CATEGORIES.map((c) => c.standaloneFileName),
                rowCount: totalRecordCount,
              })
            }
            className="al-btn-cream rounded-full px-4 h-10 text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
          >
            <FileSpreadsheet className="w-3.5 h-3.5" />
            <span>
              {busyAction === 'all_separate'
                ? 'Saving All Separate Files...'
                : `Save All ${SHEET_CATEGORIES.length} Separate Files`}
            </span>
          </button>
        </div>
      </div>

      {/* Individual File Cards */}
      <section className="space-y-2.5">
        <h4 className="font-display text-sm font-medium text-[#F5F2E8] px-1">
          Individual Data Files ({SHEET_CATEGORIES.length})
        </h4>

        <div className="space-y-2.5 md:grid md:grid-cols-2 lg:grid-cols-3 md:gap-3 md:space-y-0">
          {SHEET_CATEGORIES.map((cat) => {
            const rows = buildRowsForCategory(cat.key, state);
            const count = Math.max(0, rows.length - 1);
            const savedUrl =
              categoryUrls[cat.key] ||
              driveFiles.find((f) => f.name === cat.standaloneFileName)?.webViewLink;

            return (
              <div key={cat.key} className="al-card rounded-[20px] p-3.5 flex flex-col justify-between gap-2.5">
                <div>
                  <div className="flex items-start justify-between gap-2">
                    <div className="text-xs font-semibold text-[#F5F2E8]">
                      {cat.standaloneFileName}
                    </div>
                    <span className="al-chip rounded-full px-2 py-0.5 font-mono-num text-[10px] shrink-0">
                      {count} rows
                    </span>
                  </div>
                  <p className="text-[10.5px] text-[#A9B8AF] mt-1 leading-relaxed">
                    {cat.description}
                  </p>
                </div>

                <div className="flex items-center gap-2 pt-1">
                  <button
                    type="button"
                    disabled={busyAction !== null}
                    onClick={() =>
                      setPendingConfirm({
                        kind: 'single',
                        categoryKey: cat.key,
                        title: `Save "${cat.standaloneFileName}" to Google Sheets?`,
                        description: `This will create or update "${cat.standaloneFileName}" with ${count} data row(s) in Google Drive (${workspaceEmail || OFFICIAL_WORKSPACE_EMAIL}).`,
                        fileNames: [cat.standaloneFileName],
                        rowCount: count,
                      })
                    }
                    className="al-btn-cream rounded-full px-3 h-8 text-[11px] font-semibold cursor-pointer"
                  >
                    {busyAction === cat.key ? 'Saving...' : 'Save File'}
                  </button>

                  {savedUrl && (
                    <a
                      href={savedUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="al-btn-outline rounded-full px-3 h-8 text-[11px] font-medium inline-flex items-center gap-1"
                    >
                      <ExternalLink className="w-3 h-3" />
                      <span>Open</span>
                    </a>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      </section>

      {/* Drive File History */}
      {driveFiles.length > 0 && (
        <section className="al-card rounded-[24px] p-4 space-y-2.5">
          <div className="flex items-center justify-between">
            <h4 className="font-display text-sm font-medium text-[#F5F2E8]">
              Saved AL MAQRA Google Sheets in Drive ({driveFiles.length})
            </h4>
          </div>
          <div className="divide-y divide-[#E2DBC4]/16">
            {driveFiles.map((file) => (
              <div key={file.id} className="py-2.5 flex items-center justify-between gap-2">
                <div className="min-w-0">
                  <div className="text-xs font-medium text-[#F5F2E8] truncate">{file.name}</div>
                  {file.modifiedTime && (
                    <div className="text-[10px] text-[#9CB0A4]">
                      Updated {new Date(file.modifiedTime).toLocaleString()}
                    </div>
                  )}
                </div>
                <a
                  href={file.webViewLink}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="al-btn-outline rounded-full px-3 h-8 text-[11px] font-medium inline-flex items-center gap-1 shrink-0"
                >
                  <ExternalLink className="w-3 h-3" />
                  <span>Open</span>
                </a>
              </div>
            ))}
          </div>
        </section>
      )}

      {/* Mandatory Explicit Confirmation Modal before writing to Google Sheets / Drive */}
      {pendingConfirm && (
        <div
          className="fixed inset-0 z-50 bg-[#010A06]/82 backdrop-blur-sm flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
        >
          <div className="al-card rounded-[26px] overflow-hidden w-full max-w-[390px] border border-[#E2DBC4]/55">
            <div className="bg-[#051B12] px-4 py-3.5 flex items-center justify-between gap-2 border-b border-[#E2DBC4]/18">
              <div className="flex items-center gap-2 min-w-0">
                <ShieldCheck className="w-4 h-4 text-[#EFE7D0] shrink-0" />
                <h4 className="font-display text-sm font-semibold text-[#F5F2E8] truncate">
                  Confirm Google Sheets Update
                </h4>
              </div>
              <button
                type="button"
                onClick={() => setPendingConfirm(null)}
                aria-label="Cancel sync"
                className="p-1 text-[#EFE7D0] cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="p-4 space-y-3 bg-[#082015]/95">
              <div className="text-sm font-medium text-[#F5F2E8]">{pendingConfirm.title}</div>
              <p className="text-xs text-[#C8D4CC] leading-relaxed">{pendingConfirm.description}</p>

              <div className="al-card-inner rounded-[16px] p-3 space-y-1 max-h-[140px] overflow-y-auto">
                <div className="text-[10.5px] font-semibold text-[#EFE7D0]">
                  Affected File(s) ({pendingConfirm.fileNames.length}) • {pendingConfirm.rowCount}{' '}
                  record(s):
                </div>
                {pendingConfirm.fileNames.map((name) => (
                  <div key={name} className="text-[11px] text-[#A9B8AF] truncate">
                    • {name}
                  </div>
                ))}
              </div>

              <div className="grid grid-cols-2 gap-2.5 pt-1">
                <button
                  type="button"
                  onClick={() => setPendingConfirm(null)}
                  className="al-btn-outline rounded-full h-10 text-xs font-medium cursor-pointer"
                >
                  Cancel
                </button>
                <button
                  type="button"
                  onClick={() => void executeConfirmedSync()}
                  className="al-btn-cream rounded-full h-10 text-xs font-semibold cursor-pointer"
                >
                  Confirm &amp; Save
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
