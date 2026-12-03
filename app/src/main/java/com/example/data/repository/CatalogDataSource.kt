package com.example.data.repository

import com.example.R
import com.example.data.model.Article
import com.example.data.model.ArticleCategory
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.Wilaya
import com.example.data.model.WilayaRegion

object CatalogDataSource {

    val wilayas: List<Wilaya> = listOf(
        Wilaya("01", "أدرار", WilayaRegion.SOUTH_SAHARA, 1100, 750, "4-5 أيام", "مركز تمنراست - أدرار"),
        Wilaya("02", "الشلف", WilayaRegion.KABYLIE_NORTH, 550, 350, "1-2 أيام", "مركز البليدة اللوجستي"),
        Wilaya("03", "الأغواط", WilayaRegion.HIGH_PLATEAUS, 800, 500, "2-3 أيام", "مركز الجلفة - الأغواط"),
        Wilaya("04", "أم البواقي", WilayaRegion.EAST, 650, 400, "2 أيام", "مركز قسنطينة الإقليمي"),
        Wilaya("05", "باتنة", WilayaRegion.EAST, 650, 400, "2 أيام", "مركز باتنة - الأوراس"),
        Wilaya("06", "بجاية", WilayaRegion.KABYLIE_NORTH, 400, 250, "1 يوم", "معصرة ومركز بجاية الرئيسي"),
        Wilaya("07", "بسكرة", WilayaRegion.SOUTH_SAHARA, 750, 450, "2-3 أيام", "مركز بسكرة - الزيبان"),
        Wilaya("08", "بشار", WilayaRegion.SOUTH_SAHARA, 1050, 700, "3-5 أيام", "مركز بشار الإقليمي"),
        Wilaya("09", "البليدة", WilayaRegion.KABYLIE_NORTH, 450, 250, "1 يوم", "مركز البليدة اللوجستي"),
        Wilaya("10", "البويرة", WilayaRegion.KABYLIE_NORTH, 400, 250, "1 يوم", "مركز البويرة - القبائل"),
        Wilaya("11", "تمنراست", WilayaRegion.SOUTH_SAHARA, 1300, 900, "5-6 أيام", "محور تمنراست الجوي"),
        Wilaya("12", "تبسة", WilayaRegion.EAST, 750, 450, "2-3 أيام", "مركز عنابة - تبسة"),
        Wilaya("13", "تلمسان", WilayaRegion.WEST, 650, 400, "2 أيام", "مركز وهران الغربي"),
        Wilaya("14", "تيارت", WilayaRegion.HIGH_PLATEAUS, 650, 400, "2 أيام", "مركز تيارت - الهضاب"),
        Wilaya("15", "تيزي وزو", WilayaRegion.KABYLIE_NORTH, 400, 250, "1 يوم", "معصرة جرجرة - تيزي وزو"),
        Wilaya("16", "الجزائر", WilayaRegion.KABYLIE_NORTH, 400, 250, "24 ساعة", "مركز الجزائر العاصمة"),
        Wilaya("17", "الجلفة", WilayaRegion.HIGH_PLATEAUS, 750, 450, "2-3 أيام", "مركز الجلفة اللوجستي"),
        Wilaya("18", "جيجل", WilayaRegion.KABYLIE_NORTH, 500, 300, "1-2 أيام", "مركز بجاية - جيجل"),
        Wilaya("19", "سطيف", WilayaRegion.EAST, 500, 300, "1-2 أيام", "مركز سطيف الإقليمي"),
        Wilaya("20", "سعيدة", WilayaRegion.WEST, 700, 450, "2-3 أيام", "مركز وهران - سعيدة"),
        Wilaya("21", "سكيكدة", WilayaRegion.EAST, 600, 350, "1-2 أيام", "مركز قسنطينة الإقليمي"),
        Wilaya("22", "سيدي بلعباس", WilayaRegion.WEST, 650, 400, "2 أيام", "مركز وهران الغربي"),
        Wilaya("23", "عنابة", WilayaRegion.EAST, 600, 350, "1-2 أيام", "مركز عنابة الإقليمي"),
        Wilaya("24", "قالمة", WilayaRegion.EAST, 650, 400, "2 أيام", "مركز عنابة الإقليمي"),
        Wilaya("25", "قسنطينة", WilayaRegion.EAST, 550, 350, "1-2 أيام", "مركز قسنطينة الإقليمي"),
        Wilaya("26", "المدية", WilayaRegion.KABYLIE_NORTH, 500, 300, "1-2 أيام", "مركز البليدة اللوجستي"),
        Wilaya("27", "مستغانم", WilayaRegion.WEST, 600, 350, "2 أيام", "مركز وهران الغربي"),
        Wilaya("28", "المسيلة", WilayaRegion.HIGH_PLATEAUS, 650, 400, "2 أيام", "مركز سطيف - المسيلة"),
        Wilaya("29", "معسكر", WilayaRegion.WEST, 650, 400, "2 أيام", "مركز وهران الغربي"),
        Wilaya("30", "ورقلة", WilayaRegion.SOUTH_SAHARA, 900, 600, "3-4 أيام", "مركز حاسي مسعود - ورقلة"),
        Wilaya("31", "وهران", WilayaRegion.WEST, 550, 350, "1-2 أيام", "مركز وهران الغربي"),
        Wilaya("32", "البيض", WilayaRegion.HIGH_PLATEAUS, 850, 550, "3 أيام", "مركز تيارت - البيض"),
        Wilaya("33", "إليزي", WilayaRegion.SOUTH_SAHARA, 1300, 900, "5-6 أيام", "محور إليزي الجوي"),
        Wilaya("34", "برج بوعريريج", WilayaRegion.EAST, 450, 280, "1 يوم", "مركز سطيف الإقليمي"),
        Wilaya("35", "بومرداس", WilayaRegion.KABYLIE_NORTH, 400, 250, "24 ساعة", "مركز الجزائر - بومرداس"),
        Wilaya("36", "الطارف", WilayaRegion.EAST, 650, 400, "2 أيام", "مركز عنابة الإقليمي"),
        Wilaya("37", "تندوف", WilayaRegion.SOUTH_SAHARA, 1300, 900, "5-6 أيام", "محور تندوف اللوجستي"),
        Wilaya("38", "تيسمسيلت", WilayaRegion.HIGH_PLATEAUS, 650, 400, "2 أيام", "مركز الشلف - تيسمسيلت"),
        Wilaya("39", "الوادي", WilayaRegion.SOUTH_SAHARA, 850, 550, "3 أيام", "مركز بسكرة - الوادي"),
        Wilaya("40", "خنشلة", WilayaRegion.EAST, 700, 450, "2 أيام", "مركز باتنة - خنشلة"),
        Wilaya("41", "سوق أهراس", WilayaRegion.EAST, 700, 450, "2-3 أيام", "مركز عنابة الإقليمي"),
        Wilaya("42", "تيبازة", WilayaRegion.KABYLIE_NORTH, 450, 280, "24 ساعة", "مركز الجزائر الغربي"),
        Wilaya("43", "ميلة", WilayaRegion.EAST, 600, 350, "1-2 أيام", "مركز قسنطينة الإقليمي"),
        Wilaya("44", "عين الدفلى", WilayaRegion.KABYLIE_NORTH, 500, 300, "1-2 أيام", "مركز البليدة اللوجستي"),
        Wilaya("45", "النعامة", WilayaRegion.HIGH_PLATEAUS, 900, 600, "3-4 أيام", "مركز سيدي بلعباس - النعامة"),
        Wilaya("46", "عين تموشنت", WilayaRegion.WEST, 650, 400, "2 أيام", "مركز وهران الغربي"),
        Wilaya("47", "غرداية", WilayaRegion.SOUTH_SAHARA, 850, 550, "3 أيام", "مركز غرداية - ميزاب"),
        Wilaya("48", "غليزان", WilayaRegion.WEST, 600, 380, "2 أيام", "مركز الشلف - غليزان"),
        Wilaya("49", "تيميمون", WilayaRegion.SOUTH_SAHARA, 1150, 800, "4-5 أيام", "مركز تيميمون - قورارة"),
        Wilaya("50", "برج باجي مختار", WilayaRegion.SOUTH_SAHARA, 1400, 950, "6 أيام", "محور أدرار الجنوبي"),
        Wilaya("51", "أولاد جلال", WilayaRegion.SOUTH_SAHARA, 800, 500, "2-3 أيام", "مركز بسكرة - أولاد جلال"),
        Wilaya("52", "بني عباس", WilayaRegion.SOUTH_SAHARA, 1150, 800, "4-5 أيام", "مركز بشار - بني عباس"),
        Wilaya("53", "عين صالح", WilayaRegion.SOUTH_SAHARA, 1200, 850, "4-5 أيام", "مركز تمنراست - عين صالح"),
        Wilaya("54", "عين قزام", WilayaRegion.SOUTH_SAHARA, 1400, 950, "6 أيام", "محور تمنراست الجوي"),
        Wilaya("55", "تقرت", WilayaRegion.SOUTH_SAHARA, 850, 550, "3 أيام", "مركز ورقلة - تقرت"),
        Wilaya("56", "جانت", WilayaRegion.SOUTH_SAHARA, 1350, 920, "5-6 أيام", "محور جانت الجوي"),
        Wilaya("57", "المغير", WilayaRegion.SOUTH_SAHARA, 800, 500, "2-3 أيام", "مركز بسكرة - المغير"),
        Wilaya("58", "المنيعة", WilayaRegion.SOUTH_SAHARA, 950, 650, "3-4 أيام", "مركز غرداية - المنيعة"),
        Wilaya("59", "أفلو", WilayaRegion.HIGH_PLATEAUS, 850, 550, "3 أيام", "مركز الأغواط - أفلو"),
        Wilaya("60", "بريكة", WilayaRegion.EAST, 700, 450, "2 أيام", "مركز باتنة - بريكة"),
        Wilaya("61", "القنطرة", WilayaRegion.SOUTH_SAHARA, 750, 480, "2-3 أيام", "مركز بسكرة - القنطرة"),
        Wilaya("62", "بئر العاتر", WilayaRegion.EAST, 800, 500, "3 أيام", "مركز تبسة - بئر العاتر"),
        Wilaya("63", "العريشة", WilayaRegion.WEST, 800, 500, "3 أيام", "مركز تلمسان - العريشة"),
        Wilaya("64", "قصر الشلالة", WilayaRegion.HIGH_PLATEAUS, 700, 450, "2-3 أيام", "مركز تيارت - قصر الشلالة"),
        Wilaya("65", "عين وسارة", WilayaRegion.HIGH_PLATEAUS, 650, 400, "2 أيام", "مركز الجلفة - عين وسارة"),
        Wilaya("66", "مسعد", WilayaRegion.HIGH_PLATEAUS, 800, 500, "2-3 أيام", "مركز الجلفة - مسعد"),
        Wilaya("67", "قصر البخاري", WilayaRegion.KABYLIE_NORTH, 550, 350, "1-2 أيام", "مركز المدية - قصر البخاري"),
        Wilaya("68", "بوسعادة", WilayaRegion.HIGH_PLATEAUS, 700, 450, "2 أيام", "مركز المسيلة - بوسعادة"),
        Wilaya("69", "الأبيض سيدي الشيخ", WilayaRegion.HIGH_PLATEAUS, 900, 600, "3-4 أيام", "مركز البيض - سيدي الشيخ")
    )

