package com.example.grouptasktodo

import android.app.Application

class App : Application() {
    lateinit var repo: TaskRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val dao = AppDatabase.get(this).taskDao()

        // 端侧模型下载完成后，把这里换成 OnDeviceAiAnalyzer() 即可启用 AI 增强。
        // 不下载模型时传 null，App 完全依赖规则引擎，零配置可用。
        val analyzer: AiAnalyzer? = null

        repo = TaskRepository(dao, ReminderScheduler(this), analyzer)
    }

    companion object {
        fun repo(context: Application): TaskRepository = (context.applicationContext as App).repo
    }
}
