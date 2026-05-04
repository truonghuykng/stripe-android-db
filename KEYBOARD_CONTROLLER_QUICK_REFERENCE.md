# KeyboardController Quick Reference Guide

## Problem Solved
Previously, the `KeyboardController` could only check if the keyboard was visible and hide it. There was no built-in way to automatically disable input views when the keyboard was hidden, which could lead to poor UX where users might tap on input fields when the keyboard is not visible.

## Solution Implemented
Enhanced `KeyboardController` with automatic input view management and keyboard visibility monitoring.

---

## API Reference

### Properties

#### `isKeyboardVisible: Boolean`
- **Usage**: Check if keyboard is currently visible
- **Returns**: `true` if keyboard is visible, `false` otherwise
- **Example**:
  ```kotlin
  if (keyboardController.isKeyboardVisible) {
      // Keyboard is visible
  }
  ```

### Methods

#### `hide(disableInputView: View? = null)`
Hide the keyboard with optional input view disabling.

**Parameters:**
- `disableInputView` (optional): View to disable when keyboard is hidden

**Example:**
```kotlin
// Just hide keyboard
keyboardController.hide()

// Hide keyboard and disable input field
keyboardController.hide(disableInputView = myInputField)
```

#### `setKeyboardVisibilityListener(inputView: View? = null, listener: OnKeyboardVisibilityListener? = null)`
Set up automatic keyboard visibility monitoring.

**Parameters:**
- `inputView` (optional): View to auto-enable/disable based on keyboard state
- `listener` (optional): Callback for keyboard visibility changes

**Auto-behavior when `inputView` is provided:**
- ✅ View is **enabled** when keyboard is visible
- ❌ View is **disabled** when keyboard is hidden
- 🎯 Focus is cleared when keyboard is hidden

**Example 1 - Auto-disable only:**
```kotlin
keyboardController.setKeyboardVisibilityListener(
    inputView = myInputField
)
```

**Example 2 - Auto-disable + custom handling:**
```kotlin
keyboardController.setKeyboardVisibilityListener(
    inputView = myInputField,
    listener = object : KeyboardController.OnKeyboardVisibilityListener {
        override fun onKeyboardVisibilityChanged(isVisible: Boolean) {
            // Your custom logic
            updateUI(isVisible)
        }
    }
)
```

**Example 3 - Only listen (no auto-disable):**
```kotlin
keyboardController.setKeyboardVisibilityListener(
    inputView = null,
    listener = object : KeyboardController.OnKeyboardVisibilityListener {
        override fun onKeyboardVisibilityChanged(isVisible: Boolean) {
            // Your custom logic
        }
    }
)
```

#### `cleanup()`
Remove all listeners and clean up resources.

**⚠️ IMPORTANT**: Always call this in `onDestroy()` to prevent memory leaks!

**Example:**
```kotlin
override fun onDestroy() {
    super.onDestroy()
    keyboardController.cleanup()
}
```

---

## Complete Integration Example (Payment Form)

```kotlin
class MyPaymentActivity : AppCompatActivity() {
    private val keyboardController by lazy { KeyboardController(this) }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)
        
        val inputField = findViewById<EditText>(R.id.card_input)
        val submitButton = findViewById<Button>(R.id.submit_button)
        
        // Monitor keyboard visibility WITHOUT auto-disabling fields
        // This supports the two-tap dismiss pattern
        keyboardController.setKeyboardVisibilityListener(
            listener = object : KeyboardController.OnKeyboardVisibilityListener {
                override fun onKeyboardVisibilityChanged(isVisible: Boolean) {
                    // You can adjust UI when keyboard state changes
                    Log.d("Keyboard", "Keyboard ${if (isVisible) "shown" else "hidden"}")
                }
            }
        )
        
        // Implement two-tap dismiss on root view
        rootView.setOnClickListener {
            if (keyboardController.isKeyboardVisible) {
                // First tap: hide keyboard (reveals submit button in landscape)
                keyboardController.hide()
            } else {
                // Second tap: dismiss activity/sheet
                finish()
            }
        }
        
        // Submit button click
        submitButton.setOnClickListener {
            if (keyboardController.isKeyboardVisible) {
                keyboardController.hide()
            }
            processPayment()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        keyboardController.cleanup() // ⚠️ Important!
    }
}
```

---

## Interface Definition

```kotlin
interface OnKeyboardVisibilityListener {
    /**
     * Called when keyboard visibility changes
     * @param isVisible true if keyboard is now visible, false if hidden
     */
    fun onKeyboardVisibilityChanged(isVisible: Boolean)
}
```

