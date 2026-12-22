import { useState } from 'react';
import {
  AlertCircle,
  LayoutDashboard,
  Lock,
  MessageSquare,
  Phone,
  ShieldCheck,
  Siren,
  User,
  Users,
} from 'lucide-react';
import { DemoBanner } from '../components/DemoBanner';
import type { AppMode } from '../types/speed';

interface AuthViewProps {
  firebaseConfigured: boolean;
  onDemoPhoneSuccess: (phoneDigits: string, fullName: string) => void;
  onQuickEnterRole: (mode: AppMode) => void;
  onGoogleSignIn: () => Promise<void>;
}

export function AuthView({
  firebaseConfigured,
  onDemoPhoneSuccess,
  onQuickEnterRole,
  onGoogleSignIn,
}: AuthViewProps) {
  const [phoneDigits, setPhoneDigits] = useState('99110001');
  const [fullName, setFullName] = useState('');
  const [otpCode, setOtpCode] = useState('');
  const [otpSent, setOtpSent] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [isGoogleLoading, setIsGoogleLoading] = useState(false);

  const handleSendOtp = () => {
    if (phoneDigits.length !== 8) {
      setErrorMsg('8 оронтой утасны дугаар оруулна уу.');
      return;
    }
    setErrorMsg(null);
    setOtpSent(true);
  };

  const handleVerifyOtp = () => {
    if (otpCode !== '123456') {
      setErrorMsg('OTP код буруу байна. DEMO код: 123456');
      return;
    }
    setErrorMsg(null);
    onDemoPhoneSuccess(phoneDigits, fullName);
  };

  const handleGoogleClick = async () => {
    setErrorMsg(null);
    setIsGoogleLoading(true);
    try {
      await onGoogleSignIn();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : 'Google нэвтрэлт амжилтгүй боллоо.');
    } finally {
      setIsGoogleLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#F4F6F8]">
      {/* Deep navy enterprise hero header matching Android AuthScreen */}
      <div className="bg-gradient-to-b from-[#10243A] to-[#1C3858] px-6 py-10 text-center text-white">
        <div className="mx-auto max-w-2xl">
          <div className="mx-auto mb-4 flex h-20 w-20 items-center justify-center rounded-3xl border border-white/20 bg-white/10 p-2.5 backdrop-blur-xs">
            <img
              src="/assets/speed_logo_mark.png"
              alt="SPEED лого"
              className="h-full w-full object-contain"
            />
          </div>
          <div className="mb-2 inline-flex items-center gap-1.5 rounded-full border border-[#F87117]/40 bg-[#F87117]/20 px-3 py-1 text-xs font-bold tracking-wide text-[#FFD7BC]">
            <ShieldCheck className="h-3.5 w-3.5" />
            WEB DEMO ХУВИЛБАР
          </div>
          <h1 className="font-display text-3xl font-extrabold tracking-tight sm:text-4xl">
            SPEED
          </h1>
          <p className="mt-2 text-sm text-white/85 sm:text-base">
            Нэгдсэн шуурхай тусламж, SOS дуудлагын ухаалаг платформ
          </p>
        </div>
      </div>

      <main className="mx-auto max-w-5xl px-4 py-6 sm:px-6 sm:py-8">
        <div className="mb-5">
          <DemoBanner />
        </div>

        <div className="grid gap-6 lg:grid-cols-2">
          {/* Phone OTP Card */}
          <div className="rounded-2xl border border-[#DCE2E9] bg-white p-6 shadow-xs">
            <div className="flex items-start justify-between gap-2">
              <div>
                <h2 className="font-display text-xl font-bold text-[#10243A]">
                  Утасны дугаараар нэвтрэх
                </h2>
                <p className="mt-1 text-xs text-[#4D6073]">
                  Бодит SMS OTP нь Firebase Phone Auth тохиргоо шаарддаг. Туршилтад{' '}
                  <strong className="font-mono-code text-[#10243A]">123456</strong> кодыг ашиглана уу.
                </p>
              </div>
              <span className="shrink-0 rounded-md bg-[#FFF1E7] px-2 py-1 font-mono-code text-[10px] font-bold text-[#F87117]">
                DEMO OTP
              </span>
            </div>

            <div className="mt-5 space-y-3.5">
              <div>
                <label className="mb-1.5 block text-xs font-semibold text-[#10243A]">
                  Утасны дугаар (+976)
                </label>
                <div className="flex items-center rounded-xl border border-[#DCE2E9] bg-white px-3 focus-within:border-[#10243A] focus-within:ring-2 focus-within:ring-[#10243A]/10">
                  <Phone className="h-4 w-4 text-[#4D6073]" />
                  <span className="ml-2 mr-1.5 text-sm font-bold text-[#10243A]">+976</span>
                  <input
                    type="tel"
                    inputMode="numeric"
                    maxLength={8}
                    value={phoneDigits}
                    onChange={(e) => {
                      setPhoneDigits(e.target.value.replace(/\D/g, '').slice(0, 8));
                      setErrorMsg(null);
                    }}
                    placeholder="99110001"
                    className="w-full py-2.5 text-sm text-[#10243A] outline-none"
                  />
                </div>
              </div>

              <div>
                <label className="mb-1.5 block text-xs font-semibold text-[#10243A]">
                  Овог, нэр (Шинэ бүртгэл)
                </label>
                <div className="flex items-center rounded-xl border border-[#DCE2E9] bg-white px-3 focus-within:border-[#10243A] focus-within:ring-2 focus-within:ring-[#10243A]/10">
                  <User className="h-4 w-4 text-[#4D6073]" />
                  <input
                    type="text"
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    placeholder="Жишээ: Б. Бат-Эрдэнэ"
                    className="ml-2 w-full py-2.5 text-sm text-[#10243A] outline-none"
                  />
                </div>
              </div>

              {otpSent && (
                <div>
                  <label className="mb-1.5 block text-xs font-semibold text-[#10243A]">
                    SMS OTP код (Demo: 123456)
                  </label>
                  <div className="flex items-center rounded-xl border border-[#24966D]/50 bg-[#E8F6F0]/40 px-3">
                    <Lock className="h-4 w-4 text-[#24966D]" />
                    <input
                      type="text"
                      inputMode="numeric"
                      maxLength={6}
                      value={otpCode}
                      onChange={(e) => {
                        setOtpCode(e.target.value.replace(/\D/g, '').slice(0, 6));
                        setErrorMsg(null);
                      }}
                      placeholder="123456"
                      className="ml-2 w-full bg-transparent py-2.5 font-mono-code text-sm font-semibold text-[#10243A] outline-none"
                    />
                    <button
                      type="button"
                      onClick={() => setOtpCode('123456')}
                      className="whitespace-nowrap rounded-lg px-2 py-1 text-xs font-bold text-[#24966D] hover:bg-[#24966D]/10"
                    >
                      Бөглөх
                    </button>
                  </div>
                </div>
              )}

              {errorMsg && (
                <div className="flex items-center gap-2 rounded-xl bg-[#FDECEC] px-3 py-2.5 text-xs font-medium text-[#E53935]">
                  <AlertCircle className="h-4 w-4 shrink-0" />
                  <span>{errorMsg}</span>
                </div>
              )}

              {!otpSent ? (
                <button
                  type="button"
                  onClick={handleSendOtp}
                  className="flex h-11 w-full items-center justify-center gap-2 rounded-xl bg-[#10243A] text-sm font-semibold text-white transition hover:bg-[#1C3858]"
                >
                  <MessageSquare className="h-4 w-4" />
                  SMS OTP код илгээх
                </button>
              ) : (
                <button
                  type="button"
                  onClick={handleVerifyOtp}
                  className="flex h-11 w-full items-center justify-center gap-2 rounded-xl bg-[#24966D] text-sm font-semibold text-white transition hover:bg-[#1E7E5C]"
                >
                  Баталгаажуулж нэвтрэх
                </button>
              )}

              <div className="relative py-2">
                <div className="absolute inset-0 flex items-center">
                  <div className="w-full border-t border-[#E7ECF1]" />
                </div>
                <div className="relative flex justify-center text-xs">
                  <span className="bg-white px-3 text-[#7B8C9E]">эсвэл</span>
                </div>
              </div>

              <button
                type="button"
                disabled={isGoogleLoading || !firebaseConfigured}
                onClick={handleGoogleClick}
                className={`flex h-11 w-full items-center justify-center gap-2 rounded-xl border text-sm font-semibold transition ${
                  firebaseConfigured
                    ? 'border-[#DCE2E9] bg-white text-[#10243A] hover:bg-[#F4F6F8]'
                    : 'cursor-not-allowed border-[#E7ECF1] bg-[#F4F6F8] text-[#7B8C9E]'
                }`}
              >
                {isGoogleLoading ? (
                  <span>Нэвтэрч байна...</span>
                ) : firebaseConfigured ? (
                  <span>Google бүртгэлээр нэвтрэх (Firebase Cloud)</span>
                ) : (
                  <span>Firebase Cloud тохиргоо идэвхгүй (Local Demo)</span>
                )}
              </button>
            </div>
          </div>

          {/* Quick Role Access Card */}
          <div className="rounded-2xl border border-[#DCE2E9] bg-white p-6 shadow-xs">
            <h2 className="font-display text-xl font-bold text-[#10243A]">
              Demo системийн хурдан хандалт
            </h2>
            <p className="mt-1 text-xs text-[#4D6073]">
              Гурван тусдаа хэсгийг бодит цагийн уялдаатайгаар шууд туршиж үзэх:
            </p>

            <div className="mt-5 space-y-3">
              <RoleCard
                title="Иргэний апп"
                subtitle="Байршил баталгаажуулах, SOS дуудлага илгээх, AI туслах, хянах"
                icon={<Siren className="h-5 w-5 text-[#E53935]" />}
                bg="bg-[#FDECEC]"
                border="border-[#E53935]/25 hover:border-[#E53935]/60"
                onClick={() => onQuickEnterRole('CITIZEN')}
              />
              <RoleCard
                title="Байгууллагын хяналтын систем"
                subtitle="Эмнэлэг, Цагдаа, Гал, Аврах dashboard, KPI, газрын зураг, баг томилох"
                icon={<LayoutDashboard className="h-5 w-5 text-[#2778D4]" />}
                bg="bg-[#EAF3FD]"
                border="border-[#2778D4]/25 hover:border-[#2778D4]/60"
                onClick={() => onQuickEnterRole('ORGANIZATION')}
              />
              <RoleCard
                title="Аврах багийн ажлын систем"
                subtitle="Томилогдсон дуудлага, чиглэлийн шугам, төлөв шинэчлэх, тайлан"
                icon={<Users className="h-5 w-5 text-[#24966D]" />}
                bg="bg-[#E8F6F0]"
                border="border-[#24966D]/25 hover:border-[#24966D]/60"
                onClick={() => onQuickEnterRole('RESCUE_TEAM')}
              />
            </div>

            <div className="mt-5 rounded-xl border border-[#E7ECF1] bg-[#F4F6F8] p-3.5 text-xs text-[#4D6073]">
              <p className="font-semibold text-[#10243A]">Яаралтай тусламжийн дугаарууд:</p>
              <div className="mt-2 grid grid-cols-4 gap-2 text-center font-mono-code text-xs font-bold">
                <div className="rounded-lg bg-white py-1.5 text-[#EF6C00]">101 Гал</div>
                <div className="rounded-lg bg-white py-1.5 text-[#1A4E8A]">102 Цагдаа</div>
                <div className="rounded-lg bg-white py-1.5 text-[#2778D4]">103 Эмнэлэг</div>
                <div className="rounded-lg bg-white py-1.5 text-[#00796B]">105 Аврах</div>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}

function RoleCard({
  title,
  subtitle,
  icon,
  bg,
  border,
  onClick,
}: {
  title: string;
  subtitle: string;
  icon: React.ReactNode;
  bg: string;
  border: string;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className={`flex w-full items-center gap-3.5 rounded-2xl border p-4 text-left transition hover:shadow-xs ${bg} ${border}`}
    >
      <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-full bg-white shadow-xs">
        {icon}
      </div>
      <div className="min-w-0 flex-1">
        <div className="text-sm font-bold text-[#10243A]">{title}</div>
        <div className="mt-0.5 text-xs text-[#4D6073]">{subtitle}</div>
      </div>
    </button>
  );
}
