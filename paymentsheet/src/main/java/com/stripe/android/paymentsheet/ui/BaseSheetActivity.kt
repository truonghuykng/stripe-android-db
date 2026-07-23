package com.stripe.android.paymentsheet.ui

import android.content.pm.ActivityInfo
import android.content.res.ColorStateList
import android.graphics.Insets
import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowMetrics
import android.widget.ScrollView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.isVisible
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.stripe.android.link.ui.verification.LinkVerificationDialog
import com.stripe.android.paymentsheet.BottomSheetController
import com.stripe.android.paymentsheet.R
import com.stripe.android.paymentsheet.viewmodels.BaseSheetViewModel
import com.stripe.android.ui.core.PaymentsTheme
import com.stripe.android.ui.core.PaymentsThemeDefaults
import com.stripe.android.ui.core.createTextSpanFromTextStyle
import com.stripe.android.ui.core.elements.H4Text
import com.stripe.android.ui.core.elements.Html
import com.stripe.android.ui.core.getBackgroundColor
import com.stripe.android.ui.core.isSystemDarkTheme
import com.stripe.android.ui.core.paymentsColors
import com.stripe.android.view.KeyboardController
import kotlin.math.roundToInt

internal abstract class BaseSheetActivity<ResultType> : AppCompatActivity() {
    abstract val viewModel: BaseSheetViewModel<*>

    @VisibleForTesting
    internal val bottomSheetBehavior by lazy { BottomSheetBehavior.from(bottomSheet) }

    protected val bottomSheetController: BottomSheetController by lazy {
        BottomSheetController(bottomSheetBehavior = bottomSheetBehavior)
    }

    abstract val rootView: ViewGroup
    abstract val bottomSheet: ViewGroup
    abstract val appbar: AppBarLayout
    abstract val linkAuthView: ComposeView
    abstract val scrollView: ScrollView
    abstract val toolbar: MaterialToolbar
    abstract val messageView: TextView
    abstract val header: ComposeView
    abstract val fragmentContainerParent: ViewGroup
    abstract val testModeIndicator: TextView
    abstract val notesView: ComposeView
    abstract val primaryButton: PrimaryButton
    abstract val bottomSpacer: View

    abstract fun setActivityResult(result: ResultType)

    private val keyboardController: KeyboardController by lazy {
        KeyboardController(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.registerFromActivity(this)

        if (Build.VERSION.SDK_INT != Build.VERSION_CODES.O) {
            // In Oreo, Activities where `android:windowIsTranslucent=true` can't request
            // orientation. See https://stackoverflow.com/a/50832408/11103900
//            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        supportFragmentManager.addOnBackStackChangedListener {
            updateToolbarButton(supportFragmentManager.backStackEntryCount == 0)
        }

        scrollView.viewTreeObserver.addOnScrollChangedListener {
            appbar.elevation = if (scrollView.scrollY > 0) {
                resources.getDimension(R.dimen.stripe_paymentsheet_toolbar_elevation)
            } else {
                0f
            }
        }

        // Material caps modal bottom sheets at 640dp by default, leaving large side margins
        // in landscape. Widen the sheet so it uses more of the available width.
        bottomSheetBehavior.maxWidth =
            resources.getDimensionPixelSize(R.dimen.stripe_paymentsheet_bottom_sheet_max_width)

        bottomSheetController.setup()

        bottomSheetController.shouldFinish.observe(this) { shouldFinish ->
            if (shouldFinish) {
                finish()
            }
        }

        viewModel.processing.observe(this) { isProcessing ->
            updateRootViewClickHandling(isProcessing)
            toolbar.isEnabled = !isProcessing
        }

        // Set Toolbar to act as the ActionBar so it displays the menu items.
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        toolbar.setNavigationOnClickListener {
            if (toolbar.isEnabled) {
                if (supportFragmentManager.backStackEntryCount == 0) {
                    viewModel.onUserCancel()
                } else {
                    onUserBack()
                }
            }
        }

        updateToolbarButton(supportFragmentManager.backStackEntryCount == 0)
        setupHeader()
        setupPrimaryButton()
        setupNotes()

        viewModel.showLinkVerificationDialog.observe(this) { show ->
            linkAuthView.setContent {
                if (show) {
                    viewModel.linkVerificationCallback?.let { callback ->
                        LinkVerificationDialog(
                            linkLauncher = viewModel.linkLauncher,
                            verificationCallback = callback
                        )
                    }
                }
            }
        }

        viewModel.contentVisible.observe(this) {
            scrollView.isVisible = it
        }

        // Make `bottomSheet` clickable to prevent clicks on the bottom sheet from triggering
        // `rootView`'s click listener
        bottomSheet.isClickable = true

        viewModel.liveMode.observe(this) { isLiveMode ->
            testModeIndicator.visibility = if (isLiveMode) View.GONE else View.VISIBLE
        }

        val isDark = baseContext.isSystemDarkTheme()
        viewModel.config?.let {
            bottomSheet.setBackgroundColor(
                Color(it.appearance.getColors(isDark).surface).toArgb()
            )
            toolbar.setBackgroundColor(
                Color(it.appearance.getColors(isDark).surface).toArgb()
            )
        }

        setSheetWidthForTablets()
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(0, 0)
    }

    override fun onBackPressed() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            clearErrorMessages()
            super.onBackPressed()
        } else {
            viewModel.onUserCancel()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.unregisterFromActivity()
        keyboardController.cleanup()
    }

