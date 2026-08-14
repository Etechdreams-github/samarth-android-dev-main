package com.samarth.textile_sector.Activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.samarth.textile_sector.Adapter.LabMachineImageAdapter;
import com.samarth.textile_sector.Adapter.LabMachineVerifyImageAdapter;
import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.GPSTracker;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Fragment.Lab_Room_Fragment;
import com.samarth.textile_sector.Fragment.Lab_Veryfy_Image_Fragment;
import com.samarth.textile_sector.Model.CompressImage;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.CourseSpinnerModel;
import com.samarth.textile_sector.Model.ImageModel;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.helper.ImageUtils;
import com.samarth.textile_sector.helper.RealPathUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import com.samarth.textile_sector.Common.Utilities;

public class Lab_machine_image_activity extends AppCompatActivity implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {

    View view;
    RecyclerView verify_image_recycle_list;
    public static ArrayList<ImageModel> VeififyInfrastructureList;
    ArrayList<String> InfrastructureList;
    String image_path;
    LabMachineImageAdapter adapter;
    LabMachineVerifyImageAdapter adapter_verify;
    int image_id = 0;

    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_GALLERY = 1002;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    Uri selectedImageUri;
    Toolbar toolbar;
    String realPath, realPath1;
    ProgressDialog progress;
    Session session;
    GPSTracker gpsTracker;
    private static final String TAG = TrainingCenter.class.getSimpleName();
    int mNoOfColumns;
    private final CharSequence[] items = {"Take Photo"};
    ImageView classroom_lab_image_upload;
    Bundle bundle;
    String Course, Course_image_type, Course_image_path;
    ArrayList<CourseSpinnerModel> Classroom_Image_list;
    ArrayList<CourseSpinnerModel> Verify_Classroom_Image_list;
    String Image_type;
    int isSubmitted = 0;
    TextView toolbar_tittle;
    public static String Course_name = "",machineID="";
    String machine_id = "";

