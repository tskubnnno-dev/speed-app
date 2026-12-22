import type {
  CallPriority,
  CallPriorityMeta,
  CallStatus,
  CallStatusMeta,
  CategoryMeta,
  EmergencyCallRecord,
  EmergencyCategoryId,
  EmergencyGuideItem,
  MongoliaLocationPreset,
  NearbySupportCenter,
  Organization,
  RescueTeam,
  SpeedNotification,
  SpeedUser,
} from '../types/speed';

export const APP_MODES = [
  { id: 'CITIZEN' as const, labelMn: 'Иргэн' },
  { id: 'ORGANIZATION' as const, labelMn: 'Байгууллага' },
  { id: 'RESCUE_TEAM' as const, labelMn: 'Аврах баг' },
];

export const CATEGORY_META: Record<EmergencyCategoryId, CategoryMeta> = {
  MEDICAL: {
    id: 'MEDICAL',
    titleMn: 'Эмнэлгийн тусламж',
    shortLabelMn: 'Эмнэлэг',
    descriptionMn: 'Осолд орсон, бие муудсан, зүрх амьсгалын яаралтай дуудлага',
    orgId: 'org_med',
    orgNameMn: 'Нийслэлийн түргэн тусламжийн төв',
    hotline: '103',
    color: '#2778D4',
    containerColor: '#EAF3FD',
  },
  POLICE: {
    id: 'POLICE',
    titleMn: 'Цагдаагийн тусламж',
    shortLabelMn: 'Цагдаа',
    descriptionMn: 'Гэмт хэрэг, зөрчил, олон нийтийн хэв журам, аюулгүй байдал',
    orgId: 'org_police',
    orgNameMn: 'Цагдаагийн ерөнхий газар',
    hotline: '102',
    color: '#1A4E8A',
    containerColor: '#E8F0FA',
  },
  FIRE: {
    id: 'FIRE',
    titleMn: 'Гал түймрийн дуудлага',
    shortLabelMn: 'Гал түймэр',
    descriptionMn: 'Барилга, орон сууц, автомашин болон ой хээрийн гал түймэр',
    orgId: 'org_fire',
    orgNameMn: 'Гал түймэр унтраах, аврах анги',
    hotline: '101',
    color: '#EF6C00',
    containerColor: '#FFF3E0',
  },
  RESCUE: {
    id: 'RESCUE',
    titleMn: 'Аврах ажиллагаа',
    shortLabelMn: 'Аврах',
    descriptionMn: 'Төөрсөн, гацсан, усанд осолдсон хүмүүсийг эрэн хайх, аврах',
    orgId: 'org_rescue',
    orgNameMn: 'Онцгой байдлын аврах анги',
    hotline: '105',
    color: '#00796B',
    containerColor: '#E0F2F1',
  },
  DISASTER: {
    id: 'DISASTER',
    titleMn: 'Байгалийн гамшиг',
    shortLabelMn: 'Гамшиг',
    descriptionMn: 'Үер, цасан шуурга, хүчтэй салхи, газар хөдлөлтийн эрсдэл',
    orgId: 'org_rescue',
    orgNameMn: 'Онцгой байдлын аврах анги',
    hotline: '105',
    color: '#5E35B1',
    containerColor: '#EDE7F6',
  },
  OTHER: {
    id: 'OTHER',
    titleMn: 'Бусад тусламж',
    shortLabelMn: 'Бусад',
    descriptionMn: 'Зам хаагдсан, инженерийн шугам, бусад шуурхай зохицуулалт',
    orgId: 'org_other',
    orgNameMn: 'Нэгдсэн зохицуулалтын төв',
    hotline: '105',
    color: '#455A64',
    containerColor: '#ECEFF1',
  },
};

export const CATEGORY_LIST: CategoryMeta[] = Object.values(CATEGORY_META);

export const CALL_STATUS_META: Record<CallStatus, CallStatusMeta> = {
  SENT: { id: 'SENT', labelMn: 'SOS илгээгдсэн', stepIndex: 0, color: '#E53935', containerColor: '#FDECEC' },
  RECEIVED: { id: 'RECEIVED', labelMn: 'Байгууллага хүлээн авсан', stepIndex: 1, color: '#EF6C00', containerColor: '#FFF3E0' },
  REVIEWING: { id: 'REVIEWING', labelMn: 'Ажилтан шалгаж байна', stepIndex: 2, color: '#5E35B1', containerColor: '#EDE7F6' },
  ASSIGNED: { id: 'ASSIGNED', labelMn: 'Аврах баг томилогдсон', stepIndex: 3, color: '#2778D4', containerColor: '#EAF3FD' },
  EN_ROUTE: { id: 'EN_ROUTE', labelMn: 'Аврах баг хөдөлсөн', stepIndex: 4, color: '#1A4E8A', containerColor: '#E8F0FA' },
  ON_SCENE: { id: 'ON_SCENE', labelMn: 'Тусламж үзүүлж байна', stepIndex: 5, color: '#00796B', containerColor: '#E0F2F1' },
  RESOLVED: { id: 'RESOLVED', labelMn: 'Шийдвэрлэгдсэн', stepIndex: 6, color: '#24966D', containerColor: '#E8F6F0' },
  CANCELLED: { id: 'CANCELLED', labelMn: 'Цуцлагдсан', stepIndex: -1, color: '#455A64', containerColor: '#ECEFF1' },
};

