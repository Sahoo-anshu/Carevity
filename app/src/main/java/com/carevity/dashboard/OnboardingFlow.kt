package com.carevity.dashboard

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhonelinkOff
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

internal data class UserSession(
    val isSignedUp: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val name: String = DEFAULT_USER_NAME,
    val email: String = "",
    val age: Int = 25,
    val heightCm: Float = 0f,
    val weightKg: Float = 0f,
    val bmi: String = DEFAULT_USER_BMI,
    val goal: String = DEFAULT_USER_GOAL,
    val isLightTheme: Boolean = false,
)

private enum class LaunchStage {
    LogoSplash,
    SignUp,
    OnboardingSetup,
    Dashboard,
}

private object AccountPreferences {
    private const val PREFS_NAME = "carevity_prefs"
    private const val KEY_IS_SIGNED_UP = "is_signed_up"
    private const val KEY_HAS_ONBOARDED = "has_completed_onboarding"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_AGE = "user_age"
    private const val KEY_USER_HEIGHT_CM = "user_height_cm"
    private const val KEY_USER_WEIGHT_KG = "user_weight_kg"
    private const val KEY_USER_BMI = "user_bmi"
    private const val KEY_USER_GOAL = "user_goal"
    private const val KEY_LIGHT_THEME = "light_theme_enabled"

    fun load(context: Context): UserSession {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedName = prefs.getString(KEY_USER_NAME, DEFAULT_USER_NAME).orEmpty().ifBlank { DEFAULT_USER_NAME }
        val storedGoal = prefs.getString(KEY_USER_GOAL, DEFAULT_USER_GOAL).orEmpty().ifBlank { DEFAULT_USER_GOAL }
        val storedBmi = prefs.getString(KEY_USER_BMI, DEFAULT_USER_BMI).orEmpty().ifBlank { DEFAULT_USER_BMI }
        return UserSession(
            isSignedUp = prefs.getBoolean(KEY_IS_SIGNED_UP, false),
            hasCompletedOnboarding = prefs.getBoolean(KEY_HAS_ONBOARDED, false),
            name = storedName,
            email = prefs.getString(KEY_USER_EMAIL, "").orEmpty(),
            age = prefs.getInt(KEY_USER_AGE, 25),
            heightCm = prefs.getFloat(KEY_USER_HEIGHT_CM, 0f),
            weightKg = prefs.getFloat(KEY_USER_WEIGHT_KG, 0f),
            bmi = storedBmi,
            goal = storedGoal,
            isLightTheme = prefs.getBoolean(KEY_LIGHT_THEME, false),
        )
    }

    fun saveTheme(context: Context, isLightTheme: Boolean): UserSession {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_LIGHT_THEME, isLightTheme)
            .apply()
        return load(context)
    }

    fun saveAccount(
        context: Context,
        name: String,
        email: String,
        completedOnboarding: Boolean,
    ): UserSession {
        val existing = load(context)
        val cleanName = name.trim().ifBlank { DEFAULT_USER_NAME }
        val cleanEmail = email.trim()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_SIGNED_UP, true)
            .putBoolean(KEY_HAS_ONBOARDED, completedOnboarding)
            .putString(KEY_USER_NAME, cleanName)
            .putString(KEY_USER_EMAIL, cleanEmail)
            .apply()
        return existing.copy(
            isSignedUp = true,
            hasCompletedOnboarding = completedOnboarding,
            name = cleanName,
            email = cleanEmail,
        )
    }

    fun saveOnboarding(
        context: Context,
        name: String,
        age: Int,
        heightCm: Float,
        weightKg: Float,
        bmi: String,
        goal: String,
    ): UserSession {
        val existing = load(context)
        val cleanName = name.trim().ifBlank { DEFAULT_USER_NAME }
        val cleanGoal = goal.trim().ifBlank { DEFAULT_USER_GOAL }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_SIGNED_UP, true)
            .putBoolean(KEY_HAS_ONBOARDED, true)
            .putString(KEY_USER_NAME, cleanName)
            .putInt(KEY_USER_AGE, age)
            .putFloat(KEY_USER_HEIGHT_CM, heightCm)
            .putFloat(KEY_USER_WEIGHT_KG, weightKg)
            .putString(KEY_USER_BMI, bmi)
            .putString(KEY_USER_GOAL, cleanGoal)
            .apply()
        return existing.copy(
            isSignedUp = true,
            hasCompletedOnboarding = true,
            name = cleanName,
            age = age,
            heightCm = heightCm,
            weightKg = weightKg,
            bmi = bmi,
            goal = cleanGoal,
        )
    }

    fun signOut(context: Context): UserSession {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_SIGNED_UP, false)
            .putBoolean(KEY_HAS_ONBOARDED, false)
            .apply()
        return UserSession(
            isSignedUp = false,
            hasCompletedOnboarding = false,
            isLightTheme = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_LIGHT_THEME, false),
        )
    }
}

