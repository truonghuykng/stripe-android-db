# ✅ Payment Sheet Testing Checklist

## Your Requested Flow - Ready to Test!

### Quick Test (5 steps)

```
✅ Step 1: paymentSheet?.presentWithSetupIntent()
✅ Step 2: Tap card number field → Keyboard appears
✅ Step 3: Tap outside → Keyboard hides, submit visible  
✅ Step 4: Tap outside again → Sheet dismisses
✅ Step 5: Test green arrow → Moves to next field
```

---

## Detailed Testing Checklist

### Pre-Test Setup
- [ ] Build project (should succeed)
- [ ] Have test device or emulator ready
- [ ] Rotate device to landscape for best testing
- [ ] Have test card number ready (e.g., 4242 4242 4242 4242)

---

## Test Suite 1: Basic Two-Tap Flow

### Test 1.1: Present Payment Sheet
**Action:** Call `paymentSheet?.presentWithSetupIntent(clientSecret)`

**Expected Results:**
- [ ] Sheet slides up from bottom
- [ ] Card number field is visible
- [ ] Expiry and CVC fields are visible
- [ ] Submit button is visible at bottom
- [ ] Keyboard is NOT visible yet
- [ ] Can see dimmed overlay behind sheet

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 1.2: Focus on Card Field
**Action:** Tap on the card number input field

**Expected Results:**
- [ ] Card field gets focus (cursor appears)
- [ ] Keyboard slides up from bottom
- [ ] In landscape: keyboard may cover submit button (this is OK!)
- [ ] Can type numbers in field
- [ ] Input field remains enabled

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 1.3: First Tap Outside (Hide Keyboard)
**Action:** Tap anywhere on the dimmed overlay (outside the sheet)

**Expected Results:**
- [ ] Keyboard hides smoothly
- [ ] Submit button becomes visible (especially in landscape!)
- [ ] **Card field is still ENABLED** ← Critical!
- [ ] Can still tap and interact with fields
- [ ] Sheet DOES NOT dismiss
- [ ] Focus is cleared from card field
- [ ] Form data is preserved (numbers you typed are still there)

**Status:** ⬜ Pass / ⬜ Fail

**If Failed:**
- Check if `autoDisableInputView = false` (it should be)
- Verify `isKeyboardVisible` is detecting keyboard correctly

---

### Test 1.4: Second Tap Outside (Dismiss Sheet)
**Action:** Tap on the dimmed overlay again

**Expected Results:**
- [ ] Sheet dismisses (slides down)
- [ ] Returns to previous screen
- [ ] Result received: `PaymentSheetResult.Canceled`
- [ ] No memory leaks (check with LeakCanary if available)

**Status:** ⬜ Pass / ⬜ Fail

---

## Test Suite 2: IME Actions (Green Arrow)

### Test 2.1: Auto-Advance on Full Field
**Action:** 
1. Focus on card number field
2. Type full card number (16 digits): 4242424242424242

**Expected Results:**
- [ ] After typing 16th digit, focus automatically moves to expiry field
- [ ] Keyboard remains visible
- [ ] Can immediately start typing expiry date

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 2.2: IME Next Action
**Action:**
1. Focus on card number field
2. Type partial number (e.g., 4242)
3. Press green arrow/Next button on keyboard

**Expected Results:**
- [ ] Focus moves to expiry date field
- [ ] Keyboard remains visible
- [ ] Card number is preserved

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 2.3: IME Done Action
**Action:**
1. Fill all fields (card, expiry, CVC)
2. Focus on CVC field (last field)
3. Press green check/Done button on keyboard

**Expected Results:**
- [ ] Keyboard hides
- [ ] Submit button becomes visible
- [ ] Form is ready to submit
- [ ] All field data is preserved

**Status:** ⬜ Pass / ⬜ Fail

---

## Test Suite 3: Edge Cases

### Test 3.1: Rapid Taps
**Action:** 
1. Show keyboard by tapping field
2. Quickly tap outside multiple times

