import { useRef, useState } from 'react';
import {
  AlertTriangle,
  Camera,
  Image as ImageIcon,
  Mic,
  Send,
  ShieldAlert,
  Siren,
  Sparkles,
  Square,
  Trash2,
  Video,
  X,
} from 'lucide-react';
import { FirstAidCard } from '../components/FirstAidCard';
import { CATEGORY_META } from '../data/speedDemoData';
import { findGuidesByIds } from '../data/firstAidLibrary';
import { runDemoAssistantReply } from '../lib/demoAiEngine';
import { formatClock } from '../lib/geo';
import type {
  AiChatMessage,
  EmergencyCategoryId,
  LocationState,
  PrivacyRetention,
} from '../types/speed';

interface AiAssistantViewProps {
  location: LocationState;
  onTriggerSosHandoff: (category: EmergencyCategoryId, summary: string) => void;
}

const SAMPLE_PROMPTS = [
  'Би мотоциклоос унаад хөлөө хөдөлгөж чадахгүй байна, маш их өвдөж байна',
  'Гараа халуун усанд түлчихлээ, яах вэ?',
  'Гүн зүсэгдээд цус зогсохгүй байна',
  'Ойр байгаа хүн гэнэт ухаан алдаад уналаа',
];

const WELCOME_MSG: AiChatMessage = {
  id: 'welcome',
  isFromUser: false,
  text: 'Сайн байна уу! Би SPEED AI ТУСЛАХ (Web DEMO). Та текст бичих, дуу хоолой, зураг болон видео хавсарган нөхцөл байдлаа хуваалцаарай. Би зурагт анхны тусламжийн заавар болон шаардлагатай үед SOS дуудлага бэлтгэхэд тусална.',
  timestampMillis: Date.now(),
};