export const PRIORITY_META: Record<CallPriority, CallPriorityMeta> = {
  CRITICAL: { id: 'CRITICAL', labelMn: 'Онцгой яаралтай', color: '#D32F2F', softBg: '#FDECEC' },
  HIGH: { id: 'HIGH', labelMn: 'Өндөр', color: '#EF6C00', softBg: '#FFF3E0' },
  MEDIUM: { id: 'MEDIUM', labelMn: 'Дунд', color: '#2778D4', softBg: '#EAF3FD' },
  LOW: { id: 'LOW', labelMn: 'Бага', color: '#24966D', softBg: '#E8F6F0' },
};

export const MONGOLIA_PRESETS: MongoliaLocationPreset[] = [
  { nameMn: 'Сүхбаатарын талбай', regionMn: 'Улаанбаатар, Сүхбаатар дүүрэг', latitude: 47.9188, longitude: 106.9177 },
  { nameMn: 'Баянзүрх, 13-р хороолол', regionMn: 'Улаанбаатар, Баянзүрх дүүрэг', latitude: 47.9142, longitude: 106.9524 },
  { nameMn: 'Хан-Уул, Зайсан', regionMn: 'Улаанбаатар, Хан-Уул дүүрэг', latitude: 47.8879, longitude: 106.9102 },
  { nameMn: 'Сонгинохайрхан, Драгон', regionMn: 'Улаанбаатар, Сонгинохайрхан дүүрэг', latitude: 47.914, longitude: 106.8229 },
  { nameMn: 'Баянгол, 3,4-р хороолол', regionMn: 'Улаанбаатар, Баянгол дүүрэг', latitude: 47.9265, longitude: 106.8768 },
  { nameMn: 'Чингэлтэй, 7 буудал', regionMn: 'Улаанбаатар, Чингэлтэй дүүрэг', latitude: 47.9682, longitude: 106.9065 },
  { nameMn: 'Дархан хотын төв', regionMn: 'Дархан-Уул аймаг, Дархан сум', latitude: 49.4867, longitude: 105.9228 },
  { nameMn: 'Эрдэнэт хотын төв', regionMn: 'Орхон аймаг, Баян-Өндөр сум', latitude: 49.0333, longitude: 104.0833 },
  { nameMn: 'Чойбалсан хот', regionMn: 'Дорнод аймаг, Хэрлэн сум', latitude: 48.0725, longitude: 114.5326 },
  { nameMn: 'Мөрөн хот', regionMn: 'Хөвсгөл аймаг, Мөрөн сум', latitude: 49.6342, longitude: 100.1625 },
  { nameMn: 'Даланзадгад хот', regionMn: 'Өмнөговь аймаг, Даланзадгад сум', latitude: 43.5708, longitude: 104.425 },
  { nameMn: 'Ховд хот', regionMn: 'Ховд аймаг, Жаргалант сум', latitude: 48.0056, longitude: 91.6419 },
  { nameMn: 'Улаангом хот', regionMn: 'Увс аймаг, Улаангом сум', latitude: 49.9811, longitude: 92.0667 },
  { nameMn: 'Зуунмод хот', regionMn: 'Төв аймаг, Зуунмод сум', latitude: 47.7069, longitude: 106.9528 },
];

