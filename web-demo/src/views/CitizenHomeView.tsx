import { useState } from 'react';
import {
  AlertTriangle,
  Bell,
  CheckCircle2,
  ChevronDown,
  ChevronRight,
  ChevronUp,
  History,
  LocateFixed,
  MapPin,
  PhoneCall,
  Sparkles,
  X,
} from 'lucide-react';
import { DemoBanner } from '../components/DemoBanner';
import { StatusBadge } from '../components/Badges';
import { CategoryIcon } from '../components/CategoryIcon';
import { SpeedMap } from '../components/SpeedMap';
import {
  CATEGORY_META,
  EMERGENCY_GUIDES,
  MONGOLIA_PRESETS,
  NEARBY_SUPPORT_CENTERS,
} from '../data/speedDemoData';
import { formatClock, formatTimeAgo } from '../lib/geo';
import type {
  EmergencyCallRecord,
  LocationState,
  MongoliaLocationPreset,
} from '../types/speed';

interface CitizenHomeViewProps {
  userName: string;
  phoneNumber: string;
  location: LocationState;
  myCalls: EmergencyCallRecord[];
  unreadNotifications: number;
  onSosClick: () => void;
  onOpenMyCalls: () => void;
  onOpenAiAssistant: () => void;
  onRequestGps: () => void;
  onConfirmLocation: () => void;
  onApplyPreset: (preset: MongoliaLocationPreset) => void;
  onUpdateManualAddress: (address: string) => void;
}

