import { AlMaqraPersistedState } from '../hooks/useAlMaqraState';
import { OFFICIAL_WORKSPACE_EMAIL } from './firebase';

export interface GoogleMeetSpaceResult {
  name: string;
  meetingUri: string;
  meetingCode: string;
  accessType: string;
}

export interface DriveSpreadsheetFile {
  id: string;
  name: string;
  webViewLink: string;
  modifiedTime?: string;
}

export type SheetCategoryKey =
  | 'logins'
  | 'admissions'
  | 'students'
  | 'courses'
  | 'payments'
  | 'teachers'
  | 'groups'
  | 'staff'
  | 'live_classes'
  | 'assessments';

export interface SheetCategoryDefinition {
  key: SheetCategoryKey;
  tabTitle: string;
  standaloneFileName: string;
  description: string;
}

export const SHEET_CATEGORIES: SheetCategoryDefinition[] = [
  {
    key: 'logins',
    tabTitle: 'Logins',
    standaloneFileName: 'AL MAQRA - Logins & Emails',
    description: 'User sign-ins, emails, phone numbers, roles, and timestamps',
  },
  {
    key: 'admissions',
    tabTitle: 'Admissions',
    standaloneFileName: 'AL MAQRA - Admissions & Enrollments',
    description: 'Course admissions, student phone numbers, timings, fees, and Razorpay IDs',
  },
  {
    key: 'students',
    tabTitle: 'Students',
    standaloneFileName: 'AL MAQRA - Students Directory',
    description: 'All students with emails, WhatsApp numbers, gender, country, and Juz progress',
  },
  {
    key: 'courses',
    tabTitle: 'Courses',
    standaloneFileName: 'AL MAQRA - Courses Catalog',
    description: 'Course titles, instructors, schedules, group and 1-on-1 monthly fees',
  },
  {
    key: 'payments',
    tabTitle: 'Payments',
    standaloneFileName: 'AL MAQRA - Razorpay Payments',
    description: 'All Razorpay course fees and Sadaqah Jariyah donations with payment IDs',
  },
  {
    key: 'teachers',
    tabTitle: 'Teachers',
    standaloneFileName: 'AL MAQRA - Teachers & HOD',
    description: 'Faculty directory, HODs, emails, specialties, and experience',
  },
  {
    key: 'groups',
    tabTitle: 'Groups',
    standaloneFileName: 'AL MAQRA - Halaqah Groups',
    description: 'Halaqah groups, group IDs, assigned teachers, schedules, and visibility',
  },
  {
    key: 'staff',
    tabTitle: 'Staff_Roles',
    standaloneFileName: 'AL MAQRA - Admin CoAdmin HOD Roles',
    description: 'Primary Admin, Co-Admin, HOD, and Teacher role assignments',
  },
  {
    key: 'live_classes',
    tabTitle: 'Live_Classes',
    standaloneFileName: 'AL MAQRA - Google Meet Live Classes',
    description: 'Scheduled Google Meet links, host email, group IDs, and attendance lists',
  },
  {
    key: 'assessments',
    tabTitle: 'Assessments',
    standaloneFileName: 'AL MAQRA - Student Assessments',
    description: 'Teacher Tajweed & Hifz evaluations, scores, and level placements',
  },
];

export const MASTER_SPREADSHEET_TITLE = `AL MAQRA Academy - Master Database (${OFFICIAL_WORKSPACE_EMAIL})`;

function safeCell(value: unknown): string {
  const raw = value == null ? '' : String(value);
  return raw.slice(0, 4000);
}

