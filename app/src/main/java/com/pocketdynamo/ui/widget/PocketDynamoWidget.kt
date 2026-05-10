package com.pocketdynamo.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.pocketdynamo.PocketDynamoApp
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class PocketDynamoWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as PocketDynamoApp
        val streak = app.userPreferences.streakCount.first()
        val today = LocalDate.now()
        val completed = app.taskRepository.getCompletedCountForDate(today).first()
        val total = app.taskRepository.getTotalCountForDate(today).first()

        provideContent {
            WidgetContent(streak = streak, completed = completed, total = total)
        }
    }
}

@Composable
private fun WidgetContent(streak: Int, completed: Int, total: Int) {
    val bg     = ColorProvider(Color(0xFFFFFFFF))
    val muted  = ColorProvider(Color(0xFF6B7280))
    val orange = ColorProvider(Color(0xFFE85428))
    val body   = ColorProvider(Color(0xFF111827))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bg)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "⚡ PocketDynamo",
            style = TextStyle(color = muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        )
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = if (streak == 0) "Start your streak!" else "🔥 $streak day streak",
            style = TextStyle(color = orange, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = if (total == 0) "No tasks today" else "$completed / $total tasks done today",
            style = TextStyle(color = body, fontSize = 13.sp)
        )
    }
}
