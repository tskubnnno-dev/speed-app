import { AlertTriangle, Sparkles } from 'lucide-react';
import { CALL_STATUS_META, PRIORITY_META } from '../data/speedDemoData';
import type { CallPriority, CallStatus } from '../types/speed';

export function StatusBadge({ status }: { status: CallStatus }) {
  const meta = CALL_STATUS_META[status];
  return (
    <span
      className="inline-flex items-center whitespace-nowrap rounded-full px-2.5 py-0.5 text-xs font-semibold"
      style={{
        backgroundColor: meta.containerColor,
        color: meta.color,
        border: `1px solid ${meta.color}33`,
      }}
    >
      {meta.labelMn}
    </span>
  );
}

export function PriorityBadge({ priority }: { priority: CallPriority }) {
  const meta = PRIORITY_META[priority];
  return (
    <span
      className="inline-flex items-center gap-1.5 whitespace-nowrap rounded-md px-2 py-0.5 text-[11px] font-bold"
      style={{ backgroundColor: meta.softBg, color: meta.color }}
    >
      <span
        className="h-1.5 w-1.5 rounded-full"
        style={{ backgroundColor: meta.color }}
      />
      {meta.labelMn}
    </span>
  );
}

export function EscalationChip() {
  return (
    <span className="inline-flex items-center gap-1 whitespace-nowrap rounded-md bg-[#E53935] px-2 py-0.5 text-[11px] font-bold text-white">
      <AlertTriangle className="h-3 w-3" />
      ХУГАЦАА ХЭТЭРСЭН
    </span>
  );
}

export function AiHandoffBadge({ label = 'AI' }: { label?: string }) {
  return (
    <span className="inline-flex items-center gap-1 whitespace-nowrap rounded-md bg-[#EAF3FD] px-2 py-0.5 text-[11px] font-bold text-[#2778D4]">
      <Sparkles className="h-3 w-3" />
      {label}
    </span>
  );
}
