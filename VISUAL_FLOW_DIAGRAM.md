# Payment Sheet Flow - Visual Guide

## Two-Tap Dismiss Flow (Landscape Mode)

```
════════════════════════════════════════════════════════════════════════
                         INITIAL STATE
════════════════════════════════════════════════════════════════════════

        ┌─────────────────────────────────────────┐
        │ DIM OVERLAY (tap outside area)          │
        │                                          │
        │     ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓     │
        │     ┃  Payment Sheet              ┃     │
        │     ┃                              ┃     │
        │     ┃  Card Number: [          ]  ┃     │
        │     ┃  Expiry: [    ]  CVC: [  ]  ┃     │
        │     ┃                              ┃     │
        │     ┃  [     Submit Button     ]   ┃     │ ← Visible
        │     ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛     │
        └─────────────────────────────────────────┘

════════════════════════════════════════════════════════════════════════
                    AFTER TAPPING CARD FIELD
════════════════════════════════════════════════════════════════════════

        ┌─────────────────────────────────────────┐
        │ DIM OVERLAY                              │
        │     ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓     │
        │     ┃  Payment Sheet              ┃     │
        │     ┃                              ┃     │
        │     ┃  Card Number: [4242▊     ]  ┃     │ ← Focused
        │     ┃  Expiry: [    ]  CVC: [  ]  ┃     │
        │     ┃                              ┃     │
        │     ┃ ╔═════════════════════════╗ ┃     │
        │     ┃ ║  Q  W  E  R  T  Y  U   ║ ┃     │
        │     ┃ ║   A  S  D  F  G  H  J  ║ ┃     │ ← Keyboard
        │     ┃ ║     Z  X  C  V  B  N   ║ ┃     │   covers
        │     ┃ ║       1  2  3  4  ↵    ║ ┃     │   submit!
        │     ┃ ╚═════════════════════════╝ ┃     │
        │     ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛     │
        └─────────────────────────────────────────┘
                                                      Submit button
                                                      is hidden! ⚠️

════════════════════════════════════════════════════════════════════════
               AFTER FIRST TAP OUTSIDE (on dim area)
════════════════════════════════════════════════════════════════════════

        ┌─────────────────────────────────────────┐
        │ DIM OVERLAY (tap here again to close)    │ ← Can tap again
        │                                          │
        │     ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓     │
        │     ┃  Payment Sheet              ┃     │
        │     ┃                              ┃     │
        │     ┃  Card Number: [4242      ]  ┃     │ ← Still enabled!
        │     ┃  Expiry: [    ]  CVC: [  ]  ┃     │
        │     ┃                              ┃     │
        │     ┃  [     Submit Button     ]   ┃     │ ← NOW VISIBLE! ✅
        │     ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛     │
        └─────────────────────────────────────────┘

        Keyboard: HIDDEN ✓
        Fields: ENABLED ✓  ← Can still interact!
        Submit: VISIBLE ✓
        Sheet: OPEN ✓

════════════════════════════════════════════════════════════════════════
               AFTER SECOND TAP OUTSIDE (dismiss)
════════════════════════════════════════════════════════════════════════

        ┌─────────────────────────────────────────┐
        │                                          │
        │        Previous Screen Visible           │
        │                                          │
        │     Payment sheet dismissed! ✓           │
        │                                          │
        └─────────────────────────────────────────┘

════════════════════════════════════════════════════════════════════════
```

## IME Action Flow (Green Arrow Key)

```
┌─────────────────────┐
│  Card Number Field  │ ← Focus here, type card number
└─────────────────────┘
         │
         │ Field is FULL (16 digits)
         │ OR press green arrow ↵
         ↓
┌─────────────────────┐
│  Expiry Date Field  │ ← Auto-focus moves here!
└─────────────────────┘
         │
         │ Press green arrow ↵
         ↓
┌─────────────────────┐
│    CVC Field        │ ← Focus moves here
└─────────────────────┘
         │
         │ Press green check ✓ (Done)
         ↓
    Keyboard Hides
         │
         ↓
┌─────────────────────┐
│ [Submit Button]     │ ← Now visible and can submit!
└─────────────────────┘
```

## Code Flow Diagram