    fun findWilayaByCode(code: String): Wilaya =
        wilayas.firstOrNull { it.code == code } ?: wilayas.first { it.code == "16" }

    val products: List<Product> = listOf(
        Product(
            id = "oil_kabylie_ev_1l",
            nameAr = "زيت زيتون بكر ممتاز — القبائل الكبرى",
            subtitleAr = "عصرة أولى على البارد • صنف شملال الأصيل",
            category = ProductCategory.EXTRA_VIRGIN_OIL,
            originWilaya = "تيزي وزو (أزفون)",
            harvestSeason = "موسم 2025/2026",
            acidityPercent = "0.28%",
            volumeLabel = "1 لتر (زجاج داكن)",
            priceDzd = 2400,
            originalPriceDzd = 2800,
            rating = 4.9f,
            reviewCount = 342,
            imageResId = R.drawable.img_olive_oil_bottle_1796257939464,
            descriptionAr = "زيت زيتون جزائري بكر ممتاز مستخلص من ثمار زيتون الشملال الجبلي المقطوف يدوياً في مرتفعات القبائل، معصور خلال 6 ساعات من القطف على البارد بدرجة حرارة أقل من 24 مئوية للحفاظ على كامل مضادات الأكسدة والبوليفينول.",
            tastingNotes = listOf("نكهة عشبية طازجة", "لسعة فلفلية متوازنة", "رائحة اللوز الأخضر"),
            isBestSeller = true,
            isOrganic = true
        ),
        Product(
            id = "oil_bejaia_5l",
            nameAr = "بيدون زيت زيتون بكر ممتاز — بجاية",
            subtitleAr = "إنتاج عائلي من وادي الصومام • حجم عائلي",
            category = ProductCategory.EXTRA_VIRGIN_OIL,
            originWilaya = "بجاية (أقبو)",
            harvestSeason = "موسم 2025/2026",
            acidityPercent = "0.35%",
            volumeLabel = "5 لتر (عبوة معدنية محكمة)",
            priceDzd = 10500,
            originalPriceDzd = 12000,
            rating = 4.8f,
            reviewCount = 218,
            imageResId = R.drawable.img_press_article_1796257941064,
            descriptionAr = "عبوة عائلية فاخرة من زيت زيتون وادي الصومام الشهير، مثالية للمائدة الجزائرية والطبخ الصحي اليومي، معبأة في صفيحة غذائية معتمة تحفظ الزيت من الأكسدة والضوء.",
            tastingNotes = listOf("قوام مخملي غني", "مرارة خفيفة أصيلة", "عصرة باردة 100%"),
            isBestSeller = true,
            isOrganic = true
        ),
        Product(
            id = "oil_biskra_sahara_1l",
            nameAr = "زيت زيتون صحراوي بكر — بسكرة",
            subtitleAr = "زيتون الزيبان المزروع تحت شمس الواحات",
            category = ProductCategory.EXTRA_VIRGIN_OIL,
            originWilaya = "بسكرة (القنطرة)",
            harvestSeason = "موسم 2025/2026",
            acidityPercent = "0.32%",
            volumeLabel = "1 لتر",
            priceDzd = 2250,
            originalPriceDzd = null,
            rating = 4.7f,
            reviewCount = 129,
            imageResId = R.drawable.img_olive_oil_bottle_1796257939464,
            descriptionAr = "زيت زيتون صحراوي نقي من واحات بسكرة، يتميز بلونه الذهبي الصافي وطعمه المتناغم اللطيف المناسب للسلطات والأطباق التقليدية وخاصة لمن يفضلون حموضة منخفضة ونكهة ناعمة.",
            tastingNotes = listOf("ذهبي صافي", "طعم حلو ومتوازن", "غني بفيتامين E"),
            isBestSeller = false,
            isOrganic = true
        ),
        Product(
            id = "oil_rosemary_garlic_500ml",
            nameAr = "زيت زيتون عضوي بإكليل الجبل والثوم",
            subtitleAr = "منقوع طبيعي بالأعشاب الجبلية الجزائرية",
            category = ProductCategory.ORGANIC_FLAVORED,
            originWilaya = "جيجل (تاكسنة)",
            harvestSeason = "موسم 2025/2026",
            acidityPercent = "0.30%",
            volumeLabel = "500 مل",
            priceDzd = 1550,
            originalPriceDzd = 1800,
            rating = 4.9f,
            reviewCount = 96,
            imageResId = R.drawable.img_olive_oil_bottle_1796257939464,
            descriptionAr = "مزيج ذواق يجمع بين زيت الزيتون البكر الجبلي من جيجل وأغصان إكليل الجبل البري وفصوص الثوم البلدي، يضفي لمسة عطرية رائعة على المشويات والكسكس والخبز الساخن.",
            tastingNotes = listOf("عبق إكليل الجبل", "لمسة ثوم دافئة", "مثالي للتتبيل"),
            isBestSeller = false,
            isOrganic = true
        ),
        Product(
            id = "olives_green_lemon_800g",
            nameAr = "زيتون أخضر مرقد بالليمون والهريسة",
            subtitleAr = "زيتون مائدة جزائري محضّر بالوصفة التقليدية",
            category = ProductCategory.OLIVES_DELICACIES,
            originWilaya = "معسكر (سيق)",
            harvestSeason = "حصاد الخريف",
            acidityPercent = null,
            volumeLabel = "800 غ (مرطبان زجاجي)",
            priceDzd = 950,
            originalPriceDzd = null,
            rating = 4.8f,
            reviewCount = 174,
            imageResId = R.drawable.img_olive_products_1796257939103,
            descriptionAr = "زيتون سيق الأخضر الفاخر مكسّر يدوياً ومرقّد في الليمون الحامض الطبيعي، البسباس، وزيت الزيتون البكر مع رشة هريسة منزلية خفيفة بدون أي مواد حافظة.",
            tastingNotes = listOf("مقرمش ولذيذ", "حموضة الليمون المنعشة", "خالي من الصودا الكاوية"),
            isBestSeller = true,
            isOrganic = false
        ),
        Product(
            id = "olives_black_kabyle_500g",
            nameAr = "زيتون أسود مجفف بزيت الزيتون والزعتر",
            subtitleAr = "مجفف طبيعياً على الطريقة القبائلية الأصيلة",
            category = ProductCategory.OLIVES_DELICACIES,
            originWilaya = "البويرة (مشدا لله)",
            harvestSeason = "موسم 2025/2026",
            acidityPercent = null,
            volumeLabel = "500 غ",
            priceDzd = 850,
            originalPriceDzd = 1000,
            rating = 4.6f,
            reviewCount = 88,
            imageResId = R.drawable.img_olive_products_1796257939103,
            descriptionAr = "زيتون أسود ناضج تماماً على الشجرة، تم تجفيفه بملح البحر وتغليفه بزيت الزيتون البكر والزعتر البري (الزعيترة)، غني بالنكهة المركزة ومثالي مع الكسرة والجبن البلدي.",
            tastingNotes = listOf("نكهة مركزة عميقة", "منكّه بالزعتر البري", "ملح بحري خفيف"),
            isBestSeller = false,
            isOrganic = true
        ),
        Product(
            id = "soap_olive_laurel_pack",
            nameAr = "صابون زيت الزيتون الطبيعي وورق الغار",
            subtitleAr = "صناعة حرفية على البارد للبشرة الحساسة",
            category = ProductCategory.NATURAL_CARE,
            originWilaya = "تيزي وزو",
            harvestSeason = "إنتاج حرفي شهري",
            acidityPercent = null,
            volumeLabel = "3 قطع × 120 غ",
            priceDzd = 1100,
            originalPriceDzd = 1350,
            rating = 4.9f,
            reviewCount = 263,
            imageResId = R.drawable.img_olive_products_1796257939103,
            descriptionAr = "صابون بلدي فاخر مصنوع بنسبة 85% من زيت الزيتون البكر النقي و15% من زيت الغار الطبيعي، يرطب البشرة بعمق وينظفها بلطف دون تجفيف، خالٍ تماماً من البارابين والعطور الصناعية.",
            tastingNotes = listOf("ترطيب عميق", "خالي من الكبريتات", "رغوة ناعمة طبيعية"),
            isBestSeller = true,
            isOrganic = true
        ),
        Product(
            id = "serum_olive_neroli_100ml",
            nameAr = "سيروم التجميل بزيت الزيتون وزهر البرتقال",
            subtitleAr = "عناية ليلية لتغذية البشرة والشعر",
            category = ProductCategory.NATURAL_CARE,
            originWilaya = "البليدة",
            harvestSeason = "قطفة الربيع والزيتون البكر",
            acidityPercent = null,
            volumeLabel = "100 مل (قطارة زجاجية)",
            priceDzd = 1850,
            originalPriceDzd = null,
            rating = 4.8f,
            reviewCount = 112,
            imageResId = R.drawable.img_olive_products_1796257939103,
            descriptionAr = "إكسير تجميلي يمزج بين السكوالان المستخلص من زيت الزيتون البكر وخلاصة زهر البرتقال البليدي (الماء الزهر المقطر)، يمنح إشراقة طبيعية للبشرة ويقوي أطراف الشعر.",
            tastingNotes = listOf("امتصاص سريع", "عطر زهر البرتقال", "مضاد أكسدة طبيعي"),
            isBestSeller = false,
            isOrganic = true
        ),
        Product(
            id = "mix_figs_olive_oil_450g",
            nameAr = "التين المجفف المنقوع في زيت الزيتون البكر",
            subtitleAr = "الوصفة التراثية الجزائرية لتقوية المناعة والطاقة",
            category = ProductCategory.TRADITIONAL_MIXES,
            originWilaya = "بجاية (بني معوش)",
            harvestSeason = "موسم 2025/2026",
            acidityPercent = "0.30%",
            volumeLabel = "450 غ (زجاجي)",
            priceDzd = 1950,
            originalPriceDzd = 2200,
            rating = 5.0f,
            reviewCount = 289,
            imageResId = R.drawable.img_hero_grove_1796257938823,
            descriptionAr = "شريحة تين بني معوش العضوية المجففة تحت شمس الجبال، منقوعة في زيت زيتون بكر ممتاز عصرة أولى. وصفة أجدادنا الغنية بالكالسيوم والحديد والألياف لفطور صباحي يمنح الطاقة طوال اليوم.",
            tastingNotes = listOf("تين بني معوش الأصلي", "مصدر طاقة طبيعي", "مناسب للشتاء والمناعة"),
            isBestSeller = true,
            isOrganic = true
        )
    )

