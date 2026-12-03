package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.OrderEntity
import com.example.data.local.OrderEventEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.Article
import com.example.data.model.ArticleCategory
import com.example.data.model.DeliveryType
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.Wilaya
import com.example.data.repository.CartItemUi
import com.example.data.repository.CatalogDataSource
import com.example.data.repository.ZaytounRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class StoreFilterState(
    val searchQuery: String = "",
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val articleSearchQuery: String = "",
    val selectedArticleCategory: ArticleCategory = ArticleCategory.ALL,
    val isAuthLoading: Boolean = false,
    val authError: String? = null,
    val snackbarMessage: String? = null
)

data class AppUiState(
    val isDarkMode: Boolean = false,
    val activeUser: UserAccountEntity? = null,
    val selectedWilaya: Wilaya = CatalogDataSource.findWilayaByCode("16"),
    val products: List<Product> = CatalogDataSource.products,
    val articles: List<Article> = CatalogDataSource.articles,
    val cartItems: List<CartItemUi> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val orders: List<OrderEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val articleSearchQuery: String = "",
    val selectedArticleCategory: ArticleCategory = ArticleCategory.ALL,
    val isAuthLoading: Boolean = false,
    val authError: String? = null,
    val snackbarMessage: String? = null
) {
    val filteredProducts: List<Product>
        get() = products.filter { p ->
            val matchesCat = selectedCategory == ProductCategory.ALL || p.category == selectedCategory
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                p.nameAr.contains(q, ignoreCase = true) ||
                p.subtitleAr.contains(q, ignoreCase = true) ||
                p.originWilaya.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }

    val filteredArticles: List<Article>
        get() = articles.filter { a ->
            val matchesCat = selectedArticleCategory == ArticleCategory.ALL || a.category == selectedArticleCategory
            val q = articleSearchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                a.titleAr.contains(q, ignoreCase = true) ||
                a.summaryAr.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }

    val cartCount: Int get() = cartItems.sumOf { it.quantity }
    val cartSubtotalDzd: Int get() = cartItems.sumOf { it.lineTotalDzd }
    val activeOrdersCount: Int get() = orders.count { it.status != "DELIVERED" }
}

