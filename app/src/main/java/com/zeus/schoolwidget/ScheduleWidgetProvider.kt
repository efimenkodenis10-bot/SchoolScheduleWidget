package com.zeus.schoolwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Lesson(val number: String, val subject: String, val room: String)

class ScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id -> updateOne(context, manager, id) }
    }

    companion object {
        fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            val prefs = context.getSharedPreferences("schedule", Context.MODE_PRIVATE)
            val lines = prefs.getString("lines", MainActivity.DEFAULT_SCHEDULE) ?: ""
            val lessons = lines.lines().mapNotNull { line ->
                val p = line.split("|", limit = 3).map { it.trim() }
                if (p.size >= 2 && p[0].isNotBlank() && p[1].isNotBlank()) {
                    Lesson(p[0], p[1], p.getOrElse(2) { "" })
                } else null
            }.take(7)

            val date = SimpleDateFormat("EEE, d MMM", Locale("ru")).format(Date())
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }
            views.setTextViewText(R.id.widget_day, date)

            if (lessons.isEmpty()) {
                views.setTextViewText(R.id.widget_current, "Добавь уроки")
                views.setTextViewText(R.id.widget_room, "Открой приложение")
                views.setTextViewText(R.id.widget_lessons, "Расписание пока пустое")
            } else {
                val first = lessons.first()
                views.setTextViewText(R.id.widget_current, first.subject)
                views.setTextViewText(
                    R.id.widget_room,
                    if (first.room.isNotBlank()) "Кабинет ${first.room}" else "Урок №${first.number}"
                )
                val upcoming = lessons.drop(1)
                val content = if (upcoming.isEmpty()) "Других уроков нет" else
                    upcoming.joinToString("\n") { lesson ->
                        val room = lesson.room.takeIf { it.isNotBlank() }?.let { "  ·  $it" } ?: ""
                        "${lesson.number}. ${lesson.subject}$room"
                    }
                views.setTextViewText(R.id.widget_lessons, content)
            }

            val open = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(
                context, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            manager.updateAppWidget(id, views)
        }
    }
}
