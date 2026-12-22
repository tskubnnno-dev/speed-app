package com.example.data

object SpeedDemoData {

    val mongoliaPresets = listOf(
        MongoliaLocationPreset("Сүхбаатарын талбай", "Улаанбаатар, Сүхбаатар дүүрэг", 47.9188, 106.9177),
        MongoliaLocationPreset("Баянзүрх, 13-р хороолол", "Улаанбаатар, Баянзүрх дүүрэг", 47.9142, 106.9524),
        MongoliaLocationPreset("Хан-Уул, Зайсан", "Улаанбаатар, Хан-Уул дүүрэг", 47.8879, 106.9102),
        MongoliaLocationPreset("Сонгинохайрхан, Драгон", "Улаанбаатар, Сонгинохайрхан дүүрэг", 47.9140, 106.8229),
        MongoliaLocationPreset("Баянгол, 3,4-р хороолол", "Улаанбаатар, Баянгол дүүрэг", 47.9265, 106.8768),
        MongoliaLocationPreset("Чингэлтэй, 7 буудал", "Улаанбаатар, Чингэлтэй дүүрэг", 47.9682, 106.9065),
        MongoliaLocationPreset("Дархан хотын төв", "Дархан-Уул аймаг, Дархан сум", 49.4867, 105.9228),
        MongoliaLocationPreset("Эрдэнэт хотын төв", "Орхон аймаг, Баян-Өндөр сум", 49.0333, 104.0833),
        MongoliaLocationPreset("Чойбалсан хот", "Дорнод аймаг, Хэрлэн сум", 48.0725, 114.5326),
        MongoliaLocationPreset("Мөрөн хот", "Хөвсгөл аймаг, Мөрөн сум", 49.6342, 100.1625),
        MongoliaLocationPreset("Даланзадгад хот", "Өмнөговь аймаг, Даланзадгад сум", 43.5708, 104.4250),
        MongoliaLocationPreset("Ховд хот", "Ховд аймаг, Жаргалант сум", 48.0056, 91.6419),
        MongoliaLocationPreset("Улаангом хот", "Увс аймаг, Улаангом сум", 49.9811, 92.0667),
        MongoliaLocationPreset("Зуунмод хот", "Төв аймаг, Зуунмод сум", 47.7069, 106.9528)
    )

    val organizations = listOf(
        Organization(
            id = "org_med",
            nameMn = "Нийслэлийн түргэн тусламжийн төв",
            shortNameMn = "Эмнэлэг (103)",
            hotline = "103",
            category = EmergencyCategory.MEDICAL,
            activeRegionMn = "Улаанбаатар болон 21 аймаг",
            equipmentNoteMn = "Дефибриллятор, хүчилтөрөгчийн аппарат, сэхээн амьдруулах иж бүрдэл"
        ),
        Organization(
            id = "org_police",
            nameMn = "Цагдаагийн ерөнхий газар",
            shortNameMn = "Цагдаа (102)",
            hotline = "102",
            category = EmergencyCategory.POLICE,
            activeRegionMn = "Улаанбаатар, Дархан, Эрдэнэт, аймгууд",
            equipmentNoteMn = "Эргүүлийн автомашин, GPS байршил тогтоогч, богино долгионы станц"
        ),
        Organization(
            id = "org_fire",
            nameMn = "Гал түймэр унтраах, аврах анги",
            shortNameMn = "Гал түймэр (101)",
            hotline = "101",
            category = EmergencyCategory.FIRE,
            activeRegionMn = "Нийслэл, орон нутгийн ангиуд",
            equipmentNoteMn = "Ус хөөсөн автомашин, авто шат 42м, дулаан мэдрэгч камер"
        ),
        Organization(
            id = "org_rescue",
            nameMn = "Онцгой байдлын аврах анги",
            shortNameMn = "Аврах / Гамшиг (105)",
            hotline = "105",
            category = EmergencyCategory.RESCUE,
            activeRegionMn = "Улсын хэмжээнд",
            equipmentNoteMn = "Туулах чадвар өндөртэй машин, завь, гидравлик багаж, дрон"
        ),
        Organization(
            id = "org_other",
            nameMn = "Нэгдсэн зохицуулалтын төв",
            shortNameMn = "Бусад тусламж",
            hotline = "105",
            category = EmergencyCategory.OTHER,
            activeRegionMn = "Модульчлагдсан нэмэлт байгууллагууд",
            equipmentNoteMn = "Зам засвар, дулаан, цахилгаан, сайн дурын аврах бүлэг"
        )
    )

