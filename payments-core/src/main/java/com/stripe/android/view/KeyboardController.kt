package com.stripe.android.view

import android.app.Activity
import android.content.Context
import android.graphics.Rect
import android.view.View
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

    private var keyboardVisibilityListener: OnKeyboardVisibilityListener? = null
    private var globalLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null
    private var lastKeyboardVisibility = false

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
     * Hide virtual keyboard and optionally disable the input view
     */
    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP) // For paymentsheet
    @JvmSynthetic
    fun hide(disableInputView: View? = null) {
        if (inputMethodManager.isAcceptingText) {
            inputMethodManager.hideSoftInputFromWindow(
                activity.currentFocus?.windowToken,
                0
            )
            // Disable input view if provided
            disableInputView?.let {
                it.isEnabled = false
                it.isFocusable = false
            }
        }
    }

    /**
     * Set up keyboard visibility listener to monitor keyboard state changes
     * 
     * @param inputView Optional view to automatically manage based on keyboard state
     * @param autoDisableInputView If true, automatically disable/enable inputView with keyboard (default: false)
     * @param listener Optional callback for keyboard visibility changes
     */
    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP) // For paymentsheet
    @JvmSynthetic
    fun setKeyboardVisibilityListener(
        inputView: View? = null,
        autoDisableInputView: Boolean = false,
        listener: OnKeyboardVisibilityListener? = null
    ) {
        this.keyboardVisibilityListener = listener

        val rootView = activity.window?.decorView?.rootView ?: return

        // Remove previous listener if exists
        globalLayoutListener?.let {
            rootView.viewTreeObserver.removeOnGlobalLayoutListener(it)
        }

        // Create new listener
        globalLayoutListener = ViewTreeObserver.OnGlobalLayoutListener {
            val isVisible = isKeyboardVisible
            
            // Only notify if state changed
            if (isVisible != lastKeyboardVisibility) {
                lastKeyboardVisibility = isVisible
                
                // Optionally auto-disable input view when keyboard is hidden
                if (autoDisableInputView) {
                    inputView?.let {
                        it.isEnabled = isVisible
                        it.isFocusable = isVisible
                        if (!isVisible) {
                            it.clearFocus()
                        }
                    }
                }
                
                // Notify listener
                listener?.onKeyboardVisibilityChanged(isVisible)
            }
        }

        rootView.viewTreeObserver.addOnGlobalLayoutListener(globalLayoutListener)
    }

    /**
     * Clean up listeners
     */
    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP) // For paymentsheet
    @JvmSynthetic
    fun cleanup() {
        globalLayoutListener?.let {
            activity.window?.decorView?.rootView?.viewTreeObserver?.removeOnGlobalLayoutListener(it)
        }
        globalLayoutListener = null
        keyboardVisibilityListener = null
    }

    /**
     * Interface for listening to keyboard visibility changes
     */
    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
    interface OnKeyboardVisibilityListener {
        fun onKeyboardVisibilityChanged(isVisible: Boolean)
    }
}
