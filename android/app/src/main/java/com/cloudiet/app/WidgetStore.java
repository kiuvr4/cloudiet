package com.cloudiet.app;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import org.json.JSONObject;

/** Data widget: ringkasan dari aplikasi + gelas air yang ditambah lewat widget. */
public class WidgetStore {
    static final String PREFS = "cloudiet_widget";

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    static JSONObject data(Context c) {
        try {
            return new JSONObject(prefs(c).getString("data", "{}"));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    static void saveData(Context c, String json) {
        prefs(c).edit().putString("data", json).apply();
    }

    static JSONObject pending(Context c) {
        try {
            return new JSONObject(prefs(c).getString("water", "{}"));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    static int pendingToday(Context c) {
        return pending(c).optInt(today(), 0);
    }

    /** Gelas air hari ini = yang tercatat di aplikasi + yang ditambah lewat widget. */
    static int waterToday(Context c) {
        JSONObject d = data(c);
        int base = today().equals(d.optString("d")) ? d.optInt("w", 0) : 0;
        return base + pendingToday(c);
    }

    static boolean addWater(Context c) {
        if (waterToday(c) >= 8) return false;
        try {
            JSONObject p = pending(c);
            String t = today();
            p.put(t, p.optInt(t, 0) + 1);
            // simpan hanya beberapa hari terakhir
            Iterator<String> it = p.keys();
            java.util.ArrayList<String> old = new java.util.ArrayList<>();
            while (it.hasNext()) {
                String k = it.next();
                if (k.compareTo(t) < 0 && p.length() > 7) old.add(k);
            }
            for (String k : old) p.remove(k);
            prefs(c).edit().putString("water", p.toString()).apply();
        } catch (Exception ignored) {}
        return true;
    }

    /** Diambil aplikasi saat dibuka, lalu dikosongkan. */
    static String consumeWater(Context c) {
        String s = prefs(c).getString("water", "{}");
        prefs(c).edit().putString("water", "{}").apply();
        return s;
    }

    static void refreshAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        Class<?>[] kinds = { WidgetRing.class, WidgetType.class, WidgetFull.class };
        for (Class<?> k : kinds) {
            int[] ids = m.getAppWidgetIds(new ComponentName(c, k));
            if (ids != null && ids.length > 0) {
                for (int id : ids) WidgetBase.render(c, m, id, k);
            }
        }
    }
}
