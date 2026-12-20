package com.svgv.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.AppSpacing
import com.svgv.app.ui.theme.ElevatedSurface
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.OnLimeAccent
import com.svgv.app.ui.theme.PrimaryText
import com.svgv.app.ui.theme.SecondaryText

/**
 * Intentional minimal dark empty state with custom vector bezier illustration.
 */
@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.Section, vertical = AppSpacing.Major),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        VectorEmblemIllustration(modifier = Modifier.size(104.dp))

        Spacer(modifier = Modifier.height(AppSpacing.Section))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = PrimaryText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(AppSpacing.Compact))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = SecondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = AppSpacing.Standard)
        )

        if (primaryActionLabel != null && onPrimaryAction != null) {
            Spacer(modifier = Modifier.height(AppSpacing.Section))

            Button(
                onClick = onPrimaryAction,
                shape = RoundedCornerShape(AppRadii.Pill),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeAccent,
                    contentColor = OnLimeAccent
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_state_primary_action")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FileOpen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = primaryActionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }

        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(AppSpacing.Compact))

            TextButton(
                onClick = onSecondaryAction,
                colors = ButtonDefaults.textButtonColors(contentColor = SecondaryText),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_state_secondary_action")
            ) {
                Icon(
                    imageVector = Icons.Outlined.CreateNewFolder,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = secondaryActionLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun VectorEmblemIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Subtle outer halo circle
        drawCircle(
            color = ElevatedSurface.copy(alpha = 0.7f),
            radius = w * 0.44f,
            center = Offset(cx, cy)
        )

        // Geometric diamond frame (echoes the app icon)
        val r = w * 0.28f
        val diamond = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        drawPath(
            path = diamond,
            color = LimeAccent.copy(alpha = 0.85f),
            style = Stroke(width = 3.5.dp.toPx(), join = StrokeJoin.Round)
        )

        // Sweeping bezier curves inside diamond
        val curveLeft = Path().apply {
            moveTo(cx - r * 0.9f, cy + r * 0.65f)
            cubicTo(
                cx - r * 0.8f, cy + r * 0.1f,
                cx - r * 0.35f, cy - r * 0.15f,
                cx - r * 0.12f, cy - r * 0.18f
            )
        }
        drawPath(
            path = curveLeft,
            color = PrimaryText,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        val curveRight = Path().apply {
            moveTo(cx + r * 0.15f, cy + r * 0.18f)
            cubicTo(
                cx + r * 0.55f, cy + r * 0.12f,
                cx + r * 0.78f, cy - r * 0.22f,
                cx + r * 0.86f, cy - r * 0.68f
            )
        }
        drawPath(
            path = curveRight,
            color = PrimaryText,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Crisp square vector anchor nodes
        val nodeSize = 8.dp.toPx()
        val half = nodeSize / 2f
        val nodes = listOf(
            Offset(cx - r * 0.9f, cy + r * 0.65f),
            Offset(cx - r * 0.12f, cy - r * 0.18f),
            Offset(cx + r * 0.15f, cy + r * 0.18f),
            Offset(cx + r * 0.86f, cy - r * 0.68f)
        )
        nodes.forEach { pt ->
            drawRect(
                color = PrimaryText,
                topLeft = Offset(pt.x - half, pt.y - half),
                size = Size(nodeSize, nodeSize)
            )
            drawRect(
                color = ElevatedSurface,
                topLeft = Offset(pt.x - half + 2.dp.toPx(), pt.y - half + 2.dp.toPx()),
                size = Size(nodeSize - 4.dp.toPx(), nodeSize - 4.dp.toPx())
            )
        }
    }
}
