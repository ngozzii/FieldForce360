package com.cst3115.enterprise.fieldforce360.ui.screens

import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

private const val SAMPLE_MANUAL_URL = "https://developer.android.com"

@Composable
fun WebViewScreen(
    onNavigateBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = ScreenDefaults.HorizontalPadding,
                vertical = ScreenDefaults.VerticalPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(ScreenDefaults.SectionSpacing),
    ) {
        ScreenHeader(
            title = "Maintenance manual",
            subtitle = "Sample documentation (developer.android.com)",
            showDividerBelow = true,
        )
        OutlinedButton(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                "Back",
                style = MaterialTheme.typography.labelLarge,
            )
        }
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    loadUrl(SAMPLE_MANUAL_URL)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }
}
