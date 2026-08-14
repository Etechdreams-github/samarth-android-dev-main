package com.samarth.textile_sector.Common;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.telephony.TelephonyManager;

/**
 * Created by hstpl on 20/03/18.
 */

public class Session {

    private SharedPreferences prefs;

    public Session(Context cntx) {
        // TODO Auto-generated constructor stub
        try {
            prefs = cntx.getSharedPreferences("A_PREFS_FILE", 0);
        }
        catch (Exception e)
        {

            e.printStackTrace();
        }
    }

    public void setUserID(String usename) {
        prefs.edit().putString("USER_ID", usename).apply();
    }
    public void setIPID(String ipid) {
        prefs.edit().putString("IP_ID", ipid).apply();
    }
    public void setTCID(String ipid) {
        prefs.edit().putString("TC_ID", ipid).apply();
    }


    public void setCenterID(String centerId) {
        prefs.edit().putString("CENTER_ID", centerId).apply();
    }

    public void setOrgID(String userName) {
        prefs.edit().putString("ORG_ID", userName).apply();
    }

    public void setUserType(String userName) {
        prefs.edit().putString("USER_TYPE_ID", userName).apply();
    }

    public void setPVEName(String pveName) {
        prefs.edit().putString("PVE_NAME", pveName).apply();
    }

    public String getPVEName() {
        String pveName = prefs.getString("PVE_NAME", "");
        return pveName;
    } public String getUserID() {
        String userId = prefs.getString("USER_ID", "");
        return userId;
    }
     public String getIPID() {
        String usename = prefs.getString("IP_ID", "");
        return usename;
    }
     public String getTCID() {
        String usename = prefs.getString("TC_ID", "");
        return usename;
    }

    public String getORGID() {
        String usename = prefs.getString("ORG_ID", "");
        return usename;
    }

    public String getUserType() {
        String usename = prefs.getString("USER_TYPE_ID", "");
        return usename;
    }

    public String getCenterID() {
        String centerid = prefs.getString("CENTER_ID", "");
        return centerid;
    }

    @SuppressLint("MissingPermission")
    public String getDeviceId(final Context context) {
        String deviceId = null;
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        deviceId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);


        return deviceId;
    }

    public void setTrainerID(String usename) {
        prefs.edit().putString("TRAINER_ID", usename).apply();
    }


    public void saveTrainingCenterName(String usename) {
        prefs.edit().putString("TRAINING_CENTER", usename).apply();
    }


    public String getTrainerID() {
        String centerid = prefs.getString("TRAINER_ID", "");
        return centerid;
    }


    public String getTrainingCenterName() {
        String training_center_name = prefs.getString("TRAINING_CENTER", "");
        return training_center_name;
    }


    public void setIAName(String IAName) {
        prefs.edit().putString("IA_NAME", IAName).apply();
    }

    public String getIAName() {
        String centerid = prefs.getString("IA_NAME", "");
        return centerid;
    }

    public void setImagePath(String imagePath) {
        prefs.edit().putString("IMAGE_PATH", imagePath).apply();
    }

    public String getImagePath() {
        String centerid = prefs.getString("IMAGE_PATH", "");
        return centerid;
    }

    public void setImagePosition(int imagePath) {
        prefs.edit().putInt("IMAGE_POSITION", imagePath).apply();
    }

    public int getImagePosition() {
        int centerid = prefs.getInt("IMAGE_POSITION", 0);
        return centerid;
    }

    public void setLat(String lat) {
        prefs.edit().putString("LAT", lat).apply();
    }


    public String getLat() {
        String lat = prefs.getString("LAT", "");
        return lat;
    }


    public void setLongitude(String longitude) {
        prefs.edit().putString("LONGI", longitude).apply();
    }


    public String getLongiyude() {
        String longit = prefs.getString("LONGI", "");
        return longit;
    }

    public String getCourseId() {
        String longit = prefs.getString("Course_id", "");
        return longit;
    }

    public void setCourseId(String courseId) {
        prefs.edit().putString("Course_id", courseId).apply();
    }

    public String getRoomId() {
        String longit = prefs.getString("Room_id", "");
        return longit;
    }

    public void setRoomId(String courseId) {
        prefs.edit().putString("Room_id", courseId).apply();
    }

    public void setCourseType(String courseType) {
        prefs.edit().putString("Course_type", courseType).apply();
    }

    public String getCourseType() {
        String longit = prefs.getString("Course_type", "");
        return longit;
    }

    public void setCourseName(String courseName) {
        prefs.edit().putString("Course_Name", courseName).apply();
    }

    public String getCourseName() {
        String longit = prefs.getString("Course_Name", "");
        return longit;
    }

    public String getMachineId() {
        String longit = prefs.getString("Machine_Id", "");
        return longit;
    }

    public void setMachineId(String courseName) {
        prefs.edit().putString("Machine_Id", courseName).apply();
    }

    public boolean getIsLiveTcVerification() {
        return prefs.getBoolean("is_live_tc_verification", false);
    }

    public void setIsLiveTcVerification(boolean flag) {
        prefs.edit().putBoolean("is_live_tc_verification", flag).apply();
    }

}