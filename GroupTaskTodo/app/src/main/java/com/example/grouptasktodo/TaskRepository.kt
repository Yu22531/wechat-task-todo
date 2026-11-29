package com.example.grouptasktodo

import java.security.MessageDigest

class TaskRepository(
    private val dao: TaskDao,
    private val reminderScheduler: ReminderScheduler? = null,
    private val ai: AiAnalyzer? = null
) {
    fun observe() = dao.observeOpenTasks()

    suspend fun allWithReminder() = dao.allWithReminder()

    suspend fun setStatus(id: String, status: Int) = dao.setStatus(id, status)

    suspend fun ingest(rawText: String, group: String, sender: String?, source: Int) {
        val parsed = RuleParser.parse(rawText) ?: ai?.analyze(rawText) ?: return
        if (parsed.confidence < 0.4f) return

        // 分钟桶 + 内容指纹：同一任务被多次通知只留一条
        val bucket = System.currentTimeMillis() / 60_000
        val id = sha256("$source|$group|${sender.orEmpty()}|${rawText.trim()}|$bucket")

        val task = TaskEntity(
            id = id,
            title = parsed.title,
            rawText = rawText,
            source = source,
            sourceGroup = group,
            sender = sender,
            deadline = parsed.deadline,
            deadlineText = parsed.deadlineText,
            remindAt = parsed.deadline?.minus(30 * 60 * 1000),
            confidence = parsed.confidence
        )
        dao.insert(task)
        reminderScheduler?.schedule(task)
    }

    private fun sha256(input: String): String =
        MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
