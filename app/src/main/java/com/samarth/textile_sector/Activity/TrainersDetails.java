package com.samarth.textile_sector.Activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.samarth.textile_sector.Adapter.TrainerdetailAdapter;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.SessionManager;
import com.samarth.textile_sector.Model.Trainer;
import com.samarth.textile_sector.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by HSTPL on 2/8/2018.
 */


public class TrainersDetails extends AppCompatActivity {

    SessionManager sessionManager;
    String userID, orgID, cenetrID = "0";
    Toolbar toolbar;
    ArrayList<Trainer> trainerList;
    TrainerdetailAdapter adapter;
    ListView listview;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trainers_detail);

        toolbar = (Toolbar) findViewById(R.id.trainer_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Details of Trainer");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(true);

        sessionManager = new SessionManager(this);

        HashMap<String, String> user_id = sessionManager.getUserOrgCenterId();
        HashMap<String, String> org_id = sessionManager.getUserOrgCenterId();
        HashMap<String, String> center_id = sessionManager.getCenterID();
        userID = user_id.get(SessionManager.KEY_USER_ID);
        orgID = org_id.get(SessionManager.KEY_ORG_ID);
        cenetrID = center_id.get(SessionManager.KEY_CENTER_ID);
        if (cenetrID == null || cenetrID.length() == 0) {
            cenetrID = "0";
        }

        trainerList = new ArrayList<>();
        listview = (ListView) findViewById(R.id.trainer_listview);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        addRequest();
    }

    private void addRequest() {
        MyProgressDialog.showDialog(TrainersDetails.this);
        RequestQueue queue = Volley.newRequestQueue(TrainersDetails.this);
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.Web_login,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.e("Trainer", "" + response);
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
                                    Trainer model = new Trainer();
                                    model.setTrainerName(jobject.getString("trainerName"));
                                    model.setTrainerAge(jobject.getString("trainerAge"));
                                    model.setTrainerQualification(jobject.getString("trainerQualification"));
                                    model.setTrainerExperience(jobject.getString("trainerExperience"));
                                    model.setTrainerTraining(jobject.getString("trainingDone"));
                                    trainerList.add(model);
                                }
                                adapter = new TrainerdetailAdapter(TrainersDetails.this, R.layout.trainer_detail_listview_row, trainerList);
                                listview.setAdapter(adapter);

                            } else {
                                // Toast.makeText(TrainersDetails.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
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
                params.put("user_id", userID);
                params.put("org_id", orgID);
                params.put("center_id", cenetrID);
                params.put("action", "allTrainer");
                Log.e("Trainer Parameter", "" + params);
                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }
}