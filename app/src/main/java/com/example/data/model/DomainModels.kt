package com.example.data.model

import androidx.annotation.DrawableRes

enum class WilayaRegion(val labelAr: String) {
    KABYLIE_NORTH("الشمال والقبائل"),
    EAST("الشرق الجزائري"),
    WEST("الغرب الجزائري"),
    HIGH_PLATEAUS("الهضاب العليا"),
    SOUTH_SAHARA("الجنوب الكبير")
}

data class Wilaya(
    val code: String,
    val nameAr: String,
    val region: WilayaRegion,
    val homeDeliveryFeeDzd: Int,
    val stopDeskFeeDzd: Int,
    val estimatedDays: String,
    val transitHub: String
)

enum class DeliveryType(val labelAr: String, val descriptionAr: String) {
    HOME("توصيل إلى باب المنزل", "يصل الموزع مباشرة لعنوانك"),
    STOP_DESK("استلام من مكتب التوصيل", "توصيل سريع بتكلفة أقل إلى أقرب نقطة")
}

enum class ProductCategory(val labelAr: String) {
    ALL("الكل"),
    EXTRA_VIRGIN_OIL("زيت بكر ممتاز"),
    ORGANIC_FLAVORED("عضوي ومنكهات"),
    OLIVES_DELICACIES("زيتون ومقبلات"),
    NATURAL_CARE("صابون وعناية"),
    TRADITIONAL_MIXES("خلطات تقليدية")
}

data class Product(
    val id: String,
    val nameAr: String,
    val subtitleAr: String,
    val category: ProductCategory,
    val originWilaya: String,
    val harvestSeason: String,
    val acidityPercent: String?,
    val volumeLabel: String,
    val priceDzd: Int,
    val originalPriceDzd: Int?,
    val rating: Float,
    val reviewCount: Int,
    @DrawableRes val imageResId: Int,
    val descriptionAr: String,
    val tastingNotes: List<String>,
    val isBestSeller: Boolean = false,
    val isOrganic: Boolean = false
)

enum class ArticleCategory(val labelAr: String) {
    ALL("الكل"),
    QUALITY_GUIDE("دليل الجودة"),
    HEALTH_NUTRITION("الصحة والتغذية"),
    ALGERIAN_HERITAGE("التراث الجزائري"),
    BEAUTY_CARE("الجمال والعناية")
}

data class Article(
    val id: String,
    val titleAr: String,
    val summaryAr: String,
    val contentParagraphs: List<String>,
    val keyTakeaways: List<String>,
    val category: ArticleCategory,
    val authorName: String,
    val readTimeMinutes: Int,
    val publishedDate: String,
    @DrawableRes val imageResId: Int,
    val relatedProductIds: List<String>
)

enum class PaymentMethod(
    val titleAr: String,
    val subtitleAr: String,
    val badgeAr: String,
    val requiresCardForm: Boolean,
    val isElectronic: Boolean
) {
    EDAHABIA(
        titleAr = "البطاقة الذهبية (Edahabia)",
        subtitleAr = "دفع إلكتروني فوري وآمن عبر بريد الجزائر",
        badgeAr = "بريد الجزائر • OTP",
        requiresCardForm = true,
        isElectronic = true
    ),
    CIB(
        titleAr = "بطاقة CIB البنكية",
        subtitleAr = "دفع عبر البطاقة البنكية ما بين البنوك بتشفير 3D Secure",
        badgeAr = "SATIM • آمن",
        requiresCardForm = true,
        isElectronic = true
    ),
    BARIDIMOB(
        titleAr = "بريدي موب (BaridiMob)",
        subtitleAr = "تحويل فوري عبر تطبيق بريدي موب برقم الـ RIP",
        badgeAr = "تحويل فوري",
        requiresCardForm = false,
        isElectronic = true
    ),
    CASH_ON_DELIVERY(
        titleAr = "الدفع نقداً عند الاستلام",
        subtitleAr = "ادفع للموزع عند معاينة واستلام طلبيتك",
        badgeAr = "عند الاستلام",
        requiresCardForm = false,
        isElectronic = false
    )
}

enum class OrderStatus(
    val stepIndex: Int,
    val titleAr: String,
    val shortLabelAr: String
) {
    CONFIRMED(0, "تم تأكيد الطلب والدفع", "مؤكد"),
    PACKING(1, "التعبئة والتغليف في المعصرة", "قيد التجهيز"),
    HUB_DISPATCH(2, "انطلاق من المركز اللوجستي", "خرج للشحن"),
    IN_TRANSIT(3, "في الطريق إلى ولايتك", "في الطريق"),
    OUT_FOR_DELIVERY(4, "مع الموزع للتسليم اليوم", "قريب منك"),
    DELIVERED(5, "تم التسليم بنجاح", "تم التسليم");

    companion object {
        fun fromNameSafe(raw: String): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: CONFIRMED
    }
}
