package com.example

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.util.AudioBeatDetector
import com.example.util.MorseCodeHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class BulbColorPreset(
    val nameRes: Int,
    val primaryColor: Color,
    val glowColor: Color,
    val coreColor: Color
)

val BulbPresets = listOf(
    BulbColorPreset(
        nameRes = R.string.preset_warm_amber,
        primaryColor = Color(0xFFFFB703),
        glowColor = Color(0xFFFF9E00),
        coreColor = Color(0xFFFFFBEA)
    ),
    BulbColorPreset(
        nameRes = R.string.preset_daylight_white,
        primaryColor = Color(0xFFE2E8F0),
        glowColor = Color(0xFF94A3B8),
        coreColor = Color(0xFFFFFFFF)
    ),
    BulbColorPreset(
        nameRes = R.string.preset_neon_cyan,
        primaryColor = Color(0xFF00E5FF),
        glowColor = Color(0xFF00B4D8),
        coreColor = Color(0xFFE0F7FA)
    ),
    BulbColorPreset(
        nameRes = R.string.preset_signal_red,
        primaryColor = Color(0xFFFF3366),
        glowColor = Color(0xFFD90429),
        coreColor = Color(0xFFFFE5EC)
    ),
    BulbColorPreset(
        nameRes = R.string.preset_emerald_green,
        primaryColor = Color(0xFF10B981),
        glowColor = Color(0xFF059669),
        coreColor = Color(0xFFECFDF5)
    )
)

enum class FlashlightMode(val titleRes: Int) {
    LIGHT(R.string.mode_light),
    STROBE(R.string.mode_strobe),
    DISCO(R.string.mode_disco),
    MORSE(R.string.mode_morse)
}

