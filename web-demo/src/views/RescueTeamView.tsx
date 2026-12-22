import { useMemo, useState } from 'react';
import {
  CarFront,
  CheckCircle2,
  ClipboardCheck,
  Headset,
  Navigation,
  Wrench,
} from 'lucide-react';
import { PriorityBadge, StatusBadge } from '../components/Badges';
import { DemoBanner } from '../components/DemoBanner';
import { SpeedMap } from '../components/SpeedMap';
import { CATEGORY_META } from '../data/speedDemoData';
import { formatTimeAgo, haversineMeters } from '../lib/geo';
import type { CallStatus, EmergencyCallRecord, RescueTeam } from '../types/speed';

interface RescueTeamViewProps {
  teams: RescueTeam[];
  selectedTeamId: string;
  calls: EmergencyCallRecord[];
  onSelectTeam: (teamId: string) => void;
  onUpdateCallStatus: (
    callId: string,
    status: CallStatus,
    actorName: string,
    report?: string,
  ) => void;
}

export function RescueTeamView({
  teams,
  selectedTeamId,
  calls,
  onSelectTeam,
  onUpdateCallStatus,
}: RescueTeamViewProps) {
  const activeTeam = teams.find((t) => t.id === selectedTeamId) ?? teams[0];
  const assignedCall = useMemo(
    () =>
      calls.find((c) => c.id === activeTeam.currentCallId && c.status !== 'RESOLVED') ??
      calls.find((c) => c.assignedTeamId === activeTeam.id && c.status !== 'RESOLVED') ??
      null,
    [calls, activeTeam],
  );
  const completedCalls = useMemo(
    () => calls.filter((c) => c.assignedTeamId === activeTeam.id && c.status === 'RESOLVED'),
    [calls, activeTeam],
  );
  const [reportText, setReportText] = useState('');

  const distanceKm = assignedCall
    ? haversineMeters(
        activeTeam.latitude,
        activeTeam.longitude,
        assignedCall.latitude,
        assignedCall.longitude,
      ) / 1000
    : 0;
  const etaMin = Math.max(3, Math.round(distanceKm * 2.5));

  return (
    <div className="mx-auto max-w-6xl space-y-4 px-4 py-5 sm:px-6">
      <DemoBanner compact />

      {/* Team switcher */}
      <div>
        <p className="mb-2 text-xs font-semibold text-[#4D6073]">Аврах багийн бүртгэл сонгох</p>
        <div className="flex gap-2 overflow-x-auto pb-1">
          {teams.map((team) => {
            const selected = team.id === activeTeam.id;
            return (
              <button
                key={team.id}
                type="button"
                onClick={() => {
                  onSelectTeam(team.id);
                  setReportText('');
                }}
                className={`whitespace-nowrap rounded-xl border px-3.5 py-2 text-xs font-bold transition ${
                  selected
                    ? 'border-transparent bg-[#10243A] text-white'
                    : 'border-[#DCE2E9] bg-white text-[#10243A] hover:bg-[#F4F6F8]'
                }`}
              >
                {team.nameMn}
              </button>
            );
          })}
        </div>
      </div>

      {/* Team Identity Card */}
      <div className="flex flex-wrap items-center gap-4 rounded-2xl bg-[#10243A] p-5 text-white shadow-xs">
        <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-full bg-white/15">
          <CarFront className="h-7 w-7 text-white" />
        </div>
        <div className="min-w-0 flex-1">
          <h2 className="font-display text-xl font-bold">{activeTeam.nameMn}</h2>
          <p className="text-xs text-white/80 sm:text-sm">
            {activeTeam.leaderNameMn} · {activeTeam.vehicleLabelMn}
          </p>
          <p className="font-mono-code mt-0.5 text-xs text-white/70">
            {activeTeam.areaNameMn} · {activeTeam.phoneNumber}
          </p>
        </div>
        <span
          className={`rounded-full px-3.5 py-1 text-xs font-bold ${
            activeTeam.available ? 'bg-[#24966D] text-white' : 'bg-[#F87117] text-white'
          }`}
        >
          {activeTeam.available ? 'Бэлэн байдалд' : 'Ажиллагаанд'}
        </span>
      </div>

      {/* Active Mission */}
      {assignedCall ? (
        <div
          className="grid gap-5 rounded-3xl border-2 bg-white p-5 shadow-xs lg:grid-cols-12"
          style={{ borderColor: `${CATEGORY_META[assignedCall.category].color}66` }}
        >
          <div className="space-y-3 lg:col-span-6">
            <div className="flex items-start justify-between gap-2">
              <div>
                <div className="text-[11px] font-bold tracking-wider text-[#2778D4]">
                  ИДЭВХТЭЙ ДААЛГАВАР
                </div>
                <h3 className="font-display text-xl font-bold text-[#10243A]">
                  {assignedCall.id}
                </h3>
              </div>
              <StatusBadge status={assignedCall.status} />
            </div>

            <div className="flex flex-wrap items-center gap-2">
              <PriorityBadge priority={assignedCall.priority} />
              <span className="rounded-md bg-[#EAF3FD] px-2.5 py-0.5 font-mono-code text-xs font-bold text-[#2778D4]">
                Зай: {distanceKm.toFixed(1)} км · ~{etaMin} мин
              </span>
            </div>

            <SpeedMap
              heightClass="h-64 sm:h-72"
              focusLatitude={assignedCall.latitude}
              focusLongitude={assignedCall.longitude}
              calls={[assignedCall]}
              teams={[activeTeam]}
              routeFromTeam={activeTeam}
              routeToCall={assignedCall}
              titleOverlay="Чиглэл: Баг → Ослын газар"
            />
          </div>

          <div className="flex flex-col justify-between space-y-4 lg:col-span-6">
            <div className="space-y-2 rounded-2xl bg-[#F4F6F8] p-4 text-xs sm:text-sm">
              <InfoRow
                label="Төрөл"
                value={CATEGORY_META[assignedCall.category].titleMn}
                color={CATEGORY_META[assignedCall.category].color}
              />
              <InfoRow label="Иргэн" value={assignedCall.callerName} />
              <InfoRow label="Утас" value={assignedCall.phoneNumber} mono />
              <InfoRow label="Хаяг" value={assignedCall.address} />
              <p className="border-t border-[#DCE2E9] pt-2 text-[#10243A]">
                <strong>Тайлбар:</strong> {assignedCall.description}
              </p>
            </div>

            <div className="space-y-3">
              <p className="text-xs font-bold text-[#10243A]">Даалгаврын төлөв шинэчлэх</p>
              <div className="grid grid-cols-2 gap-2.5">
                <button
                  type="button"
                  onClick={() =>
                    onUpdateCallStatus(assignedCall.id, 'EN_ROUTE', activeTeam.leaderNameMn)
                  }
                  className="flex h-11 items-center justify-center gap-1.5 rounded-xl bg-[#1A4E8A] text-sm font-bold text-white transition hover:bg-[#143E6E]"
                >
                  <Navigation className="h-4 w-4" />
                  Хөдөллөө
                </button>
                <button
                  type="button"
                  onClick={() =>
                    onUpdateCallStatus(assignedCall.id, 'ON_SCENE', activeTeam.leaderNameMn)
                  }
                  className="flex h-11 items-center justify-center gap-1.5 rounded-xl bg-[#00796B] text-sm font-bold text-white transition hover:bg-[#006156]"
                >
                  <CheckCircle2 className="h-4 w-4" />
                  Очлоо
                </button>
              </div>

              <button
                type="button"
                onClick={() =>
                  onUpdateCallStatus(
                    assignedCall.id,
                    'ON_SCENE',
                    activeTeam.leaderNameMn,
                    'Диспетчер оператортой холбогдож нөхцөл байдал дамжуулав (DEMO).',
                  )
                }
                className="flex h-10 w-full items-center justify-center gap-2 rounded-xl border border-[#DCE2E9] bg-white text-xs font-bold text-[#10243A] hover:bg-[#F4F6F8]"
              >
                <Headset className="h-4 w-4 text-[#2778D4]" />
                Диспетчер оператортой холбогдох
              </button>

              <div>
                <label className="mb-1 block text-xs font-semibold text-[#10243A]">
                  Үйл ажиллагааны тайлан
                </label>
                <textarea
                  rows={3}
                  value={reportText}
                  onChange={(e) => setReportText(e.target.value)}
                  placeholder="Авсан арга хэмжээ, иргэний биеийн байдал, хүргэсэн газар..."
                  className="w-full rounded-xl border border-[#DCE2E9] p-3 text-sm text-[#10243A] outline-none focus:border-[#10243A]"
                />
              </div>

              <button
                type="button"
                onClick={() => {
                  const finalNote =
                    reportText.trim() || `${activeTeam.nameMn} дуудлагыг амжилттай шийдвэрлэлээ.`;
                  onUpdateCallStatus(
                    assignedCall.id,
                    'RESOLVED',
                    activeTeam.leaderNameMn,
                    finalNote,
                  );
                  setReportText('');
                }}
                className="flex h-12 w-full items-center justify-center gap-2 rounded-xl bg-[#24966D] text-sm font-bold text-white transition hover:bg-[#1E7E5C]"
              >
                <ClipboardCheck className="h-4 w-4" />
                Тайлан илгээж дуусгах
              </button>
            </div>
          </div>
        </div>
      ) : (
        <div className="flex flex-col items-center rounded-2xl border border-[#24966D]/30 bg-[#E8F6F0] p-10 text-center">
          <CheckCircle2 className="h-10 w-10 text-[#24966D]" />
          <h3 className="font-display mt-2.5 text-lg font-bold text-[#10243A]">
            Баг одоогоор бэлэн байдалд байна
          </h3>
          <p className="mt-1 max-w-md text-sm text-[#4D6073]">
            Байгууллагын диспетчер шинэ дуудлага томилоход энд бодит цагаар гарч ирнэ.
          </p>
        </div>
      )}

      {/* Completed history */}
      {completedCalls.length > 0 && (
        <section>
          <h3 className="font-display mb-2.5 text-base font-bold text-[#10243A]">
            Гүйцэтгэсэн дуудлагууд ({completedCalls.length})
          </h3>
          <div className="grid gap-2.5 sm:grid-cols-2">
            {completedCalls.map((done) => (
              <div
                key={done.id}
                className="rounded-2xl border border-[#DCE2E9] bg-white p-4 shadow-xs"
              >
                <div className="flex justify-between text-xs">
                  <span className="font-mono-code font-bold text-[#10243A]">{done.id}</span>
                  <span className="text-[#7B8C9E]">{formatTimeAgo(done.updatedAtMillis)}</span>
                </div>
                <div className="mt-1 text-sm font-bold text-[#10243A]">{done.address}</div>
                {done.resolutionReport && (
                  <p className="mt-1 text-xs text-[#4D6073]">{done.resolutionReport}</p>
                )}
              </div>
            ))}
          </div>
        </section>
      )}

      <div className="flex items-center gap-2 rounded-2xl border border-[#DCE2E9] bg-white p-3.5 text-xs text-[#4D6073]">
        <Wrench className="h-4 w-4 text-[#10243A]" />
        <span>
          <strong>Тоног төхөөрөмж:</strong> {activeTeam.equipmentSummaryMn}
        </span>
      </div>
    </div>
  );
}

function InfoRow({ label, value, color, mono }: { label: string; value: string; color?: string; mono?: boolean }) {
  return (
    <div className="flex items-start justify-between gap-2">
      <span className="text-[#7B8C9E]">{label}</span>
      <span
        className={`text-right font-semibold ${mono ? 'font-mono-code' : ''}`}
        style={{ color: color ?? '#10243A' }}
      >
        {value}
      </span>
    </div>
  );
}
