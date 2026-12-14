package com.example.data

import com.example.model.AchievementDef
import com.example.model.AchievementMetric
import com.example.model.BoatDefinition
import com.example.model.BoatStyle
import com.example.model.DailyRewardDay
import com.example.model.DepthAmbience
import com.example.model.FishPattern
import com.example.model.FishRarity
import com.example.model.FishShape
import com.example.model.FishSpecies
import com.example.model.OceanDepthZone
import com.example.model.UpgradeType
import kotlin.math.pow
import kotlin.math.roundToInt

object GameCatalog {

    val depths: List<OceanDepthZone> = listOf(
        OceanDepthZone(
            index = 0,
            arabicName = "السطح المرجاني",
            minMeters = 0,
            maxMeters = 20,
            requiredDepthUpgradeLevel = 1,
            topWaterColorHex = 0xFF1BC6D8,
            bottomWaterColorHex = 0xFF0E7FA8,
            lightRayColorHex = 0x44B4F8FF,
            particleColorHex = 0x99E0FCFF,
            priceMultiplier = 1.0,
            rockCount = 0,
            ambience = DepthAmbience.SUNBEAMS,
            subtitle = "مياه صافية مشمسة مثالية للبداية"
        ),
        OceanDepthZone(
            index = 1,
            arabicName = "الخليج الأزرق",
            minMeters = 20,
            maxMeters = 45,
            requiredDepthUpgradeLevel = 2,
            topWaterColorHex = 0xFF1499C7,
            bottomWaterColorHex = 0xFF0A5C8C,
            lightRayColorHex = 0x3888E2FF,
            particleColorHex = 0x88BEF4FF,
            priceMultiplier = 1.25,
            rockCount = 0,
            ambience = DepthAmbience.KELP,
            subtitle = "تيارات هادئة وأعشاب بحرية خضراء"
        ),
        OceanDepthZone(
            index = 2,
            arabicName = "حافة الصخور",
            minMeters = 45,
            maxMeters = 80,
            requiredDepthUpgradeLevel = 3,
            topWaterColorHex = 0xFF0E78A8,
            bottomWaterColorHex = 0xFF07426E,
            lightRayColorHex = 0x2E62C4F5,
            particleColorHex = 0x8899D9FF,
            priceMultiplier = 1.55,
            rockCount = 3,
            ambience = DepthAmbience.ROCK_REEF,
            subtitle = "تحذير: تظهر الصخور المرجانية هنا!"
        ),
        OceanDepthZone(
            index = 3,
            arabicName = "كهف الأعشاب",
            minMeters = 80,
            maxMeters = 120,
            requiredDepthUpgradeLevel = 4,
            topWaterColorHex = 0xFF0B6E75,
            bottomWaterColorHex = 0xFF053B45,
            lightRayColorHex = 0x2856DFC4,
            particleColorHex = 0x8887F5DF,
            priceMultiplier = 1.85,
            rockCount = 4,
            ambience = DepthAmbience.KELP,
            subtitle = "غابة أعشاب كثيفة تخفي أسماكاً ثمينة"
        ),
        OceanDepthZone(
            index = 4,
            arabicName = "حديقة المرجان العميقة",
            minMeters = 120,
            maxMeters = 170,
            requiredDepthUpgradeLevel = 5,
            topWaterColorHex = 0xFF28559A,
            bottomWaterColorHex = 0xFF15285C,
            lightRayColorHex = 0x289B87F5,
            particleColorHex = 0x88E3A6FF,
            priceMultiplier = 2.2,
            rockCount = 4,
            ambience = DepthAmbience.CORAL_GLOW,
            subtitle = "شعاب بنفسجية متوهجة وأسماك ملونة"
        ),
        OceanDepthZone(
            index = 5,
            arabicName = "التيار الفيروزي",
            minMeters = 170,
            maxMeters = 230,
            requiredDepthUpgradeLevel = 6,
            topWaterColorHex = 0xFF0A5C7A,
            bottomWaterColorHex = 0xFF042A42,
            lightRayColorHex = 0x2648DBE0,
            particleColorHex = 0x887BF7FA,
            priceMultiplier = 2.6,
            rockCount = 5,
            ambience = DepthAmbience.CURRENTS,
            subtitle = "تيار سريع تعبره الأسماك السريعة"
        ),
        OceanDepthZone(
            index = 6,
            arabicName = "مضيق الحيتان",
            minMeters = 230,
            maxMeters = 300,
            requiredDepthUpgradeLevel = 7,
            topWaterColorHex = 0xFF103E6B,
            bottomWaterColorHex = 0xFF061B3A,
            lightRayColorHex = 0x2268A3E8,
            particleColorHex = 0x8899C2FF,
            priceMultiplier = 3.1,
            rockCount = 5,
            ambience = DepthAmbience.WHALE_SILHOUETTE,
            subtitle = "مياه عميقة تجوبها عمالقة المحيط"
        ),
        OceanDepthZone(
            index = 7,
            arabicName = "حطام السفينة الغارقة",
            minMeters = 300,
            maxMeters = 380,
            requiredDepthUpgradeLevel = 8,
            topWaterColorHex = 0xFF173654,
            bottomWaterColorHex = 0xFF091829,
            lightRayColorHex = 0x24FFD166,
            particleColorHex = 0x99FFE28A,
            priceMultiplier = 3.7,
            rockCount = 6,
            ambience = DepthAmbience.SUNKEN_WRECK,
            subtitle = "بقايا سفينة قديمة مليئة بالكنوز والأسماك"
        ),
        OceanDepthZone(
            index = 8,
            arabicName = "الوادي البركاني",
            minMeters = 380,
            maxMeters = 470,
            requiredDepthUpgradeLevel = 9,
            topWaterColorHex = 0xFF2B2848,
            bottomWaterColorHex = 0xFF180E1E,
            lightRayColorHex = 0x2CFF6B35,
            particleColorHex = 0xAAFF9F5A,
            priceMultiplier = 4.4,
            rockCount = 6,
            ambience = DepthAmbience.VOLCANIC_VENTS,
            subtitle = "فتحات حرارية دافئة وسط الصخور الداكنة"
        ),
        OceanDepthZone(
            index = 9,
            arabicName = "منطقة الشفق السحيق",
            minMeters = 470,
            maxMeters = 580,
            requiredDepthUpgradeLevel = 10,
            topWaterColorHex = 0xFF1D1E4E,
            bottomWaterColorHex = 0xFF0B0B28,
            lightRayColorHex = 0x227B68EE,
            particleColorHex = 0xAAAF9BFF,
            priceMultiplier = 5.2,
            rockCount = 7,
            ambience = DepthAmbience.TWILIGHT_SPORES,
            subtitle = "غسق أزرق غامق تتلألأ فيه الكائنات"
        ),
        OceanDepthZone(
            index = 10,
            arabicName = "قصر اللؤلؤ المفقود",
            minMeters = 580,
            maxMeters = 700,
            requiredDepthUpgradeLevel = 11,
            topWaterColorHex = 0xFF153854,
            bottomWaterColorHex = 0xFF071628,
            lightRayColorHex = 0x28A8FFF9,
            particleColorHex = 0xAAFFF0D6,
            priceMultiplier = 6.2,
            rockCount = 7,
            ambience = DepthAmbience.PEARL_RUINS,
            subtitle = "أطلال مرمرية تسبح بينها أسماك نفيسة"
        ),
        OceanDepthZone(
            index = 11,
            arabicName = "هاوية الظلام المضيء",
            minMeters = 700,
            maxMeters = 850,
            requiredDepthUpgradeLevel = 12,
            topWaterColorHex = 0xFF0C162D,
            bottomWaterColorHex = 0xFF040712,
            lightRayColorHex = 0x2200F5D4,
            particleColorHex = 0xBB38FFEA,
            priceMultiplier = 7.4,
            rockCount = 8,
            ambience = DepthAmbience.BIOLUMINESCENCE,
            subtitle = "ظلام دامس تضيئه أسماك النيون العميقة"
        ),
        OceanDepthZone(
            index = 12,
            arabicName = "صدع الكريستال",
            minMeters = 850,
            maxMeters = 1050,
            requiredDepthUpgradeLevel = 13,
            topWaterColorHex = 0xFF0D2149,
            bottomWaterColorHex = 0xFF040B21,
            lightRayColorHex = 0x2C56E6F2,
            particleColorHex = 0xBB89F4FF,
            priceMultiplier = 8.8,
            rockCount = 8,
            ambience = DepthAmbience.CRYSTAL_CAVERNS,
            subtitle = "كهوف بلورية زرقاء تخفي مخلوقات ملحمية"
        ),
        OceanDepthZone(
            index = 13,
            arabicName = "خندق الأسطورة",
            minMeters = 1050,
            maxMeters = 1300,
            requiredDepthUpgradeLevel = 14,
            topWaterColorHex = 0xFF121226,
            bottomWaterColorHex = 0xFF02030A,
            lightRayColorHex = 0x30FFB703,
            particleColorHex = 0xCCFFD166,
            priceMultiplier = 11.0,
            rockCount = 9,
            ambience = DepthAmbience.ABYSSAL_GOLD,
            subtitle = "أعمق نقطة في المحيط حيث تسكن الأساطير!"
        )
    )

