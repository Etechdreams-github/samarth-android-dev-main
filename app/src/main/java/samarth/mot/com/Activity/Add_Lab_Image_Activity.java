package samarth.mot.com.Activity;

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
import android.os.StrictMode;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import samarth.mot.com.Adapter.AddLabPreImageAdapter;
import samarth.mot.com.Adapter.AddLabVerifyImageAdapter;
import samarth.mot.com.Adapter.SearchGrivanceListViewAdapter;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.ExpendableRecyclerView;
import samarth.mot.com.Common.GPSTracker;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.Fragment.Lab_Room_Fragment;
import samarth.mot.com.Model.CompressImage;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.Model.CourseSpinnerModel;
import samarth.mot.com.Model.GrievanceStatusModel;
import samarth.mot.com.Model.ImageModel;
import samarth.mot.com.Model.Infrastructure;
import samarth.mot.com.R;
import samarth.mot.com.helper.ImageUtils;
import samarth.mot.com.helper.RealPathUtil;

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

public class Add_Lab_Image_Activity extends AppCompatActivity implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {

    View view;
    RecyclerView verify_image_recycle_list, image_recycle_list;
    ArrayList<String> InfrastructureList1;
    String image_path;
    public static ArrayList<ImageModel> VeififyInfrastructureList;
    AddLabPreImageAdapter adapter;
    SearchGrivanceListViewAdapter adapter1;
    int image_id = 0;
    AddLabVerifyImageAdapter adapter_verify;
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
    int mNoOfColumns, isSubmitted = 0;
    private final CharSequence[] items = {"Take Photo"};
    ImageView classroom_lab_image_upload;
    Bundle bundle;
    String Course, Course_image_type, Course_image_path;
    ArrayList<CourseSpinnerModel> Classroom_Image_list;
    ArrayList<CourseSpinnerModel> Verify_Classroom_Image_list;
    String Image_type;
    TextView toolbar_tittle;
    public static String Course_name = "";
    ExpendableRecyclerView lab_machine_recycler_view;
    private boolean isLoading = false;
    ArrayList<String> machine_id_list, machine_verify_list;
    private boolean isLastPage = false;
    ArrayList<Infrastructure> InfrastructureList;

    LinearLayoutManager linearLayoutManager;
    RecyclerView listView;
    ProgressBar progressBar;
    ArrayList<GrievanceStatusModel> heroList;

    public static Add_Lab_Image_Activity newInstance() {
        Add_Lab_Image_Activity fragment = new Add_Lab_Image_Activity();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_lab_image);
        toolbar = (Toolbar) findViewById(R.id.toolbar_layout);
        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        InfrastructureList1 = new ArrayList<>();
        heroList = new ArrayList<>();
        VeififyInfrastructureList = new ArrayList<>();
        Classroom_Image_list = new ArrayList<>();
        Verify_Classroom_Image_list = new ArrayList<>();
        progress = new ProgressDialog(Add_Lab_Image_Activity.this);
        session = new Session(Add_Lab_Image_Activity.this);
        try {
            Course = getIntent().getExtras().getString("Course_type");
            Course_name = getIntent().getExtras().getString("Course_name");

        } catch (NullPointerException e) {
            toolbar_tittle.setText("Add Lab Romm Image");
        }
        toolbar_tittle.setText("Add Lab Romm Image");
        getFields();
        classroom_lab_image_upload.setOnClickListener(this);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        InfrastructureList = new ArrayList<>();