export const ORGANIZATIONS: Organization[] = [
  {
    id: 'org_med',
    nameMn: 'Нийслэлийн түргэн тусламжийн төв',
    shortNameMn: 'Эмнэлэг (103)',
    hotline: '103',
    category: 'MEDICAL',
    activeRegionMn: 'Улаанбаатар болон 21 аймаг',
    equipmentNoteMn: 'Дефибриллятор, хүчилтөрөгчийн аппарат, сэхээн амьдруулах иж бүрдэл',
    demoMode: true,
  },
  {
    id: 'org_police',
    nameMn: 'Цагдаагийн ерөнхий газар',
    shortNameMn: 'Цагдаа (102)',
    hotline: '102',
    category: 'POLICE',
    activeRegionMn: 'Улаанбаатар, Дархан, Эрдэнэт, аймгууд',
    equipmentNoteMn: 'Эргүүлийн автомашин, GPS байршил тогтоогч, богино долгионы станц',
    demoMode: true,
  },
  {
    id: 'org_fire',
    nameMn: 'Гал түймэр унтраах, аврах анги',
    shortNameMn: 'Гал түймэр (101)',
    hotline: '101',
    category: 'FIRE',
    activeRegionMn: 'Нийслэл, орон нутгийн ангиуд',
    equipmentNoteMn: 'Ус хөөсөн автомашин, авто шат 42м, дулаан мэдрэгч камер',
    demoMode: true,
  },
  {
    id: 'org_rescue',
    nameMn: 'Онцгой байдлын аврах анги',
    shortNameMn: 'Аврах / Гамшиг (105)',
    hotline: '105',
    category: 'RESCUE',
    activeRegionMn: 'Улсын хэмжээнд',
    equipmentNoteMn: 'Туулах чадвар өндөртэй машин, завь, гидравлик багаж, дрон',
    demoMode: true,
  },
  {
    id: 'org_other',
    nameMn: 'Нэгдсэн зохицуулалтын төв',
    shortNameMn: 'Бусад тусламж',
    hotline: '105',
    category: 'OTHER',
    activeRegionMn: 'Модульчлагдсан нэмэлт байгууллагууд',
    equipmentNoteMn: 'Зам засвар, дулаан, цахилгаан, сайн дурын аврах бүлэг',
    demoMode: true,
  },
];

export const DEMO_USERS: SpeedUser[] = [
  { id: 'u01', userId: 'u01', displayName: 'Б. Бат-Эрдэнэ', phoneNumber: '+97699110001', role: 'CITIZEN', isDemo: true },
  { id: 'u11', userId: 'u11', displayName: 'Л. Ганзориг', phoneNumber: '+97699110011', role: 'DISPATCHER', organizationId: 'org_med', isDemo: true },
  { id: 'u12', userId: 'u12', displayName: 'Э. Алтанцэцэг', phoneNumber: '+97699110012', role: 'DISPATCHER', organizationId: 'org_police', isDemo: true },
  { id: 'u13', userId: 'u13', displayName: 'Ч. Болдбаатар', phoneNumber: '+97699110013', role: 'DISPATCHER', organizationId: 'org_fire', isDemo: true },
  { id: 'u14', userId: 'u14', displayName: 'П. Нарантуяа', phoneNumber: '+97699110014', role: 'MANAGER', organizationId: 'org_rescue', isDemo: true },
  { id: 'u16', userId: 'u16', displayName: 'З. Одгэрэл', phoneNumber: '+97689110016', role: 'RESCUE_TEAM', organizationId: 'org_med', isDemo: true },
];

