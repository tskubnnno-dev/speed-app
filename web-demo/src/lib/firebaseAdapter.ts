import { initializeApp, getApps, type FirebaseApp } from 'firebase/app';
import {
  getAuth,
  GoogleAuthProvider,
  signInWithPopup,
  signOut,
  type Auth,
  type User,
} from 'firebase/auth';
import {
  getFirestore,
  doc,
  setDoc,
  updateDoc,
  serverTimestamp,
  collection,
  getDocs,
  query,
  orderBy,
  type Firestore,
} from 'firebase/firestore';
import type {
  CallStatus,
  EmergencyCallRecord,
  RuntimeAppConfig,
  SpeedAuditLog,
  SpeedNotification,
} from '../types/speed';

let cachedApp: FirebaseApp | null = null;
let cachedAuth: Auth | null = null;
let cachedDb: Firestore | null = null;
let cachedConfig: RuntimeAppConfig | null = null;

/**
 * Fetches public runtime Firebase configuration from the Cloud Run server (/api/config).
 * Zero API keys or secrets are hardcoded inside frontend source code.
 */
export async function loadRuntimeConfig(): Promise<RuntimeAppConfig> {
  if (cachedConfig) return cachedConfig;
  try {
    const res = await fetch('/api/config', { cache: 'no-store' });
    if (!res.ok) {
      throw new Error('Config endpoint unavailable');
    }
    const data = (await res.json()) as RuntimeAppConfig;
    cachedConfig = data;
    return data;
  } catch {
    cachedConfig = {
      demoMode: true,
      firebaseConfigured: false,
      firebase: null,
    };
    return cachedConfig;
  }
}

export function initFirebaseFromConfig(config: RuntimeAppConfig): boolean {
  if (!config.firebaseConfigured || !config.firebase?.apiKey || !config.firebase?.projectId) {
    return false;
  }
  try {
    if (!cachedApp) {
      cachedApp = getApps()[0] ?? initializeApp({
        apiKey: config.firebase.apiKey,
        authDomain: config.firebase.authDomain,
        projectId: config.firebase.projectId,
        storageBucket: config.firebase.storageBucket,
        messagingSenderId: config.firebase.messagingSenderId,
        appId: config.firebase.appId,
      });
    }
    cachedAuth = getAuth(cachedApp);
    cachedDb = config.firebase.databaseId
      ? getFirestore(cachedApp, config.firebase.databaseId)
      : getFirestore(cachedApp);
    return true;
  } catch {
    return false;
  }
}

export function isFirebaseReady(): boolean {
  return cachedAuth !== null && cachedDb !== null;
}

export async function signInWithGoogleFirebase(): Promise<User> {
  if (!cachedAuth) {
    throw new Error('Firebase тохиргоо идэвхжээгүй байна. Cloud Run орчны хувьсагчийг шалгана уу.');
  }
  const provider = new GoogleAuthProvider();
  const result = await signInWithPopup(cachedAuth, provider);
  return result.user;
}

export async function signOutFirebase(): Promise<void> {
  if (cachedAuth) {
    await signOut(cachedAuth);
  }
}

export async function syncUserProfileToFirestore(
  userId: string,
  displayName: string,
  phoneNumber: string,
): Promise<void> {
  if (!cachedDb || !cachedAuth?.currentUser || cachedAuth.currentUser.uid !== userId) return;
  await setDoc(
    doc(cachedDb, 'users', userId),
    {
      userId,
      displayName: displayName || 'SPEED Хэрэглэгч',
      phoneNumber: phoneNumber || '+97699110001',
      role: 'CITIZEN',
      isDemo: true,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    },
    { merge: true },
  );
}

