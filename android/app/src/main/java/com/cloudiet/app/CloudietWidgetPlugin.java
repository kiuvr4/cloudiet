package com.cloudiet.app;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.lang.ref.WeakReference;

/** Jembatan aplikasi -> widget layar utama. */
@CapacitorPlugin(name = "CloudietWidget")
public class CloudietWidgetPlugin extends Plugin {
    private static WeakReference<CloudietWidgetPlugin> self = new WeakReference<>(null);

    @Override
    public void load() {
        self = new WeakReference<>(this);
    }

    static void notifyWater() {
        CloudietWidgetPlugin p = self.get();
        if (p != null) p.notifyListeners("water", new JSObject());
    }

    @PluginMethod
    public void update(PluginCall call) {
        String json = call.getString("json", "{}");
        WidgetStore.saveData(getContext(), json);
        WidgetStore.refreshAll(getContext());
        call.resolve();
    }

    @PluginMethod
    public void consumeWater(PluginCall call) {
        JSObject r = new JSObject();
        r.put("json", WidgetStore.consumeWater(getContext()));
        call.resolve(r);
    }
}