data class FlashlightUiState(
    val mode: FlashlightMode = FlashlightMode.LIGHT,
    val isFlashlightOn: Boolean = false,
    val isBulbOn: Boolean = false,
    val isFlashHardwareAvailable: Boolean = true,
    // Real-time rendering states
    val isBulbVisuallyLit: Boolean = false,
    val isFlashVisuallyLit: Boolean = false,
    val selectedColorPresetIndex: Int = 0,
    // Strobe parameters
    val strobeFrequencyHz: Float = 5.0f,
    // Disco parameters (0.01s - 0.50s)
    val discoDurationSec: Float = 0.08f,
    val discoAudioLevel: Float = 0f,
    val hasAudioPermission: Boolean = false,
    // Morse parameters
    val morseText: String = "SOS",
    val morseEncodedText: String = "... --- ...",
    val currentMorseIndex: Int = -1
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val flashlightManager = FlashlightManager(application.applicationContext)

    private val _uiState = MutableStateFlow(
        FlashlightUiState(
            isFlashHardwareAvailable = flashlightManager.isFlashAvailable,
            morseEncodedText = MorseCodeHelper.encodeToMorse("SOS")
        )
    )
    val uiState: StateFlow<FlashlightUiState> = _uiState.asStateFlow()

    private var activeModeJob: Job? = null
    private var discoFlashJob: Job? = null

    private val audioBeatDetector = AudioBeatDetector(
        onBeatDetected = {
            onAudioBeat()
        },
        onAudioLevelChanged = { level ->
            _uiState.update { it.copy(discoAudioLevel = level) }
        }
    )

    init {
        _uiState.update { it.copy(isFlashHardwareAvailable = flashlightManager.isFlashAvailable) }
    }

    fun setMode(mode: FlashlightMode) {
        _uiState.update { it.copy(mode = mode) }
        syncLightStates()
    }

    fun toggleFlashlight() {
        val newState = !_uiState.value.isFlashlightOn
        _uiState.update { it.copy(isFlashlightOn = newState) }
        syncLightStates()
    }

    fun toggleBulb() {
        val newState = !_uiState.value.isBulbOn
        _uiState.update { it.copy(isBulbOn = newState) }
        syncLightStates()
    }

    fun setStrobeFrequency(frequencyHz: Float) {
        val clamped = frequencyHz.coerceIn(1.0f, 25.0f)
        _uiState.update { it.copy(strobeFrequencyHz = clamped) }
        if (_uiState.value.mode == FlashlightMode.STROBE && isAnyLightActive()) {
            restartCurrentMode()
        }
    }

    fun setDiscoDuration(durationSec: Float) {
        val clamped = durationSec.coerceIn(0.01f, 0.50f)
        _uiState.update { it.copy(discoDurationSec = clamped) }
    }

    fun setAudioPermissionGranted(granted: Boolean) {
        _uiState.update { it.copy(hasAudioPermission = granted) }
        if (_uiState.value.mode == FlashlightMode.DISCO && isAnyLightActive()) {
            syncLightStates()
        }
    }

    fun setMorseText(text: String) {
        val filtered = text.take(60)
        val encoded = MorseCodeHelper.encodeToMorse(filtered)
        _uiState.update { it.copy(morseText = filtered, morseEncodedText = encoded) }
        if (_uiState.value.mode == FlashlightMode.MORSE && isAnyLightActive()) {
            restartCurrentMode()
        }
    }

    fun selectColorPreset(index: Int) {
        if (index in BulbPresets.indices) {
            _uiState.update { it.copy(selectedColorPresetIndex = index) }
        }
    }

    fun refreshHardwareState() {
        val available = flashlightManager.checkFlashAvailability()
        _uiState.update { it.copy(isFlashHardwareAvailable = available) }
    }

    private fun isAnyLightActive(): Boolean {
        return _uiState.value.isFlashlightOn || _uiState.value.isBulbOn
    }

    private fun syncLightStates() {
        val state = _uiState.value
        stopAllModes()

        if (!isAnyLightActive()) {
            // Turn everything off
            flashlightManager.setTorch(false)
            _uiState.update {
                it.copy(
                    isFlashVisuallyLit = false,
                    isBulbVisuallyLit = false,
                    currentMorseIndex = -1
                )
            }
            return
        }

        when (state.mode) {
            FlashlightMode.LIGHT -> {
                flashlightManager.setTorch(state.isFlashlightOn)
                _uiState.update {
                    it.copy(
                        isFlashVisuallyLit = state.isFlashlightOn,
                        isBulbVisuallyLit = state.isBulbOn
                    )
                }
            }
            FlashlightMode.STROBE -> {
                startStrobeMode()
            }
            FlashlightMode.DISCO -> {
                startDiscoMode()
            }
            FlashlightMode.MORSE -> {
                startMorseMode()
            }
        }
    }

    private fun restartCurrentMode() {
        syncLightStates()
    }

    private fun startStrobeMode() {
        activeModeJob = viewModelScope.launch {
            while (isActive) {
                val state = _uiState.value
                if (state.mode != FlashlightMode.STROBE || !isAnyLightActive()) break

                val freq = state.strobeFrequencyHz.coerceIn(1.0f, 25.0f)
                val periodMs = (1000f / freq).toLong()
                val onDurationMs = (periodMs / 2).coerceAtLeast(15L)
                val offDurationMs = (periodMs - onDurationMs).coerceAtLeast(15L)

                // 1. ON phase
                if (state.isFlashlightOn) flashlightManager.setTorch(true)
                _uiState.update {
                    it.copy(
                        isFlashVisuallyLit = state.isFlashlightOn,
                        isBulbVisuallyLit = state.isBulbOn
                    )
                }
                delay(onDurationMs)

                // 2. OFF phase
                if (state.isFlashlightOn) flashlightManager.setTorch(false)
                _uiState.update {
                    it.copy(
                        isFlashVisuallyLit = false,
                        isBulbVisuallyLit = false
                    )
                }
                delay(offDurationMs)
            }
        }
    }

    private fun startDiscoMode() {
        // Prepare initial dark state waiting for sound beat
        flashlightManager.setTorch(false)
        _uiState.update {
            it.copy(
                isFlashVisuallyLit = false,
                isBulbVisuallyLit = false
            )
        }
        if (_uiState.value.hasAudioPermission) {
            audioBeatDetector.start(viewModelScope)
        }
    }

    private fun onAudioBeat() {
        val state = _uiState.value
        if (state.mode != FlashlightMode.DISCO || !isAnyLightActive()) return

        val durationMs = (state.discoDurationSec * 1000L).toLong().coerceIn(10L, 500L)

        discoFlashJob?.cancel()
        discoFlashJob = viewModelScope.launch {
            if (state.isFlashlightOn) flashlightManager.setTorch(true)
            _uiState.update {
                it.copy(
                    isFlashVisuallyLit = state.isFlashlightOn,
                    isBulbVisuallyLit = state.isBulbOn
                )
            }

            delay(durationMs)

            if (state.isFlashlightOn) flashlightManager.setTorch(false)
            _uiState.update {
                it.copy(
                    isFlashVisuallyLit = false,
                    isBulbVisuallyLit = false
                )
            }
        }
    }

    private fun startMorseMode() {
        activeModeJob = viewModelScope.launch {
            val unitTimeMs = 140L // Standard Morse base dot duration

            while (isActive) {
                val state = _uiState.value
                if (state.mode != FlashlightMode.MORSE || !isAnyLightActive()) break

                val text = state.morseText.ifEmpty { "SOS" }.uppercase()

                for ((charIndex, char) in text.withIndex()) {
                    if (!isActive || !isAnyLightActive()) break

                    _uiState.update { it.copy(currentMorseIndex = charIndex) }

                    if (char == ' ') {
                        // Word gap (7 units minus intra-char space)
                        delay(unitTimeMs * 4)
                        continue
                    }

                    val morseSymbols = MorseCodeHelper.getMorseForChar(char) ?: continue

                    for (symbol in morseSymbols) {
                        if (!isActive || !isAnyLightActive()) break

                        val onDurationMs = if (symbol == '-') unitTimeMs * 3 else unitTimeMs

                        // FLASH ON
                        if (state.isFlashlightOn) flashlightManager.setTorch(true)
                        _uiState.update {
                            it.copy(
                                isFlashVisuallyLit = state.isFlashlightOn,
                                isBulbVisuallyLit = state.isBulbOn
                            )
                        }
                        delay(onDurationMs)

                        // FLASH OFF (intra-character symbol space = 1 unit)
                        if (state.isFlashlightOn) flashlightManager.setTorch(false)
                        _uiState.update {
                            it.copy(
                                isFlashVisuallyLit = false,
                                isBulbVisuallyLit = false
                            )
                        }
                        delay(unitTimeMs)
                    }

                    // Character gap = 3 units (1 unit already spent after last symbol)
                    delay(unitTimeMs * 2)
                }

                // Pause before repeating message loop
                _uiState.update { it.copy(currentMorseIndex = -1) }
                delay(unitTimeMs * 7)
            }
        }
    }

    private fun stopAllModes() {
        activeModeJob?.cancel()
        activeModeJob = null
        discoFlashJob?.cancel()
        discoFlashJob = null
        audioBeatDetector.stop()
    }

    fun onPause() {
        flashlightManager.turnOff()
        stopAllModes()
        _uiState.update {
            it.copy(
                isFlashVisuallyLit = false,
                isBulbVisuallyLit = false,
                currentMorseIndex = -1
            )
        }
    }

    fun onResume() {
        syncLightStates()
    }

    override fun onCleared() {
        super.onCleared()
        flashlightManager.turnOff()
        stopAllModes()
    }
}
