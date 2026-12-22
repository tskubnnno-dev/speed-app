import { useMemo, useState } from 'react';
import {
  AlertTriangle,
  CarFront,
  CheckCircle2,
  Phone,
  Search,
  Sparkles,
  Users,
  Wrench,
  X,
} from 'lucide-react';
import {
  AiHandoffBadge,
  EscalationChip,
  PriorityBadge,
  StatusBadge,
} from '../components/Badges';
import { CategoryIcon } from '../components/CategoryIcon';
import { DemoBanner } from '../components/DemoBanner';
import { SpeedMap } from '../components/SpeedMap';
import { CATEGORY_META } from '../data/speedDemoData';
import { runDemoTriage } from '../lib/demoAiEngine';
import { formatClock, formatTimeAgo, haversineMeters } from '../lib/geo';
import type {
  AiTriageResult,
  CallStatus,
  EmergencyCallRecord,
  Organization,
  RescueTeam,
} from '../types/speed';

type FilterMode = 'ALL' | 'NEW' | 'ACTIVE' | 'RESOLVED';

interface OrganizationDashboardViewProps {
  organizations: Organization[];
  selectedOrgId: string;
  calls: EmergencyCallRecord[];
  teams: RescueTeam[];
  onSelectOrg: (orgId: string) => void;
  onUpdateStatus: (callId: string, newStatus: CallStatus) => void;
  onAssignTeam: (callId: string, teamId: string) => void;
  onApplyPriority: (callId: string, result: AiTriageResult) => void;
  onJumpToTeamWorkspace: (teamId: string) => void;
}

