package com.example.todolist.data;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 登录会话的本地存储。只保存用户 id 与用户名，不保存密码。
 */
public class SessionManager {

    private static final String PREFS_NAME = "todo_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";

    private static volatile SessionManager instance;

    private final SharedPreferences preferences;

    private SessionManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static SessionManager getInstance(Context context) {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager(context);
                }
            }
        }
        return instance;
    }

    public boolean isLoggedIn() {
        return getUserId() > 0;
    }

    public long getUserId() {
        return preferences.getLong(KEY_USER_ID, -1L);
    }

    public String getUsername() {
        return preferences.getString(KEY_USERNAME, "");
    }

    /**
     * 同步写入，保证跳转主界面前会话已经落盘。
     */
    public void saveSession(long userId, String username) {
        preferences.edit()
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .commit();
    }

    public void clearSession() {
        preferences.edit().clear().commit();
    }
}
