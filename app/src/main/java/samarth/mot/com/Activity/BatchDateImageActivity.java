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
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.media.Image;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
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
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.ParseException;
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
import samarth.mot.com.Adapter.LabMachineVerifyImageAdapter;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.GPSTracker;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.NetworkRequest;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Model.BatchDate;
import samarth.mot.com.Model.CompressImage;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.Model.ImageModel;
import samarth.mot.com.R;
import samarth.mot.com.helper.ImageUtils;
import samarth.mot.com.helper.RealPathUtil;

public class BatchDateImageActivity extends AppCompatActivity implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {

    View view;
//    RecyclerView list;
//    public static ArrayList<ImageModel> images;
    //    ArrayList<String> InfrastructureList;
    String image_path;
    //    LabMachineImageAdapter adapter;
//    LabMachineVerifyImageAdapter adapter;
//    int image_id = 0;

    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_GALLERY = 1002;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    Uri selectedImageUri;
    //    Toolbar toolbar;
    String realPath;
    ProgressDialog progress;
    Session session;
    GPSTracker gpsTracker;
    private static final String TAG = TrainingCenter.class.getSimpleName();
    int mNoOfColumns;
    private final CharSequence[] items = {"Take Photo"};
    ImageView camera;
    Bundle bundle;
    String image_id="";
    //    String Course, Course_image_type, Course_image_path;
//    ArrayList<CourseSpinnerModel> Classroom_Image_list;
//    ArrayList<CourseSpinnerModel> Verify_Classroom_Image_list;
//    String Image_type;
    int isSubmitted = 0;
    //    TextView toolbar_tittle;
    public static String Course_name = "", machineID = "";
    String machine_id = "";
    String date, id, tcid;
    Button submit;
    ImageView clicked_image;
    String path;
    FrameLayout image_layout;
    ImageView delete;
    ImageModel image;
    private String piaid="";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_batch_date_image);
//        toolbar = (Toolbar) findViewById(R.id.toolbar_layout);
//        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);
//        setSupportActionBar(toolbar);

        date = getIntent().getStringExtra("date");
        id = getIntent().getStringExtra("id");
        tcid = getIntent().getStringExtra("tcid");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Date - " + date);
//        InfrastructureList = new ArrayList<>();
//        images = new ArrayList<>();
//        Classroom_Image_list = new ArrayList<>();
//        Verify_Classroom_Image_list = new ArrayList<>();
        progress = new ProgressDialog(BatchDateImageActivity.this);
        session = new Session(BatchDateImageActivity.this);