    val articles: List<Article> = listOf(
        Article(
            id = "art_detect_pure_oil",
            titleAr = "كيف تميّز زيت الزيتون الجزائري البكر الممتاز الأصلي؟",
            summaryAr = "دليل علمي وحسي عملي بعيداً عن الخرافات الشائعة: اختبار الرائحة، التذوق، ونسبة الحموضة.",
            contentParagraphs = listOf(
                "يظن الكثيرون أن اختبار الثلاجة أو لون الزيت الأخضر الداكن هما المقياس الوحيد لجودة زيت الزيتون، إلا أن خبراء التذوق يؤكدون أن اللون يرتبط أساساً بوقت قطف الثمار وصنف الشجرة (مثل الشملال أو أزراج) وليس بالنقاء وحده.",
                "الاختبار الحقيقي يبدأ بالرائحة: ضع بضع قطرات في كوب صغير، دفّئه براحة يدك لمدة عشرين ثانية ثم استنشق بعمق. الزيت البكر الممتاز يطلق روائح عشبية طازجة تشبه أوراق الطماطم، العشب المقطوع، أو اللوز الأخضر، دون أي رائحة تزنّخ أو رطوبة.",
                "عند التذوق، ستشعر بطعم فاكهي في مقدمة اللسان يتبعه مرارة لطيفة في الجانبين ولسعة فلفلية خفيفة في الحلق. هذه اللسعة ناتجة عن مادة 'الأوليوكانثال' المضادة للالتهابات، وهي دليل قاطع على حداثة العصرة وغنى الزيت بالبوليفينول."
            ),
            keyTakeaways = listOf(
                "نسبة الحموضة في الزيت البكر الممتاز يجب ألا تتجاوز 0.8% (وزيوتنا دون 0.35%).",
                "اللسعة الفلفلية الخفيفة في الحلق علامة جودة ومضادات أكسدة وليست عيباً.",
                "العبوات الزجاجية الداكنة تحمي الزيت من الأكسدة الضوئية أفضل من البلاستيك الشفاف."
            ),
            category = ArticleCategory.QUALITY_GUIDE,
            authorName = "م. رشيد آيت منصور — خبير معاصر",
            readTimeMinutes = 4,
            publishedDate = "28 نوفمبر 2026",
            imageResId = R.drawable.img_olive_oil_bottle_1796257939464,
            relatedProductIds = listOf("oil_kabylie_ev_1l", "oil_bejaia_5l")
        ),
        Article(
            id = "art_cold_press_secret",
            titleAr = "أسرار العصر على البارد: رحلة الزيتون من جرجرة إلى مائدتك",
            summaryAr = "لماذا تصنع الساعات الست الأولى بعد القطف الفارق بين زيت عادي وزيت طبي فاخر؟",
            contentParagraphs = listOf(
                "تبدأ جودة زيت الزيتون في الحقل قبل وصول الثمار إلى المعصرة. في مرتفعات تيزي وزو وبجاية، تُقطف حبات الزيتون يدوياً في الصباح الباكر وتوضع في صناديق بلاستيكية مهواة بدلاً من الأكياس المغلقة لمنع تخمر الثمار وارتفاع حرارتها.",
                "بمجرد وصولها إلى المعصرة، تُغسل الثمار بماء بارد وتُطحن بعجينة متجانسة ثم تُعصر ميكانيكياً دون أي تسخين أو مذيبات كيميائية، مع مراقبة درجة حرارة العجينة كي لا تتعدى 24 درجة مئوية.",
                "رغم أن العصر الساخن يرفع كمية الزيت المستخرجة، فإنه يدمّر المركبات العطرية والفيتامينات الحساسة للحرارة. لذلك نلتزم بالعصر البارد حصراً لنحافظ على روح الثمرة وفوائدها الكاملة."
            ),
            keyTakeaways = listOf(
                "القطف في صناديق مهواة يمنع ارتفاع حموضة الزيت.",
                "العصر خلال أقل من 6 ساعات يحافظ على النكهة الفاكهية.",
                "درجة حرارة العصر دون 27°م تحفظ فيتامين E والمركبات الفينولية."
            ),
            category = ArticleCategory.ALGERIAN_HERITAGE,
            authorName = "د. سميرة بلقاسم — باحثة زراعية",
            readTimeMinutes = 5,
            publishedDate = "21 نوفمبر 2026",
            imageResId = R.drawable.img_press_article_1796257941064,
            relatedProductIds = listOf("oil_bejaia_5l", "oil_biskra_sahara_1l")
        ),
        Article(
            id = "art_figs_and_olive_oil",
            titleAr = "فوائد التين المجفف المنقوع في زيت الزيتون في التراث الجزائري",
            summaryAr = "لماذا أوصى الأجداد بملعقة من شريحة بني معوش وزيت الزيتون صباحاً؟ نظرة غذائية حديثة.",
            contentParagraphs = listOf(
                "في القرى الجبلية الجزائرية، لا يخلو بيت في فصل الشتاء من مرطبان زجاجي يجمع بين التين المجفف (الشريحة) وزيت الزيتون البكر. هذا المزيج لم يكن مجرد تحلية تقليدية، بل وصفة غذائية متكاملة تمد الجسم بالطاقة والدفء.",
                "يحتوي التين المجفف على نسبة عالية من الألياف القابلة للذوبان، البوتاسيوم، والكالسيوم، بينما يوفر زيت الزيتون الأحماض الدهنية الأحادية غير المشبعة التي تعزز امتصاص الفيتامينات الذائبة في الدهون.",
                "تناول حبة تين منقوعة في ملعقة صغيرة من زيت الزيتون صباحاً يدعم صحة الجهاز الهضمي، يمد الجسم بمضادات الأكسدة الطبيعية، ويساهم في تقوية المناعة خلال تغيرات الفصول."
            ),
            keyTakeaways = listOf(
                "تآزر غذائي يرفع امتصاص المعادن ومضادات الأكسدة.",
                "مفيد لدعم الهضم وصحة القلب وتزويد الجسم بطاقة مستدامة.",
                "يُحفظ في مكان مظلم ومعتدل الحرارة بعيداً عن الرطوبة."
            ),
            category = ArticleCategory.HEALTH_NUTRITION,
            authorName = "أ. كريمة بوزيدي — أخصائية تغذية",
            readTimeMinutes = 3,
            publishedDate = "15 نوفمبر 2026",
            imageResId = R.drawable.img_hero_grove_1796257938823,
            relatedProductIds = listOf("mix_figs_olive_oil_450g", "oil_kabylie_ev_1l")
        ),
        Article(
            id = "art_algeria_olive_map",
            titleAr = "خريطة أجود أنواع الزيتون في الجزائر: من القبائل إلى الواحات",
            summaryAr = "تعرف على الفروق الدقيقة بين زيتون الشملال في بجاية، السيق في معسكر، والزيبان في بسكرة.",
            contentParagraphs = listOf(
                "تمتلك الجزائر تنوعاً مناخياً وتضاريسياً استثنائياً ينعكس مباشرة على نكهات زيت الزيتون من ولاية إلى أخرى. في منطقة القبائل وجيجل، يسود صنف 'الشملال' و'أزراج' الذي ينتج زيتاً غنياً بالعناصر العطرية الحادة ونسبة عالية من البوليفينول.",
                "أما في الغرب الجزائري، خاصة سهول سيق بمعسكر وتلمسان، فيشتهر زيتون المائدة بحجمه الكبير وقوامه اللحمي المتماسك، مما يجعله الأول وطنياً للتخليل والترقيد بالليمون والأعشاب.",
                "وفي الجنوب والزيبان بولاية بسكرة، تمنح ساعات التشمس الطويلة الزيتون نكهة ناضجة لطيفة ولوناً ذهبياً صافياً يفضله عشاق المذاق الناعم في السلطات والحلويات التقليدية."
            ),
            keyTakeaways = listOf(
                "الشمال الجبلي: نكهة قوية وفلفلية غنية بمضادات الأكسدة.",
                "الغرب (سيق وتلمسان): مثالي لزيتون المائدة الأخضر والأسود.",
                "واحات بسكرة والجنوب: زيت ذهبي ناعم وحموضة منخفضة."
            ),
            category = ArticleCategory.ALGERIAN_HERITAGE,
            authorName = "فريق تحرير زيتون بلادي",
            readTimeMinutes = 4,
            publishedDate = "09 نوفمبر 2026",
            imageResId = R.drawable.img_hero_grove_1796257938823,
            relatedProductIds = listOf("oil_biskra_sahara_1l", "olives_green_lemon_800g")
        ),
        Article(
            id = "art_olive_skincare",
            titleAr = "العناية بالبشرة والشعر بصابون زيت الزيتون والغار الطبيعي",
            summaryAr = "كيف تحمي حاجز البشرة الطبيعي وتستبدل المنظفات الكيميائية بمنتجات الزيتون الحرفية؟",
            contentParagraphs = listOf(
                "تحتوي المنظفات التجارية غالباً على كبريتات قاسية تزيل الدهون الطبيعية الحامية للبشرة، مما يسبب الجفاف والتهيج خاصة في فصل الشتاء. على النقيض تماماً، يتميز الصابون المصنوع على البارد من زيت الزيتون البكر باحتوائه على الغليسرين الطبيعي الناتج عن عملية التصبّن التقليدية.",
                "عند دمج زيت الزيتون مع زيت ورق الغار، نحصل على تركيبة متوازنة تنظف المسام بلطف وتهدئ البشرة الحساسة وتمنحها مرونة ونعومة تدوم طوال اليوم.",
                "للعناية الليلية الإضافية، يكفي تدليك نقطتين من سيروم زيت الزيتون وزهر البرتقال على بشرة رطبة أو على أطراف الشعر قبل النوم للحصول على ترطيب عميق دون ملمس دهني ثقيل."
            ),
            keyTakeaways = listOf(
                "الصابون المصنوع على البارد يحتفظ بالغليسرين المرطب الطبيعي.",
                "خالي من السلفات والبارابين ومناسب للبشرة الحساسة والأطفال.",
                "السكوالان النباتي في زيت الزيتون يمتصه الجلد بسرعة فائقة."
            ),
            category = ArticleCategory.BEAUTY_CARE,
            authorName = "نادية حداد — خبيرة تجميل طبيعي",
            readTimeMinutes = 3,
            publishedDate = "02 نوفمبر 2026",
            imageResId = R.drawable.img_olive_products_1796257939103,
            relatedProductIds = listOf("soap_olive_laurel_pack", "serum_olive_neroli_100ml")
        )
    )
}
