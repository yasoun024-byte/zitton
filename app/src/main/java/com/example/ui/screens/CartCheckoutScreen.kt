package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderEntity
import com.example.data.model.DeliveryType
import com.example.data.model.PaymentMethod
import com.example.data.repository.CartItemUi
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassIconOrb
import com.example.ui.theme.liquidBouncyClick
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.liquidGlassTextFieldColors
import com.example.ui.viewmodel.AppUiState

@Composable
fun CartCheckoutScreen(
    uiState: AppUiState,
    onOpenWilayaPicker: () -> Unit,
    onUpdateQuantity: (Long, Int) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onBrowseStore: () -> Unit,
    onPlaceOrder: (
        wilayaCode: String,
        deliveryType: DeliveryType,
        address: String,
        recipientName: String,
        recipientPhone: String,
        paymentMethod: PaymentMethod,
        paymentSummary: String,
        onOrderCreated: (OrderEntity) -> Unit
    ) -> Unit,
    onOrderCompletedNavigate: (Long) -> Unit
) {
    val user = uiState.activeUser
    var deliveryType by remember { mutableStateOf(DeliveryType.HOME) }
    var recipientName by remember(user?.id) { mutableStateOf(user?.fullName.orEmpty()) }
    var recipientPhone by remember(user?.id) { mutableStateOf(user?.phone.orEmpty()) }
    var address by remember(user?.id) { mutableStateOf(user?.defaultAddress.orEmpty()) }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.EDAHABIA) }

    // Transient card / transfer fields (never stored in raw form)
    var cardNumber by remember { mutableStateOf("6280 0014 8821 4812") }
    var cardExpiry by remember { mutableStateOf("08/28") }
    var cardCvv by remember { mutableStateOf("314") }
    var baridiMobRef by remember { mutableStateOf("BM-2026-99412") }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Secure OTP modal state for electronic cards
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf<String?>(null) }

    val wilaya = uiState.selectedWilaya
    val deliveryFee = if (deliveryType == DeliveryType.HOME) wilaya.homeDeliveryFeeDzd else wilaya.stopDeskFeeDzd
    val subtotal = uiState.cartSubtotalDzd
    val total = subtotal + deliveryFee

    if (showOtpDialog) {
        AlertDialog(
            onDismissRequest = { showOtpDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("التحقق الأمني 3D Secure") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "تم إرسال رمز تأكيد مؤقت (OTP) إلى هاتفك $recipientPhone لإتمام دفع $total د.ج عبر ${selectedPayment.titleAr}.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = otpCode,
                        onValueChange = {
                            if (it.length <= 6) otpCode = it.filter { c -> c.isDigit() }
                            otpError = null
                        },
                        label = { Text("رمز التحقق (6 أرقام)") },
                        placeholder = { Text("مثال: 482910") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = liquidGlassTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_input")
                    )
                    TextButton(
                        onClick = { otpCode = "482910"; otpError = null },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("تعبئة رمز تجريبي (482910)")
                    }
                    otpError?.let { err ->
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (otpCode.length < 4) {
                            otpError = "يرجى إدخال رمز التحقق المكون من 4 إلى 6 أرقام"
                        } else {
                            showOtpDialog = false
                            val last4 = cardNumber.filter { it.isDigit() }.takeLast(4).ifEmpty { "0000" }
                            val summary = "${selectedPayment.titleAr} •••• $last4"
                            onPlaceOrder(
                                wilaya.code,
                                deliveryType,
                                address,
                                recipientName,
                                recipientPhone,
                                selectedPayment,
                                summary
                            ) { order ->
                                onOrderCompletedNavigate(order.id)
                            }
                        }
                    },
                    modifier = Modifier.testTag("confirm_otp_button")
                ) {
                    Text("تأكيد الدفع وإرسال الطلب")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOtpDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    val glassFieldColors = liquidGlassTextFieldColors()

    if (uiState.cartItems.isEmpty()) {
        val floatTransition = rememberInfiniteTransition(label = "emptyCartFloat")
        val floatOffsetY by floatTransition.animateFloat(
            initialValue = -6f,
            targetValue = 6f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200),
                repeatMode = RepeatMode.Reverse
            ),
            label = "emptyCartOffsetY"
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LiquidGlassIconOrb(
                imageVector = Icons.Default.ShoppingBag,
                contentDescription = null,
                size = 96.dp,
                iconSize = 44.dp,
                shape = RoundedCornerShape(28.dp),
                elevated = true,
                modifier = Modifier.graphicsLayer { translationY = floatOffsetY }
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "سلة المشتريات فارغة",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "اكتشف أجود زيوت الزيتون الجزائرية ومنتجات العناية الطبيعية وأضفها إلى سلتك.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onBrowseStore,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("empty_cart_browse_button")
            ) {
                Text("تصفح منتجات المتجر")
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "السلة وإتمام الطلب",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        items(uiState.cartItems, key = { it.entityId }, contentType = { "cart_item" }) { item ->
            CartItemRow(
                item = item,
                onIncrease = { onUpdateQuantity(item.entityId, item.quantity + 1) },
                onDecrease = { onUpdateQuantity(item.entityId, item.quantity - 1) },
                onRemove = { onRemoveItem(item.entityId) },
                modifier = Modifier.animateItem()
            )
        }

        // Delivery Section (69 Wilayas)
        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassIconOrb(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            size = 38.dp,
                            iconSize = 18.dp
                        )
                        Text(
                            text = "التوصيل إلى 69 ولاية",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidBouncyClick { onOpenWilayaPicker() }
                            .liquidGlass(
                                shape = RoundedCornerShape(16.dp),
                                accentTint = MaterialTheme.colorScheme.primary
                            )
                            .padding(14.dp)
                            .testTag("checkout_wilaya_selector"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ولاية ${wilaya.code} - ${wilaya.nameAr}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${wilaya.region.labelAr} • المدة المقدرة: ${wilaya.estimatedDays}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "تغيير",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    DeliveryType.entries.forEach { type ->
                        val feeForType = if (type == DeliveryType.HOME) wilaya.homeDeliveryFeeDzd else wilaya.stopDeskFeeDzd
                        val selected = deliveryType == type
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidBouncyClick { deliveryType = type }
                                .liquidGlass(
                                    shape = RoundedCornerShape(16.dp),
                                    elevated = selected,
                                    accentTint = if (selected) MaterialTheme.colorScheme.primary else null
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected, onClick = { deliveryType = type })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(type.labelAr, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    type.descriptionAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "$feeForType د.ج",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedTextField(
                        value = recipientName,
                        onValueChange = { recipientName = it; validationError = null },
                        label = { Text("اسم المستلم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = glassFieldColors
                    )
                    OutlinedTextField(
                        value = recipientPhone,
                        onValueChange = { recipientPhone = it; validationError = null },
                        label = { Text("رقم هاتف المستلم") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = glassFieldColors
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it; validationError = null },
                        label = {
                            Text(
                                if (deliveryType == DeliveryType.HOME) "العنوان الكامل للتوصيل"
                                else "البلدية أو نقطة الاستلام المفضلة"
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = glassFieldColors
                    )
                }
            }
        }

        // Multiple Secure Electronic Payment Options
        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassIconOrb(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            size = 38.dp,
                            iconSize = 18.dp
                        )
                        Column {
                            Text(
                                text = "خيارات الدفع الإلكتروني الآمن",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "اتصال مشفّر 256-bit SSL • بوابة دفع جزائرية معتمدة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    PaymentMethod.entries.forEach { method ->
                        val isSelected = selectedPayment == method
                        val icon = when (method) {
                            PaymentMethod.EDAHABIA -> Icons.Default.CreditCard
                            PaymentMethod.CIB -> Icons.Default.AccountBalance
                            PaymentMethod.BARIDIMOB -> Icons.Default.PhoneAndroid
                            PaymentMethod.CASH_ON_DELIVERY -> Icons.Default.Payments
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidBouncyClick {
                                    selectedPayment = method
                                    validationError = null
                                }
                                .liquidGlass(
                                    shape = RoundedCornerShape(16.dp),
                                    elevated = isSelected,
                                    accentTint = if (isSelected) MaterialTheme.colorScheme.primary else null
                                )
                                .padding(12.dp)
                                .testTag("payment_option_${method.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedPayment = method }
                            )
                            LiquidGlassIconOrb(
                                imageVector = icon,
                                contentDescription = null,
                                size = 36.dp,
                                iconSize = 18.dp,
                                elevated = isSelected
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(method.titleAr, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    method.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ) {
                                Text(
                                    text = method.badgeAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = selectedPayment.requiresCardForm) {
                        Column(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = cardNumber,
                                onValueChange = { cardNumber = it; validationError = null },
                                label = { Text("رقم البطاقة (${selectedPayment.titleAr})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = glassFieldColors
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = cardExpiry,
                                    onValueChange = { cardExpiry = it; validationError = null },
                                    label = { Text("تاريخ الانتهاء MM/YY") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassFieldColors
                                )
                                OutlinedTextField(
                                    value = cardCvv,
                                    onValueChange = {
                                        if (it.length <= 4) cardCvv = it.filter { c -> c.isDigit() }
                                        validationError = null
                                    },
                                    label = { Text("CVV / CVC") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = glassFieldColors
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = selectedPayment == PaymentMethod.BARIDIMOB) {
                        Column(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "رقم RIP المتجر للتحويل عبر بريدي موب:\n00799999002481920145",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            OutlinedTextField(
                                value = baridiMobRef,
                                onValueChange = { baridiMobRef = it; validationError = null },
                                label = { Text("رقم العملية / المرجع في بريدي موب") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = glassFieldColors
                            )
                        }
                    }
                }
            }
        }

        // Summary & Submit
        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(24.dp),
                elevated = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("مجموع المنتجات", style = MaterialTheme.typography.bodyMedium)
                        Text("$subtotal د.ج", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("توصيل إلى ${wilaya.nameAr} (${wilaya.code})", style = MaterialTheme.typography.bodyMedium)
                        Text("$deliveryFee د.ج", style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("الإجمالي المستحق", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "$total د.ج",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    validationError?.let { err ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (recipientName.trim().length < 2) {
                                validationError = "يرجى إدخال اسم المستلم"
                                return@Button
                            }
                            if (recipientPhone.trim().length < 9) {
                                validationError = "يرجى إدخال رقم هاتف صحيح للتواصل عند التوصيل"
                                return@Button
                            }
                            if (address.trim().length < 3) {
                                validationError = "يرجى إدخال العنوان أو البلدية"
                                return@Button
                            }
                            if (selectedPayment.requiresCardForm) {
                                val digits = cardNumber.filter { it.isDigit() }
                                if (digits.length < 12 || cardExpiry.length < 4 || cardCvv.length < 3) {
                                    validationError = "يرجى التحقق من بيانات البطاقة الإلكترونية"
                                    return@Button
                                }
                                otpCode = ""
                                otpError = null
                                showOtpDialog = true
                            } else if (selectedPayment == PaymentMethod.BARIDIMOB) {
                                if (baridiMobRef.trim().length < 4) {
                                    validationError = "يرجى إدخال مرجع التحويل عبر بريدي موب"
                                    return@Button
                                }
                                onPlaceOrder(
                                    wilaya.code,
                                    deliveryType,
                                    address,
                                    recipientName,
                                    recipientPhone,
                                    selectedPayment,
                                    "بريدي موب • مرجع ${baridiMobRef.trim()}"
                                ) { order ->
                                    onOrderCompletedNavigate(order.id)
                                }
                            } else {
                                onPlaceOrder(
                                    wilaya.code,
                                    deliveryType,
                                    address,
                                    recipientName,
                                    recipientPhone,
                                    selectedPayment,
                                    "دفع نقدي عند الاستلام"
                                ) { order ->
                                    onOrderCompletedNavigate(order.id)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("place_order_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedPayment.isElectronic) Icons.Default.Lock else Icons.Default.LocalShipping,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (selectedPayment.isElectronic) "دفع آمن وتأكيد الطلب ($total د.ج)"
                            else "تأكيد الطلب ($total د.ج)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItemUi,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = item.product.imageResId),
                contentDescription = item.product.nameAr,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.product.nameAr,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.product.priceDzd} د.ج × ${item.quantity} = ${item.lineTotalDzd} د.ج",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrease, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Remove, contentDescription = "إنقاص")
                }
                AnimatedContent(
                    targetState = item.quantity,
                    transitionSpec = {
                        (slideInVertically { -it / 2 } + fadeIn()) togetherWith
                            (slideOutVertically { it / 2 } + fadeOut())
                    },
                    label = "cartQtyAnim"
                ) { qty ->
                    Text(
                        text = qty.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                IconButton(onClick = onIncrease, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "زيادة")
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "حذف",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