    val fishSpecies: List<FishSpecies> = listOf(
        // Depth 0 - السطح المرجاني (3 species)
        FishSpecies(
            id = "sardine", arabicName = "سردين فضي", depthIndex = 0,
            rarity = FishRarity.COMMON, shape = FishShape.SLEEK, pattern = FishPattern.GRADIENT,
            primaryColorHex = 0xFFB8D8E8, secondaryColorHex = 0xFFE8F6FF, finColorHex = 0xFF7CA7C4,
            baseWeightKg = 0.4, baseLengthCm = 18.0, basePrice = 16, swimSpeed = 0.24f,
            description = "سمكة صغيرة سريعة تعيش قرب سطح البحر"
        ),
        FishSpecies(
            id = "clownfish", arabicName = "سمكة المهرج", depthIndex = 0,
            rarity = FishRarity.UNCOMMON, shape = FishShape.ROUND, pattern = FishPattern.STRIPED,
            primaryColorHex = 0xFFFF6D00, secondaryColorHex = 0xFFFFFFFF, finColorHex = 0xFF1E1E24,
            baseWeightKg = 0.6, baseLengthCm = 14.0, basePrice = 24, swimSpeed = 0.20f,
            description = "سمكة برتقالية مخططة بالأبيض تحب المرجان"
        ),
        FishSpecies(
            id = "red_mullet", arabicName = "سلطان إبراهيم", depthIndex = 0,
            rarity = FishRarity.RARE, shape = FishShape.SLEEK, pattern = FishPattern.GOLDEN,
            primaryColorHex = 0xFFFF595E, secondaryColorHex = 0xFFFFCA3A, finColorHex = 0xFFFF924C,
            baseWeightKg = 1.2, baseLengthCm = 28.0, basePrice = 38, swimSpeed = 0.26f,
            description = "سمكة مرجانية حمراء وذهبية مرغوبة في المطبخ"
        ),

        // Depth 1 - الخليج الأزرق (3 species)
        FishSpecies(
            id = "mackerel", arabicName = "ماكريل مخطط", depthIndex = 1,
            rarity = FishRarity.COMMON, shape = FishShape.TUNA, pattern = FishPattern.STRIPED,
            primaryColorHex = 0xFF2B6CB0, secondaryColorHex = 0xFFD9F0FF, finColorHex = 0xFF4299E1,
            baseWeightKg = 1.5, baseLengthCm = 35.0, basePrice = 32, swimSpeed = 0.30f,
            description = "سباحة ماهرة بخطوط زرقاء لامعة"
        ),
        FishSpecies(
            id = "sea_bream", arabicName = "دنيس الخليج", depthIndex = 1,
            rarity = FishRarity.UNCOMMON, shape = FishShape.ROUND, pattern = FishPattern.GRADIENT,
            primaryColorHex = 0xFF7FA8C9, secondaryColorHex = 0xFFF2F7FA, finColorHex = 0xFFFFB703,
            baseWeightKg = 2.4, baseLengthCm = 38.0, basePrice = 48, swimSpeed = 0.22f,
            description = "سمكة فضية ذات لمعة ذهبية بين العينين"
        ),
        FishSpecies(
            id = "blue_tang", arabicName = "تانغ أزرق ملكي", depthIndex = 1,
            rarity = FishRarity.RARE, shape = FishShape.ORNATE, pattern = FishPattern.STRIPED,
            primaryColorHex = 0xFF0077FF, secondaryColorHex = 0xFF0B132B, finColorHex = 0xFFFFD60A,
            baseWeightKg = 1.8, baseLengthCm = 26.0, basePrice = 62, swimSpeed = 0.25f,
            description = "سمكة زرقاء زاهية بذيل أصفر مشرق"
        ),

        // Depth 2 - حافة الصخور (3 species)
        FishSpecies(
            id = "rock_grouper", arabicName = "هامور الصخور", depthIndex = 2,
            rarity = FishRarity.COMMON, shape = FishShape.ROUND, pattern = FishPattern.SPOTTED,
            primaryColorHex = 0xFF8D6E63, secondaryColorHex = 0xFFD7CCC8, finColorHex = 0xFF5D4037,
            baseWeightKg = 4.2, baseLengthCm = 52.0, basePrice = 60, swimSpeed = 0.17f,
            description = "يختبئ قرب الحواف الصخرية ويتميز بلحمه اللذيذ"
        ),
        FishSpecies(
            id = "puffer_reef", arabicName = "السمكة المنتفخة", depthIndex = 2,
            rarity = FishRarity.UNCOMMON, shape = FishShape.PUFFER, pattern = FishPattern.SPOTTED,
            primaryColorHex = 0xFFF4D35E, secondaryColorHex = 0xFFFFF8E1, finColorHex = 0xFFEE964B,
            baseWeightKg = 2.1, baseLengthCm = 30.0, basePrice = 74, swimSpeed = 0.16f,
            description = "سمكة مستديرة لطيفة منقطة بنقاط بنية"
        ),
        FishSpecies(
            id = "lionfish", arabicName = "سمكة الأسد المرجانية", depthIndex = 2,
            rarity = FishRarity.RARE, shape = FishShape.ORNATE, pattern = FishPattern.STRIPED,
            primaryColorHex = 0xFFD62828, secondaryColorHex = 0xFFFFF1E6, finColorHex = 0xFFF77F00,
            baseWeightKg = 2.8, baseLengthCm = 36.0, basePrice = 96, swimSpeed = 0.19f,
            description = "زعانف مروحية مهيبة وخطوط حمراء وبيضاء"
        ),

        // Depth 3 - كهف الأعشاب (3 species)
        FishSpecies(
            id = "kelp_bass", arabicName = "قاروص الأعشاب", depthIndex = 3,
            rarity = FishRarity.COMMON, shape = FishShape.SLEEK, pattern = FishPattern.SPOTTED,
            primaryColorHex = 0xFF388E3C, secondaryColorHex = 0xFFC8E6C9, finColorHex = 0xFF1B5E20,
            baseWeightKg = 4.8, baseLengthCm = 56.0, basePrice = 84, swimSpeed = 0.23f,
            description = "يموّه نفسه بلون الأعشاب البحرية الخضراء"
        ),
        FishSpecies(
            id = "moray_eel", arabicName = "ثعبان الموراي الأخضر", depthIndex = 3,
            rarity = FishRarity.UNCOMMON, shape = FishShape.EEL, pattern = FishPattern.SPOTTED,
            primaryColorHex = 0xFF52B788, secondaryColorHex = 0xFF1B4332, finColorHex = 0xFF95D5B2,
            baseWeightKg = 6.5, baseLengthCm = 115.0, basePrice = 112, swimSpeed = 0.27f,
            description = "ينساب برشاقة بين الصخور والطحالب"
        ),
        FishSpecies(
            id = "leafy_dragon", arabicName = "تنين البحر الورقي", depthIndex = 3,
            rarity = FishRarity.EPIC, shape = FishShape.ORNATE, pattern = FishPattern.GRADIENT,
            primaryColorHex = 0xFF80ED99, secondaryColorHex = 0xFFFFD166, finColorHex = 0xFF38A3A5,
            baseWeightKg = 3.2, baseLengthCm = 42.0, basePrice = 165, swimSpeed = 0.15f,
            description = "مخلوق نادر مزخرف بزعانف تشبه الأوراق"
        ),

        // Depth 4 - حديقة المرجان العميقة (3 species)
        FishSpecies(
            id = "parrotfish", arabicName = "حريد قوس قزح", depthIndex = 4,
            rarity = FishRarity.COMMON, shape = FishShape.ROUND, pattern = FishPattern.GRADIENT,
            primaryColorHex = 0xFF00BBF9, secondaryColorHex = 0xFFF15BB5, finColorHex = 0xFFFEE440,
            baseWeightKg = 5.6, baseLengthCm = 55.0, basePrice = 115, swimSpeed = 0.22f,
            description = "ألوان زاهية متدرجة بين الفيروزي والوردي"
        ),
        FishSpecies(
            id = "royal_angelfish", arabicName = "ملاك المرجان الملكي", depthIndex = 4,
            rarity = FishRarity.RARE, shape = FishShape.ORNATE, pattern = FishPattern.STRIPED,
            primaryColorHex = 0xFF7209B7, secondaryColorHex = 0xFFFFBE0B, finColorHex = 0xFF4CC9F0,
            baseWeightKg = 4.4, baseLengthCm = 44.0, basePrice = 158, swimSpeed = 0.21f,
            description = "سمكة ملكية بنفسجية مخططة بالذهب"
        ),
        FishSpecies(
            id = "spotted_ray", arabicName = "شيطان البحر المنقط", depthIndex = 4,
            rarity = FishRarity.EPIC, shape = FishShape.RAY, pattern = FishPattern.SPOTTED,
            primaryColorHex = 0xFF274C77, secondaryColorHex = 0xFFE7ECEF, finColorHex = 0xFF6096BA,
            baseWeightKg = 14.0, baseLengthCm = 110.0, basePrice = 230, swimSpeed = 0.18f,
            description = "يحلق بأجنحته العريضة كالطائر تحت الماء"
        ),

        // Depth 5 - التيار الفيروزي (3 species)
        FishSpecies(
            id = "barracuda", arabicName = "باراكودا الفضة", depthIndex = 5,
            rarity = FishRarity.UNCOMMON, shape = FishShape.SWORDFISH, pattern = FishPattern.STRIPED,
            primaryColorHex = 0xFF90E0EF, secondaryColorHex = 0xFF03045E, finColorHex = 0xFF00B4D8,
            baseWeightKg = 12.5, baseLengthCm = 130.0, basePrice = 175, swimSpeed = 0.36f,
            description = "صيادة سريعة تنطلق كالسهم في التيار"
        ),
        FishSpecies(
            id = "yellowfin_tuna", arabicName = "تونة الزعنفة الصفراء", depthIndex = 5,
            rarity = FishRarity.RARE, shape = FishShape.TUNA, pattern = FishPattern.GRADIENT,
            primaryColorHex = 0xFF1D3557, secondaryColorHex = 0xFFF1FAEE, finColorHex = 0xFFFFD60A,
            baseWeightKg = 24.0, baseLengthCm = 145.0, basePrice = 250, swimSpeed = 0.34f,
            description = "سمكة قوية فاخرة ذات قيمة عالية في المطاعم"
        ),
        FishSpecies(
            id = "blue_marlin", arabicName = "مارلن أزرق", depthIndex = 5,
            rarity = FishRarity.EPIC, shape = FishShape.SWORDFISH, pattern = FishPattern.GRADIENT,
            primaryColorHex = 0xFF023E8A, secondaryColorHex = 0xFF90E0EF, finColorHex = 0xFF48CAE4,
            baseWeightKg = 38.0, baseLengthCm = 210.0, basePrice = 340, swimSpeed = 0.32f,
            description = "بطل السباق البحري بمنقاره الطويل"
        ),

        // Depth 6 - مضيق الحيتان (3 species)
        FishSpecies(
            id = "hammerhead", arabicName = "قرش المطرقة", depthIndex = 6,
            rarity = FishRarity.RARE, shape = FishShape.SHARK, pattern = FishPattern.SOLID,
            primaryColorHex = 0xFF5C6B73, secondaryColorHex = 0xFFE0FBFC, finColorHex = 0xFF3D5A80,
            baseWeightKg = 45.0, baseLengthCm = 220.0, basePrice = 320, swimSpeed = 0.25f,
            description = "قرش مهيب يجوب المضائق العميقة"
        ),
        FishSpecies(
            id = "sunfish", arabicName = "سمكة الشمس العملاقة", depthIndex = 6,
            rarity = FishRarity.EPIC, shape = FishShape.ROUND, pattern = FishPattern.GRADIENT,
            primaryColorHex = 0xFF6D597A, secondaryColorHex = 0xFFE56B6F, finColorHex = 0xFFB56576,
            baseWeightKg = 68.0, baseLengthCm = 175.0, basePrice = 410, swimSpeed = 0.14f,
            description = "سمكة دائرية ضخمة هادئة الطباع"
        ),
        FishSpecies(
            id = "beluga_mini", arabicName = "حوت الأوركا القزم", depthIndex = 6,
            rarity = FishRarity.LEGENDARY, shape = FishShape.LEVIATHAN, pattern = FishPattern.STRIPED,
            primaryColorHex = 0xFF14213D, secondaryColorHex = 0xFFFFFFFF, finColorHex = 0xFF00B4D8,
            baseWeightKg = 95.0, baseLengthCm = 260.0, basePrice = 620, swimSpeed = 0.22f,
            description = "نجم المضيق الأسود والأبيض الأسطوري"
        ),

        // Depth 7 - حطام السفينة الغارقة (2 species)
        FishSpecies(
            id = "treasure_koi", arabicName = "هامور الكنز الذهبي", depthIndex = 7,
            rarity = FishRarity.RARE, shape = FishShape.ROUND, pattern = FishPattern.GOLDEN,
            primaryColorHex = 0xFFFFB703, secondaryColorHex = 0xFFFFF3B0, finColorHex = 0xFFFB8500,
            baseWeightKg = 32.0, baseLengthCm = 95.0, basePrice = 420, swimSpeed = 0.20f,
            description = "يتلألأ كالسبائك الذهبية بين حطام السفينة"
        ),
        FishSpecies(
            id = "phantom_squid", arabicName = "حبار القبطان الشبح", depthIndex = 7,
            rarity = FishRarity.EPIC, shape = FishShape.SQUID, pattern = FishPattern.BIOLUMINESCENT,
            primaryColorHex = 0xFF9D4EDD, secondaryColorHex = 0xFFE0AAFF, finColorHex = 0xFF56CFE1,
            baseWeightKg = 42.0, baseLengthCm = 150.0, basePrice = 520, swimSpeed = 0.26f,
            description = "حبار متوهج يحرس صناديق السفينة الغارقة"
        ),

        // Depth 8 - الوادي البركاني (2 species)
        FishSpecies(
            id = "magma_snapper", arabicName = "نهاش الحمم البركانية", depthIndex = 8,
            rarity = FishRarity.RARE, shape = FishShape.TUNA, pattern = FishPattern.GRADIENT,
            primaryColorHex = 0xFFD00000, secondaryColorHex = 0xFFFFBA08, finColorHex = 0xFFE85D04,
            baseWeightKg = 54.0, baseLengthCm = 120.0, basePrice = 540, swimSpeed = 0.24f,
            description = "حراشفه المتوهجة تشبه الجمر المشتعل"
        ),
        FishSpecies(
            id = "volcanic_eel", arabicName = "تنين الحمم الأفعواني", depthIndex = 8,
            rarity = FishRarity.EPIC, shape = FishShape.EEL, pattern = FishPattern.BIOLUMINESCENT,
            primaryColorHex = 0xFF6A040F, secondaryColorHex = 0xFFFAA307, finColorHex = 0xFFDC2F02,
            baseWeightKg = 72.0, baseLengthCm = 240.0, basePrice = 690, swimSpeed = 0.28f,
            description = "يعيش قرب الينابيع الحرارية الملتهبة"
        ),

        // Depth 9 - منطقة الشفق السحيق (2 species)
        FishSpecies(
            id = "oarfish", arabicName = "سمكة المجداف الملكية", depthIndex = 9,
            rarity = FishRarity.EPIC, shape = FishShape.EEL, pattern = FishPattern.STRIPED,
            primaryColorHex = 0xFFA2D2FF, secondaryColorHex = 0xFFFFFFFF, finColorHex = 0xFFFF006E,
            baseWeightKg = 88.0, baseLengthCm = 320.0, basePrice = 790, swimSpeed = 0.21f,
            description = "شريط فضي طويل بزعانف قرمزية مدهشة"
        ),
        FishSpecies(
            id = "twilight_manta", arabicName = "مانتا الشفق البنفسجية", depthIndex = 9,
            rarity = FishRarity.LEGENDARY, shape = FishShape.RAY, pattern = FishPattern.BIOLUMINESCENT,
            primaryColorHex = 0xFF5A189A, secondaryColorHex = 0xFF72EFDD, finColorHex = 0xFFC77DFF,
            baseWeightKg = 125.0, baseLengthCm = 260.0, basePrice = 1050, swimSpeed = 0.20f,
            description = "تحلق في الشفق بوهج أزرق سماوي ساحر"
        ),

        // Depth 10 - قصر اللؤلؤ المفقود (2 species)
        FishSpecies(
            id = "pearl_empress", arabicName = "أميرة اللؤلؤ", depthIndex = 10,
            rarity = FishRarity.RARE, shape = FishShape.ORNATE, pattern = FishPattern.GRADIENT,
            primaryColorHex = 0xFFF8EDEB, secondaryColorHex = 0xFF80FFDB, finColorHex = 0xFFFFB5A7,
            baseWeightKg = 64.0, baseLengthCm = 110.0, basePrice = 890, swimSpeed = 0.23f,
            description = "تلمع كالصدف اللؤلؤي النادر"
        ),
        FishSpecies(
            id = "crown_sturgeon", arabicName = "حفش القصر المتوّج", depthIndex = 10,
            rarity = FishRarity.EPIC, shape = FishShape.SHARK, pattern = FishPattern.GOLDEN,
            primaryColorHex = 0xFF4CC9F0, secondaryColorHex = 0xFFFFD166, finColorHex = 0xFFF72585,
            baseWeightKg = 140.0, baseLengthCm = 230.0, basePrice = 1150, swimSpeed = 0.22f,
            description = "سمكة ملكية نادرة تحمل بريق اللؤلؤ"
        ),

        // Depth 11 - هاوية الظلام المضيء (2 species)
        FishSpecies(
            id = "angler_abyss", arabicName = "أبو الشص المضيء", depthIndex = 11,
            rarity = FishRarity.EPIC, shape = FishShape.ANGLER, pattern = FishPattern.BIOLUMINESCENT,
            primaryColorHex = 0xFF1D2D44, secondaryColorHex = 0xFF00F5D4, finColorHex = 0xFF3E5C76,
            baseWeightKg = 110.0, baseLengthCm = 140.0, basePrice = 1280, swimSpeed = 0.17f,
            description = "تحمل مصباحاً فيروزي اللون في ظلام الأعماق"
        ),
        FishSpecies(
            id = "neon_squid", arabicName = "كراكن النيون الصغير", depthIndex = 11,
            rarity = FishRarity.LEGENDARY, shape = FishShape.SQUID, pattern = FishPattern.BIOLUMINESCENT,
            primaryColorHex = 0xFF00BBF9, secondaryColorHex = 0xFF00F5D4, finColorHex = 0xFFF15BB5,
            baseWeightKg = 185.0, baseLengthCm = 290.0, basePrice = 1650, swimSpeed = 0.25f,
            description = "مخلوق مضيء يشع بألوان النيون المبهرة"
        ),

        // Depth 12 - صدع الكريستال (2 species)
        FishSpecies(
            id = "sapphire_sword", arabicName = "أبو سيف الكريستالي", depthIndex = 12,
            rarity = FishRarity.EPIC, shape = FishShape.SWORDFISH, pattern = FishPattern.BIOLUMINESCENT,
            primaryColorHex = 0xFF0077B6, secondaryColorHex = 0xFFCAF0F8, finColorHex = 0xFF00F5D4,
            baseWeightKg = 210.0, baseLengthCm = 300.0, basePrice = 1780, swimSpeed = 0.35f,
            description = "سيفه يلمع كالألماس الأزرق الصافي"
        ),
        FishSpecies(
            id = "crystal_leviathan", arabicName = "حارس الكريستال", depthIndex = 12,
            rarity = FishRarity.LEGENDARY, shape = FishShape.LEVIATHAN, pattern = FishPattern.BIOLUMINESCENT,
            primaryColorHex = 0xFF4361EE, secondaryColorHex = 0xFF80FFDB, finColorHex = 0xFF4CC9F0,
            baseWeightKg = 290.0, baseLengthCm = 360.0, basePrice = 2350, swimSpeed = 0.21f,
            description = "عملاق بلوري لا يظهر إلا لأمهر الصيادين"
        ),

        // Depth 13 - خندق الأسطورة (3 species -> Total = 36 species!)
        FishSpecies(
            id = "abyss_shark", arabicName = "قرش الهاوية المدرع", depthIndex = 13,
            rarity = FishRarity.EPIC, shape = FishShape.SHARK, pattern = FishPattern.BIOLUMINESCENT,
            primaryColorHex = 0xFF2B2D42, secondaryColorHex = 0xFFFFB703, finColorHex = 0xFFEF233C,
            baseWeightKg = 340.0, baseLengthCm = 380.0, basePrice = 2600, swimSpeed = 0.27f,
            description = "مفترس أسطوري بدرع ذهبي وحراشف صلبة"
        ),
        FishSpecies(
            id = "golden_dragon_fish", arabicName = "تنين البحر الذهبي", depthIndex = 13,
            rarity = FishRarity.LEGENDARY, shape = FishShape.EEL, pattern = FishPattern.GOLDEN,
            primaryColorHex = 0xFFFFB703, secondaryColorHex = 0xFFFFEA00, finColorHex = 0xFFFB8500,
            baseWeightKg = 410.0, baseLengthCm = 440.0, basePrice = 3400, swimSpeed = 0.26f,
            description = "تنين ذهبي نقي يجلب الثروة والهيبة"
        ),
        FishSpecies(
            id = "king_leviathan", arabicName = "ملك الأعماق الأسطوري", depthIndex = 13,
            rarity = FishRarity.LEGENDARY, shape = FishShape.LEVIATHAN, pattern = FishPattern.GOLDEN,
            primaryColorHex = 0xFF10002B, secondaryColorHex = 0xFFFFD166, finColorHex = 0xFF00F5D4,
            baseWeightKg = 520.0, baseLengthCm = 520.0, basePrice = 4800, swimSpeed = 0.20f,
            description = "أندر مخلوق في المحيط بأكمله — تاج ملك الصيد!"
        )
    )