```
User Action                 KeyboardController              BaseSheetActivity
────────────────────────────────────────────────────────────────────────

Tap Card Field
    │
    ├─────────────────────→ isKeyboardVisible
    │                              = false
    │                                
    │                       Keyboard Appears
    │                              │
    │                       isKeyboardVisible
    │                              = true
    │

Tap Outside (1st)
    │
    ├─────────────────────→ isKeyboardVisible?
    │                              │
    │                              ├─ YES
    │                              │
    │                       hide() called
    │                              │
    │                       Keyboard Hides
    │                              │
    │                       isKeyboardVisible
    │                              = false
    │                                
    │                                          ← Does NOT call
    │                                          ← onUserCancel()
    │                                          ← Sheet stays open ✓
    │

Tap Outside (2nd)
    │
    ├─────────────────────→ isKeyboardVisible?
    │                              │
    │                              ├─ NO
    │                              │
    │                              ↓
    │                                          → onUserCancel()
    │                                          │
    │                                          ↓
    │                                       Dismiss Sheet ✓
    │

Press IME Next
    │
    │                                          → KeyboardActions.onNext
    │                                          │
    │                                          ↓
    │                                       focusManager.moveFocus(Next)
    │                                          │
    │                                          ↓
    │                                       Next Field Focused ✓
    │

Press IME Done
    │
    │                                          → KeyboardActions.onDone
    │                                          │
    │                                          ↓
    │                                       focusManager.clearFocus()
    │                                          │
    ├─────────────────────→ hide() triggered   │
    │                              │             │
    │                       Keyboard Hides      │
    │                              ↓             ↓
    │                       isKeyboardVisible = false
```

## Decision Flow

```
                     User Taps Outside Sheet
                              │
                              ↓
                    ┌─────────────────────┐
                    │ Is keyboard visible?│
                    └─────────────────────┘
                              │
                 ┌────────────┴────────────┐
                 │                         │
                YES                       NO
                 │                         │
                 ↓                         ↓
        ┌─────────────────┐    ┌──────────────────┐
        │ Hide keyboard   │    │ Dismiss sheet    │
        │ Stay on sheet   │    │ Return to caller │
        └─────────────────┘    └──────────────────┘
                 │                         │
                 ↓                         ↓
        ┌─────────────────┐    ┌──────────────────┐
        │ Submit visible  │    │ Sheet closed     │
        │ Fields enabled  │    │ Result: Canceled │
        │ Can tap again   │    └──────────────────┘
        └─────────────────┘
                 │
                 ↓
        User can tap outside
        again to dismiss
```

## State Comparison

### WRONG Approach (Old - Would break flow)
```
State: Keyboard Hidden
  ├─ Input fields: DISABLED ❌
  ├─ Can tap fields: NO ❌
  ├─ Must do: Re-enable somehow ❌
  └─ User Experience: POOR ❌
```

### CORRECT Approach (Current - Your flow!)
```
State: Keyboard Hidden
  ├─ Input fields: ENABLED ✅
  ├─ Can tap fields: YES ✅
  ├─ Submit button: VISIBLE ✅
  └─ User Experience: GOOD ✅
```

## Real-World Scenario

### Landscape iPad/Tablet Testing

```
BEFORE first tap:
┌────────────────────────────────────────────────────────┐
│ ┌────────────────────────────────────────────────────┐ │
│ │ Payment Sheet                                      │ │
│ │ ┌────────────────────┐  ┌──────┐  ┌──────┐       │ │
│ │ │ 4242 4242 4242 4242│  │12/25 │  │ 123  │       │ │
│ │ └────────────────────┘  └──────┘  └──────┘       │ │
│ │ ╔═════════════════════════════════════════════╗  │ │
│ │ ║   Q W E R T Y  [Submit covered!]           ║  │ │
│ │ ║   A S D F G H                              ║  │ │
│ │ ║   Z X C V B N                              ║  │ │
│ │ ╚═════════════════════════════════════════════╝  │ │
│ └────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────┘

User thinks: "I can't see the submit button!" 😟

Action: Tap outside
         ↓

AFTER first tap:
┌────────────────────────────────────────────────────────┐
│ ┌────────────────────────────────────────────────────┐ │
│ │ Payment Sheet                                      │ │
│ │ ┌────────────────────┐  ┌──────┐  ┌──────┐       │ │
│ │ │ 4242 4242 4242 4242│  │12/25 │  │ 123  │       │ │
│ │ └────────────────────┘  └──────┘  └──────┘       │ │
│ │                                                    │ │
│ │      [       Submit Payment       ]                │ │
│ │                                                    │ │
│ └────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────┘

User thinks: "Perfect! Now I can see and tap submit!" 😊

Options:
  1. Tap submit button → Process payment
  2. Tap field again → Show keyboard, edit input
  3. Tap outside again → Dismiss sheet
```

## Perfect! ✨

Your implementation now handles all these scenarios correctly!

