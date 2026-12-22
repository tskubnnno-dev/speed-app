package com.example.data

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flood
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.PriorityCritical
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.PriorityLow
import com.example.ui.theme.PriorityMedium
import com.example.ui.theme.SpeedDisasterContainer
import com.example.ui.theme.SpeedDisasterIndigo
import com.example.ui.theme.SpeedFireContainer
import com.example.ui.theme.SpeedFireOrange
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedMedicalBlueContainer
import com.example.ui.theme.SpeedOtherContainer
import com.example.ui.theme.SpeedOtherSlate
import com.example.ui.theme.SpeedPoliceBlue
import com.example.ui.theme.SpeedPoliceContainer
import com.example.ui.theme.SpeedRescueContainer
import com.example.ui.theme.SpeedRescueTeal
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSosRedContainer
import com.example.ui.theme.SpeedSuccessGreen
import com.example.ui.theme.SpeedSuccessGreenContainer
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

enum class AppMode(val labelMn: String) {
    CITIZEN("Иргэн"),
    ORGANIZATION("Байгууллага"),
    RESCUE_TEAM("Аврах баг")
}

enum class UserRole(val labelMn: String) {
    CITIZEN("Иргэн"),
    DISPATCHER("Байгууллагын диспетчер"),
    MANAGER("Байгууллагын удирдлага"),
    RESCUE_TEAM("Аврах багийн ажилтан"),
    ADMIN("Системийн админ");

