package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.CatalogDataSource
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassIconOrb
import com.example.ui.theme.LiquidGlassThemeToggleButton
import com.example.ui.theme.liquidBouncyClick
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.liquidGlassTextFieldColors

@Composable
fun AuthScreen(
    isDarkMode: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onToggleDarkMode: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (fullName: String, phone: String, email: String, password: String, wilayaCode: String, address: String) -> Unit,
    onDemoLogin: () -> Unit,
    onClearError: () -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var selectedWilayaCode by remember { mutableStateOf("16") }
    var showWilayaSheet by remember { mutableStateOf(false) }

    val selectedWilaya = remember(selectedWilayaCode) {
        CatalogDataSource.findWilayaByCode(selectedWilayaCode)
    }

    if (showWilayaSheet) {
        WilayaPickerSheet(
            selectedWilayaCode = selectedWilayaCode,
            onWilayaSelected = { selectedWilayaCode = it.code },
            onDismiss = { showWilayaSheet = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Atmospheric Algerian Olive Grove Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_grove_1796257938823),
                    contentDescription = "بساتين الزيتون الجزائرية",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.42f),
                                    Color(0xFF1E2B0B).copy(alpha = 0.68f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Dark mode button
                LiquidGlassThemeToggleButton(
                    isDarkMode = isDarkMode,
                    onToggle = onToggleDarkMode,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp)
                        .testTag("auth_dark_mode_toggle")
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f),
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(
                            text = "توصيل لـ 69 ولاية • زيت زيتون جزائري أصيل",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "زيتون بلادي",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White
                    )
                    Text(
                        text = "من معاصر القبائل وبجاية والواحات مباشرة إلى باب منزلك",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val segmentedColors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    inactiveContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.56f),
                    inactiveContentColor = MaterialTheme.colorScheme.onSurface,
                    inactiveBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !isRegisterMode,
                        onClick = {
                            isRegisterMode = false
                            onClearError()
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        colors = segmentedColors,
                        modifier = Modifier.testTag("tab_login")
                    ) {
                        Text("تسجيل الدخول")
                    }
                    SegmentedButton(
                        selected = isRegisterMode,
                        onClick = {
                            isRegisterMode = true
                            onClearError()
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        colors = segmentedColors,
                        modifier = Modifier.testTag("tab_register")
                    ) {
                        Text("إنشاء حساب جديد")
                    }
                }

                Spacer(Modifier.height(16.dp))

                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ),
                    shape = RoundedCornerShape(26.dp),
                    elevated = true
                ) {
                    val glassFieldColors = liquidGlassTextFieldColors()
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnimatedContent(
                            targetState = isRegisterMode,
                            transitionSpec = {
                                fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                            },
                            label = "authModeFields"
                        ) { registerMode ->
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (registerMode) {
                                    OutlinedTextField(
                                        value = fullName,
                                        onValueChange = { fullName = it; onClearError() },
                                        label = { Text("الاسم الكامل") },
                                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_name_input"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = glassFieldColors
                                    )
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { phone = it; onClearError() },
                                        label = { Text("رقم الهاتف (مثال: 0550123456)") },
                                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_phone_input"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = glassFieldColors
                                    )
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = { email = it; onClearError() },
                                        label = { Text("البريد الإلكتروني") },
                                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_email_input"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = glassFieldColors
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .liquidBouncyClick { showWilayaSheet = true }
                                            .liquidGlass(shape = RoundedCornerShape(14.dp))
                                            .padding(14.dp)
                                            .testTag("register_wilaya_picker"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        LiquidGlassIconOrb(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            size = 38.dp,
                                            iconSize = 18.dp
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "الولاية (${selectedWilaya.code} - ${selectedWilaya.nameAr})",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = "التوصيل: ${selectedWilaya.estimatedDays} • اضغط لتغيير الولاية",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = address,
                                        onValueChange = { address = it },
                                        label = { Text("العنوان التفصيلي (اختياري)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = glassFieldColors
                                    )
                                } else {
                                    OutlinedTextField(
                                        value = identifier,
                                        onValueChange = { identifier = it; onClearError() },
                                        label = { Text("البريد الإلكتروني أو رقم الهاتف") },
                                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_identifier_input"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = glassFieldColors
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; onClearError() },
                            label = { Text("كلمة المرور") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showPassword) "إخفاء كلمة المرور" else "إظهار كلمة المرور"
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = glassFieldColors
                        )

                        AnimatedVisibility(visible = errorMessage != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (isRegisterMode) {
                                    onRegister(fullName, phone, email, password, selectedWilayaCode, address)
                                } else {
                                    onLogin(identifier, password)
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("auth_submit_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text(
                                    text = if (isRegisterMode) "إنشاء الحساب والدخول للمتجر" else "تسجيل الدخول",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f))
                            Text(
                                text = "أو",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f))
                        }

                        FilledTonalButton(
                            onClick = onDemoLogin,
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("demo_login_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "دخول سريع بحساب زبون جاهز",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                LiquidGlassCard(
                    shape = RoundedCornerShape(18.dp),
                    accentTint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassIconOrb(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            size = 38.dp,
                            iconSize = 18.dp
                        )
                        Text(
                            text = "دفع إلكتروني آمن عبر البطاقة الذهبية، CIB، بريدي موب، أو عند الاستلام مع تتبع مباشر للشحنات.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