    val demoUsers = listOf(
        SpeedUser(id = "u01", userId = "u01", displayName = "Б. Бат-Эрдэнэ", phoneNumber = "+97699110001", role = UserRole.CITIZEN.name),
        SpeedUser(id = "u02", userId = "u02", displayName = "О. Сарантуяа", phoneNumber = "+97699110002", role = UserRole.CITIZEN.name),
        SpeedUser(id = "u03", userId = "u03", displayName = "Д. Тэмүүлэн", phoneNumber = "+97688110003", role = UserRole.CITIZEN.name),
        SpeedUser(id = "u04", userId = "u04", displayName = "Ц. Номин-Эрдэнэ", phoneNumber = "+97699110004", role = UserRole.CITIZEN.name),
        SpeedUser(id = "u05", userId = "u05", displayName = "Г. Эрдэнэбат", phoneNumber = "+97680110005", role = UserRole.CITIZEN.name),
        SpeedUser(id = "u06", userId = "u06", displayName = "М. Энхжин", phoneNumber = "+97695110006", role = UserRole.CITIZEN.name),
        SpeedUser(id = "u07", userId = "u07", displayName = "С. Мөнх-Оргил", phoneNumber = "+97694110007", role = UserRole.CITIZEN.name),
        SpeedUser(id = "u08", userId = "u08", displayName = "Т. Хулан", phoneNumber = "+97699110008", role = UserRole.CITIZEN.name),
        SpeedUser(id = "u09", userId = "u09", displayName = "Н. Амарсанаа", phoneNumber = "+97688110009", role = UserRole.CITIZEN.name),
        SpeedUser(id = "u10", userId = "u10", displayName = "Ж. Анужин", phoneNumber = "+97691110010", role = UserRole.CITIZEN.name),
        SpeedUser(id = "u11", userId = "u11", displayName = "Л. Ганзориг", phoneNumber = "+97699110011", role = UserRole.DISPATCHER.name, organizationId = "org_med"),
        SpeedUser(id = "u12", userId = "u12", displayName = "Э. Алтанцэцэг", phoneNumber = "+97699110012", role = UserRole.DISPATCHER.name, organizationId = "org_police"),
        SpeedUser(id = "u13", userId = "u13", displayName = "Ч. Болдбаатар", phoneNumber = "+97699110013", role = UserRole.DISPATCHER.name, organizationId = "org_fire"),
        SpeedUser(id = "u14", userId = "u14", displayName = "П. Нарантуяа", phoneNumber = "+97699110014", role = UserRole.MANAGER.name, organizationId = "org_rescue"),
        SpeedUser(id = "u15", userId = "u15", displayName = "Х. Баяржаргал", phoneNumber = "+97699110015", role = UserRole.MANAGER.name, organizationId = "org_other"),
        SpeedUser(id = "u16", userId = "u16", displayName = "З. Одгэрэл", phoneNumber = "+97689110016", role = UserRole.RESCUE_TEAM.name, organizationId = "org_med"),
        SpeedUser(id = "u17", userId = "u17", displayName = "Б. Түвшинтөгс", phoneNumber = "+97689110017", role = UserRole.RESCUE_TEAM.name, organizationId = "org_police"),
        SpeedUser(id = "u18", userId = "u18", displayName = "Д. Мөнхбат", phoneNumber = "+97689110018", role = UserRole.RESCUE_TEAM.name, organizationId = "org_fire"),
        SpeedUser(id = "u19", userId = "u19", displayName = "А. Билгүүн", phoneNumber = "+97689110019", role = UserRole.RESCUE_TEAM.name, organizationId = "org_rescue"),
        SpeedUser(id = "u20", userId = "u20", displayName = "Ц. Сүхбаатар", phoneNumber = "+97699110020", role = UserRole.ADMIN.name)
    )