export function buildRowsForCategory(
  category: SheetCategoryKey,
  state: AlMaqraPersistedState
): string[][] {
  switch (category) {
    case 'logins':
      return [
        ['Login Timestamp', 'Full Name', 'Email', 'Phone Number', 'Role', 'Country', 'Provider', 'Host Target'],
        ...state.loginHistory.map((item) => [
          safeCell(item.loggedInAt),
          safeCell(item.name),
          safeCell(item.email),
          safeCell(item.phone),
          safeCell(item.role),
          safeCell(item.country),
          safeCell(item.provider),
          OFFICIAL_WORKSPACE_EMAIL,
        ]),
      ];

    case 'admissions':
      return [
        [
          'Enrolled Date',
          'Student Name',
          'Email',
          'WhatsApp / Phone',
          'Course Title',
          'Plan Type',
          'Level',
          'Preferred Timing',
          'Fee (INR)',
          'Razorpay Payment ID',
          'Notes',
        ],
        ...state.enrollments.map((enr) => {
          const course = state.courses.find((c) => c.id === enr.courseId);
          return [
            safeCell(enr.enrolledAt),
            safeCell(enr.studentName || state.profile.name),
            safeCell(enr.studentEmail || state.profile.email),
            safeCell(enr.studentPhone || state.profile.phone),
            safeCell(course?.title || enr.courseId),
            safeCell(enr.planType),
            safeCell(enr.level || 'Beginner'),
            safeCell(enr.preferredTiming || ''),
            safeCell(enr.amountInr ?? 0),
            safeCell(enr.razorpayPaymentId || 'FREE_TRIAL'),
            safeCell(enr.notes || ''),
          ];
        }),
      ];

    case 'students':
      return [
        ['Student ID', 'Full Name', 'Email', 'Phone Number', 'Country', 'Gender', 'Juz Completed', 'Group Code', 'Status'],
        ...state.studentsRoster.map((s) => [
          safeCell(s.id),
          safeCell(s.name),
          safeCell(s.email),
          safeCell(s.phone),
          safeCell(s.country),
          safeCell(s.gender),
          safeCell(`${s.juzDone}/30`),
          safeCell(s.groupCode),
          safeCell(s.status),
        ]),
      ];

    case 'courses':
      return [
        ['Course ID', 'Course Title', 'Category', 'Mode', 'Level', 'Duration', 'Schedule', 'Instructor', 'Group Fee (INR)', 'Individual Fee (INR)'],
        ...state.courses.map((c) => [
          safeCell(c.id),
          safeCell(c.title),
          safeCell(c.category),
          safeCell(c.mode),
          safeCell(c.level),
          safeCell(c.duration),
          safeCell(c.schedule),
          safeCell(c.instructor),
          safeCell(c.groupFeeInr),
          safeCell(c.individualFeeInr ?? 'N/A'),
        ]),
      ];

    case 'payments':
      return [
        ['Date', 'Payment ID', 'Student / Donor Name', 'Course / Purpose', 'Amount (INR)', 'Method', 'Status'],
        ...state.payments.map((p) => [
          safeCell(p.date),
          safeCell(p.paymentId),
          safeCell(p.studentName),
          safeCell(p.courseTitle),
          safeCell(p.amountInr),
          safeCell(p.method),
          safeCell(p.status.toUpperCase()),
        ]),
      ];

    case 'teachers':
      return [
        ['Teacher ID', 'Name', 'Email', 'Title / Role', 'Specialty', 'Experience', 'Bio'],
        ...state.teachers.map((t) => [
          safeCell(t.id),
          safeCell(t.name),
          safeCell(t.email || ''),
          safeCell(t.role),
          safeCell(t.specialty),
          safeCell(t.experience),
          safeCell(t.bio),
        ]),
      ];

    case 'groups':
      return [
        ['Group Code', 'Group Name', 'Teacher', 'Visibility', 'Section', 'Schedule', 'Members', 'Description'],
        ...state.groups.map((g) => [
          safeCell(g.code),
          safeCell(g.name),
          safeCell(g.teacher),
          safeCell(g.visibility),
          safeCell(g.section),
          safeCell(g.schedule),
          safeCell(g.membersCount),
          safeCell(g.description),
        ]),
      ];

    case 'staff':
      return [
        ['Name', 'Email', 'Role', 'Specialization', 'Active'],
        ...state.staffRoles.map((r) => [
          safeCell(r.name),
          safeCell(r.email),
          safeCell(r.role.toUpperCase()),
          safeCell(r.specialization || ''),
          safeCell(r.active ? 'YES' : 'NO'),
        ]),
      ];

    case 'live_classes':
      return [
        ['Title', 'Instructor', 'Host Email', 'Course', 'Schedule', 'Duration (min)', 'Group ID', 'Section', 'Private', 'Status', 'Google Meet URI', 'Attendees'],
        ...state.liveSessions.map((l) => [
          safeCell(l.title),
          safeCell(l.instructor),
          safeCell(l.teacherEmail || OFFICIAL_WORKSPACE_EMAIL),
          safeCell(l.track),
          safeCell(l.dayTime),
          safeCell(l.durationMins ?? 45),
          safeCell(l.groupId || '0100'),
          safeCell(l.section),
          safeCell(l.isPrivate ? 'PRIVATE' : 'PUBLIC'),
          safeCell(l.status),
          safeCell(l.meetLink || ''),
          safeCell((l.attendees ?? []).join(', ')),
        ]),
      ];

    case 'assessments':
      return [
        ['Date', 'Student Name', 'Assessed For', 'Recommended Course', 'Assigned Level', 'Score %', 'Teacher', 'Remarks'],
        ...state.assessments.map((a) => [
          safeCell(a.recordedAt),
          safeCell(a.studentName),
          safeCell(a.assessedFor),
          safeCell(a.recommendedCourse),
          safeCell(a.assignedLevel),
          safeCell(a.scorePercent),
          safeCell(a.teacherName),
          safeCell(a.remarks),
        ]),
      ];
  }
}

