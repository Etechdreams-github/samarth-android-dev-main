package samarth.mot.com.Activity;


import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import samarth.mot.com.Adapter.UpdateAddRoomAdapter;
import samarth.mot.com.Adapter.UpdateItemAddRoomAdapter;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.ExpendableListViews;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.SessionManager;
import samarth.mot.com.Model.ThreeReport;
import samarth.mot.com.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class UpdateAddRoom extends AppCompatActivity implements View.OnClickListener{
    Toolbar toolbar;
    Spinner spinnerSector, spinnerCourse;

    ArrayList<ThreeReport> walletList;
    ProgressDialog progress;
    UpdateAddRoomAdapter adapter;
    UpdateItemAddRoomAdapter updateItemAddRoomAdapter;
    ExpendableListViews listview,itemListview;
    HashMap<String, String> user_id, org_id, center_id;
    SessionManager sessionManager;
    LinearLayout linearCourse;
    HorizontalScrollView linearCourseList;
    Button buttonAddCourse;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.update_add_room);

        toolbar =  findViewById(R.id.trainer_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Add Room Regarding Course Update");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(true);

        toolbar.setNavigationOnClickListener(view -> onBackPressed());


        sessionManager = new SessionManager(this);
        sessionManager = new SessionManager(this);
        progress = new ProgressDialog(UpdateAddRoom.this);


        fieldInitialized();


        getFieldID();
        getSession();



    }

    public void fieldInitialized() {
        spinnerSector = findViewById(R.id.spinner_sector);
        spinnerCourse = findViewById(R.id.spinner_course);
        buttonAddCourse = findViewById(R.id.add_course);
        linearCourse = findViewById(R.id.course);
        linearCourseList = findViewById(R.id.courseList);


        walletList = new ArrayList<>();


    }

    public void getFieldID() {
        listview = findViewById(R.id.total_room_listview);
        itemListview = findViewById(R.id.total_room_listview_item);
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
        RequestQueue queue = Volley.newRequestQueue(UpdateAddRoom.this);
        MyProgressDialog.showDialog(this);
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.Web_login,
                response -> {
                    Log.e("ThreeReports", response);
                    MyProgressDialog.hideDialog();
                    JSONObject jsonObject = null;
                    try {
                        jsonObject = new JSONObject(response);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    try {
                        assert jsonObject != null;
                        if (jsonObject.getString("status").equalsIgnoreCase("success")) {
                            JSONArray jre = jsonObject.getJSONArray("data");
                            for (int j = 0; j < jre.length(); j++) {


                                JSONObject object = jre.getJSONObject(j);
                                ThreeReport model = new ThreeReport();
                                model.setId(object.getString("id"));
                                model.setTrainingCenterName(object.getString("tcName"));
                                model.setLocation(object.getString("tcLocation"));
                                model.setCourseName(object.getString("courseName"));
                                model.setMcPrpposed(object.getString("machinetype"));
                                model.setMcAvalable(object.getString("availableMc"));
                                model.setTotalTrainingHour(object.getString("trainingHours"));
                                model.setTrainingHourPerday(object.getString("hoursPerday"));
                                model.setTheoreticalTraining(object.getString("theoreticalHours"));
                                model.setPracticalTraining(object.getString("practicalHour"));
                                model.setRemarks(object.getString("approved_status"));
                                walletList.add(model);
                            }
                            adapter = new UpdateAddRoomAdapter(UpdateAddRoom.this, R.layout.update_add_romm_listview_row, walletList);
                            listview.setAdapter(adapter);

                            updateItemAddRoomAdapter = new UpdateItemAddRoomAdapter(UpdateAddRoom.this, R.layout.update_add_romm_listview_item, walletList);
                            itemListview.setAdapter(updateItemAddRoomAdapter);

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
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


}