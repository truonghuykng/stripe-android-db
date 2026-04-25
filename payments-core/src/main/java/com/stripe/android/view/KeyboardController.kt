package com.stripe.android.view

import android.app.Activity
import android.content.Context
import android.graphics.Rect
import android.view.ViewTreeObserver
import android.view.inputmethod.InputMethodManager
import androidx.annotation.RestrictTo
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP) // For paymentsheet
class KeyboardController(
    private val activity: Activity
) {
    private val inputMethodManager: InputMethodManager =
        activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    /**
     * Check if virtual keyboard is currently visible.
     * Uses WindowInsets to detect actual keyboard visibility, not just input focus.
     */
    val isKeyboardVisible: Boolean
        @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP) // For paymentsheet
        get() {
            val rootView = activity.window?.decorView?.rootView ?: return false
            val insets = ViewCompat.getRootWindowInsets(rootView)

            return if (insets != null) {
                // Check if IME (keyboard) is visible using WindowInsets
                insets.isVisible(WindowInsetsCompat.Type.ime())
            } else {
                // Fallback: Check if keyboard is taking up significant screen space
                val rect = Rect()
                rootView.getWindowVisibleDisplayFrame(rect)
                val screenHeight = rootView.height
                val keypadHeight = screenHeight - rect.bottom

                // If keyboard takes more than 15% of screen, consider it visible
                keypadHeight > screenHeight * 0.15
            }
        }

    /**
     * Hide virtual keyboard
     */
    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP) // For paymentsheet
    @JvmSynthetic
    fun hide() {
        if (inputMethodManager.isAcceptingText) {
            inputMethodManager.hideSoftInputFromWindow(
                activity.currentFocus?.windowToken,
                0
            )
        }
    }
}
