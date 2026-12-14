package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon
import com.squareup.moshi.JsonClass

enum class FishRarity(
    val arabicName: String,
    val color: Color,
    val priceMultiplier: Double,
    val xpBonus: Int
) {
    COMMON("عادي", RarityCommon, 1.0, 6),
    UNCOMMON("غير شائع", RarityUncommon, 1.35, 11),
    RARE("نادر", RarityRare, 1.85, 20),
    EPIC("ملحمي", RarityEpic, 2.6, 35),
    LEGENDARY("أسطوري", RarityLegendary, 4.0, 65)
}

enum class FishShape {
    SLEEK,
    ROUND,
    RAY,
    EEL,
    SHARK,
    PUFFER,
    ANGLER,
    SWORDFISH,
    ORNATE,
    SQUID,
    TUNA,
    LEVIATHAN
}

enum class FishPattern {
    SOLID,
    STRIPED,
    SPOTTED,
    GRADIENT,
    BIOLUMINESCENT,
    GOLDEN
}

data class FishSpecies(
    val id: String,
    val arabicName: String,
    val depthIndex: Int,
    val rarity: FishRarity,
    val shape: FishShape,
    val pattern: FishPattern,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val finColorHex: Long,
    val baseWeightKg: Double,
    val baseLengthCm: Double,
    val basePrice: Int,
    val swimSpeed: Float,
    val description: String
)

enum class KitchenStep(
    val orderIndex: Int,
    val title: String,
    val actionHint: String,
    val valueBoostPercent: Int
) {
    REMOVE_HEAD(0, "إزالة الرأس", "اسحب أو اضغط عند خط الرأس لإزالته بنظافة", 15),
    REMOVE_FINS(1, "إزالة الزعانف", "اضغط على الزعانف لإزالتها بدقة", 15),
    CLEAN_FISH(2, "تنظيف السمكة", "امسح على جسم السمكة لغسلها وتلميعها بالماء", 20),
    SLICE_FISH(3, "تقطيع السمكة", "مرّر إصبعك عبر خطوط التقطيع لعمل شرائح مرتبة", 25),
    PLATE_FOR_SALE(4, "تجهيزها للبيع", "أضف الليمون والأعشاب وقدّمها في طبق فاخر", 25)
}

@JsonClass(generateAdapter = true)
data class CaughtFish(
    val instanceId: String,
    val speciesId: String,
    val weightKg: Double,
    val lengthCm: Double,
    val caughtDepthIndex: Int,
    val baseValue: Int,
    val completedKitchenSteps: Int = 0
) {
    val isFullyPrepared: Boolean
        get() = completedKitchenSteps >= KitchenStep.entries.size

    val currentValue: Int
        get() {
            var boost = 0
            KitchenStep.entries.take(completedKitchenSteps).forEach { boost += it.valueBoostPercent }
            return (baseValue * (1.0 + boost / 100.0)).toInt()
        }

    val maxPreparedValue: Int
        get() {
            val totalBoost = KitchenStep.entries.sumOf { it.valueBoostPercent }
            return (baseValue * (1.0 + totalBoost / 100.0)).toInt()
        }
}

enum class DepthAmbience {
    SUNBEAMS,
    KELP,
    ROCK_REEF,
    CORAL_GLOW,
    CURRENTS,
    WHALE_SILHOUETTE,
    SUNKEN_WRECK,
    VOLCANIC_VENTS,
    TWILIGHT_SPORES,
    PEARL_RUINS,
    BIOLUMINESCENCE,
    CRYSTAL_CAVERNS,
    ABYSSAL_GOLD
}

data class OceanDepthZone(
    val index: Int,
    val arabicName: String,
    val minMeters: Int,
    val maxMeters: Int,
    val requiredDepthUpgradeLevel: Int,
    val topWaterColorHex: Long,
    val bottomWaterColorHex: Long,
    val lightRayColorHex: Long,
    val particleColorHex: Long,
    val priceMultiplier: Double,
    val rockCount: Int,
    val ambience: DepthAmbience,
    val subtitle: String
)