**Expected Results:**
- [ ] First tap hides keyboard
- [ ] Second tap dismisses sheet
- [ ] Additional taps are ignored (sheet already dismissed)
- [ ] No crashes or UI glitches

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 3.2: Tap Field After Keyboard Hidden
**Action:**
1. Show keyboard
2. Tap outside to hide keyboard
3. Tap card field again

**Expected Results:**
- [ ] Keyboard shows again
- [ ] Field receives focus
- [ ] Can type normally
- [ ] Previous data is still there

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 3.3: Device Rotation
**Action:**
1. Open payment sheet in portrait
2. Tap card field (show keyboard)
3. Rotate to landscape
4. Tap outside

**Expected Results:**
- [ ] Sheet adjusts to landscape
- [ ] Keyboard hides on first tap
- [ ] Submit button visible after keyboard hides
- [ ] Second tap dismisses sheet
- [ ] No crashes or layout issues

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 3.4: Back Button
**Action:**
1. Open payment sheet
2. Show keyboard
3. Press device back button

**Expected Results:**
- [ ] Keyboard hides (if visible)
- [ ] Sheet dismisses
- [ ] Returns to previous screen

**Status:** ⬜ Pass / ⬜ Fail

---

## Test Suite 4: Landscape Mode (Critical!)

### Test 4.1: Landscape Initial State
**Action:**
1. Rotate device to landscape
2. Present payment sheet

**Expected Results:**
- [ ] Sheet displays correctly in landscape
- [ ] All fields are visible
- [ ] Submit button is visible
- [ ] Layout looks good

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 4.2: Landscape Keyboard Covers Submit
**Action:**
1. In landscape mode
2. Tap card field

**Expected Results:**
- [ ] Keyboard appears
- [ ] Keyboard covers submit button (this is expected!)
- [ ] Fields are still visible above keyboard

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 4.3: Landscape First Tap Reveals Submit
**Action:**
1. In landscape with keyboard visible
2. Tap outside sheet

**Expected Results:**
- [ ] Keyboard hides
- [ ] **Submit button becomes visible** ← Key test!
- [ ] Can easily tap submit button now
- [ ] Fields are still enabled and can be edited

**Status:** ⬜ Pass / ⬜ Fail

---

## Test Suite 5: Form Interaction

### Test 5.1: Edit After Keyboard Hide
**Action:**
1. Enter data in fields
2. Hide keyboard (tap outside)
3. Tap a field to edit

**Expected Results:**
- [ ] Field becomes focused
- [ ] Keyboard appears again
- [ ] Can edit the field
- [ ] Other fields' data is preserved

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 5.2: Submit Button Click
**Action:**
1. Fill all required fields
2. Hide keyboard (tap outside)
3. Tap submit button

**Expected Results:**
- [ ] Submit button responds to tap
- [ ] Form validation occurs
- [ ] Payment processing begins (or validation error shows)

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 5.3: Invalid Data Handling
**Action:**
1. Enter invalid card number
2. Hide keyboard
3. Try to submit

**Expected Results:**
- [ ] Validation error shows
- [ ] Error message is visible
- [ ] Can tap field to correct
- [ ] Keyboard shows when tapping field

**Status:** ⬜ Pass / ⬜ Fail

---

## Test Suite 6: Memory & Performance

### Test 6.1: Memory Leak Check
**Action:**
1. Open and close payment sheet 10 times
2. Use LeakCanary or Android Profiler

**Expected Results:**
- [ ] No memory leaks detected
- [ ] `keyboardController.cleanup()` is being called
- [ ] Listeners are properly removed

**Status:** ⬜ Pass / ⬜ Fail

---

### Test 6.2: Performance
**Action:**
1. Open payment sheet
2. Quickly switch between fields
3. Rapidly show/hide keyboard

