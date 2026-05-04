# KeyboardController Usage Guide

The `KeyboardController` class provides utilities to manage keyboard visibility and automatically disable/enable input views based on keyboard state.

## Features

1. **Check keyboard visibility** - Use `isKeyboardVisible` property
2. **Hide keyboard** - Use `hide()` method with optional view disabling
3. **Auto-disable input views** - Use `setKeyboardVisibilityListener()` for automatic input view management
4. **Cleanup** - Use `cleanup()` to prevent memory leaks

## Usage Examples

### 1. Basic Keyboard Visibility Check

```kotlin
val keyboardController = KeyboardController(activity)

if (keyboardController.isKeyboardVisible) {
    // Keyboard is currently visible
    keyboardController.hide()
}
```

### 2. Hide Keyboard and Disable Input View

```kotlin
val inputView = findViewById<EditText>(R.id.input_field)
keyboardController.hide(disableInputView = inputView)
```

### 3. Auto-Disable Input View When Keyboard is Hidden

```kotlin
class MyActivity : AppCompatActivity() {
    private val keyboardController by lazy { KeyboardController(this) }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val inputView = findViewById<EditText>(R.id.input_field)
        
        // Set up automatic input view management
        keyboardController.setKeyboardVisibilityListener(
            inputView = inputView,
            listener = object : KeyboardController.OnKeyboardVisibilityListener {
                override fun onKeyboardVisibilityChanged(isVisible: Boolean) {
                    // Handle keyboard visibility changes
                    if (isVisible) {
                        // Keyboard is shown - input view is automatically enabled
                        Log.d("Keyboard", "Keyboard shown")
                    } else {
                        // Keyboard is hidden - input view is automatically disabled
                        Log.d("Keyboard", "Keyboard hidden")
                    }
                }
            }
        )
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Important: Clean up to prevent memory leaks
        keyboardController.cleanup()
    }
}
```

### 4. Listen to Keyboard Changes Without Auto-Disabling

```kotlin
// Only listen to keyboard visibility changes without auto-disabling
keyboardController.setKeyboardVisibilityListener(
    inputView = null,
    listener = object : KeyboardController.OnKeyboardVisibilityListener {
        override fun onKeyboardVisibilityChanged(isVisible: Boolean) {
            // Custom handling
            updateUI(isVisible)
        }
    }
)
```

## Important Notes

1. **Always call `cleanup()`** in `onDestroy()` to prevent memory leaks from the global layout listener.

2. **Auto-disable behavior**: When you pass an `inputView` to `setKeyboardVisibilityListener()`, the view will automatically:
   - Be **enabled** when keyboard is visible
   - Be **disabled** when keyboard is hidden
   - Have focus cleared when keyboard is hidden

3. **Thread safety**: The keyboard visibility check uses the main thread's view hierarchy.

4. **Compatibility**: 
   - Uses `WindowInsetsCompat` for modern Android versions
   - Falls back to screen height calculation for older versions
   - Considers keyboard visible if it takes more than 15% of screen space

## Integration in BaseSheetActivity

In `BaseSheetActivity`, the keyboard controller is now automatically cleaned up:

```kotlin
override fun onDestroy() {
    super.onDestroy()
    viewModel.unregisterFromActivity()
    keyboardController.cleanup()  // Prevents memory leaks
}
```

To use the auto-disable feature in your sheet activities, call:

```kotlin
keyboardController.setKeyboardVisibilityListener(
    inputView = yourInputView,
    listener = null  // or provide a listener if you need custom handling
)
```