class ZaytounViewModel(
    private val repository: ZaytounRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(StoreFilterState())

    private val baseDataFlow = combine(
        repository.isDarkMode,
        repository.activeUser,
        repository.selectedWilayaCode,
        repository.cartItems,
        repository.favoriteProductIds
    ) { isDark, user, wilayaCode, cart, favs ->
        BaseData(isDark, user, wilayaCode, cart, favs)
    }

    val uiState: StateFlow<AppUiState> = combine(
        baseDataFlow,
        repository.orders,
        filterState
    ) { base, orders, filters ->
        AppUiState(
            isDarkMode = base.isDark,
            activeUser = base.user,
            selectedWilaya = CatalogDataSource.findWilayaByCode(base.wilayaCode),
            cartItems = base.cart,
            favoriteIds = base.favs,
            orders = orders,
            searchQuery = filters.searchQuery,
            selectedCategory = filters.selectedCategory,
            articleSearchQuery = filters.articleSearchQuery,
            selectedArticleCategory = filters.selectedArticleCategory,
            isAuthLoading = filters.isAuthLoading,
            authError = filters.authError,
            snackbarMessage = filters.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AppUiState()
    )

    init {
        startLiveTrackingTicker()
    }

    private fun startLiveTrackingTicker() {
        viewModelScope.launch {
            while (isActive) {
                delay(18_000L)
                val uid = uiState.value.activeUser?.id
                if (uid != null && uiState.value.activeOrdersCount > 0) {
                    repository.advanceAllActiveOrdersForUser(uid)
                }
            }
        }
    }

    fun observeOrder(orderId: Long): Flow<OrderEntity?> = repository.observeOrder(orderId)

    fun observeOrderEvents(orderId: Long): Flow<List<OrderEventEntity>> =
        repository.observeOrderEvents(orderId)

    fun toggleDarkMode() {
        viewModelScope.launch {
            repository.setDarkMode(!uiState.value.isDarkMode)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDarkMode(enabled)
        }
    }

    fun selectWilaya(code: String) {
        viewModelScope.launch {
            repository.selectWilaya(code)
            val w = CatalogDataSource.findWilayaByCode(code)
            showMessage("تم اختيار ولاية ${w.code} - ${w.nameAr} للتوصيل")
        }
    }

    fun updateSearchQuery(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: ProductCategory) {
        filterState.update { it.copy(selectedCategory = category) }
    }

    fun updateArticleSearchQuery(query: String) {
        filterState.update { it.copy(articleSearchQuery = query) }
    }

    fun selectArticleCategory(category: ArticleCategory) {
        filterState.update { it.copy(selectedArticleCategory = category) }
    }

    fun clearAuthError() {
        filterState.update { it.copy(authError = null) }
    }

    fun clearSnackbar() {
        filterState.update { it.copy(snackbarMessage = null) }
    }

    private fun showMessage(msg: String) {
        filterState.update { it.copy(snackbarMessage = msg) }
    }

    fun loginDemoAccount() {
        viewModelScope.launch {
            filterState.update { it.copy(isAuthLoading = true, authError = null) }
            val res = repository.ensureDemoSeededAndLogin()
            filterState.update {
                it.copy(
                    isAuthLoading = false,
                    authError = res.exceptionOrNull()?.message
                )
            }
        }
    }

    fun login(identifier: String, password: String) {
        viewModelScope.launch {
            filterState.update { it.copy(isAuthLoading = true, authError = null) }
            val res = repository.login(identifier, password)
            filterState.update {
                it.copy(
                    isAuthLoading = false,
                    authError = res.exceptionOrNull()?.message
                )
            }
        }
    }

    fun register(
        fullName: String,
        phone: String,
        email: String,
        password: String,
        wilayaCode: String,
        address: String
    ) {
        viewModelScope.launch {
            filterState.update { it.copy(isAuthLoading = true, authError = null) }
            val res = repository.register(fullName, phone, email, password, wilayaCode, address)
            filterState.update {
                it.copy(
                    isAuthLoading = false,
                    authError = res.exceptionOrNull()?.message
                )
            }
        }
    }

    fun updateProfile(fullName: String, phone: String, wilayaCode: String, address: String) {
        val uid = uiState.value.activeUser?.id ?: return
        viewModelScope.launch {
            val res = repository.updateUserProfile(uid, fullName, phone, wilayaCode, address)
            if (res.isSuccess) {
                showMessage("تم تحديث بيانات الحساب والولاية بنجاح")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        val uid = uiState.value.activeUser?.id ?: return
        viewModelScope.launch {
            repository.addToCart(uid, product.id, quantity)
            showMessage("تمت إضافة «${product.nameAr}» إلى السلة")
        }
    }

    fun updateCartQuantity(cartEntityId: Long, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartEntityId, newQuantity)
        }
    }

    fun removeFromCart(cartEntityId: Long) {
        viewModelScope.launch {
            repository.removeFromCart(cartEntityId)
        }
    }

    fun toggleFavorite(productId: String) {
        val uid = uiState.value.activeUser?.id ?: return
        viewModelScope.launch {
            repository.toggleFavorite(uid, productId)
        }
    }

    fun placeOrder(
        wilayaCode: String,
        deliveryType: DeliveryType,
        address: String,
        recipientName: String,
        recipientPhone: String,
        paymentMethod: PaymentMethod,
        paymentSummary: String,
        onOrderCreated: (OrderEntity) -> Unit
    ) {
        val state = uiState.value
        val uid = state.activeUser?.id ?: return
        viewModelScope.launch {
            val res = repository.placeOrder(
                userId = uid,
                items = state.cartItems,
                wilayaCode = wilayaCode,
                deliveryType = deliveryType,
                address = address,
                recipientName = recipientName,
                recipientPhone = recipientPhone,
                paymentMethod = paymentMethod,
                paymentSummary = paymentSummary
            )
            res.onSuccess { order ->
                showMessage("تم تأكيد الطلب ${order.trackingCode} بنجاح!")
                onOrderCreated(order)
            }.onFailure { err ->
                showMessage(err.message ?: "تعذر إتمام الطلب")
            }
        }
    }

    fun advanceOrderStep(orderId: Long) {
        viewModelScope.launch {
            val advanced = repository.advanceOrderTracking(orderId)
            if (advanced) {
                showMessage("تم تحديث مسار الشحنة في الوقت الفعلي")
            }
        }
    }

    private data class BaseData(
        val isDark: Boolean,
        val user: UserAccountEntity?,
        val wilayaCode: String,
        val cart: List<CartItemUi>,
        val favs: Set<String>
    )

    companion object {
        fun factory(repository: ZaytounRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ZaytounViewModel(repository) as T
                }
            }
    }
}
