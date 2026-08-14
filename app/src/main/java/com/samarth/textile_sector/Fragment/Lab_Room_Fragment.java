package com.samarth.textile_sector.Fragment;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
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
import com.samarth.textile_sector.Activity.Lab_Image_Activity;
import com.samarth.textile_sector.Activity.Lab_machine_image_activity;
import com.samarth.textile_sector.Activity.MyApplication;
import com.samarth.textile_sector.Adapter.Lab_Machine_Adapter;
import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.GPSTracker;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.CourseSpinnerModel;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;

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

import static android.app.Activity.RESULT_OK;

public class Lab_Room_Fragment extends Fragment implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {

    View view;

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
    public TextView sector_name, room_name, no_of_seats, classroom_course, no_of_batch, prescribed, NSQF_level, labs_course, State_name, Center_name, infrastructureName, class_room, DistrictName, trainer_experience, trainer_training;
    LinearLayout upload_layout, View_icon;
    RecyclerView lab_machine_recycler_view;
    EditText remarks_class, total_hours_verify, no_of_batch_proposed_verify, practical_hours_verify, prescribed_verify, theoratical_hours_verify, nsqf_count_verify, coursecode_count_verify, classroom_count_verify, lab_count_verify;
    LinearLayout remark_layout;
    String remarks_count;

    public static Lab_Room_Fragment newInstance() {
        Lab_Room_Fragment fragment = new Lab_Room_Fragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.course_listview_new_row_lab, container, false);
        session = new Session(getActivity());
        TrainingCenterActivity.toolbar_tittle.setText("" + session.getCourseName());
        InfrastructureList = new ArrayList<>();
        machine_id_list = new ArrayList<>();
        machine_verify_list = new ArrayList<>();
        map_machine = new HashMap<>();
        progress = new ProgressDialog(getActivity());


        getFields();
        decision_Submit.setOnClickListener(this);


