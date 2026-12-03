package kr.namgim.namgim_eopsi

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import es.antonborri.home_widget.HomeWidgetBackgroundReceiver
import es.antonborri.home_widget.HomeWidgetLaunchIntent
import es.antonborri.home_widget.HomeWidgetProvider

class NamgimWidgetProvider : HomeWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        widgetData: SharedPreferences,
    ) {
        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.namgim_widget)
            bindLaunch(context, views)
            if (!widgetData.getString("summary", null).isNullOrEmpty()) {
                bindContent(context, views, widgetData)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun bindLaunch(context: Context, views: RemoteViews) {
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
    }

    private fun bindContent(
        context: Context,
        views: RemoteViews,
        widgetData: SharedPreferences,
    ) {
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

        val has1 = bindImminent(views, widgetData, 1, R.id.item_row_1, R.id.item1_name, R.id.item1_badge)
        val has2 = bindImminent(views, widgetData, 2, R.id.item_row_2, R.id.item2_name, R.id.item2_badge)
        val has3 = bindImminent(views, widgetData, 3, R.id.item_row_3, R.id.item3_name, R.id.item3_badge)
        views.setViewVisibility(R.id.item_divider_1, if (has1 && has2) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.item_divider_2, if (has2 && has3) View.VISIBLE else View.GONE)

        if (has1) {
            views.setViewVisibility(R.id.widget_empty, View.GONE)
        } else {
            views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
            views.setTextViewText(
                R.id.widget_empty,
                detail.ifEmpty { "오늘은 바로 챙길 재료가 없어요" },
            )
        }

        val favoriteCount = widgetData.getString("favorite_count", "0")?.toIntOrNull() ?: 0
        views.setTextViewText(
            R.id.widget_favorites_label,
            if (favoriteCount == 0) {
                widgetData.getString("favorites_label", "즐겨찾기가 없어요")
            } else {
                "빠른 담기"
            },
        )
        val hint = widgetData.getString("favorites_hint", "").orEmpty()
        if (favoriteCount == 0) {
            views.setViewVisibility(R.id.widget_favorites_row, View.GONE)
            views.setViewVisibility(R.id.widget_favorites_hint, View.VISIBLE)
            views.setTextViewText(
                R.id.widget_favorites_hint,
                hint.ifEmpty { "앱에서 즐겨찾기를 담아 두면 바로 추가해요" },
            )
        } else {
            views.setViewVisibility(R.id.widget_favorites_row, View.VISIBLE)
            views.setViewVisibility(R.id.widget_favorites_hint, View.GONE)
        }

        val fav1 = bindFavorite(context, views, widgetData, 1, R.id.fav1)
        val fav2 = bindFavorite(context, views, widgetData, 2, R.id.fav2)
        val fav3 = bindFavorite(context, views, widgetData, 3, R.id.fav3)
        val fav4 = bindFavorite(context, views, widgetData, 4, R.id.fav4)
        views.setViewVisibility(R.id.fav_gap_1, if (fav1 && fav2) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.fav_gap_2, if (fav2 && fav3) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.fav_gap_3, if (fav3 && fav4) View.VISIBLE else View.GONE)
    }

    private fun bindImminent(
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

    private fun bindFavorite(
        context: Context,
        views: RemoteViews,
        widgetData: SharedPreferences,
        slot: Int,
        viewId: Int,
    ): Boolean {
        val name = widgetData.getString("fav${slot}_name", "").orEmpty()
        val id = widgetData.getString("fav${slot}_id", "").orEmpty()
        if (name.isEmpty() || id.isEmpty()) {
            views.setViewVisibility(viewId, View.GONE)
            return false
        }
        views.setViewVisibility(viewId, View.VISIBLE)
        views.setTextViewText(viewId, "+ $name")
        views.setContentDescription(viewId, "$name 담기")
        views.setOnClickPendingIntent(
            viewId,
            favoriteIntent(context, id, requestCode = 4100 + slot),
        )
        return true
    }

    private fun favoriteIntent(context: Context, id: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, HomeWidgetBackgroundReceiver::class.java).apply {
            action = "es.antonborri.home_widget.action.BACKGROUND"
            data = Uri.parse("namgim://favorite?id=$id")
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, requestCode, intent, flags)
    }
}

internal object NamgimWidgetStyle {
    fun badgeBackground(tone: String?): Int {
        return when (tone) {
            "overdue" -> R.drawable.widget_badge_overdue
            "today" -> R.drawable.widget_badge_today
            "soon" -> R.drawable.widget_badge_soon
            else -> R.drawable.widget_badge
        }
    }

    fun badgeColor(tone: String?): Int {
        return when (tone) {
            "overdue" -> Color.parseColor("#B42318")
            "today" -> Color.parseColor("#D95F14")
            "soon" -> Color.parseColor("#A8640B")
            else -> Color.parseColor("#345017")
        }
    }
}