async function googleFetchJson<T>(url: string, accessToken: string, init?: RequestInit): Promise<T> {
  const res = await fetch(url, {
    ...init,
    headers: {
      Authorization: `Bearer ${accessToken}`,
      'Content-Type': 'application/json',
      ...(init?.headers ?? {}),
    },
  });
  const text = await res.text();
  let json: unknown = {};
  try {
    json = text ? JSON.parse(text) : {};
  } catch {
    json = { error: { message: text } };
  }
  if (!res.ok) {
    const errObj = json as { error?: { message?: string } };
    const detail = errObj?.error?.message || `Google API request failed (HTTP ${res.status})`;
    throw new Error(detail);
  }
  return json as T;
}

const VALID_MEET_CODE_REGEX = /^[a-z]{3}-[a-z]{4}-[a-z]{3}$/;

/**
 * Validate and normalize a real Google Meet room URL (e.g. https://meet.google.com/abc-defg-hij).
 * Rejects placeholder /new URLs, fake codes containing digits, and non-Google domains.
 */
export function normalizeGoogleMeetUrl(raw: string | undefined | null): string | null {
  if (!raw) return null;
  const trimmed = raw.trim();
  if (!trimmed) return null;

  // Allow pasting bare code like "abc-defg-hij"
  if (VALID_MEET_CODE_REGEX.test(trimmed.toLowerCase())) {
    return `https://meet.google.com/${trimmed.toLowerCase()}`;
  }

  const withProto = /^https?:\/\//i.test(trimmed) ? trimmed : `https://${trimmed}`;
  try {
    const parsed = new URL(withProto);
    if (parsed.protocol !== 'https:' || parsed.hostname.toLowerCase() !== 'meet.google.com') {
      return null;
    }
    const slug = parsed.pathname.replace(/^\/+|\/+$/g, '').toLowerCase();
    if (!VALID_MEET_CODE_REGEX.test(slug)) {
      return null;
    }
    return `https://meet.google.com/${slug}`;
  } catch {
    return null;
  }
}

/**
 * Direct fallback link for teachers/admins to open a brand new Google Meet room
 * under the official AL MAQRA host account and paste back the generated room link.
 */
export function getCreateMeetFallbackUrl(hostEmail: string = OFFICIAL_WORKSPACE_EMAIL): string {
  return `https://meet.google.com/new?authuser=${encodeURIComponent(hostEmail)}`;
}

/**
 * Create a real Google Meet space using Google Meet REST API v2.
 * Sends an empty JSON body ({}) as required by Google Meet REST API v2 so consumer
 * @gmail.com accounts (such as maqra.official26@gmail.com) succeed without 400/403 errors.
 */
export async function createGoogleMeetSpace(
  accessToken: string
): Promise<GoogleMeetSpaceResult> {
  const data = await googleFetchJson<{
    name?: string;
    meetingUri?: string;
    meetingCode?: string;
    config?: { accessType?: string };
  }>('https://meet.googleapis.com/v2/spaces', accessToken, {
    method: 'POST',
    body: JSON.stringify({}),
  });

  const normalizedUri = normalizeGoogleMeetUrl(data.meetingUri);
  if (!normalizedUri) {
    throw new Error('Google Meet API did not return a valid meeting URI.');
  }

  return {
    name: data.name || '',
    meetingUri: normalizedUri,
    meetingCode: data.meetingCode || normalizedUri.split('/').pop() || '',
    accessType: data.config?.accessType || 'OPEN',
  };
}

function sanitizeGoogleSheetUrl(rawUrl: string | undefined, fileId: string): string {
  const fallback = `https://docs.google.com/spreadsheets/d/${encodeURIComponent(fileId)}/edit`;
  if (!rawUrl) return fallback;
  try {
    const parsed = new URL(rawUrl);
    if (
      parsed.protocol === 'https:' &&
      (parsed.hostname === 'docs.google.com' || parsed.hostname === 'drive.google.com')
    ) {
      return parsed.toString();
    }
  } catch {
    return fallback;
  }
  return fallback;
}

/**
 * List existing AL MAQRA Google Sheets files in the connected Google Drive.
 */
