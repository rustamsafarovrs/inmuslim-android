package tj.rsdevteam.inmuslim.feature.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tj.rsdev.uicomponents.HighlightColors
import tj.rsdev.uicomponents.Prayer
import tj.rsdev.uicomponents.PrayerIcon
import tj.rsdev.uicomponents.ProgressIndicator
import tj.rsdev.uicomponents.StarBadge
import tj.rsdev.uicomponents.UiConst.ArabicFontFamily
import tj.rsdev.uicomponents.UiConst.TABULAR_NUMBERS
import tj.rsdev.uicomponents.girihPath
import tj.rsdev.uicomponents.highlightColors
import tj.rsdev.uicomponents.mihrabPath
import tj.rsdev.uicomponents.segmentShape
import tj.rsdev.uicomponents.timeOf
import tj.rsdev.uicomponents.toErrorText
import tj.rsdevteam.inmuslim.core.resolve
import tj.rsdevteam.inmuslim.core.utils.AppLanguage
import tj.rsdevteam.inmuslim.core.utils.TimeUtils
import tj.rsdevteam.inmuslim.core.utils.is24HourFormat
import tj.rsdevteam.inmuslim.data.models.Region
import tj.rsdevteam.inmuslim.data.models.Timing
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.FRAME_ALPHA
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.PATTERN_ALPHA
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.PATTERN_DEPTH
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.ReadyPrayers
import tj.rsdevteam.inmuslim.feature.onboarding.OnboardingConst.TIME_PLACEHOLDER
import tj.rsdevteam.inmuslim.res.R

