package com.example.grouptasktodo

import java.util.Calendar

/**
 * 默认解析器：纯规则、零配置、离线。
 * 只处理命中关键词的通知；时间解析覆盖「今晚 / 明天 / 后天 / 周X / HH:mm / H点」。
 */
object RuleParser {
    private val KEYWORDS = listOf("作业", "答题", "截止", "打卡", "提交", "考试", "报名", "模考", "交卷", "习题", "任务")

    fun parse(raw: String): ParsedTask? {
        val text = raw.trim()
        if (text.length < 4) return null
        if (KEYWORDS.none { text.contains(it) }) return null

        val time = extractDeadline(text)
        return ParsedTask(
            title = text.take(60),
            deadline = time?.first,
            deadlineText = time?.second,
            confidence = if (time != null) 0.85f else 0.45f
        )
    }

    private fun extractDeadline(text: String): Pair<Long, String>? {
        val now = Calendar.getInstance()
        val dayPart = Regex("(今晚|今天|明天|后天|周[一二三四五六日天]|星期[一二三四五六日天])")
        val timePart = Regex("(\\d{1,2})\\s*[:：点]\\s*(\\d{1,2})?")
        val day = dayPart.find(text)?.value
        val match = timePart.find(text) ?: return null

        val hour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: 0
        if (hour !in 0..23 || minute !in 0..59) return null

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        when {
            day == null || day == "今晚" || day == "今天" -> {
                if (cal.timeInMillis <= now.timeInMillis) cal.add(Calendar.DAY_OF_MONTH, 1)
            }
            day == "明天" -> cal.add(Calendar.DAY_OF_MONTH, 1)
            day == "后天" -> cal.add(Calendar.DAY_OF_MONTH, 2)
            else -> {
                val target = when (day.last()) {
                    '一' -> Calendar.MONDAY
                    '二' -> Calendar.TUESDAY
                    '三' -> Calendar.WEDNESDAY
                    '四' -> Calendar.THURSDAY
                    '五' -> Calendar.FRIDAY
                    '六' -> Calendar.SATURDAY
                    else -> Calendar.SUNDAY
                }
                var delta = (target - cal.get(Calendar.DAY_OF_WEEK) + 7) % 7
                if (delta == 0 && cal.timeInMillis <= now.timeInMillis) delta = 7
                cal.add(Calendar.DAY_OF_MONTH, delta)
            }
        }

        val label = buildString {
            if (day != null) append(day)
            append("%02d:%02d".format(hour, minute))
        }
        return cal.timeInMillis to label
    }
}