export async function listAcademySpreadsheets(
  accessToken: string
): Promise<DriveSpreadsheetFile[]> {
  const query = encodeURIComponent(
    "mimeType='application/vnd.google-apps.spreadsheet' and name contains 'AL MAQRA' and trashed=false"
  );
  const fields = encodeURIComponent('files(id,name,webViewLink,modifiedTime)');
  const data = await googleFetchJson<{ files?: DriveSpreadsheetFile[] }>(
    `https://www.googleapis.com/drive/v3/files?q=${query}&fields=${fields}&orderBy=modifiedTime desc&pageSize=30`,
    accessToken,
    { method: 'GET' }
  );
  return (data.files ?? []).map((f) => ({
    id: f.id,
    name: f.name,
    webViewLink: sanitizeGoogleSheetUrl(f.webViewLink, f.id),
    modifiedTime: f.modifiedTime,
  }));
}

async function findSpreadsheetByExactName(
  accessToken: string,
  exactName: string
): Promise<DriveSpreadsheetFile | null> {
  const escaped = exactName.replace(/\\/g, '\\\\').replace(/'/g, "\\'");
  const query = encodeURIComponent(
    `mimeType='application/vnd.google-apps.spreadsheet' and name='${escaped}' and trashed=false`
  );
  const fields = encodeURIComponent('files(id,name,webViewLink,modifiedTime)');
  const data = await googleFetchJson<{ files?: DriveSpreadsheetFile[] }>(
    `https://www.googleapis.com/drive/v3/files?q=${query}&fields=${fields}&pageSize=1`,
    accessToken,
    { method: 'GET' }
  );
  const first = data.files?.[0];
  if (!first) return null;
  return {
    id: first.id,
    name: first.name,
    webViewLink: sanitizeGoogleSheetUrl(first.webViewLink, first.id),
    modifiedTime: first.modifiedTime,
  };
}

async function getSpreadsheetTabTitles(
  accessToken: string,
  spreadsheetId: string
): Promise<string[]> {
  const meta = await googleFetchJson<{
    sheets?: { properties?: { title?: string } }[];
  }>(
    `https://sheets.googleapis.com/v4/spreadsheets/${encodeURIComponent(spreadsheetId)}?fields=sheets.properties.title`,
    accessToken,
    { method: 'GET' }
  );
  return (meta.sheets ?? [])
    .map((s) => s.properties?.title || '')
    .filter((t): t is string => Boolean(t));
}

async function writeTabValuesRaw(
  accessToken: string,
  spreadsheetId: string,
  tabTitle: string,
  rows: string[][]
): Promise<void> {
  const safeTab = `'${tabTitle.replace(/'/g, "''")}'`;
  const clearRange = encodeURIComponent(`${safeTab}!A1:Z5000`);
  await googleFetchJson(
    `https://sheets.googleapis.com/v4/spreadsheets/${encodeURIComponent(spreadsheetId)}/values/${clearRange}:clear`,
    accessToken,
    { method: 'POST', body: JSON.stringify({}) }
  );

  const writeRange = encodeURIComponent(`${safeTab}!A1`);
  await googleFetchJson(
    `https://sheets.googleapis.com/v4/spreadsheets/${encodeURIComponent(spreadsheetId)}/values/${writeRange}?valueInputOption=RAW`,
    accessToken,
    {
      method: 'PUT',
      body: JSON.stringify({
        range: `${safeTab}!A1`,
        majorDimension: 'ROWS',
        values: rows,
      }),
    }
  );
}

/**
 * Sync ALL AL MAQRA academy data into a single Master Google Spreadsheet with 10 tabs.
 */
export async function syncMasterAcademySpreadsheet(
  accessToken: string,
  state: AlMaqraPersistedState
): Promise<{
  spreadsheetId: string;
  spreadsheetUrl: string;
  title: string;
  tabsSynced: number;
  totalRows: number;
}> {
  let existing = await findSpreadsheetByExactName(accessToken, MASTER_SPREADSHEET_TITLE);
  let spreadsheetId = existing?.id || '';
  let spreadsheetUrl = existing?.webViewLink || '';

  if (!spreadsheetId) {
    const created = await googleFetchJson<{
      spreadsheetId: string;
      spreadsheetUrl: string;
    }>('https://sheets.googleapis.com/v4/spreadsheets', accessToken, {
      method: 'POST',
      body: JSON.stringify({
        properties: { title: MASTER_SPREADSHEET_TITLE },
        sheets: SHEET_CATEGORIES.map((cat) => ({
          properties: { title: cat.tabTitle },
        })),
      }),
    });
    spreadsheetId = created.spreadsheetId;
    spreadsheetUrl =
      created.spreadsheetUrl || `https://docs.google.com/spreadsheets/d/${spreadsheetId}/edit`;
  } else {
    const existingTabs = await getSpreadsheetTabTitles(accessToken, spreadsheetId);
    const missingTabs = SHEET_CATEGORIES.filter((c) => !existingTabs.includes(c.tabTitle));
    if (missingTabs.length > 0) {
      await googleFetchJson(
        `https://sheets.googleapis.com/v4/spreadsheets/${encodeURIComponent(spreadsheetId)}:batchUpdate`,
        accessToken,
        {
          method: 'POST',
          body: JSON.stringify({
            requests: missingTabs.map((cat) => ({
              addSheet: { properties: { title: cat.tabTitle } },
            })),
          }),
        }
      );
    }
  }

  let totalRows = 0;
  for (const cat of SHEET_CATEGORIES) {
    const rows = buildRowsForCategory(cat.key, state);
    await writeTabValuesRaw(accessToken, spreadsheetId, cat.tabTitle, rows);
    totalRows += Math.max(0, rows.length - 1);
  }

  return {
    spreadsheetId,
    spreadsheetUrl,
    title: MASTER_SPREADSHEET_TITLE,
    tabsSynced: SHEET_CATEGORIES.length,
    totalRows,
  };
}

/**
 * Create or update a dedicated standalone Google Sheet file for one specific data category.
 */
export async function syncSingleCategorySheetFile(
  accessToken: string,
  categoryKey: SheetCategoryKey,
  state: AlMaqraPersistedState
): Promise<{
  categoryKey: SheetCategoryKey;
  fileName: string;
  spreadsheetId: string;
  spreadsheetUrl: string;
  rowCount: number;
}> {
  const def = SHEET_CATEGORIES.find((c) => c.key === categoryKey);
  if (!def) {
    throw new Error(`Unknown sheet category: ${categoryKey}`);
  }

  const existing = await findSpreadsheetByExactName(accessToken, def.standaloneFileName);
  let spreadsheetId = existing?.id || '';
  let spreadsheetUrl = existing?.webViewLink || '';
  let targetTabTitle = def.tabTitle;

  if (!spreadsheetId) {
    const created = await googleFetchJson<{
      spreadsheetId: string;
      spreadsheetUrl: string;
    }>('https://sheets.googleapis.com/v4/spreadsheets', accessToken, {
      method: 'POST',
      body: JSON.stringify({
        properties: { title: def.standaloneFileName },
        sheets: [{ properties: { title: def.tabTitle } }],
      }),
    });
    spreadsheetId = created.spreadsheetId;
    spreadsheetUrl =
      created.spreadsheetUrl || `https://docs.google.com/spreadsheets/d/${spreadsheetId}/edit`;
  } else {
    const existingTabs = await getSpreadsheetTabTitles(accessToken, spreadsheetId);
    if (existingTabs.includes(def.tabTitle)) {
      targetTabTitle = def.tabTitle;
    } else if (existingTabs.length > 0) {
      targetTabTitle = existingTabs[0];
    } else {
      await googleFetchJson(
        `https://sheets.googleapis.com/v4/spreadsheets/${encodeURIComponent(spreadsheetId)}:batchUpdate`,
        accessToken,
        {
          method: 'POST',
          body: JSON.stringify({
            requests: [{ addSheet: { properties: { title: def.tabTitle } } }],
          }),
        }
      );
      targetTabTitle = def.tabTitle;
    }
  }

  const rows = buildRowsForCategory(categoryKey, state);
  await writeTabValuesRaw(accessToken, spreadsheetId, targetTabTitle, rows);

  return {
    categoryKey,
    fileName: def.standaloneFileName,
    spreadsheetId,
    spreadsheetUrl,
    rowCount: Math.max(0, rows.length - 1),
  };
}

/**
 * Sync ALL individual category Google Sheet files (one separate Google Sheet per dataset).
 */
export async function syncAllIndividualSheetFiles(
  accessToken: string,
  state: AlMaqraPersistedState
) {
  const results: {
    categoryKey: SheetCategoryKey;
    fileName: string;
    spreadsheetId: string;
    spreadsheetUrl: string;
    rowCount: number;
  }[] = [];

  for (const cat of SHEET_CATEGORIES) {
    const res = await syncSingleCategorySheetFile(accessToken, cat.key, state);
    results.push(res);
  }
  return results;
}
