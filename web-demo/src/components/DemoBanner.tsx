import { Info } from 'lucide-react';

export function DemoBanner({ compact = false }: { compact?: boolean }) {
  return (
    <div
      className={`flex items-start gap-2.5 rounded-xl border border-[#F87117]/35 bg-[#FFF1E7] text-[#10243A] ${
        compact ? 'px-3 py-2 text-xs' : 'px-3.5 py-2.5 text-xs sm:text-[13px]'
      }`}
    >
      <Info className="mt-0.5 h-4 w-4 shrink-0 text-[#F87117]" />
      <p className="leading-relaxed">
        <strong className="font-bold text-[#D95B0A]">DEMO ГОРИМ:</strong> Энэхүү Web хувилбар нь бодит SOS дуудлага болон аврах байгууллагын системтэй холбогдоогүй, туршилтын өгөгдөлтэй. Бодит аюулын үед{' '}
        <strong className="font-mono-code font-bold">101, 102, 103, 105</strong> руу шууд залгана уу.
      </p>
    </div>
  );
}