                    InfrastructureList.clear();
            addRequest();
//getTrainingCenterList("AMH/Q2301");
        return view;
    }

    private void getFields() {
        lab_machine_recycler_view = (RecyclerView) view.findViewById(R.id.lab_machine_recycler_view);
        progressBar = (ProgressBar) view.findViewById(R.id.main_progress);
        no_data_found = (LinearLayout) view.findViewById(R.id.no_data_found);
        no_data_found_text = (TextView) view.findViewById(R.id.no_data_found_text);
        linearLayoutManager = new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false);
        lab_machine_recycler_view.setLayoutManager(linearLayoutManager);

        lab_machine_recycler_view.setItemAnimator(new DefaultItemAnimator());
        remark_layout = (LinearLayout) view.findViewById(R.id.remark_layout);


        add_adapter();
        decision_Submit = (Button) view.findViewById(R.id.decision_Submit);
        infrastructureName = (TextView) view.findViewById(R.id.course_list);
        Center_name = (TextView) view.findViewById(R.id.course_code_list);
        State_name = (TextView) view.findViewById(R.id.theoriticat_hours_training);
        room_name = (TextView) view.findViewById(R.id.room_name);
        sector_name = (TextView) view.findViewById(R.id.sector_name);
        labs_course = (TextView) view.findViewById(R.id.labs_course);
        classroom_course = (TextView) view.findViewById(R.id.classroom_course);
        NSQF_level = (TextView) view.findViewById(R.id.NSQF_level);
        prescribed = (TextView) view.findViewById(R.id.prescribed);
        no_of_batch = (TextView) view.findViewById(R.id.no_of_batch);
        class_room = (TextView) view.findViewById(R.id.practical_hour_list);
        DistrictName = (TextView) view.findViewById(R.id.course_total_hour_list);
        View_icon = (LinearLayout) view.findViewById(R.id.View_icon);
        upload_layout = (LinearLayout) view.findViewById(R.id.upload_layout);
        lab_count_verify = (EditText) view.findViewById(R.id.lab_count_verify);
        remarks_class = (EditText) view.findViewById(R.id.remarks_class);
        classroom_count_verify = (EditText) view.findViewById(R.id.classroom_count_verify);
        coursecode_count_verify = (EditText) view.findViewById(R.id.coursecode_count_verify);
        nsqf_count_verify = (EditText) view.findViewById(R.id.nsqf_count_verify);
        theoratical_hours_verify = (EditText) view.findViewById(R.id.theoratical_hours_verify);
        prescribed_verify = (EditText) view.findViewById(R.id.prescribed_verify);
        practical_hours_verify = (EditText) view.findViewById(R.id.practical_hours_verify);
        no_of_batch_proposed_verify = (EditText) view.findViewById(R.id.no_of_batch_proposed_verify);
        total_hours_verify = (EditText) view.findViewById(R.id.total_hours_verify);
        View_icon.setOnClickListener(this);
        upload_layout.setOnClickListener(this);


        theoratical_hours_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (!practical_hours_verify.getText().toString().equalsIgnoreCase("")) {
                    int area = Integer.parseInt(practical_hours_verify.getText().toString()) * Integer.parseInt(editable.toString());
                    total_hours_verify.setText("" + area);
                }
            }
        });
        practical_hours_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (!theoratical_hours_verify.getText().toString().equalsIgnoreCase("")) {
                    int area = Integer.parseInt(theoratical_hours_verify.getText().toString()) * Integer.parseInt(editable.toString());
                    total_hours_verify.setText("" + area);

                }
            }
        });
    }

    private void getTrainingCenterList(final String courseCode) {
        progressBar.setVisibility(View.VISIBLE);
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        no_data_found.setVisibility(View.VISIBLE);
        no_data_found_text.setText("Please Wait...");

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.MACHINE, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                try {
                    Log.d("lab room","machines response="+response);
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
                                Log.d("lab","array pos="+i+" number="+infrastructure.getMachineNameVerify());

                            }
                            if (InfrastructureList.size() != 0) {
                                no_data_found.setVisibility(View.GONE);
                                adapter.setMovies(InfrastructureList);
                                adapter.notifyDataSetChanged();
                            } else {
                                no_data_found.setVisibility(View.VISIBLE);
                                no_data_found_text.setText("No Data Found");
                            }
                        } else {
                            isLastPage = true;
                        }

                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        Toast.makeText(getActivity(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.setVisibility(View.GONE);
                Utilities.handleVolleyError(getActivity(), error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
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

        adapter = new Lab_Machine_Adapter(this,getActivity(), InfrastructureList, isSubmitted);
        //  adapter.addLoadingFooter();
        lab_machine_recycler_view.setAdapter(adapter);
//        lab_machine_recycler_view.setFocusable(true);
//        lab_machine_recycler_view.setFocusableInTouchMode(true);

        adapter.notifyDataSetChanged();


    }

    private void addRequest() {
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity());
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
                                Room_name = (job.getString("roomname"));
                                Course_name = (job.getString("course_name"));
                                Sector_name = (job.getString("sector_name"));
                                infrastructureName.setText("" + Room_name);
                                room_name.setText("" + Course_name);
                                sector_name.setText("" + Sector_name);
                                State_name.setText("" + job.getString("width"));
                                class_room.setText("" + job.getString("length"));
                                DistrictName.setText("" + job.getString("area_min"));
                                classroom_course.setText("" + job.getString("NoOfMachines"));
                                NSQF_level.setText("" + job.getString("cctv"));
                                //prescribed.setText(""+job.getString("cctv"));

                                State_name.setEnabled(false);
                                class_room.setEnabled(false);
                                Center_name.setEnabled(false);
                                DistrictName.setEnabled(false);
                                NSQF_level.setEnabled(false);
                                // prescribed.setEnabled(false);
                                classroom_course.setEnabled(false);
                                /*State_name.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                class_room.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                Center_name.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                DistrictName.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                classroom_course.setBackgroundColor(Color.parseColor("#D3D3D3"));*/
                                try {
                                    JSONObject json_decision = job.getJSONObject("DecisionDetail");

                                   Log.d("lab","decision="+json_decision);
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
                                   // total_hours_verify.setText("");
                                } else {

                                    total_hours_verify.setText("" + job.getString("verifyArea"));
                                }
                                if (job.getString("verifyno_of_cctv").equalsIgnoreCase("")) {
                                   // nsqf_count_verify.setText("");
                                } else {

                                    nsqf_count_verify.setText("" + job.getString("verifyno_of_cctv"));
                                }

                                try {

                                    if (job.getString("verifyNo_of_machines").equalsIgnoreCase("")) {
                                        //classroom_count_verify.setText("");
                                    } else {

                                        classroom_count_verify.setText("" + job.getString("verifyNo_of_machines"));
                                    }
                                } catch (JSONException e) {
                                    model.setVerifyClass_Room("N/A");
                                    model.setVerifyLabs("N/A");
                                }

                                if (!job.getString("roomremarks").equalsIgnoreCase("")) {

//                                    remarks_class.setText("" + job.getString("roomremarks"));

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

                                String courseCode = job.getString("course_code");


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
                        Utilities.handleVolleyError(getActivity(), error);
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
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


    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.View_icon) {
            //                Lab_Image_Fragment classrom_lab_image_fragment = new Lab_Image_Fragment();
//                Bundle bundle = new Bundle();
//                bundle.putString("Course_type", session.getCourseType());
//                bundle.putString("Course_name", session.getCourseName());
//                bundle.putInt("isSubmitted", isSubmitted);
//
//                session.setCourseId("" + session.getCourseId());
//                session.setRoomId("" + session.getRoomId());
//
//
//                classrom_lab_image_fragment.setArguments(bundle);
//                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
//
//                transactions.replace(R.id.flContent, (Fragment) classrom_lab_image_fragment).addToBackStack("tag").commit();


            Intent intent = new Intent(getActivity(), Lab_Image_Activity.class);
            intent.putExtra("Course_type", session.getCourseType());
            intent.putExtra("Course_name", session.getCourseName());
            intent.putExtra("isSubmitted", isSubmitted);
            session.setCourseId("" + session.getCourseId());
            session.setRoomId("" + session.getRoomId());
            startActivityForResult(intent, 211);
        } else if (id == R.id.upload_layout) {
            Intent intents = new Intent(getActivity(), Lab_machine_image_activity.class);
            intents.putExtra("Course_type", session.getCourseType());
            intents.putExtra("Course_name", session.getCourseName());
            intents.putExtra("isSubmitted", isSubmitted);
            session.setCourseId("" + session.getCourseId());
            session.setRoomId("" + session.getRoomId());
            startActivity(intents);

//                Lab_Veryfy_Image_Fragment layout = new Lab_Veryfy_Image_Fragment();
//                Bundle bundles = new Bundle();
//                bundles.putString("Course_type", session.getCourseType());
//                bundles.putString("Course_name", session.getCourseName());
//                bundles.putInt("isSubmitted", isSubmitted);
//                session.setCourseId("" + session.getCourseId());
//                session.setRoomId("" + session.getRoomId());
//
//
//                layout.setArguments(bundles);
//                FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
//
//                transaction.replace(R.id.flContent, (Fragment) layout).addToBackStack("tag").commit();
        } else if (id == R.id.decision_Submit) {
            jArray = new JSONArray();
            JSONObject jGroup = new JSONObject();// /sub Object
            try {

                jGroup.put("CourseID", Course_id);
                jGroup.put("CourseCode", CourseCode);
                jGroup.put("CourseName", Course_name);
                   /* jGroup.put("Length", practical_hours_verify.getText().toString());
                    jGroup.put("Width", theoratical_hours_verify.getText().toString());*/
                jGroup.put("Area", total_hours_verify.getText().toString());
                if (session.getCourseType().equalsIgnoreCase("Labs")) {
                    jGroup.put("No_of_machines", classroom_count_verify.getText().toString());
                } else {
                    jGroup.put("No_of_seats", classroom_count_verify.getText().toString());
                }
                  /*  jGroup.put("Trai_Per_day","");
                    jGroup.put("No_of_batch", "");*/
                jGroup.put("no_of_cctv", nsqf_count_verify.getText().toString());
                jGroup.put("Prescribed", prescribed_verify.getText().toString());

                jArray.put(jGroup);
                Log.e("LAB PARAM", "" + jArray.toString());
                Log.e("LAB Machine", "" + map_machine.toString());
                if (map_machine.size() != 0) {
                    jArray_machine = new JSONArray();
                    for (Map.Entry entrys : map_machine.entrySet()) {
                        for (int i = 0; i < map_machine.get(entrys.getKey()).size(); i++) {
                            JSONObject jGroup_machine = new JSONObject();// /sub Object
                            try {
                                jGroup_machine.put("Machine_id", map_machine.get(entrys.getKey()).get(i).getMachineId());
                                jGroup_machine.put("Machine_Verify", map_machine.get(entrys.getKey()).get(i).getMachineNameVerify());


                                jArray_machine.put(jGroup_machine);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    Log.e("LAB Machine Array", "" + jArray_machine.toString());

                }
                if (total_hours_verify.getText().toString().equalsIgnoreCase("")) {
                    Toast.makeText(getActivity(), "Please Enter Area(in Sq ft.)", Toast.LENGTH_SHORT).show();
                } else if (classroom_count_verify.getText().toString().equalsIgnoreCase("")) {
                    Toast.makeText(getActivity(), "Please Enter No. of Machines", Toast.LENGTH_SHORT).show();
                } else if (nsqf_count_verify.getText().toString().equalsIgnoreCase("")) {
                    Toast.makeText(getActivity(), "Please Enter No. of CCTV", Toast.LENGTH_SHORT).show();
                } else if (jArray.length() == 0) {
                    Toast.makeText(getActivity(), "Firstly please add verification data in lab ", Toast.LENGTH_SHORT).show();
                } else if (remarks_class.getText().toString().length() == 0) {
                    Toast.makeText(getActivity(), "Firstly please add remarks in lab  ", Toast.LENGTH_SHORT).show();
                } else {
                    if (machine_verify_list.size() == 0) {
//                            if (machine_id_list.size() != jArray_machine.length()) {
//                                Toast.makeText(getActivity(), "Firstly please add all machine verify data in lab  ", Toast.LENGTH_SHORT).show();
//                            }
//                            else
//                            {
                        if (lab_image_count == 0) {
                            Toast.makeText(getActivity(), "Please add verify lab image ", Toast.LENGTH_SHORT).show();
                        } else if (lab_machine_image_count == 0) {
                            Toast.makeText(getActivity(), "Please add verify lab machine image ", Toast.LENGTH_SHORT).show();
                        } else if (remarks_class.getText().toString().equalsIgnoreCase("")) {
                            Toast.makeText(getActivity(), "Please fill Decision & Remarks in Lab ", Toast.LENGTH_SHORT).show();
                        } else {
                            setVerificationMachineData();

                            setVerificationData("Labs");
                            Log.d("lab", "saving remark value=" + remarks_class.getText().toString());
                            Common.saveRemarks(getActivity(), room_id, "Course Details", session.getCourseType(), "", remarks_class.getText().toString(), session.getCourseType());
                        }
//                            }


                    } else {
                        try {
                            if (lab_image_count == 0) {
                                Toast.makeText(getActivity(), "Please add verify lab image ", Toast.LENGTH_SHORT).show();
                            } else if (lab_machine_image_count == 0) {
                                Toast.makeText(getActivity(), "Please add verify lab machine image ", Toast.LENGTH_SHORT).show();
                            } else if (remarks_class.getText().toString().equalsIgnoreCase("")) {
                                Toast.makeText(getActivity(), "Please fill Decision & Remarks in Lab ", Toast.LENGTH_SHORT).show();
                            } else {
                                if (jArray.length() != 0) {
                                    try {
                                        setVerificationMachineData();
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    setVerificationData("Labs");
                                    Common.saveRemarks(getActivity(), room_id, "Course Details", session.getCourseType(), "", remarks_class.getText().toString(), session.getCourseType());
                                }
                            }
                        } catch (Exception e) {
                            Toast.makeText(getActivity(), "Please first check images in lab and lab machine", Toast.LENGTH_SHORT).show();
                        }

                    }
                }

            } catch (JSONException e) {
                e.printStackTrace();
            } catch (Exception e) {
                MyProgressDialog.hideDialog();
                e.printStackTrace();
            }
        }


    }

    private boolean getLocation() {
        gpsTracker = new GPSTracker(getActivity());
        if (gpsTracker.canGetLocation()) {
            return true;
        } else {

            gpsTracker.showSettingsAlert();
            return false;
        }
    }

    private void setVerificationData(String courseNmae) throws Exception {
        if (Common.getLocationPermission(getActivity())) {
            getLocation();
        }
        MyProgressDialog.showDialog(getActivity());

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("user_id", session.getUserID())
                .addFormDataPart("device_id", session.getDeviceId(getActivity()))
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


        OkHttpClient okHttpClient = MyApplication.getOkHttpClient();
        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, final IOException e) {

                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        MyProgressDialog.hideDialog();
                    }
                });
            }

            @Override
            public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                getActivity().runOnUiThread(new Runnable() {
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
        if (Common.getLocationPermission(getActivity())) {
            getLocation();
        }
        MyProgressDialog.showDialog(getActivity());

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("user_id", session.getUserID())
                .addFormDataPart("device_id", session.getDeviceId(getActivity()))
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

        OkHttpClient okHttpClient = MyApplication.getOkHttpClient();
        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, final IOException e) {

                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        MyProgressDialog.hideDialog();
                    }
                });
            }

            @Override
            public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                final String resp=response.body().string();
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            try {
                                JSONObject jsonObject = new JSONObject(resp);
                                Log.e("RESPONSE CLASSROOM", "" + resp);
                                //Toast.makeText(getActivity(), "" + jsonObject, Toast.LENGTH_SHORT).show();
                                MyProgressDialog.hideDialog();
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        } catch (Exception e) {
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
//            InfrastructureList.clear();
//            addRequest();
//            getTrainingCenterList(currentPage);

        } else {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
        }
        MyApplication.getInstance().setConnectivityListener(this);

//        getView().setFocusableInTouchMode(true);
//        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {

            /* private boolean doubleBackToExitPressedOnce;*/

            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP
                        && keyCode == KeyEvent.KEYCODE_BACK) {


                    CourseFragment coursesDetailTab = new CourseFragment(3);
                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();


                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected) {
            addRequest();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 211 && resultCode == RESULT_OK){
            Log.e("Lab_Room_Fragment",Common.labImageCount+"");
            lab_image_count = Common.labImageCount;
            Common.labImageCount = 0;
        }
        else if (requestCode == 212 && resultCode == RESULT_OK){
            Log.e("Lab_Room_Fragment",Common.machineImageCount+"");
            lab_machine_image_count = Common.machineImageCount;
            Common.machineImageCount = 0;
        }
    }
}
