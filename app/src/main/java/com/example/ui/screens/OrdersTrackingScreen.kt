package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonPinCircle
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.OrderEntity
import com.example.data.local.OrderEventEntity
import com.example.data.model.OrderStatus
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassIconOrb
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersTrackingScreen(
    orders: List<OrderEntity>,
    selectedOrderId: Long?,
    onSelectOrder: (Long?) -> Unit,
    observeOrder: (Long) -> Flow<OrderEntity?>,
    observeOrderEvents: (Long) -> Flow<List<OrderEventEntity>>,
    onAdvanceStep: (Long) -> Unit,
    onBrowseStore: () -> Unit
) {
    AnimatedContent(
        targetState = selectedOrderId,
        transitionSpec = {
            val slideSpring = spring<androidx.compose.ui.unit.IntOffset>(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
            if (targetState != null) {
                (fadeIn(tween(180)) + slideInHorizontally(slideSpring) { it / 8 }) togetherWith
                    fadeOut(tween(140))
            } else {
                fadeIn(tween(180)) togetherWith
                    (fadeOut(tween(150)) + slideOutHorizontally(slideSpring) { it / 8 })
            }
        },
        label = "orderDetailTransition"
    ) { activeOrderId ->
        if (activeOrderId != null) {
            OrderLiveDetailScreen(
                orderId = activeOrderId,
                observeOrder = observeOrder,
                observeOrderEvents = observeOrderEvents,
                onAdvanceStep = { onAdvanceStep(activeOrderId) },
                onBack = { onSelectOrder(null) }
            )
        } else if (orders.isEmpty()) {
            val floatTransition = rememberInfiniteTransition(label = "emptyOrdersFloat")
            val floatOffsetY by floatTransition.animateFloat(
                initialValue = -6f,
                targetValue = 6f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2200),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "emptyOrdersOffsetY"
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
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = null,
                    size = 96.dp,
                    iconSize = 46.dp,
                    shape = RoundedCornerShape(28.dp),
                    elevated = true,
                    modifier = Modifier.graphicsLayer { translationY = floatOffsetY }
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "لا توجد طلبات حالية بعد",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "عند إتمام طلبك، ستتمكن من تتبعه لحظة بلحظة عبر 69 ولاية هنا.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(18.dp))
                Button(onClick = onBrowseStore, shape = RoundedCornerShape(14.dp)) {
                    Text("تصفح المتجر")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = "تتبع الطلبات في الوقت الفعلي",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "تحديثات مباشرة لمسار شحناتك نحو ولايتك",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(orders, key = { it.id }, contentType = { "order_card" }) { order ->
                    val status = OrderStatus.fromNameSafe(order.status)
                    val targetProgress = (status.stepIndex + 1) / OrderStatus.entries.size.toFloat()
                    val animatedProgress by animateFloatAsState(
                        targetValue = targetProgress,
                        animationSpec = tween(550),
                        label = "orderListProgress"
                    )

                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .testTag("order_card_${order.trackingCode}"),
                        shape = RoundedCornerShape(22.dp),
                        onClick = { onSelectOrder(order.id) }
                    ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LivePulseDot(isActive = status != OrderStatus.DELIVERED)
                            Text(
                                text = order.trackingCode,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = if (status == OrderStatus.DELIVERED) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            contentColor = if (status == OrderStatus.DELIVERED) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        ) {
                            Text(
                                text = status.shortLabelAr,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = order.itemsSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2
                    )

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "إلى: ${order.wilayaCode} - ${order.wilayaName} • ${order.currentHub}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${order.totalDzd} د.ج",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "اضغط لعرض الخريطة الزمنية والتتبع المباشر ←",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            }
        }
    }
    }
}

@Composable
private fun OrderLiveDetailScreen(
    orderId: Long,
    observeOrder: (Long) -> Flow<OrderEntity?>,
    observeOrderEvents: (Long) -> Flow<List<OrderEventEntity>>,
    onAdvanceStep: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val order by observeOrder(orderId).collectAsStateWithLifecycle(initialValue = null)
    val events by observeOrderEvents(orderId).collectAsStateWithLifecycle(initialValue = emptyList())
    val timeFormatter = SimpleDateFormat("HH:mm • dd MMM", Locale("ar", "DZ"))

    val currentOrder = order ?: return
    val status = OrderStatus.fromNameSafe(currentOrder.status)
    val targetProgress = (status.stepIndex + 1) / OrderStatus.entries.size.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(600),
        label = "detailProgress"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassIconOrb(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "رجوع",
                    size = 44.dp,
                    iconSize = 20.dp,
                    elevated = true,
                    onClick = onBack,
                    modifier = Modifier.testTag("tracking_back_button")
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "طلب رقم ${currentOrder.trackingCode}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "وجهة التسليم: ولاية ${currentOrder.wilayaCode} - ${currentOrder.wilayaName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LivePulseDot(isActive = status != OrderStatus.DELIVERED)
            }
        }

        // Live Radar Banner
        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(24.dp),
                elevated = true,
                accentTint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (status == OrderStatus.DELIVERED) "تم تسليم الطلب بنجاح" else "تتبع مباشر في الوقت الفعلي",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الوصول: ${currentOrder.estimatedArrival}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    Text(
                        text = status.titleAr,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "الموقع الحالي: ${currentOrder.currentHub}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50.dp))
                    )

                    if (status != OrderStatus.DELIVERED) {
                        FilledTonalButton(
                            onClick = onAdvanceStep,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("simulate_live_step_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("تحديث مسار الشحنة الآن (المرحلة التالية)")
                        }
                    }
                }
            }
        }

        // 6-Stage Stepper
        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("مراحل التوصيل", style = MaterialTheme.typography.titleMedium)
                    OrderStatus.entries.forEach { step ->
                        val reached = step.stepIndex <= status.stepIndex
                        val isCurrent = step == status
                        val iconScale by animateFloatAsState(
                            targetValue = if (isCurrent) 1.15f else if (reached) 1.04f else 0.94f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "stepScale"
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (reached) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Text(
                                text = step.titleAr,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Courier & Payment Details
        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LiquidGlassIconOrb(
                            imageVector = Icons.Default.PersonPinCircle,
                            contentDescription = null,
                            size = 40.dp,
                            iconSize = 20.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الموزع المكلف: ${currentOrder.courierName}", style = MaterialTheme.typography.titleSmall)
                            Text(currentOrder.deliveryType, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(currentOrder.courierPhone, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "وسيلة الدفع: ${currentOrder.paymentSummary}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = "المبلغ الإجمالي: ${currentOrder.totalDzd} د.ج (شامل التوصيل ${currentOrder.deliveryFeeDzd} د.ج)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Chronological Events
        item {
            Text("سجل التحديثات المباشرة", style = MaterialTheme.typography.titleMedium)
        }

        items(events, key = { it.id }, contentType = { "order_event" }) { event ->
            LiquidGlassCard(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = event.titleAr,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = timeFormatter.format(Date(event.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(event.descriptionAr, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "المحطة: ${event.locationAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LivePulseDot(isActive: Boolean) {
    val transition = rememberInfiniteTransition(label = "livePulse")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 0.25f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    Box(
        modifier = Modifier
            .size(11.dp)
            .alpha(alpha)
            .clip(CircleShape)
            .background(if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
    )
}
