package com.stripe.android.ui.core.elements

import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import com.stripe.android.ui.core.paymentsColors
import com.stripe.android.ui.core.paymentsShapes

@Composable
internal fun CardDetailsElementUI(
    enabled: Boolean,
    controller: CardDetailsController,
    hiddenIdentifiers: List<IdentifierSpec>?,
    lastTextFieldIdentifier: IdentifierSpec?
) {
    // Explicit target so that completing the card number always advances to the expiry
    // date field (never the CVC), regardless of screen orientation. In landscape the
    // full-width card number sits above the [expiry | cvc] row, which makes a purely
    // geometric "move focus down" ambiguous.
    val expiryFocusRequester = remember { FocusRequester() }

    controller.fields.forEachIndexed { index, field ->
        SectionFieldElementUI(
            enabled,
            field,
            hiddenIdentifiers = hiddenIdentifiers,
            lastTextFieldIdentifier = lastTextFieldIdentifier,
            nextFocusRequester = if (field === controller.numberElement) {
                expiryFocusRequester
            } else {
                null
            },
            rowFirstFieldFocusRequester = if (field === controller.rowElement) {
                expiryFocusRequester
            } else {
                null
            }
        )
        if (index != controller.fields.lastIndex) {
            Divider(
                color = MaterialTheme.paymentsColors.componentDivider,
                thickness = MaterialTheme.paymentsShapes.borderStrokeWidth.dp,
                modifier = Modifier.padding(
                    horizontal = MaterialTheme.paymentsShapes.borderStrokeWidth.dp
                )
            )
        }
    }
}