    val rescueTeams = listOf(
        RescueTeam("team_med_1", "org_med", "Түргэн-103 А баг", "Эмч З. Одгэрэл", "+97689110016", "Toyota HiAce #1031", "Сэхээн амьдруулах иж бүрдэл", 47.9210, 106.9120, "Сүхбаатар дүүрэг", true, null),
        RescueTeam("team_med_2", "org_med", "Түргэн-103 Б баг", "Эмч Б. Оюунчимэг", "+97689110021", "Hyundai Starex #1034", "Хүүхдийн болон зүрхний яаралтай багц", 47.9080, 106.9480, "Баянзүрх дүүрэг", false, "SOS-2026-002"),
        RescueTeam("team_pol_1", "org_police", "Эргүүл-102 Төв", "Ахлах дэслэгч Б. Түвшинтөгс", "+97689110017", "Toyota Prius #1021", "Камер, станц, хамгаалалтын хэрэгсэл", 47.9165, 106.9050, "Чингэлтэй / Сүхбаатар", true, null),
        RescueTeam("team_pol_2", "org_police", "Эргүүл-102 Баруун", "Дэслэгч Н. Мөнх-Эрдэнэ", "+97689110022", "Toyota Land Cruiser #1025", "Замын цагдаагийн тусгай багаж", 47.9200, 106.8420, "Сонгинохайрхан дүүрэг", false, "SOS-2026-006"),
        RescueTeam("team_fire_1", "org_fire", "Гал унтраах 10-р анги", "Ахлах ахлагч Д. Мөнхбат", "+97689110018", "Kamaz АЦ-6.0 #1010", "6т ус, хөөс, дулаан мэдрэгч", 47.9235, 106.9350, "Баянзүрх / Төв", false, "SOS-2026-009"),
        RescueTeam("team_fire_2", "org_fire", "Гал унтраах 18-р анги", "Хошууч Г. Энхтөр", "+97689110023", "Zil-131 #1018", "Өндрийн авто шат 32м", 47.8930, 106.8900, "Хан-Уул дүүрэг", true, null),
        RescueTeam("team_res_1", "org_rescue", "Аврах бүлэг-105 Альфа", "Ахмад А. Билгүүн", "+97689110019", "Nissan Patrol #1051", "Гидравлик хайч, олсон аврах систем", 47.9020, 106.9220, "УБ / Төв аймаг", false, "SOS-2026-013"),
        RescueTeam("team_res_2", "org_rescue", "Хангайн эрэн хайх баг", "Дэслэгч О. Ганхуяг", "+97689110024", "UAZ Patriot #1056", "Дрон, хиймэл дагуулын утас, майхан", 49.4820, 105.9310, "Дархан-Уул / Сэлэнгэ", true, null),
        RescueTeam("team_oth_1", "org_other", "Шуурхай зохицуулах-1", "Инженер Х. Баяржаргал", "+97699110015", "Mitsubishi Delica #901", "Цахилгаан генератор, замын хаалт", 47.9120, 106.8990, "Улаанбаатар төв", true, null),
        RescueTeam("team_oth_2", "org_other", "Орон нутгийн дэмжих баг", "Ахлагч С. Баярсайхан", "+97699110025", "Toyota Hilux #905", "Түлш, чирэгч татлага, анхны тусламж", 49.0310, 104.0790, "Орхон / Булган", true, null)
    )

