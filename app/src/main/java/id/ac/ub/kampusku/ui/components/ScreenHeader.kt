package id.ac.ub.kampusku.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.ub.kampusku.ui.theme.Biru

@Composable
fun ScreenHeader(title: String, subtitle: String, modifier: Modifier = Modifier) {
    val icon = when (title) {
        "Catatan" -> Icons.Filled.Edit
        "Tugas" -> Icons.Filled.CheckCircle
        else -> Icons.Filled.Place
    }
    Box(
        modifier
            .padding(top = 4.dp, bottom = 12.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(Biru, Color(0xFF2F62B5))))
    ) {
        Icon(
            icon, contentDescription = null, tint = Color.White.copy(alpha = 0.14f),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp).size(72.dp)
        )
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium)
        }
    }
}