package com.example

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.util.Log

class FlashlightManager(private val context: Context) {
    private val cameraManager: CameraManager? = try {
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    } catch (e: Exception) {
        null
    }

    private var cameraIdWithFlash: String? = null
    var isFlashAvailable: Boolean = false
        private set

    private var currentTorchState: Boolean = false

    init {
        checkFlashAvailability()
    }

    fun checkFlashAvailability(): Boolean {
        val hasSystemFlash = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
        if (!hasSystemFlash || cameraManager == null) {
            isFlashAvailable = false
            return false
        }

        try {
            val cameraIds = cameraManager.cameraIdList
            for (id in cameraIds) {
                val characteristics = cameraManager.getCameraCharacteristics(id)
                val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
                // Prefer back camera flash
                if (hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    cameraIdWithFlash = id
                    isFlashAvailable = true
                    return true
                }
            }

            // Fallback to any camera with flash if no back camera flash
            for (id in cameraIds) {
                val characteristics = cameraManager.getCameraCharacteristics(id)
                val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                if (hasFlash) {
                    cameraIdWithFlash = id
                    isFlashAvailable = true
                    return true
                }
            }
        } catch (e: Exception) {
            Log.e("FlashlightManager", "Error checking camera flash: ${e.message}")
        }

        isFlashAvailable = cameraIdWithFlash != null
        return isFlashAvailable
    }

    fun setTorch(enabled: Boolean): Boolean {
        if (!isFlashAvailable || cameraIdWithFlash == null || cameraManager == null) {
            currentTorchState = false
            return false
        }

        return try {
            cameraManager.setTorchMode(cameraIdWithFlash!!, enabled)
            currentTorchState = enabled
            true
        } catch (e: CameraAccessException) {
            Log.e("FlashlightManager", "CameraAccessException: ${e.message}")
            currentTorchState = false
            false
        } catch (e: Exception) {
            Log.e("FlashlightManager", "Error setting torch mode: ${e.message}")
            currentTorchState = false
            false
        }
    }

    fun turnOff() {
        if (currentTorchState) {
            setTorch(false)
        }
    }
}
