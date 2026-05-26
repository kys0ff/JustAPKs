package off.kys.justapks.model

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class AppInfo(
    val name: String,
    val packageName: String,
    val isSystem: Boolean,
    val sourceDir: String
)