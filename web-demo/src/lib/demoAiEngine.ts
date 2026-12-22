import type {
  AiAssistantResponse,
  AiTriageResult,
  CallPriority,
  EmergencyCategoryId,
} from '../types/speed';

const MEDICAL_DISCLAIMER =
  'DEMO AI санамж: Энэхүү үнэлгээ нь туршилтын дүрэмд суурилсан бөгөөд эмнэлгийн онош тавихгүй, эмийн тун заахгүй, эмчийг орлохгүй. Бодит аюулд 101, 102, 103, 105 руу шууд залгана уу.';

export function runDemoTriage(
  selectedCategory: EmergencyCategoryId,
  description: string,
): AiTriageResult {
  const lower = description.toLowerCase();
  let suggestedCategory: EmergencyCategoryId = selectedCategory;
  let suggestedPriority: CallPriority = 'HIGH';

  if (/(ухаан|амьсгал|цус|зүрх|таталт|цээж|унаж|түлэгд)/.test(lower)) {
    suggestedCategory = 'MEDICAL';
    suggestedPriority = 'CRITICAL';
  } else if (/(гал|утаа|шатаж|дэлбэр|оч)/.test(lower)) {
    suggestedCategory = 'FIRE';
    suggestedPriority = 'CRITICAL';
  } else if (/(үер|шуурга|газар хөдл|цас|салхи)/.test(lower)) {
    suggestedCategory = 'DISASTER';
    suggestedPriority = 'HIGH';
  } else if (/(төөр|гац|ууланд|мөс|аврах)/.test(lower)) {
    suggestedCategory = 'RESCUE';
    suggestedPriority = 'HIGH';
  } else if (/(хулгай|зодо|хэрэг|мөргөлд|цонх|маргаан)/.test(lower)) {
    suggestedCategory = 'POLICE';
    suggestedPriority = 'HIGH';
  } else if (selectedCategory === 'OTHER') {
    suggestedPriority = 'MEDIUM';
  }

  return {
    suggestedCategory,
    suggestedPriority,
    summary:
      description.trim().length > 0
        ? `DEMO үнэлгээгээр "${description.trim().slice(0, 120)}" тайлбарт үндэслэн ${suggestedPriority === 'CRITICAL' ? 'онцгой яаралтай' : 'өндөр'} анхаарал шаардлагатай нөхцөл байдал гэж тодорхойллоо.`
        : 'Нөхцөл байдлын дэлгэрэнгүй тайлбар оруулаагүй тул сонгосон ангиллаар урьдчилсан үнэлгээ гаргалаа.',
    missingInfo: [
      'Хэдэн хүн өртсөн эсэх, хүүхэд эсвэл ахмад настай хүн байгаа эсэх',
      'Орц, давхар, хаалганы код эсвэл ойролцоох таних тэмдэг',
      'Хүний ухаан санаа, амьсгал хэвийн байгаа эсэх',
    ],
    operatorAdvice:
      'Байршлын нарийвчлалыг баталгаажуулж, хамгийн ойр боломжит багийг нэн даруй томилно уу. Дуудлага өгөгчтэй шугамыг таслалгүй холбоо барь.',
    citizenFirstAidTip:
      suggestedCategory === 'FIRE'
        ? 'Цахилгаан шат ашиглалгүй яаралтай шатаар гарч, утаанаас холдоно уу.'
        : 'Өөрийн аюулгүй байдлыг эхлээд хангаж, гэмтсэн хүнийг шууд аюулгүй бол хөдөлгөхөөс зайлсхий.',
    disclaimer: MEDICAL_DISCLAIMER,
    isDemoAnalysis: true,
  };
}

