package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiTriageResult
import com.example.data.AiTriageState
import com.example.data.AppMode
import com.example.data.CallPriority
import com.example.data.CallStatus
import com.example.data.EmergencyCallRecord
import com.example.data.EmergencyCategory
import com.example.data.LocationState
import com.example.data.LocationTracker
import com.example.data.MongoliaLocationPreset
import com.example.data.Organization
import com.example.data.RescueTeam
import com.example.data.SpeedAiService
import com.example.data.SpeedAuditLog
import com.example.data.SpeedDemoData
import com.example.data.SpeedFirestoreRepository
import com.example.data.SpeedNotification
import com.example.data.SpeedUser
import com.example.data.SystemSettings
import com.example.data.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

data class SpeedSession(
    val isAuthenticated: Boolean = false,
    val isGoogleAuthenticated: Boolean = false,
    val userId: String = "demo_citizen",
    val displayName: String = "Б. Бат-Эрдэнэ",
    val phoneNumber: String = "+97699110001",
    val role: UserRole = UserRole.CITIZEN,
    val appMode: AppMode = AppMode.CITIZEN,
    val selectedOrgId: String = "org_med",
    val selectedTeamId: String = "team_med_1",
    val isDemo: Boolean = true
)

data class SpeedUiState(
    val session: SpeedSession = SpeedSession(),
    val location: LocationState = LocationState(),
    val organizations: List<Organization> = SpeedDemoData.organizations,
    val demoUsers: List<SpeedUser> = SpeedDemoData.demoUsers,
    val teams: List<RescueTeam> = SpeedDemoData.rescueTeams,
    val calls: List<EmergencyCallRecord> = SpeedDemoData.buildInitialCalls(),
    val notifications: List<SpeedNotification> = SpeedDemoData.buildInitialNotifications(),
    val auditLogs: List<SpeedAuditLog> = emptyList(),
    val systemSettings: SystemSettings = SystemSettings(),
    val draftAiState: AiTriageState = AiTriageState.Idle,
    val dispatcherAiStates: Map<String, AiTriageState> = emptyMap(),
    val bannerMessage: String? = null,
    val lastCreatedCallId: String? = null,
    val isSyncingCloud: Boolean = false,
    val cloudSyncError: String? = null
)

