import { useEffect, useMemo, useState } from 'react';
import {
  Cloud,
  History,
  Home,
  LayoutDashboard,
  LogOut,
  RotateCcw,
  Siren,
  Sparkles,
  Users,
} from 'lucide-react';
import {
  APP_MODES,
  buildInitialCalls,
  buildInitialNotifications,
  CATEGORY_META,
  INITIAL_RESCUE_TEAMS,
  ORGANIZATIONS,
} from './data/speedDemoData';
import {
  fetchUserCallsFromFirestore,
  initFirebaseFromConfig,
  loadRuntimeConfig,
  signInWithGoogleFirebase,
  signOutFirebase,
  syncAuditLogToFirestore,
  syncCallToFirestore,
  syncNotificationToFirestore,
  syncUserProfileToFirestore,
  updateCallStatusInFirestore,
} from './lib/firebaseAdapter';
import { findNearestPresetAddress, haversineMeters } from './lib/geo';
import { AuthView } from './views/AuthView';
import { CitizenHomeView } from './views/CitizenHomeView';
import { SosWizardModal } from './views/SosWizardModal';
import { CitizenCallsView } from './views/CitizenCallsView';
import { OrganizationDashboardView } from './views/OrganizationDashboardView';
import { RescueTeamView } from './views/RescueTeamView';
import { AiAssistantView } from './views/AiAssistantView';
import type {
  AiTriageResult,
  AppMode,
  CallPriority,
  CallStatus,
  EmergencyCallRecord,
  EmergencyCategoryId,
  LocationState,
  MongoliaLocationPreset,
  RescueTeam,
  SpeedAuditLog,
  SpeedNotification,
  SpeedSession,
} from './types/speed';

const STORAGE_KEY = 'speed_web_demo_state_v1';

interface PersistedData {
  calls: EmergencyCallRecord[];
  teams: RescueTeam[];
  notifications: SpeedNotification[];
  auditLogs: SpeedAuditLog[];
  callSeq: number;
}

function loadInitialState(): PersistedData {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as PersistedData;
      if (Array.isArray(parsed.calls) && Array.isArray(parsed.teams) && parsed.calls.length > 0) {
        return parsed;
      }
    }
  } catch {
    // ignore corrupted storage
  }
  return {
    calls: buildInitialCalls(),
    teams: INITIAL_RESCUE_TEAMS,
    notifications: buildInitialNotifications(),
    auditLogs: [],
    callSeq: 21,
  };
}