export async function syncCallToFirestore(call: EmergencyCallRecord): Promise<void> {
  if (!cachedDb || !cachedAuth?.currentUser || cachedAuth.currentUser.uid !== call.userId) return;
  await setDoc(doc(cachedDb, 'users', call.userId, 'emergencyCalls', call.id), {
    userId: call.userId,
    phoneNumber: call.phoneNumber,
    organizationId: call.organizationId,
    category: call.category,
    description: call.description,
    address: call.address,
    latitude: call.latitude,
    longitude: call.longitude,
    locationAccuracy: call.locationAccuracy,
    locationUpdatedAt: serverTimestamp(),
    status: call.status,
    priority: call.priority,
    ...(call.assignedTeamId ? { assignedTeamId: call.assignedTeamId } : {}),
    isDemo: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function updateCallStatusInFirestore(
  userId: string,
  callId: string,
  status: CallStatus,
  assignedTeamId?: string | null,
): Promise<void> {
  if (!cachedDb || !cachedAuth?.currentUser || cachedAuth.currentUser.uid !== userId) return;
  const payload: Record<string, unknown> = {
    status,
    updatedAt: serverTimestamp(),
  };
  if (assignedTeamId) {
    payload.assignedTeamId = assignedTeamId;
  }
  await updateDoc(doc(cachedDb, 'users', userId, 'emergencyCalls', callId), payload);
}

export async function syncNotificationToFirestore(notif: SpeedNotification): Promise<void> {
  if (!cachedDb || !cachedAuth?.currentUser || cachedAuth.currentUser.uid !== notif.userId) return;
  await setDoc(doc(cachedDb, 'users', notif.userId, 'notifications', notif.id), {
    userId: notif.userId,
    callId: notif.callId,
    title: notif.title,
    message: notif.message,
    status: notif.status,
    isRead: notif.isRead,
    isDemo: true,
    createdAt: serverTimestamp(),
  });
}

export async function syncAuditLogToFirestore(log: SpeedAuditLog): Promise<void> {
  if (!cachedDb || !cachedAuth?.currentUser || cachedAuth.currentUser.uid !== log.userId) return;
  await setDoc(doc(cachedDb, 'users', log.userId, 'auditLogs', log.id), {
    userId: log.userId,
    callId: log.callId,
    action: log.action,
    actorName: log.actorName,
    details: log.details,
    isDemo: true,
    createdAt: serverTimestamp(),
  });
}

export async function fetchUserCallsFromFirestore(userId: string): Promise<EmergencyCallRecord[]> {
  if (!cachedDb || !cachedAuth?.currentUser || cachedAuth.currentUser.uid !== userId) return [];
  const q = query(
    collection(cachedDb, 'users', userId, 'emergencyCalls'),
    orderBy('createdAt', 'desc'),
  );
  const snap = await getDocs(q);
  return snap.docs.map((d) => {
    const data = d.data();
    const now = Date.now();
    return {
      id: d.id,
      userId: String(data.userId ?? userId),
      callerName: cachedAuth?.currentUser?.displayName ?? 'SPEED Хэрэглэгч',
      phoneNumber: String(data.phoneNumber ?? '+97699110001'),
      organizationId: String(data.organizationId ?? 'org_med'),
      category: (data.category as EmergencyCallRecord['category']) ?? 'MEDICAL',
      description: String(data.description ?? ''),
      address: String(data.address ?? ''),
      latitude: Number(data.latitude ?? 47.9188),
      longitude: Number(data.longitude ?? 106.9177),
      locationAccuracy: Number(data.locationAccuracy ?? 15),
      locationUpdatedAtMillis: now,
      status: (data.status as CallStatus) ?? 'SENT',
      priority: (data.priority as EmergencyCallRecord['priority']) ?? 'HIGH',
      assignedTeamId: data.assignedTeamId ? String(data.assignedTeamId) : null,
      resolutionReport: '',
      fireRiskLevel: '',
      caseClassification: '',
      weatherRisk: '',
      createdAtMillis: now,
      updatedAtMillis: now,
      isEscalated: false,
      isDemo: true,
    };
  });
}
