import { useState } from 'react';
import { Bell, CheckCircle2, CheckCheck } from 'lucide-react';
import { PriorityBadge, StatusBadge } from '../components/Badges';
import { CategoryIcon } from '../components/CategoryIcon';
import { CALL_STATUS_META, CATEGORY_META } from '../data/speedDemoData';
import { formatTimeAgo } from '../lib/geo';
import type {
  CallStatus,
  EmergencyCallRecord,
  RescueTeam,
  SpeedNotification,
} from '../types/speed';

interface CitizenCallsViewProps {
  calls: EmergencyCallRecord[];
  teams: RescueTeam[];
  notifications: SpeedNotification[];
  onMarkAllRead: () => void;
}

const STEPPER_STAGES: CallStatus[] = [
  'SENT',
  'RECEIVED',
  'ASSIGNED',
  'EN_ROUTE',
  'ON_SCENE',
  'RESOLVED',
];

export function CitizenCallsView({
  calls,
  teams,
  notifications,
  onMarkAllRead,
}: CitizenCallsViewProps) {
  const [tab, setTab] = useState<'calls' | 'notifications'>('calls');
  const teamsById = new Map(teams.map((t) => [t.id, t]));
  const unreadCount = notifications.filter((n) => !n.isRead).length;

  return (
    <div className="mx-auto max-w-5xl px-4 py-5 sm:px-6">
      {/* Sub-tabs */}
      <div className="mb-4 inline-flex rounded-xl border border-[#DCE2E9] bg-white p-1 shadow-xs">
        <button
          type="button"
          onClick={() => setTab('calls')}
          className={`rounded-lg px-4 py-2 text-xs font-bold transition sm:text-sm ${
            tab === 'calls' ? 'bg-[#10243A] text-white' : 'text-[#4D6073] hover:bg-[#F4F6F8]'
          }`}
        >
          Миний дуудлага ({calls.length})
        </button>
        <button
          type="button"
          onClick={() => setTab('notifications')}
          className={`rounded-lg px-4 py-2 text-xs font-bold transition sm:text-sm ${
            tab === 'notifications' ? 'bg-[#10243A] text-white' : 'text-[#4D6073] hover:bg-[#F4F6F8]'
          }`}
        >
          Мэдэгдэл {unreadCount > 0 ? `(${unreadCount})` : ''}
        </button>
      </div>

      {tab === 'calls' ? (
        <div className="space-y-3.5">
          {calls.length === 0 ? (
            <div className="rounded-2xl border border-[#DCE2E9] bg-white p-10 text-center text-sm text-[#4D6073]">
              Одоогоор бүртгэгдсэн дуудлага алга байна.
            </div>
          ) : (
            calls.map((call) => {
              const cat = CATEGORY_META[call.category];
              const assignedTeam = call.assignedTeamId ? teamsById.get(call.assignedTeamId) : null;
              const currentStepIdx = CALL_STATUS_META[call.status].stepIndex;

              return (
                <div
                  key={call.id}
                  className="rounded-2xl border border-[#DCE2E9] bg-white p-4 shadow-xs sm:p-5"
                >
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <span className="font-mono-code text-xs font-bold text-[#10243A]">{call.id}</span>
                    <StatusBadge status={call.status} />
                  </div>
                  <div className="mt-2 flex flex-wrap items-center gap-2">
                    <span style={{ color: cat.color }}>
                      <CategoryIcon category={call.category} className="h-4 w-4" />
                    </span>
                    <span className="text-sm font-bold text-[#10243A]">{cat.titleMn}</span>
                    <PriorityBadge priority={call.priority} />
                  </div>
                  <p className="mt-1.5 text-sm text-[#4D6073]">{call.description}</p>
                  <p className="mt-1 text-xs text-[#7B8C9E]">
                    {call.address} · {formatTimeAgo(call.createdAtMillis)}
                  </p>

                  {assignedTeam && (
                    <div className="mt-2.5 rounded-xl bg-[#E8F6F0] px-3 py-2 text-xs font-medium text-[#24966D]">
                      Хариуцсан баг: <strong>{assignedTeam.nameMn}</strong> ({assignedTeam.leaderNameMn})
                    </div>
                  )}

                  {call.resolutionReport && (
                    <div className="mt-2 rounded-xl bg-[#F4F6F8] px-3 py-2 text-xs text-[#10243A]">
                      <strong>Тайлан:</strong> {call.resolutionReport}
                    </div>
                  )}

                  {/* 6-step progress stepper */}
                  <div className="mt-4 border-t border-[#E7ECF1] pt-3.5">
                    <div className="flex items-center">
                      {STEPPER_STAGES.map((stage, idx) => {
                        const stageIdx = CALL_STATUS_META[stage].stepIndex;
                        const done = currentStepIdx >= stageIdx;
                        return (
                          <div key={stage} className="flex flex-1 items-center last:flex-none">
                            <div
                              title={CALL_STATUS_META[stage].labelMn}
                              className={`flex h-6 w-6 shrink-0 items-center justify-center rounded-full ${
                                done ? 'bg-[#24966D] text-white' : 'bg-[#E7ECF1] text-transparent'
                              }`}
                            >
                              <CheckCircle2 className="h-3.5 w-3.5" />
                            </div>
                            {idx < STEPPER_STAGES.length - 1 && (
                              <div
                                className={`h-1 flex-1 ${
                                  currentStepIdx > stageIdx ? 'bg-[#24966D]' : 'bg-[#E7ECF1]'
                                }`}
                              />
                            )}
                          </div>
                        );
                      })}
                    </div>
                    <div className="mt-1.5 flex justify-between text-[10px] font-medium text-[#7B8C9E]">
                      <span>Илгээсэн</span>
                      <span>Хүлээн авсан</span>
                      <span>Баг</span>
                      <span>Замдаа</span>
                      <span>Очсон</span>
                      <span>Дууссан</span>
                    </div>
                  </div>
                </div>
              );
            })
          )}
        </div>
      ) : (
        <div className="space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="font-display text-base font-bold text-[#10243A]">Сүүлийн мэдэгдлүүд</h3>
            <button
              type="button"
              onClick={onMarkAllRead}
              className="inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-semibold text-[#2778D4] hover:bg-[#EAF3FD]"
            >
              <CheckCheck className="h-4 w-4" />
              Бүгдийг уншсан
            </button>
          </div>
          {notifications.map((notif) => {
            const isEsc = notif.status === 'ESCALATION';
            return (
              <div
                key={notif.id}
                className={`flex items-start gap-3 rounded-2xl border p-3.5 ${
                  notif.isRead
                    ? 'border-[#DCE2E9] bg-white'
                    : 'border-[#2778D4]/30 bg-[#EAF3FD]/60'
                }`}
              >
                <div
                  className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-full ${
                    isEsc ? 'bg-[#FDECEC] text-[#E53935]' : 'bg-[#EAF3FD] text-[#2778D4]'
                  }`}
                >
                  <Bell className="h-4 w-4" />
                </div>
                <div className="min-w-0 flex-1">
                  <div className="flex items-center justify-between gap-2">
                    <h4 className="text-sm font-bold text-[#10243A]">{notif.title}</h4>
                    <span className="text-[11px] text-[#7B8C9E]">
                      {formatTimeAgo(notif.createdAtMillis)}
                    </span>
                  </div>
                  <p className="mt-0.5 text-xs text-[#4D6073]">{notif.message}</p>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