    val boats: List<BoatDefinition> = listOf(
        BoatDefinition(
            id = "boat_wooden",
            arabicName = "قارب الصياد الخشبي",
            description = "قارب خشبي تقليدي خفيف مثالي لبداية رحلة الصيد",
            style = BoatStyle.WOODEN_ROWBOAT,
            hullPrimaryHex = 0xFF8D5524,
            hullSecondaryHex = 0xFFC68642,
            cabinHex = 0xFF5C3415,
            accentHex = 0xFFE0AC69,
            price = 0,
            scaleFactor = 1.0f,
            bonusCatchMultiplier = 1.0,
            gearDescription = "مجداف خشبي + حامل صنارة أساسي"
        ),
        BoatDefinition(
            id = "boat_skiff",
            arabicName = "زورق الخليج الفيروزي",
            description = "قارب مطلي بألوان بحرية زاهية مع مقعد مريح ومظلة خفيفة",
            style = BoatStyle.PAINTED_SKIFF,
            hullPrimaryHex = 0xFF0077B6,
            hullSecondaryHex = 0xFFFFFFFF,
            cabinHex = 0xFF023E8A,
            accentHex = 0xFFFFB703,
            price = 350,
            scaleFactor = 1.08f,
            bonusCatchMultiplier = 1.08,
            gearDescription = "مظلة شمسية + صندوق تبريد للأسماك"
        ),
        BoatDefinition(
            id = "boat_cutter",
            arabicName = "قارب الموج السريع",
            description = "هيكل انسيابي سريع مزود بمحرك خارجي وكشاف أمامي",
            style = BoatStyle.SPEED_CUTTER,
            hullPrimaryHex = 0xFFD62828,
            hullSecondaryHex = 0xFFF8F9FA,
            cabinHex = 0xFF2B2D42,
            accentHex = 0xFF4CC9F0,
            price = 1100,
            scaleFactor = 1.15f,
            bonusCatchMultiplier = 1.15,
            gearDescription = "محرك مزدوج + رادار أعماق مدمج"
        ),
        BoatDefinition(
            id = "boat_yacht",
            arabicName = "يخت المرجان الأنيق",
            description = "يخت صيد فاخر بمقصورة زجاجية وبكرة رفع كهربائية",
            style = BoatStyle.FISHING_YACHT,
            hullPrimaryHex = 0xFFF1FAEE,
            hullSecondaryHex = 0xFF1D3557,
            cabinHex = 0xFF457B9D,
            accentHex = 0xFFE63946,
            price = 3200,
            scaleFactor = 1.24f,
            bonusCatchMultiplier = 1.25,
            gearDescription = "مقصورة قيادة + بكرة كهربائية + كشافات LED"
        ),
        BoatDefinition(
            id = "boat_trawler",
            arabicName = "سفينة صيد الأعماق",
            description = "سفينة فولاذية مجهزة برافعة ثقيلة لأعتى وحوش الأعماق",
            style = BoatStyle.DEEP_TRAWLER,
            hullPrimaryHex = 0xFF264653,
            hullSecondaryHex = 0xFFE76F51,
            cabinHex = 0xFFE9C46A,
            accentHex = 0xFF2A9D8F,
            price = 8500,
            scaleFactor = 1.34f,
            bonusCatchMultiplier = 1.4,
            gearDescription = "رافعة هيدروليكية + سونار أعماق + أضواء كاشفة"
        ),
        BoatDefinition(
            id = "boat_royal",
            arabicName = "يخت ملك الصيد الذهبي",
            description = "أفخم سفينة في البحار بتفاصيل ذهبية وبنية عملاقة",
            style = BoatStyle.ROYAL_GOLDEN_YACHT,
            hullPrimaryHex = 0xFF14213D,
            hullSecondaryHex = 0xFFFFB703,
            cabinHex = 0xFFFCA311,
            accentHex = 0xFF00F5D4,
            price = 22000,
            scaleFactor = 1.45f,
            bonusCatchMultiplier = 1.65,
            gearDescription = "تجهيزات ملكية كاملة + رادار ذهبي + حوض حفظ فائق"
        )
    )

