package samarth.mot.com.Activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.text.Spanned;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import samarth.mot.com.BatchListActivity;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.GPSTracker;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.MainActivity;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.R;


public class ImplementingPartnerLoginActivity extends AppCompatActivity implements View.OnClickListener {

    LinearLayout linearlayoutMain;
    Button signIN, submit_password;
    EditText email_id, edtiEmail, editPassword;
    String loginUrl;
    GPSTracker gpsTracker;
    ProgressDialog progress;
    TextView txtHeading, txtForgotPassword;
    public static final int REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS = 0;
    private Session session;//global variable
    private TextView version_name;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ip_login);

        overridePendingTransition(R.anim.enter_from_right, 0);

        session = new Session(getApplicationContext()); //in oncreate
        progress = new ProgressDialog(this);
        version_name = (TextView) findViewById(R.id.version);
        if(ConnectivityReceiver.isConnected())
        {
            version_name.setText(getCurrentVersion());
        }
        checkPermission();
        textFieldValidation();

        signIN.setOnClickListener(this);

        if (Common.isLocationEnabled(ImplementingPartnerLoginActivity.this)) {
            //Toast.makeText(this, "Disable", Toast.LENGTH_SHORT).show();
        } else {
            Common.showSettingsAlert(ImplementingPartnerLoginActivity.this);
        }

    }


    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.sign_in) {
            submitLogin();
        }
    }

    public void textFieldValidation() {
        edtiEmail = (EditText) findViewById(R.id.user_email);
        editPassword = (EditText) findViewById(R.id.user_password);
        txtForgotPassword = (TextView) findViewById(R.id.forgot_password);
        txtHeading = (TextView) findViewById(R.id.heading);
        signIN = (Button) findViewById(R.id.sign_in);
        linearlayoutMain = (LinearLayout) findViewById(R.id.main_lay);
        txtForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openForgotPassword();
            }
        });
        linearlayoutMain.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent ev) {
                hideKeyboard(view);
                return false;
            }
        });
        final String grey = "Legal first name*";
        final Spanned redStar;
        String html = "<string style=\"color:grey;\">Legal first name<span style=\"color:red;\">*</span></string>";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            redStar = Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY);
        } else {
            redStar = Html.fromHtml(html);
        }


        txtForgotPassword.setPaintFlags(txtForgotPassword.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        //txtHeading.setPaintFlags(txtHeading.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
    }

    public void openForgotPassword() {
        final Dialog dialog = new Dialog(ImplementingPartnerLoginActivity.this);
// Include dialog.xml file
        dialog.requestWindowFeature(Window.FEATURE_OPTIONS_PANEL);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
// dialog.setTitle("Forget Password");
        dialog.setContentView(R.layout.forgot_password);
        dialog.setCancelable(true);
// Set dialog title
        dialog.show();
        email_id = (EditText) dialog.findViewById(R.id.email_id);

        submit_password = (Button) dialog.findViewById(R.id.submit_password);

        submit_password.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String email_text = email_id.getText().toString();

                if (ConnectivityReceiver.isConnected()) {
// Internet Connection exists
                    if (email_text.equalsIgnoreCase("")) {
                        Toast.makeText(getApplicationContext(), "Please enter email id !", Toast.LENGTH_SHORT).show();
                    } else if (email_text.contains(" ")) {
                        Toast.makeText(getApplicationContext(), "No Spaces Allowed !", Toast.LENGTH_SHORT).show();
                    } else {

                        changeForgotPasswordAPI(dialog);
                    }

                } else {
// Internet connection doesn't exist
                    Toast.makeText(getApplicationContext(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }


            }
        });
    }

    private void changeForgotPasswordAPI(final Dialog dialog) {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext(), SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.FORGOT_PASSWORD, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Utilities.handleVolleyError(getApplicationContext(), error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();

                params.put("device_id", session.getDeviceId(getApplicationContext()));

                params.put("email", "" + email_id.getText().toString());

                Log.e("Password PARAM", "" + params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    private void submitLogin() {
        if (edtiEmail.getText().toString().length() == 0) {
            Toast.makeText(this, "Please Enter Email", Toast.LENGTH_SHORT).show();
        } else if (editPassword.getText().toString().length() == 0) {
            Toast.makeText(this, "Please enter password.", Toast.LENGTH_SHORT).show();
        } else {
            loginRequest();
        }
    }


    private void loginRequest() {
        if (Common.getLocationPermission(getApplicationContext())) {
            getLocation();
        }
        RequestQueue queue = Volley.newRequestQueue(ImplementingPartnerLoginActivity.this, SSLTrustHelper.getTrustAllStack());
        MyProgressDialog.showDialog(this);
        final String url = CommonUrl.IP_LOGIN;
        final Map<String, String> params = new HashMap<String, String>();
        params.put("username", edtiEmail.getText().toString());
        params.put("password", editPassword.getText().toString());
        params.put("action", "login");
        params.put("latitude", "" + gpsTracker.getLatitude());
        params.put("longitude", "" + gpsTracker.getLongitude());

        Log.e("API_CALL", "Request URL: " + url + "\nRequest Parameters: " + params);

        StringRequest postRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.e("API_CALL", "URL: " + url + "\nRequest Parameters: " + params + "\nResponse: " + response);
                        MyProgressDialog.hideDialog();
                        JSONObject jsonObject = null;
                        try {
                            jsonObject = new JSONObject(response);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        try {
                            if (jsonObject.getString("status").equalsIgnoreCase("success")) {
                                JSONObject job = jsonObject.getJSONObject("data");
                                session.setUserID(job.getString("user_id"));
                                session.setIPID(job.getString("ip_id"));
                                session.setTCID(job.getString("tc_id"));
                                // session.setUserID(job.getString("ro_id"));
                                //session.setOrgID(job.getString("org_id"));
                                session.setUserType(job.getString("level"));
                                session.setPVEName(job.getString("first_name")+job.getString("last_name"));
                             /*   session.setLat(""+gpsTracker.getLatitude());
                                session.setLongitude(""+gpsTracker.getLongitude());*/
                                Intent intent = new Intent(ImplementingPartnerLoginActivity.this, BatchListActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(ImplementingPartnerLoginActivity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("API_CALL", "URL: " + url + "\nRequest Parameters: " + params + "\nError: " + error.getMessage());
                        MyProgressDialog.hideDialog();
                        Utilities.handleVolleyError(ImplementingPartnerLoginActivity.this, error);
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }

    private boolean getLocation() {
        gpsTracker = new GPSTracker(getApplicationContext());
        if (gpsTracker.canGetLocation()) {
            return true;
        } else {

            gpsTracker.showSettingsAlert();
            return false;
        }
    }

    @SuppressLint("NewApi")
    public void checkPermission() {
        List<String> permissionsNeeded = new ArrayList<String>();
        final List<String> permissionsList = new ArrayList<String>();
        if (!addPermission(permissionsList, Manifest.permission.ACCESS_FINE_LOCATION))
            permissionsNeeded.add("GPS");
        if (!addPermission(permissionsList, Manifest.permission.ACCESS_COARSE_LOCATION))
            permissionsNeeded.add("Network location");
        if (!addPermission(permissionsList, Manifest.permission.CAMERA))
            permissionsNeeded.add("Camera");
        if (!addPermission(permissionsList, Manifest.permission.WRITE_EXTERNAL_STORAGE))
            permissionsNeeded.add("Storage");
        if (permissionsList.size() > 0) {
            if (permissionsNeeded.size() > 0) {
                String message = "You need to grant access to " + permissionsNeeded.get(0);
                for (int i = 1; i < permissionsNeeded.size(); i++)
                    message = message + ", " + permissionsNeeded.get(i);
                requestPermissions(permissionsList.toArray(new String[permissionsList.size()]),
                        REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);
                return;
            }
            requestPermissions(permissionsList.toArray(new String[permissionsList.size()]),
                    REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);
            return;
        }

    }

    private boolean addPermission(List<String> permissionsList, String permission) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                permissionsList.add(permission);
                if (!shouldShowRequestPermissionRationale(permission))
                    return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS: {
                Map<String, Integer> perms = new HashMap<String, Integer>();
                perms.put(Manifest.permission.ACCESS_COARSE_LOCATION, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.ACCESS_FINE_LOCATION, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.CAMERA, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.WRITE_EXTERNAL_STORAGE, PackageManager.PERMISSION_GRANTED);

                for (int i = 0; i < permissions.length; i++)
                    perms.put(permissions[i], grantResults[i]);

                if (perms.get(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        && perms.get(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        && perms.get(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        && perms.get(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                } else {
                    // Toast.makeText(LoginActivity.this, "Permission Denied", Toast.LENGTH_SHORT).show();
                  //  closeNow();
                }


            }
            break;
            default:
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    private void closeNow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            finishAffinity();
        } else {
            finish();
        }
    }

    protected void hideKeyboard(View view) {
        InputMethodManager in = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        in.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
    }

    private String  getCurrentVersion(){
        PackageManager pm = this.getPackageManager();
        PackageInfo pInfo = null;

        try {
            pInfo =  pm.getPackageInfo(this.getPackageName(),0);

        } catch (PackageManager.NameNotFoundException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        return pInfo.versionName;


    }
}


