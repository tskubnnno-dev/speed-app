import { useState } from 'react';
import {
  AlertTriangle,
  ArrowLeft,
  CheckCircle2,
  ImagePlus,
  MapPin,
  Send,
  Sparkles,
  X,
} from 'lucide-react';
import { DemoBanner } from '../components/DemoBanner';
import { CategoryIcon } from '../components/CategoryIcon';
import { PriorityBadge } from '../components/Badges';
import { CATEGORY_LIST, CATEGORY_META } from '../data/speedDemoData';
import { runDemoTriage } from '../lib/demoAiEngine';
import type {
  AiTriageResult,
  CallPriority,
  EmergencyCallRecord,
  EmergencyCategoryId,
  LocationState,
} from '../types/speed';

type Step = 'CATEGORY' | 'DETAILS' | 'CONFIRM' | 'SENT';

interface SosWizardModalProps {
  phoneNumber: string;
  location: LocationState;
  checkDuplicate: (category: EmergencyCategoryId) => EmergencyCallRecord | null;
  onSubmit: (
    category: EmergencyCategoryId,
    description: string,
    photoDataUrl: string | null,
    priorityOverride: CallPriority | null,
  ) => EmergencyCallRecord;
  onClose: () => void;
  onTrackCall: () => void;
  onOpenOrgDashboard: (orgId: string) => void;
}

