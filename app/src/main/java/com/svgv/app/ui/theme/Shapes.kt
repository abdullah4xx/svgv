package com.svgv.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val SvgViewerShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object AppRadii {
    val FolderCard = 18.dp
    val FileRow = 16.dp
    val Thumbnail = 12.dp
    val SearchBar = 24.dp
    val Pill = 999.dp
    val Menu = 16.dp
    val BottomSheet = 24.dp
    val ControlPill = 24.dp
}

object AppSpacing {
    val Tiny = 4.dp
    val Compact = 8.dp
    val Component = 12.dp
    val Standard = 16.dp
    val Section = 24.dp
    val Major = 32.dp
}
