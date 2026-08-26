package com.example

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.theme.AmberGlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class BulbColorPreset(
    val name: String,
    val primaryColor: Color,
    val glowColor: Color,
    val coreColor: Color
)

val BulbPresets = listOf(
    BulbColorPreset(
        name = "Теплый янтарь",
        primaryColor = Color(0xFFFFB703),
        glowColor = Color(0xFFFF9E00),
        coreColor = Color(0xFFFFFBEA)
    ),
    BulbColorPreset(
        name = "Дневной белый",
        primaryColor = Color(0xFFE2E8F0),
        glowColor = Color(0xFF94A3B8),
        coreColor = Color(0xFFFFFFFF)
    ),
    BulbColorPreset(
        name = "Неоновый циан",
        primaryColor = Color(0xFF00E5FF),
        glowColor = Color(0xFF00B4D8),
        coreColor = Color(0xFFE0F7FA)
    ),
    BulbColorPreset(
        name = "Сигнальный красный",
        primaryColor = Color(0xFFFF3366),
        glowColor = Color(0xFFD90429),
        coreColor = Color(0xFFFFE5EC)
    ),
    BulbColorPreset(
        name = "Изумрудный",
        primaryColor = Color(0xFF10B981),
        glowColor = Color(0xFF059669),
        coreColor = Color(0xFFECFDF5)
    )
)

data class FlashlightUiState(
    val isFlashlightOn: Boolean = false,
    val isBulbOn: Boolean = false,
    val isStrobeOn: Boolean = false,
    val strobeFrequencyHz: Float = 5.0f,
    val isFlashHardwareAvailable: Boolean = true,
    // Real-time rendering states (handles strobe blinking)
    val isBulbVisuallyLit: Boolean = false,
    val isFlashVisuallyLit: Boolean = false,
    val selectedColorPresetIndex: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val flashlightManager = FlashlightManager(application.applicationContext)

    private val _uiState = MutableStateFlow(
        FlashlightUiState(
            isFlashHardwareAvailable = flashlightManager.isFlashAvailable
        )
    )
    val uiState: StateFlow<FlashlightUiState> = _uiState.asStateFlow()

    private var strobeJob: Job? = null

    init {
        _uiState.update { it.copy(isFlashHardwareAvailable = flashlightManager.isFlashAvailable) }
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

    fun toggleStrobe() {
        val newState = !_uiState.value.isStrobeOn
        _uiState.update { it.copy(isStrobeOn = newState) }
        syncLightStates()
    }

    fun setStrobeFrequency(frequencyHz: Float) {
        val clamped = frequencyHz.coerceIn(1.0f, 25.0f)
        _uiState.update { it.copy(strobeFrequencyHz = clamped) }
        if (_uiState.value.isStrobeOn) {
            restartStrobeLoop()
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

    private fun syncLightStates() {
        val state = _uiState.value
        if (state.isStrobeOn && (state.isFlashlightOn || state.isBulbOn)) {
            restartStrobeLoop()
        } else {
            stopStrobeLoop()
            // Steady state
            val torchState = state.isFlashlightOn
            val bulbState = state.isBulbOn
            flashlightManager.setTorch(torchState)
            _uiState.update {
                it.copy(
                    isFlashVisuallyLit = torchState,
                    isBulbVisuallyLit = bulbState
                )
            }
        }
    }

    private fun restartStrobeLoop() {
        strobeJob?.cancel()
        strobeJob = viewModelScope.launch {
            while (isActive) {
                val state = _uiState.value
                if (!state.isStrobeOn || (!state.isFlashlightOn && !state.isBulbOn)) {
                    break
                }

                val freq = state.strobeFrequencyHz.coerceIn(1.0f, 25.0f)
                val periodMs = (1000f / freq).toLong()
                val onDurationMs = (periodMs / 2).coerceAtLeast(20L)
                val offDurationMs = (periodMs - onDurationMs).coerceAtLeast(20L)

                // 1. ON phase
                if (state.isFlashlightOn) {
                    flashlightManager.setTorch(true)
                }
                _uiState.update {
                    it.copy(
                        isFlashVisuallyLit = state.isFlashlightOn,
                        isBulbVisuallyLit = state.isBulbOn
                    )
                }
                delay(onDurationMs)

                // 2. OFF phase
                if (state.isFlashlightOn) {
                    flashlightManager.setTorch(false)
                }
                _uiState.update {
                    it.copy(
                        isFlashVisuallyLit = false,
                        isBulbVisuallyLit = false
                    )
                }
                delay(offDurationMs)
            }

            // Restore steady state on loop exit
            val finalState = _uiState.value
            if (!finalState.isStrobeOn) {
                flashlightManager.setTorch(finalState.isFlashlightOn)
                _uiState.update {
                    it.copy(
                        isFlashVisuallyLit = finalState.isFlashlightOn,
                        isBulbVisuallyLit = finalState.isBulbOn
                    )
                }
            } else {
                flashlightManager.setTorch(false)
                _uiState.update {
                    it.copy(
                        isFlashVisuallyLit = false,
                        isBulbVisuallyLit = false
                    )
                }
            }
        }
    }

    private fun stopStrobeLoop() {
        strobeJob?.cancel()
        strobeJob = null
    }

    fun onPause() {
        // Safe turn off when activity goes to background to prevent accidental battery drain
        flashlightManager.turnOff()
        stopStrobeLoop()
        _uiState.update {
            it.copy(
                isFlashVisuallyLit = false,
                isBulbVisuallyLit = false
            )
        }
    }

    fun onResume() {
        syncLightStates()
    }

    override fun onCleared() {
        super.onCleared()
        flashlightManager.turnOff()
        stopStrobeLoop()
    }
}
