import { AlertTriangle } from 'lucide-react';
import type { FirstAidVisualGuide } from '../types/speed';

export function FirstAidCard({ guide }: { guide: FirstAidVisualGuide }) {
  return (
    <div className="overflow-hidden rounded-2xl border border-[#DCE2E9] bg-white shadow-xs">
      <div className="relative h-44 w-full bg-[#EAF3FD]">
        <img
          src={guide.imageUrl}
          alt={guide.titleMn}
          className="h-full w-full object-cover"
        />
        <span className="absolute left-3 top-3 rounded-lg bg-[#10243A]/85 px-2.5 py-1 text-[11px] font-bold text-white backdrop-blur-xs">
          Анхны тусламжийн зурагт заавар
        </span>
      </div>
      <div className="space-y-3 p-4">
        <h4 className="font-display text-base font-bold text-[#10243A]">{guide.titleMn}</h4>
        <ol className="space-y-1.5 text-xs text-[#10243A] sm:text-sm">
          {guide.stepsMn.map((step, idx) => (
            <li key={idx} className="flex items-start gap-2">
              <span className="mt-0.5 flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-[#E8F6F0] text-[11px] font-bold text-[#24966D]">
                {idx + 1}
              </span>
              <span className="leading-relaxed">{step}</span>
            </li>
          ))}
        </ol>
        <div className="flex items-start gap-2 rounded-xl bg-[#FDECEC] p-2.5 text-xs text-[#B71C1C]">
          <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0 text-[#E53935]" />
          <span>
            <strong>Анхааруулга:</strong> {guide.warningMn}
          </span>
        </div>
        <p className="text-xs font-medium text-[#10243A]">
          <strong>Мэргэжлийн тусламж:</strong> {guide.whenToCallProMn}
        </p>
        <p className="border-t border-[#E7ECF1] pt-2 text-[11px] text-[#7B8C9E]">
          {guide.sourceLabelMn}
        </p>
      </div>
    </div>
  );
}
