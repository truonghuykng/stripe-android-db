package com.stripe.android.payments.paymentlauncher

import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.fragment.app.Fragment
import com.stripe.android.model.PaymentIntent
import com.stripe.android.model.SetupIntent

/**
 * API to handle next actions for [PaymentIntent] and [SetupIntent] when the publishable key
 * is not available at initialization time (e.g., needs to be fetched from a backend API).
 *
 * Unlike [PaymentLauncher], this launcher can be registered early and configured later:
 * ```
 * class MyFragment : Fragment() {
 *     // Register early (before onCreate completes)
 *     private val launcher = DeferredPaymentLauncher.create(
 *         fragment = this,
 *         callback = ::onPaymentResult
 *     )
 *
 *     fun handlePayment() {
 *         // Configure and launch later (after API call)
 *         apiGetConfig { publishableKey, clientSecret ->
 *             launcher.handleNextActionForPaymentIntent(
 *                 publishableKey = publishableKey,
 *                 clientSecret = clientSecret
 *             )
 *         }
 *     }
 * }
 * ```
 */
interface DeferredPaymentLauncher {
    /**
     * Fetches a [PaymentIntent] and handles its next action.
     *
     * @param publishableKey The publishable key to use for this operation
     * @param clientSecret The client secret for the PaymentIntent
     * @param stripeAccountId Optional Stripe Connect account ID
     */
    fun handleNextActionForPaymentIntent(
        publishableKey: String,
        clientSecret: String,
        stripeAccountId: String? = null
    )

    /**
     * Fetches a [SetupIntent] and handles its next action.
     *
     * @param publishableKey The publishable key to use for this operation
     * @param clientSecret The client secret for the SetupIntent
     * @param stripeAccountId Optional Stripe Connect account ID
     */
    fun handleNextActionForSetupIntent(
        publishableKey: String,
        clientSecret: String,
        stripeAccountId: String? = null
    )

    /**
     * Callback to notify when the intent is confirmed and next action handled.
     */
    fun interface PaymentResultCallback {
        fun onPaymentResult(paymentResult: PaymentResult)
    }

    companion object {
        /**
         * Create a [DeferredPaymentLauncher] instance with [ComponentActivity].
         *
         * This API registers an [ActivityResultLauncher] into the [ComponentActivity], it needs
         * to be called before the [ComponentActivity] is created.
         *
         * @param activity The activity launching the payment flow
         * @param callback Callback for payment results
         */
        @JvmStatic
        fun create(
            activity: ComponentActivity,
            callback: PaymentResultCallback
        ): DeferredPaymentLauncher = DeferredPaymentLauncherFactory(activity, callback).create()

        /**
         * Create a [DeferredPaymentLauncher] instance with [Fragment].
         *
         * This API registers an [ActivityResultLauncher] into the [Fragment]'s hosting Activity, it
         * needs to be called before the [Fragment] is created.
         *
         * @param fragment The fragment launching the payment flow
         * @param callback Callback for payment results
         */
        @JvmStatic
        fun create(
            fragment: Fragment,
            callback: PaymentResultCallback
        ): DeferredPaymentLauncher = DeferredPaymentLauncherFactory(fragment, callback).create()
    }
}