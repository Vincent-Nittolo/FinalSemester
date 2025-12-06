package com.example.semester

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import androidx.compose.runtime.derivedStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlin.random.Random
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import com.example.semester.data.AppDatabase
import com.example.semester.data.CollectedMonEntity
import com.example.semester.data.GameStateEntity
import com.example.semester.data.SettingsEntity
import kotlinx.coroutines.runBlocking
import kotlin.math.pow
import kotlin.math.sqrt



class MainViewModel : ViewModel() {

    companion object {
        private const val TAG = "MainViewModel"
    }


    // Database singleton (set once from Activity)

    private lateinit var db: AppDatabase
    fun setDatabase(database: AppDatabase) {
        db = database
    }

    private fun hasDb(): Boolean = ::db.isInitialized


    // Volume

    var volume = mutableFloatStateOf(1.0f)
    fun setVolumeFromPercent(percent: Float) {
        volume.floatValue = (percent / 100f).coerceIn(0f, 1f)
    }


    // Mon Data Class

    data class Mon(
        val type: Int,           // 0-9
        val drawableName: String,     // mon0-mon9 drawable
        val color: Color,        // tint color
        val multiplier: Int      // 1-10 for time/gold multiplier
    )


    // App State

    val isCatchEnabled by derivedStateOf { timeLeft <= 0 && currentPage == 1 }
    var notificationsEnabled = mutableStateOf(false)
    var mineSpeed = mutableFloatStateOf(1.0f)
    var nextTime = mutableIntStateOf(1)
    var goldRate = mutableFloatStateOf(1.0f)
    var currentPage by mutableIntStateOf(1)
    var currentNumber = 0
    var currentMon by mutableStateOf(generateMonFromInt())

    var found = 0
    var timeLeft by mutableIntStateOf(10)
    var gold = mutableIntStateOf(0)
    var collected = mutableStateListOf<Int>().apply {
        repeat(100) { add(0) }
    }
    var multiplier = 1
    private var timerJob: Job? = null

    var upgradeLevelGold = mutableIntStateOf(1)
    var upgradeLevelMining = mutableIntStateOf(1)
    var upgradeLevelAuto = mutableIntStateOf(1)


    // Color List and bar colors

    val colorList = listOf(
        Color(0xFFE57373), Color(0xFFF06292), Color(0xFFBA68C8),
        Color(0xFF9575CD), Color(0xFF7986CB), Color(0xFF64B5F6),
        Color(0xFF4DD0E1), Color(0xFF4DB6AC), Color(0xFF81C784),
        Color(0xFFDCE775)
    )

    var topBarColorR = mutableFloatStateOf(34f)
    var topBarColorG = mutableFloatStateOf(34f)
    var topBarColorB = mutableFloatStateOf(34f)

    var bottomBarColorR = mutableFloatStateOf(50f)
    var bottomBarColorG = mutableFloatStateOf(100f)
    var bottomBarColorB = mutableFloatStateOf(100f)

    fun getTopBarColor(): Color =
        Color(topBarColorR.floatValue.toInt(), topBarColorG.floatValue.toInt(), topBarColorB.floatValue.toInt())

    fun getBottomBarColor(): Color =
        Color(bottomBarColorR.floatValue.toInt(), bottomBarColorG.floatValue.toInt(), bottomBarColorB.floatValue.toInt())


    // Sound

    fun playSound(context: Context, resId: Int) {
        val mediaPlayer = MediaPlayer.create(context, resId)
        mediaPlayer.setVolume(volume.floatValue, volume.floatValue)
        mediaPlayer.setOnCompletionListener { mp -> mp.release() }
        mediaPlayer.start()
    }


    // Mon Generation

    fun generateMonFromInt(): Mon {
        val firstDigit = currentNumber / 100
        val secondDigit = (currentNumber / 10) % 10
        val thirdDigit = currentNumber % 10

        val drawableName = "mon$firstDigit"
        val color = if (firstDigit == 0) Color.Unspecified else colorList[secondDigit]
        multiplier = thirdDigit.coerceAtLeast(1)

        nextTime.intValue = (thirdDigit * secondDigit * firstDigit).coerceAtLeast(10)

        return Mon(
            type = firstDigit,
            drawableName = drawableName,
            color = color,
            multiplier = multiplier
        )
    }