**Expected Results:**
- [ ] UI remains responsive
- [ ] No lag or stuttering
- [ ] Smooth animations
- [ ] No ANR (Application Not Responding)

**Status:** ⬜ Pass / ⬜ Fail

---

## Known Good Behavior ✅

These behaviors are correct and expected:

1. ✅ **Keyboard covers submit button in landscape**
   - This is normal Android behavior
   - First tap outside reveals the button
   - This is why two-tap dismiss is UX improvement!

2. ✅ **Fields stay enabled when keyboard hides**
   - Not a bug! This is intentional
   - Allows user to tap field again
   - Supports two-tap dismiss pattern

3. ✅ **Focus clears on first tap outside**
   - This is correct behavior
   - Helps indicate keyboard is hidden
   - User can tap field again to focus

---

## Common Issues & Solutions

### Issue: Sheet dismisses on first tap
**Symptoms:** Sheet closes immediately when tapping outside, even with keyboard visible

**Check:**
- [ ] Is `isKeyboardVisible` working correctly?
- [ ] Check Android API level (WindowInsets support)
- [ ] Verify BaseSheetActivity logic

**Fix:** Keyboard detection might be failing. Check KeyboardController implementation.

---

### Issue: Fields become disabled
**Symptoms:** Can't tap fields after hiding keyboard

**Check:**
- [ ] Is `autoDisableInputView = false` (should be false!)
- [ ] Check if any code is manually disabling fields

**Fix:** Verify KeyboardController is not being called with `autoDisableInputView = true`

---

### Issue: Submit button always hidden
**Symptoms:** Submit button doesn't appear even after keyboard hides

**Check:**
- [ ] Layout issue in landscape?
- [ ] ScrollView not adjusting?
- [ ] View visibility code?

**Fix:** Check layout constraints and visibility logic

---

### Issue: IME actions don't work
**Symptoms:** Green arrow doesn't move to next field

**Check:**
- [ ] KeyboardActions configured in TextFieldUI?
- [ ] ImeAction set correctly?
- [ ] Focus manager working?

**Fix:** Verify TextFieldUI.kt has proper KeyboardActions

---

## Final Verification Checklist

Before marking complete, verify:

- [ ] ✅ Build successful
- [ ] ✅ No compilation errors
- [ ] ✅ All 5 main test steps pass
- [ ] ✅ Landscape mode works correctly
- [ ] ✅ Two-tap dismiss works as expected
- [ ] ✅ Fields stay enabled after keyboard hides
- [ ] ✅ IME actions work (green arrow)
- [ ] ✅ No memory leaks
- [ ] ✅ Clean up called in onDestroy
- [ ] ✅ Documentation reviewed

---

## Test Results Summary

Total Tests: _____ / 22

**Critical Tests (Must Pass):**
- [ ] Test 1.3: First tap hides keyboard, fields stay enabled
- [ ] Test 1.4: Second tap dismisses sheet
- [ ] Test 2.3: IME done action works
- [ ] Test 4.3: Landscape first tap reveals submit button

**Pass Criteria:**
- All critical tests must pass
- At least 90% of total tests must pass
- No crashes or ANRs
- No memory leaks

---

## Status: ⬜ READY TO TEST

**Next Steps:**
1. Run through each test suite
2. Mark tests as pass/fail
3. Document any issues found
4. Verify fixes if needed

**Questions? Issues?**
- Check: PAYMENT_SHEET_TEST_FLOW.md
- Reference: VISUAL_FLOW_DIAGRAM.md
- API Docs: KEYBOARD_CONTROLLER_QUICK_REFERENCE.md

---

## Success Criteria ✅

When all tests pass, you should be able to:

1. ✅ Present payment sheet
2. ✅ Tap field → Keyboard shows (may cover submit in landscape)
3. ✅ Tap outside → Keyboard hides, submit visible, fields still enabled
4. ✅ Tap outside → Sheet dismisses
5. ✅ Press green arrow → Navigate between fields correctly

**You've got this! 🚀**

