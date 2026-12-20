package com.svgv.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

object AppMotion {
    // Timing ranges from design system (ms)
    const val BUTTON_FEEDBACK_MS = 130
    const val ICON_TRANSITION_MS = 180
    const val COMPONENT_TRANSITION_MS = 220
    const val BOTTOM_SHEET_MS = 320
    const val SCREEN_TRANSITION_MS = 280
    const val FAB_MENU_MS = 340

    val StandardEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    fun <T> screenTween() = tween<T>(
        durationMillis = SCREEN_TRANSITION_MS,
        easing = StandardEasing
    )

    fun <T> componentTween() = tween<T>(
        durationMillis = COMPONENT_TRANSITION_MS,
        easing = StandardEasing
    )

    fun <T> iconTween() = tween<T>(
        durationMillis = ICON_TRANSITION_MS,
        easing = StandardEasing
    )

    fun <T> springSnappy() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> springMenu() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = 380f
    )

    fun <T> springZoom() = spring<T>(
        dampingRatio = 0.85f,
        stiffness = Spring.StiffnessMediumLow
    )
}
