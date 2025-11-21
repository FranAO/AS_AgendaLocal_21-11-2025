package com.example.as_agendalocal.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    private Context context;

    private static final String PREF_NAME = "ASAgendaLocalPref";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_ROLE_ID = "roleId";

    public SessionManager(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void guardarSesion(int userId, int roleId) {
        editor.putInt(KEY_USER_ID, userId);
        editor.putInt(KEY_ROLE_ID, roleId);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, 0);
    }

    public int getRoleId() {
        return prefs.getInt(KEY_ROLE_ID, 0);
    }

    public boolean estaLogueado() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void cerrarSesion() {
        editor.clear();
        editor.apply();
    }
}