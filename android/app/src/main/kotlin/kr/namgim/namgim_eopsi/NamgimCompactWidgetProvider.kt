package kr.namgim.namgim_eopsi

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import es.antonborri.home_widget.HomeWidgetLaunchIntent
import es.antonborri.home_widget.HomeWidgetProvider

class NamgimCompactWidgetProvider : HomeWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        widgetData: SharedPreferences,
    ) {
        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.namgim_widget_compact)
            val openHome = HomeWidgetLaunchIntent.getActivity(
                context,
                MainActivity::class.java,
                Uri.parse("namgim://home"),
            )
            views.setOnClickPendingIntent(R.id.widget_root, openHome)
            views.setOnClickPendingIntent(R.id.widget_header, openHome)
            views.setOnClickPendingIntent(R.id.widget_title, openHome)
            views.setOnClickPendingIntent(R.id.widget_card, openHome)

            val openAdd = HomeWidgetLaunchIntent.getActivity(
                context,
                MainActivity::class.java,
                Uri.parse("namgim://add"),
            )
            views.setOnClickPendingIntent(R.id.widget_add, openAdd)
            views.setContentDescription(R.id.widget_add, "재료 추가")

            if (!widgetData.getString("summary", null).isNullOrEmpty()) {
                bindContent(views, widgetData)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun bindContent(views: RemoteViews, widgetData: SharedPreferences) {
        val imminentCount = widgetData.getString("imminent_count", "0")?.toIntOrNull() ?: 0
        val summary = widgetData.getString("summary", "").orEmpty()
        val detail = widgetData.getString("detail", "").orEmpty()

        views.setTextViewText(
            R.id.widget_summary,
            if (imminentCount == 0) "임박 없음" else summary,
        )
        if (imminentCount > 0) {
            views.setInt(R.id.widget_summary, "setBackgroundResource", R.drawable.widget_badge_today)
            views.setTextColor(R.id.widget_summary, Color.parseColor("#D95F14"))
        } else {
            views.setInt(R.id.widget_summary, "setBackgroundResource", R.drawable.widget_badge)
            views.setTextColor(R.id.widget_summary, Color.parseColor("#345017"))
        }

        val has1 = bindItem(views, widgetData, 1, R.id.item_row_1, R.id.item1_name, R.id.item1_badge)
        val has2 = bindItem(views, widgetData, 2, R.id.item_row_2, R.id.item2_name, R.id.item2_badge)
        views.setViewVisibility(R.id.item_divider_1, if (has1 && has2) View.VISIBLE else View.GONE)

        if (has1) {
            views.setViewVisibility(R.id.widget_empty, View.GONE)
        } else {
            views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
            views.setTextViewText(
                R.id.widget_empty,
                detail.ifEmpty { "오늘은 챙길 재료가 없어요" },
            )
        }
    }

    private fun bindItem(
        views: RemoteViews,
        widgetData: SharedPreferences,
        slot: Int,
        rowId: Int,
        nameId: Int,
        badgeId: Int,
    ): Boolean {
        val name = widgetData.getString("item${slot}_name", "").orEmpty()
        if (name.isEmpty()) {
            views.setViewVisibility(rowId, View.GONE)
            return false
        }
        val tone = widgetData.getString("item${slot}_tone", "")
        views.setViewVisibility(rowId, View.VISIBLE)
        views.setTextViewText(nameId, name)
        views.setTextViewText(badgeId, widgetData.getString("item${slot}_badge", ""))
        views.setInt(badgeId, "setBackgroundResource", NamgimWidgetStyle.badgeBackground(tone))
        views.setTextColor(badgeId, NamgimWidgetStyle.badgeColor(tone))
        return true
    }
}
