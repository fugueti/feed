/*
 * Fugueti Feed: bridge between Fugueti and the Google app's feed (Google Discover).
 * Copyright (C) 2026 Fugueti Launcher contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.fugueti.feed;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Binder;

/**
 * Read-only status for Fugueti's settings: {@code content://app.fugueti.feed.status} returns one
 * row with a {@code state} column ({@link FeedStatus#OK}, {@link FeedStatus#BLOCKED} or
 * {@link FeedStatus#UNKNOWN}). Only allowed Fugueti builds may read it.
 */
public class StatusProvider extends ContentProvider {
    static final String COLUMN_STATE = "state";

    private CallerCheck mCallers;

    @Override
    public boolean onCreate() {
        mCallers = new CallerCheck(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs,
            String sortOrder) {
        if (!mCallers.isAllowedUid(Binder.getCallingUid())) {
            throw new SecurityException("Caller is not an allowed Fugueti build");
        }
        String state;
        long token = Binder.clearCallingIdentity();
        try {
            state = FeedStatus.read(getContext());
        } finally {
            Binder.restoreCallingIdentity(token);
        }
        MatrixCursor cursor = new MatrixCursor(new String[] {COLUMN_STATE}, 1);
        cursor.addRow(new Object[] {state});
        return cursor;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }
}
