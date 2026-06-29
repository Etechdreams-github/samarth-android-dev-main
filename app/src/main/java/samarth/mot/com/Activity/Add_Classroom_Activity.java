package samarth.mot.com.Activity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import samarth.mot.com.Adapter.ClassroomImageAdapter;
import samarth.mot.com.Adapter.ClassroomVeifyImageAdapter;
import samarth.mot.com.Adapter.GetCourseAdapter;
import samarth.mot.com.Adapter.StateSpinnerAdapter;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.GPSTracker;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.Model.CourseModel;
import samarth.mot.com.Model.CourseSpinnerModel;
import samarth.mot.com.Model.ImageModel;
import samarth.mot.com.Model.SpinnerModel;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import samarth.mot.com.R;

public class Add_Classroom_Activity extends AppCompatActivity implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {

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
    private static final String TAG = TrainingCenter.class.getSimpleName();

    Bundle bundle;
    String Course = "Classroom", courseCode = "", coueseID, sectorID = "";
    ArrayList<CourseSpinnerModel> Classroom_Image_list;
    ArrayList<CourseSpinnerModel> Verify_Classroom_Image_list;
    int isSubmitted = 0;
    Intent i;
    TextView toolbar_tittle;
    public static String Course_name = "";
    Button add_class_button;

    ArrayList<String> arrStateString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrStateModel;
    StateSpinnerAdapter stateSpinnerAdapter;


    ArrayList<String> arrDistrictString = new ArrayList<String>();
    private ArrayList<CourseModel> arrDistrictModel;
    GetCourseAdapter districtSpinnerAdapter;


    JSONArray jArray;
    String room_id, Course_id;
    public static ArrayList<CourseSpinnerModel> image_classroom;

    int image_count = 0;
    public TextView room_name, no_of_seats, no_of_batch, labs_course, State_name, infrastructureName, class_room, trainer_experience, trainer_training;
    LinearLayout View_icon;
    EditText class_name, white_board, NSQF_level, classroom_course, Center_name, remarks_class, total_hours_verify, DistrictName, no_of_batch_proposed_verify, practical_hours_verify, theoratical_hours_verify, white_board_verify, nsqf_count_verify, classroom_count_verify, course_name, lab_count_verify;
    Spinner courseSpinner, sectorState;
    TextView course_code_text,coursecode_count_verify;

