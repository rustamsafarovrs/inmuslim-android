package tj.rsdevteam.inmuslim.core.config

import android.os.Build
import tj.rsdevteam.inmuslim.core.BuildConfig

/**
 * Created by Rustam Safarov on 8/13/23.
 * github.com/rustamsafarovrs
 */

object BuildVars {

    val BUILD_TYPE = if (BuildConfig.DEBUG) BuildType.BETA else BuildType.PROD
    const val BASE_URL = BuildConfig.BASE_URL
    const val VERSION_NAME = BuildConfig.VERSION_NAME
    const val VERSION_CODE = BuildConfig.VERSION_CODE
}

val BuildVars.userAgent: String
    get() = "Inmuslim/${BuildVars.VERSION_NAME} (Android ${Build.VERSION.RELEASE}; ${BuildVars.BUILD_TYPE.name})"

enum class BuildType {
    BETA,
    PROD,
}
