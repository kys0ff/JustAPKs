package off.kys.justapks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition
import off.kys.justapks.ui.apk.ApkExtractorScreen
import off.kys.justapks.ui.theme.JustAPKsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JustAPKsTheme {
                Navigator(ApkExtractorScreen()) { SlideTransition(it) }
            }
        }
    }
}