@Composable
internal fun WelcomeStep(
    language: AppLanguage,
    canChangeLanguage: Boolean,
    didSelectLanguage: (AppLanguage) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        WelcomeHero(modifier = Modifier.padding(horizontal = 16.dp))
        StepHeader(
            titleResId = R.string.base_title_welcome,
            descriptionResId = R.string.base_description_welcome,
            modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 20.dp),
        )
        if (canChangeLanguage) {
            SectionLabel(
                textResId = R.string.common_title_choose_language,
                modifier = Modifier.padding(start = 32.dp, top = 24.dp, end = 32.dp, bottom = 10.dp),
            )
            Column(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                AppLanguage.entries.forEachIndexed { index, item ->
                    OptionRow(
                        title = stringResource(item.nameResId),
                        selected = item == language,
                        shape = segmentShape(index, AppLanguage.entries.size),
                        onClick = { didSelectLanguage(item) },
                        lead = { LanguageBadge(code = stringResource(item.codeResId), selected = item == language) },
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeHero(modifier: Modifier = Modifier) {
    val colors = highlightColors()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(264.dp)
            .mihrabBackground(colors)
            .padding(start = 24.dp, top = 36.dp, end = 24.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        StarBadge(color = colors.content, filled = true, size = 56.dp) {
            Icon(
                painter = painterResource(R.drawable.ic_isha_24),
                contentDescription = null,
                tint = colors.container,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 44.sp,
                lineHeight = 52.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp,
            ),
            color = colors.content,
            modifier = Modifier.padding(top = 12.dp),
        )
        Text(
            text = stringResource(R.string.common_other_salaam_arabic),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = ArabicFontFamily,
                fontSize = 26.sp,
                lineHeight = 36.sp,
            ),
            color = colors.content,
        )
    }
}

private fun Modifier.mihrabBackground(colors: HighlightColors) = drawWithCache {
    val arch = mihrabPath(size, this, cornerRadius = 32.dp)
    val frame = mihrabPath(size, this, cornerRadius = 32.dp, inset = 10.dp)
    val pattern = girihPath(size, this, PATTERN_DEPTH)
    val patternBrush = Brush.verticalGradient(
        colors = listOf(colors.content.copy(alpha = PATTERN_ALPHA), colors.content.copy(alpha = 0f)),
        startY = 0f,
        endY = size.height * PATTERN_DEPTH,
    )
    val patternStroke = Stroke(width = 1.dp.toPx())
    val frameStroke = Stroke(width = 1.5.dp.toPx())
    onDrawBehind {
        drawPath(arch, colors.container)
        clipPath(arch) { drawPath(pattern, patternBrush, style = patternStroke) }
        drawPath(frame, colors.content.copy(alpha = FRAME_ALPHA), style = frameStroke)
    }
}

@Composable
internal fun CityStep(state: OnboardingScreenState, handleEvent: (OnboardingUIEvent) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        StepHeader(
            titleResId = R.string.base_title_your_city,
            descriptionResId = R.string.base_description_your_city,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
        )
        SearchField(
            query = state.query,
            onQueryChange = { handleEvent(OnboardingUIEvent.DidChangeQuery(it)) },
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        )
        val regions = state.visibleRegions
        when {
            state.base.isLoading -> ProgressIndicator()
            state.regions.isEmpty() && state.base.error != null -> MessageState(
                iconResId = R.drawable.ic_brightness_alert_24,
                title = state.base.error.toErrorText().resolve(),
            ) {
                TextButton(onClick = { handleEvent(OnboardingUIEvent.DidClickRetry) }) {
                    Text(text = stringResource(R.string.common_action_retry))
                }
            }

            regions.isEmpty() && state.query.isNotBlank() -> MessageState(
                iconResId = R.drawable.ic_search_24,
                title = stringResource(R.string.base_other_no_city_found),
            )

            else -> RegionList(
                regions = regions,
                selectedRegionId = state.selectedRegionId,
                didSelect = { handleEvent(OnboardingUIEvent.DidSelectRegion(it)) },
            )
        }
    }
}

@Composable
private fun RegionList(regions: List<Region>, selectedRegionId: Long?, didSelect: (Region) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .selectableGroup(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        itemsIndexed(regions, key = { _, region -> region.id }) { index, region ->
            OptionRow(
                title = region.name,
                selected = region.id == selectedRegionId,
                shape = segmentShape(index, regions.size),
                onClick = { didSelect(region) },
                minHeight = 56.dp,
            )
        }
    }
}

@Composable
internal fun ReadyStep(regionName: String?, language: AppLanguage, timing: Timing?) {
    val is24Hour = LocalContext.current.is24HourFormat()
    val colors = highlightColors()
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, top = 4.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StarBadge(color = colors.container, filled = true, size = 56.dp) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_24),
                    contentDescription = null,
                    tint = colors.content,
                    modifier = Modifier.size(28.dp),
                )
            }
            ReadyTitle()
            FlowRow(
                modifier = Modifier.padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                regionName?.let { InfoChip(iconResId = R.drawable.ic_location_on_24, text = it) }
                InfoChip(iconResId = R.drawable.ic_dictionary_24, text = stringResource(language.nameResId))
            }
        }
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            ReadyPrayers.forEachIndexed { index, prayer ->
                ReadyPrayerRow(
                    prayer = prayer,
                    time = timing?.let { TimeUtils.formatTime(it.timeOf(prayer), is24Hour) } ?: TIME_PLACEHOLDER,
                    shape = segmentShape(index, ReadyPrayers.size),
                )
            }
        }
        TasbihTip(modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp))
    }
}

@Composable
private fun ReadyTitle() {
    Text(
        text = stringResource(R.string.base_title_all_set),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 12.dp),
    )
    Text(
        text = stringResource(R.string.base_description_all_set),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun ReadyPrayerRow(prayer: Prayer, time: String, shape: Shape) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(scheme.surfaceContainerLow, shape)
            .padding(start = 8.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(scheme.surfaceContainerHigh, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            PrayerIcon(prayer, tint = scheme.onSurfaceVariant)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(prayer.nameResId),
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 22.sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(prayer.arabicResId),
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ArabicFontFamily, lineHeight = 18.sp),
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Left,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Text(
            text = time,
            style = MaterialTheme.typography.titleLarge.copy(
                lineHeight = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.3).sp,
                fontFeatureSettings = TABULAR_NUMBERS,
            ),
            color = scheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun TasbihTip(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.secondaryContainer, RoundedCornerShape(24.dp))
            .padding(start = 16.dp, top = 14.dp, end = 20.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(scheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_tasbih_24),
                contentDescription = null,
                tint = scheme.onPrimaryContainer,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.tasbih_title_tip),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                color = scheme.onSurface,
            )
            Text(
                text = stringResource(R.string.tasbih_description_tip),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}
