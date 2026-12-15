package com.cloudiet.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.RemoteViews;

/** Dasar ketiga widget Cloudiet. */
public abstract class WidgetBase extends AppWidgetProvider {
    static final String ADD_WATER = "com.cloudiet.app.ADD_WATER";

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) render(c, m, id, getClass());
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle o) {
        render(c, m, id, getClass());
    }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (ADD_WATER.equals(i.getAction())) {
            WidgetStore.addWater(c);
            WidgetStore.refreshAll(c);
            CloudietWidgetPlugin.notifyWater();
        }
    }

    static PendingIntent openApp(Context c, int req, String url) {
        Intent i = new Intent(c, MainActivity.class);
        if (url != null) {
            i.setAction(Intent.ACTION_VIEW);
            i.setData(Uri.parse(url));
        }
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(c, req, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void render(Context c, AppWidgetManager m, int id, Class<?> kind) {
        Bundle o = m.getAppWidgetOptions(id);
        boolean land = c.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        int wDp = land ? o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH) : o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
        int hDp = land ? o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) : o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
        boolean full = kind == WidgetFull.class;
        if (wDp <= 0) wDp = full ? 300 : 140;
        if (hDp <= 0) hDp = full ? 140 : 140;
        float dens = c.getResources().getDisplayMetrics().density;
        float scale = Math.min(dens, 900f / Math.max(wDp, hDp));
        int w = Math.round(wDp * scale), h = Math.round(hDp * scale);

        Bitmap bmp;
        RemoteViews rv;
        if (full) {
            rv = new RemoteViews(c.getPackageName(), R.layout.widget_full);
            bmp = WidgetRenderer.full(c, w, h);
            rv.setOnClickPendingIntent(R.id.w_img, openApp(c, 10, null));
            rv.setOnClickPendingIntent(R.id.w_meal, openApp(c, 11, "cloudiet://makan"));
            Intent wi = new Intent(c, WidgetFull.class).setAction(ADD_WATER);
            wi.setComponent(new ComponentName(c, WidgetFull.class));
            rv.setOnClickPendingIntent(R.id.w_water, PendingIntent.getBroadcast(c, 12, wi, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        } else {
            rv = new RemoteViews(c.getPackageName(), R.layout.widget_small);
            bmp = kind == WidgetRing.class ? WidgetRenderer.ring(c, w, h) : WidgetRenderer.type(c, w, h);
            rv.setOnClickPendingIntent(R.id.w_img, openApp(c, 20, null));
        }
        rv.setImageViewBitmap(R.id.w_img, bmp);
        m.updateAppWidget(id, rv);
    }
}
