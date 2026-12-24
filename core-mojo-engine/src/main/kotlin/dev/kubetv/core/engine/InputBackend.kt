package dev.kubetv.core.engine

import dev.kubetv.core.model.InputMode

/**
 * Maps high-level KubeTV input preferences to MojoLauncher's Platform facade
 * (GLFW / SDL3 WSI backends and customizable touch overlay).
 */
data class InputConfiguration(
    val mode: InputMode,
    val enableSdl3GamepadBackend: Boolean,
    val showTouchOverlay: Boolean,
    val enableDpadCursorEmulation: Boolean,
    val hapticFeedbackOnMobile: Boolean,
) {
    companion object {
        fun defaultFor(isAndroidTv: Boolean): InputConfiguration =
            if (isAndroidTv) {
                InputConfiguration(
                    mode = InputMode.TV_DPAD_HYBRID,
                    enableSdl3GamepadBackend = true,
                    showTouchOverlay = false,
                    enableDpadCursorEmulation = true,
                    hapticFeedbackOnMobile = false,
                )
            } else {
                InputConfiguration(
                    mode = InputMode.TOUCH_CONTROLS,
                    enableSdl3GamepadBackend = true,
                    showTouchOverlay = true,
                    enableDpadCursorEmulation = false,
                    hapticFeedbackOnMobile = true,
                )
            }
    }
}
