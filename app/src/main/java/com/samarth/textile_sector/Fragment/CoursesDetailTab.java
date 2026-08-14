package com.samarth.textile_sector.Fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.samarth.textile_sector.Activity.MyApplication;
import com.samarth.textile_sector.Adapter.CourseDetailAdapter;
import com.samarth.textile_sector.Adapter.CourseSpinnerAdapter;
import com.samarth.textile_sector.Adapter.Course_Detail_Adapter;
import com.samarth.textile_sector.Adapter.Course_lab_detail;
import com.samarth.textile_sector.Adapter.SectorSpinnerAdapter;
import com.samarth.textile_sector.Adapter.TrainingCenterListAdapter;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.ExpendableListViews;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.CourseSpinnerModel;
import com.samarth.textile_sector.Model.SpinnerModel;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;
import com.samarth.textile_sector.helper.ImageUtils;
import com.samarth.textile_sector.helper.RealPathUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


@SuppressLint("ValidFragment")
public class CoursesDetailTab extends Fragment implements View.OnClickListener, AdapterView.OnItemSelectedListener, ConnectivityReceiver.ConnectivityReceiverListener {
    View view;
    Spinner spinnerSector, spinnerCourse;
    Context context;
    private Bitmap mBitmap;
    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    private static final int REQUEST_GALLERY = 1002;
    private final CharSequence[] items = {"Take Photo"};
    private LinearLayout upload_total_classromm;
    private Uri selectedImageUri;
    public static String realPath, realPath1;
    public static String sectorID, sectorName, courseName, courseID;
    Spinner decision_making;
    String desision, IMAGE_TYPE, IMAGE_PATH;
    JSONArray jArray;
    public static HashMap<String, ArrayList<CourseSpinnerModel>> map_course;
    ArrayList<CourseSpinnerModel> walletlist;
    ArrayList<CourseSpinnerModel> walletlist_lab;
    ArrayList<CourseSpinnerModel> walletlist_classroom;
    ProgressDialog progress;
    Course_Detail_Adapter adapter;
    CourseDetailAdapter adapters;
    Course_lab_detail adapter_lab;
    ExpendableListViews listview_classroom, listview_lab;
    ExpendableListViews listview;
    HashMap<String, String> user_id, org_id;
    LinearLayout classroom_layout, no_data_found,no_data_found_lab,no_data_found_class,course_gone1, course_gone2, lab_layout, courses_layout, linearCourse;
    HorizontalScrollView linearCourseList;
    EditText remarks;
    Button buttonAddCourse, buttonCourseSubmit, buttonCourseNext;
    int position;
    ArrayList<CourseSpinnerModel> image_classroom,image_labroom,image_verify_classroom,image_verify_labroom;
    ArrayList<String> arrSectorString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrSectrorModel;
    SectorSpinnerAdapter sectorSpinerAdapter;


    ArrayList<String> arrCourseString = new ArrayList<String>();
    private ArrayList<CourseSpinnerModel> arrCourseModel;
    CourseSpinnerAdapter courseSpinerAdapter;
    LinearLayout decision_making_layout, course_layout;

    Session session;


    @SuppressLint("ValidFragment")
    public CoursesDetailTab(int position) {
        this.position = position;
    }

    public CoursesDetailTab newInstance() {

        CoursesDetailTab fragment = new CoursesDetailTab(position);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build();
        StrictMode.setThreadPolicy(policy);
        view = inflater.inflate(R.layout.courses_detail, container, false);
        TrainingCenterActivity.toolbar_tittle.setText(TrainingCenterListAdapter.tcName);
        session = new Session(getActivity());
        map_course = new HashMap<>();

        fieldIntialized();


        buttonAddCourse.setOnClickListener(this);
        buttonCourseNext.setOnClickListener(this);
        buttonCourseSubmit.setOnClickListener(this);


        //   adapter.updateData(1, "IMAGE");

        return view;
    }

