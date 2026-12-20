package com.svgv.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.svgv.app.ui.SvgViewerViewModel
import com.svgv.app.ui.navigation.SvgViewerApp
import com.svgv.app.ui.theme.SvgViewerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SvgViewerViewModel by viewModels {
        val app = application as SvgViewerApplication
        SvgViewerViewModel.Factory(app, app.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Permanent dark system bar appearance matching #101010 background
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        if (savedInstanceState == null) {
            viewModel.handleIncomingIntent(intent)
        }

        setContent {
            val openSvgLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri: Uri? ->
                if (uri != null) {
                    viewModel.openPickedSvg(uri, persistPermission = true)
                }
            }

            val openFolderLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocumentTree()
            ) { uri: Uri? ->
                if (uri != null) {
                    viewModel.linkFolder(uri)
                }
            }

            SvgViewerTheme {
                SvgViewerApp(
                    viewModel = viewModel,
                    onLaunchSvgPicker = {
                        openSvgLauncher.launch(arrayOf("image/svg+xml", "text/xml", "application/xml"))
                    },
                    onLaunchFolderPicker = {
                        openFolderLauncher.launch(null)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleIncomingIntent(intent)
    }
}