export function SosWizardModal({
  phoneNumber,
  location,
  checkDuplicate,
  onSubmit,
  onClose,
  onTrackCall,
  onOpenOrgDashboard,
}: SosWizardModalProps) {
  const [step, setStep] = useState<Step>('CATEGORY');
  const [selectedCategory, setSelectedCategory] = useState<EmergencyCategoryId>('MEDICAL');
  const [description, setDescription] = useState('');
  const [photoDataUrl, setPhotoDataUrl] = useState<string | null>(null);
  const [duplicateWarning, setDuplicateWarning] = useState<EmergencyCallRecord | null>(null);
  const [aiResult, setAiResult] = useState<AiTriageResult | null>(null);
  const [submittedCall, setSubmittedCall] = useState<EmergencyCallRecord | null>(null);

  const catMeta = CATEGORY_META[selectedCategory];

  const handlePhotoChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') setPhotoDataUrl(reader.result);
    };
    reader.readAsDataURL(file);
  };

  const handleBack = () => {
    if (step === 'DETAILS') setStep('CATEGORY');
    else if (step === 'CONFIRM') setStep('DETAILS');
    else onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-[#091624]/60 p-0 backdrop-blur-xs sm:p-4">
      <div className="flex h-full w-full flex-col overflow-hidden bg-[#F4F6F8] sm:h-auto sm:max-h-[92vh] sm:max-w-2xl sm:rounded-3xl sm:shadow-2xl">
        {/* Top bar */}
        <div className="flex items-center gap-2 border-b border-[#E7ECF1] bg-white px-4 py-3">
          <button
            type="button"
            onClick={handleBack}
            className="flex h-9 w-9 items-center justify-center rounded-xl text-[#10243A] hover:bg-[#F4F6F8]"
            aria-label="Буцах"
          >
            {step === 'CATEGORY' || step === 'SENT' ? (
              <X className="h-5 w-5" />
            ) : (
              <ArrowLeft className="h-5 w-5" />
            )}
          </button>
          <div className="flex-1">
            <h2 className="font-display text-base font-bold text-[#10243A] sm:text-lg">
              {step === 'CATEGORY' && 'Тусламжийн төрөл сонгох'}
              {step === 'DETAILS' && catMeta.titleMn}
              {step === 'CONFIRM' && 'SOS дуудлага баталгаажуулах'}
              {step === 'SENT' && 'Дуудлага амжилттай бүртгэгдлээ'}
            </h2>
            {step !== 'SENT' && (
              <p className="text-xs text-[#4D6073]">
                Алхам {step === 'CATEGORY' ? 1 : step === 'DETAILS' ? 2 : 3} / 3
              </p>
            )}
          </div>
        </div>

        {/* Body */}
        <div className="flex-1 space-y-4 overflow-y-auto p-4 sm:p-5">
          {step !== 'SENT' && <DemoBanner compact />}

          {step === 'CATEGORY' && (
            <div className="space-y-2.5">
              <h3 className="font-display text-base font-bold text-[#10243A]">
                Ямар төрлийн шуурхай тусламж хэрэгтэй вэ?
              </h3>
              <div className="grid gap-2.5 sm:grid-cols-2">
                {CATEGORY_LIST.map((cat) => (
                  <button
                    key={cat.id}
                    type="button"
                    onClick={() => {
                      setSelectedCategory(cat.id);
                      setDuplicateWarning(checkDuplicate(cat.id));
                      setAiResult(null);
                      setStep('DETAILS');
                    }}
                    className="flex items-start gap-3 rounded-2xl border bg-white p-3.5 text-left transition hover:shadow-xs"
                    style={{ borderColor: `${cat.color}44` }}
                  >
                    <div
                      className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl"
                      style={{ backgroundColor: cat.containerColor, color: cat.color }}
                    >
                      <CategoryIcon category={cat.id} className="h-5 w-5" />
                    </div>
                    <div className="min-w-0 flex-1">
                      <div className="flex items-center gap-2">
                        <span className="text-sm font-bold text-[#10243A]">{cat.titleMn}</span>
                        <span
                          className="rounded px-1.5 py-0.5 font-mono-code text-[10px] font-bold"
                          style={{ backgroundColor: cat.containerColor, color: cat.color }}
                        >
                          {cat.hotline}
                        </span>
                      </div>
                      <p className="mt-0.5 text-xs text-[#4D6073]">{cat.descriptionMn}</p>
                    </div>
                  </button>
                ))}
              </div>
            </div>
          )}

          {step === 'DETAILS' && (
            <div className="space-y-3.5">
              {duplicateWarning && (
                <div className="flex items-start gap-2.5 rounded-2xl border border-[#E53935]/40 bg-[#FDECEC] p-3 text-xs">
                  <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0 text-[#E53935]" />
                  <div>
                    <div className="font-bold text-[#E53935]">Давхар дуудлагын анхааруулга</div>
                    <p className="mt-0.5 text-[#10243A]">
                      Та саяхан <strong className="font-mono-code">{duplicateWarning.id}</strong> дуудлага илгээсэн байна. Шинэ нөхцөл байдал бол үргэлжлүүлж болно.
                    </p>
                  </div>
                </div>
              )}

              <div className="rounded-2xl border border-[#DCE2E9] bg-white p-3.5 text-xs">
                <div className="mb-2 flex items-center gap-1.5 font-bold text-[#10243A]">
                  <MapPin className="h-4 w-4 text-[#2778D4]" />
                  Автоматаар хавсаргах мэдээлэл
                </div>
                <dl className="space-y-1">
                  <div className="flex justify-between gap-2">
                    <dt className="text-[#7B8C9E]">Байгууллага</dt>
                    <dd className="font-semibold" style={{ color: catMeta.color }}>{catMeta.orgNameMn}</dd>
                  </div>
                  <div className="flex justify-between gap-2">
                    <dt className="text-[#7B8C9E]">Хаяг</dt>
                    <dd className="text-right font-medium text-[#10243A]">{location.addressMn}</dd>
                  </div>
                  <div className="flex justify-between gap-2">
                    <dt className="text-[#7B8C9E]">Нарийвчлал</dt>
                    <dd className="font-mono-code font-medium text-[#10243A]">±{Math.round(location.accuracyMeters)} м</dd>
                  </div>
                  <div className="flex justify-between gap-2">
                    <dt className="text-[#7B8C9E]">Утас</dt>
                    <dd className="font-mono-code font-medium text-[#10243A]">{phoneNumber}</dd>
                  </div>
                </dl>
              </div>

              <div>
                <label className="mb-1.5 block text-xs font-semibold text-[#10243A]">
                  Нэмэлт тайлбар (нөхцөл байдал)
                </label>
                <textarea
                  rows={3}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Жишээ: 3-р давхарт утаа гарч байна, 2 хүн байна..."
                  className="w-full rounded-xl border border-[#DCE2E9] bg-white p-3 text-sm text-[#10243A] outline-none focus:border-[#10243A]"
                />
              </div>

              <div className="rounded-2xl border border-[#DCE2E9] bg-white p-3.5">
                <p className="mb-2 text-xs font-semibold text-[#10243A]">Зураг хавсаргах (заавал биш)</p>
                {photoDataUrl ? (
                  <div className="relative overflow-hidden rounded-xl">
                    <img src={photoDataUrl} alt="Хавсаргасан зураг" className="h-36 w-full object-cover" />
                    <button
                      type="button"
                      onClick={() => setPhotoDataUrl(null)}
                      className="absolute right-2 top-2 flex h-8 w-8 items-center justify-center rounded-full bg-[#10243A]/75 text-white"
                      aria-label="Зураг устгах"
                    >
                      <X className="h-4 w-4" />
                    </button>
                  </div>
                ) : (
                  <label className="flex cursor-pointer items-center justify-center gap-2 rounded-xl border border-dashed border-[#DCE2E9] py-3 text-xs font-semibold text-[#10243A] transition hover:bg-[#F4F6F8]">
                    <ImagePlus className="h-4 w-4 text-[#2778D4]" />
                    Зураг сонгох (зөвхөн хөтөч дээр урьдчилан харагдана)
                    <input type="file" accept="image/*" onChange={handlePhotoChange} className="hidden" />
                  </label>
                )}
              </div>

              {/* DEMO AI pre-triage */}
              <div className="rounded-2xl border border-[#2778D4]/30 bg-white p-3.5">
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <Sparkles className="h-4 w-4 text-[#2778D4]" />
                    <span className="text-sm font-bold text-[#10243A]">AI урьдчилсан үнэлгээ (DEMO)</span>
                  </div>
                  <button
                    type="button"
                    onClick={() => setAiResult(runDemoTriage(selectedCategory, description))}
                    className="rounded-lg bg-[#2778D4] px-3 py-1.5 text-xs font-semibold text-white hover:bg-[#1E63B3]"
                  >
                    Шалгах
                  </button>
                </div>
                {aiResult && (
                  <div className="mt-3 space-y-2 border-t border-[#E7ECF1] pt-3 text-xs">
                    <div className="flex items-center justify-between">
                      <span className="font-semibold text-[#10243A]">
                        Санал: {CATEGORY_META[aiResult.suggestedCategory].titleMn}
                      </span>
                      <PriorityBadge priority={aiResult.suggestedPriority} />
                    </div>
                    <p className="text-[#4D6073]">{aiResult.summary}</p>
                    <div className="rounded-lg bg-[#EAF3FD] p-2 text-[#10243A]">
                      <strong>Зөвлөмж:</strong> {aiResult.citizenFirstAidTip}
                    </div>
                    <p className="text-[11px] text-[#7B8C9E]">{aiResult.disclaimer}</p>
                  </div>
                )}
              </div>

              <button
                type="button"
                onClick={() => setStep('CONFIRM')}
                className="flex h-12 w-full items-center justify-center rounded-xl bg-[#E53935] text-sm font-bold text-white transition hover:bg-[#C62828]"
              >
                Баталгаажуулах алхам руу
              </button>
            </div>
          )}

          {step === 'CONFIRM' && (
            <div className="space-y-4">
              <div className="rounded-2xl border-2 border-[#E53935]/35 bg-white p-5">
                <h3 className="font-display text-lg font-bold text-[#10243A]">
                  SOS дуудлага илгээхэд бэлэн (DEMO)
                </h3>
                <dl className="mt-3 space-y-2 border-t border-[#E7ECF1] pt-3 text-xs sm:text-sm">
                  <Row label="Тусламжийн төрөл" value={catMeta.titleMn} color={catMeta.color} />
                  <Row label="Хүлээн авах байгууллага" value={catMeta.orgNameMn} />
                  <Row label="Утасны дугаар" value={phoneNumber} mono />
                  <Row label="Байршил" value={location.addressMn} />
                  <Row
                    label="Координат"
                    value={`${location.latitude.toFixed(4)}, ${location.longitude.toFixed(4)}`}
                    mono
                  />
                  <Row label="Нарийвчлал" value={`±${Math.round(location.accuracyMeters)} м`} mono />
                  {aiResult && (
                    <Row label="AI санал түвшин" value={aiResult.suggestedPriority} />
                  )}
                </dl>
                <p className="mt-3 rounded-xl bg-[#F4F6F8] p-3 text-xs text-[#4D6073]">
                  <strong>Тайлбар:</strong> {description.trim() || 'Тайлбар оруулаагүй'}
                </p>
              </div>

              <button
                type="button"
                onClick={() => {
                  const created = onSubmit(
                    selectedCategory,
                    description,
                    photoDataUrl,
                    aiResult?.suggestedPriority ?? null,
                  );
                  setSubmittedCall(created);
                  setStep('SENT');
                }}
                className="flex h-13 w-full items-center justify-center gap-2 rounded-2xl bg-[#E53935] text-sm font-bold text-white shadow-lg shadow-[#E53935]/25 transition hover:bg-[#C62828]"
              >
                <Send className="h-4 w-4" />
                SOS ДУУДЛАГА ИЛГЭЭХ (DEMO)
              </button>
            </div>
          )}

          {step === 'SENT' && submittedCall && (
            <div className="flex flex-col items-center rounded-2xl border border-[#24966D]/35 bg-white p-6 text-center">
              <div className="flex h-16 w-16 items-center justify-center rounded-full bg-[#E8F6F0] text-[#24966D]">
                <CheckCircle2 className="h-9 w-9" />
              </div>
              <h3 className="font-display mt-3 text-xl font-bold text-[#10243A]">
                SOS дуудлага амжилттай бүртгэгдлээ
              </h3>
              <div className="mt-3 rounded-xl bg-[#F4F6F8] px-4 py-2 font-mono-code text-sm font-bold text-[#10243A]">
                ID: {submittedCall.id}
              </div>
              <p className="mt-2 max-w-md text-xs text-[#4D6073] sm:text-sm">
                <strong>{CATEGORY_META[submittedCall.category].orgNameMn}</strong>-ийн DEMO хяналтын самбарт шууд илгээгдлээ. Энэ нь бодит аврах ажиллагаа эхлүүлэхгүй.
              </p>
              <div className="mt-5 flex w-full flex-col gap-2 sm:flex-row">
                <button
                  type="button"
                  onClick={onTrackCall}
                  className="h-11 flex-1 rounded-xl bg-[#10243A] text-sm font-semibold text-white hover:bg-[#1C3858]"
                >
                  Дуудлагын явц харах
                </button>
                <button
                  type="button"
                  onClick={() => onOpenOrgDashboard(submittedCall.organizationId)}
                  className="h-11 flex-1 rounded-xl border border-[#DCE2E9] bg-white text-sm font-semibold text-[#10243A] hover:bg-[#F4F6F8]"
                >
                  Байгууллагын самбарт шалгах
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

function Row({ label, value, color, mono }: { label: string; value: string; color?: string; mono?: boolean }) {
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
