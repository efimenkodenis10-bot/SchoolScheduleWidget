package com.zeus.schoolwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("schedule", Context.MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 20)
            setBackgroundColor(0xFF151923.toInt())
        }

        root.addView(TextView(this).apply {
            text = "Школьное расписание"
            textSize = 23f
            setTextColor(0xFFFFFFFF.toInt())
        })
        root.addView(TextView(this).apply {
            text = "9 класс • без звонков\nОдин урок на строку: номер|предмет|кабинет\nПример: 1|Труд|2-06\nЕсли кабинет неизвестен, оставь поле пустым."
            textSize = 14f
            setTextColor(0xFFB8C2D9.toInt())
            setPadding(0, 12, 0, 14)
        })

        val editor = EditText(this).apply {
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF8D98AE.toInt())
            hint = "1|Труд|2-06"
            textSize = 15f
            minLines = 7
            setPadding(14, 14, 14, 14)
            setBackgroundColor(0xFF252C3B.toInt())
            setText(prefs.getString("lines", DEFAULT_SCHEDULE) ?: DEFAULT_SCHEDULE)
        }
        root.addView(editor, LinearLayout.LayoutParams(-1, 0, 1f))

        root.addView(Button(this).apply {
            text = "Сохранить и обновить виджет"
            setOnClickListener {
                prefs.edit().putString("lines", editor.text.toString()).apply()
                val manager = AppWidgetManager.getInstance(this@MainActivity)
                val ids = manager.getAppWidgetIds(
                    ComponentName(this@MainActivity, ScheduleWidgetProvider::class.java)
                )
                val intent = android.content.Intent(this@MainActivity, ScheduleWidgetProvider::class.java)
                    .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                sendBroadcast(intent)
                text = "Сохранено!"
            }
        })
        setContentView(root)
    }

    companion object {
        const val DEFAULT_SCHEDULE =
            "1|Труд|2-06\n" +
            "2|Биология|3-08\n" +
            "3|Алгебра|3-02\n" +
            "4|Физика|2-09\n" +
            "5|История|3-05\n" +
            "6|Окно|\n" +
            "7|Физкультура|"
    }
}