export const INITIAL_RESCUE_TEAMS: RescueTeam[] = [
  { id: 'team_med_1', organizationId: 'org_med', nameMn: 'Түргэн-103 А баг', leaderNameMn: 'Эмч З. Одгэрэл', phoneNumber: '+97689110016', vehicleLabelMn: 'Toyota HiAce #1031', equipmentSummaryMn: 'Сэхээн амьдруулах иж бүрдэл', latitude: 47.921, longitude: 106.912, areaNameMn: 'Сүхбаатар дүүрэг', available: true, currentCallId: null, demoMode: true },
  { id: 'team_med_2', organizationId: 'org_med', nameMn: 'Түргэн-103 Б баг', leaderNameMn: 'Эмч Б. Оюунчимэг', phoneNumber: '+97689110021', vehicleLabelMn: 'Hyundai Starex #1034', equipmentSummaryMn: 'Хүүхдийн болон зүрхний яаралтай багц', latitude: 47.908, longitude: 106.948, areaNameMn: 'Баянзүрх дүүрэг', available: false, currentCallId: 'SOS-2026-002', demoMode: true },
  { id: 'team_pol_1', organizationId: 'org_police', nameMn: 'Эргүүл-102 Төв', leaderNameMn: 'Ахлах дэслэгч Б. Түвшинтөгс', phoneNumber: '+97689110017', vehicleLabelMn: 'Toyota Prius #1021', equipmentSummaryMn: 'Камер, станц, хамгаалалтын хэрэгсэл', latitude: 47.9165, longitude: 106.905, areaNameMn: 'Чингэлтэй / Сүхбаатар', available: true, currentCallId: null, demoMode: true },
  { id: 'team_pol_2', organizationId: 'org_police', nameMn: 'Эргүүл-102 Баруун', leaderNameMn: 'Дэслэгч Н. Мөнх-Эрдэнэ', phoneNumber: '+97689110022', vehicleLabelMn: 'Toyota Land Cruiser #1025', equipmentSummaryMn: 'Замын цагдаагийн тусгай багаж', latitude: 47.92, longitude: 106.842, areaNameMn: 'Сонгинохайрхан дүүрэг', available: false, currentCallId: 'SOS-2026-006', demoMode: true },
  { id: 'team_fire_1', organizationId: 'org_fire', nameMn: 'Гал унтраах 10-р анги', leaderNameMn: 'Ахлах ахлагч Д. Мөнхбат', phoneNumber: '+97689110018', vehicleLabelMn: 'Kamaz АЦ-6.0 #1010', equipmentSummaryMn: '6т ус, хөөс, дулаан мэдрэгч', latitude: 47.9235, longitude: 106.935, areaNameMn: 'Баянзүрх / Төв', available: false, currentCallId: 'SOS-2026-009', demoMode: true },
  { id: 'team_fire_2', organizationId: 'org_fire', nameMn: 'Гал унтраах 18-р анги', leaderNameMn: 'Хошууч Г. Энхтөр', phoneNumber: '+97689110023', vehicleLabelMn: 'Zil-131 #1018', equipmentSummaryMn: 'Өндрийн авто шат 32м', latitude: 47.893, longitude: 106.89, areaNameMn: 'Хан-Уул дүүрэг', available: true, currentCallId: null, demoMode: true },
  { id: 'team_res_1', organizationId: 'org_rescue', nameMn: 'Аврах бүлэг-105 Альфа', leaderNameMn: 'Ахмад А. Билгүүн', phoneNumber: '+97689110019', vehicleLabelMn: 'Nissan Patrol #1051', equipmentSummaryMn: 'Гидравлик хайч, олсон аврах систем', latitude: 47.902, longitude: 106.922, areaNameMn: 'УБ / Төв аймаг', available: false, currentCallId: 'SOS-2026-013', demoMode: true },
  { id: 'team_res_2', organizationId: 'org_rescue', nameMn: 'Хангайн эрэн хайх баг', leaderNameMn: 'Дэслэгч О. Ганхуяг', phoneNumber: '+97689110024', vehicleLabelMn: 'UAZ Patriot #1056', equipmentSummaryMn: 'Дрон, хиймэл дагуулын утас, майхан', latitude: 49.482, longitude: 105.931, areaNameMn: 'Дархан-Уул / Сэлэнгэ', available: true, currentCallId: null, demoMode: true },
  { id: 'team_oth_1', organizationId: 'org_other', nameMn: 'Шуурхай зохицуулах-1', leaderNameMn: 'Инженер Х. Баяржаргал', phoneNumber: '+97699110015', vehicleLabelMn: 'Mitsubishi Delica #901', equipmentSummaryMn: 'Цахилгаан генератор, замын хаалт', latitude: 47.912, longitude: 106.899, areaNameMn: 'Улаанбаатар төв', available: true, currentCallId: null, demoMode: true },
  { id: 'team_oth_2', organizationId: 'org_other', nameMn: 'Орон нутгийн дэмжих баг', leaderNameMn: 'Ахлагч С. Баярсайхан', phoneNumber: '+97699110025', vehicleLabelMn: 'Toyota Hilux #905', equipmentSummaryMn: 'Түлш, чирэгч татлага, анхны тусламж', latitude: 49.031, longitude: 104.079, areaNameMn: 'Орхон / Булган', available: true, currentCallId: null, demoMode: true },
];

