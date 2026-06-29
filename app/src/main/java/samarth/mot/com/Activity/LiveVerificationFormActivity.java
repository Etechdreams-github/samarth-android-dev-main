package samarth.mot.com.Activity;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okio.Buffer;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.MainActivity;
import samarth.mot.com.Model.CompressImage;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.R;
import samarth.mot.com.helper.RealPathUtil;

public class LiveVerificationFormActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, ConnectivityReceiver.ConnectivityReceiverListener, View.OnClickListener {
    Intent intent;
    private int alert_permission;
    private final int SIGN_REQUEST_CODE = 99;
    private Toolbar toolbar;
    private TextView toolbar_tittle;
    private EditText input_password, old_password, confirm_password;
    private Button submit_password;
    private Session session;
    private ProgressBar progressBar;
    private Button tcBtn;
    private ImageView tcSignIV;
    private Button voBtn;
    private ImageView voSignIV;
    private File tcSignatureFile;
    private File voSignatureFile;
    private File batchFile;
    private File classroomFile;
    private File lab1File;
    private File lab2File;
    private File visitingOfficerFile;
    private File othersFile;

    private RequestBody tcFileBody;
    private RequestBody voFileBody;
    private RequestBody batchFileBody;
    private RequestBody classroomFileBody;

    private RequestBody lab1FileBody;
    private String lab1Filename;

    private RequestBody lab2FileBody;
    private String lab2Filename;

    private RequestBody visitingOfficerFileBody;
    private String visitingOfficerFilename;

    private RequestBody othersFileBody;
    private String othersFilename;

    private String tcFilename;
    private String voFilename;
    private String batchFilename;
    private String classroomFilename;
    private Button submitButton;
    private EditText traineePresentET;

    private EditText trainerPresentET;
    private EditText biometricAvailabilityET;
    private EditText cctvAvailabilityET;
//    private EditText amenitiesAvailabilityET;

    private String[] options = new String[]{"Select", "Yes", "No"};
    private Spinner amenitiesSpinner;
   /* //private Spinner spinner1;
    private Spinner spinner2;
    private Spinner spinner3;
    private Spinner spinner4;
    //private Spinner spinner5;
    private Spinner spinner6;
    //private Spinner spinner7;*/

    private String ipId;
    private String ipName;
    private String tcId;
    private String tcName;
    private long tcVisitDatetime;
    private String typeOfCenter;
    private String batchId;
    private String noOfTrainee;
    private String batchStartDate;
    private String batchEndDate;
    private String courseName;
    private String coordinatorName;
    private String coordinatorMobile;
    private String coordinatorEmail;

    EditText ipNameET;
    EditText tcNameET;
    EditText dateTimeET;
    EditText typeOfCenterET;
    EditText batchIdET;
    EditText noOfTraineeET;
    EditText batchStartDateET;
    EditText batchEndDateET;
    EditText courseNameET;
    EditText coordinatorNameET;
    EditText coordinatorMobileET;
    EditText coordinatorEmailET;

    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    private static final int REQUEST_STORAGE_PERMISSION = 2;
    private static final int REQUEST_GALLERY = 1002;


    private static final int REQUEST_CLASSROOM_CAMERA = 1021;
    private static final int REQUEST_LAB1_CAMERA = 1025;
    private static final int REQUEST_LAB2_CAMERA = 1026;
    private static final int REQUEST_VISITING_OFFICER_CAMERA = 1028;
    private static final int REQUEST_OTHERS_CAMERA = 1029;

    private LinearLayout batchLinearLayout;

    Uri selectedImageUri;
    private static final String TAG = "LiveVerificationFormAct";

    Button uploadBatchImageButton;


    Button uploadLab1ImageButton;
    Button uploadLab2ImageButton;
    Button uploadVisitingOfficerImageButton;
    Button uploadOthersImageButton;

    ImageView lab1ImageView;
    ImageView lab2ImageView;
    ImageView visitingOfficerImageView;
    ImageView othersImageView;


    Button uploadClassroomImageButton;
    ImageView batchImageView;

    ImageView classroomImageView;

    private List<String> machineList;

    List<TextView> machineTextViewList;
//    List<Spinner> verificationSpinnerList;
    private List<EditText> verificationEditTextList;

    JSONObject machineVerificationJson;

    private GpsTrackerLive gpsTracker;
    private double latitude;
    private double longitude;

    private EditText remarksET;
    private RatingBar ratingBar;

    String ratingGivenByUser;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_verification_form);


        alert_permission = 1;
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitle("");
        session = new Session(getApplicationContext());
        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);

        toolbar_tittle.setText("Physical Verification Form");

        ipId = getIntent().getStringExtra("ip_id");
        ipName = getIntent().getStringExtra("ip_name");
        tcId = getIntent().getStringExtra("tc_id");
        tcName = getIntent().getStringExtra("tc_name");
        tcVisitDatetime = System.currentTimeMillis();
        typeOfCenter = getIntent().getStringExtra("type_of_center");
        batchId = getIntent().getStringExtra("batch_id");
        noOfTrainee = getIntent().getStringExtra("no_of_trainee");
        batchStartDate = getIntent().getStringExtra("batch_start_date");
        batchEndDate = getIntent().getStringExtra("batch_end_date");
        courseName = getIntent().getStringExtra("course_name");
        coordinatorName = getIntent().getStringExtra("coordinator_name");
        coordinatorMobile = getIntent().getStringExtra("coordinator_mobile");
        coordinatorEmail = getIntent().getStringExtra("coordinator_email");

        //change for dummy code
        //session.setUserID("3312astf");

        setSupportActionBar(toolbar);

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.setDrawerListener(toggle);
        toggle.syncState();
        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        progressBar = findViewById(R.id.main_progress);

        ipNameET = findViewById(R.id.ip_name);
        tcNameET = findViewById(R.id.tc_name);
        dateTimeET = findViewById(R.id.date_time);
        typeOfCenterET = findViewById(R.id.type_of_center);
        batchIdET = findViewById(R.id.batch_id);
        noOfTraineeET = findViewById(R.id.no_of_trainee);
        batchStartDateET = findViewById(R.id.batch_start_date);
        batchEndDateET = findViewById(R.id.batch_end_date);
        courseNameET = findViewById(R.id.course_name);
        coordinatorNameET = findViewById(R.id.coordinator_name);
        coordinatorMobileET = findViewById(R.id.coordinator_phone);
        coordinatorEmailET = findViewById(R.id.coordinator_email);
        remarksET = findViewById(R.id.remarks);
        ratingBar = findViewById(R.id.rating_bar);


        trainerPresentET = findViewById(R.id.trainer_present_et);
        biometricAvailabilityET = findViewById(R.id.biometric_availability_et);
        cctvAvailabilityET = findViewById(R.id.cctv_availability_et);