class SpeedViewModel(
    private val firestoreRepository: SpeedFirestoreRepository,
    private val aiService: SpeedAiService = SpeedAiService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpeedUiState())
    val uiState: StateFlow<SpeedUiState> = _uiState.asStateFlow()

    private val callCounter = AtomicInteger(21)
    private var cloudObserveJob: Job? = null

    init {
        startEscalationWatcher()
        // If Firebase already has a Google-signed-in user on startup, reflect it smoothly
        val currentUser = try {
            Firebase.auth.currentUser
        } catch (_: Exception) {
            null
        }
        if (currentUser != null) {
            onGoogleSignInCompleted(
                uid = currentUser.uid,
                name = currentUser.displayName ?: "SPEED Хэрэглэгч",
                phoneFallback = currentUser.phoneNumber ?: "+97699110001"
            )
        }
    }

    private fun startEscalationWatcher() {
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                val now = System.currentTimeMillis()
                val timeoutMs = _uiState.value.systemSettings.escalationTimeoutSeconds * 1000L
                val newlyEscalated = mutableListOf<EmergencyCallRecord>()
                _uiState.update { state ->
                    val updatedCalls = state.calls.map { call ->
                        if (call.status == CallStatus.SENT && !call.isEscalated && (now - call.createdAtMillis) >= timeoutMs) {
                            val escalated = call.copy(isEscalated = true, updatedAtMillis = now)
                            newlyEscalated.add(escalated)
                            escalated
                        } else {
                            call
                        }
                    }
                    if (newlyEscalated.isEmpty()) state
                    else {
                        val escalationNotifs = newlyEscalated.map { c ->
                            SpeedNotification(
                                id = "esc_${c.id}_${now}",
                                userId = c.userId,
                                callId = c.id,
                                title = "Хугацаа хэтэрсэн анхааруулга",
                                message = "${c.id} дуудлагыг хүлээн аваагүй хугацаа хэтэрсэн тул ахлах ажилтанд мэдэгдлээ.",
                                status = "ESCALATION",
                                isRead = false,
                                createdAtMillis = now
                            )
                        }
                        state.copy(
                            calls = updatedCalls,
                            notifications = escalationNotifs + state.notifications
                        )
                    }
                }
            }
        }
    }

    fun onGoogleSignInCompleted(uid: String, name: String, phoneFallback: String = "+97699110001") {
        _uiState.update { state ->
            state.copy(
                session = state.session.copy(
                    isAuthenticated = true,
                    isGoogleAuthenticated = true,
                    userId = uid,
                    displayName = name.ifBlank { "SPEED Хэрэглэгч" },
                    phoneNumber = phoneFallback,
                    role = UserRole.CITIZEN,
                    appMode = AppMode.CITIZEN,
                    isDemo = true
                ),
                bannerMessage = "Google бүртгэлээр амжилттай нэвтэрлээ. Таны дуудлага Firestore-д синк хийгдэнэ.",
                cloudSyncError = null
            )
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingCloud = true) }
            val result = firestoreRepository.upsertUserProfile(
                displayName = name,
                phoneNumber = phoneFallback,
                isDemo = true
            )
            _uiState.update {
                it.copy(
                    isSyncingCloud = false,
                    cloudSyncError = result.exceptionOrNull()?.localizedMessage
                )
            }
        }
        observeCloudCalls(uid)
    }

    private fun observeCloudCalls(uid: String) {
        cloudObserveJob?.cancel()
        if (uid.isBlank()) return
        cloudObserveJob = viewModelScope.launch {
            firestoreRepository.observeUserCalls(uid)
                .catch { error ->
                    val firestoreError = generateSequence<Throwable>(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _uiState.update { it.copy(cloudSyncError = (firestoreError ?: error).localizedMessage) }
                }
                .collect { remoteCalls ->
                    if (remoteCalls.isNotEmpty()) {
                        _uiState.update { state ->
                            val existingById = state.calls.associateBy { it.id }.toMutableMap()
                            remoteCalls.forEach { rc ->
                                if (rc.id.isNotBlank()) {
                                    existingById[rc.id] = EmergencyCallRecord(
                                        id = rc.id,
                                        userId = rc.userId,
                                        callerName = state.session.displayName,
                                        phoneNumber = rc.phoneNumber,
                                        organizationId = rc.organizationId,
                                        category = EmergencyCategory.fromString(rc.category),
                                        description = rc.description,
                                        address = rc.address,
                                        latitude = rc.latitude,
                                        longitude = rc.longitude,
                                        locationAccuracy = rc.locationAccuracy,
                                        locationUpdatedAtMillis = rc.locationUpdatedAt?.toDate()?.time
                                            ?: System.currentTimeMillis(),
                                        status = CallStatus.fromString(rc.status),
                                        priority = CallPriority.fromString(rc.priority),
                                        assignedTeamId = rc.assignedTeamId,
                                        createdAtMillis = rc.createdAt?.toDate()?.time
                                            ?: System.currentTimeMillis(),
                                        updatedAtMillis = rc.updatedAt?.toDate()?.time
                                            ?: System.currentTimeMillis(),
                                        isDemo = rc.demoMode
                                    )
                                }
                            }
                            state.copy(
                                calls = existingById.values.sortedByDescending { it.createdAtMillis }
                            )
                        }
                    }
                }
        }
    }

    fun signInWithDemoPhone(phoneDigits: String, fullName: String, mode: AppMode = AppMode.CITIZEN) {
        val cleanPhone = if (phoneDigits.startsWith("+976")) phoneDigits else "+976$phoneDigits"
        val cleanName = fullName.trim().ifBlank {
            when (mode) {
                AppMode.CITIZEN -> "Б. Бат-Эрдэнэ"
                AppMode.ORGANIZATION -> "Л. Ганзориг (Диспетчер)"
                AppMode.RESCUE_TEAM -> "З. Одгэрэл (Аврах баг)"
            }
        }
        val role = when (mode) {
            AppMode.CITIZEN -> UserRole.CITIZEN
            AppMode.ORGANIZATION -> UserRole.DISPATCHER
            AppMode.RESCUE_TEAM -> UserRole.RESCUE_TEAM
        }
        _uiState.update { state ->
            state.copy(
                session = state.session.copy(
                    isAuthenticated = true,
                    isGoogleAuthenticated = Firebase.auth.currentUser != null,
                    userId = Firebase.auth.currentUser?.uid ?: when (mode) {
                        AppMode.CITIZEN -> "u01"
                        AppMode.ORGANIZATION -> "u11"
                        AppMode.RESCUE_TEAM -> "u16"
                    },
                    displayName = cleanName,
                    phoneNumber = cleanPhone,
                    role = role,
                    appMode = mode,
                    isDemo = true
                ),
                bannerMessage = "Demo горимоор нэвтэрлээ (${mode.labelMn}). Бодит дуудлага дамжуулахгүй."
            )
        }
    }

    fun quickEnterRole(mode: AppMode) {
        val defaultPhone = when (mode) {
            AppMode.CITIZEN -> "99110001"
            AppMode.ORGANIZATION -> "99110011"
            AppMode.RESCUE_TEAM -> "89110016"
        }
        signInWithDemoPhone(defaultPhone, "", mode)
    }

    fun switchAppMode(mode: AppMode) {
        _uiState.update { state ->
            state.copy(session = state.session.copy(appMode = mode))
        }
    }

    fun selectOrganization(orgId: String) {
        _uiState.update { state ->
            state.copy(session = state.session.copy(selectedOrgId = orgId))
        }
    }

    fun selectRescueTeam(teamId: String) {
        _uiState.update { state ->
            state.copy(session = state.session.copy(selectedTeamId = teamId))
        }
    }

    fun signOutLocal() {
        cloudObserveJob?.cancel()
        _uiState.update { state ->
            state.copy(
                session = SpeedSession(isAuthenticated = false),
                bannerMessage = null,
                draftAiState = AiTriageState.Idle
            )
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun clearLastCreatedCallId() {
        _uiState.update { it.copy(lastCreatedCallId = null) }
    }

    fun fetchGpsLocation(context: Context) {
        _uiState.update {
            it.copy(
                location = it.location.copy(
                    isFetching = true,
                    statusMessageMn = "GPS байршил тодорхойлж байна..."
                )
            )
        }
        viewModelScope.launch {
            val result = LocationTracker.fetchCurrentLocation(context)
            result.fold(
                onSuccess = { newLoc ->
                    _uiState.update { it.copy(location = newLoc) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            location = it.location.copy(
                                isFetching = false,
                                isUsingGps = false,
                                statusMessageMn = err.message ?: "GPS дохио олдсонгүй. Гараар оруулна уу."
                            )
                        )
                    }
                }
            )
        }
    }

    fun applyManualLocationPreset(preset: MongoliaLocationPreset) {
        _uiState.update { state ->
            state.copy(
                location = state.location.copy(
                    latitude = preset.latitude,
                    longitude = preset.longitude,
                    accuracyMeters = 15f,
                    addressMn = "${preset.regionMn}, ${preset.nameMn}",
                    isConfirmed = true,
                    isUsingGps = false,
                    isFetching = false,
                    lastUpdatedMillis = System.currentTimeMillis(),
                    statusMessageMn = "Байршил гараар баталгаажлаа"
                )
            )
        }
    }

    fun updateManualAddress(address: String, lat: Double? = null, lon: Double? = null) {
        _uiState.update { state ->
            state.copy(
                location = state.location.copy(
                    addressMn = address,
                    latitude = lat ?: state.location.latitude,
                    longitude = lon ?: state.location.longitude,
                    isUsingGps = false,
                    lastUpdatedMillis = System.currentTimeMillis(),
                    statusMessageMn = "Хаяг шинэчлэгдлээ"
                )
            )
        }
    }

    fun confirmLocation() {
        _uiState.update { state ->
            state.copy(
                location = state.location.copy(
                    isConfirmed = true,
                    lastUpdatedMillis = System.currentTimeMillis(),
                    statusMessageMn = "Байршил баталгаажсан"
                ),
                bannerMessage = "Таны байршил SOS дуудлагад хавсаргахад бэлэн боллоо."
            )
        }
    }

    fun hasPotentialDuplicateCall(category: EmergencyCategory): EmergencyCallRecord? {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val windowMs = state.systemSettings.duplicateWindowSeconds * 1000L
        return state.calls.firstOrNull { call ->
            call.userId == state.session.userId &&
                call.category == category &&
                call.status != CallStatus.RESOLVED &&
                call.status != CallStatus.CANCELLED &&
                (now - call.createdAtMillis) < windowMs &&
                LocationTracker.haversineMeters(
                    call.latitude,
                    call.longitude,
                    state.location.latitude,
                    state.location.longitude
                ) <= state.systemSettings.duplicateRadiusMeters
        }
    }

    fun createSosCall(
        category: EmergencyCategory,
        description: String,
        photoUri: String?,
        priorityOverride: CallPriority? = null
    ): EmergencyCallRecord {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val num = callCounter.getAndIncrement().toString().padStart(3, '0')
        val callId = "SOS-2026-$num"
        val defaultPriority = when (category) {
            EmergencyCategory.MEDICAL, EmergencyCategory.FIRE -> CallPriority.CRITICAL
            EmergencyCategory.POLICE, EmergencyCategory.RESCUE, EmergencyCategory.DISASTER -> CallPriority.HIGH
            EmergencyCategory.OTHER -> CallPriority.MEDIUM
        }
        val finalPriority = priorityOverride ?: defaultPriority
        val newCall = EmergencyCallRecord(
            id = callId,
            userId = state.session.userId,
            callerName = state.session.displayName,
            phoneNumber = state.session.phoneNumber,
            organizationId = category.orgId,
            category = category,
            description = description.trim().ifBlank { "${category.titleMn} — яаралтай тусламж шаардлагатай." },
            address = state.location.addressMn,
            latitude = state.location.latitude,
            longitude = state.location.longitude,
            locationAccuracy = state.location.accuracyMeters.toDouble(),
            locationUpdatedAtMillis = state.location.lastUpdatedMillis,
            status = CallStatus.SENT,
            priority = finalPriority,
            photoUri = photoUri,
            createdAtMillis = now,
            updatedAtMillis = now,
            isEscalated = false,
            isDemo = true
        )
        val notif = SpeedNotification(
            id = "notif_${now}",
            userId = newCall.userId,
            callId = callId,
            title = "SOS хүсэлт илгээгдсэн",
            message = "$callId (${category.titleMn}) дуудлага ${category.orgNameMn} системд бүртгэгдлээ.",
            status = CallStatus.SENT.name,
            isRead = false,
            createdAtMillis = now,
            isDemo = true
        )
        val audit = SpeedAuditLog(
            id = "log_${now}",
            userId = newCall.userId,
            callId = callId,
            action = "CALL_CREATED",
            actorName = state.session.displayName,
            details = "${category.titleMn} SOS дуудлага үүсгэлээ (Demo).",
            createdAtMillis = now,
            isDemo = true
        )

        _uiState.update { current ->
            current.copy(
                calls = listOf(newCall) + current.calls,
                notifications = listOf(notif) + current.notifications,
                auditLogs = listOf(audit) + current.auditLogs,
                lastCreatedCallId = callId,
                bannerMessage = "$callId дуудлага амжилттай дамжлаа (Demo горим)."
            )
        }

        if (state.session.isGoogleAuthenticated) {
            viewModelScope.launch {
                val res = firestoreRepository.saveEmergencyCall(newCall)
                firestoreRepository.saveNotification(notif)
                firestoreRepository.appendAuditLog(audit)
                if (res.isFailure) {
                    _uiState.update { it.copy(cloudSyncError = res.exceptionOrNull()?.localizedMessage) }
                }
            }
        }
        return newCall
    }

    fun updateCallStatus(
        callId: String,
        newStatus: CallStatus,
        actorName: String? = null,
        resolutionNote: String? = null
    ) {
        val now = System.currentTimeMillis()
        val state = _uiState.value
        val target = state.calls.firstOrNull { it.id == callId } ?: return
        val actor = actorName ?: state.session.displayName

        _uiState.update { current ->
            val updatedCalls = current.calls.map { call ->
                if (call.id == callId) {
                    call.copy(
                        status = newStatus,
                        resolutionReport = resolutionNote ?: call.resolutionReport,
                        updatedAtMillis = now,
                        isEscalated = if (newStatus != CallStatus.SENT) false else call.isEscalated
                    )
                } else call
            }
            val updatedTeams = if (newStatus == CallStatus.RESOLVED || newStatus == CallStatus.CANCELLED) {
                current.teams.map { team ->
                    if (team.currentCallId == callId) team.copy(available = true, currentCallId = null) else team
                }
            } else current.teams

            val notif = SpeedNotification(
                id = "notif_${callId}_${newStatus.name}_$now",
                userId = target.userId,
                callId = callId,
                title = newStatus.labelMn,
                message = "$callId: ${newStatus.labelMn}${if (!resolutionNote.isNullOrBlank()) " — $resolutionNote" else ""}",
                status = newStatus.name,
                isRead = false,
                createdAtMillis = now
            )
            val audit = SpeedAuditLog(
                id = "log_${callId}_${newStatus.name}_$now",
                userId = target.userId,
                callId = callId,
                action = "STATUS_${newStatus.name}",
                actorName = actor,
                details = "${target.status.labelMn} -> ${newStatus.labelMn}",
                createdAtMillis = now
            )
            current.copy(
                calls = updatedCalls,
                teams = updatedTeams,
                notifications = listOf(notif) + current.notifications,
                auditLogs = listOf(audit) + current.auditLogs,
                bannerMessage = "$callId төлөв шинэчлэгдлээ: ${newStatus.labelMn}"
            )
        }

        if (state.session.isGoogleAuthenticated && target.userId == state.session.userId) {
            viewModelScope.launch {
                firestoreRepository.updateCallStatus(callId, newStatus, target.assignedTeamId)
            }
        }
    }

    fun assignTeamToCall(callId: String, teamId: String) {
        val now = System.currentTimeMillis()
        val state = _uiState.value
        val targetCall = state.calls.firstOrNull { it.id == callId } ?: return
        val targetTeam = state.teams.firstOrNull { it.id == teamId } ?: return

        _uiState.update { current ->
            val updatedCalls = current.calls.map { call ->
                if (call.id == callId) {
                    call.copy(
                        assignedTeamId = teamId,
                        status = CallStatus.ASSIGNED,
                        isEscalated = false,
                        updatedAtMillis = now
                    )
                } else call
            }
            val updatedTeams = current.teams.map { team ->
                when {
                    team.id == teamId -> team.copy(available = false, currentCallId = callId)
                    team.currentCallId == callId -> team.copy(available = true, currentCallId = null)
                    else -> team
                }
            }
            val notif = SpeedNotification(
                id = "notif_assign_${callId}_$now",
                userId = targetCall.userId,
                callId = callId,
                title = "Аврах баг томилогдсон",
                message = "$callId дуудлагад ${targetTeam.nameMn} (${targetTeam.leaderNameMn}) хуваарилагдлаа.",
                status = CallStatus.ASSIGNED.name,
                isRead = false,
                createdAtMillis = now
            )
            val audit = SpeedAuditLog(
                id = "log_assign_${callId}_$now",
                userId = targetCall.userId,
                callId = callId,
                action = "TEAM_ASSIGNED",
                actorName = state.session.displayName,
                details = "${targetTeam.nameMn} багийг томиллоо.",
                createdAtMillis = now
            )
            current.copy(
                calls = updatedCalls,
                teams = updatedTeams,
                notifications = listOf(notif) + current.notifications,
                auditLogs = listOf(audit) + current.auditLogs,
                session = current.session.copy(selectedTeamId = teamId),
                bannerMessage = "${targetTeam.nameMn} багийг $callId дуудлагад амжилттай томиллоо."
            )
        }

        if (state.session.isGoogleAuthenticated && targetCall.userId == state.session.userId) {
            viewModelScope.launch {
                firestoreRepository.updateCallStatus(callId, CallStatus.ASSIGNED, teamId)
            }
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isRead = true) })
        }
    }

    fun clearDraftAi() {
        _uiState.update { it.copy(draftAiState = AiTriageState.Idle) }
    }

    fun analyzeDraftEmergency(category: EmergencyCategory, description: String) {
        val loc = _uiState.value.location
        viewModelScope.launch {
            _uiState.update { it.copy(draftAiState = AiTriageState.Loading) }
            val result = aiService.analyzeEmergency(
                selectedCategory = category,
                description = description,
                address = loc.addressMn,
                accuracyMeters = loc.accuracyMeters.toDouble()
            )
            _uiState.update { state ->
                state.copy(
                    draftAiState = result.fold(
                        onSuccess = { AiTriageState.Success(it) },
                        onFailure = { AiTriageState.Error(it.message ?: "AI шинжилгээ амжилтгүй боллоо.") }
                    )
                )
            }
        }
    }

    fun analyzeExistingCall(call: EmergencyCallRecord) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(dispatcherAiStates = state.dispatcherAiStates + (call.id to AiTriageState.Loading))
            }
            val result = aiService.analyzeEmergency(
                selectedCategory = call.category,
                description = call.description,
                address = call.address,
                accuracyMeters = call.locationAccuracy
            )
            _uiState.update { state ->
                val next = result.fold(
                    onSuccess = { AiTriageState.Success(it) },
                    onFailure = { AiTriageState.Error(it.message ?: "AI шинжилгээ амжилтгүй боллоо.") }
                )
                state.copy(dispatcherAiStates = state.dispatcherAiStates + (call.id to next))
            }
        }
    }

    fun getBestAvailableTeamFor(call: EmergencyCallRecord): RescueTeam? {
        val state = _uiState.value
        val sameOrgAvailable = state.teams.filter { it.organizationId == call.organizationId && it.available }
        val pool = if (sameOrgAvailable.isNotEmpty()) sameOrgAvailable else state.teams.filter { it.available }
        return pool.minByOrNull {
            LocationTracker.haversineMeters(call.latitude, call.longitude, it.latitude, it.longitude)
        }
    }

    fun applyAiPrioritySuggestion(callId: String, result: AiTriageResult) {
        _uiState.update { state ->
            state.copy(
                calls = state.calls.map { call ->
                    if (call.id == callId) {
                        call.copy(priority = result.suggestedPriority, updatedAtMillis = System.currentTimeMillis())
                    } else call
                },
                bannerMessage = "$callId яаралтай түвшнийг '${result.suggestedPriority.labelMn}' болгон шинэчиллээ."
            )
        }
    }
}