    public static Lab_Veryfy_Image_Fragment newInstance() {
        Lab_Veryfy_Image_Fragment fragment = new Lab_Veryfy_Image_Fragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lab_classroom_lab_image_activity);
        toolbar = (Toolbar) findViewById(R.id.toolbar_layout);
        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        InfrastructureList = new ArrayList<>();
        VeififyInfrastructureList = new ArrayList<>();
        Classroom_Image_list = new ArrayList<>();
        Verify_Classroom_Image_list = new ArrayList<>();
        progress = new ProgressDialog(Lab_machine_image_activity.this);
        session = new Session(Lab_machine_image_activity.this);
        Course = getIntent().getExtras().getString("Course_type");
        Course_name = getIntent().getExtras().getString("Course_name");
        machineID = getIntent().getExtras().getString("machine_id");
        toolbar_tittle.setText(getIntent().getExtras().getString("machine_name"));
       /* Classroom_Image_list = (ArrayList<CourseSpinnerModel>) bundle.getSerializable("Classroom_Image");
        Verify_Classroom_Image_list = (ArrayList<CourseSpinnerModel>)bundle.getSerializable("Classroom_Image_verify");*/
        getFields();
        classroom_lab_image_upload.setOnClickListener(this);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        machine_id = (getIntent().getExtras().getString("machine_id"));
    }


    private void getFields() {
        // isSubmitted=bundle.getInt("isSubmitted");
        isSubmitted = getIntent().getExtras().getInt("isSubmitted");
        mNoOfColumns = ImageUtils.calculateNoOfColumns(Lab_machine_image_activity.this);
        // image_recycle_list = (RecyclerView) view.findViewById(R.id.image_recycle_list);
        verify_image_recycle_list = (RecyclerView) findViewById(R.id.verify_image_recycle_list);
        Log.e("User Detail", "" + session.getUserID() + "," + session.getORGID() + "," + session.getCenterID() + "," + session.getCourseId() + "," + session.getRoomId() + "," + session.getDeviceId(Lab_machine_image_activity.this));
        add_Verify_adapter();
        add_adapter();

        GridLayoutManager image_recycle_manager = new GridLayoutManager(Lab_machine_image_activity.this, mNoOfColumns);
        //image_recycle_list.setLayoutManager(image_recycle_manager);
        GridLayoutManager Verify_image_recycle_manager = new GridLayoutManager(Lab_machine_image_activity.this, 4);
        verify_image_recycle_list.setLayoutManager(Verify_image_recycle_manager);
        classroom_lab_image_upload = (ImageView) findViewById(R.id.classroom_lab_image_upload);
        Classroom_Image_list = Lab_Room_Fragment.image_classroom;
        Verify_Classroom_Image_list = new ArrayList<>();
        for (int i = 0; i < Classroom_Image_list.size(); i++) {
            Image_type = Classroom_Image_list.get(i).getImageType();
            image_path = CommonUrl.IMAGE_URL + Classroom_Image_list.get(i).getImage_path() + Classroom_Image_list.get(i).getImage();
            Course_image_path = Classroom_Image_list.get(i).getImage_path();
            Log.e(Course + "_Image", Course_image_path);
            InfrastructureList.add(image_path);
        }
        add_adapter();
        if (ConnectivityReceiver.isConnected()) {
            getRoomVerifyImages();
        } else {
            Toast.makeText(getApplicationContext(), "Please Check your internet connection", Toast.LENGTH_SHORT).show();
        }


    }

    private void getRoomVerifyImages() {

        MyProgressDialog.showDialog(Lab_machine_image_activity.this);
        RequestQueue queue = Volley.newRequestQueue(Lab_machine_image_activity.this);
        queue.getCache().clear();
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.GET_IMAGE,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        MyProgressDialog.hideDialog();
                        Log.e("ThreeReports", "" + response);
                        JSONObject jsonObject = null;
                        try {
                            jsonObject = new JSONObject(response);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        try {
                            if (jsonObject.getString("status").equalsIgnoreCase("success")) {
                                VeififyInfrastructureList.clear(); // neeraj added : clearing list before loading
                                JSONObject jObj = jsonObject.getJSONObject("data");
                                JSONObject jObjs = jObj.getJSONObject("MachineDetail");
                                JSONArray jArray = jObjs.getJSONArray("MachineImageDetail");
                                for (int i = 0; i < jArray.length(); i++) {
                                    JSONObject jsonObject1 = jArray.getJSONObject(i);
                                    image_path = CommonUrl.IMAGE_URL + jsonObject1.getString("image_path") + jsonObject1.getString("image_name");
                                    Log.e(Course + "_Verify_Image", image_path);
                                    ImageModel imageModel = new ImageModel();
                                    imageModel.setId(jsonObject1.getString("id"));
                                    if (!jsonObject1.getString("image_name").equalsIgnoreCase("")) {
                                        imageModel.setImagePath(image_path);
                                    } else {
                                        imageModel.setImagePath("");
                                    }
                                    VeififyInfrastructureList.add(imageModel);
                                }
                                add_Verify_adapter();
                            } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                                // Toast.makeText(Lab_machine_image_activity, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", session.getUserID());
                params.put("device_id", session.getDeviceId(Lab_machine_image_activity.this));
                params.put("pia_id", session.getORGID());
                params.put("tc_id", session.getCenterID());
                params.put("course_id", session.getCourseId());
                params.put("room_id", session.getRoomId());
                params.put("machine_id", machine_id);

                Log.e("PARAM_MACHINE", "" + params.toString());
                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }

    private void add_Verify_adapter() {
        Log.e("verify Infra", "" + VeififyInfrastructureList.size());
        adapter_verify = new LabMachineVerifyImageAdapter(Lab_machine_image_activity.this, VeififyInfrastructureList, "Delete", isSubmitted);
        verify_image_recycle_list.setAdapter(adapter_verify);
        adapter_verify.notifyDataSetChanged();

    }

    private void add_adapter() {
        Log.e("InfrastructureList", "" + InfrastructureList.size());
        adapter = new LabMachineImageAdapter(Lab_machine_image_activity.this, InfrastructureList, "NoDelete");
        //image_recycle_list.setAdapter(adapter);
        adapter.notifyDataSetChanged();

    }

    private boolean getLocation() {
        gpsTracker = new GPSTracker(Lab_machine_image_activity.this);
        if (gpsTracker.canGetLocation()) {
            return true;
        } else {

            gpsTracker.showSettingsAlert();
            return false;
        }
    }

    @Override
    public void onClick(View view) {

        if (view.getId() == R.id.classroom_lab_image_upload) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(Lab_machine_image_activity.this)) {
                    classroom_lab_image_upload.setTag(R.id.classroom_lab_image_upload);
                    if (VeififyInfrastructureList.size() < 4)
                        openFileChooserDialog();
                    else
                        Toast.makeText(Lab_machine_image_activity.this, R.string.toast_upload_images, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(Lab_machine_image_activity.this, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void openFileChooserDialog() {
        alertDialog();

    }

    public void alertDialog() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(Lab_machine_image_activity.this);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to upload image ?");
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                AlertDialog.Builder builder = new AlertDialog.Builder(Lab_machine_image_activity.this);
                builder.setTitle("Add Picture");
                builder.setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which) {
                            case 0:
                                initCameraPermission();
                                break;
                            case 1:
                                initGalleryIntent();
                                break;
                            default:
                        }
                    }
                });
                builder.show();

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

    @TargetApi(Build.VERSION_CODES.M)
    private void initCameraPermission() {
        if (ContextCompat.checkSelfPermission(Lab_machine_image_activity.this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                Toast.makeText(Lab_machine_image_activity.this, "Permission to use Camera", Toast.LENGTH_SHORT).show();
            }
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } else {
            initCameraIntent();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length == 1 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initCameraIntent();
            } else {
                Toast.makeText(Lab_machine_image_activity.this, "Permission denied by user", Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    private void initGalleryIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, REQUEST_GALLERY);
    }

    private void initCameraIntent() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediafile(1);
        if (file != null) {
            realPath1 = file.getAbsolutePath();
            selectedImageUri = androidx.core.content.FileProvider.getUriForFile(
                    Lab_machine_image_activity.this,
                    getApplicationContext().getPackageName() + ".fileprovider",
                    file);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, selectedImageUri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(intent, REQUEST_CAMERA);
        }
    }

    private File getOutputMediafile(int type) {
        File mediaStorageDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), getResources().getString(R.string.app_name));
        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                return null;
            }
        }
        String timeStamp = new SimpleDateFormat("yyyyHHdd_HHmmss").format(new Date());
        File mediaFile;
        if (type == 1) {
            mediaFile = new File(mediaStorageDir.getPath() + File.separator + "IMG_" + timeStamp + ".png");
        } else {
            return null;
        }
        return mediaFile;
    }


    @Override
    @SuppressLint("NewApi")
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_CAMERA) {
                try {
                    // realPath1 is already set in initCameraIntent
                    realPath = CompressImage.compressImage(realPath1);
                } catch (Exception e) {
                    realPath = realPath1;
                    e.printStackTrace();
                }

            } else if (requestCode == REQUEST_GALLERY) {
                selectedImageUri = data.getData();
                if (Build.VERSION.SDK_INT < 11) {
                    realPath = RealPathUtil.getRealPathFromURI_BelowAPI11(Lab_machine_image_activity.this, data.getData());
                } else if (Build.VERSION.SDK_INT < 19) {
                    realPath = RealPathUtil.getRealPathFromURI_API11to18(Lab_machine_image_activity.this, data.getData());
                } else {
                    realPath = RealPathUtil.getRealPathFromURI_API19(Lab_machine_image_activity.this, data.getData());
                }
                Log.d(TAG, "real path: " + realPath);
            }


            Log.e(TAG, "image 3: " + realPath);
            if ((Integer) classroom_lab_image_upload.getTag() == R.id.classroom_lab_image_upload) {
                // area_image.setImageBitmap(mBitmap);

                classroom_lab_image_upload.setVisibility(View.VISIBLE);


                try {
                    if (ConnectivityReceiver.isConnected()) {
                        setVerificationData("Machine", realPath, Image_type, Course_image_path);
                    } else {
                        Toast.makeText(Lab_machine_image_activity.this, "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }
    }

    public void openSocketTimeoutDialog(final Context context, final String Course, final String realPath, final String Image_type, final String Course_image_path) {

        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Unable to upload, Kindly retry.");
        alertDialog.setIcon(R.mipmap.ic_launcher);


//        if(Common.responseMessage.equalsIgnoreCase("")){
//
//        }else{
//
//        }

        alertDialog.setPositiveButton("Retry", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                if (ConnectivityReceiver.isConnected()) {

                    try {
                        setVerificationData(Course, realPath, Image_type, Course_image_path);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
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

    private void setVerificationData(final String courseNmae, final String realPath, final String course_image_type, final String course_image_path) throws Exception {
        if (Common.getLocationPermission(Lab_machine_image_activity.this)) {
            getLocation();
        }
        try {
            MyProgressDialog.showDialog(Lab_machine_image_activity.this);
            File file = new File(realPath);
            String contentType = file.toURL().openConnection().getContentType();
            RequestBody fileBody = RequestBody.create(MediaType.parse(contentType), file);
            final String filename = "file_" + System.currentTimeMillis() / 1000L;
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("verified_by", session.getUserID())
                    .addFormDataPart("device_id", session.getDeviceId(Lab_machine_image_activity.this))
                    .addFormDataPart("tc_id", "" + session.getCenterID())
                    .addFormDataPart("pia_id", "" + session.getORGID())
                    .addFormDataPart("course_id", "" + session.getCourseId())
                    .addFormDataPart("room_id", "" + session.getRoomId())
                    .addFormDataPart("room_type", courseNmae)
                    .addFormDataPart("machine_id", "" + machine_id)
                    .addFormDataPart("latitude", "" + gpsTracker.getLatitude())
                    .addFormDataPart("longitude", "" + gpsTracker.getLongitude())
                    .addFormDataPart("image_name", filename + ".jpg", fileBody)
                    .build();
            Log.e("PARAM_IMAGE", "" + requestBody.toString());
            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(CommonUrl.LAB_IMAGE_UPLOAD)
                    .post(requestBody)
                    .build();

            OkHttpClient okHttpClient = MyApplication.getOkHttpClient();
            okHttpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, final IOException e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            MyProgressDialog.hideDialog();
                            openSocketTimeoutDialog(Lab_machine_image_activity.this, courseNmae, realPath, course_image_type, course_image_path);
                        }
                    });
                }

                @Override
                public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                Log.e("RESPONSE CLASSROOM", "" + response.toString());
                                try {
                                    String resp = Utilities.cleanJson(response.body().string());
                                    JSONObject jsonObject = new JSONObject(resp);
                                    if (jsonObject.getString("status").equalsIgnoreCase("Data save successfully")) {
                                        Log.e("RESPONSE", "" + response.toString());
                                        image_id = jsonObject.getInt("image_id");
                                        ImageModel model = new ImageModel();
                                        model.setId("" + image_id);
                                        model.setImagePath(realPath);
                                        VeififyInfrastructureList.add(model);
                                        Toast.makeText(Lab_machine_image_activity.this, " Image save successfully", Toast.LENGTH_SHORT).show(); // neeraj
                                    } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                                        Toast.makeText(Lab_machine_image_activity.this, " Failed: " + jsonObject.getString("message"), Toast.LENGTH_SHORT).show(); // neeraj
                                        // Toast.makeText(Lab_machine_image_activity, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                                add_Verify_adapter();
                                MyProgressDialog.hideDialog();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                        }
                    });
                }
            });
        } catch (Exception e) {
            MyProgressDialog.hideDialog();
            e.printStackTrace();
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {

    }


    @Override
    public void onBackPressed() {
        Common.machineImageCount = VeififyInfrastructureList.size();
        setResult(RESULT_OK,new Intent());
        super.onBackPressed();
    }
}
