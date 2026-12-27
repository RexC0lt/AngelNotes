package com.rexc0lt.angelnotes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rexc0lt.angelnotes.data.NotePriority
import com.rexc0lt.angelnotes.ui.theme.EvaBlack
import com.rexc0lt.angelnotes.ui.theme.EvaGreen
import com.rexc0lt.angelnotes.ui.theme.EvaLine
import com.rexc0lt.angelnotes.ui.theme.EvaMuted
import com.rexc0lt.angelnotes.ui.theme.EvaOrange
import com.rexc0lt.angelnotes.ui.theme.EvaPanel
import com.rexc0lt.angelnotes.ui.theme.EvaRed
import com.rexc0lt.angelnotes.ui.theme.EvaText

private val PanelShape = RoundedCornerShape(3.dp)

@Composable
fun EvaPanel(
    modifier: Modifier = Modifier,
    accentColor: Color = EvaGreen,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickModifier = if (onClick == null) Modifier else Modifier.clickable(onClick = onClick)
    Column(
        modifier = modifier
            .background(EvaPanel, PanelShape)
            .border(1.dp, EvaLine, PanelShape)
            .clip(PanelShape)
            .then(clickModifier)
            .padding(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
                .height(2.dp),
        ) {
            Box(
                Modifier
                    .width(44.dp)
                    .fillMaxHeight()
                    .background(accentColor),
            )
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .width(8.dp)
                    .fillMaxHeight()
                    .background(accentColor.copy(alpha = 0.35f)),
            )
        }
        content()
    }
}

@Composable
fun EvaLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = EvaMuted,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.labelSmall,
    )
}

@Composable
fun StatusLight(
    label: String,
    modifier: Modifier = Modifier,
    color: Color = EvaGreen,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(
            Modifier
                .size(6.dp)
                .background(color, RoundedCornerShape(50)),
        )
        EvaLabel(text = label, color = color)
    }
}

@Composable
fun PriorityTag(priority: NotePriority) {
    val color = priorityColor(priority)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(14.dp)
                .background(color),
        )
        EvaLabel(text = priorityLabel(priority), color = color)
    }
}

@Composable
fun EvaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    minLines: Int = 1,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { EvaLabel(text = label) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        minLines = minLines,
        shape = PanelShape,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = EvaText,
            unfocusedTextColor = EvaText,
            focusedBorderColor = EvaGreen,
            unfocusedBorderColor = EvaLine,
            focusedLabelColor = EvaGreen,
            unfocusedLabelColor = EvaMuted,
            cursorColor = EvaGreen,
            focusedContainerColor = EvaPanel,
            unfocusedContainerColor = EvaPanel,
        ),
    )
}

@Composable
fun DeleteNoteDialog(
    noteTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "PURGE RECORD? // 削除",
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            Text(
                text = "“$noteTitle” will be permanently removed from the local archive.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = PanelShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EvaRed,
                    contentColor = EvaBlack,
                ),
            ) {
                Text("PURGE", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = EvaMuted, style = MaterialTheme.typography.labelLarge)
            }
        },
        containerColor = EvaPanel,
        titleContentColor = EvaOrange,
        textContentColor = EvaText,
        shape = PanelShape,
    )
}

fun Modifier.evaGrid(): Modifier = drawBehind {
    val spacing = 48.dp.toPx()
    val color = EvaLine.copy(alpha = 0.16f)
    var x = 0f
    while (x < size.width) {
        drawLine(color, Offset(x, 0f), Offset(x, size.height), 1f)
        x += spacing
    }
    var y = 0f
    while (y < size.height) {
        drawLine(color, Offset(0f, y), Offset(size.width, y), 1f)
        y += spacing
    }
}

fun priorityColor(priority: NotePriority): Color = when (priority) {
    NotePriority.STANDARD -> EvaGreen
    NotePriority.ELEVATED -> EvaOrange
    NotePriority.CRITICAL -> EvaRed
}

fun priorityLabel(priority: NotePriority): String = when (priority) {
    NotePriority.STANDARD -> "ROUTINE // 通常"
    NotePriority.ELEVATED -> "ELEVATED // 注意"
    NotePriority.CRITICAL -> "CRITICAL // 警告"
}