export function runDemoAssistantReply(
  text: string,
  hasAudio: boolean,
  hasImage: boolean,
  hasVideo: boolean,
): AiAssistantResponse {
  const lower = text.toLowerCase();

  const isCritical =
    /(ухаан алд|амьсгал|цус зогсохгүй|их цус|цээж өвд|харвалт|гал тогоо|шатаж|утаа|дэлбэр)/.test(lower);

  const isBleeding = /(цус|зүс|шарх|огтол)/.test(lower);
  const isBurn = /(түл|халуун ус|гал|уураар)/.test(lower);
  const isBreathing = /(ухаан|амьсгал|уна|зүрх|таталт)/.test(lower);
  const isFallOrTraffic = /(мотоцикл|уна|осол|мөргөлд|хөл|гар|хугар|төөр|шуурга)/.test(lower);

  const guides: Array<'BLEEDING' | 'BURN' | 'BREATHING' | 'SCENE_SAFETY'> = [];
  if (isBleeding) guides.push('BLEEDING');
  if (isBurn) guides.push('BURN');
  if (isBreathing) guides.push('BREATHING');
  if (isFallOrTraffic || guides.length === 0) guides.push('SCENE_SAFETY');

  let category: EmergencyCategoryId = 'MEDICAL';
  if (isBurn && /(байшин|өрөө|утаа|шатаж)/.test(lower)) category = 'FIRE';
  else if (/(гал|утаа|шатаж)/.test(lower)) category = 'FIRE';
  else if (/(цагдаа|хулгай|зодо)/.test(lower)) category = 'POLICE';
  else if (/(төөр|үер|шуурга|гац)/.test(lower)) category = 'RESCUE';

  const observedFacts: string[] = [];
  if (text.trim()) observedFacts.push(`Хэрэглэгчийн тайлбар: "${text.trim().slice(0, 140)}"`);
  if (hasAudio) observedFacts.push('Дуу хоолойн бичлэг хавсаргагдсан (DEMO горимд текст болгон хөрвүүлэлт идэвхгүй).');
  if (hasImage) observedFacts.push('Зураг хавсаргагдсан — бодит Gemini Vision нь Cloud Run сервер прокси холбогдсон үед шинжилнэ.');
  if (hasVideo) observedFacts.push('Видео хавсаргагдсан — бодит видео шинжилгээ нь сервер прокси тохируулагдсаны дараа идэвхжинэ.');

  const hypotheses: string[] = [];
  if (isFallOrTraffic) hypotheses.push('Зөөлөн эдийн гэмтэл, мултрал эсвэл ясны гэмтэл байх боломжтой (онош биш).');
  if (isBleeding) hypotheses.push('Шархны гүн болон цус алдалтын хурдыг зөвхөн мэргэжлийн эмч үнэлэх боломжтой.');
  if (isBurn) hypotheses.push('Түлэгдэлтийн зэрэг нь арьсны талбай, гүнээс хамаарч өөр байж болно.');
  if (hypotheses.length === 0) hypotheses.push('Бүрэн нөхцөл байдлыг нэмэлт мэдээлэл болон мэргэжлийн ажилтан баталгаажуулна.');

  const safeSteps: string[] = isBleeding
    ? [
        'Гараа цэвэрлэж, цэвэр даавуу эсвэл самбайгаар шарх дээр шууд, тогтмол даралт өгнө.',
        'Даавуу цусаар нэвтэрсэн ч доод давхаргыг авалгүй дээрээс нь давхарлан дарна.',
        'Боломжтой бол гэмтсэн мөчийг зүрхний түвшнээс дээш өргөнө.',
      ]
    : isBurn
      ? [
          'Түлэгдэх эх үүсвэрээс холдож, сэрүүн урсгал усаар 10–20 минут хөргөнө.',
          'Арьсанд наалдаагүй бол цаг, бөгж, бариу хувцсыг болгоомжтой авна.',
          'Цэвэр, наалдахгүй боолт эсвэл хүнсний хальсаар зөөлөн бүрхэнэ.',
        ]
      : isBreathing
        ? [
            'Орчны аюулгүй байдлыг шалгаад, мөрнөөс зөөлөн товшиж хариу шалгана.',
            'Амьсгал хэвийн эсэхийг 10 секунд хүртэл ажиглана.',
            'Амьсгалахгүй бол нэн даруй 103 дуудаж цээжний шахалт эхлүүлнэ.',
          ]
        : [
            'Эхлээд өөрийн болон эргэн тойрны хүмүүсийн аюулгүй байдлыг хангана.',
            'Хохирогчид шууд аюул (гал, хөдөлгөөн, утаа) заналхийлээгүй бол хөдөлгөхөөс зайлсхий.',
            'GPS байршлаа баталгаажуулан шаардлагатай бол SPEED SOS дуудлага илгээнэ.',
          ];

  const dontSteps: string[] = isBurn
    ? ['Тос, шүдний оо, мөс шууд түрхэхгүй.', 'Үүссэн цэврүүг хагалахгүй.']
    : isBleeding
      ? ['Шарханд зоогдсон гаднын биетийг сугалахгүй.', 'Цус нэвтэрсэн эхний даавууг хуулахгүй.']
      : ['Гэмтсэн мөчийг хүчээр тэгшлэх, огцом хөдөлгөхгүй.', 'Мэргэжлийн зөвлөмжгүйгээр эм, уусмал өгөхгүй.'];

  return {
    transcript: hasAudio ? 'DEMO горим: бодит аудио хөрвүүлэлт сервер AI прокси шаарддаг.' : '',
    summary: isCritical
      ? 'ЯАРАЛТАЙ АНХААР: Ноцтой эрсдэлтэй шинж тэмдэг илэрлээ. Нэмэлт асуултаар цаг алдахгүйгээр нэн даруй 101/102/103/105 эсвэл доорх SPEED SOS товчийг ашиглана уу.'
      : 'Нөхцөл байдлыг анхан шатанд үнэллээ (DEMO горим). Аюулгүй байдлаа ханган доорх алхамчилсан зааврыг дагана уу.',
    observedFacts,
    hypotheses,
    warningSigns: [
      'Ухаан балартах, хариу үйлдэл сулрах',
      'Амьсгал давчдах, цээж хүчтэй өвдөх',
      'Зогсохгүй цус алдах эсвэл биеийн байдал огцом муудах',
    ],
    safeSteps,
    dontSteps,
    followUpQuestions: isCritical
      ? []
      : [
          'Гэмтсэн эсвэл тусламж хэрэгтэй хүн ухаантай, амьсгал хэвийн үү?',
          'Ойр орчимд гал, утаа, замын хөдөлгөөний шууд аюул байна уу?',
        ],
    recommendedGuideIds: guides,
    recommendedCategory: category,
    shouldHighlightSos: isCritical || isBleeding || isBurn || isFallOrTraffic,
    isCriticalRedFlag: isCritical,
    whenToCallPro: 'Шинж тэмдэг хүндрэх эсвэл эргэлзээтэй бүх үед 101 (Гал), 102 (Цагдаа), 103 (Эмнэлэг), 105 (Аврах) руу шууд залгана.',
    disclaimer: MEDICAL_DISCLAIMER,
  };
}
