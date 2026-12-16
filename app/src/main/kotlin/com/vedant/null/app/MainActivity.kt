package com.vedant.null.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vedant.null.core.designsystem.theme.NullTheme
import com.vedant.null.shell.LauncherRoute
import dagger.hilt.android.AndroidEntryPoint

/**
 * The home screen itself. CATEGORY_HOME in the manifest is what makes Android
 * offer Null as a launcher; everything else is the shell.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NullTheme {
                LauncherRoute()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}