    public static Add_Classroom_Activity newInstance() {
        Add_Classroom_Activity fragment = new Add_Classroom_Activity();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_class_room);
        toolbar = (Toolbar) findViewById(R.id.trainer_toolbar);
        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        InfrastructureList = new ArrayList<>();
        VeififyInfrastructureList = new ArrayList<>();
        Classroom_Image_list = new ArrayList<>();
        Verify_Classroom_Image_list = new ArrayList<>();
        progress = new ProgressDialog(Add_Classroom_Activity.this);
        session = new Session(Add_Classroom_Activity.this);
        toolbar_tittle.setText("Add Classroom");
        if (Common.getLocationPermission(Add_Classroom_Activity.this)) {
            getLocation();
        }
        getFields();
        add_class_button.setOnClickListener(this);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        setSectorSpinner();


    }


    private void getFields() {
        // isSubmitted = bundle.getInt("isSubmitted");


        class_name = (EditText) findViewById(R.id.class_name);
        sectorState = (Spinner) findViewById(R.id.sector);
        courseSpinner = (Spinner) findViewById(R.id.courses_spinner);
        coursecode_count_verify = (TextView) findViewById(R.id.coursecode_count_verify);
        course_code_text = (TextView) findViewById(R.id.course_code_text);
        course_code_text.setVisibility(View.GONE);
        coursecode_count_verify.setVisibility(View.GONE);

        total_hours_verify = (EditText) findViewById(R.id.total_hours_verify);
        classroom_count_verify = (EditText) findViewById(R.id.classroom_count_verify);
        nsqf_count_verify = (EditText) findViewById(R.id.nsqf_count_verify);
        white_board_verify = (EditText) findViewById(R.id.white_board_verify);
        remarks_class = (EditText) findViewById(R.id.remarks_class);
        add_class_button = (Button) findViewById(R.id.add_class_button);


        infrastructureName = (TextView) findViewById(R.id.course_list);
        Center_name = (EditText) findViewById(R.id.course_code_list);
        State_name = (TextView) findViewById(R.id.theoriticat_hours_training);
        room_name = (TextView) findViewById(R.id.room_name);
        labs_course = (TextView) findViewById(R.id.labs_course);
        white_board = (EditText) findViewById(R.id.white_board);
        classroom_course = (EditText) findViewById(R.id.classroom_course);
        NSQF_level = (EditText) findViewById(R.id.NSQF_level);
        no_of_batch = (TextView) findViewById(R.id.no_of_batch);
        class_room = (TextView) findViewById(R.id.practical_hour_list);
        DistrictName = (EditText) findViewById(R.id.course_total_hour_list);
        View_icon = (LinearLayout) findViewById(R.id.View_icon);

        lab_count_verify = (EditText) findViewById(R.id.lab_count_verify);
        theoratical_hours_verify = (EditText) findViewById(R.id.theoratical_hours_verify);
        practical_hours_verify = (EditText) findViewById(R.id.practical_hours_verify);
        no_of_batch_proposed_verify = (EditText) findViewById(R.id.no_of_batch_proposed_verify);


        View_icon.setOnClickListener(this);

        arrStateModel = new ArrayList<SpinnerModel>();
        arrDistrictModel = new ArrayList<CourseModel>();

        districtSpinnerAdapter = new GetCourseAdapter(Add_Classroom_Activity.this, R.layout.sector_items, arrDistrictModel);
        stateSpinnerAdapter = new StateSpinnerAdapter(Add_Classroom_Activity.this, R.layout.sector_items, arrStateModel);

    }


    private boolean getLocation() {
        gpsTracker = new GPSTracker(Add_Classroom_Activity.this);
        if (gpsTracker.canGetLocation()) {
            return true;
        } else {

            gpsTracker.showSettingsAlert();
            return false;
        }
    }

    @Override
    public void onClick(View view) {

        int id = view.getId();
        if (id == R.id.add_class_button) {
            submitClassRommData();
        } else if (id == R.id.decision_Submit) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(Add_Classroom_Activity.this)) {

                    jArray = new JSONArray();


                    JSONObject jGroup = new JSONObject();// /sub Object
                    try {

                        jGroup.put("CourseID", Course_id);
                        jGroup.put("CourseCode", coursecode_count_verify.getText().toString());
                        jGroup.put("CourseName", Course_name);
                        jGroup.put("Area", total_hours_verify.getText().toString());
                        if (session.getCourseType().equalsIgnoreCase("Labs")) {
                            jGroup.put("No_of_machines", classroom_count_verify.getText().toString());
                        } else {
                            jGroup.put("No_of_seats", classroom_count_verify.getText().toString());
                        }
                        jGroup.put("no_of_cctv", nsqf_count_verify.getText().toString());
                        jGroup.put("black_white_board", white_board_verify.getText().toString());

                        jArray.put(jGroup);
                        try {
                            if (image_count == 0) {
                                Toast.makeText(getApplicationContext(), "Please add verify classroom image", Toast.LENGTH_SHORT).show();
                            } else if (remarks_class.getText().toString().equalsIgnoreCase("")) {
                                Toast.makeText(getApplicationContext(), "Please fill Decision & Remarks in Class room", Toast.LENGTH_SHORT).show();
                            } else {
                                setVerificationData(Course);
                                Common.saveRemarks(getApplicationContext(), room_id, "Course Details", session.getCourseType(), "", remarks_class.getText().toString(), Course);
                            }
                        } catch (Exception e) {
                            Toast.makeText(getApplicationContext(), "Please first check images in this classroom", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(Add_Classroom_Activity.this, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (id == R.id.View_icon) {
        }
    }

    public void openSocketTimeoutDialog(final Context context, final String Course) {

        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Unable to upload, Kindly retry.");
        alertDialog.setIcon(R.mipmap.ic_launcher);


        alertDialog.setPositiveButton("Retry", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                if (ConnectivityReceiver.isConnected()) {

                    try {
                        setVerificationData(Course);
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


    private void setVerificationData(final String courseNmae) throws Exception {
        if (Common.getLocationPermission(Add_Classroom_Activity.this)) {
            getLocation();
        }
        MyProgressDialog.showDialog(Add_Classroom_Activity.this);

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("user_id", session.getUserID())
                .addFormDataPart("device_id", session.getDeviceId(Add_Classroom_Activity.this))
                .addFormDataPart("centerid", "" + session.getCenterID())
                .addFormDataPart("ref_id", "" + room_id)
                .addFormDataPart("org_id", "" + session.getORGID())
                .addFormDataPart("Modulename", courseNmae)
                .addFormDataPart("Latitude", "" + gpsTracker.getLatitude())
                .addFormDataPart("Longtitude", "" + gpsTracker.getLongitude())
                .addFormDataPart("image", "")
                .addFormDataPart("image_path", "")
                .addFormDataPart("image_type", "")
                .addFormDataPart("course_verify", jArray.toString())
                .build();

        Log.e("ref_id", "" + room_id);
        Log.e("user_id", "" + session.getUserID());
        Log.e("centerid", "" + session.getCenterID());
        Log.e("org_id", "" + session.getORGID());
        Log.e("course_verify", "" + jArray.toString());


        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(CommonUrl.VERIFICATION)
                .post(requestBody)
                .build();

        OkHttpClient okHttpClient = SSLTrustHelper.getTrustAllOkHttpClient();
        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, final IOException e) {

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        MyProgressDialog.hideDialog();
                    }
                });
                openSocketTimeoutDialog(Add_Classroom_Activity.this, Course);
            }

            @Override
            public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            try {
                                JSONObject jsonObject = new JSONObject(response.body().string());
                                Log.e("RESPONSE CLASSROOM", "" + jsonObject.toString());
                                //Toast.makeText(getActivity(), "" + jsonObject, Toast.LENGTH_SHORT).show();
                                MyProgressDialog.hideDialog();
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }


                        } catch (IOException e) {
                            e.printStackTrace();
                        }


                    }
                });
            }
        });
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {

    }


    private void setSectorSpinner() {
        RequestQueue queue = Volley.newRequestQueue(Add_Classroom_Activity.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.GETSECTOR, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrStateString.clear();
                    arrStateString.add("Select");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        progressModel1.setSpinnerName("Select");
                        arrStateModel.add(progressModel1);
                        sectorState.setAdapter(stateSpinnerAdapter);
                        JSONArray jsonArray = ja.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            progressModel.setSpinnerID(jsonObject.getString("id"));
                            progressModel.setSpinnerName(jsonObject.getString("name"));
                            arrStateModel.add(progressModel);
                            arrStateString.add(jsonObject.getString("name"));
                        }

                        sectorState.setAdapter(stateSpinnerAdapter);
                        sectorState.setPrompt("Select State");
                        sectorState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                sectorID = arrStateModel.get(i).getSpinnerID();
                                coursecode_count_verify.setVisibility(View.GONE);
                                course_code_text.setVisibility(View.GONE);
                                setCourseSpinner();

                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });


                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        // Toast.makeText(getActivity(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Add_Classroom_Activity.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(Add_Classroom_Activity.this));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setCourseSpinner() {
        RequestQueue queue = Volley.newRequestQueue(Add_Classroom_Activity.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.GETCOURSE, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrDistrictString.clear();
                    arrDistrictString.add("Select");

                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        CourseModel progressModel1 = new CourseModel();
                        progressModel1.setId("");
                        arrDistrictModel.clear();
                        progressModel1.setCoursename("Select");
                        //progressModel1.setProgress_value("");
                        arrDistrictModel.add(progressModel1);

                        courseSpinner.setAdapter(districtSpinnerAdapter);
                        JSONArray jar = ja.getJSONArray("data");
                        for (int i = 0; i < jar.length(); i++) {
                            CourseModel progressModel = new CourseModel();
                            JSONObject job = jar.getJSONObject(i);
                            progressModel.setId(job.getString("id"));
                            progressModel.setCoursename(job.getString("course_name"));
                            progressModel.setCouesecode(job.getString("course_code"));
                            arrDistrictModel.add(progressModel);
                            arrDistrictString.add(job.getString("course_name"));
                            arrDistrictString.add(job.getString("course_code"));
                        }
                        Utilities.showLog("ArraySize" + String.valueOf(arrDistrictString.size()));

                        courseSpinner.setAdapter(districtSpinnerAdapter);
                        courseSpinner.setPrompt("Select District");
                        courseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                coueseID = arrDistrictModel.get(i).getId();
                                courseCode = arrDistrictModel.get(i).getCouesecode();
                                if(!coueseID.equalsIgnoreCase("")) {
                                    coursecode_count_verify.setVisibility(View.VISIBLE);
                                    course_code_text.setVisibility(View.VISIBLE);
                                }
                                coursecode_count_verify.setText(courseCode);

                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });


                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {

                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Add_Classroom_Activity.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(Add_Classroom_Activity.this));
                params.put("sector_id", "" + sectorID);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void submitClassRommData() {
        MyProgressDialog.showDialog(Add_Classroom_Activity.this);
        RequestQueue queue = Volley.newRequestQueue(Add_Classroom_Activity.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.ADD_ROOM, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    MyProgressDialog.hideDialog();
                    JSONObject jsonObject = new JSONObject(response);

                    class_name.setText("");
                    sectorState.setAdapter(null);
                    courseSpinner.setAdapter(null);
                    coursecode_count_verify.setText("");
                    total_hours_verify.setText("");
                    classroom_count_verify.setText("");
                    nsqf_count_verify.setText("");
                    white_board_verify.setText("");
                    remarks_class.setText("");

                    Toast.makeText(Add_Classroom_Activity.this, "" + jsonObject.getString("status"), Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(Add_Classroom_Activity.this, Add_Class_Image_Activity.class);
                    intent.putExtra("Course_type", session.getCourseType());
                    intent.putExtra("Course_name", Course_name);
                    intent.putExtra("isSubmitted", isSubmitted);

                    session.setCourseId("" + session.getCourseId());
                    session.setRoomId("" + session.getRoomId());

                    startActivity(intent);

                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Add_Classroom_Activity.this, error);
                Utilities.showLog(error.toString());
                MyProgressDialog.hideDialog();
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("pia_id", "" + session.getORGID());
                params.put("tc_id", "" + session.getCenterID());
                params.put("device_id", session.getDeviceId(Add_Classroom_Activity.this));
                params.put("CourseID", coueseID);
                params.put("CourseCode", courseCode);
                params.put("CourseName", class_name.getText().toString());// Enter Class Name
                params.put("Area", total_hours_verify.getText().toString());
                params.put("No_of_seats", classroom_count_verify.getText().toString());
                params.put("no_of_cctv", nsqf_count_verify.getText().toString());
                params.put("black_white_board", white_board_verify.getText().toString());
                params.put("remarks", remarks_class.getText().toString());
                params.put("latitude", "" + gpsTracker.getLatitude());
                params.put("longitude", "" + gpsTracker.getLongitude());
                params.put("subModule", "Classroom");
                params.put("module_name", "Class Room");
                Log.e("Add Classwrrom",""+params.toString());
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}

