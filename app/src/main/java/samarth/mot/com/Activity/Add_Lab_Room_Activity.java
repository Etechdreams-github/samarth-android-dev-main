package samarth.mot.com.Activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DefaultItemAnimator;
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
import samarth.mot.com.Adapter.GetCourseAdapter;
import samarth.mot.com.Adapter.Lab_Machine_Adapter;
import samarth.mot.com.Adapter.StateSpinnerAdapter;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.ExpendableRecyclerView;
import samarth.mot.com.Common.GPSTracker;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.Model.CourseModel;
import samarth.mot.com.Model.CourseSpinnerModel;
import samarth.mot.com.Model.Infrastructure;
import samarth.mot.com.Model.SpinnerModel;
import samarth.mot.com.R;
import samarth.mot.com.TrainingCenterActivity;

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

public class Add_Lab_Room_Activity extends AppCompatActivity implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {


    ArrayList<CourseSpinnerModel> walletlist_classroom;
    ArrayList<Infrastructure> InfrastructureList;
    Lab_Machine_Adapter adapter;
    LinearLayoutManager linearLayoutManager;
    LinearLayout no_data_found;
    public static HashMap<String, ArrayList<Infrastructure>> map_machine;
    TextView no_data_found_text;
    Toolbar toolbar;
    ProgressDialog progress;
    Session session;
    String courseCode = "", coueseID, sectorID = "";
    JSONArray jArray_machine, jArray;
    String IMAGE_PATH = "", Sector_name, Room_name, Course_name, room_id = "", CourseCode, Course_id;
    public static ArrayList<CourseSpinnerModel> image_classroom;
    ImageView cross;
    GPSTracker gpsTracker;
    ProgressBar progressBar;
    ArrayList<String> machine_id_list, machine_verify_list;
    int lab_machine_image_count = 0, lab_image_count = 0, isSubmitted = 0;
    private static final int PAGE_START = 0;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private int TOTAL_PAGES = 2;
    private int currentPage = PAGE_START;
    Button decision_Submit;
    public TextView sector_name, no_of_seats, no_of_batch, prescribed, labs_course, State_name, Center_name, class_room, trainer_experience, trainer_training;
    LinearLayout upload_layout, View_icon;
    ExpendableRecyclerView lab_machine_recycler_view;
    EditText lab_name,NSQF_level, classroom_course, DistrictName, remarks_class, total_hours_verify, no_of_batch_proposed_verify, practical_hours_verify, prescribed_verify, theoratical_hours_verify, nsqf_count_verify, classroom_count_verify, lab_count_verify;
    LinearLayout remark_layout;
    TextView toolbar_tittle,course_code_text,coursecode_count_verify;

    Spinner courseSpinner, sectorState;
    ArrayList<String> arrStateString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrStateModel;
    StateSpinnerAdapter stateSpinnerAdapter;


    ArrayList<String> arrDistrictString = new ArrayList<String>();
    private ArrayList<CourseModel> arrDistrictModel;
    GetCourseAdapter districtSpinnerAdapter;
    public static Add_Lab_Room_Activity newInstance() {
        Add_Lab_Room_Activity fragment = new Add_Lab_Room_Activity();
        return fragment;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_lab_list);
        toolbar = (Toolbar) findViewById(R.id.trainer_toolbar);
        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        session = new Session(Add_Lab_Room_Activity.this);
        TrainingCenterActivity.toolbar_tittle.setText("" + session.getCourseName());
        InfrastructureList = new ArrayList<>();
        machine_id_list = new ArrayList<>();
        machine_verify_list = new ArrayList<>();
        map_machine = new HashMap<>();
        progress = new ProgressDialog(Add_Lab_Room_Activity.this);
        toolbar_tittle.setText("Add Labroom");