    fun buildInitialCalls(nowMillis: Long = System.currentTimeMillis()): List<EmergencyCallRecord> {
        fun ago(mins: Long) = nowMillis - mins * 60_000L
        return listOf(
            EmergencyCallRecord("SOS-2026-001", "u01", "Б. Бат-Эрдэнэ", "+97699110001", "org_med", EmergencyCategory.MEDICAL, "Ахмад настай хүн гэнэт ухаан алдаж унасан, амьсгал сул байна.", "Улаанбаатар, СБД, 1-р хороо, Олимпийн гудамж 14", 47.9154, 106.9212, 8.2, ago(4), CallStatus.SENT, CallPriority.CRITICAL, null, null, "", "", "", "", ago(4), ago(4), isEscalated = true),
            EmergencyCallRecord("SOS-2026-002", "u02", "О. Сарантуяа", "+97699110002", "org_med", EmergencyCategory.MEDICAL, "Хүүхэд өндөр халуурч таталт өгсөн, яаралтай түргэн тусламж хэрэгтэй.", "Улаанбаатар, БЗД, 6-р хороо, 13-р хороолол 22-р байр", 47.9142, 106.9524, 11.4, ago(12), CallStatus.EN_ROUTE, CallPriority.HIGH, "team_med_2", null, "", "", "", "", ago(12), ago(6)),
            EmergencyCallRecord("SOS-2026-003", "u03", "Д. Тэмүүлэн", "+97688110003", "org_med", EmergencyCategory.MEDICAL, "Спортын зааланд хөлөө хугалсан байж болзошгүй, хөдөлж чадахгүй.", "Улаанбаатар, ХУД, Зайсангийн гудамж 8", 47.8879, 106.9102, 15.0, ago(25), CallStatus.RECEIVED, CallPriority.MEDIUM, null, null, "", "", "", "", ago(25), ago(20)),
            EmergencyCallRecord("SOS-2026-004", "u04", "Ц. Номин-Эрдэнэ", "+97699110004", "org_med", EmergencyCategory.MEDICAL, "Даралт огцом ихэссэн, толгой эргэж дотор муухайрч байна.", "Дархан-Уул, Дархан сум, 4-р баг", 49.4867, 105.9228, 22.0, ago(75), CallStatus.RESOLVED, CallPriority.HIGH, "team_med_1", null, "Өвчтөний даралтыг буулгаж аймгийн нэгдсэн эмнэлэгт хүргэсэн.", "", "", "", ago(75), ago(35)),
            EmergencyCallRecord("SOS-2026-005", "u05", "Г. Эрдэнэбат", "+97680110005", "org_police", EmergencyCategory.POLICE, "Орон сууцны гадаа автомашинууд мөргөлдөж маргаан үүслээ.", "Улаанбаатар, БГД, 3,4-р хороолол, Өргөө кино театрын өмнө", 47.9265, 106.8768, 9.5, ago(7), CallStatus.REVIEWING, CallPriority.HIGH, null, null, "", "", "Зам тээврийн осол / Маргаан", "", ago(7), ago(5)),
            EmergencyCallRecord("SOS-2026-006", "u06", "М. Энхжин", "+97695110006", "org_police", EmergencyCategory.POLICE, "Дэлгүүрийн урд сэжигтэй хүн цонх хагалж орохыг завдсан.", "Улаанбаатар, СХД, Драгон төвийн баруун талд", 47.9140, 106.8229, 14.2, ago(19), CallStatus.ASSIGNED, CallPriority.HIGH, "team_pol_2", null, "", "", "Хулгайлахыг завдсан", "", ago(19), ago(11)),
            EmergencyCallRecord("SOS-2026-007", "u07", "С. Мөнх-Оргил", "+97694110007", "org_police", EmergencyCategory.POLICE, "Шөнийн цагаар чанга хөгжим тавьж оршин суугчдын амгалан тайван байдлыг алдагдуулж байна.", "Улаанбаатар, ЧД, 5-р хороо", 47.9288, 106.9061, 18.0, ago(95), CallStatus.RESOLVED, CallPriority.LOW, "team_pol_1", null, "Анхааруулга өгч хэв журам сахиуллаа.", "", "Олон нийтийн хэв журам", "", ago(95), ago(55)),
            EmergencyCallRecord("SOS-2026-008", "u08", "Т. Хулан", "+97699110008", "org_police", EmergencyCategory.POLICE, "Түрийвч, бичиг баримтаа алдсан талаар бүртгүүлэх шаардлагатай.", "Эрдэнэт хот, Баян-Өндөр сум, Амар талбай", 49.0333, 104.0833, 25.0, ago(140), CallStatus.RESOLVED, CallPriority.LOW, "team_pol_1", null, "Тэмдэглэл үйлдэж шалгалтад шилжүүлэв.", "", "Алдагдсан эд зүйл", "", ago(140), ago(110)),
            EmergencyCallRecord("SOS-2026-009", "u09", "Н. Амарсанаа", "+97688110009", "org_fire", EmergencyCategory.FIRE, "Гал тогооны цахилгаан хэрэгсэл шатаж өтгөн хар утаа гарч байна!", "Улаанбаатар, БЗД, 14-р хороо, Нарны зам 51", 47.9082, 106.9420, 6.8, ago(9), CallStatus.ON_SCENE, CallPriority.CRITICAL, "team_fire_1", null, "", "Өндөр — Орон сууцны тархах эрсдэлтэй", "", "", ago(9), ago(3)),
            EmergencyCallRecord("SOS-2026-010", "u10", "Ж. Анужин", "+97691110010", "org_fire", EmergencyCategory.FIRE, "Зуслангийн хашаанд хуурай өвс шатаж байна, салхи хүчтэй.", "Улаанбаатар, ЧД, 7 буудал орчим", 47.9682, 106.9065, 19.5, ago(16), CallStatus.SENT, CallPriority.HIGH, null, null, "", "Дунд-Өндөр — Салхитай бүс", "", "", ago(16), ago(16), isEscalated = true),
            EmergencyCallRecord("SOS-2026-011", "u01", "Б. Бат-Эрдэнэ", "+97699110001", "org_fire", EmergencyCategory.FIRE, "Автомашины хөдөлгүүрээс утаа савсаж гал авалцлаа.", "Улаанбаатар, ХУД, Наадамчдын зам", 47.8825, 106.8542, 12.1, ago(180), CallStatus.RESOLVED, CallPriority.HIGH, "team_fire_2", null, "Галыг бүрэн унтраасан, хүн бэртээгүй.", "Хяналтад орсон", "", "", ago(180), ago(145)),
            EmergencyCallRecord("SOS-2026-012", "u02", "О. Сарантуяа", "+97699110002", "org_fire", EmergencyCategory.FIRE, "Хээр талд хог хаягдал шатсан байдалтай харагдаж байна.", "Дорнод, Чойбалсан хот, 3-р баг", 48.0725, 114.5326, 35.0, ago(220), CallStatus.RESOLVED, CallPriority.MEDIUM, "team_fire_1", null, "Орон нутгийн анги унтрааж шалгасан.", "Бага", "", "", ago(220), ago(190)),
            EmergencyCallRecord("SOS-2026-013", "u03", "Д. Тэмүүлэн", "+97688110003", "org_rescue", EmergencyCategory.RESCUE, "Ууланд алхаж явсан 2 иргэн мананд төөрч зам олохгүй байна.", "Төв аймаг, Богдхан уулын өвөр, Манзушир", 47.7681, 106.9936, 42.0, ago(28), CallStatus.EN_ROUTE, CallPriority.CRITICAL, "team_res_1", null, "", "", "", "Манан, хүйтэн салхи", ago(28), ago(10)),
            EmergencyCallRecord("SOS-2026-014", "u04", "Ц. Номин-Эрдэнэ", "+97699110004", "org_rescue", EmergencyCategory.DISASTER, "Үерийн ус далан давж 4 айлын хашаа усанд автах эрсдэлтэй.", "Улаанбаатар, БЗД, 21-р хороо, Сэлбэ голын эрэг", 47.9345, 106.9390, 14.0, ago(35), CallStatus.RECEIVED, CallPriority.HIGH, null, null, "", "", "", "Үерийн аюултай түвшин", ago(35), ago(27)),
            EmergencyCallRecord("SOS-2026-015", "u05", "Г. Эрдэнэбат", "+97680110005", "org_rescue", EmergencyCategory.DISASTER, "Цасан шуурганд автомашин зам дээр саатаж түлш бага үлдлээ.", "Өмнөговь, Даланзадгад сум, хойд зам", 43.5708, 104.4250, 58.0, ago(52), CallStatus.REVIEWING, CallPriority.CRITICAL, null, null, "", "", "", "Цасан шуурга, -24°C", ago(52), ago(40)),
            EmergencyCallRecord("SOS-2026-016", "u06", "М. Энхжин", "+97695110006", "org_rescue", EmergencyCategory.RESCUE, "Цахилгаан шатанд 3 хүн гацсан, хаалга нээгдэхгүй байна.", "Улаанбаатар, СБД, Энхтайвны өргөн чөлөө 28", 47.9188, 106.9177, 10.5, ago(120), CallStatus.RESOLVED, CallPriority.MEDIUM, "team_res_1", null, "Бүх зорчигчийг аюулгүй гаргалаа.", "", "", "Дотоод техникийн саатал", ago(120), ago(98)),
            EmergencyCallRecord("SOS-2026-017", "u07", "С. Мөнх-Оргил", "+97694110007", "org_other", EmergencyCategory.OTHER, "Гол замын гэрэлтүүлэг унтарч, ус дамжуулах шугам задарсан.", "Хөвсгөл, Мөрөн хот, 7-р баг", 49.6342, 100.1625, 28.0, ago(42), CallStatus.RECEIVED, CallPriority.MEDIUM, null, null, "", "", "", "", ago(42), ago(30)),
            EmergencyCallRecord("SOS-2026-018", "u08", "Т. Хулан", "+97699110008", "org_other", EmergencyCategory.OTHER, "Сургуулийн урд талын явган хүний гэрлэн дохио эвдэрч аюул үүсгэлээ.", "Улаанбаатар, БГД, 11-р хороо", 47.9218, 106.8852, 13.0, ago(64), CallStatus.SENT, CallPriority.LOW, null, null, "", "", "", "", ago(64), ago(64)),
            EmergencyCallRecord("SOS-2026-019", "u09", "Н. Амарсанаа", "+97688110009", "org_other", EmergencyCategory.OTHER, "Төв зам дээр хүнд даацын машин эвдэрч хөдөлгөөн бүрэн хаагдсан.", "Ховд, Жаргалант сум, төв зам", 48.0056, 91.6419, 31.0, ago(160), CallStatus.RESOLVED, CallPriority.MEDIUM, "team_oth_2", null, "Замын хөдөлгөөнийг чөлөөлсөн.", "", "", "", ago(160), ago(120)),
            EmergencyCallRecord("SOS-2026-020", "u10", "Ж. Анужин", "+97691110010", "org_rescue", EmergencyCategory.RESCUE, "Хүүхэд мөсөн дээр халтирч эрэг орчимд гацсан мэдээлэл ирлээ.", "Увс, Улаангом сум, 2-р баг", 49.9811, 92.0667, 26.0, ago(200), CallStatus.RESOLVED, CallPriority.HIGH, "team_res_2", null, "Хүүхдийг эцэг эхэд нь эсэн мэнд хүлээлгэн өгсөн.", "", "", "", ago(200), ago(170))
        )
    }