    protected fun closeSheet(
        result: ResultType
    ) {
        // TODO(mlb): Consider if this needs to be an abstract function
        setActivityResult(result)
        bottomSheetController.hide()
    }

    open fun clearErrorMessages() {
        updateErrorMessage(messageView)
    }

    protected fun updateErrorMessage(
        messageView: TextView,
        userMessage: BaseSheetViewModel.UserErrorMessage? = null
    ) {
        userMessage?.message.let { message ->
            viewModel.config?.appearance?.let {
                messageView.text = createTextSpanFromTextStyle(
                    text = message,
                    context = this,
                    fontSizeDp = (
                        it.typography.sizeScaleFactor
                            * PaymentsThemeDefaults.typography.smallFontSize.value
                        ).dp,
                    color = Color(it.getColors(this.isSystemDarkTheme()).error),
                    fontFamily = it.typography.fontResId
                )
            }
        }

        messageView.isVisible = userMessage != null
    }

    private fun setupHeader() {
        header.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val text = viewModel.headerText.observeAsState()

                text.value?.let {
                    PaymentsTheme {
                        H4Text(
                            text = it,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
            }
        }
    }

    /**
     * Perform the initial setup for the primary button.
     */
    private fun setupPrimaryButton() {
        viewModel.primaryButtonUIState.observe(this) { state ->
            state?.let {
                primaryButton.setOnClickListener {
                    state.onClick?.invoke()
                }
                primaryButton.setLabel(state.label)
                primaryButton.isVisible = state.visible
                bottomSpacer.isVisible = state.visible
            } ?: run {
                resetPrimaryButtonState()
            }
        }
        viewModel.primaryButtonState.observe(this) { state ->
            primaryButton.updateState(state)
        }
        viewModel.ctaEnabled.observe(this) { isEnabled ->
            primaryButton.isEnabled = isEnabled
        }

        primaryButton.setAppearanceConfiguration(
            PaymentsTheme.primaryButtonStyle,
            tintList = viewModel.config?.primaryButtonColor ?: ColorStateList.valueOf(
                PaymentsTheme.primaryButtonStyle.getBackgroundColor(baseContext)
            )
        )
        bottomSpacer.isVisible = true
    }

    /**
     * Reset the primary button to its default state.
     */
    abstract fun resetPrimaryButtonState()

    private fun setupNotes() {
        viewModel.notesText.observe(this) { text ->
            val showNotes = text != null
            text?.let {
                notesView.setContent {
                    PaymentsTheme {
                        Html(
                            html = text,
                            imageGetter = mapOf(),
                            color = MaterialTheme.paymentsColors.subtitle,
                            style = MaterialTheme.typography.body1.copy(
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
            notesView.isVisible = showNotes
        }
    }

    private fun updateToolbarButton(isStackEmpty: Boolean) {
        val toolbarResources = if (isStackEmpty) {
            ToolbarResources(
                R.drawable.stripe_paymentsheet_toolbar_close,
                R.string.stripe_paymentsheet_close
            )
        } else {
            ToolbarResources(
                R.drawable.stripe_paymentsheet_toolbar_back,
                R.string.stripe_paymentsheet_back
            )
        }

        val navigationIconDrawable = AppCompatResources.getDrawable(this, toolbarResources.icon)
        viewModel.config?.appearance?.let {
            navigationIconDrawable?.setTintList(
                ColorStateList.valueOf(
                    it.getColors(baseContext.isSystemDarkTheme()).appBarIcon
                )
            )
        }

        toolbar.navigationIcon = navigationIconDrawable
        toolbar.navigationContentDescription = resources.getString(toolbarResources.description)
    }

    private fun updateRootViewClickHandling(isProcessing: Boolean) {
        if (!isProcessing) {
            // Handle taps outside of bottom sheet
            rootView.setOnClickListener {
                // If keyboard is visible, hide it first to improve UX
                // This allows users to see the submit button in landscape mode
                // Second tap will dismiss the sheet
                if (keyboardController.isKeyboardVisible) {
                    keyboardController.hide()
                } else {
                    viewModel.onUserCancel()
                }
            }
        } else {
            rootView.setOnClickListener(null)
            rootView.isClickable = false
        }
    }

    private fun onUserBack() {
        keyboardController.hide()
        onBackPressed()
    }

    /**
     * Setup scroll indicators to help users know they can scroll down to see more content.
     * This includes:
     * - Vertical scrollbar (always visible)
     * - Fade edge effect at bottom
     * - Monitoring keyboard visibility to check scrollability
     */
    private fun setupScrollIndicators() {
        // Enable vertical scrollbar permanently (non-fading)
        scrollView.isVerticalScrollBarEnabled = true
        scrollView.scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
        
        // Monitor keyboard visibility to check if content is scrollable
        keyboardController.setKeyboardVisibilityListener(
            listener = object : KeyboardController.OnKeyboardVisibilityListener {
                override fun onKeyboardVisibilityChanged(isVisible: Boolean) {
                    // When keyboard appears, check if we need to show scroll indicators
                    scrollView.post {
                        updateScrollIndicatorVisibility()
                    }
                }
            }
        )
        
        // Check scrollability when content changes
        scrollView.viewTreeObserver.addOnGlobalLayoutListener {
            updateScrollIndicatorVisibility()
        }
    }

    /**
     * Update scroll indicator visibility based on whether content is scrollable
     */
    private fun updateScrollIndicatorVisibility() {
        val child = scrollView.getChildAt(0)
        val isScrollable = child != null && child.height > scrollView.height
        
        // Scrollbar is always enabled, but we can add visual feedback
        // The fade edge automatically shows when content is scrollable
        scrollView.isVerticalFadingEdgeEnabled = isScrollable
    }

    private fun setSheetWidthForTablets() {
        if (!resources.getBoolean(R.bool.isTablet)) {
            return
        }

        val screenWidth = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val windowMetrics: WindowMetrics = windowManager.currentWindowMetrics
            val insets: Insets = windowMetrics.windowInsets
                .getInsetsIgnoringVisibility(WindowInsets.Type.systemBars())

            windowMetrics.bounds.width() - insets.left - insets.right
        } else {
            val displayMetrics = DisplayMetrics()
            windowManager.defaultDisplay.getMetrics(displayMetrics)

            displayMetrics.widthPixels
        }

        val params: ViewGroup.LayoutParams = bottomSheet.layoutParams
        params.width = (screenWidth * TABLET_WIDTH_RATIO).roundToInt()
        bottomSheet.layoutParams = params
    }

    internal companion object {
        const val EXTRA_FRAGMENT_CONFIG = "com.stripe.android.paymentsheet.extra_fragment_config"
        const val EXTRA_STARTER_ARGS = "com.stripe.android.paymentsheet.extra_starter_args"
        const val TABLET_WIDTH_RATIO = .6
    }

    internal data class ToolbarResources(
        @DrawableRes val icon: Int,
        @StringRes val description: Int
    )
}