export function CitizenHomeView({
  userName,
  phoneNumber,
  location,
  myCalls,
  unreadNotifications,
  onSosClick,
  onOpenMyCalls,
  onOpenAiAssistant,
  onRequestGps,
  onConfirmLocation,
  onApplyPreset,
  onUpdateManualAddress,
}: CitizenHomeViewProps) {
  const [showLocationModal, setShowLocationModal] = useState(false);
  const [manualInput, setManualInput] = useState(location.addressMn);
  const [expandedGuide, setExpandedGuide] = useState<string | null>(EMERGENCY_GUIDES[0]?.titleMn ?? null);

  const latestCall = myCalls[0] ?? null;

  return (
    <div className="mx-auto max-w-6xl space-y-5 px-4 py-5 sm:px-6">
      {/* Greeting header */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="font-display text-xl font-bold text-[#10243A] sm:text-2xl">
            Сайн байна уу, {userName}
          </h2>
          <p className="font-mono-code text-xs text-[#4D6073]">{phoneNumber}</p>
        </div>
        <span
          className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-xs font-bold ${
            location.isConfirmed
              ? 'bg-[#E8F6F0] text-[#24966D]'
              : 'bg-[#FFF3E0] text-[#EF6C00]'
          }`}
        >
          {location.isConfirmed ? (
            <CheckCircle2 className="h-3.5 w-3.5" />
          ) : (
            <AlertTriangle className="h-3.5 w-3.5" />
          )}
          {location.isConfirmed ? 'Байршил баталгаажсан' : 'Байршил шалгаагүй'}
        </span>
      </div>

      <DemoBanner />

      <div className="grid gap-5 lg:grid-cols-12">
        {/* Left column: Hero SOS + AI shortcut + Quick Stats */}
        <div className="space-y-4 lg:col-span-5">
          {/* Hero SOS Card */}
          <div className="flex flex-col items-center rounded-3xl border border-[#DCE2E9] bg-white px-6 py-8 text-center shadow-xs">
            <span className="text-xs font-bold tracking-[0.14em] text-[#E53935]">
              ЯАРАЛТАЙ ТУСЛАМЖ
            </span>
            <p className="mt-1 text-sm text-[#4D6073]">
              Тусламж хэрэгтэй үед SOS товч дарна уу
            </p>

            <div className="relative my-7 flex h-52 w-52 items-center justify-center">
              <span className="animate-sos-pulse absolute h-44 w-44 rounded-full bg-[#E53935]/40" />
              <span className="animate-sos-pulse-delayed absolute h-44 w-44 rounded-full bg-[#E53935]/25" />
              <span className="absolute h-48 w-48 rounded-full bg-[#E53935]/10" />
              <button
                type="button"
                onClick={onSosClick}
                className="relative flex h-40 w-40 cursor-pointer flex-col items-center justify-center rounded-full bg-gradient-to-br from-[#EF5350] via-[#E53935] to-[#B71C1C] text-white shadow-xl shadow-[#E53935]/30 transition hover:scale-105 active:scale-95"
              >
                <span className="font-display text-5xl font-extrabold leading-none">SOS</span>
                <span className="mt-1.5 text-[11px] font-bold tracking-wider text-white/95">
                  ДУУДЛАГА ӨГӨХ
                </span>
              </button>
            </div>

            <p className="text-xs text-[#7B8C9E]">
              Дармагц 6 төрлийн тусламж сонгох 3 алхамт цонх нээгдэнэ (DEMO)
            </p>
          </div>

          {/* SPEED AI Assistant shortcut card */}
          <button
            type="button"
            onClick={onOpenAiAssistant}
            className="flex w-full items-center gap-3.5 rounded-2xl border border-[#2778D4]/30 bg-[#EAF3FD] p-4 text-left transition hover:border-[#2778D4]/60 hover:shadow-xs"
          >
            <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-full bg-[#2778D4] text-white shadow-xs">
              <Sparkles className="h-6 w-6" />
            </div>
            <div className="min-w-0 flex-1">
              <div className="flex items-center gap-2">
                <span className="font-display text-base font-extrabold text-[#10243A]">
                  SPEED AI ТУСЛАХ
                </span>
                <span className="rounded bg-[#FFF1E7] px-1.5 py-0.5 text-[10px] font-bold text-[#F87117]">
                  DEMO
                </span>
              </div>
              <p className="mt-0.5 text-xs text-[#4D6073]">
                Дуу хоолой, зураг, видео, зурагт заавраар анхны тусламж авах
              </p>
            </div>
            <ChevronRight className="h-5 w-5 text-[#2778D4]" />
          </button>

          {/* Stats row */}
          <div className="grid grid-cols-2 gap-3">
            <button
              type="button"
              onClick={onOpenMyCalls}
              className="flex items-center gap-3 rounded-2xl border border-[#DCE2E9] bg-white p-4 text-left transition hover:border-[#2778D4]/40"
            >
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#EAF3FD] text-[#2778D4]">
                <History className="h-5 w-5" />
              </div>
              <div>
                <div className="font-display text-xl font-bold text-[#10243A]">{myCalls.length}</div>
                <div className="text-xs text-[#4D6073]">Миний дуудлага</div>
              </div>
            </button>

            <button
              type="button"
              onClick={onOpenMyCalls}
              className="flex items-center gap-3 rounded-2xl border border-[#DCE2E9] bg-white p-4 text-left transition hover:border-[#E53935]/40"
            >
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#FDECEC] text-[#E53935]">
                <Bell className="h-5 w-5" />
              </div>
              <div>
                <div className="font-display text-xl font-bold text-[#10243A]">{unreadNotifications}</div>
                <div className="text-xs text-[#4D6073]">Шинэ мэдэгдэл</div>
              </div>
            </button>
          </div>
        </div>

        {/* Right column: GPS Map + Latest Call */}
        <div className="space-y-4 lg:col-span-7">
          {/* Location Card */}
          <div className="rounded-3xl border border-[#DCE2E9] bg-white p-4 shadow-xs sm:p-5">
            <div className="mb-3 flex items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <LocateFixed className="h-5 w-5 text-[#2778D4]" />
                <h3 className="font-display text-base font-bold text-[#10243A]">
                  Одоогийн GPS байршил
                </h3>
              </div>
              <span className="font-mono-code rounded-md bg-[#EAF3FD] px-2 py-0.5 text-xs font-bold text-[#2778D4]">
                ±{Math.round(location.accuracyMeters)} м
              </span>
            </div>

            <SpeedMap
              heightClass="h-60 sm:h-72"
              focusLatitude={location.latitude}
              focusLongitude={location.longitude}
              accuracyMeters={location.accuracyMeters}
              titleOverlay={location.isUsingGps ? 'Хөтчийн GPS идэвхтэй' : 'Жишиг / гар байршил'}
            />

            <div className="mt-3 space-y-1">
              <p className="text-sm font-semibold text-[#10243A]">{location.addressMn}</p>
              <p className="text-xs text-[#7B8C9E]">
                {location.statusMessageMn} · Шинэчилсэн: {formatClock(location.lastUpdatedMillis)}
              </p>
            </div>

            <div className="mt-3.5 grid gap-2 sm:grid-cols-3">
              <button
                type="button"
                onClick={onRequestGps}
                disabled={location.isFetching}
                className="flex h-10 items-center justify-center gap-1.5 rounded-xl border border-[#DCE2E9] bg-white px-3 text-xs font-semibold text-[#10243A] transition hover:bg-[#F4F6F8] disabled:opacity-60"
              >
                <LocateFixed className="h-4 w-4 text-[#2778D4]" />
                {location.isFetching ? 'Авч байна...' : 'GPS авах'}
              </button>
              <button
                type="button"
                onClick={() => {
                  setManualInput(location.addressMn);
                  setShowLocationModal(true);
                }}
                className="flex h-10 items-center justify-center gap-1.5 rounded-xl border border-[#DCE2E9] bg-white px-3 text-xs font-semibold text-[#10243A] transition hover:bg-[#F4F6F8]"
              >
                <MapPin className="h-4 w-4 text-[#10243A]" />
                Байршил засах
              </button>
              <button
                type="button"
                onClick={onConfirmLocation}
                className={`flex h-10 items-center justify-center gap-1.5 rounded-xl px-3 text-xs font-semibold text-white transition ${
                  location.isConfirmed
                    ? 'bg-[#24966D]/85 hover:bg-[#24966D]'
                    : 'bg-[#24966D] hover:bg-[#1E7E5C]'
                }`}
              >
                <CheckCircle2 className="h-4 w-4" />
                {location.isConfirmed ? 'Баталгаажсан' : 'Баталгаажуулах'}
              </button>
            </div>
          </div>

          {/* Latest Call Preview */}
          {latestCall && (
            <div className="rounded-2xl border border-[#DCE2E9] bg-white p-4 shadow-xs">
              <div className="mb-2 flex items-center justify-between">
                <h3 className="font-display text-sm font-bold text-[#10243A]">Сүүлийн дуудлага</h3>
                <button
                  type="button"
                  onClick={onOpenMyCalls}
                  className="text-xs font-semibold text-[#2778D4] hover:underline"
                >
                  Бүгдийг үзэх
                </button>
              </div>
              <div
                onClick={onOpenMyCalls}
                role="button"
                tabIndex={0}
                onKeyDown={(e) => e.key === 'Enter' && onOpenMyCalls()}
                className="cursor-pointer rounded-xl border border-[#E7ECF1] bg-[#F4F6F8]/60 p-3.5 transition hover:border-[#2778D4]/40"
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="font-mono-code text-xs font-bold text-[#10243A]">{latestCall.id}</span>
                  <StatusBadge status={latestCall.status} />
                </div>
                <div
                  className="mt-1.5 flex items-center gap-1.5 text-sm font-bold"
                  style={{ color: CATEGORY_META[latestCall.category].color }}
                >
                  <CategoryIcon category={latestCall.category} className="h-4 w-4" />
                  {CATEGORY_META[latestCall.category].titleMn}
                </div>
                <p className="mt-1 line-clamp-2 text-xs text-[#4D6073]">{latestCall.description}</p>
                <p className="mt-1 text-[11px] text-[#7B8C9E]">
                  {latestCall.address} · {formatTimeAgo(latestCall.createdAtMillis)}
                </p>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Nearby support centers */}
      <section>
        <h3 className="font-display mb-3 text-lg font-bold text-[#10243A]">
          Ойр орчмын тусламжийн төвүүд
        </h3>
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          {NEARBY_SUPPORT_CENTERS.map((center) => {
            const meta = CATEGORY_META[center.category];
            return (
              <div
                key={center.nameMn}
                className="rounded-2xl border border-[#DCE2E9] bg-white p-4 shadow-xs"
              >
                <div className="flex items-center justify-between">
                  <span style={{ color: meta.color }}>
                    <CategoryIcon category={center.category} className="h-5 w-5" />
                  </span>
                  <span
                    className="inline-flex items-center gap-1 rounded-md px-2 py-0.5 font-mono-code text-xs font-bold"
                    style={{ backgroundColor: meta.containerColor, color: meta.color }}
                  >
                    <PhoneCall className="h-3 w-3" />
                    {center.phone}
                  </span>
                </div>
                <h4 className="mt-2.5 text-sm font-bold text-[#10243A]">{center.nameMn}</h4>
                <p className="mt-1 text-xs text-[#4D6073]">
                  {center.addressMn} · {center.distanceKm} км
                </p>
              </div>
            );
          })}
        </div>
      </section>

      {/* Emergency guides */}
      <section>
        <h3 className="font-display mb-3 text-lg font-bold text-[#10243A]">
          Яаралтай тусламжийн заавар
        </h3>
        <div className="space-y-2.5">
          {EMERGENCY_GUIDES.map((guide) => {
            const meta = CATEGORY_META[guide.category];
            const open = expandedGuide === guide.titleMn;
            return (
              <div
                key={guide.titleMn}
                className="overflow-hidden rounded-2xl border border-[#DCE2E9] bg-white shadow-xs"
              >
                <button
                  type="button"
                  onClick={() => setExpandedGuide(open ? null : guide.titleMn)}
                  className="flex w-full items-center gap-3 px-4 py-3.5 text-left"
                >
                  <span style={{ color: meta.color }}>
                    <CategoryIcon category={guide.category} className="h-5 w-5" />
                  </span>
                  <span className="flex-1 text-sm font-bold text-[#10243A]">{guide.titleMn}</span>
                  {open ? (
                    <ChevronUp className="h-4 w-4 text-[#4D6073]" />
                  ) : (
                    <ChevronDown className="h-4 w-4 text-[#4D6073]" />
                  )}
                </button>
                {open && (
                  <div className="border-t border-[#E7ECF1] px-4 py-3">
                    <ol className="space-y-1.5 text-xs text-[#4D6073] sm:text-sm">
                      {guide.stepsMn.map((step, i) => (
                        <li key={i}>
                          <strong className="text-[#10243A]">{i + 1}.</strong> {step}
                        </li>
                      ))}
                    </ol>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      </section>

      {/* Manual location edit modal */}
      {showLocationModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-[#091624]/50 p-4 backdrop-blur-xs">
          <div className="w-full max-w-lg rounded-2xl bg-white p-5 shadow-2xl">
            <div className="flex items-center justify-between">
              <h3 className="font-display text-lg font-bold text-[#10243A]">
                Байршил гараар оруулах / засах
              </h3>
              <button
                type="button"
                onClick={() => setShowLocationModal(false)}
                className="rounded-lg p-1.5 text-[#4D6073] hover:bg-[#F4F6F8]"
                aria-label="Хаах"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            <textarea
              rows={2}
              value={manualInput}
              onChange={(e) => setManualInput(e.target.value)}
              className="mt-3 w-full rounded-xl border border-[#DCE2E9] p-3 text-sm text-[#10243A] outline-none focus:border-[#10243A]"
              placeholder="Дэлгэрэнгүй хаяг..."
            />
            <p className="mt-3 text-xs font-semibold text-[#4D6073]">
              Монгол Улсын жишиг байршлуудаас сонгох:
            </p>
            <div className="mt-2 max-h-56 space-y-1.5 overflow-y-auto pr-1">
              {MONGOLIA_PRESETS.map((preset) => (
                <button
                  key={preset.nameMn}
                  type="button"
                  onClick={() => {
                    onApplyPreset(preset);
                    setShowLocationModal(false);
                  }}
                  className="w-full rounded-xl bg-[#F4F6F8] px-3 py-2 text-left transition hover:bg-[#EAF3FD]"
                >
                  <div className="text-sm font-semibold text-[#10243A]">{preset.nameMn}</div>
                  <div className="text-xs text-[#4D6073]">{preset.regionMn}</div>
                </button>
              ))}
            </div>
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowLocationModal(false)}
                className="rounded-xl px-4 py-2 text-sm font-semibold text-[#4D6073] hover:bg-[#F4F6F8]"
              >
                Хаах
              </button>
              <button
                type="button"
                onClick={() => {
                  onUpdateManualAddress(manualInput.trim() || location.addressMn);
                  setShowLocationModal(false);
                }}
                className="rounded-xl bg-[#10243A] px-4 py-2 text-sm font-semibold text-white hover:bg-[#1C3858]"
              >
                Хадгалах
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
