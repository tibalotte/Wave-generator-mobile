package com.tibalotte.wavegen;

import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

/**
 * Mode « Ne pas déranger » pendant la lecture.
 *
 * Android 9+ : mode Priorité où SEULS les médias passent (donc le son de l'app) ;
 * appels, messages, notifications, rappels, alarmes et sons système sont coupés,
 * et les notifications ne s'affichent pas en surimpression.
 * Android 7-8 : mode « Alarmes uniquement » (les médias passent ; les alarmes
 * aussi, ce mode ne permet pas de les couper).
 *
 * Le réglage d'origine (filtre et règles de priorité) est enregistré avant
 * changement et rétabli à l'arrêt, à la fermeture de l'app, ou au lancement
 * suivant si l'app a été tuée entre-temps.
 */
final class Dnd {
    private final NotificationManager nm;
    private final SharedPreferences sp;

    Dnd(Context c) {
        nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        sp = c.getSharedPreferences("dnd", Context.MODE_PRIVATE);
    }

    boolean granted() { return nm != null && nm.isNotificationPolicyAccessGranted(); }

    /** true si l'app a activé le mode et ne l'a pas encore rétabli. */
    boolean active() { return sp.getBoolean("active", false); }

    synchronized boolean enable() {
        if (!granted()) return false;
        if (!active()) {
            SharedPreferences.Editor e = sp.edit();
            e.putInt("filter", nm.getCurrentInterruptionFilter());
            if (Build.VERSION.SDK_INT >= 28) {
                NotificationManager.Policy p = nm.getNotificationPolicy();
                e.putBoolean("hasPolicy", true)
                 .putInt("cats", p.priorityCategories)
                 .putInt("calls", p.priorityCallSenders)
                 .putInt("msgs", p.priorityMessageSenders)
                 .putInt("visual", p.suppressedVisualEffects);
                if (Build.VERSION.SDK_INT >= 30) e.putInt("convs", p.priorityConversationSenders);
            }
            e.putBoolean("active", true).commit();
        }
        if (Build.VERSION.SDK_INT >= 28) {
            int visual = NotificationManager.Policy.SUPPRESSED_EFFECT_PEEK
                    | NotificationManager.Policy.SUPPRESSED_EFFECT_FULL_SCREEN_INTENT
                    | NotificationManager.Policy.SUPPRESSED_EFFECT_LIGHTS;
            nm.setNotificationPolicy(new NotificationManager.Policy(
                    NotificationManager.Policy.PRIORITY_CATEGORY_MEDIA, 0, 0, visual));
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY);
        } else {
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALARMS);
        }
        return true;
    }

    synchronized void restore() {
        if (!active()) return;
        if (granted()) {
            try {
                if (Build.VERSION.SDK_INT >= 30 && sp.getBoolean("hasPolicy", false)) {
                    nm.setNotificationPolicy(new NotificationManager.Policy(
                            sp.getInt("cats", 0), sp.getInt("calls", 0), sp.getInt("msgs", 0),
                            sp.getInt("visual", 0), sp.getInt("convs", NotificationManager.Policy.CONVERSATION_SENDERS_NONE)));
                } else if (Build.VERSION.SDK_INT >= 28 && sp.getBoolean("hasPolicy", false)) {
                    nm.setNotificationPolicy(new NotificationManager.Policy(
                            sp.getInt("cats", 0), sp.getInt("calls", 0),
                            sp.getInt("msgs", 0), sp.getInt("visual", 0)));
                }
                int f = sp.getInt("filter", NotificationManager.INTERRUPTION_FILTER_ALL);
                if (f == NotificationManager.INTERRUPTION_FILTER_UNKNOWN) f = NotificationManager.INTERRUPTION_FILTER_ALL;
                nm.setInterruptionFilter(f);
            } catch (RuntimeException ignored) { }
        }
        sp.edit().putBoolean("active", false).commit();
    }

    /** Pour la page : "granted", "denied" ou "active". */
    String status() { return active() ? "active" : granted() ? "granted" : "denied"; }
}
