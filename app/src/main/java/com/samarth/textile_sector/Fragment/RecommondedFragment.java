package com.samarth.textile_sector.Fragment;


import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.samarth.textile_sector.Activity.MyApplication;
import com.samarth.textile_sector.Adapter.Recom_Adapter;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.ExpendableListViews;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.RecomModel;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class RecommondedFragment extends Fragment implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {
    View view;
    JSONArray jArray, jArray2;

    public static HashMap<String, ArrayList<RecomModel>> map_course;
    Session session;
    EditText recommendation_acceptance, recommendation_comments, remarks;
    Button buttonSubmit;
    Spinner decision_making;
    ExpendableListViews listview;
    ArrayList<RecomModel> walletlist;
    Recom_Adapter adapter;
    ArrayList<RecomModel> walletlist_lab;
    ArrayList<RecomModel> walletlist_classroom;
    String desision;
    LinearLayout no_data_found;
    ArrayList<String> arrCourseString = new ArrayList<String>();

    public static RecommondedFragment newInstance() {
        RecommondedFragment fragment = new RecommondedFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.recommandation, container, false);
        TrainingCenterActivity.toolbar_tittle.setText("Training Center Detail");
        session = new Session(getActivity());

        map_course = new HashMap<>();
        jArray = new JSONArray();
        jArray2 = new JSONArray();
        getField();
        buttonSubmit.setOnClickListener(this);
        if (ConnectivityReceiver.isConnected()) {
            getRecommandation();
        }
        return view;
    }

    public void getField() {
        listview = (ExpendableListViews) view.findViewById(R.id.listview_data);
        recommendation_acceptance = (EditText) view.findViewById(R.id.recommendation_acceptance);
        no_data_found = (LinearLayout) view.findViewById(R.id.no_data_found);
        recommendation_comments = (EditText) view.findViewById(R.id.recommendation_coment);
        remarks = (EditText) view.findViewById(R.id.remarks);
        decision_making = (Spinner) view.findViewById(R.id.decision_making);
        buttonSubmit = (Button) view.findViewById(R.id.reco_trainere_info);
        walletlist = new ArrayList<>();
        walletlist_lab = new ArrayList<>();
        walletlist_classroom = new ArrayList<>();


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
        if (ConnectivityReceiver.isConnected()) {
            getTrainingCenterDetail();
        }
    }

    private void getTrainingCenterDetail() {
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.GET_RECOMMONDED, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("Data save successfully")) {
                        JSONObject jsonObject = ja.getJSONObject("data");
                        recommendation_acceptance.setText(jsonObject.getString("recomendation_target"));
                        recommendation_comments.setText(jsonObject.getString("recomendation_comment"));
                        if (jsonObject.getString("final_remarks").equalsIgnoreCase("")) {
                          //  buttonSubmit.setVisibility(View.GONE);
                        } else {
                            decision_making.setEnabled(false);
                            remarks.setEnabled(false);
                            decision_making.setBackgroundColor(Color.parseColor("#D3D3D3"));
                            remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
                            remarks.setText(jsonObject.getString("final_remarks"));
                            for (int i = 0; i < decision_making.getCount(); i++) {
                                if (decision_making.getItemAtPosition(i).toString().equalsIgnoreCase(jsonObject.getString("final_decision"))) {
                                    decision_making.setSelection(i);
                                }
                            }
                        }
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
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
                params.put("org_id", session.getORGID());
                params.put("centerid", session.getCenterID());

                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void SaveTrainingCenterDetail() {
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.SUBMIT_RECOMMONDED, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("Data save successfully")) {
                        logoutHandler();
                        if (ConnectivityReceiver.isConnected()) {
                            setVerificationData();
                        }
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
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
                params.put("org_id", session.getORGID());
                params.put("centerid", session.getCenterID());
                params.put("recomendation_target", recommendation_acceptance.getText().toString());
                params.put("recomendation_comment", recommendation_comments.getText().toString());
                params.put("final_decision", decision_making.getSelectedItem().toString());
                params.put("final_remarks", remarks.getText().toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.reco_trainere_info) {
            /* if (decision_making.getSelectedItem().toString().equalsIgnoreCase("-Select-")) {
                    Toast.makeText(getActivity(), "Please Select Decision", Toast.LENGTH_SHORT).show();
                }*/

               /* Log.e("MAP COURSE SIZE", "" + map_course.size());
                jArray2 = new JSONArray();
                for (Map.Entry entrys : map_course.entrySet()) {

                    for (int i = 0; i < map_course.get(entrys.getKey()).size(); i++) {
                        Log.e("RECOMM COURSE SIZE", "" + map_course.get(entrys.getKey()).get(i).getSector());
                        JSONObject jGroup = new JSONObject();// /sub Object
                        try {
                            jGroup.put("CourseID", map_course.get(entrys.getKey()).get(i).getId());
                            jGroup.put("Sector", map_course.get(entrys.getKey()).get(i).getSector());
                            jGroup.put("Course", map_course.get(entrys.getKey()).get(i).getCourse());
                            jGroup.put("Machine", map_course.get(entrys.getKey()).get(i).getNoofmachine());
                            jGroup.put("Seats", map_course.get(entrys.getKey()).get(i).getSeats());
                            jArray2.put(jGroup);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }
                Log.e("RECOMMONDATION ARRAY", "" + jArray2.toString());
                if (ConnectivityReceiver.isConnected()) {
                    SaveTrainingCenterDetail();
                    Common.saveRemarks(getActivity(), "", "Recommendation", "Recommendation", desision, remarks.getText().toString());
                }*/
            if (ConnectivityReceiver.isConnected()) {
                FinalReportsFragment finalReportsFragment = new FinalReportsFragment();
                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) finalReportsFragment.newInstance()).addToBackStack("tag").commit();
            } else {
                Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void logoutHandler() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity());
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Proposal has been successfully submitted.");
        alertDialog.setPositiveButton("Next", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                Toast.makeText(getActivity(), "Next Screen is under development", Toast.LENGTH_SHORT).show();

            }
        });

        alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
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

    private void getRecommandation() {
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.GETRRECOMAI,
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
                                JSONArray jArray = jsonObject.getJSONArray("data");
                                for (int i = 0; i < jArray.length(); i++) {
                                    RecomModel model = new RecomModel();
                                    JSONObject job = jArray.getJSONObject(i);
                                    model.setId(job.getString("id"));
                                    model.setCourseId(job.getString("courseid"));
                                    model.setSector(job.getString("sector_name"));
                                    model.setRemarks(job.getString("remarks"));
                                    model.setCourse(job.getString("course_name"));
                                    model.setNoofmachine("" + job.getString("machine_no"));
                                    model.setSeats("" + job.getString("seats"));
                                    model.setSector_verify("" + jArray.getJSONObject(i).getString("verifySector"));
                                    model.setCourse_verify("" + jArray.getJSONObject(i).getString("verifyCourse"));
                                    model.setMachine_verify("" + jArray.getJSONObject(i).getString("verifyMachine"));
                                    model.setSeats_verify("" + jArray.getJSONObject(i).getString("verifySeats"));
                                    walletlist.add(model);
                                }
                                if(walletlist.size()!=0) {
                                    no_data_found.setVisibility(View.GONE);
                                    adapter = new Recom_Adapter(getActivity(), R.layout.recom_listview_new_item, walletlist, "course");
                                    listview.setAdapter(adapter);
                                    adapter.notifyDataSetChanged();
                                }
                                else
                                {
                                    no_data_found.setVisibility(View.VISIBLE);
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


                    CourseFragment coursesDetailTab = new CourseFragment(4);
                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) coursesDetailTab).addToBackStack("tag").commit();
                    return true;
                }
                return false;
            }
        });
    }

    private void setVerificationData() {
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.VERIFICATION, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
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
                params.put("centerid", "" + session.getCenterID());
                params.put("org_id", "" + session.getORGID());
                params.put("Modulename", "Recommendation");
                params.put("submodule", "Recommendation");
                params.put("course_verify", jArray2.toString());
                Log.e("COURSE_verify", "" + params.toString());
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected) {
            getTrainingCenterDetail();
            getRecommandation();
        }
    }
}
