package tj.rsdevteam.inmuslim.ui.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tj.rsdevteam.inmuslim.core.router.theme.InmuslimShapes
import tj.rsdevteam.inmuslim.core.router.theme.InmuslimTypo
import tj.rsdevteam.inmuslim.res.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsTopBar(
    @StringRes titleResId: Int,
    scrollBehavior: TopAppBarScrollBehavior,
    didClickBack: () -> Unit,
) {
    LargeTopAppBar(
        title = {
            Text(
                text = stringResource(id = titleResId),
                style = InmuslimTypo.headlineMedium.copy(fontWeight = FontWeight.Bold),
            )
        },
        navigationIcon = {
            IconButton(onClick = didClickBack) {
                Icon(
                    painterResource(R.drawable.ic_arrow_back_24),
                    contentDescription = stringResource(R.string.common_action_back),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.largeTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
internal fun SettingsSection(@StringRes titleResId: Int, content: @Composable ColumnScope.() -> Unit) {
    Text(
        text = stringResource(titleResId).uppercase(),
        style = InmuslimTypo.labelLarge.copy(
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp,
        ),
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
    )
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth(),
        shape = InmuslimShapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(content = content)
    }
}

@Composable
internal fun SettingIcon(@DrawableRes iconResId: Int) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
internal fun SettingText(
    title: String,
    desc: String,
    modifier: Modifier = Modifier,
    descColor: Color = Color.Unspecified,
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = InmuslimTypo.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (desc.isNotEmpty()) {
            Text(
                text = desc,
                style = InmuslimTypo.bodyMedium,
                color = descColor.takeOrElse { MaterialTheme.colorScheme.onSurfaceVariant },
            )
        }
    }
}

@Composable
internal fun SettingItem(
    didClick: () -> Unit,
    @DrawableRes iconResId: Int,
    title: String,
    desc: String,
    showDivider: Boolean = false,
    descColor: Color = Color.Unspecified,
    value: String? = null,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { didClick.invoke() }
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingIcon(iconResId)
            Spacer(modifier = Modifier.width(16.dp))
            SettingText(title = title, desc = desc, modifier = Modifier.weight(1f), descColor = descColor)
            if (value != null) {
                Text(
                    text = value,
                    style = InmuslimTypo.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                )
            }
            Icon(
                painter = painterResource(R.drawable.outline_arrow_forward_ios_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp),
            )
        }
        if (showDivider) SettingDivider()
    }
}

@Composable
internal fun SettingDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    )
}

@Composable
internal fun SwitchSettingItem(
    @DrawableRes iconResId: Int,
    @StringRes titleResId: Int,
    @StringRes descResId: Int,
    checked: Boolean,
    onToggle: () -> Unit,
    showDivider: Boolean = false,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = checked, role = Role.Switch, onValueChange = { onToggle() })
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingIcon(iconResId)
            Spacer(modifier = Modifier.width(16.dp))
            SettingText(
                title = stringResource(titleResId),
                desc = stringResource(descResId),
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Switch(checked = checked, onCheckedChange = null)
        }
        if (showDivider) SettingDivider()
    }
}