export function OrganizationDashboardView({
  organizations,
  selectedOrgId,
  calls,
  teams,
  onSelectOrg,
  onUpdateStatus,
  onAssignTeam,
  onApplyPriority,
  onJumpToTeamWorkspace,
}: OrganizationDashboardViewProps) {
  const [filter, setFilter] = useState<FilterMode>('ALL');
  const [search, setSearch] = useState('');
  const [selectedCallId, setSelectedCallId] = useState<string | null>(null);
  const [aiResultsByCall, setAiResultsByCall] = useState<Record<string, AiTriageResult>>({});

  const selectedOrg = organizations.find((o) => o.id === selectedOrgId) ?? organizations[0];
  const orgCalls = useMemo(
    () => calls.filter((c) => c.organizationId === selectedOrgId),
    [calls, selectedOrgId],
  );
  const orgTeams = useMemo(
    () => teams.filter((t) => t.organizationId === selectedOrgId),
    [teams, selectedOrgId],
  );

  const filteredCalls = useMemo(() => {
    const q = search.trim().toLowerCase();
    return orgCalls.filter((call) => {
      const matchFilter =
        filter === 'ALL'
          ? true
          : filter === 'NEW'
            ? call.status === 'SENT'
            : filter === 'ACTIVE'
              ? ['RECEIVED', 'REVIEWING', 'ASSIGNED', 'EN_ROUTE', 'ON_SCENE'].includes(call.status)
              : call.status === 'RESOLVED';
      const matchSearch =
        !q ||
        call.id.toLowerCase().includes(q) ||
        call.callerName.toLowerCase().includes(q) ||
        call.address.toLowerCase().includes(q) ||
        call.description.toLowerCase().includes(q);
      return matchFilter && matchSearch;
    });
  }, [orgCalls, filter, search]);

  const newCount = orgCalls.filter((c) => c.status === 'SENT').length;
  const receivedCount = orgCalls.filter(
    (c) => c.status === 'RECEIVED' || c.status === 'REVIEWING',
  ).length;
  const activeCount = orgCalls.filter((c) =>
    ['ASSIGNED', 'EN_ROUTE', 'ON_SCENE'].includes(c.status),
  ).length;
  const resolvedCount = orgCalls.filter((c) => c.status === 'RESOLVED').length;
  const availableTeamCount = orgTeams.filter((t) => t.available).length;
  const escalatedCalls = orgCalls.filter((c) => c.isEscalated && c.status === 'SENT');
  const resolutionRate = orgCalls.length > 0 ? Math.round((resolvedCount / orgCalls.length) * 100) : 0;

  const inspectedCall = selectedCallId
    ? calls.find((c) => c.id === selectedCallId) ?? null
    : filteredCalls[0] ?? null;

  const sortedTeamsForCall = useMemo(() => {
    if (!inspectedCall) return [];
    return [...teams]
      .sort((a, b) => {
        const score = (t: RescueTeam) =>
          haversineMeters(inspectedCall.latitude, inspectedCall.longitude, t.latitude, t.longitude) +
          (t.organizationId === inspectedCall.organizationId ? 0 : 100_000) +
          (t.available ? 0 : 50_000);
        return score(a) - score(b);
      })
      .slice(0, 4);
  }, [teams, inspectedCall]);

  const orgCat = CATEGORY_META[selectedOrg.category];

  return (
    <div className="mx-auto max-w-[1440px] space-y-4 px-4 py-5 sm:px-6">
      <DemoBanner compact />

      {/* Organization selector pills */}
      <div className="flex flex-wrap gap-2">
        {organizations.map((org) => {
          const active = org.id === selectedOrgId;
          const meta = CATEGORY_META[org.category];
          return (
            <button
              key={org.id}
              type="button"
              onClick={() => {
                onSelectOrg(org.id);
                setSelectedCallId(null);
              }}
              className={`inline-flex items-center gap-2 rounded-xl border px-3.5 py-2 text-xs font-bold transition sm:text-sm ${
                active
                  ? 'border-transparent text-white shadow-xs'
                  : 'border-[#DCE2E9] bg-white text-[#10243A] hover:bg-[#F4F6F8]'
              }`}
              style={active ? { backgroundColor: meta.color } : undefined}
            >
              <CategoryIcon category={org.category} className="h-4 w-4" />
              {org.shortNameMn}
            </button>
          );
        })}
      </div>

      {/* Organization Header Banner */}
      <div className="rounded-2xl bg-[#10243A] p-5 text-white shadow-xs">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="font-display text-xl font-bold sm:text-2xl">{selectedOrg.nameMn}</h2>
            <p className="mt-0.5 text-xs text-white/75 sm:text-sm">{selectedOrg.activeRegionMn}</p>
            <div className="mt-2 flex items-center gap-1.5 text-xs text-white/80">
              <Wrench className="h-3.5 w-3.5 text-[#F87117]" />
              <span>{selectedOrg.equipmentNoteMn}</span>
            </div>
          </div>
          <div
            className="rounded-xl px-4 py-2 font-mono-code text-xl font-extrabold text-white"
            style={{ backgroundColor: orgCat.color }}
          >
            {selectedOrg.hotline}
          </div>
        </div>
      </div>

      {/* Escalation alert banner */}
      {escalatedCalls.length > 0 && (
        <button
          type="button"
          onClick={() => setSelectedCallId(escalatedCalls[0].id)}
          className="flex w-full items-center gap-3 rounded-2xl border border-[#E53935]/40 bg-[#FDECEC] p-3.5 text-left transition hover:border-[#E53935]"
        >
          <AlertTriangle className="h-5 w-5 shrink-0 text-[#E53935]" />
          <div className="flex-1">
            <div className="text-sm font-bold text-[#E53935]">
              Ахлах ажилтанд анхааруулга ({escalatedCalls.length})
            </div>
            <p className="text-xs text-[#10243A]">
              <strong className="font-mono-code">{escalatedCalls[0].id}</strong> дуудлагыг хугацаанд нь хүлээн аваагүй байна. Шалгах бол дарна уу.
            </p>
          </div>
        </button>
      )}

      {/* KPI Metrics Row */}
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
        <KpiCard label="Шинэ" value={newCount} accent="#E53935" />
        <KpiCard label="Хүлээн авсан" value={receivedCount} accent="#EF6C00" />
        <KpiCard label="Идэвхтэй" value={activeCount} accent="#2778D4" />
        <KpiCard label="Шийдвэрлэсэн" value={resolvedCount} accent="#24966D" />
        <KpiCard label="Боломжит баг" value={availableTeamCount} accent="#10243A" />
      </div>

      {/* Enterprise Map + List + Detail Grid */}
      <div className="grid gap-4 lg:grid-cols-12">
        {/* Left/Main: Map + Call List */}
        <div className="space-y-4 lg:col-span-7">
          <SpeedMap
            heightClass="h-64 sm:h-80"
            calls={orgCalls}
            teams={orgTeams}
            selectedCallId={inspectedCall?.id ?? null}
            focusLatitude={orgCalls[0]?.latitude ?? 47.9188}
            focusLongitude={orgCalls[0]?.longitude ?? 106.9177}
            titleOverlay={`${selectedOrg.shortNameMn} · Шууд байршил`}
            onCallSelect={(call) => setSelectedCallId(call.id)}
          />

          {/* Filters + Search */}
          <div className="flex flex-col gap-2.5 sm:flex-row sm:items-center sm:justify-between">
            <div className="flex flex-wrap gap-1.5">
              {(
                [
                  ['ALL', 'Бүгд'],
                  ['NEW', 'Шинэ'],
                  ['ACTIVE', 'Идэвхтэй'],
                  ['RESOLVED', 'Шийдвэрлэсэн'],
                ] as const
              ).map(([id, label]) => (
                <button
                  key={id}
                  type="button"
                  onClick={() => setFilter(id)}
                  className={`rounded-lg px-3 py-1.5 text-xs font-bold transition ${
                    filter === id
                      ? 'bg-[#10243A] text-white'
                      : 'border border-[#DCE2E9] bg-white text-[#4D6073] hover:bg-[#F4F6F8]'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>
            <div className="flex items-center rounded-xl border border-[#DCE2E9] bg-white px-3 py-1.5">
              <Search className="h-4 w-4 text-[#7B8C9E]" />
              <input
                type="text"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="ID, нэр, хаяг хайх..."
                className="ml-2 w-full text-xs text-[#10243A] outline-none sm:w-48"
              />
            </div>
          </div>

          {/* Call cards list */}
          <div className="space-y-2.5">
            {filteredCalls.length === 0 ? (
              <div className="rounded-2xl border border-[#DCE2E9] bg-white p-8 text-center text-sm text-[#4D6073]">
                Шүүлтүүрт тохирох дуудлага олдсонгүй.
              </div>
            ) : (
              filteredCalls.map((call) => {
                const isSelected = inspectedCall?.id === call.id;
                const team = call.assignedTeamId
                  ? teams.find((t) => t.id === call.assignedTeamId)
                  : null;
                const hasAiHandoff =
                  call.description.includes('AI товч дүгнэлт') ||
                  call.description.includes('SPEED AI');

                return (
                  <button
                    key={call.id}
                    type="button"
                    onClick={() => setSelectedCallId(call.id)}
                    className={`w-full rounded-2xl border bg-white p-4 text-left transition ${
                      isSelected
                        ? 'border-[#2778D4] ring-2 ring-[#2778D4]/15'
                        : call.isEscalated && call.status === 'SENT'
                          ? 'border-[#E53935]/50 hover:border-[#E53935]'
                          : 'border-[#DCE2E9] hover:border-[#10243A]/30'
                    }`}
                  >
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <div className="flex flex-wrap items-center gap-1.5">
                        <span className="font-mono-code text-xs font-bold text-[#10243A]">
                          {call.id}
                        </span>
                        {call.isEscalated && call.status === 'SENT' && <EscalationChip />}
                        {hasAiHandoff && <AiHandoffBadge />}
                      </div>
                      <StatusBadge status={call.status} />
                    </div>
                    <div className="mt-1.5 flex flex-wrap items-center gap-2">
                      <span className="text-sm font-bold text-[#10243A]">{call.callerName}</span>
                      <PriorityBadge priority={call.priority} />
                    </div>
                    <p className="mt-1 line-clamp-2 text-xs text-[#4D6073]">{call.description}</p>
                    <div className="mt-2 flex items-center justify-between gap-2 text-[11px] text-[#7B8C9E]">
                      <span className="truncate">{call.address}</span>
                      <span className="shrink-0">{formatTimeAgo(call.createdAtMillis)}</span>
                    </div>
                    {team && (
                      <div className="mt-1.5 text-xs font-semibold text-[#24966D]">
                        Баг: {team.nameMn}
                      </div>
                    )}
                  </button>
                );
              })
            )}
          </div>
        </div>

        {/* Right: Call Detail & Dispatch Panel */}
        <div className="space-y-4 lg:col-span-5">
          {inspectedCall ? (
            <div className="sticky top-20 rounded-2xl border border-[#DCE2E9] bg-white p-5 shadow-xs">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <div className="flex flex-wrap items-center gap-2">
                    <h3 className="font-display text-lg font-bold text-[#10243A]">
                      {inspectedCall.id}
                    </h3>
                    {(inspectedCall.description.includes('AI товч дүгнэлт') ||
                      inspectedCall.description.includes('SPEED AI')) && (
                      <AiHandoffBadge label="AI туслахаас ирсэн" />
                    )}
                  </div>
                  <p
                    className="text-xs font-semibold"
                    style={{ color: CATEGORY_META[inspectedCall.category].color }}
                  >
                    {CATEGORY_META[inspectedCall.category].titleMn}
                  </p>
                </div>
                {selectedCallId && (
                  <button
                    type="button"
                    onClick={() => setSelectedCallId(null)}
                    className="rounded-lg p-1 text-[#7B8C9E] hover:bg-[#F4F6F8]"
                    aria-label="Сонголтыг цэвэрлэх"
                  >
                    <X className="h-4 w-4" />
                  </button>
                )}
              </div>

              <div className="mt-2.5 flex flex-wrap gap-2">
                <StatusBadge status={inspectedCall.status} />
                <PriorityBadge priority={inspectedCall.priority} />
              </div>

              <dl className="mt-4 space-y-1.5 rounded-xl bg-[#F4F6F8] p-3.5 text-xs">
                <DetailRow label="Иргэний нэр" value={inspectedCall.callerName} />
                <DetailRow label="Утас" value={inspectedCall.phoneNumber} mono />
                <DetailRow label="Хаяг" value={inspectedCall.address} />
                <DetailRow
                  label="Координат"
                  value={`${inspectedCall.latitude.toFixed(4)}, ${inspectedCall.longitude.toFixed(4)}`}
                  mono
                />
                <DetailRow
                  label="Нарийвчлал"
                  value={`±${inspectedCall.locationAccuracy.toFixed(1)} м`}
                  mono
                />
                <DetailRow label="Үүссэн цаг" value={formatClock(inspectedCall.createdAtMillis)} mono />
                {inspectedCall.fireRiskLevel && (
                  <DetailRow label="Галын эрсдэл" value={inspectedCall.fireRiskLevel} color="#EF6C00" />
                )}
                {inspectedCall.caseClassification && (
                  <DetailRow label="Ангилал" value={inspectedCall.caseClassification} />
                )}
                {inspectedCall.weatherRisk && (
                  <DetailRow label="Аюулын нөхцөл" value={inspectedCall.weatherRisk} />
                )}
              </dl>

              <p className="mt-3 whitespace-pre-line text-sm text-[#10243A]">
                <strong className="text-xs text-[#4D6073]">Тайлбар:</strong>
                <br />
                {inspectedCall.description}
              </p>

              {/* Status actions */}
              <div className="mt-4 flex flex-wrap gap-2">
                {inspectedCall.status === 'SENT' && (
                  <button
                    type="button"
                    onClick={() => onUpdateStatus(inspectedCall.id, 'RECEIVED')}
                    className="flex flex-1 items-center justify-center gap-1.5 rounded-xl bg-[#EF6C00] px-4 py-2.5 text-xs font-bold text-white hover:bg-[#D85F00]"
                  >
                    <CheckCircle2 className="h-4 w-4" />
                    Дуудлагыг хүлээн авах
                  </button>
                )}
                {inspectedCall.status === 'RECEIVED' && (
                  <button
                    type="button"
                    onClick={() => onUpdateStatus(inspectedCall.id, 'REVIEWING')}
                    className="flex-1 rounded-xl border border-[#DCE2E9] bg-white px-4 py-2.5 text-xs font-bold text-[#10243A] hover:bg-[#F4F6F8]"
                  >
                    Шалгаж эхлэх төлөв рүү шилжүүлэх
                  </button>
                )}
              </div>

              {/* AI Dispatcher Assist (DEMO) */}
              <div className="mt-4 rounded-xl border border-[#2778D4]/30 bg-[#EAF3FD]/50 p-3.5">
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-1.5 text-xs font-bold text-[#10243A]">
                    <Sparkles className="h-4 w-4 text-[#2778D4]" />
                    AI Диспетчерийн туслах (DEMO)
                  </div>
                  <button
                    type="button"
                    onClick={() =>
                      setAiResultsByCall((prev) => ({
                        ...prev,
                        [inspectedCall.id]: runDemoTriage(
                          inspectedCall.category,
                          inspectedCall.description,
                        ),
                      }))
                    }
                    className="rounded-lg bg-[#2778D4] px-2.5 py-1 text-[11px] font-bold text-white hover:bg-[#1E63B3]"
                  >
                    Шинжлэх
                  </button>
                </div>
                {aiResultsByCall[inspectedCall.id] && (
                  <div className="mt-2.5 space-y-2 border-t border-[#2778D4]/20 pt-2.5 text-xs">
                    <p className="text-[#10243A]">{aiResultsByCall[inspectedCall.id].summary}</p>
                    <p className="text-[#4D6073]">
                      <strong>Операторт:</strong> {aiResultsByCall[inspectedCall.id].operatorAdvice}
                    </p>
                    <button
                      type="button"
                      onClick={() =>
                        onApplyPriority(inspectedCall.id, aiResultsByCall[inspectedCall.id])
                      }
                      className="w-full rounded-lg bg-[#10243A] py-2 text-xs font-bold text-white hover:bg-[#1C3858]"
                    >
                      Санал болгосон түвшин ({aiResultsByCall[inspectedCall.id].suggestedPriority}) хэрэглэх
                    </button>
                  </div>
                )}
              </div>

              {/* Assign nearest rescue team */}
              <div className="mt-4 border-t border-[#E7ECF1] pt-4">
                <h4 className="mb-2.5 flex items-center gap-1.5 text-xs font-bold text-[#10243A]">
                  <Users className="h-4 w-4 text-[#24966D]" />
                  Ойр байгаа боломжит баг томилох (Haversine зайгаар)
                </h4>
                <div className="space-y-2">
                  {sortedTeamsForCall.map((team) => {
                    const distKm =
                      haversineMeters(
                        inspectedCall.latitude,
                        inspectedCall.longitude,
                        team.latitude,
                        team.longitude,
                      ) / 1000;
                    const isAssigned = inspectedCall.assignedTeamId === team.id;

                    return (
                      <div
                        key={team.id}
                        className={`flex items-center justify-between gap-2 rounded-xl border p-2.5 ${
                          isAssigned
                            ? 'border-[#24966D] bg-[#E8F6F0]'
                            : 'border-[#DCE2E9] bg-[#F4F6F8]/60'
                        }`}
                      >
                        <div className="min-w-0 flex-1">
                          <div className="truncate text-xs font-bold text-[#10243A]">
                            {team.nameMn}
                          </div>
                          <div className="text-[11px] text-[#4D6073]">
                            {distKm.toFixed(1)} км · {team.areaNameMn} ·{' '}
                            <span
                              className={
                                team.available ? 'font-semibold text-[#24966D]' : 'text-[#EF6C00]'
                              }
                            >
                              {team.available ? 'Боломжит' : 'Ажиллагаанд'}
                            </span>
                          </div>
                        </div>
                        {isAssigned ? (
                          <span className="text-xs font-bold text-[#24966D]">Томилогдсон</span>
                        ) : (
                          <button
                            type="button"
                            onClick={() => onAssignTeam(inspectedCall.id, team.id)}
                            className="rounded-lg bg-[#10243A] px-3 py-1.5 text-xs font-bold text-white hover:bg-[#1C3858]"
                          >
                            Томилох
                          </button>
                        )}
                      </div>
                    );
                  })}
                </div>

                {inspectedCall.assignedTeamId && (
                  <button
                    type="button"
                    onClick={() => onJumpToTeamWorkspace(inspectedCall.assignedTeamId!)}
                    className="mt-3 flex w-full items-center justify-center gap-1.5 rounded-xl border border-[#DCE2E9] bg-white py-2.5 text-xs font-bold text-[#10243A] hover:bg-[#F4F6F8]"
                  >
                    <Phone className="h-3.5 w-3.5" />
                    Аврах багийн дэлгэц рүү очих
                  </button>
                )}
              </div>
            </div>
          ) : (
            <div className="rounded-2xl border border-[#DCE2E9] bg-white p-10 text-center text-sm text-[#4D6073]">
              Дэлгэрэнгүй мэдээлэл харах дуудлагаа сонгоно уу.
            </div>
          )}

          {/* Resolution Statistics */}
          <div className="rounded-2xl border border-[#DCE2E9] bg-white p-4 shadow-xs">
            <h4 className="font-display text-sm font-bold text-[#10243A]">Тайлан, статистик</h4>
            <div className="mt-2 flex justify-between text-xs">
              <span className="text-[#4D6073]">Нийт бүртгэгдсэн дуудлага</span>
              <span className="font-mono-code font-bold text-[#10243A]">{orgCalls.length}</span>
            </div>
            <div className="mt-1 flex justify-between text-xs">
              <span className="text-[#4D6073]">Шийдвэрлэлтийн хувь</span>
              <span className="font-mono-code font-bold text-[#24966D]">{resolutionRate}%</span>
            </div>
            <div className="mt-2 h-2 w-full overflow-hidden rounded-full bg-[#E7ECF1]">
              <div
                className="h-full rounded-full bg-[#24966D] transition-all duration-300"
                style={{ width: `${resolutionRate}%` }}
              />
            </div>
          </div>
        </div>
      </div>

      {/* Rescue Teams Roster */}
      <section>
        <h3 className="font-display mb-3 text-base font-bold text-[#10243A]">
          Байгууллагын аврах багууд ({orgTeams.length})
        </h3>
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {orgTeams.map((team) => (
            <button
              key={team.id}
              type="button"
              onClick={() => onJumpToTeamWorkspace(team.id)}
              className="flex items-center gap-3 rounded-2xl border border-[#DCE2E9] bg-white p-3.5 text-left transition hover:border-[#2778D4]/40"
            >
              <div
                className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full ${
                  team.available ? 'bg-[#E8F6F0] text-[#24966D]' : 'bg-[#EAF3FD] text-[#2778D4]'
                }`}
              >
                <CarFront className="h-5 w-5" />
              </div>
              <div className="min-w-0 flex-1">
                <div className="truncate text-sm font-bold text-[#10243A]">{team.nameMn}</div>
                <div className="truncate text-xs text-[#4D6073]">
                  {team.leaderNameMn} · {team.vehicleLabelMn}
                </div>
                <div className="truncate text-[11px] text-[#7B8C9E]">{team.equipmentSummaryMn}</div>
              </div>
              <span
                className={`shrink-0 rounded-full px-2.5 py-0.5 text-[11px] font-bold ${
                  team.available
                    ? 'bg-[#E8F6F0] text-[#24966D]'
                    : 'bg-[#FFF3E0] text-[#EF6C00]'
                }`}
              >
                {team.available ? 'Боломжит' : 'Ажиллагаанд'}
              </span>
            </button>
          ))}
        </div>
      </section>
    </div>
  );
}

function KpiCard({ label, value, accent }: { label: string; value: number; accent: string }) {
  return (
    <div className="rounded-2xl border border-[#DCE2E9] bg-white p-4 shadow-xs">
      <div className="h-1 w-7 rounded-full" style={{ backgroundColor: accent }} />
      <div className="font-display mt-2.5 text-2xl font-extrabold text-[#10243A]">{value}</div>
      <div className="text-xs text-[#4D6073]">{label}</div>
    </div>
  );
}

function DetailRow({ label, value, color, mono }: { label: string; value: string; color?: string; mono?: boolean }) {
  return (
    <div className="flex items-start justify-between gap-3">
      <dt className="text-[#7B8C9E]">{label}</dt>
      <dd
        className={`text-right font-semibold ${mono ? 'font-mono-code' : ''}`}
        style={{ color: color ?? '#10243A' }}
      >
        {value}
      </dd>
    </div>
  );
}
