package com.example.data.repository

import com.example.data.local.CartDao
import com.example.data.local.CartItemEntity
import com.example.data.local.FavoriteDao
import com.example.data.local.FavoriteEntity
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.local.OrderEventEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.UserAccountEntity
import com.example.data.local.UserDao
import com.example.data.model.DeliveryType
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.security.MessageDigest
import kotlin.random.Random

data class CartItemUi(
    val entityId: Long,
    val product: Product,
    val quantity: Int
) {
    val lineTotalDzd: Int get() = product.priceDzd * quantity
}

class ZaytounRepository(
    private val userDao: UserDao,
    private val cartDao: CartDao,
    private val favoriteDao: FavoriteDao,
    private val orderDao: OrderDao,
    private val prefs: PreferencesManager
) {
    val isDarkMode: Flow<Boolean> = prefs.isDarkMode
    val activeUserId: Flow<Long?> = prefs.activeUserId
    val selectedWilayaCode: Flow<String> = prefs.selectedWilayaCode

    @Suppress("OPT_IN_USAGE")
    val activeUser: Flow<UserAccountEntity?> = prefs.activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(null) else userDao.observeUserById(uid)
    }

    @Suppress("OPT_IN_USAGE")
    val cartItems: Flow<List<CartItemUi>> = prefs.activeUserId.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            cartDao.observeCart(uid).combine(flowOf(CatalogDataSource.products)) { entities, catalog ->
                entities.mapNotNull { entity ->
                    val product = catalog.firstOrNull { it.id == entity.productId }
                    product?.let { CartItemUi(entity.id, it, entity.quantity) }
                }
            }
        }
    }

    @Suppress("OPT_IN_USAGE")
    val favoriteProductIds: Flow<Set<String>> = prefs.activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptySet())
        else favoriteDao.observeFavoriteIds(uid).combine(flowOf(Unit)) { list, _ -> list.toSet() }
    }

    @Suppress("OPT_IN_USAGE")
    val orders: Flow<List<OrderEntity>> = prefs.activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else orderDao.observeOrdersForUser(uid)
    }

    fun observeOrder(orderId: Long): Flow<OrderEntity?> = orderDao.observeOrderById(orderId)

    fun observeOrderEvents(orderId: Long): Flow<List<OrderEventEntity>> =
        orderDao.observeEventsForOrder(orderId)

    suspend fun setDarkMode(enabled: Boolean) {
        prefs.setDarkMode(enabled)
    }

    suspend fun selectWilaya(wilayaCode: String) {
        prefs.setSelectedWilayaCode(wilayaCode)
    }

    suspend fun ensureDemoSeededAndLogin(): Result<UserAccountEntity> {
        return try {
            val existing = userDao.findByEmailOrPhone("karim.olive@zaytoun.dz")
            val user = if (existing != null) {
                existing
            } else {
                val id = userDao.insertUser(
                    UserAccountEntity(
                        fullName = "كريم بن علي",
                        phone = "0550123456",
                        email = "karim.olive@zaytoun.dz",
                        passwordHash = hashPassword("123456"),
                        defaultWilayaCode = "16",
                        defaultAddress = "حي حيدرة، شارع ديدوش مراد، الجزائر"
                    )
                )
                val created = userDao.getUserById(id)!!
                seedSampleOrder(created)
                created
            }
            prefs.setActiveUserId(user.id)
            prefs.setSelectedWilayaCode(user.defaultWilayaCode)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(identifier: String, password: String): Result<UserAccountEntity> {
        val cleanId = identifier.trim()
        if (cleanId.isBlank() || password.length < 4) {
            return Result.failure(IllegalArgumentException("يرجى إدخال البريد أو رقم الهاتف وكلمة المرور الصحيحة"))
        }
        val user = userDao.findByEmailOrPhone(cleanId)
            ?: return Result.failure(IllegalArgumentException("لم يتم العثور على حساب بهذا البريد أو الهاتف"))
        if (user.passwordHash != hashPassword(password)) {
            return Result.failure(IllegalArgumentException("كلمة المرور غير صحيحة"))
        }
        prefs.setActiveUserId(user.id)
        prefs.setSelectedWilayaCode(user.defaultWilayaCode)
        return Result.success(user)
    }

    suspend fun register(
        fullName: String,
        phone: String,
        email: String,
        password: String,
        wilayaCode: String,
        address: String
    ): Result<UserAccountEntity> {
        val cleanName = fullName.trim()
        val cleanPhone = phone.trim()
        val cleanEmail = email.trim()
        if (cleanName.length < 3) {
            return Result.failure(IllegalArgumentException("يرجى إدخال الاسم الكامل"))
        }
        if (cleanPhone.length < 9) {
            return Result.failure(IllegalArgumentException("يرجى إدخال رقم هاتف جزائري صحيح"))
        }
        if (!cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("يرجى إدخال بريد إلكتروني صحيح"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("كلمة المرور يجب أن لا تقل عن 6 أحرف"))
        }
        if (userDao.findByEmailOrPhone(cleanEmail) != null || userDao.findByEmailOrPhone(cleanPhone) != null) {
            return Result.failure(IllegalArgumentException("هذا البريد أو رقم الهاتف مسجل مسبقاً"))
        }

        val id = userDao.insertUser(
            UserAccountEntity(
                fullName = cleanName,
                phone = cleanPhone,
                email = cleanEmail,
                passwordHash = hashPassword(password),
                defaultWilayaCode = wilayaCode,
                defaultAddress = address.trim().ifBlank { "وسط المدينة" }
            )
        )
        val created = userDao.getUserById(id)!!
        prefs.setActiveUserId(created.id)
        prefs.setSelectedWilayaCode(wilayaCode)
        return Result.success(created)
    }

    suspend fun updateUserProfile(
        userId: Long,
        fullName: String,
        phone: String,
        wilayaCode: String,
        address: String
    ): Result<Unit> {
        val existing = userDao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("الحساب غير موجود"))
        userDao.updateUser(
            existing.copy(
                fullName = fullName.trim().ifBlank { existing.fullName },
                phone = phone.trim().ifBlank { existing.phone },
                defaultWilayaCode = wilayaCode,
                defaultAddress = address.trim().ifBlank { existing.defaultAddress }
            )
        )
        prefs.setSelectedWilayaCode(wilayaCode)
        return Result.success(Unit)
    }

    suspend fun logout() {
        prefs.setActiveUserId(null)
    }

    suspend fun addToCart(userId: Long, productId: String, quantityDelta: Int = 1) {
        val existing = cartDao.getCartItem(userId, productId)
        if (existing != null) {
            cartDao.updateQuantity(existing.id, (existing.quantity + quantityDelta).coerceAtMost(20))
        } else {
            cartDao.insertCartItem(
                CartItemEntity(
                    userId = userId,
                    productId = productId,
                    quantity = quantityDelta.coerceIn(1, 20)
                )
            )
        }
    }

    suspend fun updateCartQuantity(cartEntityId: Long, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.deleteCartItem(cartEntityId)
        } else {
            cartDao.updateQuantity(cartEntityId, newQuantity.coerceAtMost(20))
        }
    }

    suspend fun removeFromCart(cartEntityId: Long) {
        cartDao.deleteCartItem(cartEntityId)
    }

    suspend fun toggleFavorite(userId: Long, productId: String) {
        if (favoriteDao.isFavorite(userId, productId)) {
            favoriteDao.removeFavorite(userId, productId)
        } else {
            favoriteDao.addFavorite(FavoriteEntity(userId, productId))
        }
    }

    suspend fun placeOrder(
        userId: Long,
        items: List<CartItemUi>,
        wilayaCode: String,
        deliveryType: DeliveryType,
        address: String,
        recipientName: String,
        recipientPhone: String,
        paymentMethod: PaymentMethod,
        paymentSummary: String
    ): Result<OrderEntity> {
        if (items.isEmpty()) {
            return Result.failure(IllegalStateException("سلة المشتريات فارغة"))
        }
        val wilaya = CatalogDataSource.findWilayaByCode(wilayaCode)
        val subtotal = items.sumOf { it.lineTotalDzd }
        val fee = if (deliveryType == DeliveryType.HOME) wilaya.homeDeliveryFeeDzd else wilaya.stopDeskFeeDzd
        val total = subtotal + fee
        val trackingCode = "ZB-${Random.nextInt(100000, 999999)}"
        val couriers = listOf(
            "أمين بوزيد" to "0551 84 22 19",
            "ياسين قاسمي" to "0662 47 91 05",
            "سفيان حداد" to "0770 39 58 12"
        )
        val (courierName, courierPhone) = couriers[Random.nextInt(couriers.size)]
        val itemsSummary = items.joinToString(" • ") { "${it.product.nameAr} (×${it.quantity})" }
        val now = System.currentTimeMillis()

        val order = OrderEntity(
            trackingCode = trackingCode,
            userId = userId,
            wilayaCode = wilaya.code,
            wilayaName = wilaya.nameAr,
            deliveryType = deliveryType.labelAr,
            address = address.trim(),
            recipientName = recipientName.trim(),
            recipientPhone = recipientPhone.trim(),
            paymentMethod = paymentMethod.titleAr,
            paymentSummary = paymentSummary,
            subtotalDzd = subtotal,
            deliveryFeeDzd = fee,
            totalDzd = total,
            status = OrderStatus.CONFIRMED.name,
            currentHub = "معصرة القبائل - أزفون",
            courierName = courierName,
            courierPhone = courierPhone,
            itemsSummary = itemsSummary,
            itemCount = items.sumOf { it.quantity },
            estimatedArrival = wilaya.estimatedDays,
            createdAt = now,
            updatedAt = now
        )

        val orderId = orderDao.insertOrder(order)
        orderDao.insertEvent(
            OrderEventEntity(
                orderId = orderId,
                status = OrderStatus.CONFIRMED.name,
                titleAr = OrderStatus.CONFIRMED.titleAr,
                descriptionAr = "تم تسجيل طلبيتك وتأكيد وسيلة الدفع ($paymentSummary) بنجاح.",
                locationAr = "المركز الرئيسي - بجاية",
                timestamp = now
            )
        )
        cartDao.clearCart(userId)
        val saved = orderDao.getOrderById(orderId)!!
        return Result.success(saved)
    }

    suspend fun advanceOrderTracking(orderId: Long): Boolean {
        val order = orderDao.getOrderById(orderId) ?: return false
        val current = OrderStatus.fromNameSafe(order.status)
        if (current == OrderStatus.DELIVERED) return false

        val wilaya = CatalogDataSource.findWilayaByCode(order.wilayaCode)
        val next = OrderStatus.entries[current.stepIndex + 1]
        val now = System.currentTimeMillis()
        val (hub, desc) = when (next) {
            OrderStatus.CONFIRMED -> "معصرة القبائل - بجاية" to "تم تأكيد الطلب."
            OrderStatus.PACKING -> "معصرة وادي الصومام - بجاية" to "تمت تعبئة الزجاجات وفحص الأختام الواقية من التسرب."
            OrderStatus.HUB_DISPATCH -> "المركز اللوجستي السريع - الجزائر" to "انطلقت الشاحنة المبردة نحو محور ${wilaya.transitHub}."
            OrderStatus.IN_TRANSIT -> wilaya.transitHub to "الشحنة تعبر الآن نحو ولاية ${wilaya.nameAr} (${wilaya.code})."
            OrderStatus.OUT_FOR_DELIVERY -> "ولاية ${wilaya.nameAr} (${wilaya.code})" to "الموزع ${order.courierName} استلم الشحنة وهو في طريقه إليك."
            OrderStatus.DELIVERED -> order.address to "تم تسليم الطلبية بنجاح إلى ${order.recipientName}. شكراً لثقتكم بزيتون بلادي!"
        }
        orderDao.updateOrderStatus(orderId, next.name, hub, now)
        orderDao.insertEvent(
            OrderEventEntity(
                orderId = orderId,
                status = next.name,
                titleAr = next.titleAr,
                descriptionAr = desc,
                locationAr = hub,
                timestamp = now
            )
        )
        return true
    }

    suspend fun advanceAllActiveOrdersForUser(userId: Long) {
        val activeOrders = orderDao.getActiveOrdersForUser(userId)
        for (order in activeOrders) {
            advanceOrderTracking(order.id)
        }
    }

    private suspend fun seedSampleOrder(user: UserAccountEntity) {
        val wilaya = CatalogDataSource.findWilayaByCode(user.defaultWilayaCode)
        val now = System.currentTimeMillis()
        val orderId = orderDao.insertOrder(
            OrderEntity(
                trackingCode = "ZB-849210",
                userId = user.id,
                wilayaCode = wilaya.code,
                wilayaName = wilaya.nameAr,
                deliveryType = DeliveryType.HOME.labelAr,
                address = user.defaultAddress,
                recipientName = user.fullName,
                recipientPhone = user.phone,
                paymentMethod = PaymentMethod.EDAHABIA.titleAr,
                paymentSummary = "بطاقة ذهبية •••• 4812",
                subtotalDzd = 4350,
                deliveryFeeDzd = wilaya.homeDeliveryFeeDzd,
                totalDzd = 4350 + wilaya.homeDeliveryFeeDzd,
                status = OrderStatus.IN_TRANSIT.name,
                currentHub = wilaya.transitHub,
                courierName = "أمين بوزيد",
                courierPhone = "0551 84 22 19",
                itemsSummary = "زيت زيتون بكر ممتاز — القبائل الكبرى (×1) • التين المجفف المنقوع في زيت الزيتون البكر (×1)",
                itemCount = 2,
                estimatedArrival = wilaya.estimatedDays,
                createdAt = now - 3600_000L * 5,
                updatedAt = now - 600_000L
            )
        )
        val events = listOf(
            OrderEventEntity(
                orderId = orderId,
                status = OrderStatus.CONFIRMED.name,
                titleAr = OrderStatus.CONFIRMED.titleAr,
                descriptionAr = "تم تأكيد الدفع الإلكتروني عبر البطاقة الذهبية بنجاح.",
                locationAr = "بوابة الدفع بريد الجزائر",
                timestamp = now - 3600_000L * 5
            ),
            OrderEventEntity(
                orderId = orderId,
                status = OrderStatus.PACKING.name,
                titleAr = OrderStatus.PACKING.titleAr,
                descriptionAr = "تم تعبئة وتغليف الزجاجات في عبوات حماية مزدوجة.",
                locationAr = "معصرة القبائل - تيزي وزو",
                timestamp = now - 3600_000L * 4
            ),
            OrderEventEntity(
                orderId = orderId,
                status = OrderStatus.HUB_DISPATCH.name,
                titleAr = OrderStatus.HUB_DISPATCH.titleAr,
                descriptionAr = "انطلقت الشحنة من المستودع الرئيسي نحو شبكة التوزيع الوطنية.",
                locationAr = "المركز اللوجستي - الجزائر",
                timestamp = now - 3600_000L * 2
            ),
            OrderEventEntity(
                orderId = orderId,
                status = OrderStatus.IN_TRANSIT.name,
                titleAr = OrderStatus.IN_TRANSIT.titleAr,
                descriptionAr = "الشحنة قيد النقل السريع إلى ولاية ${wilaya.nameAr} (${wilaya.code}).",
                locationAr = wilaya.transitHub,
                timestamp = now - 600_000L
            )
        )
        events.forEach { orderDao.insertEvent(it) }
    }

    private fun hashPassword(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(("zaytoun_dz_salt_$raw").toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