    val dailyRewards: List<DailyRewardDay> = listOf(
        DailyRewardDay(0, "اليوم 1", coins = 120, xp = 25),
        DailyRewardDay(1, "اليوم 2", coins = 200, xp = 40),
        DailyRewardDay(2, "اليوم 3", coins = 320, xp = 60),
        DailyRewardDay(3, "اليوم 4", coins = 480, xp = 85),
        DailyRewardDay(4, "اليوم 5", coins = 700, xp = 120),
        DailyRewardDay(5, "اليوم 6", coins = 1000, xp = 160),
        DailyRewardDay(6, "اليوم 7", coins = 1800, xp = 260)
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("ach_first_catch", "أول صيد", "اصطد أول 3 أسماك من البحر", 3, 100, 30, AchievementMetric.TOTAL_CAUGHT),
        AchievementDef("ach_catch_25", "صياد نشيط", "اصطد 25 سمكة إجمالاً", 25, 320, 75, AchievementMetric.TOTAL_CAUGHT),
        AchievementDef("ach_catch_100", "خبير الشواطئ", "اصطد 100 سمكة إجمالاً", 100, 950, 180, AchievementMetric.TOTAL_CAUGHT),
        AchievementDef("ach_sell_20", "تاجر الميناء", "بع 20 سمكة في الميناء أو المطبخ", 20, 280, 65, AchievementMetric.TOTAL_SOLD),
        AchievementDef("ach_kitchen_5", "طاهي المطبخ", "جهّز 5 أسماك بالكامل في المطبخ", 5, 300, 80, AchievementMetric.KITCHEN_PREPARED),
        AchievementDef("ach_kitchen_20", "شيف البحار", "جهّز 20 سمكة بالكامل في المطبخ", 20, 900, 200, AchievementMetric.KITCHEN_PREPARED),
        AchievementDef("ach_depths_5", "مستكشف الأعماق", "افتح 5 أعماق بحرية مختلفة", 5, 500, 110, AchievementMetric.UNLOCKED_DEPTHS),
        AchievementDef("ach_depths_12", "غواص الهاوية", "افتح 12 عمقاً بحرياً", 12, 2200, 350, AchievementMetric.UNLOCKED_DEPTHS),
        AchievementDef("ach_rare_10", "صائد النوادر", "اصطد 10 أسماك نادرة أو أعلى", 10, 650, 140, AchievementMetric.RARE_OR_HIGHER_CAUGHT),
        AchievementDef("ach_legend_3", "صائد الأساطير", "اصطد 3 أسماك أسطورية", 3, 2500, 420, AchievementMetric.LEGENDARY_CAUGHT),
        AchievementDef("ach_boats_3", "قبطان الأسطول", "امتلك 3 قوارب مختلفة", 3, 750, 150, AchievementMetric.BOATS_OWNED),
        AchievementDef("ach_level_10", "أسطورة الصيد", "وصل إلى المستوى 10", 10, 1500, 300, AchievementMetric.PLAYER_LEVEL)
    )