    companion object {
        fun fromString(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: CITIZEN
    }
}

enum class EmergencyCategory(
    val titleMn: String,
    val descriptionMn: String,
    val orgId: String,
    val orgNameMn: String,
    val hotline: String,
    val color: Color,
    val containerColor: Color,
    val icon: ImageVector
) {
    MEDICAL(
        titleMn = "Эмнэлгийн тусламж",
        descriptionMn = "Осолд орсон, бие муудсан, зүрх амьсгалын яаралтай дуудлага",
        orgId = "org_med",
        orgNameMn = "Нийслэлийн түргэн тусламжийн төв",
        hotline = "103",
        color = SpeedMedicalBlue,
        containerColor = SpeedMedicalBlueContainer,
        icon = Icons.Filled.LocalHospital
    ),
    POLICE(
        titleMn = "Цагдаагийн тусламж",
        descriptionMn = "Гэмт хэрэг, зөрчил, олон нийтийн хэв журам, аюулгүй байдал",
        orgId = "org_police",
        orgNameMn = "Цагдаагийн ерөнхий газар",
        hotline = "102",
        color = SpeedPoliceBlue,
        containerColor = SpeedPoliceContainer,
        icon = Icons.Filled.LocalPolice
    ),
    FIRE(
        titleMn = "Гал түймрийн дуудлага",
        descriptionMn = "Барилга, орон сууц, автомашин болон ой хээрийн гал түймэр",
        orgId = "org_fire",
        orgNameMn = "Гал түймэр унтраах, аврах анги",
        hotline = "101",
        color = SpeedFireOrange,
        containerColor = SpeedFireContainer,
        icon = Icons.Filled.LocalFireDepartment
    ),
    RESCUE(
        titleMn = "Аврах ажиллагаа",
        descriptionMn = "Төөрсөн, гацсан, усанд осолдсон хүмүүсийг эрэн хайх, аврах",
        orgId = "org_rescue",
        orgNameMn = "Онцгой байдлын аврах анги",
        hotline = "105",
        color = SpeedRescueTeal,
        containerColor = SpeedRescueContainer,
        icon = Icons.Filled.SupportAgent
    ),
    DISASTER(
        titleMn = "Байгалийн гамшиг",
        descriptionMn = "Үер, цасан шуурга, хүчтэй салхи, газар хөдлөлтийн эрсдэл",
        orgId = "org_rescue",
        orgNameMn = "Онцгой байдлын аврах анги",
        hotline = "105",
        color = SpeedDisasterIndigo,
        containerColor = SpeedDisasterContainer,
        icon = Icons.Filled.Flood
    ),
    OTHER(
        titleMn = "Бусад тусламж",
        descriptionMn = "Зам хаагдсан, инженерийн шугам, бусад шуурхай зохицуулалт",
        orgId = "org_other",
        orgNameMn = "Нэгдсэн зохицуулалтын төв",
        hotline = "105",
        color = SpeedOtherSlate,
        containerColor = SpeedOtherContainer,
        icon = Icons.Filled.MoreHoriz
    );

    companion object {
        fun fromString(raw: String?): EmergencyCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class CallStatus(
    val labelMn: String,
    val stepIndex: Int,
    val color: Color,
    val containerColor: Color
) {
    SENT("SOS илгээгдсэн", 0, SpeedSosRed, SpeedSosRedContainer),
    RECEIVED("Байгууллага хүлээн авсан", 1, SpeedFireOrange, SpeedFireContainer),
    REVIEWING("Ажилтан шалгаж байна", 2, SpeedDisasterIndigo, SpeedDisasterContainer),
    ASSIGNED("Аврах баг томилогдсон", 3, SpeedMedicalBlue, SpeedMedicalBlueContainer),
    EN_ROUTE("Аврах баг хөдөлсөн", 4, SpeedPoliceBlue, SpeedPoliceContainer),
    ON_SCENE("Тусламж үзүүлж байна", 5, SpeedRescueTeal, SpeedRescueContainer),
    RESOLVED("Шийдвэрлэгдсэн", 6, SpeedSuccessGreen, SpeedSuccessGreenContainer),
    CANCELLED("Цуцлагдсан", -1, SpeedOtherSlate, SpeedOtherContainer);

    companion object {
        fun fromString(raw: String?): CallStatus =
            entries.firstOrNull { it.name == raw } ?: SENT
    }
}

enum class CallPriority(
    val labelMn: String,
    val color: Color
) {
    CRITICAL("Онцгой яаралтай", PriorityCritical),
    HIGH("Өндөр", PriorityHigh),
    MEDIUM("Дунд", PriorityMedium),
    LOW("Бага", PriorityLow);

    companion object {
        fun fromString(raw: String?): CallPriority =
            entries.firstOrNull { it.name == raw } ?: HIGH
    }
}

@Keep
@IgnoreExtraProperties
data class SpeedUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val phoneNumber: String = "",
    val role: String = UserRole.CITIZEN.name,
    val organizationId: String = "",
    @get:PropertyName("isDemo") @PropertyName("isDemo") val demoMode: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val roleEnum: UserRole get() = UserRole.fromString(role)
}

data class Organization(
    val id: String,
    val nameMn: String,
    val shortNameMn: String,
    val hotline: String,
    val category: EmergencyCategory,
    val activeRegionMn: String,
    val equipmentNoteMn: String,
    val demoMode: Boolean = true
)

data class RescueTeam(
    val id: String,
    val organizationId: String,
    val nameMn: String,
    val leaderNameMn: String,
    val phoneNumber: String,
    val vehicleLabelMn: String,
    val equipmentSummaryMn: String,
    val latitude: Double,
    val longitude: Double,
    val areaNameMn: String,
    val available: Boolean = true,
    val currentCallId: String? = null,
    val demoMode: Boolean = true
)

data class EmergencyCallRecord(
    val id: String,
    val userId: String,
    val callerName: String,
    val phoneNumber: String,
    val organizationId: String,
    val category: EmergencyCategory,
    val description: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val locationAccuracy: Double,
    val locationUpdatedAtMillis: Long,
    val status: CallStatus,
    val priority: CallPriority,
    val assignedTeamId: String? = null,
    val photoUri: String? = null,
    val resolutionReport: String = "",
    val fireRiskLevel: String = "",
    val caseClassification: String = "",
    val weatherRisk: String = "",
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val isEscalated: Boolean = false,
    val isDemo: Boolean = true
)

data class SpeedNotification(
    val id: String,
    val userId: String,
    val callId: String,
    val title: String,
    val message: String,
    val status: String,
    val isRead: Boolean = false,
    val createdAtMillis: Long,
    val isDemo: Boolean = true
)

data class SpeedAuditLog(
    val id: String,
    val userId: String,
    val callId: String,
    val action: String,
    val actorName: String,
    val details: String,
    val createdAtMillis: Long,
    val isDemo: Boolean = true
)

data class MongoliaLocationPreset(
    val nameMn: String,
    val regionMn: String,
    val latitude: Double,
    val longitude: Double
)

data class NearbySupportCenter(
    val nameMn: String,
    val category: EmergencyCategory,
    val addressMn: String,
    val distanceKm: Double,
    val phone: String
)

data class EmergencyGuideItem(
    val titleMn: String,
    val category: EmergencyCategory,
    val stepsMn: List<String>
)

data class LocationState(
    val latitude: Double = 47.9188,
    val longitude: Double = 106.9177,
    val accuracyMeters: Float = 12.0f,
    val addressMn: String = "Улаанбаатар, Сүхбаатар дүүрэг, 1-р хороо, Энхтайвны өргөн чөлөө",
    val isConfirmed: Boolean = false,
    val isUsingGps: Boolean = false,
    val isFetching: Boolean = false,
    val lastUpdatedMillis: Long = System.currentTimeMillis(),
    val statusMessageMn: String = "GPS байршил хүлээгдэж байна"
)

data class AiTriageResult(
    val suggestedCategory: EmergencyCategory,
    val suggestedPriority: CallPriority,
    val summary: String,
    val missingInfo: List<String>,
    val operatorAdvice: String,
    val citizenFirstAidTip: String,
    val disclaimer: String
)

sealed interface AiTriageState {
    data object Idle : AiTriageState
    data object Loading : AiTriageState
    data class Success(val result: AiTriageResult) : AiTriageState
    data class Error(val message: String) : AiTriageState
}

@Keep
@IgnoreExtraProperties
data class FirestoreEmergencyCall(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phoneNumber: String = "",
    val organizationId: String = "",
    val category: String = EmergencyCategory.MEDICAL.name,
    val description: String = "",
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val locationAccuracy: Double = 0.0,
    @ServerTimestamp val locationUpdatedAt: Timestamp? = null,
    val status: String = CallStatus.SENT.name,
    val priority: String = CallPriority.HIGH.name,
    val assignedTeamId: String? = null,
    @get:PropertyName("isDemo") @PropertyName("isDemo") val demoMode: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val callId: String = "",
    val title: String = "",
    val message: String = "",
    val status: String = "SENT",
    @get:PropertyName("isRead") @PropertyName("isRead") val read: Boolean = false,
    @get:PropertyName("isDemo") @PropertyName("isDemo") val demoMode: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class SystemSettings(
    val escalationTimeoutSeconds: Int = 180,
    val duplicateWindowSeconds: Int = 60,
    val duplicateRadiusMeters: Double = 150.0,
    val demoModeEnabled: Boolean = true
)
