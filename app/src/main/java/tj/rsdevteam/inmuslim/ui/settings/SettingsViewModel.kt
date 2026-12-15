package tj.rsdevteam.inmuslim.ui.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.data.repositories.SettingsRepository
import javax.inject.Inject

/**
 * Created by Rustam Safarov on 8/29/26.
 * github.com/rustamsafarovrs
 */
@HiltViewModel
class SettingsViewModel
@Inject constructor(
    private val analytics: AnalyticsTracker,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsScreenState(isHapticEnabled = settingsRepository.isHapticEnabled()))
    val state = _state.asStateFlow()

    fun handleEvent(event: SettingsUIEvent) {
        when (event) {
            is SettingsUIEvent.DidClickRegion -> analytics.log(AnalyticsEvent.SettingsRegionClicked)
            is SettingsUIEvent.DidClickLanguage -> analytics.log(AnalyticsEvent.SettingsLanguageClicked)
            is SettingsUIEvent.DidClickNotifications -> analytics.log(AnalyticsEvent.SettingsNotificationsClicked)
            is SettingsUIEvent.DidToggleHaptic -> toggleHaptic()
        }
    }

    private fun toggleHaptic() {
        val enabled = !state.value.isHapticEnabled
        settingsRepository.setHapticEnabled(enabled)
        _state.update { it.copy(isHapticEnabled = enabled) }
        analytics.log(AnalyticsEvent.TasbihHapticToggled(enabled))
    }
}
