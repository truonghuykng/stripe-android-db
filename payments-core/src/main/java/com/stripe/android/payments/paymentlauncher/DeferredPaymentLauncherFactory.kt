package com.stripe.android.payments.paymentlauncher

import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.fragment.app.Fragment
import com.stripe.android.core.injection.WeakMapInjectorRegistry

/**
 * Factory for creating [DeferredPaymentLauncher] instances.
 */
internal class DeferredPaymentLauncherFactory(
    private val hostActivityLauncher: ActivityResultLauncher<PaymentLauncherContract.Args>
) {
    constructor(
        activity: ComponentActivity,
        callback: DeferredPaymentLauncher.PaymentResultCallback
    ) : this(
        activity.registerForActivityResult(
            PaymentLauncherContract(),
            callback::onPaymentResult
        )
    )

    constructor(
        fragment: Fragment,
        callback: DeferredPaymentLauncher.PaymentResultCallback
    ) : this(
        fragment.registerForActivityResult(
            PaymentLauncherContract(),
            callback::onPaymentResult
        )
    )

    fun create(): DeferredPaymentLauncher {
        val injectorKey = WeakMapInjectorRegistry.nextKey(
            requireNotNull(DeferredPaymentLauncher::class.simpleName)
        )

        return StripeDeferredPaymentLauncher(
            hostActivityLauncher = hostActivityLauncher,
            enableLogging = false,
            productUsage = setOf("DeferredPaymentLauncher"),
            injectorKey = injectorKey
        )
    }
}