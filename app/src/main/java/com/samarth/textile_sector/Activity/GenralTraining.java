package com.samarth.textile_sector.Activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.samarth.textile_sector.Adapter.GenralTrainingAdapter;
import com.samarth.textile_sector.Adapter.StateSpinnerAdapter;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.SessionManager;
import com.samarth.textile_sector.Model.SpinnerModel;
import com.samarth.textile_sector.Model.ThreeReport;
import com.samarth.textile_sector.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class GenralTraining extends AppCompatActivity implements View.OnClickListener{
    Toolbar toolbar;
    Spinner spinnerSector, spinnerCourse;
    int serial=1;

    ArrayList<ThreeReport> walletlist;
    ProgressDialog progress;
    GenralTrainingAdapter adapter;
    ListView listview;
    LinearLayout addForm;
    HashMap<String, String> user_id, org_id, center_id;
    SessionManager sessionManager;
    LinearLayout linearCourse;
    HorizontalScrollView linearCourseList;
    Button buttonAddCourse, buttonCourseNext;
    ArrayList<String> arrProgress = new ArrayList<String>();

    private ArrayList<SpinnerModel> arrProgressSite;
    StateSpinnerAdapter spinerAdapter;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.genral_training);

        toolbar = (Toolbar) findViewById(R.id.trainer_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Genral Criteria for condution training");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(true);


        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        sessionManager = new SessionManager(this);
        sessionManager = new SessionManager(this);
        progress = new ProgressDialog(GenralTraining.this);


        fieldIntialized();


        getFiedID();
        getSession();


        buttonCourseNext.setOnClickListener(this);
    }

    public void fieldIntialized() {
        spinnerSector = (Spinner) findViewById(R.id.spinner_sector);
        spinnerCourse = (Spinner) findViewById(R.id.spinner_course);
        buttonAddCourse = (Button) findViewById(R.id.add_course);
        buttonCourseNext = (Button) findViewById(R.id.course_next);
        linearCourse = (LinearLayout) findViewById(R.id.course);
        linearCourseList = (HorizontalScrollView) findViewById(R.id.courseList);


        walletlist = new ArrayList<>();



        //addRequest();
    }

    public void getFiedID() {
        listview = (ListView) findViewById(R.id.total_room_listview);
    }

    public void getSession() {
        user_id = sessionManager.getUserOrgCenterId();
        org_id = sessionManager.getUserOrgCenterId();
        center_id = sessionManager.getCenterID();
    }



    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.add_course) {
            linearCourseList.setVisibility(View.VISIBLE);
        } else if (id == R.id.course_next) {
            Intent intent = new Intent(this, GetTrainerInfo.class);
            startActivity(intent);
        }
    }

    private void addRequest() {
        RequestQueue queue = Volley.newRequestQueue(GenralTraining.this);
        MyProgressDialog.showDialog(this);
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.Web_login,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.e("ThreeReports", "" + response);
                        MyProgressDialog.hideDialog();
                        JSONObject jsonObject = null;
                        try {
                            jsonObject = new JSONObject(response);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        try {
                            if (jsonObject.getString("status").equalsIgnoreCase("success")) {
                                JSONArray jre = jsonObject.getJSONArray("data");
                                for (int j = 0; j < jre.length(); j++) {


                                    JSONObject jobject = jre.getJSONObject(j);
                                    ThreeReport model = new ThreeReport();
                                    model.setId(jobject.getString("id"));
                                    model.setTrainingCenterName(jobject.getString("tcName"));
                                    model.setLocation(jobject.getString("tcLocation"));
                                    model.setCourseName(jobject.getString("courseName"));
                                    model.setMcPrpposed(jobject.getString("machinetype"));
                                    model.setMcAvalable(jobject.getString("availableMc"));
                                    model.setTotalTrainingHour(jobject.getString("trainingHours"));
                                    model.setTrainingHourPerday(jobject.getString("hoursPerday"));
                                    model.setTheoreticalTraining(jobject.getString("theoreticalHours"));
                                    model.setPracticalTraining(jobject.getString("practicalHour"));
                                    model.setRemarks(jobject.getString("approved_status"));
                                    model.setSrnumber(String.valueOf(serial++));
                                    walletlist.add(model);
                                }
                                adapter = new GenralTrainingAdapter(GenralTraining.this, R.layout.genral_training_listview_row, walletlist);
                                listview.setAdapter(adapter);

                            } else {
                                // Toast.makeText(ThreeReportActivity.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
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
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<String, String>();
                params.put("user_id", user_id.get(SessionManager.KEY_USER_ID));
                params.put("org_id", org_id.get(SessionManager.KEY_ORG_ID));
                params.put("action", "allTrainingCenter");
                Log.e("Three Report Parameter", "" + params);
                //params.put("center_id", center_id.get(SessionManager.KEY_CENTER_ID));
                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }



    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        return super.onOptionsItemSelected(item);
    }
}
