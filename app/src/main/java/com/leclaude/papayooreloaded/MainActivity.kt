package com.leclaude.papayooreloaded

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.leclaude.papayooreloaded.data.backup.BackupFiles
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get

/** Point d'entrée unique de l'application Android ; l'interface est commune avec la version web ([App]). */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch { get<BackupFiles>().finishInterruptedWrite() }
        setContent { App() }
    }
}
