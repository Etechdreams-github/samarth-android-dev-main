package com.samarth.textile_sector.Common;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.samarth.textile_sector.Fragment.CourseFragment;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Created by pratik on 12/4/2017.
 */

public class Common {
    private static final String TAG = "Common";
    public static String LOCAL_DATA = "local_db";
    public static String DEVICE_TOKEN = "device_token";
    public static String DEVICE_TOKEN_GOTED = "device_token_goted";


    private static SimpleDateFormat dmf = new SimpleDateFormat("dd-MMM-yyyy");
    private static SimpleDateFormat dayFormat = new SimpleDateFormat("dd");
    private static SimpleDateFormat monthFormat = new SimpleDateFormat("MMM");
    private static SimpleDateFormat monthFormatInt = new SimpleDateFormat("MM");
    private static SimpleDateFormat yearFormat = new SimpleDateFormat("yyyy");
    private static SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");

    public static String responseMessage = "";
    public static int machineImageCount = 0;
    public static int labImageCount = 0;
    public static double longitude, latitude;


    public static String getUserAddress(Context context, double latitude, double longitude) {
        String finalAddress = "";
        Geocoder geocoder;
        List<Address> addresses;
        Utilities.showLog("latitude=" + latitude);
        Utilities.showLog("longitude=" + longitude);

        try {
            geocoder = new Geocoder(context, Locale.getDefault());
            addresses = geocoder.getFromLocation(latitude, longitude, 1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5

            String address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
            String city = addresses.get(0).getLocality();
            String state = addresses.get(0).getAdminArea();
            String country = addresses.get(0).getCountryName();
            String postalCode = addresses.get(0).getPostalCode();
            String knownName = addresses.get(0).getFeatureName(); // Only if available else return NULL
            Utilities.showLog("address=" + address);
            Utilities.showLog("city=" + city);
            Utilities.showLog("state=" + state);
            Utilities.showLog("country=" + country);
            Utilities.showLog("postalCode=" + postalCode);
            Utilities.showLog("knownName=" + knownName);
            // Utilities.showLog("image=" + encodedImagestring);
            if (address != null) {
                finalAddress = address;
            } else {
                if (city == null) {
                    city = "";
                }
                if (state == null) {
                    state = "";
                }
                if (country == null) {
                    country = "";
                }
                if (postalCode == null) {
                    postalCode = "";
                }
                if (knownName == null) {
                    knownName = "";
                }
                finalAddress = knownName + " " + city + " " + state + " " + country + " " + postalCode;
            }

            Utilities.showLog("fullAddress=" + address + " " + city + " " + state + " " + country + " " + postalCode + " " + knownName);


        } catch (IOException e) {
            e.printStackTrace();
        }
        return finalAddress;
    }

    public static boolean getDeviceTab(Context context) {
        DisplayMetrics metrics = new DisplayMetrics();
        ((Activity) context).getWindowManager().getDefaultDisplay().getMetrics(metrics);

        float yInches = metrics.heightPixels / metrics.ydpi;
        float xInches = metrics.widthPixels / metrics.xdpi;
        double diagonalInches = Math.sqrt(xInches * xInches + yInches * yInches);
        if (diagonalInches >= 6.5) {
            return true;
            // 6.5inch device or bigger
        } else {
            // smaller device
            return false;
        }
    }

    public static void showSettingsAlert(final Context context) {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);

        // Setting Dialog Title
        alertDialog.setTitle("GPS is settings");

        // Setting Dialog Message
        alertDialog.setMessage("GPS is not enabled. Do you want to go to settings menu?");

        // On pressing Settings button
        alertDialog.setPositiveButton("Settings", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                context.startActivity(intent);
            }
        });

        // on pressing cancel button
        alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        // Showing Alert Message
        alertDialog.show();
    }

    public static boolean getLocationPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    && ActivityCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                if (Common.isLocationEnabled(context)) {
                    return true;
                } else {
                    Common.showSettingsAlert(context);
                }

            } else {
                ActivityCompat.requestPermissions((Activity) context,
                        new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION, android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION}, 1);

            }
        } else {
            if (Common.isLocationEnabled(context)) {
                return true;
            } else {
                Common.showSettingsAlert(context);
            }
        }
        return false;
    }

    public static boolean isLocationEnabled(Context context) {
        int locationMode = 0;
        String locationProviders;

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.KITKAT) {
            try {
                locationMode = Settings.Secure.getInt(context.getContentResolver(), Settings.Secure.LOCATION_MODE);

            } catch (Settings.SettingNotFoundException e) {
                e.printStackTrace();
                return false;
            }

            return locationMode != Settings.Secure.LOCATION_MODE_OFF;

        } else {
            locationProviders = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.LOCATION_PROVIDERS_ALLOWED);
            return !TextUtils.isEmpty(locationProviders);
        }

    }

    static Session session;

    public static void saveRemarks(final Context context, final String ref_id, final String moduleName1, final String subModuleName1, final String desisionValue1, final String remarksValue1, final String activity) {
        session = new Session(context);
        RequestQueue queue = Volley.newRequestQueue(context);
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.REMARKS, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Log.e("SAVE REMARKS", "remark response=" + response);
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("Data save successfully")) {
                        responseMessage = ja.getString("status");
                        openDialog(context, activity);

                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        //Toast.makeText(context, ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(context, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(context));
                params.put("org_id", session.getORGID());
                params.put("ref_id", ref_id);
                params.put("centerid", session.getCenterID());
                params.put("module_name", moduleName1);
                params.put("decision", "");
                params.put("remarks", remarksValue1);
                params.put("sub_module", subModuleName1);
                Log.e("SAVE REMARKS", "remark" + params.toString());
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }
    public static void openDialog(final Context context, final String activity) {

        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Do you want to go to next page ?");
        alertDialog.setIcon(R.mipmap.ic_launcher);
        alertDialog.setCancelable(false);
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                if (ConnectivityReceiver.isConnected()) {
                    Log.e("ACTIVITY", "" + activity);
                    if (activity.equalsIgnoreCase("Training Center")) {
                        CourseFragment courseFragment = new CourseFragment(1);
                        FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) courseFragment).addToBackStack("tag").commit();
                    } else if (activity.equalsIgnoreCase("Training Infrastructure")) {
                        CourseFragment courseFragment = new CourseFragment(2);
                        FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) courseFragment).addToBackStack("tag").commit();
                    } else if (activity.equalsIgnoreCase("Classroom")) {
                        CourseFragment courseFragment = new CourseFragment(2);
                        FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) courseFragment).addToBackStack("tag").commit();
                    } else if (activity.equalsIgnoreCase("Labs")) {
                        CourseFragment courseFragment = new CourseFragment(3);
                        FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) courseFragment).addToBackStack("tag").commit();
                    }
                } else {
                    Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
                    MyProgressDialog.hideDialog();
                }
            }
        });


        alertDialog.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                MyProgressDialog.hideDialog();
            }
        });

        alertDialog.show();
    }

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager
                = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    public static boolean isValidEmaillId(String email) {

        return Pattern.compile("^(([\\w-]+\\.)+[\\w-]+|([a-zA-Z]{1}|[\\w-]{2,}))@"
                + "((([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?"
                + "[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\."
                + "([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?"
                + "[0-9]{1,2}|25[0-5]|2[0-4][0-9])){1}|"
                + "([a-zA-Z]+[\\w-]+\\.)+[a-zA-Z]{2,4})$").matcher(email).matches();
    }
}
