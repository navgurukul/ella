package org.navgurukul.ella

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import org.navgurukul.ella.ui.navigation.AppNavGraph
import org.navgurukul.ella.ui.theme.EllaTheme
import org.navgurukul.ella.ui.theme.NeutralBg

class MainActivity : ComponentActivity() {

    private val conversationViewModel: ConversationViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* result handled inside each screen */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EllaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = NeutralBg,
                ) {
                    AppNavGraph(
                        conversationViewModel = conversationViewModel,
                        onRequestPermission = {
                            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                    )
                }
            }
        }
    }
}