    public void fieldIntialized() {
        listview = (ExpendableListViews) view.findViewById(R.id.listview_data);
        lab_layout = (LinearLayout) view.findViewById(R.id.lab_layout);
        course_gone1 = (LinearLayout) view.findViewById(R.id.course_gone1);
        no_data_found = (LinearLayout) view.findViewById(R.id.no_data_found);
        no_data_found_class = (LinearLayout) view.findViewById(R.id.no_data_found_class);
        no_data_found_lab = (LinearLayout) view.findViewById(R.id.no_data_found_lab);
        course_gone2 = (LinearLayout) view.findViewById(R.id.course_gone2);
        decision_making_layout = (LinearLayout) view.findViewById(R.id.decision_making_layout);
        course_layout = (LinearLayout) view.findViewById(R.id.course_layout);
        classroom_layout = (LinearLayout) view.findViewById(R.id.classroom_layout);
        courses_layout = (LinearLayout) view.findViewById(R.id.courses_layout);
        remarks = (EditText) view.findViewById(R.id.remarks);
        listview_lab = (ExpendableListViews) view.findViewById(R.id.listview_lab);
        listview_classroom = (ExpendableListViews) view.findViewById(R.id.listview_classroom);
        spinnerSector = (Spinner) view.findViewById(R.id.spinner_sector);
        spinnerCourse = (Spinner) view.findViewById(R.id.spinner_course);
        buttonAddCourse = (Button) view.findViewById(R.id.add_course);
        buttonCourseNext = (Button) view.findViewById(R.id.course_next_button);
        buttonCourseSubmit = (Button) view.findViewById(R.id.course_Submit);
        linearCourse = (LinearLayout) view.findViewById(R.id.course);
        linearCourseList = (HorizontalScrollView) view.findViewById(R.id.courseList);
        course_gone1.setVisibility(View.GONE);
        walletlist = new ArrayList<>();
        walletlist_lab = new ArrayList<>();
        walletlist_classroom = new ArrayList<>();

        arrSectrorModel = new ArrayList<SpinnerModel>();
        arrCourseModel = new ArrayList<CourseSpinnerModel>();
        sectorSpinerAdapter = new SectorSpinnerAdapter(getActivity(), R.layout.sector_items, arrSectrorModel);
        courseSpinerAdapter = new CourseSpinnerAdapter(getActivity(), R.layout.sector_items, arrCourseModel);

        if (ConnectivityReceiver.isConnected()) {
            setSectorData();
            checkSpinner();
            addRequest();
        } else {
            Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
        }
       /* if (position == 4) {
            course_layout.setVisibility(View.GONE);
            lab_layout.setVisibility(View.VISIBLE);
            lab_layout.setBackgroundResource(0);
            classroom_layout.setVisibility(View.GONE);
            courses_layout.setVisibility(View.VISIBLE);
            courses_layout.setBackgroundResource(0);
            decision_making_layout.setVisibility(View.GONE);
        } else if (position == 3) {
            course_layout.setVisibility(View.GONE);
            lab_layout.setVisibility(View.GONE);
            classroom_layout.setVisibility(View.VISIBLE);
            classroom_layout.setBackgroundResource(0);
            courses_layout.setVisibility(View.VISIBLE);
            courses_layout.setBackgroundResource(0);
            decision_making_layout.setVisibility(View.GONE);
        } else if (position == 2) {*/
            course_layout.setVisibility(View.VISIBLE);
            lab_layout.setVisibility(View.GONE);
            classroom_layout.setVisibility(View.GONE);
            courses_layout.setVisibility(View.VISIBLE);
       /* }*/

        decision_making = (Spinner) view.findViewById(R.id.decision_making);


        decision_making.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {

                    desision = decision_making.getSelectedItem().toString();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }


    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.add_course) {
            if (sectorName.matches("Select Sector")) {
                Toast.makeText(getActivity(), "Please select sector", Toast.LENGTH_SHORT).show();
            } else if (courseName.matches("Select Course")) {
                Toast.makeText(getActivity(), "Please select course", Toast.LENGTH_SHORT).show();
            } else {
                walletlist.clear();
                if (ConnectivityReceiver.isConnected())
                    addRequest();
            }
        } else if (id == R.id.course_Submit) {/* jArray = new JSONArray();
                for (Map.Entry entrys : map_course.entrySet()) {
                    for (int i = 0; i < map_course.get(entrys.getKey()).size(); i++) {
                        JSONObject jGroup = new JSONObject();// /sub Object
                        try {
                            jGroup.put("CourseID", map_course.get(entrys.getKey()).get(i).getId());
                            jGroup.put("CourseCode", map_course.get(entrys.getKey()).get(i).getSectorID());
                            jGroup.put("CourseName", map_course.get(entrys.getKey()).get(i).getCourseName());
                            jGroup.put("The_Hours", map_course.get(entrys.getKey()).get(i).getTheoryHr());
                            jGroup.put("Practical_Hour", map_course.get(entrys.getKey()).get(i).getLabHr());
                            jGroup.put("Total_hours", map_course.get(entrys.getKey()).get(i).getHors());
                            jGroup.put("NSQF_Level", map_course.get(entrys.getKey()).get(i).getNSQF());
                            jGroup.put("Batch_Proposed", map_course.get(entrys.getKey()).get(i).getNoOfBactch());
                            jGroup.put("Labs", map_course.get(entrys.getKey()).get(i).getLabRoom());
                            jGroup.put("Class_Room", map_course.get(entrys.getKey()).get(i).getClassRoom());

                            jArray.put(jGroup);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }
                Log.e("COURSE ARRAY", "" + jArray.toString());
                if(ConnectivityReceiver.isConnected()) {
                    setVerificationData(IMAGE_TYPE, IMAGE_PATH);
                }
                else
                {
                        Toast.makeText(getActivity(),"Please Check Your Internet Connection",Toast.LENGTH_SHORT).show();

                }*/
            course_gone1.setVisibility(View.GONE);
            course_gone2.setVisibility(View.GONE);

            if (position == 4) {
                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) FinalReportsFragment.newInstance()).addToBackStack("tag").commit();
            } else if (position == 3) {
                CourseFragment coursesDetailTab = new CourseFragment(4);
                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
            } else {
                   /* if (decision_making.getSelectedItem().toString().equalsIgnoreCase("-Select-")) {
                        Toast.makeText(getActivity(), "Please Select Decision", Toast.LENGTH_SHORT).show();
                    } else *//*if (remarks.getText().toString().equalsIgnoreCase("")) {
                        Toast.makeText(getActivity(), "Please fill remarks in Course Details", Toast.LENGTH_SHORT).show();
                    } else {

                        if(ConnectivityReceiver.isConnected()) {
                            Common.saveRemarks(getActivity(), "0", "Course Details", "Course Details", desision, remarks.getText().toString());
                        }
                        else
                        {
                            Toast.makeText(getActivity(),"Please Check Your Internet Connection",Toast.LENGTH_SHORT).show();

                        }*/
                CourseFragment coursesDetailTab = new CourseFragment(3);
                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
            }
        } else if (id == R.id.course_next_button) {
            if (position == 4) {
                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) FinalReportsFragment.newInstance()).addToBackStack("tag").commit();
            } else if (position == 3) {
                CourseFragment coursesDetailTab = new CourseFragment(4);
                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
            } else {
                   /* if (decision_making.getSelectedItem().toString().equalsIgnoreCase("-Select-")) {
                        Toast.makeText(getActivity(), "Please Select Decision", Toast.LENGTH_SHORT).show();
                    } else *//*if (remarks.getText().toString().equalsIgnoreCase("")) {
                        Toast.makeText(getActivity(), "Please fill remarks in Course Details", Toast.LENGTH_SHORT).show();
                    } else {

                        if(ConnectivityReceiver.isConnected()) {
                            Common.saveRemarks(getActivity(), "0", "Course Details", "Course Details", desision, remarks.getText().toString());
                        }
                        else
                        {
                            Toast.makeText(getActivity(),"Please Check Your Internet Connection",Toast.LENGTH_SHORT).show();

                        }*/
                CourseFragment coursesDetailTab = new CourseFragment(3);
                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
            }
        }

    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }

    private void setSectorData() {
        RequestQueue queue = Volley.newRequestQueue(getActivity());

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.SECTOR, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrSectorString.clear();
                    arrSectorString.add("Select Sector");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("00");
                        progressModel1.setSpinnerName("Select Sector");
                        progressModel1.setProgress_value("00");
                        arrSectrorModel.add(progressModel1);
                        spinnerSector.setAdapter(sectorSpinerAdapter);
                        JSONArray jar = ja.getJSONArray("data");
                        for (int i = 0; i < jar.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject job = jar.getJSONObject(i);
                            progressModel.setSpinnerID(job.getString("id"));
                            progressModel.setSpinnerName(job.getString("name"));

                            arrSectrorModel.add(progressModel);
                            arrSectorString.add(job.getString("name"));
                        }
                        Utilities.showLog("ArraySize" + String.valueOf(arrSectorString.size()));
                        spinnerSector.setAdapter(sectorSpinerAdapter);
                        spinnerSector.setPrompt("Select Sector");
                        spinnerSector.setSelection(2);


                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        //  Toast.makeText(getActivity(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(getActivity(), error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void setVerificationData(final String IMAGE_TYPE, final String IMAGE_PATH) {
        MyProgressDialog.showDialog(getContext());
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.VERIFICATION, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                MyProgressDialog.hideDialog();
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrCourseString.clear();
                    arrCourseString.add("Select Course");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                      /*  CourseSpinnerModel progressModel1 = new CourseSpinnerModel();
                        progressModel1.setId("");
                        arrCourseModel.clear();
                        progressModel1.setCourseName("Select Course");
                        arrCourseModel.add(progressModel1);
                        spinnerCourse.setAdapter(courseSpinerAdapter);
                        JSONArray jar = ja.getJSONArray("data");
                        for (int i = 0; i < jar.length(); i++) {
                            CourseSpinnerModel progressModel = new CourseSpinnerModel();
                            JSONObject job = jar.getJSONObject(i);
                            progressModel.setId(job.getString("id"));
                            progressModel.setCourseName(job.getString("course_name"));

                            arrCourseModel.add(progressModel);
                            arrCourseString.add(job.getString("course_name"));
                        }
                        Utilities.showLog("ArraySize" + String.valueOf(arrCourseString.size()));

                        spinnerCourse.setAdapter(courseSpinerAdapter);
                        spinnerCourse.setPrompt("Select Course");
                        spinnerCourse.setSelection(3);
*/

                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        //  Toast.makeText(getActivity(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                MyProgressDialog.hideDialog();
                Utilities.handleVolleyError(getActivity(), error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
                params.put("centerid", "" + session.getCenterID());
                params.put("org_id", "" + session.getORGID());
                params.put("Modulename", "Course Details");
                params.put("submodule", "Courses");
                params.put("image", "");
                params.put("image_path", IMAGE_PATH);
                params.put("image_type", IMAGE_TYPE);
                params.put("course_verify", jArray.toString());
                Log.e("COURSE_verify", "" + params.toString());
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }


    private void setCourseData() {
        RequestQueue queue = Volley.newRequestQueue(getActivity());

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.COURSE, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrCourseString.clear();
                    arrCourseString.add("Select Course");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        CourseSpinnerModel progressModel1 = new CourseSpinnerModel();
                        progressModel1.setId("");
                        arrCourseModel.clear();
                        progressModel1.setCourseName("Select Course");
                        arrCourseModel.add(progressModel1);
                        spinnerCourse.setAdapter(courseSpinerAdapter);
                        JSONArray jar = ja.getJSONArray("data");
                        for (int i = 0; i < jar.length(); i++) {
                            CourseSpinnerModel progressModel = new CourseSpinnerModel();
                            JSONObject job = jar.getJSONObject(i);
                            progressModel.setId(job.getString("id"));
                            progressModel.setCourseName(job.getString("course_name"));

                            arrCourseModel.add(progressModel);
                            arrCourseString.add(job.getString("course_name"));
                        }
                        Utilities.showLog("ArraySize" + String.valueOf(arrCourseString.size()));

                        spinnerCourse.setAdapter(courseSpinerAdapter);
                        spinnerCourse.setPrompt("Select Course");
                        spinnerCourse.setSelection(3);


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
                Utilities.handleVolleyError(getActivity(), error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
                params.put("sector_id", "" + sectorID);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void checkSpinner() {

        spinnerSector.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sectorID = arrSectrorModel.get(position).getSpinnerID();
                sectorName = arrSectrorModel.get(position).getSpinnerName();
                linearCourse.setVisibility(View.VISIBLE);

                // Toast.makeText(AddCourses.this, "" + sectorID, Toast.LENGTH_SHORT).show();
                if (ConnectivityReceiver.isConnected()) {
                    setCourseData();
                } else {
                    Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


        spinnerCourse.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                courseID = arrCourseModel.get(position).getId();
                courseName = arrCourseModel.get(position).getCourseName();
                linearCourse.setVisibility(View.VISIBLE);

                //Toast.makeText(AddCourses.this, "" + courseID, Toast.LENGTH_SHORT).show();


            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


    }


    private void addRequest() {
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.VIEW_Course_Detail,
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
                                JSONObject jasr = jsonObject.getJSONObject("data");

                                try {
                                    JSONObject jasr_detail = jasr.getJSONObject("remarksData");
                                    if (jasr_detail.getString("remarks").equalsIgnoreCase("null")) {
                                        remarks.setText("");
                                    } else {
                                        remarks.setText(jasr_detail.getString("remarks"));
                                    }
                                    for (int k = 0; k < decision_making.getCount(); k++) {
                                        if (decision_making.getItemAtPosition(k).toString().equalsIgnoreCase(jasr_detail.getString("decision"))) {
                                            decision_making.setSelection(k);
                                        }
                                    }
                                    if (!jasr_detail.getString("remarks").equalsIgnoreCase("")) {
                                        remarks.setEnabled(false);
                                        remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                        decision_making.setEnabled(false);
                                        decision_making.setBackgroundColor(Color.parseColor("#D3D3D3"));

                                    } else {

                                    }
                                } catch (JSONException e) {

                                }
                                JSONArray jar = jasr.getJSONArray("SelectCorses");
                                for (int i = 0; i < jar.length(); i++) {
                                    CourseSpinnerModel model = new CourseSpinnerModel();
                                    JSONObject job = jar.getJSONObject(i);
                                    model.setId(job.getString("id"));
                                    model.setSectorID("" + job.getString("course_code"));
                                    model.setCourseName(job.getString("course_name"));
                                    model.setTheoryHr("" + job.getString("Theory_hr"));
                                    model.setLabHr("" + job.getString("Lab_hr"));
                                    model.setHors("" + job.getString("hours"));
                                    model.setLabRoom(job.getString("labcount"));
                                    model.setClassRoom(job.getString("classcount"));
                                    model.setNoOfBactch(job.getString("proposed_no_of_batch"));
                                    model.setNSQF(job.getString("level"));
                                    model.setTcid(job.getString("tcid"));


                                    if (job.getString("verifyThe_Hours").equalsIgnoreCase("")) {
                                        model.setVerifyThe_Hours("");
                                    } else {
                                        model.setVerifyThe_Hours(job.getString("verifyThe_Hours"));
                                    }
                                    if (job.getString("verifyPractical_Hour").equalsIgnoreCase("")) {
                                        model.setVerifyPractical_Hour("");
                                    } else {
                                        model.setVerifyPractical_Hour(job.getString("verifyPractical_Hour"));
                                    }
                                    if (job.getString("verifyTotal_hours").equalsIgnoreCase("")) {
                                        model.setVerifyTotal_hours("");
                                    } else {
                                        model.setVerifyTotal_hours(job.getString("verifyTotal_hours"));
                                    }
                                    if (job.getString("verifyNSQF_Level").equalsIgnoreCase("")) {
                                        model.setVerifyNSQF_Level("");
                                    } else {
                                        model.setVerifyNSQF_Level(job.getString("verifyNSQF_Level"));
                                    }
                                    if (job.getString("verifyBatch_Proposed").equalsIgnoreCase("")) {
                                        model.setVerifyBatch_Proposed("");
                                    } else {
                                        model.setVerifyBatch_Proposed(job.getString("verifyBatch_Proposed"));
                                    }
                                    if (job.getString("verifyLabs").equalsIgnoreCase("")) {
                                        model.setVerifyLabs("");
                                    } else {
                                        model.setVerifyLabs(job.getString("verifyLabs"));
                                    }
                                    try {
                                        if (job.getString("verifyClass_Room").equalsIgnoreCase("")) {
                                            model.setVerifyClass_Room("");
                                        } else {
                                            model.setVerifyClass_Room(job.getString("verifyClass_Room"));
                                        }
                                    } catch (JSONException e) {
                                        model.setVerifyClass_Room("");
                                    }
                                    if (job.getString("verifyCourseCode").equalsIgnoreCase("")) {
                                        model.setVerifyCourse_Code("");
                                    } else {
                                        model.setVerifyCourse_Code(job.getString("verifyCourseCode"));
                                    }
                                   /* JSONObject json_decision=job.getJSONObject("DecisionDetail");

                                    remarks.setText(""+json_decision.getString("remarks"));

                                    for(int k=0;k<decision_making.getCount();k++) {
                                        if(decision_making.getItemAtPosition(k).toString().equalsIgnoreCase(json_decision.getString("decision"))) {
                                            decision_making.setSelection(k);
                                        }
                                    }
                                    if(!json_decision.getString("decision").equalsIgnoreCase("-Select-"))
                                    {
                                        remarks.setEnabled(false);
                                        remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                        decision_making.setEnabled(false);
                                        decision_making.setBackgroundColor(Color.parseColor("#D3D3D3"));

                                        buttonCourseNext.setText("Next");
                                    }*/
                                    walletlist.add(model);
                                }
                                if(walletlist.size()!=0) {
                                    no_data_found.setVisibility(View.GONE);
                                    adapters = new CourseDetailAdapter(getActivity(), R.layout.course_listview_new_item, walletlist, "Course Details");
                                    listview.setAdapter(adapters);
                                    adapters.notifyDataSetChanged();
                                }
                                else
                                {
                                    no_data_found.setVisibility(View.VISIBLE);
                                }
                                JSONObject json_lab = jasr.getJSONObject("TotalLabRoom");
                                JSONArray jar_lab = json_lab.getJSONArray("detail");
                                if (jar_lab.length() != 0) {
                                    for (int i = 0; i < jar_lab.length(); i++) {
                                        CourseSpinnerModel model = new CourseSpinnerModel();
                                        JSONObject job = jar_lab.getJSONObject(i);
                                        model.setRoomId(job.getString("id"));
                                        model.setSectorID("" + job.getString("course_code"));
                                        model.setCourseId("" + job.getString("courseid"));
                                        model.setCourseName(job.getString("roomname"));
                                        model.setTheoryHr("" + job.getString("width"));
                                        model.setLabHr("" + job.getString("length"));
                                        //String Image_Path = CommonUrl.MAIN_URL + "/" + job.getString("image_url") + job.getString("image");
                                        //Log.e("ROOM IMAGE", "" + Image_Path);
                                        //model.setImage(Image_Path);
                                        model.setHors("" + job.getString("area_per_candidate"));
                                        model.setLabRoom(job.getString("hoursperday"));
                                        model.setClassRoom(job.getString("NoofSeats"));
                                        model.setNoOfBactch(job.getString("proposed_no_of_batch"));
                                        model.setNSQF(job.getString("cctv"));
                                        //model.setImage(Image_Path);
                                        model.setTcid(job.getString("cid"));
                                        if (job.getString("verifyWidth").equalsIgnoreCase("")) {
                                            model.setVerifyThe_Hours("");
                                        } else {
                                            model.setVerifyThe_Hours(job.getString("verifyWidth"));
                                        }
                                        if (job.getString("verifyLength").equalsIgnoreCase("")) {
                                            model.setVerifyPractical_Hour("");
                                        } else {
                                            model.setVerifyPractical_Hour(job.getString("verifyLength"));
                                        }
                                        if (job.getString("verifyArea").equalsIgnoreCase("")) {
                                            model.setVerifyTotal_hours("");
                                        } else {
                                            model.setVerifyTotal_hours(job.getString("verifyArea"));
                                        }
                                        if (job.getString("verifyno_of_cctv").equalsIgnoreCase("")) {
                                            model.setVerifyNSQF_Level("");
                                        } else {
                                            model.setVerifyNSQF_Level(job.getString("verifyno_of_cctv"));
                                        }
                                        if (job.getString("verifyNo_of_batch").equalsIgnoreCase("")) {
                                            model.setVerifyBatch_Proposed("");
                                        } else {
                                            model.setVerifyBatch_Proposed(job.getString("verifyNo_of_batch"));
                                        }
                                        try {
                                            if (job.getString("verifyTrai_Per_day").equalsIgnoreCase("")) {
                                                model.setVerifyLabs("");
                                            } else {
                                                model.setVerifyLabs(job.getString("verifyTrai_Per_day"));
                                            }

                                            if (job.getString("verifyNo_of_machines").equalsIgnoreCase("")) {
                                                model.setVerifyClass_Room("");
                                            } else {
                                                model.setVerifyClass_Room(job.getString("verifyNo_of_machines"));
                                            }
                                        } catch (JSONException e) {
                                            model.setVerifyClass_Room("");
                                            model.setVerifyLabs("");
                                        }
                                        if (job.getString("verifyCourseCode").equalsIgnoreCase("")) {
                                            model.setVerifyCourse_Code("");
                                        } else {
                                            model.setVerifyCourse_Code(job.getString("verifyCourseCode"));
                                        }
                                        JSONArray json_array = job.getJSONArray("image");
                                        image_labroom=new ArrayList<>();
                                        for (int k = 0; k < json_array.length(); k++) {
                                            JSONObject jsonObject1 = json_array.getJSONObject(k);
                                            CourseSpinnerModel model_image = new CourseSpinnerModel();
                                            String Image_Path = CommonUrl.MAIN_URL + "/" + jsonObject1.getString("image_url") + jsonObject1.getString("image");
                                            Log.e("Lab IMAGE", "" + Image_Path);
                                            IMAGE_PATH = jsonObject1.getString("image_url");
                                            model_image.setImageType("Labs");
                                            model_image.setImage_path(jsonObject1.getString("image_url"));
                                            model_image.setImage(jsonObject1.getString("image"));
                                            image_labroom.add(model_image);
                                            model.setImage_path(IMAGE_PATH);
                                            model.setImage(Image_Path);
                                        }
                                        IMAGE_TYPE = "Labs";
                                        model.setImageType("Labs");
                                        JSONArray json_array_verify = job.getJSONArray("verifiedimage");
                                        image_verify_labroom=new ArrayList<>();
                                        if (json_array_verify.length() != 0) {
                                            for (int k = 0; k < json_array_verify.length(); k++) {
                                                JSONObject jsonObject1 = json_array_verify.getJSONObject(k);
                                                CourseSpinnerModel model_image = new CourseSpinnerModel();
                                                String Image_Path = CommonUrl.MAIN_URL + "/" + jsonObject1.getString("image_path") + jsonObject1.getString("image_name");
                                                Log.e("ROOM IMAGE", "" + Image_Path);
                                                model_image.setImageType("Labs");
                                                model_image.setImage_path(jsonObject1.getString("image_path"));
                                                model_image.setImage(jsonObject1.getString("image_name"));
                                                image_verify_labroom.add(model_image);
                                                model.setImage_Verify(Image_Path);
                                            }
                                        }
                                        try {
                                            JSONObject json_decision = job.getJSONObject("DecisionDetail");
                                            model.setDecision(json_decision.getString("decision"));
                                            model.setRemarks(json_decision.getString("remarks"));
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                        model.setPrefilled_Image(image_labroom);
                                        model.setVerified_Image(image_verify_labroom);
                                        walletlist_lab.add(model);
                                    }
                                }
                                if(walletlist_lab.size()!=0) {
                                    no_data_found_lab.setVisibility(View.GONE);
                                    adapter_lab = new Course_lab_detail(getActivity(), R.layout.course_listview_new_row, walletlist_lab, "Labs");
                                    listview_lab.setAdapter(adapter_lab);
                                    adapter_lab.notifyDataSetChanged();
                                }
                                else
                                {
                                    no_data_found_lab.setVisibility(View.VISIBLE);
                                }

                                JSONObject json_classroom = jasr.getJSONObject("TotalClassRoom");
                                JSONArray jar_classroom = json_classroom.getJSONArray("detail");
                                if (jar_classroom.length() != 0) {
                                    for (int i = 0; i < jar_classroom.length(); i++) {
                                        CourseSpinnerModel model = new CourseSpinnerModel();
                                        JSONObject job = jar_classroom.getJSONObject(i);
                                        model.setRoomId(job.getString("id"));
                                        model.setSectorID("" + job.getString("course_code"));
                                        model.setCourseId("" + job.getString("courseid"));
                                        model.setCourseName(job.getString("roomname"));
                                        model.setTheoryHr("" + job.getString("width"));
                                        model.setLabHr("" + job.getString("length"));
                                        JSONArray json_array = job.getJSONArray("image");
                                        image_classroom=new ArrayList<>();
                                        for (int k = 0; k < json_array.length(); k++) {
                                            JSONObject jsonObject1 = json_array.getJSONObject(k);
                                            CourseSpinnerModel model_image = new CourseSpinnerModel();
                                            String Image_Path = CommonUrl.MAIN_URL + "/" + jsonObject1.getString("image_url") + jsonObject1.getString("image");
                                            Log.e("ROOM IMAGE", "" + Image_Path);
                                            IMAGE_PATH = jsonObject1.getString("image_url");
                                            model.setImage_path(IMAGE_PATH);
                                            model_image.setImageType("Classroom");
                                            model_image.setImage_path(jsonObject1.getString("image_url"));
                                            model_image.setImage(jsonObject1.getString("image"));
                                            image_classroom.add(model_image);
                                            model.setImage(Image_Path);
                                        }
                                        JSONArray json_array_verify = job.getJSONArray("verifiedimage");
                                        image_verify_classroom=new ArrayList<>();
                                        if (json_array_verify.length() != 0) {
                                            for (int k = 0; k < json_array_verify.length(); k++) {
                                                JSONObject jsonObject1 = json_array_verify.getJSONObject(k);
                                                CourseSpinnerModel model_image = new CourseSpinnerModel();
                                                String Image_Path = CommonUrl.MAIN_URL + "/" + jsonObject1.getString("image_path") + jsonObject1.getString("image_name");
                                                Log.e("ROOM IMAGE", "" + Image_Path);
                                                model_image.setImageType("Classroom");
                                                model_image.setImage_path(jsonObject1.getString("image_path"));
                                                model_image.setImage(jsonObject1.getString("image_name"));
                                                image_verify_classroom.add(model_image);
                                                model.setImage_Verify(Image_Path);
                                            }
                                        }
                                        IMAGE_TYPE = "Classroom";
                                        model.setImageType("Classroom");
                                        model.setHors("" + job.getString("area_per_candidate"));
                                        model.setLabRoom(job.getString("hoursperday"));
                                        model.setClassRoom(job.getString("NoofSeats"));
                                        model.setNoOfBactch(job.getString("proposed_no_of_batch"));
                                        if (job.getString("verifyWidth").equalsIgnoreCase("")) {
                                            model.setVerifyThe_Hours("");
                                        } else {
                                            model.setVerifyThe_Hours(job.getString("verifyWidth"));
                                        }
                                        if (job.getString("verifyLength").equalsIgnoreCase("")) {
                                            model.setVerifyPractical_Hour("");
                                        } else {
                                            model.setVerifyPractical_Hour(job.getString("verifyLength"));
                                        }
                                        if (job.getString("verifyArea").equalsIgnoreCase("")) {
                                            model.setVerifyTotal_hours("");
                                        } else {
                                            model.setVerifyTotal_hours(job.getString("verifyArea"));
                                        }
                                        if (job.getString("verifyno_of_cctv").equalsIgnoreCase("")) {
                                            model.setVerifyNSQF_Level("");
                                        } else {
                                            model.setVerifyNSQF_Level(job.getString("verifyno_of_cctv"));
                                        }
                                        if (job.getString("verifyNo_of_batch").equalsIgnoreCase("")) {
                                            model.setVerifyBatch_Proposed("");
                                        } else {
                                            model.setVerifyBatch_Proposed(job.getString("verifyNo_of_batch"));
                                        }
                                        try {
                                            if (job.getString("verifyTrai_Per_day").equalsIgnoreCase("")) {
                                                model.setVerifyLabs("");
                                            } else {
                                                model.setVerifyLabs("" + job.getString("verifyTrai_Per_day"));
                                            }

                                            if (job.getString("verifyNo_of_seats").equalsIgnoreCase("")) {
                                                model.setVerifyClass_Room("");
                                            } else {
                                                model.setVerifyClass_Room(job.getString("verifyNo_of_seats"));
                                            }
                                        } catch (JSONException e) {
                                            model.setVerifyClass_Room("N/A");
                                            model.setVerifyLabs("N/A");
                                        }
                                        if (job.getString("verifyCourseCode").equalsIgnoreCase("")) {
                                            model.setVerifyCourse_Code("");
                                        } else {
                                            model.setVerifyCourse_Code(job.getString("verifyCourseCode"));
                                        }
                                        model.setNSQF(job.getString("cctv"));
                                        model.setTcid(job.getString("cid"));
                                        try {
                                            JSONObject json_decision = job.getJSONObject("DecisionDetail");
                                            model.setDecision(json_decision.getString("decision"));
                                            model.setRemarks(json_decision.getString("remarks"));
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                        model.setPrefilled_Image(image_classroom);
                                        model.setVerified_Image(image_verify_classroom);
                                        walletlist_classroom.add(model);
                                    }
                                }
                                if(walletlist_classroom.size()!=0) {
                                    no_data_found_class.setVisibility(View.GONE);
                                    adapter = new Course_Detail_Adapter(getActivity(), R.layout.course_listview_new_row, walletlist_classroom, "Class Room");
                                    listview_classroom.setAdapter(adapter);
                                    adapter.notifyDataSetChanged();
                                }
                                else
                                {
                                    no_data_found_class.setVisibility(View.VISIBLE);
                                }



                            } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                                // Toast.makeText(getActivity(), jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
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

                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }


    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onResume() {
        // TODO Auto-generated method stub
        super.onResume();
        MyApplication.getInstance().setConnectivityListener(this);
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {

            /* private boolean doubleBackToExitPressedOnce;*/

            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP
                        && keyCode == KeyEvent.KEYCODE_BACK) {


                   /* if (position == 4) {
                        CourseFragment coursesDetailTab = new CourseFragment(3);
                        FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
                    } else if (position == 3) {
                        CourseFragment coursesDetailTab = new CourseFragment(2);
                        FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
                    } else if (position == 2) {*/
                        CourseFragment coursesDetailTab = new CourseFragment(1);
                        FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
                   /* }else if (position == 1) {
                        CourseFragment coursesDetailTab = new CourseFragment(0);
                        FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
                    }else {
                        Intent activity=new Intent(getActivity(), MainActivity.class);

                        activity.putExtra("Activity","TrainingCenter");
                        getActivity().startActivity(activity);
                        getActivity().finish();
                    }*/


                    return true;
                }
                return false;
            }
        });
    }

    public void openFileChooserDialog(final Context context) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Add Picture");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        initCameraPermission(context);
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

    @TargetApi(Build.VERSION_CODES.M)
    private void initCameraPermission(Context context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                Toast.makeText(context, "Permission to use Camera", Toast.LENGTH_SHORT).show();
            }
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } else {
            initCameraIntent(context);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length == 1 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initCameraIntent(context);
            } else {
                Toast.makeText(getActivity(), "Permission denied by user", Toast.LENGTH_SHORT).show();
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

    private void initCameraIntent(Context context) {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File file = getOutputMediafile(1, context);
        if (file != null) {
            realPath1 = file.getAbsolutePath();
            selectedImageUri = androidx.core.content.FileProvider.getUriForFile(
                    context,
                    context.getPackageName() + ".fileprovider",
                    file);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, selectedImageUri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ((Activity) context).startActivityForResult(intent, REQUEST_CAMERA);
        }
    }

    private File getOutputMediafile(int type, Context context) {
        File baseDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (baseDir == null) return null;
        File mediaStorageDir = new File(baseDir, context.getResources().getString(R.string.app_name));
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
                // realPath1 is already set in initCameraIntent
                realPath = realPath1;
            } else if (requestCode == REQUEST_GALLERY) {
                selectedImageUri = data.getData();
                if (Build.VERSION.SDK_INT < 11) {
                    realPath = RealPathUtil.getRealPathFromURI_BelowAPI11(getActivity(), data.getData());
                } else if (Build.VERSION.SDK_INT < 19) {
                    realPath = RealPathUtil.getRealPathFromURI_API11to18(getActivity(), data.getData());
                } else {
                    realPath = RealPathUtil.getRealPathFromURI_API19(getActivity(), data.getData());
                }
                Log.d("Real Path", "real path: " + realPath);
            }


            mBitmap = ImageUtils.getScaledImage(selectedImageUri, getActivity());


            try {
                // saveRuralData();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected) {
            setSectorData();
            checkSpinner();
            addRequest();
        } else {
            Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

        }
    }
}