    // Catching Logic (overloads: context-aware + db-backed)

    var catchAvailable = mutableStateOf(true)

    // Keeps old signature. If ViewModel has DB set this will use it.
    fun handleCatchSafe(context: Context) {
        if (hasDb()) {
            handleCatchSafe()
        } else {
            val dbFromContext = AppDatabase.getDatabase(context)
            setDatabase(dbFromContext)
            handleCatchSafe()
        }
    }

    // Does logic and saves using the ViewModel's db instance
    private fun handleCatchSafe() {
        if (!catchAvailable.value) return
        if (timeLeft > 0) return

        catchAvailable.value = false

        collected[currentNumber / 10] += 1
        increaseGold(if (currentNumber / 100 == 0) (100 * multiplier * 1.1.pow(upgradeLevelGold.intValue)).toInt()
            else (20 * multiplier * 1.1.pow(upgradeLevelGold.intValue-1)).toInt())

        currentNumber = Random.nextInt(0, 1000)
        currentMon = generateMonFromInt()
        found = 0
        resetTimer(nextTime.intValue)

        viewModelScope.launch {
            delay(100L)
            catchAvailable.value = true
        }

        if (hasDb()) {
            viewModelScope.launch {
                try {
                    saveAllToDatabase()
                } catch (e: Exception) {
                    Log.e(TAG, "saveAll failed on catch", e)
                }
            }
        }
    }


    // Timer

    fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft = (timeLeft - upgradeLevelAuto.intValue).coerceAtLeast(0)
            }
        }
    }

    fun resetTimer(seconds: Int = 10) {
        timeLeft = seconds.coerceAtLeast(1)
        startTimer()
    }


    // Gold & Upgrades

    fun increaseGold(amount: Int) {
        gold.intValue = (gold.intValue + amount).coerceAtLeast(0)
    }

    var motionSensorEnabled = mutableStateOf(false)

    // keep old signature but prefer internal DB if set
    fun buyUpgrade(value: Int, context: Context) {
        if (hasDb()) {
            buyUpgrade(value) // internal
        } else {
            val dbFromContext = AppDatabase.getDatabase(context)
            setDatabase(dbFromContext)
            buyUpgrade(value)
        }
    }

    private fun buyUpgrade(value: Int) {
        when (value) {
            1 -> {
                mineSpeed.floatValue *= 1.3f
                increaseGold(-30 * upgradeLevelMining.intValue)
                upgradeLevelMining.intValue += 1
            }
            2 -> {
                increaseGold(-30 * upgradeLevelAuto.intValue)
                upgradeLevelAuto.intValue += 1
            }
            3 -> {
                goldRate.floatValue *= 1.1f
                increaseGold(-30 * upgradeLevelGold.intValue)
                upgradeLevelGold.intValue += 1
            }
            4 -> {
                val price = 500
                if (gold.intValue >= price && !motionSensorEnabled.value) {
                    increaseGold(-price)
                    motionSensorEnabled.value = true
                }
            }
        }

        // ensure save asynchronously
        if (hasDb()) {
            viewModelScope.launch {
                try {
                    saveAllToDatabase()
                } catch (e: Exception) {
                    Log.e(TAG, "saveAll failed on buy_upgrade", e)
                }
            }
        }
    }

    // Handles Shake
    fun handleShake(linearAccel: FloatArray) {
        val magnitude = sqrt( linearAccel[0]*linearAccel[0] + linearAccel[1]*linearAccel[1] + linearAccel[2]*linearAccel[2] )
        val threshold = 5f
        val maxDecrease = 1f
        val scale = 0.5f
        if (motionSensorEnabled.value && magnitude > threshold) {
            val decrease = ((magnitude - threshold) * scale).coerceAtMost(maxDecrease)
            timeLeft = (timeLeft - decrease.toInt()).coerceAtLeast(0)
        }
    }


    // Bush Click
    fun clickBush() {
        timeLeft -= 1.3.pow(upgradeLevelMining.intValue-1).toInt()
        if (timeLeft < 0) timeLeft = 1
    }


    // Utilities

    fun formatTime(seconds: Int): String {
        val minutesPart = seconds / 60
        val secondsPart = seconds % 60
        return "%02d:%02d".format(minutesPart, secondsPart)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()

        // last-chance save
        if (hasDb()) {
            viewModelScope.launch {
                try {
                    saveAllToDatabase()
                } catch (e: Exception) {
                    Log.e(TAG, "saveAll failed in onCleared", e)
                }
            }
        }
    }

    // Database helpers (use ViewModel's db instance)

    // suspend, uses db
    suspend fun saveAllToDatabase() {
        if (!hasDb()) throw IllegalStateException("DB not set in ViewModel")
        // save settings
        db.settingsDao().saveSettings(
            SettingsEntity(
                volume = volume.floatValue,
                notificationsEnabled = notificationsEnabled.value,
                topBarColorR = topBarColorR.floatValue.toInt(),
                topBarColorG = topBarColorG.floatValue.toInt(),
                topBarColorB = topBarColorB.floatValue.toInt(),
                bottomBarColorR = bottomBarColorR.floatValue.toInt(),
                bottomBarColorG = bottomBarColorG.floatValue.toInt(),
                bottomBarColorB = bottomBarColorB.floatValue.toInt()
            )
        )

        // save game state
        db.gamestateDao().saveGameState(
            GameStateEntity(
                gold = gold.intValue,
                upgradeLevelGold = upgradeLevelGold.intValue,
                upgradeLevelMining = upgradeLevelMining.intValue,
                upgradeLevelAuto = upgradeLevelAuto.intValue,
                currentNumber = currentNumber,
                timeLeft = timeLeft,
                motionSensorEnabled = motionSensorEnabled.value
            )
        )

        // save collected mons
        collected.forEachIndexed { index, count ->
            db.monDao().save(CollectedMonEntity(monIndex = index, count = count))
        }
    }

    // blocking wrapper for critical saves
    fun saveAllBlocking() {
        if (!hasDb()) return
        try {
            runBlocking {
                saveAllToDatabase()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Blocking save failed", e)
        }
    }

    // safe save with logging
    fun saveAllSafely() {
        if (!hasDb()) return
        viewModelScope.launch {
            try {
                saveAllToDatabase()
            } catch (e: Exception) {
                Log.e(TAG, "Async save failed", e)
            }
        }
    }

    // load all from DB
    fun loadAllFromDatabase() {
        if (!hasDb()) return
        viewModelScope.launch {
            // settings
            db.settingsDao().getSettings()?.let { s ->
                volume.floatValue = s.volume
                notificationsEnabled.value = s.notificationsEnabled
                topBarColorR.floatValue = s.topBarColorR.toFloat()
                topBarColorG.floatValue = s.topBarColorG.toFloat()
                topBarColorB.floatValue = s.topBarColorB.toFloat()
                bottomBarColorR.floatValue = s.bottomBarColorR.toFloat()
                bottomBarColorG.floatValue = s.bottomBarColorG.toFloat()
                bottomBarColorB.floatValue = s.bottomBarColorB.toFloat()
            }

            // gamestate
            db.gamestateDao().getGameState()?.let { g ->
                gold.intValue = g.gold
                upgradeLevelGold.intValue = g.upgradeLevelGold
                upgradeLevelMining.intValue = g.upgradeLevelMining
                upgradeLevelAuto.intValue = g.upgradeLevelAuto
                currentNumber = g.currentNumber
                timeLeft = g.timeLeft
                motionSensorEnabled.value = g.motionSensorEnabled
                currentMon = generateMonFromInt()
            }

            // collected mons
            val mons = db.monDao().getAll()
            mons.forEach { collected[it.monIndex] = it.count }
        }
    }

    fun resetGame() {

        // Reset all variables
        gold.intValue = 0
        upgradeLevelGold.intValue = 1
        upgradeLevelMining.intValue = 1
        upgradeLevelAuto.intValue = 1
        currentNumber = 0
        timeLeft = 10
        currentMon = generateMonFromInt()
        multiplier = 1
        motionSensorEnabled.value = false
        collected.fill(0)

        // Reset settings
        volume.floatValue = 1.0f
        notificationsEnabled.value = false
        topBarColorR.floatValue = 34f
        topBarColorG.floatValue = 34f
        topBarColorB.floatValue = 34f
        bottomBarColorR.floatValue = 50f
        bottomBarColorG.floatValue = 100f
        bottomBarColorB.floatValue = 100f

        // Save all to database
        viewModelScope.launch {
            saveAllToDatabase()
        }
    }

}