    fun xpRequiredForLevel(level: Int): Int {
        return 45 + (level - 1) * 35
    }

    fun getMaxCatchPerCast(level: Int): Int = level.coerceIn(1, 10)

    fun getBucketCapacity(level: Int): Int {
        // Starts at 3 fish ONLY as specified!
        val capacities = listOf(3, 5, 7, 10, 13, 17, 21, 26, 32, 38, 45, 55)
        return capacities[(level - 1).coerceIn(0, capacities.lastIndex)]
    }

    fun getBoatVisualTier(level: Int): Int = level.coerceIn(1, 8)

    fun getLiftCapacityKg(level: Int): Double {
        val weights = listOf(5.0, 12.0, 22.0, 38.0, 65.0, 105.0, 160.0, 240.0, 350.0, 480.0, 650.0, 900.0)
        return weights[(level - 1).coerceIn(0, weights.lastIndex)]
    }

    fun getReelSpeedMultiplier(level: Int): Float {
        return 1.0f + (level - 1) * 0.25f
    }

    fun getMaxUnlockedDepthCount(level: Int): Int = level.coerceIn(1, depths.size)

    fun getRodStrength(level: Int): Int = level.coerceIn(1, 10)

    fun getUpgradePrice(type: UpgradeType, currentLevel: Int): Int {
        val base = when (type) {
            UpgradeType.CATCH_PER_CAST -> 90
            UpgradeType.BUCKET_CAPACITY -> 75
            UpgradeType.BOAT_TIER -> 130
            UpgradeType.HEAVY_LIFT -> 85
            UpgradeType.REEL_SPEED -> 80
            UpgradeType.MAX_DEPTH -> 110
            UpgradeType.ROD_STRENGTH -> 100
        }
        return (base * 1.58.pow((currentLevel - 1).toDouble())).roundToInt()
    }