    fun buildInitialNotifications(nowMillis: Long = System.currentTimeMillis()): List<SpeedNotification> {
        fun ago(mins: Long) = nowMillis - mins * 60_000L
        val items = mutableListOf<SpeedNotification>()
        val templates = listOf(
            Triple("SOS хүсэлт илгээгдсэн", "Таны дуудлага системд амжилттай бүртгэгдлээ.", "SENT"),
            Triple("Байгууллага хүлээн авсан", "Холбогдох байгууллагын диспетчер дуудлагыг авлаа.", "RECEIVED"),
            Triple("Ажилтан шалгаж байна", "Яаралтай байдлын түвшнийг баталгаажуулж байна.", "REVIEWING"),
            Triple("Аврах баг томилогдсон", "Ойр байгаа боломжит багийг дуудлагад хуваариллаа.", "ASSIGNED"),
            Triple("Аврах баг хөдөлсөн", "Баг GPS байршлын дагуу чиглэлээ авч хөдөллөө.", "EN_ROUTE"),
            Triple("Тусламж үзүүлж байна", "Аврах баг ослын газарт ажиллаж эхэллээ.", "ON_SCENE"),
            Triple("Дуудлага шийдвэрлэгдсэн", "Хариу арга хэмжээ амжилттай дууслаа.", "RESOLVED")
        )
        for (i in 1..30) {
            val tpl = templates[(i - 1) % templates.size]
            val callNum = ((i - 1) % 20 + 1).toString().padStart(3, '0')
            items.add(
                SpeedNotification(
                    id = "notif_${i.toString().padStart(2, '0')}",
                    userId = "u${(((i - 1) % 10) + 1).toString().padStart(2, '0')}",
                    callId = "SOS-2026-$callNum",
                    title = tpl.first,
                    message = "SOS-2026-$callNum: ${tpl.second}",
                    status = tpl.third,
                    isRead = i > 8,
                    createdAtMillis = ago((i * 4).toLong())
                )
            )
        }
        return items
    }

