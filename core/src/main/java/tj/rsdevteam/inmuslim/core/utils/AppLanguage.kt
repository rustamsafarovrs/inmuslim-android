package tj.rsdevteam.inmuslim.core.utils

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import tj.rsdevteam.inmuslim.res.R
import java.util.Locale

enum class AppLanguage(
    val tag: String,
    @StringRes val codeResId: Int,
    @StringRes val nameResId: Int,
) {
    // The system picker stores "tg-TJ" for the "tg" entry of locales_config.xml and doesn't recognise a bare "tg"
    TAJIK("tg-TJ", R.string.common_other_language_code_tajik, R.string.common_other_language_tajik),
    RUSSIAN("ru", R.string.common_other_language_code_russian, R.string.common_other_language_russian),
    ENGLISH("en", R.string.common_other_language_code_english, R.string.common_other_language_english),
    ;

    val code: String get() = Locale.forLanguageTag(tag).language

    companion object {

        // A device language the app has no folder for falls back to values/, which is Tajik
        fun of(configuration: Configuration): AppLanguage {
            val match = configuration.locales.getFirstMatch(entries.map { it.code }.toTypedArray())
            return entries.firstOrNull { it.code == match?.language } ?: TAJIK
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun Context.setAppLanguage(language: AppLanguage) {
    getSystemService(LocaleManager::class.java)?.applicationLocales = LocaleList.forLanguageTags(language.tag)
}