//        amenitiesAvailabilityET = findViewById(R.id.basic_amenities_availability_et);


        ipNameET.setText(ipName);
        tcNameET.setText(tcName);
        dateTimeET.setText(unixToDate(tcVisitDatetime));
        typeOfCenterET.setText(typeOfCenter);
        batchIdET.setText(batchId);
        noOfTraineeET.setText(noOfTrainee);
        batchStartDateET.setText(batchStartDate);
        batchEndDateET.setText(batchEndDate);
        courseNameET.setText(courseName);
        coordinatorNameET.setText(coordinatorName);
        coordinatorMobileET.setText(coordinatorMobile);
        coordinatorEmailET.setText(coordinatorEmail);

        tcBtn = findViewById(R.id.tc_btn);
        tcSignIV = findViewById(R.id.tc_sign);
        voBtn = findViewById(R.id.vo_btn);
        voSignIV = findViewById(R.id.vo_sign);

        tcBtn.setOnClickListener(this);
        voBtn.setOnClickListener(this);

        amenitiesSpinner = findViewById(R.id.spinner6);
    /*    //spinner1 = findViewById(R.id.spinner1);
        spinner2 = findViewById(R.id.spinner2);
        spinner3 = findViewById(R.id.spinner3);
        spinner4 = findViewById(R.id.spinner4);
        //spinner5 = findViewById(R.id.spinner5);
        spinner6 = findViewById(R.id.spinner6);
        //spinner7 = findViewById(R.id.spinner7);*/

        submitButton = findViewById(R.id.submit_btn);
        traineePresentET = findViewById(R.id.trainee_present_et);

        submitButton.setOnClickListener(this);

        batchLinearLayout = findViewById(R.id.machine_ll);
        uploadBatchImageButton = findViewById(R.id.upload_batch_btn);
        uploadLab1ImageButton = findViewById(R.id.upload_lab_1);
        uploadLab2ImageButton = findViewById(R.id.upload_lab_2);
        uploadVisitingOfficerImageButton = findViewById(R.id.upload_visiting_officer);
        uploadOthersImageButton = findViewById(R.id.upload_others);


        //changes for new image
        uploadClassroomImageButton = findViewById(R.id.upload_classrom_btn);
        uploadClassroomImageButton.setOnClickListener(this);

        uploadBatchImageButton.setOnClickListener(this);

        uploadLab1ImageButton.setOnClickListener(this);
        uploadLab2ImageButton.setOnClickListener(this);
        uploadVisitingOfficerImageButton.setOnClickListener(this);
        uploadOthersImageButton.setOnClickListener(this);

        batchImageView = findViewById(R.id.batch_image);
        //changes for test
        classroomImageView = findViewById(R.id.batch_classroom_image);

        lab1ImageView = findViewById(R.id.upload_lab_1_image);
        lab2ImageView = findViewById(R.id.upload_lab_2_image);
        visitingOfficerImageView = findViewById(R.id.upload_visiting_officer_image);
        othersImageView = findViewById(R.id.upload_others_image);

        initSpinner(amenitiesSpinner);
      /*  //initSpinner(spinner1);
        initSpinner(spinner2);
        initSpinner(spinner3);
        initSpinner(spinner4);
        //initSpinner(spinner5);
        initSpinner(spinner6);
        //initSpinner(spinner7);*/
        initMachines();

        getMachineList();

        getLocationSettings();

        // Listen for rating changes
        ratingBar.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                if (fromUser) {
                    ratingGivenByUser = String.valueOf(rating);
                }
            }
        });
    }

    private void sendUserToLocationSettingsScreen() {

        AlertDialog.Builder setbuilder = new AlertDialog.Builder(LiveVerificationFormActivity.this);
        setbuilder.setTitle("Alert");
        setbuilder.setMessage("Location permission is required for Physical Verification");
        //Yes Button
        setbuilder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                Uri uri = Uri.fromParts("package", getPackageName(), null);
                intent.setData(uri);
                startActivity(intent);
            }
        });

        AlertDialog alertDialog = setbuilder.create();
        alertDialog.setCancelable(false);
        alertDialog.show();
    }

    private boolean isLocationPermissionsAvailable() {
        return checkPermissionsFineLocation() && checkPermissionsCoarseLocation();
    }

    private boolean checkPermissionsFineLocation() {
        int permissionState = ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION);
        return permissionState == PackageManager.PERMISSION_GRANTED;
    }

    private boolean checkPermissionsCoarseLocation() {
        int permissionState = ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION);
        return permissionState == PackageManager.PERMISSION_GRANTED;
    }

    private void permissionsDialog(String message) {
        AlertDialog.Builder setbuilder = new AlertDialog.Builder(LiveVerificationFormActivity.this);
        setbuilder.setTitle("Alert");
        setbuilder.setMessage(message);
        //Yes Button
        setbuilder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });

        AlertDialog alertDialog = setbuilder.create();
        alertDialog.setCancelable(false);
        alertDialog.show();

    }

    public void getLocationSettings() {
        if(isLocationPermissionsAvailable()) {
            gpsTracker = new GpsTrackerLive(LiveVerificationFormActivity.this);
            if (gpsTracker.canGetLocation()) {
                Log.e(TAG, "The location is enabled..");
            } else {
                Log.e(TAG, "The location is not enabled..");
                gpsTracker.showSettingsAlert();
            }
        } else {
            sendUserToLocationSettingsScreen();
        }
    }


    private void initMachines() {
        if (machineList == null || machineList.isEmpty()) return;

        machineTextViewList = new ArrayList<>();
        verificationEditTextList = new ArrayList<>();

        for (int i = 0; i < machineList.size(); i++) {

            View view = getLayoutInflater()
                    .inflate(R.layout.item_machine_verify, batchLinearLayout, false);

            TextView textView = view.findViewById(R.id.machine_name);
            EditText editText = view.findViewById(R.id.basic_amenities_availability_et);

            textView.setText(machineList.get(i));

            // Optional: set hint or default value
//            editText.setHint("Enter quantity");
            editText.setInputType(InputType.TYPE_CLASS_NUMBER);

            machineTextViewList.add(textView);
            verificationEditTextList.add(editText);

            batchLinearLayout.addView(view);
        }
    }

