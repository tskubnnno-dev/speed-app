package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.AppMode
import com.example.ui.components.SpeedDemoDisclaimerBanner
import com.example.ui.components.SpeedLogoMark
import com.example.ui.theme.SpeedBorder
import com.example.ui.theme.SpeedBrandOrange
import com.example.ui.theme.SpeedBrandOrangeContainer
import com.example.ui.theme.SpeedDivider
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedNavyLight
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSosRedContainer
import com.example.ui.theme.SpeedSuccessGreen
import com.example.ui.theme.SpeedSurfaceGray
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.attemptAutoSignIn
import com.example.viewmodel.onGoogleSignInClicked
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun AuthScreen(
    onGoogleSuccess: (uid: String, name: String, phone: String) -> Unit,
    onDemoPhoneSuccess: (phoneDigits: String, fullName: String) -> Unit,
    onQuickEnterRole: (AppMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var phoneDigits by remember { mutableStateOf("99110001") }
    var fullName by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isGoogleLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                val user = Firebase.auth.currentUser
                if (user != null) {
                    onGoogleSuccess(
                        user.uid,
                        user.displayName ?: "SPEED Хэрэглэгч",
                        user.phoneNumber ?: "+97699110001"
                    )
                }
            },
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpeedSurfaceGray)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Deep navy enterprise hero header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SpeedNavy, SpeedNavyLight)
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 520.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = SpeedWhite.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, SpeedWhite.copy(alpha = 0.16f))
                    ) {
                        SpeedLogoMark(
                            size = 64.dp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "SPEED",
                        style = MaterialTheme.typography.displayMedium,
                        color = SpeedWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Нэгдсэн шуурхай тусламж, SOS дуудлагын ухаалаг платформ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpeedWhite.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SpeedDemoDisclaimerBanner()

                // Phone OTP Login Card (+976 Mongolia)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SpeedWhite,
                    border = BorderStroke(1.dp, SpeedBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Утасны дугаараар нэвтрэх",
                                style = MaterialTheme.typography.titleLarge,
                                color = SpeedNavy
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SpeedBrandOrangeContainer
                            ) {
                                Text(
                                    text = "DEMO OTP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SpeedBrandOrange,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Бодит SMS OTP нь Firebase Phone Auth тохиргоо шаарддаг. Туршилтад доорх demo кодыг (123456) ашиглана уу.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = phoneDigits,
                            onValueChange = { value ->
                                phoneDigits = value.filter { it.isDigit() }.take(8)
                                errorMessage = null
                            },
                            label = { Text("Утасны дугаар") },
                            prefix = {
                                Text(
                                    text = "+976 ",
                                    fontWeight = FontWeight.Bold,
                                    color = SpeedNavy
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.Phone, contentDescription = null, tint = SpeedNavy)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SpeedNavy,
                                unfocusedBorderColor = SpeedBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_number_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Овог, нэр (Шинэ бүртгэл)") },
                            placeholder = { Text("Жишээ: Б. Бат-Эрдэнэ") },
                            leadingIcon = {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = SpeedNavy)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SpeedNavy,
                                unfocusedBorderColor = SpeedBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_name_input")
                        )

                        AnimatedVisibility(visible = otpSent) {
                            Column {
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = otpCode,
                                    onValueChange = { otpCode = it.filter { c -> c.isDigit() }.take(6) },
                                    label = { Text("SMS OTP код (Demo: 123456)") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = SpeedSuccessGreen)
                                    },
                                    trailingIcon = {
                                        TextButton(onClick = { otpCode = "123456" }) {
                                            Text("Бөглөх")
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("otp_code_input")
                                )
                            }
                        }

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SpeedSosRedContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SpeedSosRed,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (!otpSent) {
                            Button(
                                onClick = {
                                    if (phoneDigits.length != 8) {
                                        errorMessage = "8 оронтой утасны дугаар оруулна уу."
                                    } else {
                                        errorMessage = null
                                        otpSent = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("send_otp_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SpeedNavy)
                            ) {
                                Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("SMS OTP код илгээх")
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (otpCode == "123456") {
                                        errorMessage = null
                                        onDemoPhoneSuccess(phoneDigits, fullName)
                                    } else {
                                        errorMessage = "OTP код буруу байна. Demo код: 123456"
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("verify_otp_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SpeedSuccessGreen)
                            ) {
                                Text("Баталгаажуулж нэвтрэх")
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = SpeedDivider)
                            Text(
                                text = "  эсвэл  ",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = SpeedDivider)
                        }
                        Spacer(modifier = Modifier.height(14.dp))

                        // Real Firebase Google Sign-In via Jetpack Credential Manager
                        OutlinedButton(
                            onClick = {
                                isGoogleLoading = true
                                errorMessage = null
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isGoogleLoading = false
                                        val user = Firebase.auth.currentUser
                                        if (user != null) {
                                            onGoogleSuccess(
                                                user.uid,
                                                user.displayName ?: "SPEED Хэрэглэгч",
                                                user.phoneNumber ?: "+976$phoneDigits"
                                            )
                                        }
                                    },
                                    onAuthError = { msg ->
                                        isGoogleLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isGoogleLoading = false
                                    }
                                )
                            },
                            enabled = !isGoogleLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("google_sign_in_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SpeedBorder)
                        ) {
                            if (isGoogleLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = SpeedNavy,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = null,
                                    tint = SpeedMedicalBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Google бүртгэлээр нэвтрэх (Cloud Sync)",
                                    color = SpeedNavy
                                )
                            }
                        }
                    }
                }

                // Quick demo access to all 3 SPEED subsystems
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SpeedWhite,
                    border = BorderStroke(1.dp, SpeedBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Demo системийн хурдан хандалт",
                            style = MaterialTheme.typography.titleMedium,
                            color = SpeedNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Гурван тусдаа хэсгийг бодит цагийн уялдаатайгаар шууд туршиж үзэх:",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        RoleQuickCard(
                            title = "Иргэний гар утасны апп",
                            subtitle = "Байршил баталгаажуулах, SOS дуудлага илгээх, хянах",
                            icon = Icons.Filled.Emergency,
                            accent = SpeedSosRed,
                            tag = "demo_citizen_button",
                            onClick = { onQuickEnterRole(AppMode.CITIZEN) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        RoleQuickCard(
                            title = "Байгууллагын хяналтын систем",
                            subtitle = "Эмнэлэг, Цагдаа, Гал, Аврах dashboard, AI зөвлөмж",
                            icon = Icons.Filled.Dashboard,
                            accent = SpeedMedicalBlue,
                            tag = "demo_org_button",
                            onClick = { onQuickEnterRole(AppMode.ORGANIZATION) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        RoleQuickCard(
                            title = "Аврах багийн ажлын систем",
                            subtitle = "Томилогдсон дуудлага, чиглэл, төлөв шинэчлэх, тайлан",
                            icon = Icons.Filled.Groups,
                            accent = SpeedSuccessGreen,
                            tag = "demo_team_button",
                            onClick = { onQuickEnterRole(AppMode.RESCUE_TEAM) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun RoleQuickCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = SpeedNavy)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
