/*
 * Fugueti Feed: bridge between Fugueti and the Google app's feed (Google Discover).
 * Copyright (C) 2026 Fugueti Launcher contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.fugueti.feed;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

/**
 * Remembers whether the Google app last accepted or refused the feed connection, so Fugueti can
 * tell the user (this app has no screen of its own; see {@link StatusProvider}).
 *
 * <p>A refusal is stored together with the Google app's version code: once the Google app is
 * updated (or downgraded), the old answer no longer says anything and reads as {@link #UNKNOWN}
 * until the next connection attempt.
 */
final class FeedStatus {
    static final String OK = "ok";
    static final String BLOCKED = "blocked";
    static final String UNKNOWN = "unknown";

    private static final String PREFS = "status";
    private static final String KEY_STATE = "state";
    private static final String KEY_GOOGLE_VERSION = "google_version";

    private FeedStatus() {
    }

    static void recordConnected(Context context) {
        record(context, OK);
    }

    static void recordBlocked(Context context) {
        record(context, BLOCKED);
    }

    static String read(Context context) {
        SharedPreferences prefs = prefs(context);
        String state = prefs.getString(KEY_STATE, UNKNOWN);
        long version = prefs.getLong(KEY_GOOGLE_VERSION, -1);
        if (version == -1 || version != googleVersion(context)) return UNKNOWN;
        return state;
    }

    private static void record(Context context, String state) {
        long version = googleVersion(context);
        SharedPreferences prefs = prefs(context);
        if (state.equals(prefs.getString(KEY_STATE, null))
                && version == prefs.getLong(KEY_GOOGLE_VERSION, -1)) {
            return;
        }
        prefs.edit().putString(KEY_STATE, state).putLong(KEY_GOOGLE_VERSION, version).apply();
    }

    private static SharedPreferences prefs(Context context) {
        // Device-protected storage: the launcher may ask before the first unlock.
        return context.createDeviceProtectedStorageContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static long googleVersion(Context context) {
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(FeedBridgeService.GOOGLE_PACKAGE, 0);
            return Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            return -1;
        }
    }
}