private data class WellnessGoalOption(
    val title: String,
    val icon: ImageVector,
)

private val WellnessGoals = listOf(
    WellnessGoalOption("Energy & Focus", Icons.Filled.Bolt),
    WellnessGoalOption("Better Sleep", Icons.Filled.Bedtime),
    WellnessGoalOption("Active Steps", Icons.AutoMirrored.Filled.DirectionsWalk),
    WellnessGoalOption("Screen Balance", Icons.Filled.PhonelinkOff),
)

internal var SurfaceLowField by mutableStateOf(Color(0xFF222930))
internal var ProgressTrack by mutableStateOf(Color(0xFF303A44))
private val ErrorRed = Color(0xFFF87171)

/**
 * Root application router: displays the CareVity AI app logo first, routes new users through
 * account sign-up and onboarding baseline calibration, and routes returning users to the dashboard.
 */
@Composable
fun CareVityApp() {
    val context = LocalContext.current
    var userSession by remember { mutableStateOf(AccountPreferences.load(context)) }
    var stage by remember { mutableStateOf(LaunchStage.LogoSplash) }

    androidx.compose.runtime.SideEffect {
        applyAppTheme(userSession.isLightTheme)
    }

    when (stage) {
        LaunchStage.LogoSplash -> LogoSplashScreen(
            isReturningUser = userSession.isSignedUp && userSession.hasCompletedOnboarding,
            onFinished = {
                stage = when {
                    userSession.isSignedUp && userSession.hasCompletedOnboarding -> LaunchStage.Dashboard
                    userSession.isSignedUp -> LaunchStage.OnboardingSetup
                    else -> LaunchStage.SignUp
                }
            },
        )
        LaunchStage.SignUp -> SignUpScreen(
            initialName = if (userSession.email.isNotBlank()) userSession.name else "",
            initialEmail = userSession.email,
            onSignedUp = { name, email ->
                userSession = AccountPreferences.saveAccount(
                    context = context,
                    name = name,
                    email = email,
                    completedOnboarding = false,
                )
                stage = LaunchStage.OnboardingSetup
            },
            onSignedIn = { name, email ->
                val alreadyOnboarded = userSession.hasCompletedOnboarding
                userSession = AccountPreferences.saveAccount(
                    context = context,
                    name = name,
                    email = email,
                    completedOnboarding = alreadyOnboarded,
                )
                stage = if (alreadyOnboarded) LaunchStage.Dashboard else LaunchStage.OnboardingSetup
            },
            onContinueAsGuest = {
                userSession = UserSession(isSignedUp = false, name = DEFAULT_USER_NAME)
                stage = LaunchStage.Dashboard
            },
        )
        LaunchStage.OnboardingSetup -> OnboardingSetupScreen(
            initialName = userSession.name,
            initialAge = userSession.age,
            initialHeightCm = userSession.heightCm,
            initialWeightKg = userSession.weightKg,
            initialGoal = userSession.goal,
            onComplete = { name, age, heightCm, weightKg, bmi, goal ->
                userSession = AccountPreferences.saveOnboarding(
                    context = context,
                    name = name,
                    age = age,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    bmi = bmi,
                    goal = goal,
                )
                stage = LaunchStage.Dashboard
            },
        )
        LaunchStage.Dashboard -> CareVityDashboard(
            userName = userSession.name,
            userGoal = userSession.goal,
            userBmi = userSession.bmi,
            isLightTheme = userSession.isLightTheme,
            onThemeChanged = { isLightTheme ->
                userSession = AccountPreferences.saveTheme(context, isLightTheme)
            },
            onSignOut = {
                userSession = AccountPreferences.signOut(context)
                stage = LaunchStage.SignUp
            },
        )
    }
}

