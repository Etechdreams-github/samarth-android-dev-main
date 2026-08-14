package com.samarth.textile_sector.Fragment;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.Toolbar;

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
import com.samarth.textile_sector.Adapter.Course_Detail_Adapter;
import com.samarth.textile_sector.Adapter.DistrictSpinnerAdapter;
import com.samarth.textile_sector.Adapter.StateSpinnerAdapter;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.MainActivity;
import com.samarth.textile_sector.Model.CourseSpinnerModel;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.Model.SpinnerModel;
import com.samarth.textile_sector.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Course_Detail_fragment extends Fragment implements View.OnClickListener {

    View view;
    ListView infrastructure_listview;
    ArrayList<CourseSpinnerModel> walletlist_classroom;
    ArrayList<Infrastructure> InfrastructureList;
    Course_Detail_Adapter adapter;
    String IMAGE_PATH, IMAGE_TYPE;
    String[] infrastructure_name = {"ISDS Training Center", "Surya Wire", "Samarth Training Center"};
    int[] classroom = {1, 2, 3};
    int[] lab = {10, 11, 12};
    Toolbar toolbar;
    ProgressDialog progress;
    Session session;
    EditText search_list;
    LinearLayout edit_layout;
    ImageView cross;
    private Spinner spinnerDistrict, spinnerState;
    ArrayList<String> arrDistrictString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrDistrictModel;
    DistrictSpinnerAdapter districtSpinnerAdapter;
    ArrayList<String> arrStateString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrStateModel;
    StateSpinnerAdapter stateSpinnerAdapter;
    String stateID, distictID = "";

    public static Course_Detail_fragment newInstance() {
        Course_Detail_fragment fragment = new Course_Detail_fragment();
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
        view = inflater.inflate(R.layout.training_infra_structure_list, container, false);
        session = new Session(getActivity());
        MainActivity.toolbar.setTitle("List Of Training Center( " + session.getIAName() + ")");
        walletlist_classroom = new ArrayList<>();
        progress = new ProgressDialog(getActivity());


        getFields();
        cross.setOnClickListener(this);

        return view;
    }

    private void getFields() {
        infrastructure_listview = (ListView) view.findViewById(R.id.infrastructure_listview);
        search_list = (EditText) view.findViewById(R.id.search_list);
        search_list.setHint("Training Center Name");
        edit_layout = (LinearLayout) view.findViewById(R.id.edit_layout);
        cross = (ImageView) view.findViewById(R.id.cross);
        cross.setImageResource(R.mipmap.search);

        search_list.setVisibility(View.VISIBLE);
        cross.setTag(R.drawable.cancel_button);
        arrStateModel = new ArrayList<SpinnerModel>();
        arrDistrictModel = new ArrayList<SpinnerModel>();
        spinnerState = (Spinner) view.findViewById(R.id.state);
        spinnerDistrict = (Spinner) view.findViewById(R.id.district);

        stateSpinnerAdapter = new StateSpinnerAdapter(getActivity(), R.layout.sector_items, arrStateModel);
        districtSpinnerAdapter = new DistrictSpinnerAdapter(getActivity(), R.layout.sector_items, arrDistrictModel);
      /*  cross.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if((Integer)cross.getTag()==R.mipmap.search) {
                    cross.setImageResource(R.drawable.cancel_button);
                    edit_layout.setBackgroundResource(R.drawable.selector_background);
                    search_list.setVisibility(View.VISIBLE);
                    cross.setTag(R.drawable.cancel_button);
                }
                else
                {
                    cross.setImageResource(R.mipmap.search);
                    edit_layout.setBackgroundResource(0);
                    search_list.setVisibility(View.INVISIBLE);
                    cross.setTag(R.mipmap.search);
                }
            }
        });*/
        /* setStateSpinner();*/

        getTrainingCenterList();


    }

    private void setStateSpinner() {
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.STATE, new Response.Listener<String>() {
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
                        spinnerState.setAdapter(stateSpinnerAdapter);
                        JSONArray jsonArray = ja.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            progressModel.setSpinnerID(jsonObject.getString("Id"));
                            progressModel.setSpinnerName(jsonObject.getString("State_Name"));
                            arrStateModel.add(progressModel);
                            arrStateString.add(jsonObject.getString("State_Name"));
                        }

                        spinnerState.setAdapter(stateSpinnerAdapter);
                        spinnerState.setPrompt("Select State");
                        spinnerState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                stateID = arrStateModel.get(i).getSpinnerID();
                                setdistrictSpinner();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });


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
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setdistrictSpinner() {
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.DISTRICT, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrDistrictString.clear();
                    arrDistrictString.add("Select");

                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        arrDistrictModel.clear();
                        progressModel1.setSpinnerName("Select");
                        //progressModel1.setProgress_value("");
                        arrDistrictModel.add(progressModel1);

                        spinnerDistrict.setAdapter(districtSpinnerAdapter);
                        JSONArray jar = ja.getJSONArray("data");
                        for (int i = 0; i < jar.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject job = jar.getJSONObject(i);
                            progressModel.setSpinnerID(job.getString("Id"));
                            progressModel.setSpinnerName(job.getString("District_Name"));
                            arrDistrictModel.add(progressModel);
                            arrDistrictString.add(job.getString("District_Name"));
                        }
                        Utilities.showLog("ArraySize" + String.valueOf(arrDistrictString.size()));

                        spinnerDistrict.setAdapter(districtSpinnerAdapter);
                        spinnerDistrict.setPrompt("Select District");
                        spinnerDistrict.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                distictID = arrDistrictModel.get(i).getSpinnerID();

                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });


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
                params.put("state_id", "" + stateID);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void getTrainingCenterList() {
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.VIEW_Course_Detail, new Response.Listener<String>() {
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


                          /*  JSONObject jasr_detail = jasr.getJSONObject("remarksData");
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
                            if (!jasr_detail.getString("decision").equalsIgnoreCase("-Select-")) {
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
                                   *//* JSONObject json_decision=job.getJSONObject("DecisionDetail");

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
                                    }*//*
                            walletlist.add(model);
                        }
                        adapter = new Course_Detail_Adapter(getActivity(), R.layout.course_listview_new_item, walletlist, "Course Details");
                        listview.setAdapter(adapter);
                        JSONObject json_lab = jasr.getJSONObject("TotalLabRoom");
                        JSONArray jar_lab = json_lab.getJSONArray("detail");
                        if (jar_lab.length() != 0) {
                            for (int i = 0; i < jar_lab.length(); i++) {
                                CourseSpinnerModel model = new CourseSpinnerModel();
                                JSONObject job = jar_lab.getJSONObject(i);
                                model.setId(job.getString("id"));
                                model.setSectorID("" + job.getString("course_code"));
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
                                for (int k = 0; k < json_array.length(); k++) {
                                    JSONObject jsonObject1 = json_array.getJSONObject(k);
                                    String Image_Path = CommonUrl.MAIN_URL + "/" + jsonObject1.getString("image_url") + jsonObject1.getString("image");
                                    Log.e("Lab IMAGE", "" + Image_Path);
                                    IMAGE_PATH = jsonObject1.getString("image_url");
                                    model.setImage_path(IMAGE_PATH);
                                    model.setImage(Image_Path);
                                }
                                IMAGE_TYPE = "Labs";
                                model.setImageType("Labs");
                                JSONArray json_array_verify = job.getJSONArray("verifiedimage");
                                if (json_array_verify.length() != 0) {
                                    for (int k = 0; k < json_array_verify.length(); k++) {
                                        JSONObject jsonObject1 = json_array_verify.getJSONObject(k);
                                        String Image_Path = CommonUrl.MAIN_URL + "/" + jsonObject1.getString("image_path") + jsonObject1.getString("image_name");
                                        Log.e("ROOM IMAGE", "" + Image_Path);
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
                                walletlist_lab.add(model);
                            }
                        }
                        adapter = new Course_Detail_Adapter(getActivity(), R.layout.course_listview_new_row, walletlist_lab, "Labs");
                        listview_lab.setAdapter(adapter);*/

                        JSONObject json_classroom = jasr.getJSONObject("TotalClassRoom");
                        JSONArray jar_classroom = json_classroom.getJSONArray("detail");
                        if (jar_classroom.length() != 0) {
                            for (int i = 0; i < jar_classroom.length(); i++) {
                                CourseSpinnerModel model = new CourseSpinnerModel();
                                JSONObject job = jar_classroom.getJSONObject(i);
                                model.setId(job.getString("id"));
                                model.setSectorID("" + job.getString("course_code"));
                                model.setCourseName(job.getString("roomname"));
                                model.setTheoryHr("" + job.getString("width"));
                                model.setLabHr("" + job.getString("length"));
                                JSONArray json_array = job.getJSONArray("image");
                                for (int k = 0; k < json_array.length(); k++) {
                                    JSONObject jsonObject1 = json_array.getJSONObject(k);
                                    String Image_Path = CommonUrl.MAIN_URL + "/" + jsonObject1.getString("image_url") + jsonObject1.getString("image");
                                    Log.e("ROOM IMAGE", "" + Image_Path);
                                    IMAGE_PATH = jsonObject1.getString("image_url");
                                    model.setImage_path(IMAGE_PATH);
                                    model.setImage(Image_Path);
                                }
                                JSONArray json_array_verify = job.getJSONArray("verifiedimage");
                                if (json_array_verify.length() != 0) {
                                    for (int k = 0; k < json_array_verify.length(); k++) {
                                        JSONObject jsonObject1 = json_array_verify.getJSONObject(k);
                                        String Image_Path = CommonUrl.MAIN_URL + "/" + jsonObject1.getString("image_path") + jsonObject1.getString("image_name");
                                        Log.e("ROOM IMAGE", "" + Image_Path);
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
                                walletlist_classroom.add(model);
                            }
                        }
                        adapter = new Course_Detail_Adapter(getActivity(), R.layout.course_listview_new_row, walletlist_classroom, "Class Room");
                        infrastructure_listview.setAdapter(adapter);
                        adapter.notifyDataSetChanged();


                    } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                        // Toast.makeText(getActivity(), jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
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
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
                params.put("org_id", session.getORGID());
                Log.e("PARAMS Training", "" + params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

  /*  private void add_adapter() {
        Log.e("InfrastructureList", "" + InfrastructureList.size());
        adapter = new TrainingInfrastructureListAdapter(getActivity(), R.layout.ialist_fragement_item3_map, InfrastructureList);
        infrastructure_listview.setAdapter(adapter);
        adapter.notifyDataSetChanged();

    }*/

    @Override
    public void onResume() {
        // TODO Auto-generated method stub
        super.onResume();

        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {

            /* private boolean doubleBackToExitPressedOnce;*/

            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP
                        && keyCode == KeyEvent.KEYCODE_BACK) {

                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) IAListDetailFragment.newInstance()).addToBackStack("tag").commit();


                    return true;
                }
                return false;
            }
        });
    }

    private void getSearchIA() {
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.TRAINING_INFRASTRUCTURE_LIST, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                MyProgressDialog.hideDialog();
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    InfrastructureList.clear();

                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONArray jsonArray = ja.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            Infrastructure infrastructure = new Infrastructure();
                            infrastructure.setInfrastructure_name(jsonObject.getString("traningcentrename"));
                            infrastructure.setTotal_ClassRoom(jsonObject.getString("totalclassroom"));
                            infrastructure.setState_Name(jsonObject.getString("State_Name"));
                            infrastructure.setDistrict_name(jsonObject.getString("District_Name"));
                            infrastructure.setTotal_Labs(jsonObject.getString("totallab"));
                            infrastructure.setStatus(jsonObject.getString("finalstatus"));
                            if (jsonObject.getString("address").equalsIgnoreCase("")) {
                                infrastructure.setAddress("N/A");
                            } else {
                                infrastructure.setAddress(jsonObject.getString("address"));
                            }
                            infrastructure.setId(jsonObject.getString("id"));
                            InfrastructureList.add(infrastructure);
                        }
                        // add_adapter();
                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        MyProgressDialog.hideDialog();
                        Toast.makeText(getActivity(), ja.getString("message"), Toast.LENGTH_SHORT).show();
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
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
                params.put("org_id", session.getORGID());
                params.put("keyword", search_list.getText().toString());
                params.put("state_id", stateID);
                try {
                    params.put("district_id", distictID);
                } catch (NullPointerException e) {

                }
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.cross) {
            getSearchIA();
        }
    }
}