export function AiAssistantView({ location, onTriggerSosHandoff }: AiAssistantViewProps) {
  const [messages, setMessages] = useState<AiChatMessage[]>([WELCOME_MSG]);
  const [input, setInput] = useState('');
  const [hasAudioConsent, setHasAudioConsent] = useState(false);
  const [hasMediaConsent, setHasMediaConsent] = useState(false);
  const [retention, setRetention] = useState<PrivacyRetention>('SESSION_ONLY');
  const [showPrivacyModal, setShowPrivacyModal] = useState(false);
  const [pendingConsent, setPendingConsent] = useState<'AUDIO' | 'MEDIA' | null>(null);
  const [sosCategory, setSosCategory] = useState<EmergencyCategoryId | null>(null);

  const [isRecording, setIsRecording] = useState(false);
  const [recordingSec, setRecordingSec] = useState(0);
  const [pendingAudioSec, setPendingAudioSec] = useState<number | null>(null);
  const [pendingImage, setPendingImage] = useState<string | null>(null);
  const [pendingVideo, setPendingVideo] = useState<{ url: string; name: string } | null>(null);

  const timerRef = useRef<number | null>(null);
  const imageInputRef = useRef<HTMLInputElement | null>(null);
  const cameraInputRef = useRef<HTMLInputElement | null>(null);
  const videoInputRef = useRef<HTMLInputElement | null>(null);
  const pendingMediaActionRef = useRef<'PHOTO' | 'CAMERA' | 'VIDEO' | null>(null);

  const latestAi = [...messages].reverse().find((m) => m.aiResponse)?.aiResponse ?? null;
  const highlightSos = Boolean(latestAi?.shouldHighlightSos || latestAi?.isCriticalRedFlag);

  const startDemoRecording = () => {
    setIsRecording(true);
    setRecordingSec(0);
    timerRef.current = window.setInterval(() => {
      setRecordingSec((s) => s + 1);
    }, 1000);
  };

  const stopDemoRecording = () => {
    if (timerRef.current) window.clearInterval(timerRef.current);
    timerRef.current = null;
    setIsRecording(false);
    setPendingAudioSec(Math.max(1, recordingSec));
    setRecordingSec(0);
  };

  const triggerMediaPicker = (kind: 'PHOTO' | 'CAMERA' | 'VIDEO') => {
    if (!hasMediaConsent) {
      pendingMediaActionRef.current = kind;
      setPendingConsent('MEDIA');
      return;
    }
    if (kind === 'PHOTO') imageInputRef.current?.click();
    else if (kind === 'CAMERA') cameraInputRef.current?.click();
    else videoInputRef.current?.click();
  };

  const handleSend = (overrideText?: string) => {
    const cleanText = (overrideText ?? input).trim();
    if (!cleanText && !pendingAudioSec && !pendingImage && !pendingVideo) return;

    const userMsg: AiChatMessage = {
      id: `u_${Date.now()}`,
      isFromUser: true,
      text: cleanText,
      timestampMillis: Date.now(),
      audioDurationSeconds: pendingAudioSec ?? undefined,
      imagePreviewUrl: pendingImage ?? undefined,
      videoPreviewUrl: pendingVideo?.url,
      videoName: pendingVideo?.name,
    };

    const reply = runDemoAssistantReply(
      cleanText,
      Boolean(pendingAudioSec),
      Boolean(pendingImage),
      Boolean(pendingVideo),
    );
    const aiMsg: AiChatMessage = {
      id: `ai_${Date.now() + 1}`,
      isFromUser: false,
      text: reply.summary,
      timestampMillis: Date.now() + 1,
      aiResponse: reply,
    };

    setMessages((prev) => [...prev, userMsg, aiMsg]);
    setInput('');
    setPendingAudioSec(null);
    setPendingImage(null);
    setPendingVideo(null);
  };

  const buildHandoffSummary = (): { category: EmergencyCategoryId; summary: string } => {
    const lastUser = [...messages].reverse().find((m) => m.isFromUser);
    const cat = latestAi?.recommendedCategory ?? 'MEDICAL';
    const parts: string[] = [];
    if (lastUser?.text) parts.push(`Иргэний тайлбар: ${lastUser.text}`);
    if (latestAi?.summary) parts.push(`AI товч дүгнэлт: ${latestAi.summary}`);
    if (latestAi?.observedFacts.length) {
      parts.push(`Ажиглагдсан зүйл: ${latestAi.observedFacts.join('; ')}`);
    }
    return {
      category: cat,
      summary: parts.join('\n') || `${CATEGORY_META[cat].titleMn} — SPEED AI туслахаас шилжүүлэв.`,
    };
  };

  return (
    <div className="mx-auto flex h-[calc(100vh-145px)] max-w-4xl flex-col overflow-hidden bg-[#F4F6F8] sm:my-4 sm:h-[calc(100vh-160px)] sm:rounded-3xl sm:border sm:border-[#DCE2E9] sm:shadow-xs">
      {/* Sub-header */}
      <div className="flex items-center justify-between border-b border-[#E7ECF1] bg-white px-4 py-3">
        <div className="flex items-center gap-2.5">
          <div className="flex h-10 w-10 items-center justify-center rounded-full bg-[#EAF3FD] text-[#2778D4]">
            <Sparkles className="h-5 w-5" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h2 className="font-display text-sm font-extrabold text-[#10243A] sm:text-base">
                SPEED AI ТУСЛАХ
              </h2>
              <span className="rounded bg-[#FFF1E7] px-1.5 py-0.5 text-[10px] font-bold text-[#F87117]">
                WEB DEMO
              </span>
            </div>
            <p className="text-[11px] text-[#4D6073]">
              Frontend-д API key агуулаагүй · Зурагт заавар + анхан шатны DEMO үнэлгээ
            </p>
          </div>
        </div>
        <button
          type="button"
          onClick={() => setShowPrivacyModal(true)}
          className="inline-flex items-center gap-1.5 rounded-xl border border-[#DCE2E9] px-3 py-1.5 text-xs font-semibold text-[#10243A] hover:bg-[#F4F6F8]"
        >
          <ShieldAlert className="h-4 w-4 text-[#2778D4]" />
          <span className="hidden sm:inline">Нууцлал</span>
        </button>
      </div>

      {/* Chat feed */}
      <div className="flex-1 space-y-3.5 overflow-y-auto p-4">
        <div className="rounded-xl border border-[#F87117]/30 bg-[#FFF1E7] px-3 py-2 text-xs text-[#10243A]">
          <strong>Санамж:</strong> AI нь эмнэлгийн онош тавихгүй, эмийн тун заахгүй, эмчийг орлохгүй. Амь насанд аюултай үед{' '}
          <strong className="font-mono-code">101, 102, 103, 105</strong> руу шууд залгана уу.
        </div>

        {messages.length <= 1 && (
          <div className="space-y-1.5">
            <p className="text-xs font-semibold text-[#4D6073]">Жишээ асуултууд:</p>
            <div className="grid gap-2 sm:grid-cols-2">
              {SAMPLE_PROMPTS.map((q) => (
                <button
                  key={q}
                  type="button"
                  onClick={() => handleSend(q)}
                  className="rounded-xl border border-[#DCE2E9] bg-white p-2.5 text-left text-xs text-[#10243A] transition hover:border-[#2778D4]/50"
                >
                  “{q}”
                </button>
              ))}
            </div>
          </div>
        )}

        {messages.map((msg) =>
          msg.isFromUser ? (
            <div key={msg.id} className="flex justify-end">
              <div className="max-w-[85%] space-y-2 rounded-2xl rounded-tr-sm bg-[#10243A] p-3 text-white">
                {msg.imagePreviewUrl && (
                  <img
                    src={msg.imagePreviewUrl}
                    alt="Илгээсэн зураг"
                    className="max-h-44 w-full rounded-xl object-cover"
                  />
                )}
                {msg.videoPreviewUrl && (
                  <div className="rounded-xl bg-white/10 p-2 text-xs">
                    Видео хавсаргасан: {msg.videoName}
                  </div>
                )}
                {msg.audioDurationSeconds && (
                  <div className="flex items-center gap-1.5 text-xs text-[#FFD7BC]">
                    <Mic className="h-3.5 w-3.5" />
                    Аудио бичлэг ({msg.audioDurationSeconds} сек)
                  </div>
                )}
                {msg.text && <p className="text-sm">{msg.text}</p>}
                <div className="flex items-center justify-end gap-3 text-[10px] text-white/70">
                  <span>{formatClock(msg.timestampMillis)}</span>
                  <button
                    type="button"
                    onClick={() => setMessages((prev) => prev.filter((m) => m.id !== msg.id))}
                    className="underline hover:text-white"
                  >
                    Устгах
                  </button>
                </div>
              </div>
            </div>
          ) : (
            <div key={msg.id} className="flex justify-start">
              <div
                className={`w-full max-w-[95%] space-y-3 rounded-2xl rounded-tl-sm border bg-white p-4 ${
                  msg.aiResponse?.isCriticalRedFlag ? 'border-[#E53935]' : 'border-[#DCE2E9]'
                }`}
              >
                {!msg.aiResponse ? (
                  <p className="text-sm text-[#10243A]">{msg.text}</p>
                ) : (
                  <>
                    {msg.aiResponse.isCriticalRedFlag && (
                      <div className="rounded-xl bg-[#E53935] p-3 text-white">
                        <div className="flex items-center gap-1.5 text-xs font-extrabold">
                          <AlertTriangle className="h-4 w-4" />
                          ЯАРАЛТАЙ АЮУЛТАЙ НӨХЦӨЛ!
                        </div>
                        <p className="mt-1 text-xs">
                          Нэмэлт асуултаар цаг алдахгүйгээр нэн даруй{' '}
                          {CATEGORY_META[msg.aiResponse.recommendedCategory].hotline} болон SPEED SOS дуудна уу.
                        </p>
                        <button
                          type="button"
                          onClick={() => setSosCategory(msg.aiResponse!.recommendedCategory)}
                          className="mt-2.5 flex w-full items-center justify-center gap-1.5 rounded-lg bg-white py-2 text-xs font-bold text-[#E53935]"
                        >
                          <Siren className="h-4 w-4" />
                          SPEED SOS одоо илгээх
                        </button>
                      </div>
                    )}

                    {msg.aiResponse.transcript && (
                      <div className="rounded-lg bg-[#EAF3FD] p-2.5 text-xs text-[#10243A]">
                        <strong className="text-[#2778D4]">Ярианы тэмдэглэл:</strong>{' '}
                        {msg.aiResponse.transcript}
                      </div>
                    )}

                    <p className="text-sm font-medium text-[#10243A]">{msg.aiResponse.summary}</p>

                    <div className="space-y-2 rounded-xl bg-[#F4F6F8] p-3 text-xs">
                      <div>
                        <div className="font-bold text-[#2778D4]">Ажиглагдсан бодит мэдээлэл:</div>
                        <ul className="mt-1 list-disc pl-4 text-[#10243A]">
                          {msg.aiResponse.observedFacts.map((f, i) => (
                            <li key={i}>{f}</li>
                          ))}
                        </ul>
                      </div>
                      <div>
                        <div className="font-bold text-[#F87117]">Болзошгүй таамаглал (онош биш):</div>
                        <ul className="mt-1 list-disc pl-4 text-[#4D6073]">
                          {msg.aiResponse.hypotheses.map((h, i) => (
                            <li key={i}>{h}</li>
                          ))}
                        </ul>
                      </div>
                    </div>

                    <div className="grid gap-2.5 sm:grid-cols-2">
                      <div className="rounded-xl bg-[#E8F6F0] p-3 text-xs">
                        <div className="font-bold text-[#24966D]">Аюулгүй алхмууд:</div>
                        <ol className="mt-1 space-y-1 text-[#10243A]">
                          {msg.aiResponse.safeSteps.map((s, i) => (
                            <li key={i}>
                              {i + 1}. {s}
                            </li>
                          ))}
                        </ol>
                      </div>
                      <div className="rounded-xl bg-[#FDECEC] p-3 text-xs">
                        <div className="font-bold text-[#E53935]">Хийж болохгүй үйлдлүүд:</div>
                        <ul className="mt-1 space-y-1 text-[#10243A]">
                          {msg.aiResponse.dontSteps.map((d, i) => (
                            <li key={i}>✕ {d}</li>
                          ))}
                        </ul>
                      </div>
                    </div>

                    {/* Illustrated First-Aid Cards */}
                    <div className="grid gap-3 sm:grid-cols-2">
                      {findGuidesByIds(msg.aiResponse.recommendedGuideIds).map((guide) => (
                        <FirstAidCard key={guide.id} guide={guide} />
                      ))}
                    </div>

                    {!msg.aiResponse.isCriticalRedFlag &&
                      msg.aiResponse.followUpQuestions.length > 0 && (
                        <div className="space-y-1.5">
                          <div className="text-xs font-bold text-[#2778D4]">Тодруулах асуулт:</div>
                          <div className="flex flex-wrap gap-1.5">
                            {msg.aiResponse.followUpQuestions.map((q) => (
                              <button
                                key={q}
                                type="button"
                                onClick={() => handleSend(q)}
                                className="rounded-lg bg-[#EAF3FD] px-2.5 py-1.5 text-left text-xs text-[#10243A] hover:bg-[#D7E9FB]"
                              >
                                {q}
                              </button>
                            ))}
                          </div>
                        </div>
                      )}

                    <p className="border-t border-[#E7ECF1] pt-2 text-[11px] text-[#7B8C9E]">
                      {msg.aiResponse.disclaimer}
                    </p>
                  </>
                )}
              </div>
            </div>
          ),
        )}
      </div>

      {/* Quick SOS Integration Strip */}
      <div
        className={`flex items-center gap-2 overflow-x-auto border-t px-3 py-2 ${
          highlightSos
            ? 'border-[#E53935]/40 bg-[#FDECEC]'
            : 'border-[#E7ECF1] bg-white'
        }`}
      >
        <button
          type="button"
          onClick={() => setSosCategory(buildHandoffSummary().category)}
          className="inline-flex shrink-0 items-center gap-1.5 rounded-full bg-[#E53935] px-3.5 py-1.5 text-xs font-bold text-white"
        >
          <Siren className="h-3.5 w-3.5" />
          SOS тусламж хүсэх
        </button>
        {(['MEDICAL', 'POLICE', 'FIRE', 'RESCUE'] as const).map((catId) => (
          <button
            key={catId}
            type="button"
            onClick={() => setSosCategory(catId)}
            className="shrink-0 rounded-full border border-[#DCE2E9] bg-white px-3 py-1 text-xs font-semibold text-[#10243A] hover:bg-[#F4F6F8]"
          >
            {CATEGORY_META[catId].shortLabelMn}
          </button>
        ))}
      </div>

      {/* Composer */}
      <div className="border-t border-[#E7ECF1] bg-white p-3">
        {(pendingAudioSec || pendingImage || pendingVideo) && (
          <div className="mb-2 flex flex-wrap gap-2">
            {pendingAudioSec && (
              <span className="inline-flex items-center gap-1.5 rounded-lg bg-[#EAF3FD] px-2.5 py-1 text-xs font-semibold text-[#2778D4]">
                Аудио ({pendingAudioSec} сек)
                <button type="button" onClick={() => setPendingAudioSec(null)} aria-label="Авах">
                  <X className="h-3.5 w-3.5" />
                </button>
              </span>
            )}
            {pendingImage && (
              <span className="inline-flex items-center gap-1.5 rounded-lg bg-[#F4F6F8] px-2 py-1 text-xs font-semibold text-[#10243A]">
                <img src={pendingImage} alt="preview" className="h-5 w-5 rounded object-cover" />
                Зураг хавсаргасан
                <button type="button" onClick={() => setPendingImage(null)} aria-label="Авах">
                  <X className="h-3.5 w-3.5" />
                </button>
              </span>
            )}
            {pendingVideo && (
              <span className="inline-flex items-center gap-1.5 rounded-lg bg-[#FFF1E7] px-2.5 py-1 text-xs font-semibold text-[#F87117]">
                Видео: {pendingVideo.name}
                <button type="button" onClick={() => setPendingVideo(null)} aria-label="Авах">
                  <X className="h-3.5 w-3.5" />
                </button>
              </span>
            )}
          </div>
        )}

        {isRecording ? (
          <div className="flex items-center justify-between rounded-xl border border-[#E53935]/40 bg-[#FDECEC] px-3 py-2">
            <span className="flex items-center gap-2 text-xs font-bold text-[#E53935]">
              <span className="h-2.5 w-2.5 animate-pulse rounded-full bg-[#E53935]" />
              Дуу бичиж байна (DEMO)... {recordingSec} сек
            </span>
            <button
              type="button"
              onClick={stopDemoRecording}
              className="inline-flex items-center gap-1 rounded-lg bg-[#E53935] px-3 py-1.5 text-xs font-bold text-white"
            >
              <Square className="h-3 w-3" />
              Зогсоох
            </button>
          </div>
        ) : (
          <div className="flex items-center gap-2">
            <input
              type="text"
              value={input}
              onChange={(e) => setInput(e.target.value)}
              onKeyDown={(e) => e.key === 'Enter' && handleSend()}
              placeholder="Нөхцөл байдлаа бичнэ үү..."
              className="flex-1 rounded-full border border-[#DCE2E9] px-4 py-2.5 text-sm text-[#10243A] outline-none focus:border-[#10243A]"
            />
            <button
              type="button"
              onClick={() => handleSend()}
              className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-[#10243A] text-white hover:bg-[#1C3858]"
              aria-label="Илгээх"
            >
              <Send className="h-4 w-4" />
            </button>
          </div>
        )}

        <div className="mt-2 flex items-center justify-around">
          <ToolbarBtn
            icon={<Mic className="h-4 w-4 text-[#E53935]" />}
            label="Микрофон"
            onClick={() => {
              if (!hasAudioConsent) setPendingConsent('AUDIO');
              else startDemoRecording();
            }}
          />
          <ToolbarBtn
            icon={<Camera className="h-4 w-4 text-[#10243A]" />}
            label="Камер"
            onClick={() => triggerMediaPicker('CAMERA')}
          />
          <ToolbarBtn
            icon={<ImageIcon className="h-4 w-4 text-[#2778D4]" />}
            label="Зураг"
            onClick={() => triggerMediaPicker('PHOTO')}
          />
          <ToolbarBtn
            icon={<Video className="h-4 w-4 text-[#F87117]" />}
            label="Видео"
            onClick={() => triggerMediaPicker('VIDEO')}
          />
        </div>

        {/* Hidden file inputs */}
        <input
          ref={imageInputRef}
          type="file"
          accept="image/*"
          className="hidden"
          onChange={(e) => {
            const f = e.target.files?.[0];
            if (!f) return;
            const r = new FileReader();
            r.onload = () => typeof r.result === 'string' && setPendingImage(r.result);
            r.readAsDataURL(f);
            e.target.value = '';
          }}
        />
        <input
          ref={cameraInputRef}
          type="file"
          accept="image/*"
          capture="environment"
          className="hidden"
          onChange={(e) => {
            const f = e.target.files?.[0];
            if (!f) return;
            const r = new FileReader();
            r.onload = () => typeof r.result === 'string' && setPendingImage(r.result);
            r.readAsDataURL(f);
            e.target.value = '';
          }}
        />
        <input
          ref={videoInputRef}
          type="file"
          accept="video/*"
          className="hidden"
          onChange={(e) => {
            const f = e.target.files?.[0];
            if (!f) return;
            setPendingVideo({ url: URL.createObjectURL(f), name: f.name });
            e.target.value = '';
          }}
        />
      </div>

      {/* Consent Modal */}
      {pendingConsent && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-[#091624]/50 p-4">
          <div className="w-full max-w-md rounded-2xl bg-white p-5 shadow-2xl">
            <h3 className="font-display text-base font-bold text-[#10243A]">
              {pendingConsent === 'AUDIO'
                ? 'Дуу хоолой боловсруулах зөвшөөрөл'
                : 'Зураг, видео боловсруулах зөвшөөрөл'}
            </h3>
            <p className="mt-2 text-xs leading-relaxed text-[#4D6073]">
              Таны зөвшөөрлөөр л медиа мэдээллийг энэ хөтөч дээр урьдчилан харуулна. Web DEMO хувилбарт таны хувийн бичлэгийг гуравдагч байгууллагад илгээхгүй.
            </p>
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setPendingConsent(null)}
                className="rounded-xl px-4 py-2 text-xs font-semibold text-[#4D6073] hover:bg-[#F4F6F8]"
              >
                Цуцлах
              </button>
              <button
                type="button"
                onClick={() => {
                  if (pendingConsent === 'AUDIO') {
                    setHasAudioConsent(true);
                    setPendingConsent(null);
                    startDemoRecording();
                  } else {
                    setHasMediaConsent(true);
                    const next = pendingMediaActionRef.current;
                    setPendingConsent(null);
                    if (next === 'PHOTO') imageInputRef.current?.click();
                    else if (next === 'CAMERA') cameraInputRef.current?.click();
                    else if (next === 'VIDEO') videoInputRef.current?.click();
                  }
                }}
                className="rounded-xl bg-[#10243A] px-4 py-2 text-xs font-bold text-white"
              >
                Зөвшөөрч байна
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Privacy & Retention Modal */}
      {showPrivacyModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-[#091624]/50 p-4">
          <div className="w-full max-w-md space-y-3 rounded-2xl bg-white p-5 shadow-2xl">
            <h3 className="font-display text-base font-bold text-[#10243A]">
              Мэдээллийн нууцлал ба хадгалалт
            </h3>
            <p className="text-xs text-[#4D6073]">Хадгалалтын хугацаа:</p>
            <div className="space-y-2 text-xs">
              {(
                [
                  ['SESSION_ONLY', 'Зөвхөн энэ сессэд'],
                  ['ONE_DAY', '24 цагийн дараа устгах'],
                  ['MANUAL_DELETE', 'Хэрэглэгч гараар устгах'],
                ] as const
              ).map(([val, label]) => (
                <label key={val} className="flex cursor-pointer items-center gap-2 rounded-lg bg-[#F4F6F8] p-2.5">
                  <input
                    type="radio"
                    checked={retention === val}
                    onChange={() => setRetention(val)}
                  />
                  <span>{label}</span>
                </label>
              ))}
            </div>
            <button
              type="button"
              onClick={() => {
                setMessages([WELCOME_MSG]);
                setPendingAudioSec(null);
                setPendingImage(null);
                setPendingVideo(null);
                setShowPrivacyModal(false);
              }}
              className="flex w-full items-center justify-center gap-1.5 rounded-xl border border-[#E53935]/40 py-2.5 text-xs font-bold text-[#E53935] hover:bg-[#FDECEC]"
            >
              <Trash2 className="h-4 w-4" />
              Яриа ба түр медиаг бүрэн устгах
            </button>
            <div className="flex justify-end">
              <button
                type="button"
                onClick={() => setShowPrivacyModal(false)}
                className="rounded-xl bg-[#10243A] px-4 py-2 text-xs font-bold text-white"
              >
                Хаах
              </button>
            </div>
          </div>
        </div>
      )}

      {/* SOS Handoff Confirmation Modal */}
      {sosCategory && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-[#091624]/50 p-4">
          <div className="w-full max-w-md space-y-3 rounded-2xl bg-white p-5 shadow-2xl">
            <h3 className="font-display flex items-center gap-2 text-base font-bold text-[#10243A]">
              <Siren className="h-5 w-5 text-[#E53935]" />
              {CATEGORY_META[sosCategory].titleMn} — SOS дамжуулах
            </h3>
            <p className="text-xs text-[#4D6073]">
              Таны зөвшөөрсөн дараах мэдээллийг л{' '}
              <strong>{CATEGORY_META[sosCategory].orgNameMn} (DEMO)</strong> руу дамжуулна:
            </p>
            <div className="space-y-1 rounded-xl bg-[#F4F6F8] p-3 text-xs text-[#10243A]">
              <div>
                <strong>Байршил:</strong> {location.addressMn}
              </div>
              <div>
                <strong>Нарийвчлал:</strong> ±{Math.round(location.accuracyMeters)} м
              </div>
              <div className="whitespace-pre-line">
                <strong>Товч мэдээлэл:</strong> {buildHandoffSummary().summary}
              </div>
            </div>
            <p className="text-[11px] font-medium text-[#F87117]">
              DEMO горим тул бодит аврах ажиллагаа эхлүүлэхгүй.
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setSosCategory(null)}
                className="rounded-xl px-4 py-2 text-xs font-semibold text-[#4D6073] hover:bg-[#F4F6F8]"
              >
                Цуцлах
              </button>
              <button
                type="button"
                onClick={() => {
                  const summary = buildHandoffSummary().summary;
                  const cat = sosCategory;
                  setSosCategory(null);
                  onTriggerSosHandoff(cat, summary);
                }}
                className="rounded-xl bg-[#E53935] px-4 py-2 text-xs font-bold text-white"
              >
                Зөвшөөрч SOS илгээх
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function ToolbarBtn({
  icon,
  label,
  onClick,
}: {
  icon: React.ReactNode;
  label: string;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="flex flex-col items-center gap-0.5 rounded-xl px-3 py-1.5 text-[11px] font-semibold text-[#10243A] transition hover:bg-[#F4F6F8]"
    >
      {icon}
      <span>{label}</span>
    </button>
  );
}