export function App() {
  const [initial] = useState<PersistedData>(() => loadInitialState());
  const [firebaseConfigured, setFirebaseConfigured] = useState(false);

  const [session, setSession] = useState<SpeedSession>({
    isAuthenticated: false,
    isGoogleAuthenticated: false,
    userId: 'u01',
    displayName: 'Б. Бат-Эрдэнэ',
    phoneNumber: '+97699110001',
    role: 'CITIZEN',
    appMode: 'CITIZEN',
    selectedOrgId: 'org_med',
    selectedTeamId: 'team_med_1',
    isDemo: true,
  });

  const [location, setLocation] = useState<LocationState>({
    latitude: 47.9188,
    longitude: 106.9177,
    accuracyMeters: 12,
    addressMn: 'Улаанбаатар, Сүхбаатар дүүрэг, 1-р хороо, Энхтайвны өргөн чөлөө',
    isConfirmed: false,
    isUsingGps: false,
    isFetching: false,
    lastUpdatedMillis: Date.now(),
    statusMessageMn: 'GPS байршил хүлээгдэж байна',
  });

  const [calls, setCalls] = useState<EmergencyCallRecord[]>(initial.calls);
  const [teams, setTeams] = useState<RescueTeam[]>(initial.teams);
  const [notifications, setNotifications] = useState<SpeedNotification[]>(initial.notifications);
  const [auditLogs, setAuditLogs] = useState<SpeedAuditLog[]>(initial.auditLogs);
  const [callSeq, setCallSeq] = useState<number>(initial.callSeq);

  const [citizenTab, setCitizenTab] = useState<'home' | 'calls' | 'ai'>('home');
  const [showSosWizard, setShowSosWizard] = useState(false);
  const [toast, setToast] = useState<string | null>(null);

  const showToast = (msg: string) => {
    setToast(msg);
  };

  useEffect(() => {
    if (!toast) return;
    const t = window.setTimeout(() => setToast(null), 4000);
    return () => window.clearTimeout(t);
  }, [toast]);

  // Persist demo state safely in localStorage
  useEffect(() => {
    try {
      const payload: PersistedData = { calls, teams, notifications, auditLogs, callSeq };
      localStorage.setItem(STORAGE_KEY, JSON.stringify(payload));
    } catch {
      // ignore storage quota errors
    }
  }, [calls, teams, notifications, auditLogs, callSeq]);

  // Load runtime Firebase config from Cloud Run server (/api/config) — ZERO hardcoded keys
  useEffect(() => {
    loadRuntimeConfig().then((cfg) => {
      const ok = initFirebaseFromConfig(cfg);
      setFirebaseConfigured(ok);
    });
  }, []);

  // 180s escalation watcher (matches Android SpeedViewModel)
  useEffect(() => {
    const id = window.setInterval(() => {
      const now = Date.now();
      setCalls((prev) =>
        prev.map((c) => {
          if (c.status === 'SENT' && !c.isEscalated && now - c.createdAtMillis >= 180_000) {
            return { ...c, isEscalated: true, updatedAtMillis: now };
          }
          return c;
        }),
      );
    }, 30_000);
    return () => window.clearInterval(id);
  }, []);

  const myCalls = useMemo(() => {
    const mine = calls.filter((c) => c.userId === session.userId);
    return mine.length > 0 ? mine : calls.slice(0, 6);
  }, [calls, session.userId]);

  const unreadCount = useMemo(() => notifications.filter((n) => !n.isRead).length, [notifications]);

  // Handlers
  const signInWithDemoPhone = (phoneDigits: string, fullName: string, mode: AppMode = 'CITIZEN') => {
    const cleanPhone = phoneDigits.startsWith('+976') ? phoneDigits : `+976${phoneDigits}`;
    const defaultName =
      mode === 'CITIZEN'
        ? 'Б. Бат-Эрдэнэ'
        : mode === 'ORGANIZATION'
          ? 'Л. Ганзориг (Диспетчер)'
          : 'З. Одгэрэл (Аврах баг)';
    setSession((prev) => ({
      ...prev,
      isAuthenticated: true,
      isGoogleAuthenticated: false,
      userId: mode === 'CITIZEN' ? 'u01' : mode === 'ORGANIZATION' ? 'u11' : 'u16',
      displayName: fullName.trim() || defaultName,
      phoneNumber: cleanPhone,
      role: mode === 'CITIZEN' ? 'CITIZEN' : mode === 'ORGANIZATION' ? 'DISPATCHER' : 'RESCUE_TEAM',
      appMode: mode,
      isDemo: true,
    }));
    showToast(`DEMO горимоор нэвтэрлээ (${APP_MODES.find((m) => m.id === mode)?.labelMn}).`);
  };

  const quickEnterRole = (mode: AppMode) => {
    const phone =
      mode === 'CITIZEN' ? '99110001' : mode === 'ORGANIZATION' ? '99110011' : '89110016';
    signInWithDemoPhone(phone, '', mode);
  };

  const handleGoogleSignIn = async () => {
    const user = await signInWithGoogleFirebase();
    const displayName = user.displayName ?? 'SPEED Хэрэглэгч';
    const phone = user.phoneNumber ?? '+97699110001';
    setSession((prev) => ({
      ...prev,
      isAuthenticated: true,
      isGoogleAuthenticated: true,
      userId: user.uid,
      displayName,
      phoneNumber: phone,
      role: 'CITIZEN',
      appMode: 'CITIZEN',
      isDemo: true,
    }));
    await syncUserProfileToFirestore(user.uid, displayName, phone);
    const cloudCalls = await fetchUserCallsFromFirestore(user.uid);
    if (cloudCalls.length > 0) {
      setCalls((prev) => {
        const map = new Map(prev.map((c) => [c.id, c]));
        for (const cc of cloudCalls) map.set(cc.id, cc);
        return [...map.values()].sort((a, b) => b.createdAtMillis - a.createdAtMillis);
      });
    }
    showToast('Firebase Google бүртгэлээр амжилттай нэвтэрлээ.');
  };

  const handleSignOut = async () => {
    if (session.isGoogleAuthenticated) {
      await signOutFirebase();
    }
    setSession((prev) => ({ ...prev, isAuthenticated: false, isGoogleAuthenticated: false }));
  };

  const handleResetDemo = () => {
    localStorage.removeItem(STORAGE_KEY);
    setCalls(buildInitialCalls());
    setTeams(INITIAL_RESCUE_TEAMS);
    setNotifications(buildInitialNotifications());
    setAuditLogs([]);
    setCallSeq(21);
    showToast('Бүх DEMO өгөгдөл анхны төлөвт шинэчлэгдлээ.');
  };

  const handleRequestGps = () => {
    if (!navigator.geolocation) {
      setLocation((prev) => ({
        ...prev,
        statusMessageMn: 'Хөтөч GPS дэмжихгүй байна. Гараар байршлаа сонгоно уу.',
      }));
      return;
    }
    setLocation((prev) => ({
      ...prev,
      isFetching: true,
      statusMessageMn: 'GPS байршил тодорхойлж байна...',
    }));
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        const { latitude, longitude, accuracy } = pos.coords;
        setLocation({
          latitude,
          longitude,
          accuracyMeters: accuracy || 20,
          addressMn: findNearestPresetAddress(latitude, longitude),
          isConfirmed: false,
          isUsingGps: true,
          isFetching: false,
          lastUpdatedMillis: Date.now(),
          statusMessageMn: 'Хөтчийн GPS байршил амжилттай авлаа',
        });
      },
      () => {
        setLocation((prev) => ({
          ...prev,
          isFetching: false,
          isUsingGps: false,
          statusMessageMn: 'GPS зөвшөөрөл татгалзсан. Гараар байршил сонгоно уу.',
        }));
      },
      { enableHighAccuracy: true, timeout: 10_000 },
    );
  };

  const handleApplyPreset = (preset: MongoliaLocationPreset) => {
    setLocation({
      latitude: preset.latitude,
      longitude: preset.longitude,
      accuracyMeters: 15,
      addressMn: `${preset.regionMn}, ${preset.nameMn}`,
      isConfirmed: true,
      isUsingGps: false,
      isFetching: false,
      lastUpdatedMillis: Date.now(),
      statusMessageMn: 'Байршил гараар баталгаажлаа',
    });
    showToast(`Байршил шинэчлэгдлээ: ${preset.nameMn}`);
  };

  const checkDuplicateCall = (category: EmergencyCategoryId): EmergencyCallRecord | null => {
    const now = Date.now();
    return (
      calls.find(
        (c) =>
          c.userId === session.userId &&
          c.category === category &&
          c.status !== 'RESOLVED' &&
          c.status !== 'CANCELLED' &&
          now - c.createdAtMillis < 60_000 &&
          haversineMeters(c.latitude, c.longitude, location.latitude, location.longitude) <= 150,
      ) ?? null
    );
  };

  const createSosCall = (
    category: EmergencyCategoryId,
    description: string,
    photoDataUrl: string | null,
    priorityOverride: CallPriority | null,
  ): EmergencyCallRecord => {
    const now = Date.now();
    const id = `SOS-2026-${String(callSeq).padStart(3, '0')}`;
    setCallSeq((s) => s + 1);
    const meta = CATEGORY_META[category];
    const defaultPriority: CallPriority =
      category === 'MEDICAL' || category === 'FIRE'
        ? 'CRITICAL'
        : category === 'OTHER'
          ? 'MEDIUM'
          : 'HIGH';

    const newCall: EmergencyCallRecord = {
      id,
      userId: session.userId,
      callerName: session.displayName,
      phoneNumber: session.phoneNumber,
      organizationId: meta.orgId,
      category,
      description: description.trim() || `${meta.titleMn} — яаралтай тусламж шаардлагатай.`,
      address: location.addressMn,
      latitude: location.latitude,
      longitude: location.longitude,
      locationAccuracy: location.accuracyMeters,
      locationUpdatedAtMillis: location.lastUpdatedMillis,
      status: 'SENT',
      priority: priorityOverride ?? defaultPriority,
      assignedTeamId: null,
      photoDataUrl,
      resolutionReport: '',
      fireRiskLevel: '',
      caseClassification: '',
      weatherRisk: '',
      createdAtMillis: now,
      updatedAtMillis: now,
      isEscalated: false,
      isDemo: true,
    };

    const notif: SpeedNotification = {
      id: `notif_${now}`,
      userId: newCall.userId,
      callId: id,
      title: 'SOS хүсэлт илгээгдсэн (DEMO)',
      message: `${id} (${meta.titleMn}) дуудлага ${meta.orgNameMn} системд бүртгэгдлээ.`,
      status: 'SENT',
      isRead: false,
      createdAtMillis: now,
      isDemo: true,
    };

    const log: SpeedAuditLog = {
      id: `log_${now}`,
      userId: newCall.userId,
      callId: id,
      action: 'CALL_CREATED',
      actorName: session.displayName,
      details: `${meta.titleMn} SOS дуудлага үүсгэлээ (DEMO).`,
      createdAtMillis: now,
      isDemo: true,
    };

    setCalls((prev) => [newCall, ...prev]);
    setNotifications((prev) => [notif, ...prev]);
    setAuditLogs((prev) => [log, ...prev]);
    showToast(`${id} дуудлага амжилттай бүртгэгдлээ (DEMO).`);

    if (session.isGoogleAuthenticated) {
      void syncCallToFirestore(newCall).catch(() => undefined);
      void syncNotificationToFirestore(notif).catch(() => undefined);
      void syncAuditLogToFirestore(log).catch(() => undefined);
    }

    return newCall;
  };

  const updateCallStatus = (
    callId: string,
    newStatus: CallStatus,
    actorName?: string,
    report?: string,
  ) => {
    const target = calls.find((c) => c.id === callId);
    if (!target) return;
    const now = Date.now();
    const actor = actorName ?? session.displayName;

    setCalls((prev) =>
      prev.map((c) =>
        c.id === callId
          ? {
              ...c,
              status: newStatus,
              resolutionReport: report ?? c.resolutionReport,
              updatedAtMillis: now,
              isEscalated: newStatus !== 'SENT' ? false : c.isEscalated,
            }
          : c,
      ),
    );

    if (newStatus === 'RESOLVED' || newStatus === 'CANCELLED') {
      setTeams((prev) =>
        prev.map((t) =>
          t.currentCallId === callId ? { ...t, available: true, currentCallId: null } : t,
        ),
      );
    }

    const notif: SpeedNotification = {
      id: `notif_${callId}_${newStatus}_${now}`,
      userId: target.userId,
      callId,
      title: newStatus === 'RESOLVED' ? 'Дуудлага шийдвэрлэгдсэн' : 'Төлөв шинэчлэгдсэн',
      message: `${callId} → ${newStatus}${report ? ` — ${report}` : ''}`,
      status: newStatus,
      isRead: false,
      createdAtMillis: now,
      isDemo: true,
    };
    const log: SpeedAuditLog = {
      id: `log_${callId}_${now}`,
      userId: target.userId,
      callId,
      action: `STATUS_${newStatus}`,
      actorName: actor,
      details: `${target.status} -> ${newStatus}`,
      createdAtMillis: now,
      isDemo: true,
    };

    setNotifications((prev) => [notif, ...prev]);
    setAuditLogs((prev) => [log, ...prev]);
    showToast(`${callId} төлөв шинэчлэгдлээ: ${newStatus}`);

    if (session.isGoogleAuthenticated && target.userId === session.userId) {
      void updateCallStatusInFirestore(target.userId, callId, newStatus, target.assignedTeamId).catch(
        () => undefined,
      );
    }
  };

  const assignTeamToCall = (callId: string, teamId: string) => {
    const targetCall = calls.find((c) => c.id === callId);
    const targetTeam = teams.find((t) => t.id === teamId);
    if (!targetCall || !targetTeam) return;
    const now = Date.now();

    setCalls((prev) =>
      prev.map((c) =>
        c.id === callId
          ? { ...c, assignedTeamId: teamId, status: 'ASSIGNED', isEscalated: false, updatedAtMillis: now }
          : c,
      ),
    );
    setTeams((prev) =>
      prev.map((t) => {
        if (t.id === teamId) return { ...t, available: false, currentCallId: callId };
        if (t.currentCallId === callId) return { ...t, available: true, currentCallId: null };
        return t;
      }),
    );
    setSession((prev) => ({ ...prev, selectedTeamId: teamId }));
    setNotifications((prev) => [
      {
        id: `notif_assign_${callId}_${now}`,
        userId: targetCall.userId,
        callId,
        title: 'Аврах баг томилогдсон',
        message: `${callId} дуудлагад ${targetTeam.nameMn} (${targetTeam.leaderNameMn}) хуваарилагдлаа.`,
        status: 'ASSIGNED',
        isRead: false,
        createdAtMillis: now,
        isDemo: true,
      },
      ...prev,
    ]);
    showToast(`${targetTeam.nameMn} багийг ${callId} дуудлагад томиллоо.`);

    if (session.isGoogleAuthenticated && targetCall.userId === session.userId) {
      void updateCallStatusInFirestore(targetCall.userId, callId, 'ASSIGNED', teamId).catch(
        () => undefined,
      );
    }
  };

  const applyAiPriority = (callId: string, result: AiTriageResult) => {
    setCalls((prev) =>
      prev.map((c) =>
        c.id === callId
          ? { ...c, priority: result.suggestedPriority, updatedAtMillis: Date.now() }
          : c,
      ),
    );
    showToast(`${callId} түвшнийг '${result.suggestedPriority}' болгон шинэчиллээ.`);
  };

  if (!session.isAuthenticated) {
    return (
      <AuthView
        firebaseConfigured={firebaseConfigured}
        onDemoPhoneSuccess={(digits, name) => signInWithDemoPhone(digits, name, 'CITIZEN')}
        onQuickEnterRole={quickEnterRole}
        onGoogleSignIn={handleGoogleSignIn}
      />
    );
  }

  return (
    <div className="flex min-h-screen flex-col bg-[#F4F6F8]">
      {/* Sticky Top App Header */}
      <header className="sticky top-0 z-30 border-b border-[#DCE2E9] bg-white/95 shadow-xs backdrop-blur-xs">
        <div className="mx-auto flex max-w-[1440px] flex-wrap items-center justify-between gap-2 px-4 py-2.5 sm:px-6">
          <div className="flex items-center gap-2.5">
            <img
              src="/assets/speed_logo_mark.png"
              alt="SPEED лого"
              className="h-9 w-9 object-contain"
            />
            <div>
              <div className="flex items-center gap-1.5">
                <span className="font-display text-lg font-extrabold leading-none text-[#10243A]">
                  SPEED
                </span>
                <span className="rounded bg-[#FFF1E7] px-1.5 py-0.5 font-mono-code text-[10px] font-bold text-[#F87117]">
                  DEMO
                </span>
              </div>
              <div className="flex items-center gap-1 text-[10px] font-medium text-[#4D6073]">
                <Cloud className="h-3 w-3 text-[#2778D4]" />
                {session.isGoogleAuthenticated ? 'Firebase Cloud + DEMO' : 'Local DEMO'}
              </div>
            </div>
          </div>

          {/* 3-Subsystem Role Switcher */}
          <div className="flex items-center gap-1 rounded-xl border border-[#DCE2E9] bg-[#F4F6F8] p-1">
            {APP_MODES.map((mode) => {
              const active = session.appMode === mode.id;
              return (
                <button
                  key={mode.id}
                  type="button"
                  onClick={() => setSession((p) => ({ ...p, appMode: mode.id }))}
                  className={`inline-flex items-center gap-1.5 rounded-lg px-2.5 py-1.5 text-xs font-bold transition sm:px-3.5 ${
                    active
                      ? mode.id === 'CITIZEN'
                        ? 'bg-[#E53935] text-white shadow-xs'
                        : 'bg-[#10243A] text-white shadow-xs'
                      : 'text-[#4D6073] hover:bg-white'
                  }`}
                >
                  {mode.id === 'CITIZEN' && <Siren className="h-3.5 w-3.5" />}
                  {mode.id === 'ORGANIZATION' && <LayoutDashboard className="h-3.5 w-3.5" />}
                  {mode.id === 'RESCUE_TEAM' && <Users className="h-3.5 w-3.5" />}
                  <span>{mode.labelMn}</span>
                </button>
              );
            })}
          </div>

          {/* Desktop Citizen sub-tabs + utility actions */}
          <div className="flex items-center gap-1.5">
            {session.appMode === 'CITIZEN' && (
              <div className="mr-1 hidden items-center gap-1 md:flex">
                <HeaderTab
                  active={citizenTab === 'home'}
                  icon={<Home className="h-3.5 w-3.5" />}
                  label="Нүүр"
                  onClick={() => setCitizenTab('home')}
                />
                <HeaderTab
                  active={citizenTab === 'calls'}
                  icon={<History className="h-3.5 w-3.5" />}
                  label={unreadCount > 0 ? `Дуудлага (${unreadCount})` : 'Дуудлага'}
                  onClick={() => setCitizenTab('calls')}
                />
                <HeaderTab
                  active={citizenTab === 'ai'}
                  icon={<Sparkles className="h-3.5 w-3.5" />}
                  label="AI Туслах"
                  onClick={() => setCitizenTab('ai')}
                />
              </div>
            )}

            <button
              type="button"
              onClick={handleResetDemo}
              title="DEMO өгөгдлийг анхны төлөвт шинэчлэх"
              className="flex h-9 w-9 items-center justify-center rounded-xl border border-[#DCE2E9] bg-white text-[#4D6073] transition hover:bg-[#F4F6F8] hover:text-[#10243A]"
            >
              <RotateCcw className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={handleSignOut}
              title="Гарах"
              className="flex h-9 w-9 items-center justify-center rounded-xl border border-[#DCE2E9] bg-white text-[#4D6073] transition hover:bg-[#FDECEC] hover:text-[#E53935]"
            >
              <LogOut className="h-4 w-4" />
            </button>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 pb-20 md:pb-8">
        {session.appMode === 'CITIZEN' && citizenTab === 'home' && (
          <CitizenHomeView
            userName={session.displayName}
            phoneNumber={session.phoneNumber}
            location={location}
            myCalls={myCalls}
            unreadNotifications={unreadCount}
            onSosClick={() => setShowSosWizard(true)}
            onOpenMyCalls={() => setCitizenTab('calls')}
            onOpenAiAssistant={() => setCitizenTab('ai')}
            onRequestGps={handleRequestGps}
            onConfirmLocation={() => {
              setLocation((p) => ({
                ...p,
                isConfirmed: true,
                lastUpdatedMillis: Date.now(),
                statusMessageMn: 'Байршил баталгаажсан',
              }));
              showToast('Таны байршил SOS дуудлагад хавсаргахад бэлэн боллоо.');
            }}
            onApplyPreset={handleApplyPreset}
            onUpdateManualAddress={(addr) => {
              setLocation((p) => ({
                ...p,
                addressMn: addr,
                isUsingGps: false,
                lastUpdatedMillis: Date.now(),
                statusMessageMn: 'Хаяг шинэчлэгдлээ',
              }));
              showToast('Хаяг шинэчлэгдлээ.');
            }}
          />
        )}

        {session.appMode === 'CITIZEN' && citizenTab === 'calls' && (
          <CitizenCallsView
            calls={myCalls}
            teams={teams}
            notifications={notifications}
            onMarkAllRead={() =>
              setNotifications((prev) => prev.map((n) => ({ ...n, isRead: true })))
            }
          />
        )}

        {session.appMode === 'CITIZEN' && citizenTab === 'ai' && (
          <AiAssistantView
            location={location}
            onTriggerSosHandoff={(category, summary) => {
              createSosCall(category, summary, null, null);
              setSession((p) => ({ ...p, selectedOrgId: CATEGORY_META[category].orgId }));
              setCitizenTab('calls');
            }}
          />
        )}

        {session.appMode === 'ORGANIZATION' && (
          <OrganizationDashboardView
            organizations={ORGANIZATIONS}
            selectedOrgId={session.selectedOrgId}
            calls={calls}
            teams={teams}
            onSelectOrg={(orgId) => setSession((p) => ({ ...p, selectedOrgId: orgId }))}
            onUpdateStatus={(callId, status) => updateCallStatus(callId, status)}
            onAssignTeam={assignTeamToCall}
            onApplyPriority={applyAiPriority}
            onJumpToTeamWorkspace={(teamId) =>
              setSession((p) => ({ ...p, selectedTeamId: teamId, appMode: 'RESCUE_TEAM' }))
            }
          />
        )}

        {session.appMode === 'RESCUE_TEAM' && (
          <RescueTeamView
            teams={teams}
            selectedTeamId={session.selectedTeamId}
            calls={calls}
            onSelectTeam={(teamId) => setSession((p) => ({ ...p, selectedTeamId: teamId }))}
            onUpdateCallStatus={updateCallStatus}
          />
        )}
      </main>

      {/* Mobile Bottom Navigation Bar (Citizen mode) */}
      {session.appMode === 'CITIZEN' && (
        <nav className="fixed bottom-0 left-0 right-0 z-30 flex items-center justify-around border-t border-[#DCE2E9] bg-white px-2 py-2 shadow-lg md:hidden">
          <MobileNavItem
            active={citizenTab === 'home'}
            icon={<Home className="h-5 w-5" />}
            label="Нүүр"
            onClick={() => setCitizenTab('home')}
          />
          <MobileNavItem
            active={citizenTab === 'calls'}
            icon={<History className="h-5 w-5" />}
            label={unreadCount > 0 ? `Дуудлага (${unreadCount})` : 'Дуудлага'}
            onClick={() => setCitizenTab('calls')}
          />
          <MobileNavItem
            active={citizenTab === 'ai'}
            icon={<Sparkles className="h-5 w-5" />}
            label="AI Туслах"
            onClick={() => setCitizenTab('ai')}
          />
        </nav>
      )}

      {/* SOS Wizard Modal */}
      {showSosWizard && (
        <SosWizardModal
          phoneNumber={session.phoneNumber}
          location={location}
          checkDuplicate={checkDuplicateCall}
          onSubmit={createSosCall}
          onClose={() => setShowSosWizard(false)}
          onTrackCall={() => {
            setShowSosWizard(false);
            setSession((p) => ({ ...p, appMode: 'CITIZEN' }));
            setCitizenTab('calls');
          }}
          onOpenOrgDashboard={(orgId) => {
            setShowSosWizard(false);
            setSession((p) => ({ ...p, selectedOrgId: orgId, appMode: 'ORGANIZATION' }));
          }}
        />
      )}

      {/* Toast Notification */}
      {toast && (
        <div className="fixed bottom-20 left-1/2 z-50 w-[92%] max-w-md -translate-x-1/2 rounded-xl bg-[#10243A] px-4 py-3 text-center text-xs font-semibold text-white shadow-xl md:bottom-6">
          {toast}
        </div>
      )}
    </div>
  );
}

function HeaderTab({
  active,
  icon,
  label,
  onClick,
}: {
  active: boolean;
  icon: React.ReactNode;
  label: string;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className={`inline-flex items-center gap-1.5 rounded-xl px-3 py-1.5 text-xs font-bold transition ${
        active ? 'bg-[#EAF3FD] text-[#2778D4]' : 'text-[#4D6073] hover:bg-[#F4F6F8]'
      }`}
    >
      {icon}
      {label}
    </button>
  );
}

function MobileNavItem({
  active,
  icon,
  label,
  onClick,
}: {
  active: boolean;
  icon: React.ReactNode;
  label: string;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className={`flex flex-1 flex-col items-center gap-0.5 rounded-xl py-1 text-[11px] font-bold transition ${
        active ? 'text-[#10243A]' : 'text-[#7B8C9E]'
      }`}
    >
      <span
        className={`flex h-7 w-12 items-center justify-center rounded-full ${
          active ? 'bg-[#EAF3FD] text-[#2778D4]' : ''
        }`}
      >
        {icon}
      </span>
      <span>{label}</span>
    </button>
  );
}
