package com.example.bloodbridge.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BackgroundPattern(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier = modifier.alpha(0.3f)) {
        val dropPath = Path()
        val spacing = 60.dp.toPx()
        val dropWidth = 20.dp.toPx()
        val dropHeight = 25.dp.toPx()

        val cols = (size.width / spacing).toInt() + 1
        val rows = (size.height / spacing).toInt() + 1

        for (row in 0..rows) {
            for (col in 0..cols) {
                val x = col * spacing + if (row % 2 == 0) 0f else spacing / 2
                val y = row * spacing

                dropPath.reset()
                dropPath.moveTo(x, y - dropHeight / 2)
                dropPath.cubicTo(
                    x + dropWidth, y + dropHeight / 2,
                    x + dropWidth / 2, y + dropHeight,
                    x, y + dropHeight
                )
                dropPath.cubicTo(
                    x - dropWidth / 2, y + dropHeight,
                    x - dropWidth, y + dropHeight / 2,
                    x, y - dropHeight / 2
                )

                drawPath(
                    path = dropPath,
                    color = color,
                    style = Fill
                )
            }
        }
    }
}

@Composable
fun RegistrationTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        placeholder = { if (placeholder.isNotEmpty()) Text(placeholder) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = Color.Gray) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = singleLine,
        minLines = minLines,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFE53935),
            unfocusedBorderColor = Color.LightGray,
            focusedLabelColor = Color(0xFFE53935)
        )
    )
}

@Composable
fun RegistrationSectionHeader(title: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFFE53935),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )
        )
    }
}
