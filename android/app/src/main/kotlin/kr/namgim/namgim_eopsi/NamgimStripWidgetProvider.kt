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

class NamgimStripWidgetProvider : HomeWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        widgetData: SharedPreferences,
    ) {
        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.namgim_widget_strip)
            val openHome = HomeWidgetLaunchIntent.getActivity(
                context,
                MainActivity::class.java,
                Uri.parse("namgim://home"),
            )
            views.setOnClickPendingIntent(R.id.widget_root, openHome)
            views.setOnClickPendingIntent(R.id.widget_body, openHome)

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
            if (imminentCount == 0) "· 임박 없음" else "· $summary",
        )
        views.setTextColor(
            R.id.widget_summary,
            Color.parseColor(if (imminentCount > 0) "#D95F14" else "#5E6754"),
        )

        val item1Name = widgetData.getString("item1_name", "").orEmpty()
        if (item1Name.isEmpty()) {
            views.setViewVisibility(R.id.item_row_1, View.GONE)
            views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
            views.setTextViewText(
                R.id.widget_empty,
                detail.ifEmpty { "오늘은 바로 챙길 재료가 없어요" },
            )
            return
        }

        val tone = widgetData.getString("item1_tone", "")
        views.setViewVisibility(R.id.widget_empty, View.GONE)
        views.setViewVisibility(R.id.item_row_1, View.VISIBLE)
        views.setTextViewText(R.id.item1_name, item1Name)
        views.setTextViewText(R.id.item1_badge, widgetData.getString("item1_badge", ""))
        views.setInt(R.id.item1_badge, "setBackgroundResource", NamgimWidgetStyle.badgeBackground(tone))
        views.setTextColor(R.id.item1_badge, NamgimWidgetStyle.badgeColor(tone))

        if (imminentCount > 1) {
            views.setViewVisibility(R.id.widget_more, View.VISIBLE)
            views.setTextViewText(R.id.widget_more, "외 ${imminentCount - 1}개")
        } else {
            views.setViewVisibility(R.id.widget_more, View.GONE)
        }
    }
}
