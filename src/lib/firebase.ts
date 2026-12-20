import { initializeApp } from 'firebase/app';
import {
  GoogleAuthProvider,
  getAuth,
  onAuthStateChanged,
  signInWithPopup,
  signOut,
} from 'firebase/auth';
import {
  doc,
  getDocFromServer,
  getFirestore,
} from 'firebase/firestore';
import firebaseConfig from '../../firebase-applet-config.json';
import firebaseProjectJson from '../../firebase.json';

export const OFFICIAL_WORKSPACE_EMAIL = 'maqra.official26@gmail.com';

export const WORKSPACE_SCOPES = [
  'https://www.googleapis.com/auth/meetings.space.created',
  'https://www.googleapis.com/auth/meetings.space.readonly',
  'https://www.googleapis.com/auth/meetings.space.settings',
  'https://www.googleapis.com/auth/drive',
  'https://www.googleapis.com/auth/drive.file',
  'https://www.googleapis.com/auth/drive.readonly',
  'https://www.googleapis.com/auth/spreadsheets',
  'https://www.googleapis.com/auth/spreadsheets.readonly',
] as const;

const app = initializeApp(firebaseConfig);

const configuredDbId =
  firebaseConfig.firestoreDatabaseId ||
  firebaseProjectJson.firestore?.[0]?.database ||
  '(default)';

/* CRITICAL: Pass firestoreDatabaseId explicitly for named Enterprise Firestore database */
export const db = getFirestore(app, configuredDbId);
export const auth = getAuth(app);

function buildGoogleProvider(loginHint?: string, forceConsent = false): GoogleAuthProvider {
  const provider = new GoogleAuthProvider();
  for (const scope of WORKSPACE_SCOPES) {
    provider.addScope(scope);
  }
  const params: Record<string, string> = {
    prompt: forceConsent ? 'select_account consent' : 'select_account',
  };
  if (loginHint) {
    params.login_hint = loginHint;
  }
  provider.setCustomParameters(params);
  return provider;
}

export const googleProvider = buildGoogleProvider();

// In-memory ONLY OAuth access token cache (never stored in localStorage/sessionStorage)
let cachedWorkspaceAccessToken: string | null = null;
let cachedWorkspaceEmail: string | null = null;
const workspaceListeners = new Set<() => void>();

function notifyWorkspaceListeners() {
  workspaceListeners.forEach((fn) => fn());
}

export function subscribeWorkspaceAuth(listener: () => void): () => void {
  workspaceListeners.add(listener);
  return () => {
    workspaceListeners.delete(listener);
  };
}

export function getWorkspaceAccessToken(): string | null {
  return cachedWorkspaceAccessToken;
}

export function getWorkspaceConnectedEmail(): string | null {
  return cachedWorkspaceEmail;
}

export function clearWorkspaceToken() {
  cachedWorkspaceAccessToken = null;
  cachedWorkspaceEmail = null;
  notifyWorkspaceListeners();
}

// Clear in-memory Workspace token whenever user signs out
onAuthStateChanged(auth, (user) => {
  if (!user) {
    cachedWorkspaceAccessToken = null;
    cachedWorkspaceEmail = null;
    notifyWorkspaceListeners();
  }
});

export enum OperationType {
  CREATE = 'create',
  UPDATE = 'update',
  DELETE = 'delete',
  LIST = 'list',
  GET = 'get',
  WRITE = 'write',
}

export interface FirestoreErrorInfo {
  error: string;
  operationType: OperationType;
  path: string | null;
  authInfo: {
    userId?: string | null;
    email?: string | null;
    emailVerified?: boolean | null;
    isAnonymous?: boolean | null;
    tenantId?: string | null;
    providerInfo?: {
      providerId?: string | null;
      email?: string | null;
    }[];
  };
}

export function handleFirestoreError(
  error: unknown,
  operationType: OperationType,
  path: string | null
): never {
  const errInfo: FirestoreErrorInfo = {
    error: error instanceof Error ? error.message : String(error),
    authInfo: {
      userId: auth.currentUser?.uid,
      email: auth.currentUser?.email,
      emailVerified: auth.currentUser?.emailVerified,
      isAnonymous: auth.currentUser?.isAnonymous,
      tenantId: auth.currentUser?.tenantId,
      providerInfo:
        auth.currentUser?.providerData?.map((provider) => ({
          providerId: provider.providerId,
          email: provider.email,
        })) || [],
    },
    operationType,
    path,
  };
  console.error('Firestore Error: ', JSON.stringify(errInfo));
  throw new Error(JSON.stringify(errInfo));
}

async function testConnection() {
  try {
    await getDocFromServer(doc(db, 'test', 'connection'));
  } catch (error) {
    if (error instanceof Error && error.message.includes('the client is offline')) {
      console.error('Please check your Firebase configuration.');
    }
  }
}

void testConnection();

export async function signInWithGoogle() {
  const result = await signInWithPopup(auth, googleProvider);
  const credential = GoogleAuthProvider.credentialFromResult(result);
  if (credential?.accessToken) {
    cachedWorkspaceAccessToken = credential.accessToken;
    cachedWorkspaceEmail = result.user.email || null;
    notifyWorkspaceListeners();
  }
  return result;
}

export async function connectOfficialWorkspaceAccount(
  preferredEmail: string = OFFICIAL_WORKSPACE_EMAIL
): Promise<{ email: string; accessToken: string }> {
  const provider = buildGoogleProvider(preferredEmail, true);
  const result = await signInWithPopup(auth, provider);
  const credential = GoogleAuthProvider.credentialFromResult(result);
  if (!credential?.accessToken) {
    throw new Error('Google did not return a Workspace access token. Please allow popups and retry.');
  }
  cachedWorkspaceAccessToken = credential.accessToken;
  cachedWorkspaceEmail = result.user.email || preferredEmail;
  notifyWorkspaceListeners();
  return {
    email: cachedWorkspaceEmail,
    accessToken: cachedWorkspaceAccessToken,
  };
}

export async function signOutUser() {
  cachedWorkspaceAccessToken = null;
  cachedWorkspaceEmail = null;
  notifyWorkspaceListeners();
  return signOut(auth);
}