        add_adapter();
    }


    private void getFields() {
        try {
            isSubmitted = getIntent().getExtras().getInt("isSubmitted");
        } catch (NullPointerException e) {
            toolbar_tittle.setText("Add Class Romm Image");
        }
        listView = (RecyclerView) findViewById(R.id.main_recycler);
        lab_machine_recycler_view = findViewById(R.id.lab_machine_recycler_view);
        mNoOfColumns = ImageUtils.calculateNoOfColumns(Add_Lab_Image_Activity.this);
        image_recycle_list = (RecyclerView) findViewById(R.id.image_recycle_list);
        verify_image_recycle_list = (RecyclerView) findViewById(R.id.verify_image_recycle_list);
        Log.e("User Detail", "" + session.getUserID() + "," + session.getORGID() + "," + session.getCenterID() + "," + session.getCourseId() + "," + session.getRoomId() + "," + session.getDeviceId(Add_Lab_Image_Activity.this));
        add_Verify_adapter();


        GridLayoutManager Verify_image_recycle_manager = new GridLayoutManager(Add_Lab_Image_Activity.this, 4);
        verify_image_recycle_list.setLayoutManager(Verify_image_recycle_manager);
        classroom_lab_image_upload = (ImageView) findViewById(R.id.classroom_lab_image_upload);
        Classroom_Image_list = Lab_Room_Fragment.image_classroom;
        Verify_Classroom_Image_list = new ArrayList<>();
        try {
            for (int i = 0; i < Classroom_Image_list.size(); i++) {
                Image_type = Classroom_Image_list.get(i).getImageType();
                image_path = CommonUrl.IMAGE_URL + Classroom_Image_list.get(i).getImage_path() + Classroom_Image_list.get(i).getImage();
                Course_image_path = Classroom_Image_list.get(i).getImage_path();
                Log.e(Course + "_Image", Course_image_path);
                InfrastructureList1.add(image_path);
            }
        } catch (Exception e) {

        }


        if (ConnectivityReceiver.isConnected()) {
            getRoomVerifyImages();
        } else {
            Toast.makeText(getApplicationContext(), "Please Check your internet connection", Toast.LENGTH_SHORT).show();
        }

    }

    public void deleteRoomVerifyImages(final String image_id) {
        MyProgressDialog.showDialog(Add_Lab_Image_Activity.this);
        RequestQueue queue = Volley.newRequestQueue(Add_Lab_Image_Activity.this, SSLTrustHelper.getTrustAllStack());
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.DELETE_IMAGE,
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

                            } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                                // Toast.makeText(Lab_Image_Activity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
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
                params.put("device_id", session.getDeviceId(Add_Lab_Image_Activity.this));
                params.put("pia_id", session.getORGID());
                params.put("tc_id", session.getCenterID());
                params.put("course_id", session.getCourseId());
                params.put("room_id", session.getRoomId());
                params.put("room_type", Course);
                params.put("image_id", image_id);
                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }

    private void getRoomVerifyImages() {
        MyProgressDialog.showDialog(Add_Lab_Image_Activity.this);
        RequestQueue queue = Volley.newRequestQueue(Add_Lab_Image_Activity.this, SSLTrustHelper.getTrustAllStack());
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.GETROOMIMAGES,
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
                                JSONObject jObj = jsonObject.getJSONObject("data");
                                JSONArray jArray = jObj.getJSONArray("ImageDetail");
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
                                // Toast.makeText(Lab_Image_Activity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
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
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", session.getUserID());
                params.put("device_id", session.getDeviceId(Add_Lab_Image_Activity.this));
                params.put("pia_id", session.getORGID());
                params.put("tc_id", session.getCenterID());
                params.put("course_id", session.getCourseId());
                params.put("room_id", session.getRoomId());
                params.put("room_type", Course);

                Log.e("LAB Image", "" + params.toString());
                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }

    private void add_Verify_adapter() {
        Log.e("verify Infra", "" + VeififyInfrastructureList.size());
        adapter_verify = new AddLabVerifyImageAdapter(Add_Lab_Image_Activity.this, VeififyInfrastructureList, "Delete", Course, isSubmitted);
        verify_image_recycle_list.setAdapter(adapter_verify);
        adapter_verify.notifyDataSetChanged();

    }


    private boolean getLocation() {
        gpsTracker = new GPSTracker(Add_Lab_Image_Activity.this);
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
                if (Common.isNetworkAvailable(Add_Lab_Image_Activity.this)) {
                    classroom_lab_image_upload.setTag(R.id.classroom_lab_image_upload);

                    openFileChooserDialog();
                } else {
                    Toast.makeText(Add_Lab_Image_Activity.this, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void openFileChooserDialog() {
        alertDialog();

    }

    public void alertDialog() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(Add_Lab_Image_Activity.this);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to upload image ?");
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                AlertDialog.Builder builder = new AlertDialog.Builder(Add_Lab_Image_Activity.this);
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
        if (ContextCompat.checkSelfPermission(Add_Lab_Image_Activity.this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                Toast.makeText(Add_Lab_Image_Activity.this, "Permission to use Camera", Toast.LENGTH_SHORT).show();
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
                Toast.makeText(Add_Lab_Image_Activity.this, "Permission denied by user", Toast.LENGTH_SHORT).show();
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
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        File file = getOutputMediafile(1);
        selectedImageUri = Uri.fromFile(file);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, selectedImageUri);
        if (intent.resolveActivity(Add_Lab_Image_Activity.this.getPackageManager()) != null) {
            StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
            StrictMode.setVmPolicy(builder.build());
            startActivityForResult(intent, REQUEST_CAMERA);
        }
    }

    private File getOutputMediafile(int type) {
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
                    realPath1 = selectedImageUri.getPath();

                    realPath = CompressImage.compressImage(realPath1);
                } catch (Exception e) {
                    realPath = selectedImageUri.getPath();
                    e.printStackTrace();
                }

            } else if (requestCode == REQUEST_GALLERY) {
                selectedImageUri = data.getData();
                if (Build.VERSION.SDK_INT < 11) {
                    realPath = RealPathUtil.getRealPathFromURI_BelowAPI11(Add_Lab_Image_Activity.this, data.getData());
                } else if (Build.VERSION.SDK_INT < 19) {
                    realPath = RealPathUtil.getRealPathFromURI_API11to18(Add_Lab_Image_Activity.this, data.getData());
                } else {
                    realPath = RealPathUtil.getRealPathFromURI_API19(Add_Lab_Image_Activity.this, data.getData());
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
                        Toast.makeText(Add_Lab_Image_Activity.this, "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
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
        if (Common.getLocationPermission(Add_Lab_Image_Activity.this)) {
            getLocation();
        }
        try {
            MyProgressDialog.showDialog(Add_Lab_Image_Activity.this);
            File file = new File(realPath);
            String contentType = file.toURL().openConnection().getContentType();
            RequestBody fileBody = RequestBody.create(MediaType.parse(contentType), file);
            final String filename = "file_" + System.currentTimeMillis() / 1000L;
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("verified_by", session.getUserID())
                    .addFormDataPart("device_id", session.getDeviceId(Add_Lab_Image_Activity.this))
                    .addFormDataPart("tc_id", "" + session.getCenterID())
                    .addFormDataPart("pia_id", "" + session.getORGID())
                    .addFormDataPart("course_id", "" + session.getCourseId())
                    .addFormDataPart("room_id", "" + session.getRoomId())
                    .addFormDataPart("room_type", courseNmae)
                    .addFormDataPart("latitude", "" + gpsTracker.getLatitude())
                    .addFormDataPart("longitude", "" + gpsTracker.getLongitude())
                    .addFormDataPart("image_name", filename + ".jpg", fileBody)
                    .addFormDataPart("image_path", course_image_path)
                    .build();
            Log.e("PARAM_IMAGE", "" + requestBody.toString());
            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(CommonUrl.ROOMS_IMAGE_UPLOAD)
                    .post(requestBody)
                    .build();

            OkHttpClient okHttpClient = SSLTrustHelper.getTrustAllOkHttpClient();
            okHttpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, final IOException e) {

                    Add_Lab_Image_Activity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            MyProgressDialog.hideDialog();
                            openSocketTimeoutDialog(Add_Lab_Image_Activity.this, courseNmae, realPath, course_image_type, course_image_path);
                        }
                    });
                    MyProgressDialog.hideDialog();
                }

                @Override
                public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                    Add_Lab_Image_Activity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            try {

                                Log.e("RESPONSE Lab", "" + response.toString());
                                try {
                                    JSONObject jsonObject = new JSONObject(response.body().string());
                                    if (jsonObject.getString("status").equalsIgnoreCase("Data save successfully")) {
                                        Log.e("RESPONSE", "" + response.toString());
                                        image_id = jsonObject.getInt("image_id");
                                        ImageModel model = new ImageModel();
                                        model.setId("" + image_id);
                                        model.setImagePath(realPath);
                                        VeififyInfrastructureList.add(model);
                                        add_Verify_adapter();


                                    } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                                        // Toast.makeText(Lab_Image_Activity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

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

    private void searchGrievanceList() {
        progressBar.setVisibility(View.VISIBLE);
        //creating a string request to send request to the url
        RequestQueue queue = Volley.newRequestQueue(this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.GET_GRIVANCE_LIST, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                progressBar.setVisibility(View.GONE);
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);


                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONArray dataArray = ja.getJSONArray("data");

                        for (int i = 0; i < dataArray.length(); i++) {

                            JSONObject dataObject = dataArray.getJSONObject(i);
                            GrievanceStatusModel grievanceStatusModel = new GrievanceStatusModel();
                            grievanceStatusModel.setId(dataObject.getString("id"));
                            grievanceStatusModel.setName(dataObject.getString("name"));
                            grievanceStatusModel.setCategory(dataObject.getString("category"));
                            grievanceStatusModel.setPhone(dataObject.getString("phone"));
                            grievanceStatusModel.setEmail(dataObject.getString("email"));
                            grievanceStatusModel.setSubject(dataObject.getString("subject"));
                            grievanceStatusModel.setGrievance(dataObject.getString("grievance"));
                            grievanceStatusModel.setRievance_no(dataObject.getString("grievance_no"));
                            grievanceStatusModel.setResponse(dataObject.getString("response"));
                            grievanceStatusModel.setGroComment(dataObject.getString("reply"));
                            grievanceStatusModel.setResponseDate(dataObject.getString("reply_date"));

                            //adding the hero to herolist
                            heroList.add(grievanceStatusModel);
                        }

                        add_adapter();

                        //add_adapter();
                        if (heroList.size() != 0) {

                            adapter.notifyDataSetChanged();
                        } else {

                        }

                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        progressBar.setVisibility(View.GONE);

                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.setVisibility(View.GONE);
                Utilities.handleVolleyError(getApplicationContext(), error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("grievance_no", "2018/09/000040");
                Log.e("Grievance PARAM", "" + params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void add_adapter() {
        Log.e("InfrastructureList", "" + heroList.size());
        adapter1 = new SearchGrivanceListViewAdapter(Add_Lab_Image_Activity.this, heroList);
        //  adapter.addLoadingFooter();
        listView.setAdapter(adapter1);

        adapter1.notifyDataSetChanged();

    }
}
