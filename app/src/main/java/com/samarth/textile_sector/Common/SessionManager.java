package com.samarth.textile_sector.Common;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;

import java.util.HashMap;


public class SessionManager {
    // Shared Preferences reference
    SharedPreferences pref;

    // Editor reference for Shared preferences
    Editor editor;

    // Context
    Context _context;

    // Shared pref mode
    int PRIVATE_MODE = 0;

    // Sharedpref file name
    private static final String PREFER_NAME = "AndroidExamplePref";
    // All Shared Preferences Keys
    private static final String IS_LOGIN = "IsLoggedIn";

    // All Shared Preferences Keys
    private static final String IS_USER_LOGIN = "IsUserLoggedIn";

    public static final String KEY_ORG_ID = "User_id";
    public static final String KEY_USERTYPE = "User_type";
    public static final String KEY_USER_ID = "User_id_data";
    public static final String KEY_CENTER_ID = "Center_id";
    public static final String KEY_CEN_ID = "idd";
    public static final String KEY_CLICK_ROOM = "click";


    // Constructor
    @SuppressLint("CommitPrefEdits")
    public SessionManager(Context context) {
        this._context = context;
        pref = _context.getSharedPreferences(PREFER_NAME, PRIVATE_MODE);
        editor = pref.edit();
    }


    public void CreateClick(Boolean click) {
        editor.putBoolean(KEY_CLICK_ROOM, click);

        editor.commit();
    }

    public HashMap<String, Boolean> getClick() {
        HashMap<String, Boolean> user = new HashMap<String, Boolean>();
        user.put(KEY_CLICK_ROOM, pref.getBoolean(KEY_CLICK_ROOM, false));

        return user;
    }


    public void setUserOrgCenterId(String id, String uservalue,String usertype) {
        // Storing login value as TRUE
        editor.putBoolean(IS_USER_LOGIN, true);

        // Storing name in pref
        editor.putString(KEY_ORG_ID, id);
        editor.putString(KEY_USER_ID, uservalue);
        editor.putString(KEY_USERTYPE, usertype);

        // commit changes
        editor.commit();
    }

    public HashMap<String, String> GetId() {
        HashMap<String, String> user = new HashMap<String, String>();
        user.put(KEY_CEN_ID, pref.getString(KEY_CEN_ID, null));

        return user;
    }

    public void SetId(String id) {

        editor.putString(KEY_CEN_ID, id);
        // commit changes
        editor.commit();
    }

    public void setCenterID(String id) {
        // Storing login value as TRUE
        editor.putBoolean(IS_USER_LOGIN, true);
        // Storing name in pref
        editor.putString(KEY_CENTER_ID, id);
        // commit changes
        editor.commit();
    }

    public HashMap<String, String> getUserOrgCenterId() {
        //Use hashmap to store user credentials
        HashMap<String, String> user1 = new HashMap<String, String>();
        // user name
        user1.put(KEY_ORG_ID, pref.getString(KEY_ORG_ID, null));
        user1.put(KEY_USER_ID, pref.getString(KEY_USER_ID, null));
        user1.put(KEY_USERTYPE, pref.getString(KEY_USERTYPE, null));

        // return user
        return user1;
    }

    public HashMap<String, String> getCenterID() {
        //Use hashmap to store user credentials
        HashMap<String, String> user1 = new HashMap<String, String>();
        // user name
        user1.put(KEY_CENTER_ID, pref.getString(KEY_CENTER_ID, null));

        // return user
        return user1;
    }

}