export function buildInitialCalls(nowMillis = Date.now()): EmergencyCallRecord[] {
  const ago = (mins: number) => nowMillis - mins * 60_000;
  return [
    { id: 'SOS-2026-001', userId: 'u01', callerName: 'Б. Бат-Эрдэнэ', phoneNumber: '+97699110001', organizationId: 'org_med', category: 'MEDICAL', description: 'Ахмад настай хүн гэнэт ухаан алдаж унасан, амьсгал сул байна.', address: 'Улаанбаатар, СБД, 1-р хороо, Олимпийн гудамж 14', latitude: 47.9154, longitude: 106.9212, locationAccuracy: 8.2, locationUpdatedAtMillis: ago(4), status: 'SENT', priority: 'CRITICAL', assignedTeamId: null, resolutionReport: '', fireRiskLevel: '', caseClassification: '', weatherRisk: '', createdAtMillis: ago(4), updatedAtMillis: ago(4), isEscalated: true, isDemo: true },
    { id: 'SOS-2026-002', userId: 'u02', callerName: 'О. Сарантуяа', phoneNumber: '+97699110002', organizationId: 'org_med', category: 'MEDICAL', description: 'Хүүхэд өндөр халуурч таталт өгсөн, яаралтай түргэн тусламж хэрэгтэй.', address: 'Улаанбаатар, БЗД, 6-р хороо, 13-р хороолол 22-р байр', latitude: 47.9142, longitude: 106.9524, locationAccuracy: 11.4, locationUpdatedAtMillis: ago(12), status: 'EN_ROUTE', priority: 'HIGH', assignedTeamId: 'team_med_2', resolutionReport: '', fireRiskLevel: '', caseClassification: '', weatherRisk: '', createdAtMillis: ago(12), updatedAtMillis: ago(6), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-003', userId: 'u03', callerName: 'Д. Тэмүүлэн', phoneNumber: '+97688110003', organizationId: 'org_med', category: 'MEDICAL', description: 'Спортын зааланд хөлөө хугалсан байж болзошгүй, хөдөлж чадахгүй.', address: 'Улаанбаатар, ХУД, Зайсангийн гудамж 8', latitude: 47.8879, longitude: 106.9102, locationAccuracy: 15.0, locationUpdatedAtMillis: ago(25), status: 'RECEIVED', priority: 'MEDIUM', assignedTeamId: null, resolutionReport: '', fireRiskLevel: '', caseClassification: '', weatherRisk: '', createdAtMillis: ago(25), updatedAtMillis: ago(20), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-004', userId: 'u04', callerName: 'Ц. Номин-Эрдэнэ', phoneNumber: '+97699110004', organizationId: 'org_med', category: 'MEDICAL', description: 'Даралт огцом ихэссэн, толгой эргэж дотор муухайрч байна.', address: 'Дархан-Уул, Дархан сум, 4-р баг', latitude: 49.4867, longitude: 105.9228, locationAccuracy: 22.0, locationUpdatedAtMillis: ago(75), status: 'RESOLVED', priority: 'HIGH', assignedTeamId: 'team_med_1', resolutionReport: 'Өвчтөний даралтыг буулгаж аймгийн нэгдсэн эмнэлэгт хүргэсэн.', fireRiskLevel: '', caseClassification: '', weatherRisk: '', createdAtMillis: ago(75), updatedAtMillis: ago(35), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-005', userId: 'u05', callerName: 'Г. Эрдэнэбат', phoneNumber: '+97680110005', organizationId: 'org_police', category: 'POLICE', description: 'Орон сууцны гадаа автомашинууд мөргөлдөж маргаан үүслээ.', address: 'Улаанбаатар, БГД, 3,4-р хороолол, Өргөө кино театрын өмнө', latitude: 47.9265, longitude: 106.8768, locationAccuracy: 9.5, locationUpdatedAtMillis: ago(7), status: 'REVIEWING', priority: 'HIGH', assignedTeamId: null, resolutionReport: '', fireRiskLevel: '', caseClassification: 'Зам тээврийн осол / Маргаан', weatherRisk: '', createdAtMillis: ago(7), updatedAtMillis: ago(5), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-006', userId: 'u06', callerName: 'М. Энхжин', phoneNumber: '+97695110006', organizationId: 'org_police', category: 'POLICE', description: 'Дэлгүүрийн урд сэжигтэй хүн цонх хагалж орохыг завдсан.', address: 'Улаанбаатар, СХД, Драгон төвийн баруун талд', latitude: 47.914, longitude: 106.8229, locationAccuracy: 14.2, locationUpdatedAtMillis: ago(19), status: 'ASSIGNED', priority: 'HIGH', assignedTeamId: 'team_pol_2', resolutionReport: '', fireRiskLevel: '', caseClassification: 'Хулгайлахыг завдсан', weatherRisk: '', createdAtMillis: ago(19), updatedAtMillis: ago(11), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-007', userId: 'u07', callerName: 'С. Мөнх-Оргил', phoneNumber: '+97694110007', organizationId: 'org_police', category: 'POLICE', description: 'Шөнийн цагаар чанга хөгжим тавьж оршин суугчдын амгалан тайван байдлыг алдагдуулж байна.', address: 'Улаанбаатар, ЧД, 5-р хороо', latitude: 47.9288, longitude: 106.9061, locationAccuracy: 18.0, locationUpdatedAtMillis: ago(95), status: 'RESOLVED', priority: 'LOW', assignedTeamId: 'team_pol_1', resolutionReport: 'Анхааруулга өгч хэв журам сахиуллаа.', fireRiskLevel: '', caseClassification: 'Олон нийтийн хэв журам', weatherRisk: '', createdAtMillis: ago(95), updatedAtMillis: ago(55), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-008', userId: 'u08', callerName: 'Т. Хулан', phoneNumber: '+97699110008', organizationId: 'org_police', category: 'POLICE', description: 'Түрийвч, бичиг баримтаа алдсан талаар бүртгүүлэх шаардлагатай.', address: 'Эрдэнэт хот, Баян-Өндөр сум, Амар талбай', latitude: 49.0333, longitude: 104.0833, locationAccuracy: 25.0, locationUpdatedAtMillis: ago(140), status: 'RESOLVED', priority: 'LOW', assignedTeamId: 'team_pol_1', resolutionReport: 'Тэмдэглэл үйлдэж шалгалтад шилжүүлэв.', fireRiskLevel: '', caseClassification: 'Алдагдсан эд зүйл', weatherRisk: '', createdAtMillis: ago(140), updatedAtMillis: ago(110), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-009', userId: 'u09', callerName: 'Н. Амарсанаа', phoneNumber: '+97688110009', organizationId: 'org_fire', category: 'FIRE', description: 'Гал тогооны цахилгаан хэрэгсэл шатаж өтгөн хар утаа гарч байна!', address: 'Улаанбаатар, БЗД, 14-р хороо, Нарны зам 51', latitude: 47.9082, longitude: 106.942, locationAccuracy: 6.8, locationUpdatedAtMillis: ago(9), status: 'ON_SCENE', priority: 'CRITICAL', assignedTeamId: 'team_fire_1', resolutionReport: '', fireRiskLevel: 'Өндөр — Орон сууцны тархах эрсдэлтэй', caseClassification: '', weatherRisk: '', createdAtMillis: ago(9), updatedAtMillis: ago(3), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-010', userId: 'u10', callerName: 'Ж. Анужин', phoneNumber: '+97691110010', organizationId: 'org_fire', category: 'FIRE', description: 'Зуслангийн хашаанд хуурай өвс шатаж байна, салхи хүчтэй.', address: 'Улаанбаатар, ЧД, 7 буудал орчим', latitude: 47.9682, longitude: 106.9065, locationAccuracy: 19.5, locationUpdatedAtMillis: ago(16), status: 'SENT', priority: 'HIGH', assignedTeamId: null, resolutionReport: '', fireRiskLevel: 'Дунд-Өндөр — Салхитай бүс', caseClassification: '', weatherRisk: '', createdAtMillis: ago(16), updatedAtMillis: ago(16), isEscalated: true, isDemo: true },
    { id: 'SOS-2026-011', userId: 'u01', callerName: 'Б. Бат-Эрдэнэ', phoneNumber: '+97699110001', organizationId: 'org_fire', category: 'FIRE', description: 'Автомашины хөдөлгүүрээс утаа савсаж гал авалцлаа.', address: 'Улаанбаатар, ХУД, Наадамчдын зам', latitude: 47.8825, longitude: 106.8542, locationAccuracy: 12.1, locationUpdatedAtMillis: ago(180), status: 'RESOLVED', priority: 'HIGH', assignedTeamId: 'team_fire_2', resolutionReport: 'Галыг бүрэн унтраасан, хүн бэртээгүй.', fireRiskLevel: 'Хяналтад орсон', caseClassification: '', weatherRisk: '', createdAtMillis: ago(180), updatedAtMillis: ago(145), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-012', userId: 'u02', callerName: 'О. Сарантуяа', phoneNumber: '+97699110002', organizationId: 'org_fire', category: 'FIRE', description: 'Хээр талд хог хаягдал шатсан байдалтай харагдаж байна.', address: 'Дорнод, Чойбалсан хот, 3-р баг', latitude: 48.0725, longitude: 114.5326, locationAccuracy: 35.0, locationUpdatedAtMillis: ago(220), status: 'RESOLVED', priority: 'MEDIUM', assignedTeamId: 'team_fire_1', resolutionReport: 'Орон нутгийн анги унтрааж шалгасан.', fireRiskLevel: 'Бага', caseClassification: '', weatherRisk: '', createdAtMillis: ago(220), updatedAtMillis: ago(190), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-013', userId: 'u03', callerName: 'Д. Тэмүүлэн', phoneNumber: '+97688110003', organizationId: 'org_rescue', category: 'RESCUE', description: 'Ууланд алхаж явсан 2 иргэн мананд төөрч зам олохгүй байна.', address: 'Төв аймаг, Богдхан уулын өвөр, Манзушир', latitude: 47.7681, longitude: 106.9936, locationAccuracy: 42.0, locationUpdatedAtMillis: ago(28), status: 'EN_ROUTE', priority: 'CRITICAL', assignedTeamId: 'team_res_1', resolutionReport: '', fireRiskLevel: '', caseClassification: '', weatherRisk: 'Манан, хүйтэн салхи', createdAtMillis: ago(28), updatedAtMillis: ago(10), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-014', userId: 'u04', callerName: 'Ц. Номин-Эрдэнэ', phoneNumber: '+97699110004', organizationId: 'org_rescue', category: 'DISASTER', description: 'Үерийн ус далан давж 4 айлын хашаа усанд автах эрсдэлтэй.', address: 'Улаанбаатар, БЗД, 21-р хороо, Сэлбэ голын эрэг', latitude: 47.9345, longitude: 106.939, locationAccuracy: 14.0, locationUpdatedAtMillis: ago(35), status: 'RECEIVED', priority: 'HIGH', assignedTeamId: null, resolutionReport: '', fireRiskLevel: '', caseClassification: '', weatherRisk: 'Үерийн аюултай түвшин', createdAtMillis: ago(35), updatedAtMillis: ago(27), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-015', userId: 'u05', callerName: 'Г. Эрдэнэбат', phoneNumber: '+97680110005', organizationId: 'org_rescue', category: 'DISASTER', description: 'Цасан шуурганд автомашин зам дээр саатаж түлш бага үлдлээ.', address: 'Өмнөговь, Даланзадгад сум, хойд зам', latitude: 43.5708, longitude: 104.425, locationAccuracy: 58.0, locationUpdatedAtMillis: ago(52), status: 'REVIEWING', priority: 'CRITICAL', assignedTeamId: null, resolutionReport: '', fireRiskLevel: '', caseClassification: '', weatherRisk: 'Цасан шуурга, -24°C', createdAtMillis: ago(52), updatedAtMillis: ago(40), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-016', userId: 'u06', callerName: 'М. Энхжин', phoneNumber: '+97695110006', organizationId: 'org_rescue', category: 'RESCUE', description: 'Цахилгаан шатанд 3 хүн гацсан, хаалга нээгдэхгүй байна.', address: 'Улаанбаатар, СБД, Энхтайвны өргөн чөлөө 28', latitude: 47.9188, longitude: 106.9177, locationAccuracy: 10.5, locationUpdatedAtMillis: ago(120), status: 'RESOLVED', priority: 'MEDIUM', assignedTeamId: 'team_res_1', resolutionReport: 'Бүх зорчигчийг аюулгүй гаргалаа.', fireRiskLevel: '', caseClassification: '', weatherRisk: 'Дотоод техникийн саатал', createdAtMillis: ago(120), updatedAtMillis: ago(98), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-017', userId: 'u07', callerName: 'С. Мөнх-Оргил', phoneNumber: '+97694110007', organizationId: 'org_other', category: 'OTHER', description: 'Гол замын гэрэлтүүлэг унтарч, ус дамжуулах шугам задарсан.', address: 'Хөвсгөл, Мөрөн хот, 7-р баг', latitude: 49.6342, longitude: 100.1625, locationAccuracy: 28.0, locationUpdatedAtMillis: ago(42), status: 'RECEIVED', priority: 'MEDIUM', assignedTeamId: null, resolutionReport: '', fireRiskLevel: '', caseClassification: '', weatherRisk: '', createdAtMillis: ago(42), updatedAtMillis: ago(30), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-018', userId: 'u08', callerName: 'Т. Хулан', phoneNumber: '+97699110008', organizationId: 'org_other', category: 'OTHER', description: 'Сургуулийн урд талын явган хүний гэрлэн дохио эвдэрч аюул үүсгэлээ.', address: 'Улаанбаатар, БГД, 11-р хороо', latitude: 47.9218, longitude: 106.8852, locationAccuracy: 13.0, locationUpdatedAtMillis: ago(64), status: 'SENT', priority: 'LOW', assignedTeamId: null, resolutionReport: '', fireRiskLevel: '', caseClassification: '', weatherRisk: '', createdAtMillis: ago(64), updatedAtMillis: ago(64), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-019', userId: 'u09', callerName: 'Н. Амарсанаа', phoneNumber: '+97688110009', organizationId: 'org_other', category: 'OTHER', description: 'Төв зам дээр хүнд даацын машин эвдэрч хөдөлгөөн бүрэн хаагдсан.', address: 'Ховд, Жаргалант сум, төв зам', latitude: 48.0056, longitude: 91.6419, locationAccuracy: 31.0, locationUpdatedAtMillis: ago(160), status: 'RESOLVED', priority: 'MEDIUM', assignedTeamId: 'team_oth_2', resolutionReport: 'Замын хөдөлгөөнийг чөлөөлсөн.', fireRiskLevel: '', caseClassification: '', weatherRisk: '', createdAtMillis: ago(160), updatedAtMillis: ago(120), isEscalated: false, isDemo: true },
    { id: 'SOS-2026-020', userId: 'u10', callerName: 'Ж. Анужин', phoneNumber: '+97691110010', organizationId: 'org_rescue', category: 'RESCUE', description: 'Хүүхэд мөсөн дээр халтирч эрэг орчимд гацсан мэдээлэл ирлээ.', address: 'Увс, Улаангом сум, 2-р баг', latitude: 49.9811, longitude: 92.0667, locationAccuracy: 26.0, locationUpdatedAtMillis: ago(200), status: 'RESOLVED', priority: 'HIGH', assignedTeamId: 'team_res_2', resolutionReport: 'Хүүхдийг эцэг эхэд нь эсэн мэнд хүлээлгэн өгсөн.', fireRiskLevel: '', caseClassification: '', weatherRisk: '', createdAtMillis: ago(200), updatedAtMillis: ago(170), isEscalated: false, isDemo: true },
  ];
}

