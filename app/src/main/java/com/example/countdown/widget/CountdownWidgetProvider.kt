package com.example.countdown.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.widget.RemoteViews
import com.example.countdown.MainActivity
import com.example.countdown.R
import com.example.countdown.data.CountdownItem
import com.example.countdown.data.CountdownStorage
import com.example.countdown.data.calculateDaysLeft

class CountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val items = CountdownStorage.read(context)
        val isNight = isNightMode(context)

        for (appWidgetId in appWidgetIds) {
            val info = appWidgetManager.getAppWidgetInfo(appWidgetId)
            val size = getWidgetSize(info)
            val nearest = findNearest(items)
            val second = findSecondNearest(items, nearest)

            val views = when (size) {
                WidgetSize.ONE_BY_ONE -> RemoteViews(context.packageName, R.layout.widget_countdown_1x1)
                WidgetSize.ONE_BY_TWO -> RemoteViews(context.packageName, R.layout.widget_countdown_1x2)
                WidgetSize.TWO_BY_ONE -> RemoteViews(context.packageName, R.layout.widget_countdown_2x1)
                WidgetSize.TWO_BY_TWO -> RemoteViews(context.packageName, R.layout.widget_countdown_2x2)
            }

            updateWidget(context, views, nearest, second, isNight)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, CountdownWidgetProvider::class.java)
            val ids = appWidgetManager.getAppWidgetIds(componentName)
            if (ids.isNotEmpty()) {
                onUpdate(context, appWidgetManager, ids)
            }
        }
    }

    private fun isNightMode(context: Context): Boolean {
        val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return uiMode == Configuration.UI_MODE_NIGHT_YES
    }

    private fun updateWidget(
        context: Context,
        views: RemoteViews,
        nearest: CountdownItem?,
        second: CountdownItem?,
        isNight: Boolean
    ) {
        val days = nearest?.let { calculateDaysLeft(it.targetDate) }
        val days2 = second?.let { calculateDaysLeft(it.targetDate) }

        // 根据深浅色模式设置背景和文字颜色
        val bgColor = if (isNight) 0xFF1E1E1E.toInt() else 0xFFFFFFFF.toInt()
        val textColor = if (isNight) 0xFFFFFFFF.toInt() else 0xFF1D1B19.toInt()
        val subtitleColor = if (isNight) 0xFFB0B0B0.toInt() else 0xFF7A7570.toInt()
        val accentColor = 0xFFFFB74D.toInt()

        views.setInt(R.id.widget_container, "setBackgroundColor", bgColor)

        // 设置主倒数日数据
        if (nearest != null) {
            views.setTextViewText(R.id.widget_title, nearest.title)
            views.setTextViewText(R.id.widget_days, days?.toString() ?: "0")
            views.setTextViewText(
                R.id.widget_subtitle,
                if (days != null && days >= 0) "还有 $days 天" else if (days != null) "已过去 ${-days} 天" else ""
            )
            views.setTextColor(R.id.widget_title, textColor)
            views.setTextColor(R.id.widget_days, accentColor)
            views.setTextColor(R.id.widget_subtitle, subtitleColor)
        } else {
            views.setTextViewText(R.id.widget_title, "倒数日")
            views.setTextViewText(R.id.widget_days, "-")
            views.setTextViewText(R.id.widget_subtitle, "暂无数据")
            views.setTextColor(R.id.widget_title, subtitleColor)
            views.setTextColor(R.id.widget_days, subtitleColor)
            views.setTextColor(R.id.widget_subtitle, subtitleColor)
        }

        // 2x2 布局显示第二个倒数日
        if (second != null && days2 != null) {
            views.setTextViewText(R.id.widget_title2, second.title)
            views.setTextViewText(R.id.widget_days2, days2.toString())
            views.setTextColor(R.id.widget_title2, textColor)
            views.setTextColor(R.id.widget_days2, accentColor)
            views.setViewVisibility(R.id.widget_title2, android.view.View.VISIBLE)
            views.setViewVisibility(R.id.widget_days2, android.view.View.VISIBLE)
        } else {
            views.setTextViewText(R.id.widget_title2, "")
            views.setTextViewText(R.id.widget_days2, "-")
            views.setViewVisibility(R.id.widget_title2, android.view.View.GONE)
            views.setViewVisibility(R.id.widget_days2, android.view.View.GONE)
        }

        // 点击跳转
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)
    }

    private fun getWidgetSize(info: AppWidgetProviderInfo?): WidgetSize {
        if (info == null) return WidgetSize.TWO_BY_TWO

        val minW = info.minWidth
        val minH = info.minHeight

        return when {
            minW >= 250 && minH >= 250 -> WidgetSize.TWO_BY_TWO
            minW >= 250 -> WidgetSize.TWO_BY_ONE
            minH >= 180 -> WidgetSize.ONE_BY_TWO
            else -> WidgetSize.ONE_BY_ONE
        }
    }

    private fun findNearest(items: List<CountdownItem>): CountdownItem? {
        if (items.isEmpty()) return null
        return items.minByOrNull { kotlin.math.abs(calculateDaysLeft(it.targetDate)) }
    }

    private fun findSecondNearest(items: List<CountdownItem>, first: CountdownItem?): CountdownItem? {
        if (items.size <= 1) return null
        if (first == null) return items.minByOrNull { kotlin.math.abs(calculateDaysLeft(it.targetDate)) }
        return items.filter { it.id != first.id }
            .minByOrNull { kotlin.math.abs(calculateDaysLeft(it.targetDate)) }
    }

    companion object {
        fun triggerUpdate(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, CountdownWidgetProvider::class.java))
            if (ids != null && ids.isNotEmpty()) {
                val intent = Intent(context, CountdownWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}

enum class WidgetSize {
    ONE_BY_ONE,   // 1×1 — 只显示最临近的一个
    ONE_BY_TWO,   // 1×2 — 竖版，标题+大数字+文字
    TWO_BY_ONE,   // 2×1 — 横版，左侧标题右侧大数字
    TWO_BY_TWO,   // 2×2 — 两个倒数日并排
}