@Composable
private fun LogoSplashScreen(
    isReturningUser: Boolean,
    onFinished: () -> Unit,
) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.86f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            )
        }
        delay(if (isReturningUser) 1_100L else 1_700L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF133333), Obsidian),
                    radius = 900f,
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .alpha(logoAlpha.value)
                .scale(logoScale.value)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.dp, Primary.copy(alpha = 0.45f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "CareVity AI app logo",
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "CareVity AI",
                    color = OnSurface,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                )
                Text(
                    text = "Your Digital Twin & Habit Coach",
                    color = Muted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun SignUpScreen(
    initialName: String,
    initialEmail: String,
    onSignedUp: (name: String, email: String) -> Unit,
    onSignedIn: (name: String, email: String) -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var isSignInMode by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun submitForm() {
        val validationError = validateAuthForm(
            isSignInMode = isSignInMode,
            fullName = fullName,
            email = email,
            password = password,
        )
        if (validationError != null) {
            errorMessage = validationError
            return
        }
        errorMessage = null
        val resolvedName = if (isSignInMode && fullName.isBlank()) {
            email.substringBefore('@').replaceFirstChar { it.uppercase() }.ifBlank { DEFAULT_USER_NAME }
        } else {
            fullName.trim()
        }
        if (isSignInMode) {
            onSignedIn(resolvedName, email)
        } else {
            onSignedUp(resolvedName, email)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 390.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "CareVity AI logo",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Column {
                    Text(
                        text = "CareVity AI",
                        color = OnSurface,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Zero-wearable habit & twin OS",
                        color = Muted,
                        fontSize = 12.sp,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isSignInMode) "Welcome back" else "Create your account",
                    color = OnSurface,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (isSignInMode) {
                        "Sign in to sync your Digital Twin and streak."
                    } else {
                        "Start tracking your daily pillars and build your Digital Twin."
                    },
                    color = Muted,
                    fontSize = 14.sp,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface, RoundedCornerShape(16.dp))
                    .border(1.dp, Border, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AnimatedVisibility(
                    visible = !isSignInMode,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    AuthInputField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            errorMessage = null
                        },
                        label = "Full Name",
                        placeholder = "e.g. Aarav Mehta",
                        leadingIcon = Icons.Filled.Person,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                    )
                }

                AuthInputField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    label = "Email Address",
                    placeholder = "alex@example.com",
                    leadingIcon = Icons.Filled.Email,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )

                AuthInputField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = "Password",
                    placeholder = "At least 6 characters",
                    leadingIcon = Icons.Filled.Lock,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingContent = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = Muted,
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            submitForm()
                        },
                    ),
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = ErrorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = ::submitForm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = OnPrimary,
                    ),
                ) {
                    Text(
                        text = if (isSignInMode) "Sign In" else "Create Account",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = if (isSignInMode) "New to CareVity AI?" else "Already have an account?",
                        color = Muted,
                        fontSize = 13.sp,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSignInMode) "Sign Up" else "Sign In",
                        color = Primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                isSignInMode = !isSignInMode
                                errorMessage = null
                            }
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                    )
                }

                TextButton(onClick = onContinueAsGuest) {
                    Text(
                        text = "Continue as Guest",
                        color = Muted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingSetupScreen(
    initialName: String,
    initialAge: Int,
    initialHeightCm: Float,
    initialWeightKg: Float,
    initialGoal: String,
    onComplete: (
        name: String,
        age: Int,
        heightCm: Float,
        weightKg: Float,
        bmi: String,
        goal: String,
    ) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var name by remember { mutableStateOf(initialName.ifBlank { "Aarav Mehta" }) }
    var ageText by remember { mutableStateOf(initialAge.toString()) }
    var heightText by remember { mutableStateOf(if (initialHeightCm > 0f) formatCleanNumber(initialHeightCm) else "") }
    var weightText by remember { mutableStateOf(if (initialWeightKg > 0f) formatCleanNumber(initialWeightKg) else "") }
    var selectedGoal by remember {
        mutableStateOf(
            WellnessGoals.firstOrNull { it.title == initialGoal }?.title ?: WellnessGoals.first().title,
        )
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val parsedHeight = heightText.toFloatOrNull()
    val parsedWeight = weightText.toFloatOrNull()
    val bmiInfo = computeBmiReadout(parsedHeight, parsedWeight)

    fun submitOnboarding() {
        val cleanName = name.trim()
        val parsedAge = ageText.toIntOrNull()
        val validationError = when {
            cleanName.length < 2 -> "Please enter your name."
            parsedAge == null || parsedAge !in 10..120 -> "Enter a valid age (10–120)."
            parsedHeight == null || parsedHeight !in 80f..250f -> "Enter height in cm (80–250)."
            parsedWeight == null || parsedWeight !in 20f..300f -> "Enter weight in kg (20–300)."
            else -> null
        }
        if (validationError != null) {
            errorMessage = validationError
            return
        }
        errorMessage = null
        focusManager.clearFocus()
        onComplete(
            cleanName,
            parsedAge!!,
            parsedHeight!!,
            parsedWeight!!,
            bmiInfo.first,
            selectedGoal,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Brand & Step Progress
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Primary, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HealthAndSafety,
                                contentDescription = null,
                                tint = OnPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = "CareVity AI",
                            color = OnSurface,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(SurfaceLowField, RoundedCornerShape(999.dp))
                            .border(1.dp, Border, RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "Step 2 of 2",
                            color = Muted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(ProgressTrack),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Secondary, RoundedCornerShape(999.dp)),
                    )
                }

                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Calibrate your 3D Digital Twin",
                        color = OnSurface,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 30.sp,
                    )
                    Text(
                        text = "No smartwatch needed. Your phone sensors track movement, sleep windows, and screen balance automatically.",
                        color = Muted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                }
            }

            // Baseline Form Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface, RoundedCornerShape(12.dp))
                    .border(1.dp, Border, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BaselineField(
                        modifier = Modifier.weight(2f),
                        label = "Your Name",
                        value = name,
                        onValueChange = {
                            name = it
                            errorMessage = null
                        },
                        isNumeric = false,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                    )
                    BaselineField(
                        modifier = Modifier.weight(1f),
                        label = "Age",
                        value = ageText,
                        onValueChange = { input ->
                            ageText = filterDigits(input, maxLen = 3)
                            errorMessage = null
                        },
                        isNumeric = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next,
                        ),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BaselineField(
                        modifier = Modifier.weight(1f),
                        label = "Height (cm)",
                        value = heightText,
                        onValueChange = { input ->
                            heightText = filterDecimal(input)
                            errorMessage = null
                        },
                        isNumeric = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next,
                        ),
                    )
                    BaselineField(
                        modifier = Modifier.weight(1f),
                        label = "Weight (kg)",
                        value = weightText,
                        onValueChange = { input ->
                            weightText = filterDecimal(input)
                            errorMessage = null
                        },
                        isNumeric = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() },
                        ),
                    )
                }

                // Live Auto-Calculated BMI Readout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceLowField, RoundedCornerShape(8.dp))
                        .border(1.dp, Border, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(PrimaryContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonitorHeart,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "Baseline BMI",
                                color = OnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = bmiInfo.second,
                                color = Secondary,
                                fontSize = 12.sp,
                            )
                        }
                    }

                    Text(
                        text = bmiInfo.first,
                        color = Primary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = ErrorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            // Primary Wellness Goal
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Primary Wellness Goal",
                    color = OnSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                WellnessGoals.chunked(2).forEach { rowGoals ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowGoals.forEach { goal ->
                            val selected = goal.title == selectedGoal
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (selected) Primary else Surface,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) Primary else Border,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable { selectedGoal = goal.title }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = goal.icon,
                                    contentDescription = null,
                                    tint = if (selected) OnPrimary else Primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = goal.title,
                                    color = if (selected) OnPrimary else OnSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Phone Sensor Notice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceLowField, RoundedCornerShape(8.dp))
                    .border(1.dp, Border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Sensors,
                    contentDescription = null,
                    tint = Secondary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Uses built-in accelerometer & screen-time APIs only.",
                    color = Muted,
                    fontSize = 12.sp,
                )
            }

            Spacer(modifier = Modifier.weight(1f, fill = false))

            // Primary CTA
            Button(
                onClick = ::submitOnboarding,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = OnPrimary,
                ),
            ) {
                Text(
                    text = "Initialize My 3D Twin",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun BaselineField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isNumeric: Boolean,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            color = Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = TextStyle(
                color = OnSurface,
                fontFamily = if (isNumeric) FontFamily.Monospace else FontFamily.SansSerif,
                fontSize = 14.sp,
                fontWeight = if (isNumeric) FontWeight.SemiBold else FontWeight.Normal,
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = OnSurface,
                unfocusedTextColor = OnSurface,
                focusedContainerColor = SurfaceLowField,
                unfocusedContainerColor = SurfaceLowField,
                focusedBorderColor = Primary,
                unfocusedBorderColor = Border,
                cursorColor = Primary,
            ),
        )
    }
}

