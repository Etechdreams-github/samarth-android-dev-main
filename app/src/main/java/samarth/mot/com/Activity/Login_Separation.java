package samarth.mot.com.Activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import samarth.mot.com.Common.Common;
import samarth.mot.com.Common.GPSTracker;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Login_Separation extends AppCompatActivity implements View.OnClickListener {

    LinearLayout linearLayoutGrivamce, linearLayoutCandidateReg, linearLayoutLiveTcVerification, Inspection_agency, tc_coordinator;
    Session session;
    ProgressDialog progress;
    public static final int REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS = 0;
    GPSTracker gpsTracker;
    TextView version_name;
    String appVersion ="";


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_seperation);
        overridePendingTransition(R.anim.enter_from_right, 0);
        session = new Session(getApplicationContext()); //in oncreate
        progress = new ProgressDialog(this);

        textFieldValidation();

        tc_coordinator.setOnClickListener(this);
        Inspection_agency.setOnClickListener(this);
        linearLayoutLiveTcVerification.setOnClickListener(this);
        linearLayoutGrivamce.setOnClickListener(this);
//        grieviance.setOnClickListener(this);
        linearLayoutCandidateReg.setOnClickListener(this);
        permissionsDialog("SCB- Textile Sector Application requires Camera permission to capture images.\n\n" +
                "SCB- Textile Sector Application requires GPS permission to capture location for data authenticity. \n\n" +
                "SCB- Textile Sector Application requires Storage permission to save images in the mobile phone.");
        //checkPermission();

        if (Common.isLocationEnabled(Login_Separation.this)) {
            //Toast.makeText(this, "Disable", Toast.LENGTH_SHORT).show();
        } else {
            Common.showSettingsAlert(Login_Separation.this);
        }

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
        assert pInfo != null;
        appVersion = pInfo.versionName;
        return appVersion;


    }
    public void textFieldValidation() {
        tc_coordinator = findViewById(R.id.tc_coordinator);
        Inspection_agency = findViewById(R.id.Inspection_agency);
        linearLayoutLiveTcVerification = findViewById(R.id.live_tc_verification);
        linearLayoutCandidateReg = findViewById(R.id.candidate_registration);
        linearLayoutGrivamce = findViewById(R.id.grivamce);
        version_name = findViewById(R.id.version_name);
        if(ConnectivityReceiver.isConnected())
        {
            appVersion =getCurrentVersion();
            version_name.setText(appVersion);
        }

        try {
            if (Common.getLocationPermission(getApplicationContext())) {
                getLocation();
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tc_coordinator) {
            Intent intent1 = new Intent(Login_Separation.this, LoginActivity.class);
            startActivity(intent1);
            finish();
        } else if (id == R.id.Inspection_agency) {
            Intent  intent2 = new Intent(Login_Separation.this, ImplementingPartnerLoginActivity.class);
            startActivity(intent2);
            finish();
        } else if (id == R.id.live_tc_verification) {
            Intent liveTcIntent = new Intent(Login_Separation.this, LoginActivity.class);
            liveTcIntent.putExtra("is_live_tc_verification", true);
            startActivity(liveTcIntent);
            finish();
        } else if (id == R.id.grivamce) {
            Intent intent = new Intent(Login_Separation.this, Public_Grievance.class);
            startActivity(intent);
        } else if (id == R.id.candidate_registration) {
            Intent intent2 = new Intent(Login_Separation.this, Candidate_Registration.class);
            startActivity(intent2);
            if (Common.getLocationPermission(getApplicationContext())) {
                getLocation();
            }
        }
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

    @Override
    public void onBackPressed() {

        super.onBackPressed();
        logoutHandler();

    }

    public void logoutHandler() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to logout ?");
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                Intent i = new Intent(getApplicationContext(), LoginActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                finish();

            }
        });

        alertDialog.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                arg0.dismiss();
            }
        });

        AlertDialog dialog = alertDialog.create();
        dialog.show();
        Button b = dialog.getButton(DialogInterface.BUTTON_NEGATIVE);

        if (b != null) {
            b.setTextColor(Color.RED);
        }
        Button b1 = dialog.getButton(DialogInterface.BUTTON_POSITIVE);

        if (b1 != null) {
            b1.setTextColor(Color.GREEN);
        }
    }

    private void permissionsDialog(String message) {
        AlertDialog.Builder setbuilder = new AlertDialog.Builder(Login_Separation.this);
        setbuilder.setTitle("Alert");
        setbuilder.setMessage(message);
        //Yes Button
        setbuilder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                checkPermission();
            }
        });

        AlertDialog alertDialog = setbuilder.create();
        alertDialog.setCancelable(false);
        alertDialog.show();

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
        if (!permissionsList.isEmpty()) {
            if (!permissionsNeeded.isEmpty()) {
                String message = "You need to grant access to " + permissionsNeeded.get(0);
                for (int i = 1; i < permissionsNeeded.size(); i++)
                    message = message + ", " + permissionsNeeded.get(i);


                requestPermissions(permissionsList.toArray(new String[permissionsList.size()]),
                        REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);


//                showMessageOKCancel(message,
//                        new DialogInterface.OnClickListener() {
//                            @SuppressLint("NewApi")
//                            @Override
//                            public void onClick(DialogInterface dialog, int which) {
//                                requestPermissions(permissionsList.toArray(new String[permissionsList.size()]),
//                                        REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);
//                            }
//                        }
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
        if (requestCode == REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS) {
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

            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }


}
