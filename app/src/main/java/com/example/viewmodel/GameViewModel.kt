package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.GameCatalog
import com.example.data.GameRepository
import com.example.model.AchievementDef
import com.example.model.AchievementMetric
import com.example.model.ActiveFishEntity
import com.example.model.CaughtFish
import com.example.model.FishRarity
import com.example.model.FishSpecies
import com.example.model.FishingPhase
import com.example.model.FloatingPopup
import com.example.model.GameSaveState
import com.example.model.KitchenStep
import com.example.model.MainDestination
import com.example.model.OceanDepthZone
import com.example.model.RockObstacle
import com.example.model.UpgradeType
import com.example.model.WaterParticle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random

data class FishingUiState(
    val save: GameSaveState = GameSaveState(),
    val isLoaded: Boolean = false,
    val currentTab: MainDestination = MainDestination.FISHING,
    val fishingPhase: FishingPhase = FishingPhase.IDLE,
    val hookXNorm: Float = 0.50f,
    val hookYNorm: Float = 0.0f,
    val activeFish: List<ActiveFishEntity> = emptyList(),
    val rocks: List<RockObstacle> = emptyList(),
    val popups: List<FloatingPopup> = emptyList(),
    val particles: List<WaterParticle> = emptyList(),
    val selectedKitchenFishId: String? = null,
    val bannerMessage: String? = null,
    val screenShakeTrigger: Int = 0
) {
    val currentDepth: OceanDepthZone
        get() = GameCatalog.depths[save.selectedDepthIndex.coerceIn(0, GameCatalog.depths.lastIndex)]

    fun upgradeLevel(type: UpgradeType): Int = save.upgradeLevels[type.name] ?: 1

    val maxCatchPerCast: Int get() = GameCatalog.getMaxCatchPerCast(upgradeLevel(UpgradeType.CATCH_PER_CAST))
    val bucketCapacity: Int get() = GameCatalog.getBucketCapacity(upgradeLevel(UpgradeType.BUCKET_CAPACITY))
    val boatVisualTier: Int get() = GameCatalog.getBoatVisualTier(upgradeLevel(UpgradeType.BOAT_TIER))
    val liftCapacityKg: Double get() = GameCatalog.getLiftCapacityKg(upgradeLevel(UpgradeType.HEAVY_LIFT))
    val reelSpeedMultiplier: Float get() = GameCatalog.getReelSpeedMultiplier(upgradeLevel(UpgradeType.REEL_SPEED))
    val unlockedDepthsCount: Int get() = GameCatalog.getMaxUnlockedDepthCount(upgradeLevel(UpgradeType.MAX_DEPTH))
    val rodStrength: Int get() = GameCatalog.getRodStrength(upgradeLevel(UpgradeType.ROD_STRENGTH))

    val hookedFish: List<ActiveFishEntity>
        get() = activeFish.filter { it.isHooked }

    val xpNeededForNextLevel: Int
        get() = GameCatalog.xpRequiredForLevel(save.level)

    val canClaimDailyReward: Boolean
        get() {
            val today = System.currentTimeMillis() / 86_400_000L
            return save.lastDailyClaimEpochDay < today
        }

    val claimableAchievementsCount: Int
        get() = GameCatalog.achievements.count { def ->
            def.id !in save.claimedAchievementIds && achievementProgress(def) >= def.targetValue
        }

    fun achievementProgress(def: AchievementDef): Int = when (def.metricType) {
        AchievementMetric.TOTAL_CAUGHT -> save.totalFishCaught
        AchievementMetric.TOTAL_SOLD -> save.totalFishSold
        AchievementMetric.KITCHEN_PREPARED -> save.totalKitchenPrepared
        AchievementMetric.UNLOCKED_DEPTHS -> unlockedDepthsCount
        AchievementMetric.RARE_OR_HIGHER_CAUGHT -> save.rareOrHigherCaught
        AchievementMetric.LEGENDARY_CAUGHT -> save.legendaryCaught
        AchievementMetric.BOATS_OWNED -> save.ownedBoatIds.size
        AchievementMetric.PLAYER_LEVEL -> save.level
        AchievementMetric.TOTAL_COINS_EARNED -> save.totalCoinsEarned
    }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)
    val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(FishingUiState())
    val uiState: StateFlow<FishingUiState> = _uiState.asStateFlow()

    private val random = Random(System.currentTimeMillis())
    private var lastRockHitTimeMs: Long = 0L

    init {
        viewModelScope.launch {
            val loaded = repository.loadInitialState()
            soundEngine.setMuted(loaded.isMuted)
            val depthIdx = loaded.selectedDepthIndex.coerceIn(0, GameCatalog.depths.lastIndex)
            _uiState.update {
                it.copy(
                    save = loaded.copy(selectedDepthIndex = depthIdx),
                    isLoaded = true,
                    activeFish = spawnInitialFish(depthIdx),
                    rocks = generateRocksForDepth(depthIdx)
                )
            }
            startGameLoop()
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.stopAmbientOcean()
    }

    private fun startGameLoop() {
        viewModelScope.launch {
            var lastTimeMs = System.currentTimeMillis()
            while (true) {
                delay(16L)
                val now = System.currentTimeMillis()
                val dt = ((now - lastTimeMs).coerceIn(1L, 50L)) / 1000f
                lastTimeMs = now
                tickSimulation(dt, now)
            }
        }
    }

    private fun tickSimulation(dt: Float, nowMs: Long) {
        var haulCompleted: List<ActiveFishEntity>? = null
        var rockHit = false

        _uiState.update { state ->
            if (state.currentTab != MainDestination.FISHING) {
                // Still gently age particles/popups if needed, pause active line
                return@update state
            }

            var phase = state.fishingPhase
            var hookX = state.hookXNorm
            var hookY = state.hookYNorm

            // Move hook vertically during CASTING or REELING
            when (phase) {
                FishingPhase.CASTING -> {
                    hookY += 0.72f * dt
                    if (hookY >= 0.58f) {
                        hookY = 0.58f
                        phase = FishingPhase.FISHING
                    }
                }
                FishingPhase.REELING -> {
                    val speed = 0.36f * state.reelSpeedMultiplier
                    hookY -= speed * dt
                    if (hookY <= 0.04f) {
                        hookY = 0.0f
                        phase = FishingPhase.IDLE
                        haulCompleted = state.activeFish.filter { it.isHooked }
                    }
                }
                else -> Unit
            }

            // Update swimming fish
            val updatedFish = state.activeFish.map { fish ->
                if (fish.isHooked) {
                    val idx = state.activeFish.filter { it.isHooked }.indexOfFirst { it.uid == fish.uid }.coerceAtLeast(0)
                    val spreadX = ((idx % 3) - 1) * 0.035f
                    val spreadY = (idx / 3) * 0.04f + 0.03f
                    fish.copy(
                        xNorm = hookX + spreadX,
                        yNorm = (hookY + spreadY).coerceIn(0.02f, 0.94f)
                    )
                } else {
                    var nx = fish.xNorm + fish.speedX * dt
                    var nSpeed = fish.speedX
                    if (nx < 0.06f) {
                        nx = 0.06f
                        nSpeed = abs(nSpeed)
                    } else if (nx > 0.94f) {
                        nx = 0.94f
                        nSpeed = -abs(nSpeed)
                    }
                    fish.copy(xNorm = nx, speedX = nSpeed)
                }
            }.toMutableList()

            // Respawn fish so underwater always feels alive (8-10 fish)
            val unhookedCount = updatedFish.count { !it.isHooked }
            if (unhookedCount < 8) {
                repeat(8 - unhookedCount) {
                    updatedFish += spawnSingleFish(state.save.selectedDepthIndex)
                }
            }

            // Check rock collision (starts at Depth 3 -> index >= 2)
            var nextParticles = state.particles
                .map { p ->
                    p.copy(
                        xNorm = p.xNorm + p.vx * dt,
                        yNorm = p.yNorm + p.vy * dt,
                        ageSec = p.ageSec + dt
                    )
                }
                .filter { it.ageSec < it.maxAgeSec }
                .toMutableList()

            var nextPopups = state.popups
                .map { it.copy(yNorm = it.yNorm - 0.08f * dt, ageSec = it.ageSec + dt) }
                .filter { it.ageSec < 1.35f }
                .toMutableList()

            if ((phase == FishingPhase.FISHING || phase == FishingPhase.REELING) &&
                state.rocks.isNotEmpty() &&
                updatedFish.any { it.isHooked } &&
                nowMs - lastRockHitTimeMs > 1200L
            ) {
                val hit = state.rocks.any { rock ->
                    hypot(hookX - rock.xNorm, hookY - rock.yNorm) < rock.radiusNorm * 0.78f
                }
                if (hit) {
                    lastRockHitTimeMs = nowMs
                    rockHit = true
                    // Lose all hooked fish on this cast!
                    updatedFish.removeAll { it.isHooked }
                    phase = FishingPhase.IDLE
                    hookY = 0.0f
                    nextPopups += FloatingPopup(
                        id = UUID.randomUUID().toString(),
                        text = "اصطدمت بصخرة! فُقدت الأسماك المعلقة",
                        xNorm = hookX,
                        yNorm = 0.35f,
                        colorHex = 0xFFFF595E
                    )
                    repeat(14) {
                        nextParticles += WaterParticle(
                            xNorm = hookX,
                            yNorm = state.hookYNorm,
                            vx = (random.nextFloat() - 0.5f) * 0.35f,
                            vy = (random.nextFloat() - 0.5f) * 0.35f,
                            radius = random.nextFloat() * 5f + 3f,
                            colorHex = 0xFFFF8866,
                            alpha = 0.9f,
                            maxAgeSec = 0.75f
                        )
                    }
                }
            }

            // Ambient rising bubbles
            if (random.nextFloat() < 0.14f && nextParticles.size < 45) {
                nextParticles += WaterParticle(
                    xNorm = random.nextFloat() * 0.9f + 0.05f,
                    yNorm = 0.94f,
                    vx = (random.nextFloat() - 0.5f) * 0.02f,
                    vy = -(0.08f + random.nextFloat() * 0.08f),
                    radius = random.nextFloat() * 3.5f + 2f,
                    colorHex = state.currentDepth.particleColorHex,
                    alpha = 0.55f,
                    maxAgeSec = 3.2f
                )
            }

            val finalFish = if (haulCompleted != null) {
                updatedFish.filterNot { it.isHooked }
            } else {
                updatedFish
            }

            state.copy(
                fishingPhase = phase,
                hookXNorm = hookX,
                hookYNorm = hookY,
                activeFish = finalFish,
                particles = nextParticles,
                popups = nextPopups,
                screenShakeTrigger = if (rockHit) state.screenShakeTrigger + 1 else state.screenShakeTrigger
            )
        }

        if (rockHit) {
            soundEngine.playRockCrash()
        }

        val hauled = haulCompleted
        if (!hauled.isNullOrEmpty()) {
            completeHaul(hauled)
        }
    }

    private fun completeHaul(hauled: List<ActiveFishEntity>) {
        soundEngine.playHaulComplete()
        var leveledUp = false
        var newBanner: String? = null

        updateAndPersist { state ->
            val save = state.save
            val boat = GameCatalog.boatById(save.equippedBoatId)
            val spaceLeft = (state.bucketCapacity - save.bucketFish.size).coerceAtLeast(0)
            val kept = hauled.take(spaceLeft)
            val newCaughtList = kept.map { entity ->
                val price = GameCatalog.calculateFishPrice(
                    species = entity.species,
                    weightKg = entity.weightKg,
                    lengthCm = entity.lengthCm,
                    depthIndex = save.selectedDepthIndex,
                    boatMultiplier = boat.bonusCatchMultiplier
                )
                CaughtFish(
                    instanceId = entity.uid,
                    speciesId = entity.species.id,
                    weightKg = entity.weightKg,
                    lengthCm = entity.lengthCm,
                    caughtDepthIndex = save.selectedDepthIndex,
                    baseValue = price,
                    completedKitchenSteps = 0
                )
            }

            val xpGained = kept.sumOf { it.species.rarity.xpBonus + 5 }
            val rareCount = kept.count { it.species.rarity.ordinal >= FishRarity.RARE.ordinal }
            val legendCount = kept.count { it.species.rarity == FishRarity.LEGENDARY }
            val discovered = (save.discoveredSpeciesIds + kept.map { it.species.id }).distinct()

            val (updatedSave, didLevelUp, bonusAttempts) = applyXpGain(
                save.copy(
                    bucketFish = save.bucketFish + newCaughtList,
                    discoveredSpeciesIds = discovered,
                    totalFishCaught = save.totalFishCaught + kept.size,
                    rareOrHigherCaught = save.rareOrHigherCaught + rareCount,
                    legendaryCaught = save.legendaryCaught + legendCount
                ),
                xpGained
            )
            leveledUp = didLevelUp
            if (didLevelUp) {
                newBanner = if (bonusAttempts > 0) {
                    "مبروك! وصلت للمستوى ${updatedSave.level} وحصلت على +$bonusAttempts محاولة تطوير!"
                } else {
                    "ارتقيت إلى المستوى ${updatedSave.level}!"
                }
            }

            val popup = FloatingPopup(
                id = UUID.randomUUID().toString(),
                text = "تم صيد ${kept.size} سمكة (+${xpGained} XP)",
                xNorm = 0.5f,
                yNorm = 0.16f,
                colorHex = 0xFF2EC4B6
            )

            state.copy(
                save = updatedSave,
                popups = state.popups + popup,
                bannerMessage = newBanner ?: state.bannerMessage
            )
        }

        if (leveledUp) {
            soundEngine.playLevelUp()
        }
    }

    fun selectTab(tab: MainDestination) {
        _uiState.update { state ->
            val firstFishId = state.save.bucketFish.firstOrNull()?.instanceId
            val nextSelected = if (state.save.bucketFish.any { it.instanceId == state.selectedKitchenFishId }) {
                state.selectedKitchenFishId
            } else firstFishId
            state.copy(
                currentTab = tab,
                selectedKitchenFishId = nextSelected
            )
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.save.isMuted
        soundEngine.setMuted(nextMuted)
        updateAndPersist { state ->
            state.copy(save = state.save.copy(isMuted = nextMuted))
        }
    }

    fun castLine() {
        val current = _uiState.value
        if (current.fishingPhase != FishingPhase.IDLE) return
        if (current.save.bucketFish.size >= current.bucketCapacity) {
            soundEngine.playError()
            _uiState.update {
                it.copy(
                    bannerMessage = "الدلو ممتلئ (${current.bucketCapacity} سمكات)! بع الأسماك أو جهّزها في المطبخ، أو طوّر سعة الدلو."
                )
            }
            return
        }
        soundEngine.playCastSplash()
        _uiState.update { state ->
            val splash = List(10) {
                WaterParticle(
                    xNorm = 0.5f,
                    yNorm = 0.04f,
                    vx = (random.nextFloat() - 0.5f) * 0.28f,
                    vy = random.nextFloat() * 0.18f + 0.04f,
                    radius = random.nextFloat() * 4f + 2f,
                    colorHex = 0xFFEBF8FF,
                    alpha = 0.85f,
                    maxAgeSec = 0.7f
                )
            }
            state.copy(
                fishingPhase = FishingPhase.CASTING,
                hookXNorm = 0.5f,
                hookYNorm = 0.04f,
                particles = state.particles + splash
            )
        }
    }

    fun startReelUp() {
        val current = _uiState.value
        if (current.fishingPhase == FishingPhase.FISHING || current.fishingPhase == FishingPhase.CASTING) {
            if (current.hookedFish.isEmpty()) {
                // Pull line straight back up cleanly
                _uiState.update { it.copy(fishingPhase = FishingPhase.REELING) }
            } else {
                _uiState.update { it.copy(fishingPhase = FishingPhase.REELING) }
            }
        }
    }

    fun onUnderwaterTap(xNorm: Float, yNorm: Float) {
        val state = _uiState.value
        if (state.fishingPhase == FishingPhase.IDLE) {
            castLine()
            return
        }
        if (state.fishingPhase != FishingPhase.FISHING && state.fishingPhase != FishingPhase.CASTING) return

        // Find closest unhooked fish within tap radius
        val candidates = state.activeFish.filter { !it.isHooked }
        val tapped = candidates
            .map { fish -> fish to hypot(fish.xNorm - xNorm, fish.yNorm - yNorm) }
            .filter { it.second <= 0.135f }
            .minByOrNull { it.second }
            ?.first

        if (tapped == null) {
            // Move hook smoothly closer to tap point to help dodge or position
            _uiState.update {
                it.copy(
                    hookXNorm = xNorm.coerceIn(0.08f, 0.92f),
                    hookYNorm = yNorm.coerceIn(0.12f, 0.90f),
                    fishingPhase = FishingPhase.FISHING
                )
            }
            return
        }

        val currentHooked = state.hookedFish.size
        if (currentHooked >= state.maxCatchPerCast) {
            soundEngine.playError()
            showPopup("وصلت للحد الأقصى (${state.maxCatchPerCast})! اسحب الصنارة للأعلى", tapped.xNorm, tapped.yNorm, 0xFFFFB703)
            return
        }

        if (state.save.bucketFish.size + currentHooked >= state.bucketCapacity) {
            soundEngine.playError()
            showPopup("الدلو سيمتلئ! اسحب الصنارة الآن", tapped.xNorm, tapped.yNorm, 0xFFFFB703)
            return
        }

        if (tapped.weightKg > state.liftCapacityKg) {
            soundEngine.playError()
            showPopup("ثقيلة (${String.format("%.1f", tapped.weightKg)} كجم)! طوّر رفع الثقيل", tapped.xNorm, tapped.yNorm, 0xFFFF595E)
            return
        }

        val requiredRodStrength = when (tapped.species.rarity) {
            FishRarity.EPIC -> 2
            FishRarity.LEGENDARY -> 3
            else -> 1
        }
        if (state.rodStrength < requiredRodStrength) {
            soundEngine.playError()
            showPopup("تحتاج قوة صنارة مستوى $requiredRodStrength لصيدها!", tapped.xNorm, tapped.yNorm, 0xFFFF595E)
            return
        }

        // Hook the fish!
        soundEngine.playHookCatch()
        _uiState.update { cur ->
            val updated = cur.activeFish.map {
                if (it.uid == tapped.uid) it.copy(isHooked = true) else it
            }
            val burst = List(10) {
                WaterParticle(
                    xNorm = tapped.xNorm,
                    yNorm = tapped.yNorm,
                    vx = (random.nextFloat() - 0.5f) * 0.25f,
                    vy = (random.nextFloat() - 0.5f) * 0.25f,
                    radius = random.nextFloat() * 4f + 2f,
                    colorHex = 0xFFFFD166,
                    alpha = 0.95f,
                    maxAgeSec = 0.65f
                )
            }
            cur.copy(
                fishingPhase = FishingPhase.FISHING,
                hookXNorm = tapped.xNorm.coerceIn(0.08f, 0.92f),
                hookYNorm = tapped.yNorm.coerceIn(0.12f, 0.88f),
                activeFish = updated,
                particles = cur.particles + burst,
                popups = cur.popups + FloatingPopup(
                    id = UUID.randomUUID().toString(),
                    text = "تم التعليق! ${tapped.species.arabicName}",
                    xNorm = tapped.xNorm,
                    yNorm = tapped.yNorm,
                    colorHex = 0xFF56E6F2
                )
            )
        }
    }

    fun onUnderwaterDrag(dxNorm: Float, dyNorm: Float) {
        val state = _uiState.value
        if (state.fishingPhase == FishingPhase.IDLE) return

        var hauledNow: List<ActiveFishEntity>? = null

        _uiState.update { cur ->
            val newX = (cur.hookXNorm + dxNorm).coerceIn(0.08f, 0.92f)
            // Dragging upward (dyNorm < 0) pulls the line up faster with reelSpeedMultiplier
            val verticalFactor = if (dyNorm < 0f) dyNorm * (0.85f + 0.25f * cur.reelSpeedMultiplier) else dyNorm * 0.45f
            val newY = (cur.hookYNorm + verticalFactor).coerceIn(0.0f, 0.90f)

            if (newY <= 0.045f && dyNorm < -0.004f) {
                hauledNow = cur.activeFish.filter { it.isHooked }
                cur.copy(
                    fishingPhase = FishingPhase.IDLE,
                    hookXNorm = newX,
                    hookYNorm = 0.0f,
                    activeFish = cur.activeFish.filterNot { it.isHooked }
                )
            } else {
                cur.copy(
                    fishingPhase = if (cur.fishingPhase == FishingPhase.CASTING) FishingPhase.FISHING else cur.fishingPhase,
                    hookXNorm = newX,
                    hookYNorm = newY
                )
            }
        }

        val hauled = hauledNow
        if (hauled != null) {
            if (hauled.isNotEmpty()) {
                completeHaul(hauled)
            } else {
                soundEngine.playCastSplash()
            }
        }
    }

    fun selectDepth(depthIndex: Int) {
        val state = _uiState.value
        val zone = GameCatalog.depths.getOrNull(depthIndex) ?: return
        if (zone.requiredDepthUpgradeLevel > state.unlockedDepthsCount) {
            soundEngine.playError()
            _uiState.update {
                it.copy(bannerMessage = "العمق مقفل! طوّر 'أقصى عمق للصيد' إلى المستوى ${zone.requiredDepthUpgradeLevel} لفتحه.")
            }
            return
        }
        soundEngine.playCastSplash()
        _uiState.update { cur ->
            cur.copy(
                save = cur.save.copy(selectedDepthIndex = depthIndex),
                fishingPhase = FishingPhase.IDLE,
                hookXNorm = 0.5f,
                hookYNorm = 0.0f,
                activeFish = spawnInitialFish(depthIndex),
                rocks = generateRocksForDepth(depthIndex)
            )
        }
        persistCurrentSave()
    }

    fun purchaseUpgrade(type: UpgradeType) {
        val state = _uiState.value
        val currentLvl = state.upgradeLevel(type)
        if (currentLvl >= type.maxLevel) {
            soundEngine.playError()
            _uiState.update { it.copy(bannerMessage = "وصلت للحد الأقصى لهذا التطوير!") }
            return
        }
        if (state.save.upgradeAttempts <= 0) {
            soundEngine.playError()
            val nextMilestone = ((state.save.level / 5) + 1) * 5
            _uiState.update {
                it.copy(
                    bannerMessage = "لا توجد محاولات تطوير متبقية! تحصل على محاولة إضافية عند الوصول للمستوى $nextMilestone."
                )
            }
            return
        }
        val price = GameCatalog.getUpgradePrice(type, currentLvl)
        if (state.save.coins < price) {
            soundEngine.playError()
            _uiState.update { it.copy(bannerMessage = "الرصيد غير كافٍ! تحتاج $price عملة.") }
            return
        }

        soundEngine.playLevelUp()
        updateAndPersist { cur ->
            val newLevels = cur.save.upgradeLevels.toMutableMap()
            newLevels[type.name] = currentLvl + 1
            cur.copy(
                save = cur.save.copy(
                    coins = cur.save.coins - price,
                    upgradeAttempts = (cur.save.upgradeAttempts - 1).coerceAtLeast(0),
                    upgradeLevels = newLevels
                ),
                bannerMessage = "تم تطوير ${type.title} إلى المستوى ${currentLvl + 1}!"
            )
        }
    }

    fun buyOrEquipBoat(boatId: String) {
        val boat = GameCatalog.boatById(boatId)
        val state = _uiState.value
        if (boat.id in state.save.ownedBoatIds) {
            soundEngine.playKitchenSparkle()
            updateAndPersist { cur ->
                cur.copy(
                    save = cur.save.copy(equippedBoatId = boat.id),
                    bannerMessage = "تم تجهيز ${boat.arabicName} بنجاح!"
                )
            }
            return
        }

        if (state.save.coins < boat.price) {
            soundEngine.playError()
            _uiState.update { it.copy(bannerMessage = "تحتاج ${boat.price} عملة لشراء ${boat.arabicName}.") }
            return
        }

        soundEngine.playLevelUp()
        updateAndPersist { cur ->
            cur.copy(
                save = cur.save.copy(
                    coins = cur.save.coins - boat.price,
                    ownedBoatIds = cur.save.ownedBoatIds + boat.id,
                    equippedBoatId = boat.id
                ),
                bannerMessage = "مبارك! اشتريت وجهّزت ${boat.arabicName}!"
            )
        }
    }

    fun selectFishForKitchen(instanceId: String) {
        _uiState.update { it.copy(selectedKitchenFishId = instanceId) }
    }

    fun performKitchenStep(instanceId: String) {
        val state = _uiState.value
        val fish = state.save.bucketFish.firstOrNull { it.instanceId == instanceId } ?: return
        if (fish.isFullyPrepared) return

        val nextStepCount = fish.completedKitchenSteps + 1
        if (nextStepCount >= KitchenStep.entries.size) {
            soundEngine.playKitchenSparkle()
        } else {
            soundEngine.playKitchenChop()
        }

        updateAndPersist { cur ->
            var becamePrepared = false
            val updatedBucket = cur.save.bucketFish.map { item ->
                if (item.instanceId == instanceId) {
                    val updated = item.copy(completedKitchenSteps = nextStepCount)
                    if (updated.isFullyPrepared && !item.isFullyPrepared) {
                        becamePrepared = true
                    }
                    updated
                } else item
            }
            cur.copy(
                save = cur.save.copy(
                    bucketFish = updatedBucket,
                    totalKitchenPrepared = cur.save.totalKitchenPrepared + if (becamePrepared) 1 else 0
                )
            )
        }
    }

    fun sellSingleFish(instanceId: String) {
        val fish = _uiState.value.save.bucketFish.firstOrNull { it.instanceId == instanceId } ?: return
        val species = GameCatalog.speciesById(fish.speciesId)
        val earn = fish.currentValue
        val xpGain = (species.rarity.xpBonus / 2).coerceAtLeast(4) + if (fish.isFullyPrepared) 8 else 0
        soundEngine.playCoinSell()

        var leveledUp = false
        updateAndPersist { cur ->
            val remaining = cur.save.bucketFish.filterNot { it.instanceId == instanceId }
            val (updatedSave, didLevel, bonusAttempts) = applyXpGain(
                cur.save.copy(
                    coins = cur.save.coins + earn,
                    totalCoinsEarned = cur.save.totalCoinsEarned + earn,
                    bucketFish = remaining,
                    totalFishSold = cur.save.totalFishSold + 1
                ),
                xpGain
            )
            leveledUp = didLevel
            val levelMsg = if (didLevel && bonusAttempts > 0) {
                " | مستوى جديد ${updatedSave.level} (+$bonusAttempts محاولة تطوير!)"
            } else if (didLevel) {
                " | ارتقيت للمستوى ${updatedSave.level}!"
            } else ""

            cur.copy(
                save = updatedSave,
                selectedKitchenFishId = remaining.firstOrNull()?.instanceId,
                bannerMessage = "تم بيع ${species.arabicName} مقابل $earn عملة (+$xpGain XP)$levelMsg"
            )
        }
        if (leveledUp) soundEngine.playLevelUp()
    }

    fun sellAllFish() {
        val bucket = _uiState.value.save.bucketFish
        if (bucket.isEmpty()) return
        val totalEarned = bucket.sumOf { it.currentValue }
        val totalXp = bucket.sumOf {
            val sp = GameCatalog.speciesById(it.speciesId)
            (sp.rarity.xpBonus / 2).coerceAtLeast(4) + if (it.isFullyPrepared) 8 else 0
        }
        soundEngine.playCoinSell()

        var leveledUp = false
        updateAndPersist { cur ->
            val (updatedSave, didLevel, bonusAttempts) = applyXpGain(
                cur.save.copy(
                    coins = cur.save.coins + totalEarned,
                    totalCoinsEarned = cur.save.totalCoinsEarned + totalEarned,
                    bucketFish = emptyList(),
                    totalFishSold = cur.save.totalFishSold + bucket.size
                ),
                totalXp
            )
            leveledUp = didLevel
            val levelMsg = if (didLevel && bonusAttempts > 0) {
                " • مستوى ${updatedSave.level} (+$bonusAttempts محاولة تطوير!)"
            } else if (didLevel) {
                " • مستوى ${updatedSave.level}!"
            } else ""

            cur.copy(
                save = updatedSave,
                selectedKitchenFishId = null,
                bannerMessage = "تم بيع ${bucket.size} سمكات مقابل $totalEarned عملة (+$totalXp XP)$levelMsg"
            )
        }
        if (leveledUp) soundEngine.playLevelUp()
    }

    fun claimDailyReward() {
        val state = _uiState.value
        val today = System.currentTimeMillis() / 86_400_000L
        if (state.save.lastDailyClaimEpochDay >= today) {
            soundEngine.playError()
            return
        }
        val dayIdx = state.save.dailyStreakIndex % GameCatalog.dailyRewards.size
        val reward = GameCatalog.dailyRewards[dayIdx]
        soundEngine.playLevelUp()

        updateAndPersist { cur ->
            val nextStreak = (dayIdx + 1) % GameCatalog.dailyRewards.size
            val (updatedSave, _, _) = applyXpGain(
                cur.save.copy(
                    coins = cur.save.coins + reward.coins,
                    totalCoinsEarned = cur.save.totalCoinsEarned + reward.coins,
                    dailyStreakIndex = nextStreak,
                    lastDailyClaimEpochDay = today
                ),
                reward.xp
            )
            cur.copy(
                save = updatedSave,
                bannerMessage = "حصلت على مكافأة ${reward.label}: +${reward.coins} عملة و +${reward.xp} XP!"
            )
        }
    }

    fun claimAchievement(def: AchievementDef) {
        val state = _uiState.value
        if (def.id in state.save.claimedAchievementIds) return
        if (state.achievementProgress(def) < def.targetValue) {
            soundEngine.playError()
            return
        }
        soundEngine.playLevelUp()
        updateAndPersist { cur ->
            val (updatedSave, _, _) = applyXpGain(
                cur.save.copy(
                    coins = cur.save.coins + def.coinReward,
                    totalCoinsEarned = cur.save.totalCoinsEarned + def.coinReward,
                    claimedAchievementIds = cur.save.claimedAchievementIds + def.id
                ),
                def.xpReward
            )
            cur.copy(
                save = updatedSave,
                bannerMessage = "مبارك! استلمت مكافأة '${def.title}': +${def.coinReward} عملة!"
            )
        }
    }

    private fun applyXpGain(save: GameSaveState, xpGained: Int): Triple<GameSaveState, Boolean, Int> {
        var lvl = save.level
        var xp = save.currentXp + xpGained
        var attempts = save.upgradeAttempts
        var leveledUp = false
        var bonusAttempts = 0

        while (xp >= GameCatalog.xpRequiredForLevel(lvl)) {
            xp -= GameCatalog.xpRequiredForLevel(lvl)
            lvl += 1
            leveledUp = true
            if (lvl % 5 == 0) {
                attempts += 1
                bonusAttempts += 1
            }
        }
        return Triple(
            save.copy(level = lvl, currentXp = xp, upgradeAttempts = attempts),
            leveledUp,
            bonusAttempts
        )
    }

    private fun showPopup(text: String, xNorm: Float, yNorm: Float, colorHex: Long) {
        _uiState.update { cur ->
            cur.copy(
                popups = cur.popups + FloatingPopup(
                    id = UUID.randomUUID().toString(),
                    text = text,
                    xNorm = xNorm,
                    yNorm = yNorm,
                    colorHex = colorHex
                )
            )
        }
    }

    private fun spawnInitialFish(depthIndex: Int): List<ActiveFishEntity> {
        return List(9) { idx ->
            spawnSingleFish(depthIndex, initialX = 0.1f + (idx % 5) * 0.2f)
        }
    }

    private fun spawnSingleFish(depthIndex: Int, initialX: Float? = null): ActiveFishEntity {
        val pool = GameCatalog.speciesForDepth(depthIndex)
        val species = weightedRandomSpecies(pool)
        val weightFactor = 0.78 + random.nextDouble() * 0.52
        val lengthFactor = 0.85 + random.nextDouble() * 0.35
        val weight = ((species.baseWeightKg * weightFactor) * 10.0).roundToInt() / 10.0
        val length = ((species.baseLengthCm * lengthFactor) * 10.0).roundToInt() / 10.0
        val dir = if (random.nextBoolean()) 1f else -1f
        val x = initialX ?: if (dir > 0f) 0.08f else 0.92f
        val y = 0.18f + random.nextFloat() * 0.68f
        return ActiveFishEntity(
            uid = UUID.randomUUID().toString(),
            species = species,
            weightKg = weight.coerceAtLeast(0.2),
            lengthCm = length.coerceAtLeast(8.0),
            xNorm = x,
            yNorm = y,
            speedX = species.swimSpeed * dir * (0.8f + random.nextFloat() * 0.4f),
            phaseOffset = random.nextFloat() * 6.28f
        )
    }

    private fun weightedRandomSpecies(pool: List<FishSpecies>): FishSpecies {
        val weights = pool.map {
            when (it.rarity) {
                FishRarity.COMMON -> 50
                FishRarity.UNCOMMON -> 30
                FishRarity.RARE -> 16
                FishRarity.EPIC -> 8
                FishRarity.LEGENDARY -> 4
            }
        }
        val total = weights.sum()
        var roll = random.nextInt(total)
        for (i in pool.indices) {
            roll -= weights[i]
            if (roll < 0) return pool[i]
        }
        return pool.first()
    }

    private fun generateRocksForDepth(depthIndex: Int): List<RockObstacle> {
        val zone = GameCatalog.depths.getOrNull(depthIndex) ?: return emptyList()
        if (zone.rockCount <= 0) return emptyList()
        val rocks = mutableListOf<RockObstacle>()
        val count = zone.rockCount
        for (i in 0 until count) {
            // Keep center column slightly clearer at top, stagger rocks across water column
            val bandY = 0.25f + (i.toFloat() / count) * 0.56f
            val x = when (i % 3) {
                0 -> 0.18f + random.nextFloat() * 0.14f
                1 -> 0.66f + random.nextFloat() * 0.16f
                else -> 0.38f + random.nextFloat() * 0.24f
            }
            rocks += RockObstacle(
                id = "rock_${depthIndex}_$i",
                xNorm = x,
                yNorm = bandY.coerceIn(0.22f, 0.84f),
                radiusNorm = 0.052f + (depthIndex * 0.0012f),
                variant = i % 3
            )
        }
        return rocks
    }

    private fun updateAndPersist(transform: (FishingUiState) -> FishingUiState) {
        _uiState.update { current ->
            val updated = transform(current)
            viewModelScope.launch {
                repository.saveState(updated.save)
            }
            updated
        }
    }

    private fun persistCurrentSave() {
        val snapshot = _uiState.value.save
        viewModelScope.launch {
            repository.saveState(snapshot)
        }
    }
}