        getFields();
        decision_Submit.setOnClickListener(this);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        setSectorSpinner();
    }


    private void getFields() {
        lab_machine_recycler_view = (ExpendableRecyclerView) findViewById(R.id.lab_machine_recycler_view);
        progressBar = (ProgressBar) findViewById(R.id.main_progress);
        no_data_found = (LinearLayout) findViewById(R.id.no_data_found);
        no_data_found_text = (TextView) findViewById(R.id.no_data_found_text);

        linearLayoutManager = new LinearLayoutManager(Add_Lab_Room_Activity.this, RecyclerView.VERTICAL, false)
        ;
        lab_machine_recycler_view.setLayoutManager(linearLayoutManager);

        lab_machine_recycler_view.setItemAnimator(new DefaultItemAnimator());
        remark_layout = (LinearLayout) findViewById(R.id.remark_layout);


        add_adapter();
        decision_Submit = (Button) findViewById(R.id.decision_Submit);

        Center_name = (TextView) findViewById(R.id.course_code_list);
        State_name = (TextView) findViewById(R.id.theoriticat_hours_training);
        sector_name = (TextView) findViewById(R.id.sector_name);
        labs_course = (TextView) findViewById(R.id.labs_course);
        classroom_course = (EditText) findViewById(R.id.classroom_course);
        NSQF_level = (EditText) findViewById(R.id.NSQF_level);
        prescribed = (TextView) findViewById(R.id.prescribed);
        no_of_batch = (TextView) findViewById(R.id.no_of_batch);
        class_room = (TextView) findViewById(R.id.practical_hour_list);
        DistrictName = (EditText) findViewById(R.id.course_total_hour_list);
        View_icon = (LinearLayout) findViewById(R.id.View_icon);
        upload_layout = (LinearLayout) findViewById(R.id.upload_layout);
        lab_count_verify = (EditText) findViewById(R.id.lab_count_verify);
        remarks_class = (EditText) findViewById(R.id.remarks_class);


        theoratical_hours_verify = (EditText) findViewById(R.id.theoratical_hours_verify);
        prescribed_verify = (EditText) findViewById(R.id.prescribed_verify);
        practical_hours_verify = (EditText) findViewById(R.id.practical_hours_verify);
        no_of_batch_proposed_verify = (EditText) findViewById(R.id.no_of_batch_proposed_verify);

        View_icon.setOnClickListener(this);
        upload_layout.setOnClickListener(this);
        arrStateModel = new ArrayList<SpinnerModel>();
        arrDistrictModel = new ArrayList<CourseModel>();

        //Deeksha

        lab_name=(EditText)findViewById(R.id.lab_name);
        total_hours_verify = (EditText) findViewById(R.id.total_hours_verify);
        sectorState = (Spinner) findViewById(R.id.sector);
        courseSpinner = (Spinner) findViewById(R.id.courses_spinner);
        course_code_text = (TextView) findViewById(R.id.course_code_text);
        classroom_count_verify = (EditText) findViewById(R.id.classroom_count_verify);
        coursecode_count_verify = (TextView) findViewById(R.id.coursecode_count_verify);
        nsqf_count_verify = (EditText) findViewById(R.id.nsqf_count_verify);
        course_code_text.setVisibility(View.GONE);
        coursecode_count_verify.setVisibility(View.GONE);

        districtSpinnerAdapter = new GetCourseAdapter(Add_Lab_Room_Activity.this, R.layout.sector_items, arrDistrictModel);
        stateSpinnerAdapter = new StateSpinnerAdapter(Add_Lab_Room_Activity.this, R.layout.sector_items, arrStateModel);

//        theoratical_hours_verify.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {
//                if (!practical_hours_verify.getText().toString().equalsIgnoreCase("")) {
//                    int area = Integer.parseInt(practical_hours_verify.getText().toString()) * Integer.parseInt(editable.toString());
//                    total_hours_verify.setText("" + area);
//                }
//            }
//        });
//        practical_hours_verify.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {
//                if (!theoratical_hours_verify.getText().toString().equalsIgnoreCase("")) {
//                    int area = Integer.parseInt(theoratical_hours_verify.getText().toString()) * Integer.parseInt(editable.toString());
//                    total_hours_verify.setText("" + area);
//
//                }
//            }
//        });
    }
    private void setSectorSpinner() {
        RequestQueue queue = Volley.newRequestQueue(Add_Lab_Room_Activity.this, SSLTrustHelper.getTrustAllStack());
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
                Utilities.handleVolleyError(Add_Lab_Room_Activity.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(Add_Lab_Room_Activity.this));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setCourseSpinner() {
        RequestQueue queue = Volley.newRequestQueue(Add_Lab_Room_Activity.this, SSLTrustHelper.getTrustAllStack());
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
                Utilities.handleVolleyError(Add_Lab_Room_Activity.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(Add_Lab_Room_Activity.this));
                params.put("sector_id", "" + sectorID);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void getTrainingCenterList(final String courseCode) {

        progressBar.setVisibility(View.VISIBLE);
        RequestQueue queue = Volley.newRequestQueue(Add_Lab_Room_Activity.this, SSLTrustHelper.getTrustAllStack());
        no_data_found.setVisibility(View.VISIBLE);
        no_data_found_text.setText("Please Wait...");

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.MACHINE, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        // JSONObject json = new JSONObject();
                        JSONArray jsonArray = ja.getJSONArray("data");
                        if (jsonArray.length() != 0) {
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                Infrastructure infrastructure = new Infrastructure();
                                infrastructure.setMachineName(jsonObject.getString("MachineName"));
                                infrastructure.setMachineId(jsonObject.getString("machine_id"));
                                infrastructure.setMachineNameVerify(jsonObject.getString("machine_no"));
                                machine_id_list.add(jsonObject.getString("machine_id"));
                                if (!jsonObject.getString("machine_no").equalsIgnoreCase("")) {
                                    machine_verify_list.add(jsonObject.getString("machine_no"));
                                }
                                InfrastructureList.add(infrastructure);
                            }
                            if (InfrastructureList.size() != 0) {
                                no_data_found.setVisibility(View.GONE);
                                adapter.notifyDataSetChanged();
                            } else {
                                no_data_found.setVisibility(View.VISIBLE);
                                no_data_found_text.setText("No Data Found");
                            }
                        } else {
                            isLastPage = true;
                        }

                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        Toast.makeText(Add_Lab_Room_Activity.this, ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.setVisibility(View.GONE);
                Utilities.handleVolleyError(Add_Lab_Room_Activity.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(Add_Lab_Room_Activity.this));
                params.put("pia_id", session.getORGID());
                params.put("tc_id", session.getCenterID());
                params.put("class_id", "" + room_id);
                params.put("course_id", "" + Course_id);
                params.put("page", "" + 0);
                params.put("course_code", courseCode);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    private void add_adapter() {
        Log.e("InfrastructureList", "" + InfrastructureList.size());

        adapter = new Lab_Machine_Adapter(Add_Lab_Room_Activity.this, InfrastructureList, isSubmitted);
        //  adapter.addLoadingFooter();
        lab_machine_recycler_view.setAdapter(adapter);
        lab_machine_recycler_view.setFocusable(true);
        lab_machine_recycler_view.setFocusableInTouchMode(true);

        adapter.notifyDataSetChanged();


    }

    private void addRequest() {
        MyProgressDialog.showDialog(Add_Lab_Room_Activity.this);
        RequestQueue queue = Volley.newRequestQueue(Add_Lab_Room_Activity.this, SSLTrustHelper.getTrustAllStack());
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.LAB_ROOM_LIST,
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
                            if (jsonObject.getString("status").equalsIgnoreCase("Data save successfully")) {
                                JSONObject jasr = jsonObject.getJSONObject("data");
                                JSONObject json_classroom = jasr.getJSONObject("TotalLabRoom");
                                isSubmitted = jasr.getInt("isSubmitted");
                                lab_image_count = jasr.getInt("labImgCount");
                                lab_machine_image_count = jasr.getInt("MachineImgCount");
                                JSONObject job = json_classroom.getJSONObject("detail");
                                CourseSpinnerModel model = new CourseSpinnerModel();
                                room_id = ("" + job.getString("id"));
                                CourseCode = ("" + job.getString("course_code"));
                                Center_name.setText("" + CourseCode);
                                Course_id = ("" + job.getString("courseid"));

                                Course_name = (job.getString("course_name"));
                                Sector_name = (job.getString("sector_name"));

//                                sector_name.setText("" + Sector_name);
//                                State_name.setText("" + job.getString("width"));
//                                class_room.setText("" + job.getString("length"));
//                                DistrictName.setText("" + job.getString("area_min"));
//                                classroom_course.setText("" + job.getString("NoOfMachines"));
//                                NSQF_level.setText("" + job.getString("cctv"));

//                                State_name.setEnabled(false);
//                                class_room.setEnabled(false);
//                                Center_name.setEnabled(false);


                                try {
                                    JSONObject json_decision = job.getJSONObject("DecisionDetail");
                                    if (json_decision.getString("remarks").equalsIgnoreCase("")) {

                                    } else {
                                        remarks_class.setText("" + json_decision.getString("remarks"));

                                    }
                                } catch (JSONException e) {
                                    remarks_class.setEnabled(true);

                                    e.printStackTrace();
                                }
                                if (job.getString("verifyWidth").equalsIgnoreCase("")) {
                                    theoratical_hours_verify.setText("");
                                } else {

                                    theoratical_hours_verify.setText("" + job.getString("verifyWidth"));
                                }
                                if (job.getString("verifyLength").equalsIgnoreCase("")) {
                                    practical_hours_verify.setText("");
                                } else {

                                    practical_hours_verify.setText("" + job.getString("verifyLength"));
                                }
                                if (job.getString("verifyPrescribed").equalsIgnoreCase("")) {
                                    prescribed_verify.setText("");
                                } else {

                                    prescribed_verify.setText("" + job.getString("verifyPrescribed"));
                                }
                                if (job.getString("verifyArea").equalsIgnoreCase("")) {
                                    total_hours_verify.setText("");
                                } else {

                                    total_hours_verify.setText("" + job.getString("verifyArea"));
                                }
                                if (job.getString("verifyno_of_cctv").equalsIgnoreCase("")) {
                                    nsqf_count_verify.setText("");
                                } else {

                                    nsqf_count_verify.setText("" + job.getString("verifyno_of_cctv"));
                                }

                                try {

                                    if (job.getString("verifyNo_of_machines").equalsIgnoreCase("")) {
                                        classroom_count_verify.setText("");
                                    } else {

                                        classroom_count_verify.setText("" + job.getString("verifyNo_of_machines"));
                                    }
                                } catch (JSONException e) {
                                    model.setVerifyClass_Room("N/A");
                                    model.setVerifyLabs("N/A");
                                }

                                if (!job.getString("roomremarks").equalsIgnoreCase("")) {

                                    remarks_class.setText("" + job.getString("roomremarks"));

                                }
                                if (isSubmitted != 0) {
                                    remarks_class.setEnabled(false);
                                    remark_layout.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                    classroom_count_verify.setEnabled(false);
                                    classroom_count_verify.setBackgroundColor(0);
                                    prescribed_verify.setEnabled(false);
                                    prescribed_verify.setBackgroundColor(0);
                                    nsqf_count_verify.setEnabled(false);
                                    nsqf_count_verify.setBackgroundColor(0);
                                    total_hours_verify.setEnabled(false);
                                    total_hours_verify.setBackgroundColor(0);
                                    practical_hours_verify.setEnabled(false);
                                    practical_hours_verify.setBackgroundColor(0);
                                    theoratical_hours_verify.setEnabled(false);
                                    theoratical_hours_verify.setBackgroundColor(0);
                                } else {
                                    remarks_class.setEnabled(true);
                                    remark_layout.setBackgroundResource(R.drawable.selector_background);
                                    classroom_count_verify.setEnabled(true);
                                    classroom_count_verify.setBackgroundResource(R.drawable.selector_background);
                                    prescribed_verify.setEnabled(true);
                                    prescribed_verify.setBackgroundResource(R.drawable.selector_background);
                                    nsqf_count_verify.setEnabled(true);
                                    nsqf_count_verify.setBackgroundResource(R.drawable.selector_background);
                                    total_hours_verify.setEnabled(true);
                                    total_hours_verify.setBackgroundResource(R.drawable.selector_background);
                                    practical_hours_verify.setEnabled(true);
                                    practical_hours_verify.setBackgroundResource(R.drawable.selector_background);
                                    theoratical_hours_verify.setEnabled(true);
                                    theoratical_hours_verify.setBackgroundResource(R.drawable.selector_background);
                                }

                                JSONArray json_array = job.getJSONArray("image");
                                image_classroom = new ArrayList<>();
                                for (int k = 0; k < json_array.length(); k++) {
                                    JSONObject jsonObject1 = json_array.getJSONObject(k);
                                    CourseSpinnerModel model_image = new CourseSpinnerModel();
                                    String Image_Path = CommonUrl.IMAGE_URL + jsonObject1.getString("image_url") + jsonObject1.getString("image");
                                    Log.e("ROOM IMAGE", "" + Image_Path);
                                    IMAGE_PATH = jsonObject1.getString("image_url");
                                    model.setImage_path(IMAGE_PATH);
                                    model_image.setImageType("Classroom");
                                    model_image.setImage_path(jsonObject1.getString("image_url"));
                                    model_image.setImage(jsonObject1.getString("image"));
                                    image_classroom.add(model_image);
                                    model.setImage(Image_Path);
                                }

                                courseCode = job.getString("course_code");

                                InfrastructureList.clear();
                                getTrainingCenterList(courseCode);


                            } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                                // Toast.makeText(getActivity(), jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            MyProgressDialog.hideDialog();
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        MyProgressDialog.hideDialog();
                        Utilities.handleVolleyError(Add_Lab_Room_Activity.this, error);
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", session.getUserID());
                params.put("device_id", session.getDeviceId(Add_Lab_Room_Activity.this));
                params.put("org_id", session.getORGID());
                params.put("centerid", session.getCenterID());
                params.put("course_id", session.getCourseId());
                params.put("ref_id", session.getRoomId());

                Log.e("PARAM_lab", "" + params.toString());

                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }
    private void submitLabRommData() {
        MyProgressDialog.showDialog(Add_Lab_Room_Activity.this);
        RequestQueue queue = Volley.newRequestQueue(Add_Lab_Room_Activity.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.ADD_LAB_ROOM, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    MyProgressDialog.hideDialog();
                    JSONObject jsonObject = new JSONObject(response);

                    lab_name.setText("");
                    sectorState.setAdapter(null);
                    courseSpinner.setAdapter(null);
                    coursecode_count_verify.setText("");
                    total_hours_verify.setText("");
                    classroom_count_verify.setText("");
                    nsqf_count_verify.setText("");

                    remarks_class.setText("");

                    Toast.makeText(Add_Lab_Room_Activity.this, "" + jsonObject.getString("status"), Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(Add_Lab_Room_Activity.this, Add_Lab_Image_Activity.class);
                    intent.putExtra("Course_type", session.getCourseType());
                    intent.putExtra("Course_name", session.getCourseName());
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
                Utilities.handleVolleyError(Add_Lab_Room_Activity.this, error);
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
                params.put("device_id", session.getDeviceId(Add_Lab_Room_Activity.this));
                params.put("CourseID", coueseID);
                params.put("CourseCode", courseCode);
                params.put("CourseName", lab_name.getText().toString());// Enter Class Name
                params.put("Area", total_hours_verify.getText().toString());
                params.put("No_of_machines", classroom_count_verify.getText().toString());
                params.put("no_of_cctv", nsqf_count_verify.getText().toString());

                params.put("remarks", remarks_class.getText().toString());
                params.put("latitude", "" + gpsTracker.getLatitude());
                params.put("longitude", "" + gpsTracker.getLongitude());
                params.put("subModule", "Labs");
                params.put("module_name", "Labs");
                Log.e("Add labroom",""+params.toString());
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.View_icon) {
            /*  Intent intent = new Intent(Add_Lab_Room_Activity.this, Add_Lab_Image_Activity.class);
                intent.putExtra("Course_type", session.getCourseType());
                intent.putExtra("Course_name", session.getCourseName());
                intent.putExtra("isSubmitted", isSubmitted);
                session.setCourseId("" + session.getCourseId());
                session.setRoomId("" + session.getRoomId());
                startActivity(intent);*/
        } else if (id == R.id.upload_layout) {
            Intent intents = new Intent(Add_Lab_Room_Activity.this, Lab_machine_image_activity.class);
            intents.putExtra("Course_type", session.getCourseType());
            intents.putExtra("Course_name", session.getCourseName());
            intents.putExtra("isSubmitted", isSubmitted);
            session.setCourseId("" + session.getCourseId());
            session.setRoomId("" + session.getRoomId());
            startActivity(intents);
        } else if (id == R.id.decision_Submit) {
            submitLabRommData();
        }


    }

    private boolean getLocation() {
        gpsTracker = new GPSTracker(Add_Lab_Room_Activity.this);
        if (gpsTracker.canGetLocation()) {
            return true;
        } else {

            gpsTracker.showSettingsAlert();
            return false;
        }
    }

    private void setVerificationData(String courseNmae) throws Exception {
        if (Common.getLocationPermission(Add_Lab_Room_Activity.this)) {
            getLocation();
        }
        MyProgressDialog.showDialog(Add_Lab_Room_Activity.this);

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("user_id", session.getUserID())
                .addFormDataPart("device_id", session.getDeviceId(Add_Lab_Room_Activity.this))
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
        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(CommonUrl.VERIFICATION)
                .post(requestBody)
                .build();


        Log.e("course_verify", "" + jArray.toString());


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

    private void setVerificationMachineData() throws Exception {
        if (Common.getLocationPermission(Add_Lab_Room_Activity.this)) {
            getLocation();
        }
        MyProgressDialog.showDialog(Add_Lab_Room_Activity.this);

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("user_id", session.getUserID())
                .addFormDataPart("device_id", session.getDeviceId(Add_Lab_Room_Activity.this))
                .addFormDataPart("tc_id", "" + session.getCenterID())
                .addFormDataPart("class_id", "" + room_id)
                .addFormDataPart("org_id", "" + session.getORGID())
                .addFormDataPart("course_id", "" + Course_id)
                .addFormDataPart("machine_verify", jArray_machine.toString())
                .build();
        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(CommonUrl.SUBMIT_MACHINE)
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
    public void onResume() {
        super.onResume();
        if (ConnectivityReceiver.isConnected()) {
            InfrastructureList.clear();

            //addRequest();
//            getTrainingCenterList(currentPage);

        } else {
            Toast.makeText(Add_Lab_Room_Activity.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
        }
        MyApplication.getInstance().setConnectivityListener(this);


    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected) {
            //addRequest();
        }

    }
}
