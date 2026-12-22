package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class FirstAidVisualGuide(
    val id: String,
    val titleMn: String,
    @DrawableRes val drawableRes: Int,
    val stepsMn: List<String>,
    val warningMn: String,
    val whenToCallProMn: String,
    val sourceLabelMn: String = "Жишиг анхны тусламжийн дүрслэл · Мэргэжлийн сургалт, эмчийг орлохгүй"
)

object FirstAidLibrary {

    val BLEEDING = FirstAidVisualGuide(
        id = "BLEEDING",
        titleMn = "Цус алдалтын үед шууд даралт өгөх",
        drawableRes = R.drawable.img_firstaid_bleeding,
        stepsMn = listOf(
            "Боломжтой бол нэг удаагийн бээлий өмсөж эсвэл гараа цэвэрлэн аюулгүй байдлаа хангана.",
            "Цэвэр самбай, даавууг нугалан шарх дээр шууд, тогтмол даралт өгнө.",
            "Даавуу цусаар нэвтэрсэн тохиолдолд доод давхаргыг авалгүй дээрээс нь дахин нэмж дарна.",
            "Боломжтой бол гэмтсэн мөчийг зүрхний түвшнээс дээш өргөн тайван байлгана."
        ),
        warningMn = "Шарханд гаднын биет зоогдсон бол бүү сугалаарай; түүнийг тойруулан зөөлөн дарна.",
        whenToCallProMn = "Цус тогтохгүй, олгойдон гарч байгаа, толгой эргэх, цайрах шинж илэрвэл нэн даруй 103 болон SPEED SOS дуудна."
    )

    val BURN = FirstAidVisualGuide(
        id = "BURN",
        titleMn = "Түлэгдэлтийг сэрүүн усаар хөргөх",
        drawableRes = R.drawable.img_firstaid_burn,
        stepsMn = listOf(
            "Түлэгдэх эх үүсвэрээс нэн даруй холдож, халуун хэсгийн аюулгүй байдлыг шалгана.",
            "Түлэгдсэн хэсгийг сэрүүн (хэт мөстэй биш) урсгал усаар 10–20 минут зөөлөн хөргөнө.",
            "Хэрэв арьсанд наалдаагүй бол бөгж, цаг, бариу хувцсыг болгоомжтой тайлна.",
            "Цэвэр, наалдахгүй боолтоор эсвэл цэвэр хүнсний хальсаар зөөлөн бүрхэнэ."
        ),
        warningMn = "Тос, шүдний оо, мөс шууд түрхэхгүй, цэврүүг хагалахгүй байх.",
        whenToCallProMn = "Нүүр, гар, үе мөч, том талбай түлэгдсэн эсвэл амьсгалын замын түлэгдлийн шинж байвал 103 руу залгана."
    )

    val BREATHING = FirstAidVisualGuide(
        id = "BREATHING",
        titleMn = "Ухаан санаа, амьсгал шалгах",
        drawableRes = R.drawable.img_firstaid_breathing,
        stepsMn = listOf(
            "Орчин аюулгүй эсэхийг шалгаад хохирогчийн мөрнөөс зөөлөн товшиж 'Зүгээр үү?' гэж асууна.",
            "Хариу өгөхгүй бол толгойг зөөлөн гэдийлгэн эрүүг өргөж, цээжний хөдөлгөөнийг 10 секунд хүртэл ажиглана.",
            "Амьсгалахгүй эсвэл амьсгаа тасалдсан бол нэн даруй 103 дуудаж цээжний шахалт эхлүүлнэ.",
            "Хэвийн амьсгалж байгаа бол нуруу, хүзүүний гэмтэлгүй үед хажуу тийш тогтворжуулан байлгана."
        ),
        warningMn = "Авто осол, өндрөөс уналтын үед хүзүү, нурууны гэмтлийг тооцоолж толгойг огцом хөдөлгөхгүй.",
        whenToCallProMn = "Ухаангүй, амьсгалгүй, амьсгалахад хүндрэлтэй бүх тохиолдолд нэмэлт хүлээлтгүйгээр 103 болон SPEED SOS дуудна."
    )

    val SCENE_SAFETY = FirstAidVisualGuide(
        id = "SCENE_SAFETY",
        titleMn = "Ослын газарт аюулгүй байдлаа хамгаалах",
        drawableRes = R.drawable.img_firstaid_scene_safety,
        stepsMn = listOf(
            "Эхлээд өөрийн болон эргэн тойрны хүмүүсийн аюулгүй байдлыг (замын хөдөлгөөн, цахилгаан, гал, утаа) үнэлнэ.",
            "Замын осол бол ослын гэрэл асааж, аюулын гурвалжин тэмдгийг ойролцоогоор 50 метрт байрлуулна.",
            "Хохирогчид шууд аюул (гал, дэлбэрэлт) заналхийлээгүй бол хөдөлгөхөөс зайлсхийнэ.",
            "GPS байршлаа баталгаажуулан яаралтай тусламж дуудаж, мэргэжлийн баг иртэл аюулгүй зайд хүлээнэ."
        ),
        warningMn = "Хүчдэлтэй утас, өтгөн утаа, нуралтын бүс рүү мэргэжлийн хамгаалалтгүйгээр орж болохгүй.",
        whenToCallProMn = "Аюултай орчин, гал, хий алдалт, зам тээврийн ноцтой осолд 101/102/103/105 руу шууд хандана."
    )

    val all: List<FirstAidVisualGuide> = listOf(
        SCENE_SAFETY,
        BREATHING,
        BLEEDING,
        BURN
    )

    fun findByIds(ids: List<String>): List<FirstAidVisualGuide> {
        if (ids.isEmpty()) return emptyList()
        val map = all.associateBy { it.id }
        return ids.mapNotNull { map[it.uppercase().trim()] }.distinctBy { it.id }
    }
}
