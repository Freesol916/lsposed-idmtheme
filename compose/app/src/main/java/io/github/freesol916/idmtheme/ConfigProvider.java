package io.github.freesol916.idmtheme;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

/**
 * 只读配置出口：exported=true、不声明 permission。
 * 目标进程通过 ContentResolver.call("content://com.dsh.idmtheme.config", "get", ...) 读取。
 * 写操作全部拒绝，避免目标应用反向改模块配置。
 */
public class ConfigProvider extends ContentProvider {

    public static final String PREF = "config";
    public static final String KEY_FOLLOW = "follow";
    public static final String KEY_COLOR = "color";

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        Bundle out = new Bundle();
        SharedPreferences sp = getContext().getSharedPreferences(PREF, android.content.Context.MODE_PRIVATE);
        out.putBoolean(KEY_FOLLOW, sp.getBoolean(KEY_FOLLOW, true));
        out.putInt(KEY_COLOR, sp.getInt(KEY_COLOR, 0));
        out.putInt("radius10", sp.getInt("radius10", 240));
        out.putInt("n10", sp.getInt("n10", 40));
        out.putBoolean("amoled", sp.getBoolean("amoled", false));
        return out;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("read-only");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("read-only");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("read-only");
    }
}
