# Payment Sheet - Two-Tap Dismiss & Keyboard Flow Test Guide

## Overview
This document describes the expected behavior for the payment sheet with proper keyboard handling and two-tap dismiss functionality, especially in landscape mode where the keyboard can cover the submit button.

---

## Expected Flow

### Test Scenario: Landscape Mode Payment Flow

#### 1. Present Payment Sheet
```kotlin
paymentSheet?.presentWithSetupIntent()
```
**Expected Result:**
- ✅ Payment sheet appears from bottom
- ✅ Form is visible with card input fields
- ✅ Submit button is visible at bottom
- ✅ Keyboard is NOT yet visible

---

#### 2. Tap Card Number Field
**Action:** Tap on the card number input field

**Expected Result:**
- ✅ Card number field receives focus
- ✅ Keyboard appears (especially important in landscape mode)
- ✅ Keyboard may cover the submit button (this is normal in landscape)
- ✅ Input field is enabled and ready for input
- ✅ Cursor is blinking in the field

---

#### 3. First Tap Outside Bottom Sheet
**Action:** Tap anywhere outside the bottom sheet (on the dimmed background)

**Expected Result:**
- ✅ Keyboard hides smoothly
- ✅ Submit button becomes visible (previously covered by keyboard in landscape)
- ✅ **Input fields remain enabled** (user can still interact with the form)
- ✅ **Payment sheet stays open** (does NOT dismiss)
- ✅ Form data is preserved
- ✅ Focus is cleared from input fields

**Code Implementation:**
```kotlin
// In BaseSheetActivity.kt - updateRootViewClickHandling()
rootView.setOnClickListener {
    if (keyboardController.isKeyboardVisible) {
        keyboardController.hide()  // First tap: just hide keyboard
    } else {
        viewModel.onUserCancel()   // Second tap: dismiss sheet
    }
}
```

---

#### 4. Second Tap Outside Bottom Sheet
**Action:** Tap outside the bottom sheet again (keyboard is already hidden)

**Expected Result:**
- ✅ Payment sheet dismisses completely
- ✅ User returns to the previous screen
- ✅ Result is `PaymentSheetResult.Canceled`

---

#### 5. Test Green Arrow Key (IME Action)
**Action:** 
1. Focus on card number field
2. Type card number until field is full
3. Press the green arrow/next button on the keyboard

**Expected Result:**
- ✅ Focus automatically moves to next field (expiry date)
- ✅ Keyboard remains visible
- ✅ Can continue typing in the next field

**Action:** 
1. Fill all fields and focus on the last field (CVC)
2. Press the green arrow/done button on the keyboard

**Expected Result:**
- ✅ Keyboard hides
- ✅ Submit button becomes visible
- ✅ Form is ready to submit

**Code Implementation:**
```kotlin
// In TextFieldUI.kt - KeyboardActions
KeyboardActions(
    onNext = {
        focusManager.moveFocus(FocusDirection.Next)
    },
    onDone = {
        focusManager.clearFocus(true)
    }
)
```

---

## Key Implementation Details

### 1. Two-Tap Dismiss Logic
Located in: `BaseSheetActivity.kt` → `updateRootViewClickHandling()`

```kotlin
private fun updateRootViewClickHandling(isProcessing: Boolean) {
    if (!isProcessing) {
        rootView.setOnClickListener {
            // First tap: hide keyboard if visible
            if (keyboardController.isKeyboardVisible) {
                keyboardController.hide()
            } else {
                // Second tap: dismiss sheet
                viewModel.onUserCancel()
            }
        }
    } else {
        rootView.setOnClickListener(null)
        rootView.isClickable = false
    }
}
```

### 2. Keyboard Visibility Detection
Located in: `KeyboardController.kt` → `isKeyboardVisible`

```kotlin
val isKeyboardVisible: Boolean
    get() {
        val rootView = activity.window?.decorView?.rootView ?: return false
        val insets = ViewCompat.getRootWindowInsets(rootView)
        
        return if (insets != null) {
            // Uses WindowInsets to detect actual keyboard visibility
            insets.isVisible(WindowInsetsCompat.Type.ime())
        } else {
            // Fallback: Check screen space usage
            // Keyboard visible if it takes >15% of screen
            keypadHeight > screenHeight * 0.15
        }
    }
```

### 3. Input Field Behavior
**Important:** Input fields should **NOT** be automatically disabled when keyboard hides!

```kotlin
// CORRECT: Do NOT auto-disable by default
keyboardController.setKeyboardVisibilityListener(
    inputView = myField,
    autoDisableInputView = false  // Default is false
)

// INCORRECT: Would break the flow
keyboardController.setKeyboardVisibilityListener(
    inputView = myField,
    autoDisableInputView = true  // This would disable field when keyboard hides!
)
```

---