export function buildInitialNotifications(nowMillis = Date.now()): SpeedNotification[] {
  const ago = (mins: number) => nowMillis - mins * 60_000;
  const templates: Array<[string, string, CallStatus]> = [
    ['SOS хүсэлт илгээгдсэн', 'Таны дуудлага системд амжилттай бүртгэгдлээ.', 'SENT'],
    ['Байгууллага хүлээн авсан', 'Холбогдох байгууллагын диспетчер дуудлагыг авлаа.', 'RECEIVED'],
    ['Ажилтан шалгаж байна', 'Яаралтай байдлын түвшнийг баталгаажуулж байна.', 'REVIEWING'],
    ['Аврах баг томилогдсон', 'Ойр байгаа боломжит багийг дуудлагад хуваариллаа.', 'ASSIGNED'],
    ['Аврах баг хөдөлсөн', 'Баг GPS байршлын дагуу чиглэлээ авч хөдөллөө.', 'EN_ROUTE'],
    ['Тусламж үзүүлж байна', 'Аврах баг ослын газарт ажиллаж эхэллээ.', 'ON_SCENE'],
    ['Дуудлага шийдвэрлэгдсэн', 'Хариу арга хэмжээ амжилттай дууслаа.', 'RESOLVED'],
  ];
  const items: SpeedNotification[] = [];
  for (let i = 1; i <= 30; i += 1) {
    const [title, msg, status] = templates[(i - 1) % templates.length];
    const callNum = String(((i - 1) % 20) + 1).padStart(3, '0');
    items.push({
      id: `notif_${String(i).padStart(2, '0')}`,
      userId: `u${String(((i - 1) % 10) + 1).padStart(2, '0')}`,
      callId: `SOS-2026-${callNum}`,
      title,
      message: `SOS-2026-${callNum}: ${msg}`,
      status,
      isRead: i > 8,
      createdAtMillis: ago(i * 4),
      isDemo: true,
    });
  }
  return items;
}

