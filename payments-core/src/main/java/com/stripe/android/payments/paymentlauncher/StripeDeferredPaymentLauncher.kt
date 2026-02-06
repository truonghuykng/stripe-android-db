package com.stripe.android.payments.paymentlauncher

import androidx.activity.result.ActivityResultLauncher
import com.stripe.android.core.injection.InjectorKey

/**
 * Implementation of [DeferredPaymentLauncher] that delegates to the existing
 * [PaymentLauncherContract] infrastructure.
 */
internal class StripeDeferredPaymentLauncher(
    private val hostActivityLauncher: ActivityResultLauncher<PaymentLauncherContract.Args>,
    private val enableLogging: Boolean,
    private val productUsage: Set<String>,
    @InjectorKey private val injectorKey: String
) : DeferredPaymentLauncher {

    override fun handleNextActionForPaymentIntent(
        publishableKey: String,
        clientSecret: String,
        stripeAccountId: String?
    ) {
        hostActivityLauncher.launch(
            PaymentLauncherContract.Args.PaymentIntentNextActionArgs(
                injectorKey = injectorKey,
                publishableKey = publishableKey,
                stripeAccountId = stripeAccountId,
                enableLogging = enableLogging,
                productUsage = productUsage,
                paymentIntentClientSecret = clientSecret
            )
        )
    }

    override fun handleNextActionForSetupIntent(
        publishableKey: String,
        clientSecret: String,
        stripeAccountId: String?
    ) {
        hostActivityLauncher.launch(
            PaymentLauncherContract.Args.SetupIntentNextActionArgs(
                injectorKey = injectorKey,
                publishableKey = publishableKey,
                stripeAccountId = stripeAccountId,
                enableLogging = enableLogging,
                productUsage = productUsage,
                setupIntentClientSecret = clientSecret
            )
        )
    }
}