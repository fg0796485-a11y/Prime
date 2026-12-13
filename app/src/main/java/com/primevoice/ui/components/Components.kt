package com.primevoice.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.primevoice.ui.theme.*
@Composable fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
        Box(Modifier.background(Brush.verticalGradient(listOf(BlackCard.copy(alpha = .9f), BlackDeep.copy(alpha = .95f))))) {
            Column(Modifier.padding(16.dp), content = content)
        }
    }
}
@Composable fun NeonButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = NeonBlue) {
    Button(onClick = onClick, modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = .15f)),
        shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, color)) {
        Text(text, color = color)
    }
}