export const NEARBY_SUPPORT_CENTERS: NearbySupportCenter[] = [
  { nameMn: 'Улсын Нэгдүгээр Төв Эмнэлэг', category: 'MEDICAL', addressMn: 'СБД, С.Зоригийн гудамж 2', distanceKm: 1.1, phone: '103' },
  { nameMn: 'Нийслэлийн Цагдаагийн Газар', category: 'POLICE', addressMn: 'СБД, Бага тойруу 44', distanceKm: 0.9, phone: '102' },
  { nameMn: 'Гал түймэр унтраах 10-р анги', category: 'FIRE', addressMn: 'БЗД, Энхтайвны өргөн чөлөө', distanceKm: 2.1, phone: '101' },
  { nameMn: 'Нийслэлийн Онцгой Байдлын Газар', category: 'RESCUE', addressMn: 'ЧД, Бага тойруу 15', distanceKm: 1.4, phone: '105' },
];

export const EMERGENCY_GUIDES: EmergencyGuideItem[] = [
  {
    titleMn: 'Ухаан алдсан хүнд анхны тусламж',
    category: 'MEDICAL',
    stepsMn: [
      'Орчны аюулгүй байдлыг шалгаад хүний мөрнөөс зөөлөн сэгсэрч хариу шалгана.',
      'Амьсгал шалгаад, амьсгалгүй бол цээжний шахалтыг минутад 100-120 удаа хийнэ.',
      'Яаралтай 103 болон SPEED SOS дуудлага өгч, нарийн байршлаа баталгаажуулна.',
    ],
  },
  {
    titleMn: 'Гал түймрийн үед авах арга хэмжээ',
    category: 'FIRE',
    stepsMn: [
      'Тайван байж цахилгаан шат бүү ашиглаарай — яаралтай шатаар доош бууна.',
      'Утаа ихтэй үед чийгтэй даавуугаар ам, хамраа таглаж бөхийж явна.',
      'Аюулгүй зайд гарч 101 рүү залган байршил, давхар, дотор хүн үлдсэн эсэхийг хэлнэ.',
    ],
  },
  {
    titleMn: 'Цасан шуурга, ууланд төөрсөн үед',
    category: 'RESCUE',
    stepsMn: [
      'Утасны цэнэгээ хэмнэж гэрэлтүүлгээ багасган, дулаан байхын тулд хөдлөхгүй нөмөрт байрлана.',
      'Хэрэв GPS дохиотой бол координат болон нарийвчлалыг хадгалж SPEED-д хавсаргана.',
      'Ойр байгаа бартааг дагаж ганцаараа өөр тийш явахаас зайлсхийнэ.',
    ],
  },
];
