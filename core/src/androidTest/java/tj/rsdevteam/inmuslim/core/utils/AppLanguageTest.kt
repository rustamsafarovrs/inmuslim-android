package tj.rsdevteam.inmuslim.core.utils

import android.content.res.Configuration
import android.os.LocaleList
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppLanguageTest {

    private fun languageOf(tags: String): AppLanguage {
        val configuration = Configuration().apply { setLocales(LocaleList.forLanguageTags(tags)) }
        return AppLanguage.of(configuration)
    }

    @Test
    fun readsTheLanguageTheAppIsShownIn() {
        assertEquals(AppLanguage.TAJIK, languageOf("tg-TJ"))
        assertEquals(AppLanguage.RUSSIAN, languageOf("ru-RU"))
        assertEquals(AppLanguage.ENGLISH, languageOf("en-GB"))
    }

    @Test
    fun skipsDeviceLanguagesTheAppHasNoStringsFor() {
        assertEquals(AppLanguage.RUSSIAN, languageOf("de-DE,ru-RU"))
    }

    @Test
    fun fallsBackToTajikLikeTheDefaultResources() {
        assertEquals(AppLanguage.TAJIK, languageOf("de-DE"))
    }
}