    val nearbySupportCenters = listOf(
        NearbySupportCenter("Улсын Нэгдүгээр Төв Эмнэлэг", EmergencyCategory.MEDICAL, "СБД, С.Зоригийн гудамж 2", 1.1, "103"),
        NearbySupportCenter("Нийслэлийн Цагдаагийн Газар", EmergencyCategory.POLICE, "СБД, Бага тойруу 44", 0.9, "102"),
        NearbySupportCenter("Гал түймэр унтраах 10-р анги", EmergencyCategory.FIRE, "БЗД, Энхтайвны өргөн чөлөө", 2.1, "101"),
        NearbySupportCenter("Нийслэлийн Онцгой Байдлын Газар", EmergencyCategory.RESCUE, "ЧД, Бага тойруу 15", 1.4, "105")
    )

    val emergencyGuides = listOf(
        EmergencyGuideItem(
            titleMn = "Ухаан алдсан хүнд анхны тусламж",
            category = EmergencyCategory.MEDICAL,
            stepsMn = listOf(
                "Орчны аюулгүй байдлыг шалгаад хүний мөрнөөс зөөлөн сэгсэрч хариу шалгана.",
                "Амьсгал шалгаад, амьсгалгүй бол цээжний шахалтыг минутад 100-120 удаа хийнэ.",
                "Яаралтай 103 болон SPEED SOS дуудлага өгч, нарийн байршлаа баталгаажуулна."
            )
        ),
        EmergencyGuideItem(
            titleMn = "Гал түймрийн үед авах арга хэмжээ",
            category = EmergencyCategory.FIRE,
            stepsMn = listOf(
                "Тайван байж цахилгаан шат бүү ашиглаарай — яаралтай шатаар доош бууна.",
                "Утаа ихтэй үед чийгтэй даавуугаар ам, хамраа таглаж бөхийж явна.",
                "Аюулгүй зайд гарч 101 рүү залган байршил, давхар, дотор хүн үлдсэн эсэхийг хэлнэ."
            )
        ),
        EmergencyGuideItem(
            titleMn = "Цасан шуурга, ууланд төөрсөн үед",
            category = EmergencyCategory.RESCUE,
            stepsMn = listOf(
                "Утасны цэнэгээ хэмнэж гэрэлтүүлгээ багасган, дулаан байхын тулд хөдлөхгүй нөмөрт байрлана.",
                "Хэрэв GPS дохиотой бол координат болон нарийвчлалыг хадгалж SPEED-д хавсаргана.",
                "Ойр байгаа бартааг дагаж ганцаараа өөр тийш явахаас зайлсхийнэ."
            )
        )
    )
}