@Composable
private fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingContent: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(text = label, fontSize = 12.sp) },
        placeholder = { Text(text = placeholder, color = Muted.copy(alpha = 0.6f), fontSize = 14.sp) },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(18.dp),
            )
        },
        trailingIcon = trailingContent,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = OnSurface,
            unfocusedTextColor = OnSurface,
            focusedContainerColor = Obsidian,
            unfocusedContainerColor = Obsidian,
            focusedBorderColor = Primary,
            unfocusedBorderColor = Border,
            focusedLabelColor = Primary,
            unfocusedLabelColor = Muted,
            cursorColor = Primary,
        ),
    )
}

private fun computeBmiReadout(heightCm: Float?, weightKg: Float?): Pair<String, String> {
    if (heightCm == null || weightKg == null || heightCm <= 0f || weightKg <= 0f) {
        return "--" to "Enter height & weight"
    }
    val heightM = heightCm / 100f
    val bmi = weightKg / (heightM * heightM)
    val formatted = String.format(Locale.ROOT, "%.1f", bmi)
    val status = when {
        bmi < 18.5f -> "Underweight · Fuel up"
        bmi < 25f -> "Healthy range · Ready"
        else -> "Active focus · Ready"
    }
    return formatted to status
}

private fun filterDigits(input: String, maxLen: Int): String =
    input.filter { it.isDigit() }.take(maxLen)

private fun filterDecimal(input: String): String {
    var seenDot = false
    val filtered = buildString {
        for (ch in input) {
            if (ch.isDigit()) {
                append(ch)
            } else if (ch == '.' && !seenDot) {
                seenDot = true
                append(ch)
            }
        }
    }
    return filtered.take(6)
}

private fun formatCleanNumber(value: Float): String {
    val asInt = value.toInt()
    return if (value == asInt.toFloat()) asInt.toString() else String.format(Locale.ROOT, "%.1f", value)
}

private fun validateAuthForm(
    isSignInMode: Boolean,
    fullName: String,
    email: String,
    password: String,
): String? {
    if (!isSignInMode && fullName.trim().length < 2) {
        return "Please enter your full name."
    }
    val trimmedEmail = email.trim()
    if (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
        return "Please enter a valid email address."
    }
    if (password.length < 6) {
        return "Password must be at least 6 characters."
    }
    return null
}