---

## Implementation Details

### How Keyboard Visibility is Detected

1. **Modern Android (API 30+)**: Uses `WindowInsetsCompat` to check IME visibility
2. **Older Android**: Falls back to screen height calculation
3. **Threshold**: Keyboard is considered visible if it takes >15% of screen space

### Thread Safety

- ✅ All operations run on the main thread
- ✅ Uses View's ViewTreeObserver for layout changes
- ✅ Safe for UI operations

### Performance

- ✅ Minimal overhead - only tracks changes when listener is set
- ✅ State tracking prevents redundant notifications
- ✅ Efficient cleanup of listeners

---

## Common Use Cases

### 1. Payment Form with Two-Tap Dismiss (Recommended)
```kotlin
// Monitor keyboard without auto-disabling fields
keyboardController.setKeyboardVisibilityListener(
    listener = object : KeyboardController.OnKeyboardVisibilityListener {
        override fun onKeyboardVisibilityChanged(isVisible: Boolean) {
            // Optional: adjust UI when keyboard state changes
        }
    }
)

// Implement two-tap dismiss
rootView.setOnClickListener {
    if (keyboardController.isKeyboardVisible) {
        keyboardController.hide()  // First tap: hide keyboard
    } else {
        dismissSheet()  // Second tap: dismiss
    }
}
```

### 2. Search Bar (Auto-Clear Results)
```kotlin
keyboardController.setKeyboardVisibilityListener(
    listener = object : KeyboardController.OnKeyboardVisibilityListener {
        override fun onKeyboardVisibilityChanged(isVisible: Boolean) {
            // Show/hide search results with keyboard
            searchResultsLayout.isVisible = isVisible
        }
    }
)
```

### 3. Modal with Auto-Disable (Use with Caution)
```kotlin
// Only use auto-disable when you specifically want fields disabled
keyboardController.setKeyboardVisibilityListener(
    inputView = modalInputField,
    autoDisableInputView = true,  // Explicitly enable
    listener = object : KeyboardController.OnKeyboardVisibilityListener {
        override fun onKeyboardVisibilityChanged(isVisible: Boolean) {
            // Custom handling
        }
    }
)
```

---

## Testing Checklist

- [ ] Input field disabled when keyboard is hidden
- [ ] Input field enabled when keyboard is shown
- [ ] No memory leaks (use LeakCanary)
- [ ] Works on different screen sizes
- [ ] Works in landscape/portrait orientations
- [ ] Multiple input fields work correctly
- [ ] Custom listeners receive callbacks
- [ ] cleanup() called in onDestroy()

---

## Migration from Old Code

### Before (just hiding keyboard):
```kotlin
if (keyboardController.isKeyboardVisible) {
    keyboardController.hide()
}
```

### After (hide + disable input):
```kotlin
if (keyboardController.isKeyboardVisible) {
    keyboardController.hide(disableInputView = myInputField)
}
```

### Or use automatic management:
```kotlin
// Set up once in onCreate
keyboardController.setKeyboardVisibilityListener(inputView = myInputField)

// Don't forget cleanup in onDestroy
override fun onDestroy() {
    super.onDestroy()
    keyboardController.cleanup()
}
```

---

## Troubleshooting

### Input field not disabling?
- ✅ Check that you're passing the correct view to `inputView` parameter
- ✅ Verify keyboard is actually hiding (check with `isKeyboardVisible`)

### Memory leak detected?
- ⚠️ Make sure you call `cleanup()` in `onDestroy()`

### Listener not being called?
- ✅ Check that keyboard visibility actually changed
- ✅ Verify the view is attached to the window

### Input field stays disabled after keyboard shown?
- ✅ Make sure you're not manually disabling it elsewhere in your code
- ✅ Check that the listener is not being set multiple times

---

## Files Modified

1. **KeyboardController.kt** - Enhanced with new features
   - Location: `/payments-core/src/main/java/com/stripe/android/view/KeyboardController.kt`
   
2. **BaseSheetActivity.kt** - Added cleanup call
   - Location: `/paymentsheet/src/main/java/com/stripe/android/paymentsheet/ui/BaseSheetActivity.kt`

---

## Additional Documentation

- Full implementation summary: `KEYBOARD_VISIBILITY_CHANGES_SUMMARY.md`
- Usage guide: `payments-core/KEYBOARD_CONTROLLER_USAGE.md`