//        Course = getIntent().getExtras().getString("Course_type");
//        Course_name = getIntent().getExtras().getString("Course_name");
//        machineID = getIntent().getExtras().getString("machine_id");
//        toolbar_tittle.setText(getIntent().getExtras().getString("machine_name"));
//       /* Classroom_Image_list = (ArrayList<CourseSpinnerModel>) bundle.getSerializable("Classroom_Image");
//        Verify_Classroom_Image_list = (ArrayList<CourseSpinnerModel>)bundle.getSerializable("Classroom_Image_verify");*/
        getFields();
        camera.setOnClickListener(this);

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    if (ConnectivityReceiver.isConnected()) {
                        if (realPath != null && !realPath.isEmpty())
                            setVerificationData(realPath);
                    } else {
                        Toast.makeText(BatchDateImageActivity.this, "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        });

//        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                onBackPressed();
//            }
//        });
//        machine_id = (getIntent().getExtras().getString("machine_id"));
    }


    private void getFields() {
        // isSubmitted=bundle.getInt("isSubmitted");
//        isSubmitted = getIntent().getExtras().getInt("isSubmitted");
        mNoOfColumns = ImageUtils.calculateNoOfColumns(BatchDateImageActivity.this);
        // image_recycle_list = (RecyclerView) view.findViewById(R.id.image_recycle_list);
//        list = (RecyclerView) findViewById(R.id.image_recycle_list);
        submit = (Button) findViewById(R.id.submit);
        clicked_image = (ImageView) findViewById(R.id.clicked_image);
        image_layout = (FrameLayout) findViewById(R.id.image_layout);
        delete = (ImageView) findViewById(R.id.delete);
        Log.e("User Detail", "" + session.getUserID() + "," + session.getORGID() + "," + session.getCenterID() + "," + session.getCourseId() + "," + session.getRoomId() + "," + session.getDeviceId(BatchDateImageActivity.this));
//        add_Verify_adapter();
//        add_adapter();

//        GridLayoutManager image_recycle_manager = new GridLayoutManager(BatchDateImageActivity.this, mNoOfColumns);
        //image_recycle_list.setLayoutManager(image_recycle_manager);
//        GridLayoutManager Verify_image_recycle_manager = new GridLayoutManager(BatchDateImageActivity.this, 4);
//        list.setLayoutManager(Verify_image_recycle_manager);
//
//        adapter = new LabMachineVerifyImageAdapter(BatchDateImageActivity.this, images, "Delete", isSubmitted);
//        list.setAdapter(adapter);
//        adapter.notifyDataSetChanged();

        camera = (ImageView) findViewById(R.id.camera);
//        Classroom_Image_list = Lab_Room_Fragment.image_classroom;
//        Verify_Classroom_Image_list = new ArrayList<>();
//        for (int i = 0; i < Classroom_Image_list.size(); i++) {
//            Image_type = Classroom_Image_list.get(i).getImageType();
//            image_path = CommonUrl.IMAGE_URL + Classroom_Image_list.get(i).getImage_path() + Classroom_Image_list.get(i).getImage();
//            Course_image_path = Classroom_Image_list.get(i).getImage_path();
//            Log.e(Course + "_Image", Course_image_path);
//            InfrastructureList.add(image_path);
//        }
//        add_adapter();
        if (ConnectivityReceiver.isConnected()) {
            getImages();
        } else {
            Toast.makeText(getApplicationContext(), "Please Check your internet connection", Toast.LENGTH_SHORT).show();
        }

        clicked_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BatchDateImageActivity.this, ZoomActivity.class);
                intent.putExtra("ZOOMIMAGE", path);
                intent.putExtra("Course_name", "Batch Photo");
                startActivity(intent);
            }
        });

        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                image_layout.setVisibility(View.GONE);
                submit.setVisibility(View.GONE);
                camera.setVisibility(View.VISIBLE);
                if(image!=null)
                {
                image_id=image.getId();
                image=null;
            }}
        });

        getLocation();

    }


    void getImages() {

        try {

            image_layout.setVisibility(View.GONE);
            submit.setVisibility(View.GONE);
            camera.setVisibility(View.GONE);

            MyProgressDialog.showDialog(this);
            String url = CommonUrl.BATCH_DATE_IMAGES;
            boolean get = false;
            NetworkRequest request = new NetworkRequest(this, url);

//            JSONObject jsonBody = new JSONObject();
//            request.setBody(jsonBody);

            Map<String, String> params = new HashMap<String, String>();
            params.put("device_id", session.getDeviceId(this));
            params.put("user_id", session.getUserID());
            params.put("tc_id", tcid);
            params.put("batch_id", id);
            params.put("date", date);
//            params.put("page", page + "");
            request.setParams(params);


            request.makeRequest(new NetworkRequest.listeners() {
                @Override
                public void onResponse(String response) {
                    try {
                        MyProgressDialog.hideDialog();
                        JSONObject json = new JSONObject(response);
                        if (json.getString("status").equalsIgnoreCase("success")) {


                            JSONObject data = json.getJSONObject("data");
                            JSONArray jarr=data.getJSONArray("batch_date");
                            JSONArray jarr2=data.optJSONArray("trainingCenter");
                            if(jarr2!=null) {
                                for (int i = 0; i < jarr2.length(); i++) {
                                    JSONObject jobj = jarr2.getJSONObject(i);
                                    piaid = jobj.optString("pia_id", "");
                                }

                            }

                            for(int i=0;i<jarr.length();i++)
                            {
                                JSONObject jobj=jarr.getJSONObject(i);
                                image=new ImageModel();
                                image.setImagePath(jobj.getString("path"));
                                image.setId(jobj.getString("id"));

                                if(jobj.getInt("showCross")==1)
                                {
                                    delete.setVisibility(View.VISIBLE);
                                }
                                else
                                    delete.setVisibility(View.GONE);

                            }

                            if(image==null || image.getImagePath().isEmpty())
                            {
                                camera.setVisibility(View.VISIBLE);
                                image_layout.setVisibility(View.GONE);
                                submit.setVisibility(View.GONE);
                            }
                            else
                            {
                                camera.setVisibility(View.GONE);
                                image_layout.setVisibility(View.VISIBLE);
                                submit.setVisibility(View.GONE);
                                path=CommonUrl.IMAGE_URL +image.getImagePath();
                                try {
                                    Picasso.with(BatchDateImageActivity.this).load(path).error(R.drawable.user).placeholder(R.drawable.user).into(clicked_image);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    clicked_image.setImageResource(R.drawable.user);
                                }

//                                String current_date=parseDate(json.getString("current_date"));
//                                String batch_date=parseDate(date);
//                                Log.d("batch","current_date="+current_date+" batch date="+batch_date);




                            }



//                            current_date=data.getString("current_date");
//                            JSONArray jarr = data.getJSONArray("batchesTime");
//                            if(jarr.length()==0)
//                                end=true;
//
//                            if (dates.size() > 0 && dates.get(dates.size() - 1) == null)
//                                dates.remove(dates.size() - 1);
//
//                            for (int i = 0; i < jarr.length(); i++) {
//                                JSONObject jobj = jarr.getJSONObject(i);
//                                BatchDate batch = new BatchDate();
//
//
//                                batch.setBatch_start(jobj.getString("batch_start"));
//                                batch.setTheory_from_time(jobj.getString("theory_from_time"));
//                                batch.setTheory_to_time(jobj.getString("theory_to_time"));
//                                batch.setTotal_theory_time(jobj.getString("total_theory_time"));
//                                batch.setPractical_from_time(jobj.getString("practical_from_time"));
//                                batch.setPractical_to_time(jobj.getString("practical_to_time"));
//                                batch.setTotal_practical_time(jobj.getString("total_practical_time"));
//
//                                dates.add(batch);
//
////                                Log.d("date","date added="+batch.getBatch_start());
//
//
//                            }
//
//                            if (!end) {
//                                dates.add(null);
//                            }
//
//                            adapter.setLoaded();
//                            adapter.notifyDataSetChanged();


                        }
//                        JSONObject status = json.getJSONObject("status");
//                        if (status.getInt("err_cd") == 0) {
//
//
//                            viewBinding.progress.setVisibility(View.INVISIBLE);
//                            viewBinding.centerLayout.setVisibility(View.VISIBLE);
//                            JSONArray jarr_premium = json.getJSONArray("premium_games");
//                            List<GameDetail> list = Arrays.asList(gson.fromJson(jarr_premium.toString(), GameDetail[].class));
//                            premiumgames = new ArrayList<>(list);
//
//                            JSONArray jarr_free = json.getJSONArray("free_games");
//                            List<GameDetail> list2 = Arrays.asList(gson.fromJson(jarr_free.toString(), GameDetail[].class));
//                            freegames = new ArrayList<>(list2);
//
//                            freeadapter.setData(freegames);
//                            freeadapter.notifyDataSetChanged();
//
//                            premiumadapter.setData(premiumgames);
//                            premiumadapter.notifyDataSetChanged();
//
//
//                        } else {
//
//                            viewBinding.progress.setVisibility(View.INVISIBLE);
//                            handleErrorCode(status.getString("err_cd"), status.getString("err_msg_cd"));
//
////                                Toast.makeText(getApplicationContext(), R.string.youare_already_registered,Toast.LENGTH_SHORT).show();
////
//                        }
                    } catch (Exception e) {
//                        viewBinding.progress.setVisibility(View.INVISIBLE);
//                    Toast.makeText(LoginDialogActivity.this, "response="+response, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(getApplicationContext(), R.string.server_error, Toast.LENGTH_SHORT).show();
                    MyProgressDialog.hideDialog();
                }
            }, get);


        } catch (Exception uee) {
            uee.printStackTrace();
            MyProgressDialog.hideDialog();
        }


    }


//    private void getImages() {
//
//        MyProgressDialog.showDialog(BatchDateImageActivity.this);
//        RequestQueue queue = Volley.newRequestQueue(BatchDateImageActivity.this);
//        queue.getCache().clear();
//        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.BATCH_DATE_IMAGES,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        MyProgressDialog.hideDialog();
//                        Log.e("ThreeReports", "" + response);
//                        JSONObject jsonObject = null;
//                        try {
//                            jsonObject = new JSONObject(response);
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//                        try {
//                            if (jsonObject.getString("status").equalsIgnoreCase("success")) {
//                                JSONObject jObj = jsonObject.getJSONObject("data");
//                                JSONObject jObjs = jObj.getJSONObject("MachineDetail");
//                                JSONArray jArray = jObjs.getJSONArray("MachineImageDetail");
//                                for (int i = 0; i < jArray.length(); i++) {
//                                    JSONObject jsonObject1 = jArray.getJSONObject(i);
//                                    image_path = CommonUrl.IMAGE_URL + jsonObject1.getString("image_path") + jsonObject1.getString("image_name");
//                                    Log.e( "_Verify_Image", image_path);
//                                    ImageModel imageModel = new ImageModel();
//                                    imageModel.setId(jsonObject1.getString("id"));
//                                    if (!jsonObject1.getString("image_name").equalsIgnoreCase("")) {
//                                        imageModel.setImagePath(image_path);
//                                    } else {
//                                        imageModel.setImagePath("");
//                                    }
//                                    images.add(imageModel);
//                                }
//                                add_Verify_adapter();
//                            } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
//                                // Toast.makeText(Lab_machine_image_activity, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
//                            }
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                    }
//                }
//        ) {
//            @Override
//            protected Map<String, String> getParams() throws AuthFailureError {
//                HashMap<String, String> params = new HashMap();
//                params.put("user_id", session.getUserID());
//                params.put("device_id", session.getDeviceId(BatchDateImageActivity.this));
//                params.put("pia_id", session.getORGID());
//                params.put("tc_id", session.getCenterID());
//                params.put("course_id", session.getCourseId());
//                params.put("room_id", session.getRoomId());
//                params.put("machine_id", machine_id);
//
//                Log.e("PARAM_MACHINE", "" + params.toString());
//                return params;
//            }
//        };
//        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//        queue.add(postRequest);
//    }


    private boolean getLocation() {
        gpsTracker = new GPSTracker(BatchDateImageActivity.this);
        if (gpsTracker.canGetLocation()) {
            return true;
        } else {

            gpsTracker.showSettingsAlert();
            return false;
        }
    }

    @Override
    public void onClick(View view) {

        if (view.getId() == R.id.camera) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(BatchDateImageActivity.this)) {
//                        camera.setTag(R.id.classroom_lab_image_upload);

                    openFileChooserDialog();
                } else {
                    Toast.makeText(BatchDateImageActivity.this, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void openFileChooserDialog() {
        alertDialog();

    }

    public void alertDialog() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(BatchDateImageActivity.this);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to upload image ?");
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                AlertDialog.Builder builder = new AlertDialog.Builder(BatchDateImageActivity.this);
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
        if (ContextCompat.checkSelfPermission(BatchDateImageActivity.this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                Toast.makeText(BatchDateImageActivity.this, "Permission to use Camera", Toast.LENGTH_SHORT).show();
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
                Toast.makeText(BatchDateImageActivity.this, "Permission denied by user", Toast.LENGTH_SHORT).show();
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
        if (intent.resolveActivity(getPackageManager()) != null) {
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


  /*  @Override
    @SuppressLint("NewApi")
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_CAMERA) {
                try {
                    String realPath1 = selectedImageUri.getPath();
                    String realPath2 = CompressImage.compressImage(realPath1);
                    Bitmap bitmap = BitmapFactory.decodeFile(realPath2);

                    Bitmap mutableBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);

                    String timeStamp = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());

                    bitmap = writeTextOnBitmap(mutableBitmap, gpsTracker.getLatitude() + " , " + gpsTracker.getLongitude(), timeStamp);

                    FileOutputStream out = null;
                    try {
                        //new File(imageFilePath).delete();
                        out = new FileOutputStream(realPath2);

                        //write the compressed bitmap at the destination specified by filename.
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);

                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                    }


                    realPath = CompressImage.compressImage(realPath2);
                } catch (Exception e) {
                    realPath = selectedImageUri.getPath();
                    e.printStackTrace();
                }

            } else if (requestCode == REQUEST_GALLERY) {
                selectedImageUri = data.getData();
                if (Build.VERSION.SDK_INT < 11) {
                    realPath = RealPathUtil.getRealPathFromURI_BelowAPI11(BatchDateImageActivity.this, data.getData());
                } else if (Build.VERSION.SDK_INT < 19) {
                    realPath = RealPathUtil.getRealPathFromURI_API11to18(BatchDateImageActivity.this, data.getData());
                } else {
                    realPath = RealPathUtil.getRealPathFromURI_API19(BatchDateImageActivity.this, data.getData());
                }
                Log.d(TAG, "real path: " + realPath);
            }


            Log.e(TAG, "image 3: " + realPath);


            path = realPath;
            Bitmap bitmap = BitmapFactory.decodeFile(realPath);
            clicked_image.setImageBitmap(bitmap);
            camera.setVisibility(View.GONE);
            image_layout.setVisibility(View.VISIBLE);
            submit.setVisibility(View.VISIBLE);
//            image_id="";

//                camera.setVisibility(View.VISIBLE);


        }
    }*/

    @Override
    @SuppressLint("NewApi")
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (resultCode == Activity.RESULT_OK) {

            if (requestCode == REQUEST_CAMERA) {
                try {

                    if (selectedImageUri == null) return; // 🔴 FIX

                    String realPath1 = selectedImageUri.getPath();
                    if (realPath1 == null) return; // 🔴 FIX

                    String realPath2 = CompressImage.compressImage(realPath1);
                    Bitmap bitmap = BitmapFactory.decodeFile(realPath2);

                    if (bitmap == null) return; // 🔴 FIX

                    Bitmap mutableBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);

                    String timeStamp =
                            new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());

                    bitmap = writeTextOnBitmap(
                            mutableBitmap,
                            gpsTracker.getLatitude() + " , " + gpsTracker.getLongitude(),
                            timeStamp
                    );

                    FileOutputStream out = null;
                    try {
                        out = new FileOutputStream(realPath2);
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                    }

                    realPath = CompressImage.compressImage(realPath2);

                } catch (Exception e) {
                    if (selectedImageUri != null) {
                        realPath = selectedImageUri.getPath();
                    }
                    e.printStackTrace();
                }

            } else if (requestCode == REQUEST_GALLERY) {

                if (data == null || data.getData() == null) return; // 🔴 FIX

                selectedImageUri = data.getData();

                if (Build.VERSION.SDK_INT < 11) {
                    realPath = RealPathUtil.getRealPathFromURI_BelowAPI11(this, selectedImageUri);
                } else if (Build.VERSION.SDK_INT < 19) {
                    realPath = RealPathUtil.getRealPathFromURI_API11to18(this, selectedImageUri);
                } else {
                    realPath = RealPathUtil.getRealPathFromURI_API19(this, selectedImageUri);
                }
            }

            if (realPath == null) return; // 🔴 FIX

            path = realPath;
            Bitmap bitmap = BitmapFactory.decodeFile(realPath);
            clicked_image.setImageBitmap(bitmap);
            camera.setVisibility(View.GONE);
            image_layout.setVisibility(View.VISIBLE);
            submit.setVisibility(View.VISIBLE);
        }
    }


    public void openSocketTimeoutDialog(final Context context, final String realPath) {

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
                        setVerificationData(realPath);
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

    private void setVerificationData(final String realPath) throws Exception {
        if (Common.getLocationPermission(BatchDateImageActivity.this)) {
            getLocation();
        }
        try {
            MyProgressDialog.showDialog(BatchDateImageActivity.this);
            File file = new File(realPath);
            String contentType = file.toURL().openConnection().getContentType();
            RequestBody fileBody = RequestBody.create(MediaType.parse(contentType), file);
            final String filename = "file_" + System.currentTimeMillis() / 1000L;
          MultipartBody.Builder builder = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("user_id", session.getUserID())
                    .addFormDataPart("device_id", session.getDeviceId(BatchDateImageActivity.this))
                    .addFormDataPart("tc_id", "" + tcid)
                    .addFormDataPart("batch_id", "" + id)
                    .addFormDataPart("date", "" + date)
                    .addFormDataPart("pia_id", "" + piaid)
                    .addFormDataPart("latitude", "" + gpsTracker.getLatitude())
                    .addFormDataPart("longitude", "" + gpsTracker.getLongitude())
                    .addFormDataPart("image", filename + ".jpg", fileBody);

          if(!image_id.isEmpty()) {
              builder.addFormDataPart("id", image_id);
          }



            RequestBody requestBody =  builder.build();
            Log.e("PARAM_IMAGE", "" + requestBody.toString());
            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(CommonUrl.BATCH_DATE_IMAGE_UPLOAD)
                    .post(requestBody)
                    .build();

            OkHttpClient okHttpClient = SSLTrustHelper.getTrustAllOkHttpClient();
            okHttpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, final IOException e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            MyProgressDialog.hideDialog();
                            openSocketTimeoutDialog(BatchDateImageActivity.this, realPath);
                        }
                    });
                }

                @Override
                public void onResponse(Call call, final okhttp3.Response response) throws IOException {

                    final String resp = response.body().string();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {

                                try {

                                    Log.e("RESPONSE CLASSROOM", "response=" + resp);
                                    JSONObject jsonObject = new JSONObject(resp);
                                    if (jsonObject.getString("status").equalsIgnoreCase("success")) {

                                        Toast.makeText(BatchDateImageActivity.this, "Photo Uploaded Successfully", Toast.LENGTH_LONG).show();
                                        finish();

//                                        image_id = jsonObject.getInt("image_id");
//                                        ImageModel model = new ImageModel();
//                                        model.setId("" + image_id);
//                                        model.setImagePath(realPath);
//                                        images.add(model);

//                                        getImages();

                                    } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                                        // Toast.makeText(Lab_machine_image_activity, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
//                                add_Verify_adapter();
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
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }

    private Bitmap writeTextOnBitmap(Bitmap bm, String text, String text2) {

//        Bitmap bm = BitmapFactory.decodeResource(getResources(), drawableId)
//                .copy(Bitmap.Config.ARGB_8888, true);

        Typeface tf = Typeface.create("Helvetica", Typeface.BOLD);

        Paint paint = new Paint();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.RED);
        paint.setTypeface(tf);
        paint.setTextAlign(Paint.Align.LEFT);

        paint.setTextSize(convertToPixels(this, 14));

        Rect textRect = new Rect();
        paint.getTextBounds(text, 0, text.length(), textRect);

        Canvas canvas = new Canvas(bm);

        //If the text is bigger than the canvas , reduce the font size
        if (textRect.width() >= (canvas.getWidth() - 4))     //the padding on either sides is considered as 4, so as to appropriately fit in the text
            paint.setTextSize(convertToPixels(this, 10));        //Scaling needs to be used for different dpi's

        //Calculate the positions
        int xPos = (canvas.getWidth() / 2) - 2;     //-2 is for regulating the x position offset

        //"- ((paint.descent() + paint.ascent()) / 2)" is the distance from the baseline to the center.
        int yPos = (int) (paint.descent() + paint.ascent()) / 2;

        canvas.drawText(text, 5, (0 + paint.getTextSize()) + 5, paint);

        canvas.drawText(text2, 5, (0 + paint.getTextSize()) + 10 + textRect.height(), paint);

        return bm;
    }


    public static int convertToPixels(Context context, int nDP) {
        final float conversionScale = context.getResources().getDisplayMetrics().density;

        return (int) ((nDP * conversionScale) + 0.5f);

    }

    public String parseDate(String time) {
        String inputPattern = "dd-MM-yyyy h:mm:ss";
        String outputPattern = "dd-MM-yyyy";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);

        Date date = null;
        String str = null;

        try {
            date = inputFormat.parse(time);
            str = outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return str;
    }


}
