package com.svgv.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.svgv.app.R
import com.svgv.app.data.model.FilterCategory
import com.svgv.app.ui.theme.AppMotion
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.AppSpacing
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.OnLimeAccent
import com.svgv.app.ui.theme.SecondarySurface
import com.svgv.app.ui.theme.SecondaryText

private data class FilterChipSpec(
    val category: FilterCategory,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val filterSpecs = listOf(
    FilterChipSpec(
        category = FilterCategory.ALL,
        labelRes = R.string.filter_all,
        selectedIcon = Icons.Rounded.Apps,
        unselectedIcon = Icons.Rounded.Apps,
        tag = "filter_chip_all"
    ),
    FilterChipSpec(
        category = FilterCategory.RECENT,
        labelRes = R.string.recent,
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        tag = "filter_chip_recent"
    ),
    FilterChipSpec(
        category = FilterCategory.FAVORITES,
        labelRes = R.string.favorites,
        selectedIcon = Icons.Rounded.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        tag = "filter_chip_favorites"
    )
)

@Composable
fun FilterChipRow(
    selectedFilter: FilterCategory,
    onSelectFilter: (FilterCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = AppSpacing.Standard),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Compact)
    ) {
        items(filterSpecs, key = { it.category.name }) { spec ->
            val selected = spec.category == selectedFilter
            val containerColor by animateColorAsState(
                targetValue = if (selected) LimeAccent else SecondarySurface,
                animationSpec = tween(durationMillis = AppMotion.COMPONENT_TRANSITION_MS),
                label = "chip_bg_${spec.category.name}"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) OnLimeAccent else SecondaryText,
                animationSpec = tween(durationMillis = AppMotion.COMPONENT_TRANSITION_MS),
                label = "chip_fg_${spec.category.name}"
            )

            Surface(
                onClick = { onSelectFilter(spec.category) },
                shape = RoundedCornerShape(AppRadii.Pill),
                color = containerColor,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(spec.tag)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(spec.labelRes),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = contentColor
                    )
                }
            }
        }
    }
}