## Testing Checklist

### Portrait Mode Tests
- [ ] Present payment sheet
- [ ] Tap card field → keyboard appears
- [ ] Tap outside → keyboard hides (first tap)
- [ ] Tap outside → sheet dismisses (second tap)
- [ ] Test IME next/done actions

### Landscape Mode Tests (Critical!)
- [ ] Present payment sheet in landscape
- [ ] Tap card field → keyboard appears and covers submit button
- [ ] Tap outside → keyboard hides, **submit button now visible**
- [ ] Verify form is still interactive (fields enabled)
- [ ] Tap outside again → sheet dismisses
- [ ] Test IME next/done actions

### Edge Cases
- [ ] Rapid taps outside (keyboard should hide first, then dismiss)
- [ ] Tap field after keyboard hidden (should show keyboard again)
- [ ] Rotate device with keyboard visible
- [ ] Multiple fields focus switching
- [ ] Form submission with IME done action

---

## Common Issues & Solutions

### Issue 1: Sheet Dismisses on First Tap
**Symptom:** Payment sheet dismisses immediately when tapping outside, even with keyboard visible.

**Cause:** `isKeyboardVisible` not detecting keyboard correctly.

**Solution:** Verify WindowInsets are working. Check Android API level compatibility.

---

### Issue 2: Input Fields Disabled After Keyboard Hides
**Symptom:** Cannot tap input fields after hiding keyboard.

**Cause:** `autoDisableInputView = true` was set incorrectly.

**Solution:** Do NOT use `autoDisableInputView` feature for payment forms:
```kotlin
// Don't do this for payment forms!
keyboardController.setKeyboardVisibilityListener(
    inputView = field,
    autoDisableInputView = true  // ❌ Wrong!
)
```

---

### Issue 3: Submit Button Not Visible in Landscape
**Symptom:** Submit button remains hidden after keyboard dismissal in landscape mode.

**Cause:** Layout or scroll position issue.

**Solution:** Ensure scroll view properly adjusts when keyboard hides. The two-tap dismiss helps with this - first tap shows the button.

---

### Issue 4: IME Actions Not Working
**Symptom:** Green arrow doesn't move to next field.

**Cause:** Incorrect IME action configuration or missing KeyboardActions.

**Solution:** Verify TextFieldUI has proper KeyboardActions:
```kotlin
keyboardActions = KeyboardActions(
    onNext = { focusManager.moveFocus(FocusDirection.Next) },
    onDone = { focusManager.clearFocus(true) }
)
```

---

## Video Recording Recommendations

When recording this flow for demonstration:

1. **Use Landscape Mode** - Shows the problem/solution clearly
2. **Highlight the submit button** - Show it being covered/revealed
3. **Count the taps** - Clearly show "first tap" and "second tap"
4. **Show IME actions** - Demonstrate the green arrow working
5. **Show form remains active** - Tap fields after keyboard hides

---

## Implementation Files

### Modified Files:
1. **KeyboardController.kt**
   - Path: `/payments-core/src/main/java/com/stripe/android/view/KeyboardController.kt`
   - Changes: 
     - Added `autoDisableInputView` parameter (default: false)
     - Added keyboard visibility listener
     - Added cleanup method

2. **BaseSheetActivity.kt**
   - Path: `/paymentsheet/src/main/java/com/stripe/android/paymentsheet/ui/BaseSheetActivity.kt`
   - Changes:
     - Added `keyboardController.cleanup()` in onDestroy()
     - Two-tap dismiss already implemented (no changes needed)

### Existing Files (No Changes Needed):
1. **TextFieldUI.kt**
   - Path: `/payments-ui-core/src/main/java/com/stripe/android/ui/core/elements/TextFieldUI.kt`
   - Already has proper IME action handling

---

## Performance Notes

- ✅ Keyboard visibility detection is efficient (uses WindowInsets)
- ✅ Two-tap logic has no performance overhead
- ✅ IME actions are native Android behavior (fast)
- ✅ No unnecessary view redraws

---

## Accessibility Notes

- ✅ Keyboard dismiss is intuitive (tap outside)
- ✅ Form remains accessible after keyboard hides
- ✅ IME actions support TalkBack navigation
- ✅ Submit button becomes visible after keyboard hides (important for screen magnification users)

---

## Summary

The payment sheet now supports the optimal UX flow:

1. ✅ **Two-tap dismiss**: First tap hides keyboard, second tap closes sheet
2. ✅ **Form stays active**: Input fields remain enabled after keyboard hides
3. ✅ **Submit button visible**: Especially important in landscape mode
4. ✅ **IME actions work**: Green arrow navigates fields correctly
5. ✅ **Memory safe**: Proper cleanup prevents leaks

This flow balances UX (easy to reveal submit button) with functionality (easy to dismiss sheet).

