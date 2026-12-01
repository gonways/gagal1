package com.catatan.keuangan;

import android.app.Notification;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.regex.Pattern;

/** Membaca notifikasi bank / e-wallet dan menaruhnya di antrian. */
public class NotifService extends NotificationListenerService {
    private static final Pattern APP = Pattern.compile(
        "bca|dana|gopay|gojek|ovo|shopee|mwallet|linkaja|livin|bmri|brimo|\\.bri|bni|jago|seabank|mandiri|permata|cimb|octo|jenius|btpn|neobank|danamon|ocbc|maybank|sinarmas",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern MONEY = Pattern.compile("(rp\\.?|idr)\\s*\\d", Pattern.CASE_INSENSITIVE);

    private static String s(CharSequence c) {
        return c == null ? "" : c.toString();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        try {
            if (sbn == null) return;
            String pkg = sbn.getPackageName();
            if (pkg == null || pkg.equals(getPackageName())) return;
            Notification n = sbn.getNotification();
            if (n == null) return;
            if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;

            String label = pkg;
            try {
                PackageManager pm = getPackageManager();
                label = String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)));
            } catch (Exception e) {
                label = pkg;
            }
            if (!APP.matcher(pkg + " " + label).find()) return;

            Bundle ex = n.extras;
            if (ex == null) return;
            String title = s(ex.getCharSequence(Notification.EXTRA_TITLE));
            String text = s(ex.getCharSequence(Notification.EXTRA_BIG_TEXT));
            if (text.isEmpty()) text = s(ex.getCharSequence(Notification.EXTRA_TEXT));

            String all = (label + ": " + title + " " + text).replaceAll("\\s+", " ").trim();
            if (!MONEY.matcher(all).find()) return;

            Store.add(this, all);
            MainActivity.poke();
        } catch (Exception e) {
            // abaikan: jangan sampai service berhenti
        }
    }
}
