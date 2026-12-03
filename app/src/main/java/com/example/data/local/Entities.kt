package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phone: String,
    val email: String,
    val passwordHash: String,
    val defaultWilayaCode: String,
    val defaultAddress: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val productId: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites", primaryKeys = ["userId", "productId"])
data class FavoriteEntity(
    val userId: Long,
    val productId: String
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackingCode: String,
    val userId: Long,
    val wilayaCode: String,
    val wilayaName: String,
    val deliveryType: String,
    val address: String,
    val recipientName: String,
    val recipientPhone: String,
    val paymentMethod: String,
    val paymentSummary: String,
    val subtotalDzd: Int,
    val deliveryFeeDzd: Int,
    val totalDzd: Int,
    val status: String,
    val currentHub: String,
    val courierName: String,
    val courierPhone: String,
    val itemsSummary: String,
    val itemCount: Int,
    val estimatedArrival: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "order_events")
data class OrderEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val status: String,
    val titleAr: String,
    val descriptionAr: String,
    val locationAr: String,
    val timestamp: Long = System.currentTimeMillis()
)
