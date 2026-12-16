package com.vedant.nullapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vedant.nullapp.BuildConfig
import com.vedant.nullapp.core.designsystem.theme.NullTheme
import com.vedant.nullapp.shell.LauncherRoute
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
        val debugCommand = if (BuildConfig.DEBUG) intent?.getStringExtra(EXTRA_COMMAND) else null
        setContent {
            NullTheme {
                LauncherRoute(command = debugCommand)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    companion object {
        /**
         * Debug builds only: lets tooling (the screenshot workflow) hand the
         * shell one command at launch. Release builds never read it.
         */
        const val EXTRA_COMMAND = "com.vedant.nullapp.extra.COMMAND"
    }
}
