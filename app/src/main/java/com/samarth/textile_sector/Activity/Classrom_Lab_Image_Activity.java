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
import com.samarth.textile_sector.Adapter.ClassroomImageAdapter;
import com.samarth.textile_sector.Adapter.ClassroomVeifyImageAdapter;
import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.GPSTracker;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.Fragment.ClassRoomFragment;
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

public class Classrom_Lab_Image_Activity extends AppCompatActivity implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {

    View view;
    RecyclerView verify_image_recycle_list, image_recycle_list;
    ArrayList<String> InfrastructureList;
    public static ArrayList<ImageModel> VeififyInfrastructureList;
    String image_path;
    ClassroomImageAdapter adapter;
    ClassroomVeifyImageAdapter adapter_verify;
    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_GALLERY = 1002;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    Uri selectedImageUri;
    Toolbar toolbar;
    String realPath, realPath1;
    ProgressDialog progress;
    Session session;
    GPSTracker gpsTracker;
    int image_id = 0;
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
    int totalImages = 0;
    Intent i;
    TextView toolbar_tittle;
    public static String Course_name = "";


    public static Classrom_Lab_Image_Activity newInstance() {
        Classrom_Lab_Image_Activity fragment = new Classrom_Lab_Image_Activity();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.class_room_lab_image_activity);
        toolbar = (Toolbar) findViewById(R.id.toolbar_layout);
        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        InfrastructureList = new ArrayList<>();
        VeififyInfrastructureList = new ArrayList<>();
        Classroom_Image_list = new ArrayList<>();
        Verify_Classroom_Image_list = new ArrayList<>();
        progress = new ProgressDialog(Classrom_Lab_Image_Activity.this);
        session = new Session(Classrom_Lab_Image_Activity.this);
        try {
            Course = getIntent().getExtras().getString("Course_type");
            Course_name = getIntent().getExtras().getString("Course_name");
            toolbar_tittle.setText(getIntent().getExtras().getString("Course_name"));
        } catch (NullPointerException e) {

        }
        getFields();
        classroom_lab_image_upload.setOnClickListener(this);


        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

    }


    private void getFields() {
        // isSubmitted = bundle.getInt("isSubmitted");
        try {
            isSubmitted = getIntent().getExtras().getInt("isSubmitted");
        } catch (NullPointerException e) {

        }
        mNoOfColumns = ImageUtils.calculateNoOfColumns(Classrom_Lab_Image_Activity.this);
        image_recycle_list = (RecyclerView) findViewById(R.id.image_recycle_list);
        verify_image_recycle_list = (RecyclerView) findViewById(R.id.verify_image_recycle_list);
        Log.e("User Detail", "" + session.getUserID() + "," + session.getORGID() + "," + session.getCenterID() + "," + session.getCourseId() + "," + session.getRoomId() + "," + session.getDeviceId(Classrom_Lab_Image_Activity.this));
        add_Verify_adapter();
        add_adapter();

        GridLayoutManager image_recycle_manager = new GridLayoutManager(Classrom_Lab_Image_Activity.this, mNoOfColumns);
        image_recycle_list.setLayoutManager(image_recycle_manager);

        GridLayoutManager Verify_image_recycle_manager = new GridLayoutManager(Classrom_Lab_Image_Activity.this, mNoOfColumns);
        verify_image_recycle_list.setLayoutManager(Verify_image_recycle_manager);
        classroom_lab_image_upload = (ImageView) findViewById(R.id.classroom_lab_image_upload);
        Classroom_Image_list = ClassRoomFragment.image_classroom;
        Verify_Classroom_Image_list = new ArrayList<>();
        try {
            for (int i = 0; i < Classroom_Image_list.size(); i++) {
                Image_type = Classroom_Image_list.get(i).getImageType();
                image_path = CommonUrl.IMAGE_URL + Classroom_Image_list.get(i).getImage_path() + Classroom_Image_list.get(i).getImage();
                Course_image_path = Classroom_Image_list.get(i).getImage_path();
                Log.e(Course + "_Image", Course_image_path);
                InfrastructureList.add(image_path);
            }
            add_adapter();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (ConnectivityReceiver.isConnected()) {
            getRoomVerifyImages();
        } else {
            Toast.makeText(getApplicationContext(), "Please Check your internet connection", Toast.LENGTH_SHORT).show();
        }

    }

    private void getRoomVerifyImages() {
        MyProgressDialog.showDialog(Classrom_Lab_Image_Activity.this);
        RequestQueue queue = Volley.newRequestQueue(Classrom_Lab_Image_Activity.this);

        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.GETROOMIMAGES,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        MyProgressDialog.hideDialog();

                        Log.e("GETROOMIMAGES RESPONSE", response);
                        Utilities.showLog(response);

                        JSONObject jsonObject = null;
                        try {
                            if (response != null) {
                                int jsonStart = response.indexOf("{");
                                if (jsonStart != -1) {
                                    String jsonPart = response.substring(jsonStart);
                                    jsonObject = new JSONObject(jsonPart);
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        try {
                            if (jsonObject != null && jsonObject.optString("status").equalsIgnoreCase("success")) {

                                JSONObject jObj = jsonObject.getJSONObject("data");
                                JSONArray jArray = jObj.getJSONArray("ImageDetail");

                                VeififyInfrastructureList.clear();

                                for (int i = 0; i < jArray.length(); i++) {

                                    JSONObject jsonObject1 = jArray.getJSONObject(i);

                                    image_path = CommonUrl.IMAGE_URL
                                            + jsonObject1.getString("image_path")
                                            + jsonObject1.getString("image_name");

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

                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        MyProgressDialog.hideDialog();
                        Utilities.handleVolleyError(Classrom_Lab_Image_Activity.this, error);
                        Utilities.showLog(error.toString());

                    }
                }) {

            @Override
            protected Map<String, String> getParams() throws AuthFailureError {

                HashMap<String, String> params = new HashMap<>();

                params.put("user_id", session.getUserID());
                params.put("device_id", session.getDeviceId(Classrom_Lab_Image_Activity.this));
                params.put("pia_id", session.getORGID());
                params.put("tc_id", session.getCenterID());
                params.put("course_id", session.getCourseId());
                params.put("room_id", session.getRoomId());
                params.put("room_type", Course);

                Log.e("GETROOMIMAGES PARAM", "" + params);

                return params;
            }
        };

        postRequest.setRetryPolicy(new DefaultRetryPolicy(
                20000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        queue.add(postRequest);
    }

    private void add_Verify_adapter() {
        Log.e("verify Infra", "" + VeififyInfrastructureList.size());
        adapter_verify = new ClassroomVeifyImageAdapter(Classrom_Lab_Image_Activity.this, VeififyInfrastructureList, "Delete", Course, isSubmitted);
        verify_image_recycle_list.setAdapter(adapter_verify);
        adapter_verify.notifyDataSetChanged();

    }

    private void add_adapter() {
        Log.e("InfrastructureList", "" + InfrastructureList.size());
        adapter = new ClassroomImageAdapter(Classrom_Lab_Image_Activity.this, InfrastructureList, "NoDelete");
        image_recycle_list.setAdapter(adapter);
        adapter.notifyDataSetChanged();

    }

    private boolean getLocation() {
        gpsTracker = new GPSTracker(Classrom_Lab_Image_Activity.this);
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
                if (Common.isNetworkAvailable(Classrom_Lab_Image_Activity.this)) {

                    classroom_lab_image_upload.setTag(R.id.classroom_lab_image_upload);
                    if (VeififyInfrastructureList.size() < 4)
                        openFileChooserDialog();
                    else
                        Toast.makeText(Classrom_Lab_Image_Activity.this, R.string.toast_upload_images, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(Classrom_Lab_Image_Activity.this, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void openFileChooserDialog() {
        alertDialog();

    }

    public void alertDialog() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(Classrom_Lab_Image_Activity.this);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to upload image ?");
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                AlertDialog.Builder builder = new AlertDialog.Builder(Classrom_Lab_Image_Activity.this);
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
        if (ContextCompat.checkSelfPermission(Classrom_Lab_Image_Activity.this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                Toast.makeText(Classrom_Lab_Image_Activity.this, "Permission to use Camera", Toast.LENGTH_SHORT).show();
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
                Toast.makeText(Classrom_Lab_Image_Activity.this, "Permission denied by user", Toast.LENGTH_SHORT).show();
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
                    Classrom_Lab_Image_Activity.this,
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

                Log.e("CAMERA_URI", "" + selectedImageUri);

                try {
                    // realPath1 is already set in initCameraIntent
                    String compressPath = CompressImage.compressImage(realPath1);

                    if (compressPath == null || compressPath.isEmpty()) {
                        realPath = realPath1;
                    } else {
                        realPath = compressPath;
                    }

                } catch (Exception e) {

                    e.printStackTrace();

                    realPath = selectedImageUri.getPath();

                    Log.e("CATCH_PATH", "" + realPath);
                }
            } else if (requestCode == REQUEST_GALLERY) {
                selectedImageUri = data.getData();
                if (Build.VERSION.SDK_INT < 11) {
                    realPath = RealPathUtil.getRealPathFromURI_BelowAPI11(Classrom_Lab_Image_Activity.this, data.getData());
                } else if (Build.VERSION.SDK_INT < 19) {
                    realPath = RealPathUtil.getRealPathFromURI_API11to18(Classrom_Lab_Image_Activity.this, data.getData());
                } else {
                    realPath = RealPathUtil.getRealPathFromURI_API19(Classrom_Lab_Image_Activity.this, data.getData());
                }
                Log.d(TAG, "real path: " + realPath);
            }


            Log.e(TAG, "image 3: " + realPath);
            if ((Integer) classroom_lab_image_upload.getTag() == R.id.classroom_lab_image_upload) {
                // area_image.setImageBitmap(mBitmap);
                classroom_lab_image_upload.setVisibility(View.VISIBLE);
                try {
                    if (ConnectivityReceiver.isConnected()) {
                        setVerificationData(Course, realPath, Image_type, Course_image_path);
                    } else {
                        Toast.makeText(Classrom_Lab_Image_Activity.this, "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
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

    public void deleteRoomVerifyImages(final String image_id) {
        MyProgressDialog.showDialog(Classrom_Lab_Image_Activity.this);
        RequestQueue queue = Volley.newRequestQueue(Classrom_Lab_Image_Activity.this);
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.DELETE_IMAGE,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        MyProgressDialog.hideDialog();
                        Log.e("ThreeReports", "" + response);
                        JSONObject jsonObject = null;
                        try {
                            // Updated by neeraj on 30 june from line 418 to line 418
                            // jsonObject = new JSONObject(response);
                            if (response != null) {
                                int jsonStart = response.indexOf("{");
                                if (jsonStart != -1) {
                                    String jsonPart = response.substring(jsonStart);
                                    jsonObject = new JSONObject(jsonPart);
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        try {
                            // Updated by neeraj on 30 june from line 423 to line 423
                            // if (jsonObject.getString("status").equalsIgnoreCase("success")) {
                            if (jsonObject != null && jsonObject.optString("status").equalsIgnoreCase("success")) {

                            } else if (jsonObject != null && jsonObject.optString("status").equalsIgnoreCase("Fail")) {
                                // Toast.makeText(getActivity(), jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        Log.e("DELETE_IMAGE RESPONSE", response);
                        Utilities.showLog(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        MyProgressDialog.hideDialog();
                        Utilities.handleVolleyError(Classrom_Lab_Image_Activity.this, error);
                        Utilities.showLog(error.toString());
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", session.getUserID());
                params.put("device_id", session.getDeviceId(Classrom_Lab_Image_Activity.this));
                params.put("pia_id", session.getORGID());
                params.put("tc_id", session.getCenterID());
                params.put("course_id", session.getCourseId());
                params.put("room_id", session.getRoomId());
                params.put("room_type", Course);
                params.put("image_id", image_id);
                Log.e("DELETE_IMAGE PARAM", "" + params);
                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }

    private void setVerificationData(final String courseNmae,
                                     final String realPath,
                                     final String course_image_type,
                                     final String course_image_path) {

        if (Common.getLocationPermission(Classrom_Lab_Image_Activity.this)) {
            getLocation();
        }

        Log.e("UPLOAD_REAL_PATH", "" + realPath);
        Log.e("UPLOAD_IMAGE_PATH", "" + course_image_path);
        Log.e("UPLOAD_ROOM_TYPE", "" + courseNmae);

        if (realPath == null || realPath.trim().isEmpty()) {
            Toast.makeText(Classrom_Lab_Image_Activity.this,
                    "Image path not found.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {

            MyProgressDialog.showDialog(Classrom_Lab_Image_Activity.this);

            File file = new File(realPath);

            if (!file.exists()) {
                MyProgressDialog.hideDialog();
                Toast.makeText(Classrom_Lab_Image_Activity.this,
                        "Image file not found.",
                        Toast.LENGTH_SHORT).show();
                Log.e("UPLOAD_ERROR", "File not found : " + realPath);
                return;
            }

            String contentType = file.toURL().openConnection().getContentType();
            if (contentType == null) {
                contentType = "image/jpeg";
            }

            RequestBody fileBody =
                    RequestBody.create(MediaType.parse(contentType), file);

            final String fileName = "file_" + System.currentTimeMillis() + ".jpg";

            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("verified_by", session.getUserID())
                    .addFormDataPart("device_id", session.getDeviceId(Classrom_Lab_Image_Activity.this))
                    .addFormDataPart("tc_id", session.getCenterID())
                    .addFormDataPart("pia_id", session.getORGID())
                    .addFormDataPart("course_id", session.getCourseId())
                    .addFormDataPart("room_id", session.getRoomId())
                    .addFormDataPart("room_type", courseNmae)
                    .addFormDataPart("latitude", "" + gpsTracker.getLatitude())
                    .addFormDataPart("longitude", "" + gpsTracker.getLongitude())
                    .addFormDataPart("image_name", fileName, fileBody)
                    .addFormDataPart("image_path", course_image_path)
                    .build();

            Log.e("ROOM_UPLOAD_URL", CommonUrl.ROOMS_IMAGE_UPLOAD);
            Log.e("ROOM_UPLOAD_FILE", realPath);
            Log.e("verified_by", session.getUserID());
            Log.e("device_id", session.getDeviceId(Classrom_Lab_Image_Activity.this));
            Log.e("tc_id", session.getCenterID());
            Log.e("pia_id", session.getORGID());
            Log.e("course_id", session.getCourseId());
            Log.e("room_id", session.getRoomId());
            Log.e("room_type", courseNmae);
            Log.e("latitude", "" + gpsTracker.getLatitude());
            Log.e("longitude", "" + gpsTracker.getLongitude());
            Log.e("image_path", course_image_path);

            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(CommonUrl.ROOMS_IMAGE_UPLOAD)
                    .post(requestBody)
                    .build();

            OkHttpClient client = MyApplication.getOkHttpClient();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, final IOException e) {

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            MyProgressDialog.hideDialog();

                            Log.e("ROOM_UPLOAD_ERROR", e.toString());
                            Utilities.showLog(e.toString());

                            openSocketTimeoutDialog(
                                    Classrom_Lab_Image_Activity.this,
                                    courseNmae,
                                    realPath,
                                    course_image_type,
                                    course_image_path);
                        }
                    });
                }

                @Override
                public void onResponse(Call call, okhttp3.Response response) throws IOException {

                    final String resp = response.body().string();

                    Log.e("ROOM_UPLOAD_RESPONSE", resp);
                    Utilities.showLog(resp);

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            MyProgressDialog.hideDialog();

                            try {

                                JSONObject jsonObject = null;

                                if (resp != null) {
                                    String cleanedResp = Utilities.cleanJson(resp);
                                    jsonObject = new JSONObject(cleanedResp);
                                }

                                if (jsonObject != null &&
                                        jsonObject.optString("status")
                                                .equalsIgnoreCase("Data save successfully")) {

                                    image_id = jsonObject.getInt("image_id");

                                    ImageModel model = new ImageModel();
                                    model.setId(String.valueOf(image_id));
                                    model.setImagePath(realPath);

                                    VeififyInfrastructureList.add(model);
                                    add_Verify_adapter();
                                }

                            } catch (Exception e) {
                                Log.e("ROOM_UPLOAD_PARSE", e.toString());
                                e.printStackTrace();
                            }
                        }
                    });
                }
            });

        } catch (Exception e) {

            MyProgressDialog.hideDialog();
            Log.e("ROOM_UPLOAD_EXCEPTION", Log.getStackTraceString(e));
            e.printStackTrace();
        }
    }
    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
