package com.samarth.textile_sector.Fragment;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.samarth.textile_sector.Adapter.HumanResourcesAdapter;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.ExpendableListViews;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HumanResourcesListFragment extends Fragment {

    View view;
    ExpendableListViews infrastructure_listview;
    ArrayList<Infrastructure> InfrastructureList;
    HumanResourcesAdapter adapter;
    String[] infrastructure_name = {"ISDS Training Center", "Surya Wire", "Samarth Training Center"};
    int[] classroom = {1, 2, 3};
    int[] lab = {10, 11, 12};
    Toolbar toolbar;
    ProgressDialog progress;
    Session session;
    EditText remarks, search_list;
    LinearLayout edit_layout;
    ImageView cross;
    Button decision_Submit, human_next;
    Spinner decision_making;
    String desision;
    LinearLayout human_gone1, human_gone2;

    public static HumanResourcesListFragment newInstance() {
        return new HumanResourcesListFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.training_infra_structure_list2, container, false);
        TrainingCenterActivity.toolbar.setTitle("Human Resources");
        InfrastructureList = new ArrayList<>();
        progress = new ProgressDialog(getActivity());
        session = new Session(getActivity());

        getFields();

        decision_Submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (decision_making.getSelectedItem().toString().equalsIgnoreCase("-Select-")) {
                    Toast.makeText(getActivity(), "Please Select Decision", Toast.LENGTH_SHORT).show();
                } else if (remarks.length() == 0) {
                    Toast.makeText(getActivity(), "Please fill remarks", Toast.LENGTH_SHORT).show();
                } else {
                   // Common.saveRemarks(getActivity(), "", "Human Resourse", "Human Resourse", desision, remarks.getText().toString());
                    human_gone2.setVisibility(View.VISIBLE);
                }

            }
        });
        human_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                RecommondedFragment coursesDetailTab = new RecommondedFragment();
                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) coursesDetailTab).addToBackStack("tag").commit();
            }
        });


        return view;
    }

    private void getFields() {
        infrastructure_listview = (ExpendableListViews) view.findViewById(R.id.infrastructure_listview);
        search_list = (EditText) view.findViewById(R.id.search_list);
        remarks = (EditText) view.findViewById(R.id.remarks);
        decision_Submit = (Button) view.findViewById(R.id.decision_Submit);
        human_next = (Button) view.findViewById(R.id.human_next);
        edit_layout = (LinearLayout) view.findViewById(R.id.edit_layout);

        decision_making = (Spinner) view.findViewById(R.id.decision_making);
        human_gone1 = (LinearLayout) view.findViewById(R.id.human_gone1);
        human_gone2 = (LinearLayout) view.findViewById(R.id.human_gone2);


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

        getTrainingCenterList();


    }

    private void getTrainingCenterList() {
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.VIEW_HUMAN_RESOURCES_List, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                MyProgressDialog.hideDialog();
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    InfrastructureList.clear();

                    if (ja.getString("status").equalsIgnoreCase("success")) {

                        JSONObject jo = ja.getJSONObject("data");
                        JSONArray jsonArray = jo.getJSONArray("TrainerList");
                        for (int i = 0; i < jsonArray.length(); i++) {

                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            Infrastructure infrastructure = new Infrastructure();
                            infrastructure.setInfrastructure_name(jsonObject.getString("trainerName"));
                            infrastructure.setTotal_ClassRoom(jsonObject.getString("trainerQualification"));
                            infrastructure.setTotal_Labs(jsonObject.getString("designation"));
                            infrastructure.setTrainingExperience(jsonObject.getString("trainerExperience"));
                            infrastructure.setTrainingDone(jsonObject.getString("trainingDone"));
                            infrastructure.setTrainingImage(CommonUrl.MAIN_URL + "/uploads/training_data/trainer_document/" + jsonObject.getString("trainer_document"));
                            infrastructure.setId(jsonObject.getString("id"));
                            InfrastructureList.add(infrastructure);
                        }
                        try {
                            JSONObject json_decision = jo.getJSONObject("DecisionDetail");
                            String remark_detail = json_decision.getString("remarks");
                            String decision_detail = json_decision.getString("decision");
                            remarks.setText("" + remark_detail);
                            remarks.setEnabled(false);
                            remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
                            for (int k = 0; k < decision_making.getCount(); k++) {
                                if (decision_making.getItemAtPosition(k).toString().equalsIgnoreCase(decision_detail)) {
                                    decision_making.setSelection(k);
                                }
                            }
                            decision_making.setEnabled(false);
                            decision_making.setBackgroundColor(Color.parseColor("#D3D3D3"));

                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        add_adapter();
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
                params.put("org_id", session.getORGID());
                params.put("centerid", session.getCenterID());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void add_adapter() {
        Log.e("InfrastructureList", "" + InfrastructureList.size());
        adapter = new HumanResourcesAdapter(getActivity(), R.layout.ialist_fragement_item2, InfrastructureList);
        infrastructure_listview.setAdapter(adapter);
        adapter.notifyDataSetChanged();

    }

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


                    CourseFragment coursesDetailTab = new CourseFragment(0);
                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) coursesDetailTab).addToBackStack("tag").commit();


                    return true;
                }
                return false;
            }
        });
    }
}