enum class UpgradeType(
    val title: String,
    val description: String,
    val maxLevel: Int
) {
    CATCH_PER_CAST(
        title = "عدد الأسماك في الرمية",
        description = "يزيد عدد الأسماك التي يمكن تعليقها بالصنارة في رمية واحدة",
        maxLevel = 10
    ),
    BUCKET_CAPACITY(
        title = "سعة الدلو",
        description = "يزيد عدد الأسماك التي يتسع لها الدلو داخل القارب",
        maxLevel = 12
    ),
    BOAT_TIER(
        title = "تطوير حجم القارب وشكله",
        description = "يكبّر هيكل القارب ويضيف راداراً ومعدات صيد مرئية",
        maxLevel = 8
    ),
    HEAVY_LIFT(
        title = "رفع الأسماك الثقيلة",
        description = "يزيد أقصى وزن (كجم) تستطيع الصنارة سحبه من الأعماق",
        maxLevel = 12
    ),
    REEL_SPEED(
        title = "سرعة سحب الصنارة",
        description = "يسرّع سحب الصنارة للأعلى عند النقر أو السحب",
        maxLevel = 10
    ),
    MAX_DEPTH(
        title = "أقصى عمق للصيد",
        description = "يفتح أعماقاً بحرية جديدة بأسماك نادرة وأسعار أعلى",
        maxLevel = 14
    ),
    ROD_STRENGTH(
        title = "قوة الصنارة",
        description = "يزيد متانة الخيط ويسمح باصطياد الأسماك النادرة والأسطورية",
        maxLevel = 10
    )
}

enum class BoatStyle {
    WOODEN_ROWBOAT,
    PAINTED_SKIFF,
    SPEED_CUTTER,
    FISHING_YACHT,
    DEEP_TRAWLER,
    ROYAL_GOLDEN_YACHT
}

data class BoatDefinition(
    val id: String,
    val arabicName: String,
    val description: String,
    val style: BoatStyle,
    val hullPrimaryHex: Long,
    val hullSecondaryHex: Long,
    val cabinHex: Long,
    val accentHex: Long,
    val price: Int,
    val scaleFactor: Float,
    val bonusCatchMultiplier: Double,
    val gearDescription: String
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val targetValue: Int,
    val coinReward: Int,
    val xpReward: Int,
    val metricType: AchievementMetric
)

enum class AchievementMetric {
    TOTAL_CAUGHT,
    TOTAL_SOLD,
    KITCHEN_PREPARED,
    UNLOCKED_DEPTHS,
    RARE_OR_HIGHER_CAUGHT,
    LEGENDARY_CAUGHT,
    BOATS_OWNED,
    PLAYER_LEVEL,
    TOTAL_COINS_EARNED
}

data class DailyRewardDay(
    val dayIndex: Int,
    val label: String,
    val coins: Int,
    val xp: Int
)

enum class FishingPhase {
    IDLE,
    CASTING,
    FISHING,
    REELING
}

data class ActiveFishEntity(
    val uid: String,
    val species: FishSpecies,
    val weightKg: Double,
    val lengthCm: Double,
    val xNorm: Float,
    val yNorm: Float,
    val speedX: Float,
    val phaseOffset: Float,
    val isHooked: Boolean = false
)

data class RockObstacle(
    val id: String,
    val xNorm: Float,
    val yNorm: Float,
    val radiusNorm: Float,
    val variant: Int
)

data class FloatingPopup(
    val id: String,
    val text: String,
    val xNorm: Float,
    val yNorm: Float,
    val colorHex: Long,
    val ageSec: Float = 0f
)

data class WaterParticle(
    val xNorm: Float,
    val yNorm: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val colorHex: Long,
    val alpha: Float,
    val ageSec: Float = 0f,
    val maxAgeSec: Float = 1.0f
)

enum class MainDestination(val title: String) {
    FISHING("الصيد"),
    KITCHEN("المطبخ"),
    SHOP("المتجر"),
    REWARDS("المكافآت")
}

@JsonClass(generateAdapter = true)
data class GameSaveState(
    val coins: Int = 120,
    val totalCoinsEarned: Int = 120,
    val level: Int = 1,
    val currentXp: Int = 0,
    val upgradeAttempts: Int = 2,
    val selectedDepthIndex: Int = 0,
    val upgradeLevels: Map<String, Int> = mapOf(
        UpgradeType.CATCH_PER_CAST.name to 1,
        UpgradeType.BUCKET_CAPACITY.name to 1,
        UpgradeType.BOAT_TIER.name to 1,
        UpgradeType.HEAVY_LIFT.name to 1,
        UpgradeType.REEL_SPEED.name to 1,
        UpgradeType.MAX_DEPTH.name to 1,
        UpgradeType.ROD_STRENGTH.name to 1
    ),
    val ownedBoatIds: List<String> = listOf("boat_wooden"),
    val equippedBoatId: String = "boat_wooden",
    val bucketFish: List<CaughtFish> = emptyList(),
    val discoveredSpeciesIds: List<String> = emptyList(),
    val totalFishCaught: Int = 0,
    val totalFishSold: Int = 0,
    val totalKitchenPrepared: Int = 0,
    val rareOrHigherCaught: Int = 0,
    val legendaryCaught: Int = 0,
    val claimedAchievementIds: List<String> = emptyList(),
    val dailyStreakIndex: Int = 0,
    val lastDailyClaimEpochDay: Long = -1L,
    val isMuted: Boolean = false
)
