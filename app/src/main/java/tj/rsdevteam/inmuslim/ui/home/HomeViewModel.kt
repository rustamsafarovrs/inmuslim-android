package tj.rsdevteam.inmuslim.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import tj.rsdev.uicomponents.bottomsheet.error.ErrorBottomSheetConfig
import tj.rsdev.uicomponents.toErrorText
import tj.rsdevteam.inmuslim.AppConst.MIDNIGHT_RELOAD_DELAY_MILLIS
import tj.rsdevteam.inmuslim.analytics.AnalyticsEvent
import tj.rsdevteam.inmuslim.analytics.AnalyticsTracker
import tj.rsdevteam.inmuslim.core.Const.MILLIS_IN_SECOND
import tj.rsdevteam.inmuslim.core.Resource
import tj.rsdevteam.inmuslim.core.utils.TimeUtils
import tj.rsdevteam.inmuslim.data.Const.UNSET_ID
import tj.rsdevteam.inmuslim.data.repositories.RegionRepository
import tj.rsdevteam.inmuslim.data.repositories.TimingRepository
import tj.rsdevteam.inmuslim.data.repositories.UserRepository
import tj.rsdevteam.inmuslim.feature.fasting.ui.FastingSchedule
import tj.rsdevteam.inmuslim.utils.Utils
import tj.rsdevteam.inmuslim.utils.WallClock
import javax.inject.Inject

/**
 * Created by Rustam Safarov on 8/13/23.
 * github.com/rustamsafarovrs
 */

@HiltViewModel
class HomeViewModel
@Inject constructor(
    private val analytics: AnalyticsTracker,
    private val regionRepository: RegionRepository,
    private val timingRepository: TimingRepository,
    private val userRepository: UserRepository,
    private val clock: WallClock,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeScreenState())
    val state = _state.asStateFlow()

    private var clockJob: Job? = null
    private var timingJob: Job? = null

    // Null after a failed load: the next DidStart retries it, the clock doesn't
    private var timingDate: String? = null
    private var timingRegionId: Long? = null
    private var todayDate = ""
    private var tomorrowDate = ""
    private val isTimingOfToday get() = todayDate == today()

    // Just after midnight the server's clock may still be on yesterday
    private val serverDate get() = TimeUtils.isoDate(clock.millis() - MIDNIGHT_RELOAD_DELAY_MILLIS)

    init {
        if (userRepository.getUserId() != UNSET_ID) {
            if (userRepository.getFirebaseToken().isEmpty()) {
                updateMessagingId()
            }
        }
        refresh()
    }

    private fun getTiming() {
        val regionId = regionRepository.getRegionId()
        val date = today()
        timingDate = serverDate
        timingRegionId = regionId
        val nextDate = TimeUtils.nextIsoDate(clock.millis())
        timingJob?.cancel()
        timingJob = viewModelScope.launch {
            val isFirstLoad = state.value.timing == null
            timingRepository.getTiming(regionId).collect { rs ->
                when (rs) {
                    is Resource.InProgress -> Unit
                    is Resource.Success -> {
                        todayDate = date
                        tomorrowDate = nextDate
                        _state.update { it.copy(timing = rs.data) }
                        updateSchedule()
                    }

                    is Resource.Error -> {
                        timingDate = null
                        analytics.log(AnalyticsEvent.TimingLoadFailed(rs.error?.message))
                        _state.update {
                            it.copy(
                                errorBottomSheetConfig = ErrorBottomSheetConfig(msg = rs.error.toErrorText()),
                                fasting = if (isTimingOfToday) it.fasting else null,
                            )
                        }
                    }
                }
                _state.update { it.copy(showLoading = isFirstLoad && rs is Resource.InProgress) }
            }
        }
    }

    private fun registerUser() {
        viewModelScope.launch {
            userRepository.registerUser(Utils.getDeviceInfo())
                .collect { rs ->
                    when (rs) {
                        is Resource.InProgress -> Unit
                        is Resource.Success -> {
                            analytics.setUserId(userRepository.getUserId().toString())
                            analytics.log(AnalyticsEvent.UserRegistered)
                            updateMessagingId()
                        }

                        is Resource.Error -> analytics.log(AnalyticsEvent.UserRegisterFailed(rs.error?.message))
                    }
                }
        }
    }

    private fun updateMessagingId() {
        viewModelScope.launch {
            userRepository.updateMessagingId()
                .collect { rs ->
                    when (rs) {
                        is Resource.InProgress -> Unit
                        is Resource.Success -> analytics.log(AnalyticsEvent.MessagingIdUpdated)
                        is Resource.Error -> analytics.log(AnalyticsEvent.MessagingIdUpdateFailed(rs.error?.message))
                    }
                }
        }
    }

    fun handleEvent(event: HomeUIEvent) {
        when (event) {
            is HomeUIEvent.Refresh -> refresh()
            is HomeUIEvent.ReviewShowed -> reviewShowed()
            is HomeUIEvent.DismissDialog -> dismissDialog()
            is HomeUIEvent.DidStart -> didStart()
            is HomeUIEvent.DidStop -> clockJob?.cancel()
        }
    }

    private fun refresh() {
        getTiming()
        if (userRepository.needRegister()) {
            registerUser()
        }
    }

    fun reviewShowed() {
        analytics.log(AnalyticsEvent.InAppReviewRequested)
        userRepository.saveReviewShown()
        _state.update { it.copy(shouldRequestReview = false) }
    }

    fun dismissDialog() {
        _state.update { it.copy(errorBottomSheetConfig = null) }
    }

    private fun didStart() {
        val today = today()
        userRepository.recordVisit(today)
        val shouldRequestReview = userRepository.shouldRequestReview()
        _state.update { it.copy(shouldRequestReview = shouldRequestReview) }
        val isRegionChanged = timingRegionId != regionRepository.getRegionId()
        if (isRegionChanged) {
            // the old region's times would show until the new ones load
            _state.update { it.copy(timing = null, hero = null, statuses = emptyMap(), fasting = null) }
        }
        if (!isTimingOfToday) {
            _state.update { it.copy(fasting = null) }
        }
        if (isRegionChanged || timingDate != serverDate) {
            getTiming()
        }
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (isActive) {
                if (timingDate != null && timingDate != serverDate) {
                    getTiming()
                }
                updateSchedule()
                delay(MILLIS_IN_SECOND - clock.millis() % MILLIS_IN_SECOND)
            }
        }
    }

    private fun updateSchedule() {
        val timing = state.value.timing ?: return
        val now = TimeUtils.secondsOfDay(clock.millis())
        val hero = PrayerSchedule.heroAt(timing, now)
        val statuses = PrayerSchedule.statusesAt(timing, hero, now)
        _state.update {
            it.copy(
                hero = hero,
                // Same map instance lets HomeSchedule skip recomposing on every tick
                statuses = if (statuses == it.statuses) it.statuses else statuses,
                // Yesterday's fast on today's clock could announce a fast on Eid
                fasting = if (isTimingOfToday) {
                    FastingSchedule.fastingAt(timing, todayDate, tomorrowDate, now)
                } else {
                    it.fasting
                },
            )
        }
    }

    private fun today() = TimeUtils.isoDate(clock.millis())
}
