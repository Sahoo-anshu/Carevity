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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal data class UserSession(
    val isSignedUp: Boolean = false,
    val name: String = DEFAULT_USER_NAME,
    val email: String = "",
)

private enum class LaunchStage {
    LogoSplash,
    SignUp,
    Dashboard,
}

private object AccountPreferences {
    private const val PREFS_NAME = "carevity_prefs"
    private const val KEY_IS_SIGNED_UP = "is_signed_up"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"

    fun load(context: Context): UserSession {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedName = prefs.getString(KEY_USER_NAME, DEFAULT_USER_NAME).orEmpty().ifBlank { DEFAULT_USER_NAME }
        return UserSession(
            isSignedUp = prefs.getBoolean(KEY_IS_SIGNED_UP, false),
            name = storedName,
            email = prefs.getString(KEY_USER_EMAIL, "").orEmpty(),
        )
    }

    fun saveAccount(
        context: Context,
        name: String,
        email: String,
    ): UserSession {
        val cleanName = name.trim().ifBlank { DEFAULT_USER_NAME }
        val cleanEmail = email.trim()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_SIGNED_UP, true)
            .putString(KEY_USER_NAME, cleanName)
            .putString(KEY_USER_EMAIL, cleanEmail)
            .apply()
        return UserSession(
            isSignedUp = true,
            name = cleanName,
            email = cleanEmail,
        )
    }

    fun signOut(context: Context): UserSession {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_SIGNED_UP, false)
            .apply()
        return UserSession(isSignedUp = false)
    }
}

private val ErrorRed = Color(0xFFF87171)

/**
 * Root application router: displays the CareVity app logo first, routes new users to
 * account sign-up, and routes returning users into the dashboard.
 */
@Composable
fun CareVityApp() {
    val context = LocalContext.current
    var userSession by remember { mutableStateOf(AccountPreferences.load(context)) }
    var stage by remember { mutableStateOf(LaunchStage.LogoSplash) }

    when (stage) {
        LaunchStage.LogoSplash -> LogoSplashScreen(
            isReturningUser = userSession.isSignedUp,
            onFinished = {
                stage = if (userSession.isSignedUp) {
                    LaunchStage.Dashboard
                } else {
                    LaunchStage.SignUp
                }
            },
        )
        LaunchStage.SignUp -> SignUpScreen(
            initialName = if (userSession.email.isNotBlank()) userSession.name else "",
            initialEmail = userSession.email,
            onAuthenticated = { name, email ->
                userSession = AccountPreferences.saveAccount(context, name, email)
                stage = LaunchStage.Dashboard
            },
            onContinueAsGuest = {
                userSession = UserSession(isSignedUp = false, name = DEFAULT_USER_NAME)
                stage = LaunchStage.Dashboard
            },
        )
        LaunchStage.Dashboard -> CareVityDashboard(
            userName = userSession.name,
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
                    contentDescription = "CareVity app logo",
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "CareVity",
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
    onAuthenticated: (name: String, email: String) -> Unit,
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
        onAuthenticated(resolvedName, email)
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
                    contentDescription = "CareVity logo",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Column {
                    Text(
                        text = "CareVity",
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
                        placeholder = "e.g. Alex Sharma",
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
                        text = if (isSignInMode) "New to CareVity?" else "Already have an account?",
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
