export type AppMode = 'CITIZEN' | 'ORGANIZATION' | 'RESCUE_TEAM';

export type UserRole = 'CITIZEN' | 'DISPATCHER' | 'MANAGER' | 'RESCUE_TEAM' | 'ADMIN';

export type EmergencyCategoryId = 'MEDICAL' | 'POLICE' | 'FIRE' | 'RESCUE' | 'DISASTER' | 'OTHER';

export type CallStatus =
  | 'SENT'
  | 'RECEIVED'
  | 'REVIEWING'
  | 'ASSIGNED'
  | 'EN_ROUTE'
  | 'ON_SCENE'
  | 'RESOLVED'
  | 'CANCELLED';

export type CallPriority = 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW';

export interface CategoryMeta {
  id: EmergencyCategoryId;
  titleMn: string;
  shortLabelMn: string;
  descriptionMn: string;
  orgId: string;
  orgNameMn: string;
  hotline: string;
  color: string;
  containerColor: string;
}

export interface CallStatusMeta {
  id: CallStatus;
  labelMn: string;
  stepIndex: number;
  color: string;
  containerColor: string;
}

export interface CallPriorityMeta {
  id: CallPriority;
  labelMn: string;
  color: string;
  softBg: string;
}

export interface SpeedUser {
  id: string;
  userId: string;
  displayName: string;
  phoneNumber: string;
  role: UserRole;
  organizationId?: string;
  isDemo: boolean;
}

export interface Organization {
  id: string;
  nameMn: string;
  shortNameMn: string;
  hotline: string;
  category: EmergencyCategoryId;
  activeRegionMn: string;
  equipmentNoteMn: string;
  demoMode: boolean;
}

export interface RescueTeam {
  id: string;
  organizationId: string;
  nameMn: string;
  leaderNameMn: string;
  phoneNumber: string;
  vehicleLabelMn: string;
  equipmentSummaryMn: string;
  latitude: number;
  longitude: number;
  areaNameMn: string;
  available: boolean;
  currentCallId: string | null;
  demoMode: boolean;
}

export interface EmergencyCallRecord {
  id: string;
  userId: string;
  callerName: string;
  phoneNumber: string;
  organizationId: string;
  category: EmergencyCategoryId;
  description: string;
  address: string;
  latitude: number;
  longitude: number;
  locationAccuracy: number;
  locationUpdatedAtMillis: number;
  status: CallStatus;
  priority: CallPriority;
  assignedTeamId: string | null;
  photoDataUrl?: string | null;
  resolutionReport: string;
  fireRiskLevel: string;
  caseClassification: string;
  weatherRisk: string;
  createdAtMillis: number;
  updatedAtMillis: number;
  isEscalated: boolean;
  isDemo: boolean;
}

export interface SpeedNotification {
  id: string;
  userId: string;
  callId: string;
  title: string;
  message: string;
  status: CallStatus | 'ESCALATION';
  isRead: boolean;
  createdAtMillis: number;
  isDemo: boolean;
}

export interface SpeedAuditLog {
  id: string;
  userId: string;
  callId: string;
  action: string;
  actorName: string;
  details: string;
  createdAtMillis: number;
  isDemo: boolean;
}

export interface MongoliaLocationPreset {
  nameMn: string;
  regionMn: string;
  latitude: number;
  longitude: number;
}

export interface NearbySupportCenter {
  nameMn: string;
  category: EmergencyCategoryId;
  addressMn: string;
  distanceKm: number;
  phone: string;
}

export interface EmergencyGuideItem {
  titleMn: string;
  category: EmergencyCategoryId;
  stepsMn: string[];
}

export interface FirstAidVisualGuide {
  id: 'BLEEDING' | 'BURN' | 'BREATHING' | 'SCENE_SAFETY';
  titleMn: string;
  imageUrl: string;
  stepsMn: string[];
  warningMn: string;
  whenToCallProMn: string;
  sourceLabelMn: string;
}

export interface LocationState {
  latitude: number;
  longitude: number;
  accuracyMeters: number;
  addressMn: string;
  isConfirmed: boolean;
  isUsingGps: boolean;
  isFetching: boolean;
  lastUpdatedMillis: number;
  statusMessageMn: string;
}

export interface SpeedSession {
  isAuthenticated: boolean;
  isGoogleAuthenticated: boolean;
  userId: string;
  displayName: string;
  phoneNumber: string;
  role: UserRole;
  appMode: AppMode;
  selectedOrgId: string;
  selectedTeamId: string;
  isDemo: boolean;
}

export interface AiTriageResult {
  suggestedCategory: EmergencyCategoryId;
  suggestedPriority: CallPriority;
  summary: string;
  missingInfo: string[];
  operatorAdvice: string;
  citizenFirstAidTip: string;
  disclaimer: string;
  isDemoAnalysis: boolean;
}

export interface AiAssistantResponse {
  transcript: string;
  summary: string;
  observedFacts: string[];
  hypotheses: string[];
  warningSigns: string[];
  safeSteps: string[];
  dontSteps: string[];
  followUpQuestions: string[];
  recommendedGuideIds: Array<'BLEEDING' | 'BURN' | 'BREATHING' | 'SCENE_SAFETY'>;
  recommendedCategory: EmergencyCategoryId;
  shouldHighlightSos: boolean;
  isCriticalRedFlag: boolean;
  whenToCallPro: string;
  disclaimer: string;
}

export type PrivacyRetention = 'SESSION_ONLY' | 'ONE_DAY' | 'MANUAL_DELETE';

export interface AiChatMessage {
  id: string;
  isFromUser: boolean;
  text: string;
  timestampMillis: number;
  audioDurationSeconds?: number;
  imagePreviewUrl?: string;
  videoPreviewUrl?: string;
  videoName?: string;
  aiResponse?: AiAssistantResponse;
}

export interface RuntimeFirebaseConfig {
  apiKey?: string;
  authDomain?: string;
  projectId?: string;
  storageBucket?: string;
  messagingSenderId?: string;
  appId?: string;
  databaseId?: string;
}

export interface RuntimeAppConfig {
  demoMode: boolean;
  firebaseConfigured: boolean;
  firebase: RuntimeFirebaseConfig | null;
}