    fun formatUpgradeStat(type: UpgradeType, level: Int): String = when (type) {
        UpgradeType.CATCH_PER_CAST -> "${getMaxCatchPerCast(level)} سمكة"
        UpgradeType.BUCKET_CAPACITY -> "${getBucketCapacity(level)} سمكة"
        UpgradeType.BOAT_TIER -> "تجهيز مستوى ${getBoatVisualTier(level)}"
        UpgradeType.HEAVY_LIFT -> "${getLiftCapacityKg(level).toInt()} كجم"
        UpgradeType.REEL_SPEED -> "${String.format("%.2f", getReelSpeedMultiplier(level))}x"
        UpgradeType.MAX_DEPTH -> {
            val zone = depths[(getMaxUnlockedDepthCount(level) - 1).coerceIn(0, depths.lastIndex)]
            "حتى ${zone.maxMeters}م (${zone.arabicName})"
        }
        UpgradeType.ROD_STRENGTH -> "قوة ${getRodStrength(level)}"
    }

    fun speciesForDepth(depthIndex: Int): List<FishSpecies> {
        val primary = fishSpecies.filter { it.depthIndex == depthIndex }
        val adjacent = if (depthIndex > 0) {
            fishSpecies.filter { it.depthIndex == depthIndex - 1 }.take(1)
        } else emptyList()
        return primary + adjacent
    }

    fun speciesById(id: String): FishSpecies =
        fishSpecies.firstOrNull { it.id == id } ?: fishSpecies.first()

    fun boatById(id: String): BoatDefinition =
        boats.firstOrNull { it.id == id } ?: boats.first()

    fun calculateFishPrice(
        species: FishSpecies,
        weightKg: Double,
        lengthCm: Double,
        depthIndex: Int,
        boatMultiplier: Double
    ): Int {
        val depthMult = depths.getOrNull(depthIndex)?.priceMultiplier ?: 1.0
        val weightRatio = (weightKg / species.baseWeightKg).coerceIn(0.7, 1.6)
        val lengthRatio = (lengthCm / species.baseLengthCm).coerceIn(0.8, 1.4)
        val raw = species.basePrice *
            (0.65 + 0.35 * weightRatio) *
            (0.8 + 0.2 * lengthRatio) *
            (1.0 + (depthMult - 1.0) * 0.22) *
            boatMultiplier
        return raw.roundToInt().coerceAtLeast(10)
    }
}
