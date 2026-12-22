package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppMode
import com.example.data.CallStatus
import com.example.data.SpeedFirestoreRepository
import com.example.data.configureAppCheck
import com.example.ui.components.SpeedLogoMark
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CitizenCallsScreen
import com.example.ui.screens.CitizenHomeScreen
import com.example.ui.screens.OrganizationDashboardScreen
import com.example.ui.screens.RescueTeamScreen
import com.example.ui.screens.SosWizardScreen
import com.example.ui.theme.SpeedBrandOrange
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSurfaceGray
import com.example.ui.theme.SpeedTheme
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.SpeedAiAssistantViewModel
import com.example.viewmodel.SpeedViewModel
import com.example.viewmodel.signOutFromGoogle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Required: configure Firebase App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            SpeedTheme {
                SpeedAppRoot()
            }
        }
    }
}

@Composable
private fun SpeedAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val speedViewModel: SpeedViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                SpeedViewModel(
                    firestoreRepository = SpeedFirestoreRepository(context.applicationContext)
                )
            }
        }
    )
    val aiAssistantViewModel: SpeedAiAssistantViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                SpeedAiAssistantViewModel()
            }
        }
    )
    val state by speedViewModel.uiState.collectAsStateWithLifecycle()
    val aiAssistantState by aiAssistantViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSosWizard by remember { mutableStateOf(false) }
    var citizenTab by remember { mutableIntStateOf(0) }

    BackHandler(enabled = state.session.isAuthenticated && !showSosWizard && state.session.appMode == AppMode.CITIZEN && citizenTab != 0) {
        citizenTab = 0
    }

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            speedViewModel.clearBanner()
        }
    }

    if (!state.session.isAuthenticated) {
        AuthScreen(
            onGoogleSuccess = { uid, name, phone ->
                speedViewModel.onGoogleSignInCompleted(uid, name, phone)
            },
            onDemoPhoneSuccess = { phoneDigits, fullName ->
                speedViewModel.signInWithDemoPhone(phoneDigits, fullName, AppMode.CITIZEN)
            },
            onQuickEnterRole = { mode ->
                speedViewModel.quickEnterRole(mode)
            }
        )
        return
    }

    if (showSosWizard) {
        SosWizardScreen(
            phoneNumber = state.session.phoneNumber,
            location = state.location,
            aiState = state.draftAiState,
            checkDuplicate = { category -> speedViewModel.hasPotentialDuplicateCall(category) },
            onAnalyzeDraft = { category, desc -> speedViewModel.analyzeDraftEmergency(category, desc) },
            onClearDraftAi = { speedViewModel.clearDraftAi() },
            onSubmitSos = { category, desc, photoUri, priority ->
                speedViewModel.createSosCall(category, desc, photoUri, priority)
            },
            onClose = { showSosWizard = false },
            onTrackCall = {
                showSosWizard = false
                speedViewModel.switchAppMode(AppMode.CITIZEN)
                citizenTab = 1
            },
            onOpenOrgDashboard = { orgId ->
                showSosWizard = false
                speedViewModel.selectOrganization(orgId)
                speedViewModel.switchAppMode(AppMode.ORGANIZATION)
            }
        )
        return
    }

    val myCalls = remember(state.calls, state.session.userId) {
        val mine = state.calls.filter { it.userId == state.session.userId }
        if (mine.isNotEmpty()) mine else state.calls.take(6)
    }
    val unreadCount = remember(state.notifications) {
        state.notifications.count { !it.isRead }
    }

    Scaffold(
        containerColor = SpeedSurfaceGray,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = SpeedWhite,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 8.dp, bottom = 8.dp, start = 14.dp, end = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SpeedLogoMark(size = 34.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "SPEED",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SpeedNavy,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (state.session.isGoogleAuthenticated) "Cloud + Demo" else "Demo горим",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SpeedBrandOrange
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                if (state.session.isGoogleAuthenticated) {
                                    signOutFromGoogle(credentialManager, scope) {
                                        speedViewModel.signOutLocal()
                                    }
                                } else {
                                    speedViewModel.signOutLocal()
                                }
                            },
                            modifier = Modifier.testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Гарах",
                                tint = TextSecondary
                            )
                        }
                    }

                    // Role workspace switcher — connects all 3 real-time SPEED subsystems
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, end = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppMode.entries.forEach { mode ->
                            val selected = state.session.appMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { speedViewModel.switchAppMode(mode) },
                                label = {
                                    Text(
                                        text = mode.labelMn,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when (mode) {
                                            AppMode.CITIZEN -> Icons.Filled.Emergency
                                            AppMode.ORGANIZATION -> Icons.Filled.Dashboard
                                            AppMode.RESCUE_TEAM -> Icons.Filled.Groups
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (mode == AppMode.CITIZEN) SpeedSosRed else SpeedNavy,
                                    selectedLabelColor = SpeedWhite,
                                    selectedLeadingIconColor = SpeedWhite
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_chip_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (state.session.appMode == AppMode.CITIZEN) {
                NavigationBar(
                    containerColor = SpeedWhite,
                    tonalElevation = 4.dp
                ) {
                    NavigationBarItem(
                        selected = citizenTab == 0,
                        onClick = { citizenTab = 0 },
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Нүүр") },
                        label = { Text("Нүүр") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SpeedNavy,
                            selectedTextColor = SpeedNavy
                        )
                    )
                    NavigationBarItem(
                        selected = citizenTab == 1,
                        onClick = { citizenTab = 1 },
                        icon = { Icon(Icons.Filled.History, contentDescription = "Дуудлага") },
                        label = {
                            Text(if (unreadCount > 0) "Дуудлага ($unreadCount)" else "Дуудлага")
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SpeedNavy,
                            selectedTextColor = SpeedNavy
                        )
                    )
                    NavigationBarItem(
                        selected = citizenTab == 2,
                        onClick = { citizenTab = 2 },
                        icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = "AI Туслах") },
                        label = { Text("AI Туслах") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SpeedNavy,
                            selectedTextColor = SpeedNavy
                        ),
                        modifier = Modifier.testTag("nav_ai_assistant_tab")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.session.appMode) {
                AppMode.CITIZEN -> {
                    when (citizenTab) {
                        0 -> {
                            CitizenHomeScreen(
                                userName = state.session.displayName,
                                phoneNumber = state.session.phoneNumber,
                                location = state.location,
                                myCalls = myCalls,
                                unreadNotifications = unreadCount,
                                onSosClick = { showSosWizard = true },
                                onOpenMyCalls = { citizenTab = 1 },
                                onOpenAiAssistant = { citizenTab = 2 },
                                onRequestGps = { speedViewModel.fetchGpsLocation(context) },
                                onConfirmLocation = { speedViewModel.confirmLocation() },
                                onApplyPreset = { preset -> speedViewModel.applyManualLocationPreset(preset) },
                                onUpdateManualAddress = { addr -> speedViewModel.updateManualAddress(addr) }
                            )
                        }
                        1 -> {
                            CitizenCallsScreen(
                                calls = myCalls,
                                teams = state.teams,
                                notifications = state.notifications,
                                onMarkAllRead = { speedViewModel.markAllNotificationsRead() }
                            )
                        }
                        else -> {
                            AiAssistantScreen(
                                uiState = aiAssistantState,
                                location = state.location,
                                onGrantAudioConsent = { aiAssistantViewModel.grantAudioConsent() },
                                onGrantMediaConsent = { aiAssistantViewModel.grantMediaConsent() },
                                onSetRetentionPolicy = { policy -> aiAssistantViewModel.setRetentionPolicy(policy) },
                                onStartRecording = { aiAssistantViewModel.startVoiceRecording(context) },
                                onStopRecording = { aiAssistantViewModel.stopVoiceRecording() },
                                onCancelRecording = { aiAssistantViewModel.cancelVoiceRecording() },
                                onAttachImageUri = { uri -> aiAssistantViewModel.attachImageUri(context, uri) },
                                onAttachCameraBitmap = { bmp -> aiAssistantViewModel.attachCameraBitmap(bmp) },
                                onAttachVideoUri = { uri -> aiAssistantViewModel.attachVideoUri(context, uri) },
                                onClearPendingAudio = { aiAssistantViewModel.clearPendingAudio() },
                                onClearPendingImage = { aiAssistantViewModel.clearPendingImage() },
                                onClearPendingVideo = { aiAssistantViewModel.clearPendingVideo() },
                                onSendMessage = { text -> aiAssistantViewModel.sendMessage(text, state.location.addressMn) },
                                onDeleteMessage = { id -> aiAssistantViewModel.deleteMessage(id) },
                                onClearAllHistory = { aiAssistantViewModel.clearAllHistoryAndRevokeCache() },
                                onClearError = { aiAssistantViewModel.clearStatusError() },
                                onTriggerSosHandoff = { category, summary ->
                                    speedViewModel.createSosCall(
                                        category = category,
                                        description = summary,
                                        photoUri = null,
                                        priorityOverride = null
                                    )
                                    speedViewModel.selectOrganization(category.orgId)
                                    citizenTab = 1
                                },
                                buildHandoffSummary = { aiAssistantViewModel.buildLatestHandoffSummary() }
                            )
                        }
                    }
                }

                AppMode.ORGANIZATION -> {
                    OrganizationDashboardScreen(
                        organizations = state.organizations,
                        selectedOrgId = state.session.selectedOrgId,
                        calls = state.calls,
                        teams = state.teams,
                        aiStates = state.dispatcherAiStates,
                        onSelectOrg = { orgId -> speedViewModel.selectOrganization(orgId) },
                        onUpdateStatus = { callId, newStatus ->
                            speedViewModel.updateCallStatus(callId, newStatus)
                        },
                        onAssignTeam = { callId, teamId ->
                            speedViewModel.assignTeamToCall(callId, teamId)
                        },
                        onAnalyzeCall = { call -> speedViewModel.analyzeExistingCall(call) },
                        onApplyAiPriority = { callId, result ->
                            speedViewModel.applyAiPrioritySuggestion(callId, result)
                        },
                        onJumpToTeamWorkspace = { teamId ->
                            speedViewModel.selectRescueTeam(teamId)
                            speedViewModel.switchAppMode(AppMode.RESCUE_TEAM)
                        }
                    )
                }

                AppMode.RESCUE_TEAM -> {
                    RescueTeamScreen(
                        teams = state.teams,
                        selectedTeamId = state.session.selectedTeamId,
                        calls = state.calls,
                        onSelectTeam = { teamId -> speedViewModel.selectRescueTeam(teamId) },
                        onUpdateCallStatus = { callId, status, actor, report ->
                            speedViewModel.updateCallStatus(callId, status, actor, report)
                        },
                        onContactOperator = { callId ->
                            speedViewModel.updateCallStatus(
                                callId,
                                CallStatus.ON_SCENE,
                                state.session.displayName,
                                null
                            )
                        }
                    )
                }
            }
        }
    }
}