/*
    private void initMachines() {
        if(machineList == null) return;

        machineTextViewList = new ArrayList<>();
        verificationSpinnerList = new ArrayList<>();

        for(int i = 0; i < machineList.size(); i++) {
            View view = getLayoutInflater().inflate(R.layout.item_machine_verify, batchLinearLayout, false);

            TextView textView = view.findViewById(R.id.machine_name);
            Spinner spinner = view.findViewById(R.id.spinner);

            textView.setText(machineList.get(i));

            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, options);
            spinner.setAdapter(adapter);

            machineTextViewList.add(textView);
            verificationSpinnerList.add(spinner);

            batchLinearLayout.addView(view);
        }
    }
*/

    private void getMachineList() {
        RequestQueue queue = Volley.newRequestQueue(this, SSLTrustHelper.getTrustAllStack());

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.LIVE_PHYSICAL_VERIFICATION_MACHINE_LIST, new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("1")) {
                        machineList = new ArrayList<>();
                        JSONArray jsonArray = ja.getJSONArray("machine_name");
                        for(int i = 0; i<jsonArray.length(); i++) {
                            machineList.add(jsonArray.getString(i));
                        }
                        initMachines();
                    } else {
                        Toast.makeText(LiveVerificationFormActivity.this, ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(LiveVerificationFormActivity.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("apiLogin", "fV9]T6$E");
                params.put("apiPass", "!tdFQ9MW");
                params.put("batch_id", batchId);
                params.put("device_id", session.getDeviceId(LiveVerificationFormActivity.this));
                Log.e("Machine Param", "" + params);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    private String unixToDate(long unix) {
        Date date = new Date(unix);
        SimpleDateFormat jdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return jdf.format(date);
    }

    private void initSpinner(Spinner spinner) {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, options);
        spinner.setAdapter(adapter);
    }


    private void validateForm() {
        boolean machineVerificationStatus = verifyMachineInput();

        if(!machineVerificationStatus) {
            return;
        }


        if(trainerPresentET.getText().toString().trim().length() == 0) {
            trainerPresentET.setError("Required");
            trainerPresentET.requestFocus();
            Toast.makeText(this, "Please provide response for Trainer present", Toast.LENGTH_LONG).show();
        }
        else if(biometricAvailabilityET.getText().toString().trim().length() == 0) {
            biometricAvailabilityET.setError("Required");
            biometricAvailabilityET.requestFocus();
            Toast.makeText(this, "Please provide response for Availability of Biometric device", Toast.LENGTH_LONG).show();
        }
        else if(cctvAvailabilityET.getText().toString().trim().length() == 0) {
            cctvAvailabilityET.setError("Required");
            cctvAvailabilityET.requestFocus();
            Toast.makeText(this, "Please provide response for Availability of CCTV Cameras", Toast.LENGTH_LONG).show();
        }
        else if(traineePresentET.getText().toString().trim().length() == 0) {
            traineePresentET.setError("Required");
            traineePresentET.requestFocus();
            Toast.makeText(this, "Please enter no. of trainees physically present", Toast.LENGTH_LONG).show();
        }
        else if(amenitiesSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please provide response for Availability of basic amenities at Training center like water/washrooms/ Fire safety equipment", Toast.LENGTH_LONG).show();
        }

        else if (batchFile == null || !batchFile.exists()) {
            Toast.makeText(this, "Please provide batch photograph", Toast.LENGTH_LONG).show();
        }
        else if (classroomFile == null || !classroomFile.exists()) {
            Toast.makeText(this, "Please provide classroom photograph", Toast.LENGTH_LONG).show();
        } else if (lab1File == null || !lab1File.exists()) {
            Toast.makeText(this, "Please provide Lab image 1", Toast.LENGTH_LONG).show();
        } else if (lab2File == null || !lab2File.exists()) {
            Toast.makeText(this, "Please provide Lab image 2", Toast.LENGTH_LONG).show();
        } else if (visitingOfficerFile == null || !visitingOfficerFile.exists()) {
            Toast.makeText(this, "Please provide Visiting Officer image", Toast.LENGTH_LONG).show();
        }
        else if (remarksET.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Please enter remarks", Toast.LENGTH_LONG).show();
        }
        else if (ratingBar.getRating() == 0) {
            Toast.makeText(this, "Please give ratings", Toast.LENGTH_LONG).show();
        }else if (tcSignatureFile == null || !tcSignatureFile.exists()) {
            Toast.makeText(this, "Please provide signature for training center coordinator", Toast.LENGTH_LONG).show();
        }
        else if (voSignatureFile == null || !voSignatureFile.exists()) {
            Toast.makeText(this, "Please provide signature for visiting officer", Toast.LENGTH_LONG).show();
        }
        else if(isLocationUnavailable()) {
            gpsTracker.showEnabledAlert();
        }
        else {
           saveVerificationForm();
        }
    }

    public boolean isLocationUnavailable() {
        if(isLocationPermissionsAvailable()) {
            gpsTracker = new GpsTrackerLive(LiveVerificationFormActivity.this);
            if (gpsTracker.canGetLocation()) {
                latitude = gpsTracker.getLatitude();
                longitude = gpsTracker.getLongitude();
                return false;
            }
            return true;
        } else {
            sendUserToLocationSettingsScreen();
            return true;
        }
    }

    private boolean verifyMachineInput() {

        machineVerificationJson = new JSONObject();

        if (machineList == null ||
                verificationEditTextList == null ||
                verificationEditTextList.isEmpty()) {

            Toast.makeText(this,
                    "Unable to verify batch machines",
                    Toast.LENGTH_LONG).show();
            return false;
        }

        for (int i = 0; i < verificationEditTextList.size(); i++) {

            EditText editText = verificationEditTextList.get(i);
            String machineName = machineTextViewList.get(i)
                    .getText().toString().trim();

            String value = editText.getText().toString().trim();

            // Validation
            if (TextUtils.isEmpty(value)) {
                editText.setError("Required");
                Toast.makeText(this,
                        "Please enter value for " + machineName,
                        Toast.LENGTH_LONG).show();
                editText.requestFocus();
                return false;
            }

            try {
                // Example: {"Machine A":"5","Machine B":"2"}
                machineVerificationJson.put(machineName, value);
            } catch (JSONException e) {
                e.printStackTrace();
                return false;
            }
        }

        Log.e(TAG, machineVerificationJson.toString());
        return true;
    }

   /* private boolean verifyMachineInput() {
        machineVerificationJson = new JSONObject();
        if(machineList == null || verificationSpinnerList == null){
            Toast.makeText(this, "Unable to verify batch machines", Toast.LENGTH_LONG).show();
            return false;
        }

        for(int i = 0; i<verificationSpinnerList.size(); i++) {
            Spinner spinner = verificationSpinnerList.get(i);
            if(spinner.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Please update the verification status for " + machineTextViewList.get(i).getText().toString(), Toast.LENGTH_LONG).show();
                return false;
            }
            try {
                machineVerificationJson.put(machineTextViewList.get(i).getText().toString(), options[spinner.getSelectedItemPosition()]);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        Log.e(TAG, machineVerificationJson.toString());
        return true;
    }*/


/*
    private void saveVerificationForm() {
        try {
            Log.e("pve_id",session.getUserID());


//            Toast.makeText(getBaseContext(),"Latitude is:"+latitude,Toast.LENGTH_LONG).show();
//            Toast.makeText(getBaseContext(),"Longitude is:"+longitude,Toast.LENGTH_LONG).show();

            long timeStamp = System.currentTimeMillis();
            String currentTimeStamp = String.valueOf(timeStamp);

            MyProgressDialog.showDialog(this);
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("apiLogin", "fV9]T6$E")
                    .addFormDataPart("apiPass", "!tdFQ9MW")
                    .addFormDataPart("ip_id", ipId)
                    .addFormDataPart("tc_id", tcId)
                    //changes for latitude longitude and timestamp
                    .addFormDataPart("latitude", Double.toString(latitude))
                    .addFormDataPart("longitude", Double.toString(longitude))
                    .addFormDataPart("current_time_stamp", currentTimeStamp)
                    .addFormDataPart("batch_id", batchId)
                    .addFormDataPart("pve_id", session.getUserID())
                    .addFormDataPart("tc_visit_datetime", String.valueOf(tcVisitDatetime))
                    .addFormDataPart("present_trainee_count", traineePresentET.getText().toString())
                    .addFormDataPart("machine_verification", machineVerificationJson.toString())
                    .addFormDataPart("is_trainer_available", trainerPresentET.getText().toString())
                    .addFormDataPart("is_biometric_available", biometricAvailabilityET.getText().toString())
                    .addFormDataPart("is_cctv_available", cctvAvailabilityET.getText().toString())
                    .addFormDataPart("batch_image", batchFilename + ".png", batchFileBody)
                    .addFormDataPart("classroom_image", classroomFilename +".png", classroomFileBody)
                    .addFormDataPart("lab_one_image", lab1Filename +".png", lab1FileBody)
                    .addFormDataPart("lab_two_image", lab2Filename +".png", lab2FileBody)
                    .addFormDataPart("class_image", classFilename +".png", classFileBody)
                    .addFormDataPart("visiting_officer_image", visitingOfficerFilename +".png", visitingOfficerFileBody)
//                    .addFormDataPart("others_image", othersFilename +".png", othersFileBody)
                    .addFormDataPart("is_basic_amenities", options[amenitiesSpinner.getSelectedItemPosition()])
                    .addFormDataPart("sign_tc_coordinator", tcFilename + ".png", tcFileBody)
                    .addFormDataPart("sign_pve", voFilename + ".png", voFileBody)
                    .addFormDataPart("device_id", session.getDeviceId(this))
                    .addFormDataPart("remarks", remarksET.getText().toString())
                    .addFormDataPart("rating", ratingGivenByUser)
                    .build();
            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(CommonUrl.LIVE_PHYSICAL_VERIFICATION_SUBMIT)
                    .post(requestBody)
                    .build();

            //Log.e("requestBody", requestBody.toString());
            Utilities.showErrorLog(TAG,bodyToString(requestBody));
            OkHttpClient okHttpClient = SSLTrustHelper.getTrustAllOkHttpClient();

            okHttpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, final IOException e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            e.printStackTrace();
                            MyProgressDialog.hideDialog();
                            openSocketTimeoutDialog();
                        }
                    });
                }

                @Override
                public void onResponse(Call call, final okhttp3.Response response) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                try {
                                    StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
                                    StrictMode.setThreadPolicy(policy);
                                    String resp = response.body().string();
                                    Log.d("Response1",  resp);
                                    Log.d("Response2",  response.toString());
                                    JSONObject jsonObject = new JSONObject(resp);
                                    if (jsonObject.getString("status").equalsIgnoreCase("1")) {
                                        exitAfterSubmitDialog();
                                    }
                                    else {
                                        Toast.makeText(LiveVerificationFormActivity.this, jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                                    }
                                    MyProgressDialog.hideDialog();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    MyProgressDialog.hideDialog();
                                    openSocketTimeoutDialog();
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                                MyProgressDialog.hideDialog();
                                openSocketTimeoutDialog();
                            }
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("SOP Error:"+e);
            MyProgressDialog.hideDialog();
            openSocketTimeoutDialog();
        }
    }
*/

    private void saveVerificationForm() {
        try {
            Log.e("pve_id", session.getUserID());

            long timeStamp = System.currentTimeMillis();
            String currentTimeStamp = String.valueOf(timeStamp);

            MyProgressDialog.showDialog(this);

            // Create builder first
            MultipartBody.Builder builder = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("apiLogin", "fV9]T6$E")
                    .addFormDataPart("apiPass", "!tdFQ9MW")
                    .addFormDataPart("ip_id", ipId)
                    .addFormDataPart("tc_id", tcId)
                    // changes for latitude longitude and timestamp
                    .addFormDataPart("latitude", Double.toString(latitude))
                    .addFormDataPart("longitude", Double.toString(longitude))
                    .addFormDataPart("current_time_stamp", currentTimeStamp)
                    .addFormDataPart("batch_id", batchId)
                    .addFormDataPart("pve_id", session.getUserID())
                    .addFormDataPart("tc_visit_datetime", String.valueOf(tcVisitDatetime))
                    .addFormDataPart("present_trainee_count", traineePresentET.getText().toString())
                    .addFormDataPart("machine_verification", machineVerificationJson.toString())
                    .addFormDataPart("is_trainer_available", trainerPresentET.getText().toString())
                    .addFormDataPart("is_biometric_available", biometricAvailabilityET.getText().toString())
                    .addFormDataPart("is_cctv_available", cctvAvailabilityET.getText().toString())
                    .addFormDataPart("batch_image", batchFilename + ".png", batchFileBody)
                    .addFormDataPart("classroom_image", classroomFilename + ".png", classroomFileBody)
                    .addFormDataPart("lab_one_image", lab1Filename + ".png", lab1FileBody)
                    .addFormDataPart("lab_two_image", lab2Filename + ".png", lab2FileBody)
                    .addFormDataPart("visiting_officer_image", visitingOfficerFilename + ".png", visitingOfficerFileBody);

            // Conditionally add others_image (optional)
            if (othersFile != null && othersFile.exists() && othersFileBody != null) {
                builder.addFormDataPart("others_image", othersFilename + ".png", othersFileBody);
            }

            // Continue adding remaining fields
            builder
                    .addFormDataPart("is_basic_amenities", options[amenitiesSpinner.getSelectedItemPosition()])
                    .addFormDataPart("sign_tc_coordinator", tcFilename + ".png", tcFileBody)
                    .addFormDataPart("sign_pve", voFilename + ".png", voFileBody)
                    .addFormDataPart("device_id", session.getDeviceId(this))
                    .addFormDataPart("remarks", remarksET.getText().toString())
                    .addFormDataPart("rating", ratingGivenByUser);

            // Build final RequestBody
            RequestBody requestBody = builder.build();

            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(CommonUrl.LIVE_PHYSICAL_VERIFICATION_SUBMIT)
                    .post(requestBody)
                    .build();

            Utilities.showErrorLog(TAG, bodyToString(requestBody));
            OkHttpClient okHttpClient = SSLTrustHelper.getTrustAllOkHttpClient();

            okHttpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, final IOException e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            e.printStackTrace();
                            MyProgressDialog.hideDialog();
                            openSocketTimeoutDialog();
                        }
                    });
                }

                @Override
                public void onResponse(Call call, final okhttp3.Response response) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                try {
                                    StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
                                    StrictMode.setThreadPolicy(policy);
                                    String resp = response.body().string();
                                    Log.d("Response1", resp);
                                    Log.d("Response2", response.toString());
                                    JSONObject jsonObject = new JSONObject(resp);
                                    if (jsonObject.getString("status").equalsIgnoreCase("1")) {
                                        exitAfterSubmitDialog();
                                    } else {
                                        Toast.makeText(LiveVerificationFormActivity.this, jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                                    }
                                    MyProgressDialog.hideDialog();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    MyProgressDialog.hideDialog();
                                    openSocketTimeoutDialog();
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                                MyProgressDialog.hideDialog();
                                openSocketTimeoutDialog();
                            }
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("SOP Error:" + e);
            MyProgressDialog.hideDialog();
            openSocketTimeoutDialog();
        }
    }

    private static String bodyToString(final RequestBody request){

        try {
            final RequestBody copy = request;
            final Buffer buffer = new Buffer();
            copy.writeTo(buffer);
            return buffer.readUtf8();
        } catch (final IOException e) {
            e.printStackTrace();
            return "an exception occured in bodyToString";
        }
    }

    public void openSocketTimeoutDialog() {
        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Unable to upload, Kindly retry.");
        alertDialog.setIcon(R.mipmap.ic_launcher);
        alertDialog.setPositiveButton("Retry", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                if (ConnectivityReceiver.isConnected()) {
                    try {
                        saveVerificationForm();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(LiveVerificationFormActivity.this, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        });

        alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        alertDialog.show();
    }

    public void exitAfterSubmitDialog() {
        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        alertDialog.setTitle("Success");
        alertDialog.setMessage("Physical verification form for this batch was submitted successfully.");
        alertDialog.setIcon(R.mipmap.ic_launcher);
        alertDialog.setPositiveButton("Okay", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
               onBackPressed();
            }
        });
        alertDialog.show();
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.home_image) {
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();
        try {
            if (id == R.id.home) {
                Intent intent = new Intent(getApplicationContext(), LiveImplementingPartnerVerificationActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            } else if (id == R.id.change_password) {
                openChangePassword();
            } else if (id == R.id.logout) {
                logoutHandler();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    public void openChangePassword() {
        final Dialog dialog = new Dialog(LiveVerificationFormActivity.this);
        // Include dialog.xml file
        dialog.requestWindowFeature(Window.FEATURE_OPTIONS_PANEL);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        dialog.setContentView(R.layout.change_password);
        dialog.setCancelable(true);

        dialog.show();
        old_password = (EditText) dialog.findViewById(R.id.user_name);
        input_password = (EditText) dialog.findViewById(R.id.input_password);
        input_password.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {

                //                if(!Validation.isValidPassword(editable.toString()))
                //                {
                //                    input_password.setError("Password should contain 1 small letter,1 special Characters ,1 Digit,1 capital letter.");
                //                }

            }
        });

        confirm_password = (EditText) dialog.findViewById(R.id.confirm_password);
        confirm_password.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {


            }
        });
        submit_password = (Button) dialog.findViewById(R.id.submit_password);
        old_password.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    // Toast.makeText(getApplicationContext(), "Got the focus", Toast.LENGTH_LONG).show();
                } else {
                    //Toast.makeText(getApplicationContext(), "Lost the focus", Toast.LENGTH_LONG).show();
                }
            }
        });
        /*close_change_password = (Button) dialog.findViewById(R.id.close_change_password);
        close_change_password.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
        dialog.dismiss();
        }
        });*/
        submit_password.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String email_text = old_password.getText().toString();
                String pass = input_password.getText().toString();
                String con_pass = confirm_password.getText().toString();
                // con_passs = md5(con_pass);


                if (ConnectivityReceiver.isConnected()) {

                    if (old_password.getText().toString().toString().equals("")) {
                        Toast.makeText(getApplicationContext(), "Please enter old password", Toast.LENGTH_SHORT).show();
                    } else if (input_password.getText().toString().toString().equals("")) {
                        Toast.makeText(getApplicationContext(), "Please enter new password", Toast.LENGTH_SHORT).show();
                    } else if (confirm_password.getText().toString().toString().equals("")) {
                        Toast.makeText(getApplicationContext(), "Please enter new confirm", Toast.LENGTH_SHORT).show();
                    } else if (email_text.contains(" ")) {
                        Toast.makeText(getApplicationContext(), "No Spaces Allowed !", Toast.LENGTH_SHORT).show();
                    }
                    if (!pass.equalsIgnoreCase(con_pass)) {
                        Toast.makeText(getApplicationContext(), "Password doesn't match with your Confirm Password !", Toast.LENGTH_SHORT).show();
                    } else {

                        changePasswordAPI(dialog);
                    }

                } else {

                    Toast.makeText(getApplicationContext(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }


            }
        });
    }

    private void changePasswordAPI(final Dialog dialog) {


        RequestQueue queue = Volley.newRequestQueue(getApplicationContext(), SSLTrustHelper.getTrustAllStack());

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CHANGE_PASSWORD, new Response.Listener<String>() {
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
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(getApplicationContext()));
                params.put("password", "" + old_password.getText().toString());
                params.put("new_password", "" + input_password.getText().toString());
                params.put("confirm_new_password", "" + confirm_password.getText().toString());
                Log.e("Password PARAM", "" + params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    public void logoutHandler() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to logout ?");
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                Intent i = new Intent(getApplicationContext(), Login_Separation.class);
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

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        showSnack(isConnected);
    }

    private void showSnack(boolean isConnected) {
        String message;
        int color;
        if (isConnected) {
            message = "Good! Connected to Internet";
            color = Color.WHITE;
        } else {
            message = "Sorry! Not connected to internet";
            color = Color.RED;
        }

        // Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tc_btn) {
            Intent mIntent = new Intent(this, LiveVerificationSignActivity.class);
            mIntent.putExtra("signee", "tc");
            startActivityForResult(mIntent, SIGN_REQUEST_CODE);
        } else if (id == R.id.vo_btn) {
            Intent mIntent = new Intent(this, LiveVerificationSignActivity.class);
            mIntent.putExtra("signee", "vo");
            startActivityForResult(mIntent, SIGN_REQUEST_CODE);
        } else if(id == R.id.submit_btn) {
            if(Common.isNetworkAvailable(this)) {
                validateForm();
            } else {
                Toast.makeText(this, "Please connect to the internet", Toast.LENGTH_LONG).show();
            }
        }

        else if(id == R.id.upload_batch_btn) {
            initCameraPermission(v);
        }
        else if( id == R.id.upload_classrom_btn){
            initCameraPermission(v);
        } else if (id == R.id.upload_lab_1) {
            initCameraPermission(v);
        } else if (id == R.id.upload_lab_2) {
            initCameraPermission(v);
        } else if (id == R.id.upload_visiting_officer) {
            initCameraPermission(v);
        } else if (id == R.id.upload_others) {
            initCameraPermission(v);
        }

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SIGN_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            String imgBase64 = data.getStringExtra("sign");
            String signee = data.getStringExtra("signee");

            //Log.e("Sign Base64", "Sign Base64 : " + imgBase64);

            long timeStamp = System.currentTimeMillis() / 1000;
            String currentTimeStamp = String.valueOf(timeStamp);
            boolean result = saveImage(imgBase64, "" + currentTimeStamp, signee) && createRequestBody(signee);

            if (result) {
                if (signee.equalsIgnoreCase("tc")) {
                    tcSignIV.setImageBitmap(getBitMap(imgBase64));
                    tcSignIV.setVisibility(View.VISIBLE);
                    tcBtn.setText("CLICK HERE TO CHANGE SIGN");
                } else {
                    voSignIV.setImageBitmap(getBitMap(imgBase64));
                    voSignIV.setVisibility(View.VISIBLE);
                    voBtn.setText("CLICK HERE TO CHANGE SIGN");
                }
            } else {
                Toast.makeText(this, "Signature could not be captured. Please try again.", Toast.LENGTH_LONG).show();
            }
        }

        else if (resultCode == Activity.RESULT_OK) {
            String realPath = null;
            if (requestCode == REQUEST_CAMERA
                    || requestCode == REQUEST_CLASSROOM_CAMERA
                    || requestCode == REQUEST_LAB1_CAMERA
                    || requestCode == REQUEST_LAB2_CAMERA
                    || requestCode == REQUEST_VISITING_OFFICER_CAMERA
                    || requestCode == REQUEST_OTHERS_CAMERA) {

                try {
                    File imageFile = createFileFromUri(selectedImageUri);

                    // NOW you have a real path
                    String realPath1 = imageFile.getAbsolutePath();

                    // Optional compression
                    realPath = CompressImage.compressImage(realPath1);

                } catch (Exception e) {
                    realPath = selectedImageUri.getPath();
                    e.printStackTrace();
                }
            }

            else if (requestCode == REQUEST_GALLERY) {
                selectedImageUri = data.getData();
                if (Build.VERSION.SDK_INT < 11) {
                    realPath = RealPathUtil.getRealPathFromURI_BelowAPI11(this, data.getData());
                } else if (Build.VERSION.SDK_INT < 19) {
                    realPath = RealPathUtil.getRealPathFromURI_API11to18(this, data.getData());
                } else {
                    realPath = RealPathUtil.getRealPathFromURI_API19(this, data.getData());
                }
                Log.d(TAG, "real path: " + realPath);
            }

            boolean success = false;
            if(realPath != null) {
                File file = new File(realPath);
                if (requestCode == REQUEST_CAMERA) {

                    batchFile = file;

                } else if (requestCode == REQUEST_CLASSROOM_CAMERA) {

                    classroomFile = file;

                } else if (requestCode == REQUEST_LAB1_CAMERA) {

                    lab1File = file;

                } else if (requestCode == REQUEST_LAB2_CAMERA) {

                    lab2File = file;

                } else if (requestCode == REQUEST_VISITING_OFFICER_CAMERA) {

                    visitingOfficerFile = file;

                } else if (requestCode == REQUEST_OTHERS_CAMERA) {

                    othersFile = file;
                }

                if(requestCode == REQUEST_CAMERA && file.exists() && createRequestBody("batch")) {
                    success = true;
                    Bitmap myBitmap = BitmapFactory.decodeFile(file.getAbsolutePath());

                    setCapturedImage(batchImageView,uploadBatchImageButton,myBitmap);
                }

                else if(requestCode== REQUEST_CLASSROOM_CAMERA && file.exists() && createRequestBody("classroom")){
                    success = true;
                    Bitmap myBitmap = BitmapFactory.decodeFile(file.getAbsolutePath());

                    setCapturedImage(classroomImageView, uploadClassroomImageButton,myBitmap);

                } else if (requestCode == REQUEST_LAB1_CAMERA && file.exists() && createRequestBody("lab_one")) {
                    success = true;
                    Bitmap myBitmap = BitmapFactory.decodeFile(file.getAbsolutePath());

                    setCapturedImage(lab1ImageView, uploadLab1ImageButton, myBitmap);

                } else if (requestCode == REQUEST_LAB2_CAMERA && file.exists() && createRequestBody("lab_two")) {
                    success = true;
                    Bitmap myBitmap = BitmapFactory.decodeFile(file.getAbsolutePath());

                    setCapturedImage(lab2ImageView, uploadLab2ImageButton, myBitmap);

                } else if (requestCode == REQUEST_VISITING_OFFICER_CAMERA && file.exists() && createRequestBody("visiting_officer")) {
                    success = true;
                    Bitmap myBitmap = BitmapFactory.decodeFile(file.getAbsolutePath());

                    setCapturedImage(visitingOfficerImageView, uploadVisitingOfficerImageButton, myBitmap);

                } else if (requestCode == REQUEST_OTHERS_CAMERA && file.exists() && createRequestBody("others")) {
                    success = true;
                    Bitmap myBitmap = BitmapFactory.decodeFile(file.getAbsolutePath());

                    setCapturedImage(othersImageView, uploadOthersImageButton, myBitmap);

                }


                Log.e(TAG, "File: " + file.exists());
                Log.e(TAG, "image path: " + realPath);
            }



            Log.e(TAG, "File upload status: " + (success ? "Success" : "Failed"));
            Toast.makeText(LiveVerificationFormActivity.this, "Image capture status: " + (success ? "Success" : "Failed"), Toast.LENGTH_LONG).show();
        }
    }

    private File createFileFromUri(Uri uri) throws IOException {

        InputStream inputStream = getContentResolver().openInputStream(uri);

        File dir = new File(getFilesDir(), "camera_images");
        if (!dir.exists()) dir.mkdirs();

        File file = new File(dir, "IMG_" + System.currentTimeMillis() + ".jpg");

        OutputStream outputStream = new FileOutputStream(file);

        byte[] buffer = new byte[4096];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }

        outputStream.flush();
        outputStream.close();
        inputStream.close();

        return file;
    }

    private void setCapturedImage(ImageView imageView, Button uploadImageButton, Bitmap bitmap) {
        imageView.setImageBitmap(bitmap);
        imageView.setVisibility(View.VISIBLE);
        uploadImageButton.setText("Update");
    }

    public Bitmap getBitMap(String encodedString) {
        try {
            byte[] decodedString = Base64.decode(encodedString, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            return bitmap;
        } catch (Exception e) {
            e.getMessage();
            return null;
        }
    }

    private boolean saveImage(String Image, String photo_id, String signee) {
        try {
            byte[] imageBytes = Base64.decode(Image, Base64.DEFAULT);
            InputStream is = new ByteArrayInputStream(imageBytes);
            Bitmap image = BitmapFactory.decodeStream(is);

            File mediaStorageDir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES), "Samarth");
            if (!mediaStorageDir.exists()) {
                if (!mediaStorageDir.mkdirs()) {
                    return false;
                }
            }

            String mFilePath = mediaStorageDir.getPath() + File.separator + "IMG_" + photo_id + ".png";
            File file = new File(mFilePath);

            FileOutputStream stream = new FileOutputStream(file);


            if (!file.exists()) {
                file.createNewFile();
            }

            Log.e("file", file.getAbsolutePath());
            image.compress(Bitmap.CompressFormat.PNG, 100, stream);
            is.close();
            image.recycle();
            stream.flush();
            stream.close();

            if (signee.equalsIgnoreCase("tc")) {
                tcSignatureFile = file;
            } else {
                voSignatureFile = file;
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean createRequestBody(String signee) {
        try {
            if (signee.equalsIgnoreCase("tc")) {
                File file = tcSignatureFile;
                String contentType = file.toURL().openConnection().getContentType();
                tcFileBody = RequestBody.create(MediaType.parse(contentType), file);
                tcFilename = "file_" + System.currentTimeMillis() / 1000L;
            } else if(signee.equalsIgnoreCase("vo")) {
                File file = voSignatureFile;
                String contentType = file.toURL().openConnection().getContentType();
                voFileBody = RequestBody.create(MediaType.parse(contentType), file);
                voFilename = "file_" + System.currentTimeMillis() / 1000L;
            } else if(signee.equalsIgnoreCase("batch")){
                File file = batchFile;
                String contentType = file.toURL().openConnection().getContentType();
                batchFileBody = RequestBody.create(MediaType.parse(contentType), file);
                batchFilename = "file_" + System.currentTimeMillis() / 1000L;
            } else if(signee.equalsIgnoreCase("classroom")){
                File file = classroomFile;
                String contentType = file.toURL().openConnection().getContentType();
                classroomFileBody = RequestBody.create(MediaType.parse(contentType), file);
                classroomFilename = "file_" + System.currentTimeMillis() / 1000L;
            } else if (signee.equalsIgnoreCase("lab_one")) {

                File file = lab1File;
                String contentType = file.toURL().openConnection().getContentType();
                lab1FileBody = RequestBody.create(MediaType.parse(contentType), file);
                lab1Filename = "file_" + System.currentTimeMillis() / 1000L;

            } else if (signee.equalsIgnoreCase("lab_two")) {

                File file = lab2File;
                String contentType = file.toURL().openConnection().getContentType();
                lab2FileBody = RequestBody.create(MediaType.parse(contentType), file);
                lab2Filename = "file_" + System.currentTimeMillis() / 1000L;

            } else if (signee.equalsIgnoreCase("visiting_officer")) {

                File file = visitingOfficerFile;
                String contentType = file.toURL().openConnection().getContentType();
                visitingOfficerFileBody =
                        RequestBody.create(MediaType.parse(contentType), file);
                visitingOfficerFilename = "file_" + System.currentTimeMillis() / 1000L;

            } else if (signee.equalsIgnoreCase("others")) {

                File file = othersFile;
                String contentType = file.toURL().openConnection().getContentType();
                othersFileBody = RequestBody.create(MediaType.parse(contentType), file);
                othersFilename = "file_" + System.currentTimeMillis() / 1000L;
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void batchImageUploadDialog() {
        final CharSequence[] items = {"Take Photo"};
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to upload image?");
        alertDialog.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

               // initCameraPermission();
            }
        });

        alertDialog.setNegativeButton("No", new DialogInterface.OnClickListener() {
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

    @TargetApi(Build.VERSION_CODES.M)
    private void initCameraPermission(View view) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                Toast.makeText(this, "Permission to use Camera", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Camera permission is required.", Toast.LENGTH_LONG).show();
            }
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } /*else if (
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                                != PackageManager.PERMISSION_GRANTED)

                        ||

                        (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                                        != PackageManager.PERMISSION_GRANTED)
        ) {

            String permission;
            String message;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permission = Manifest.permission.READ_MEDIA_IMAGES;
                message = "Permission required to access images";
            } else {
                permission = Manifest.permission.READ_EXTERNAL_STORAGE;
                message = "Permission required to access storage";
            }

            if (shouldShowRequestPermissionRationale(permission)) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }

            requestPermissions(new String[]{permission}, REQUEST_STORAGE_PERMISSION);
        }*/ else {
            if(view == uploadBatchImageButton) {
                initCameraIntent(view);
            }
            else if(view == uploadClassroomImageButton){
                initCameraIntent(view);
            } else if (view == uploadLab1ImageButton) {
                initCameraIntent(view);
            } else if (view == uploadLab2ImageButton) {
                initCameraIntent(view);
            } else if (view == uploadVisitingOfficerImageButton) {
                initCameraIntent(view);
            } else if (view == uploadOthersImageButton) {
                initCameraIntent(view);
            }
        }
    }

    private void initCameraIntent(View view) {

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        File dir = new File(getCacheDir(), "camera");
        if (!dir.exists()) dir.mkdirs();

        File imageFile = new File(
                dir,
                "IMG_" + System.currentTimeMillis() + ".jpg"
        );

        selectedImageUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider", // MUST MATCH MANIFEST
                imageFile
        );

        intent.putExtra(MediaStore.EXTRA_OUTPUT, selectedImageUri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

        if (view == uploadBatchImageButton) {
            startActivityForResult(intent, REQUEST_CAMERA);
        } else if (view == uploadClassroomImageButton) {
            startActivityForResult(intent, REQUEST_CLASSROOM_CAMERA);
        } else if (view == uploadLab1ImageButton) {
            startActivityForResult(intent, REQUEST_LAB1_CAMERA);
        } else if (view == uploadLab2ImageButton) {
            startActivityForResult(intent, REQUEST_LAB2_CAMERA);
        } else if (view == uploadVisitingOfficerImageButton) {
            startActivityForResult(intent, REQUEST_VISITING_OFFICER_CAMERA);
        } else if (view == uploadOthersImageButton) {
            startActivityForResult(intent, REQUEST_OTHERS_CAMERA);
        }
    }

   /* private void initCameraIntent(View view) {
            intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            File file = getOutputMediaFile();
            selectedImageUri = Uri.fromFile(file);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, selectedImageUri);
            StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
            StrictMode.setVmPolicy(builder.build());

            if (view == uploadBatchImageButton) {
                startActivityForResult(intent, REQUEST_CAMERA);
            } else if (view == uploadClassroomImageButton) {
                startActivityForResult(intent, REQUEST_CLASSROOM_CAMERA);
            } else if (view == uploadLab1ImageButton) {
                startActivityForResult(intent, REQUEST_LAB1_CAMERA);
            } else if (view == uploadLab2ImageButton) {
                startActivityForResult(intent, REQUEST_LAB2_CAMERA);
            }else if (view == uploadVisitingOfficerImageButton) {
                startActivityForResult(intent, REQUEST_VISITING_OFFICER_CAMERA);
            } else if (view == uploadOthersImageButton) {
                startActivityForResult(intent, REQUEST_OTHERS_CAMERA);
            }
        //}
    }*/

    private File getOutputMediaFile() {
        File mediaStorageDir = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES), getResources().getString(R.string.app_name)
        );
        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                return null;
            }
        }
        String timeStamp = new SimpleDateFormat("yyyyHHdd_HHmmss").format(new Date());
        File mediaFile;

        mediaFile = new File(mediaStorageDir.getPath() + File.separator + "IMG_" + timeStamp + ".png");

        return mediaFile;
    }


}