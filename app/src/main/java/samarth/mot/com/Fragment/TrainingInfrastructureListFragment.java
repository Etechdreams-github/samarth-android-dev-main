package samarth.mot.com.Fragment;

import android.app.ProgressDialog;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import samarth.mot.com.Activity.MyApplication;
import samarth.mot.com.Adapter.DistrictSpinnerAdapter;
import samarth.mot.com.Adapter.StateSpinnerAdapter;
import samarth.mot.com.Adapter.TrainingInfrastructureListAdapter;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.ExpendableListViews;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.MainActivity;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.Model.Infrastructure;
import samarth.mot.com.Model.SpinnerModel;
import samarth.mot.com.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TrainingInfrastructureListFragment extends Fragment implements View.OnClickListener,ConnectivityReceiver.ConnectivityReceiverListener {

    View view;
    ExpendableListViews infrastructure_listview;
    ArrayList<Infrastructure> InfrastructureList;
    TrainingInfrastructureListAdapter adapter;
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
    boolean isSearch=false;
    LinearLayout no_data_found;
    TextView no_data_found_text;
    public static TrainingInfrastructureListFragment newInstance() {
        TrainingInfrastructureListFragment fragment = new TrainingInfrastructureListFragment();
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
        MainActivity.toolbar_tittle.setText("List Of Training Center( " + session.getIAName() + ")");
        InfrastructureList = new ArrayList<>();
        progress = new ProgressDialog(getActivity());


        getFields();
        cross.setOnClickListener(this);

        return view;
    }

    private void getFields() {
        infrastructure_listview = (ExpendableListViews) view.findViewById(R.id.infrastructure_listview);
        search_list = (EditText) view.findViewById(R.id.search_list);
        no_data_found_text = (TextView) view.findViewById(R.id.no_data_found_text);
        search_list.setHint("Training Center Name");
        edit_layout = (LinearLayout) view.findViewById(R.id.edit_layout);
        no_data_found = (LinearLayout) view.findViewById(R.id.no_data_found);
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
      if(ConnectivityReceiver.isConnected()) {
          setStateSpinner();

          getTrainingCenterList();
      }
      else
      {
          Toast.makeText(getActivity(),"Please Check Your Internet Connection",Toast.LENGTH_SHORT).show();

      }

    }

    private void setStateSpinner() {
        RequestQueue queue = Volley.newRequestQueue(getActivity(), SSLTrustHelper.getTrustAllStack());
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
        RequestQueue queue = Volley.newRequestQueue(getActivity(), SSLTrustHelper.getTrustAllStack());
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
                params.put("state_id", "" + stateID);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void getTrainingCenterList() {
        isSearch=false;
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity(), SSLTrustHelper.getTrustAllStack());
        no_data_found.setVisibility(View.VISIBLE);
        no_data_found_text.setText("Please Wait...");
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
                            infrastructure.setIAInfrastructure_name(session.getIAName());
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

                        if(InfrastructureList.size()!=0) {
                            no_data_found.setVisibility(View.GONE);
                            add_adapter();
                        }
                        else {
                            no_data_found.setVisibility(View.VISIBLE);
                            no_data_found_text.setText("No Data Found");
                        }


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

    private void add_adapter() {
        Log.e("InfrastructureList", "" + InfrastructureList.size());
        adapter = new TrainingInfrastructureListAdapter(getActivity(), R.layout.ialist_fragement_item3_map, InfrastructureList);
        infrastructure_listview.setAdapter(adapter);
        adapter.notifyDataSetChanged();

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
                    if(isSearch)
                    {
                        if(ConnectivityReceiver.isConnected())
                        {
                            setStateSpinner();

                            getTrainingCenterList();
                        }
                        else
                        {
                            Toast.makeText(getActivity(),"Please Check Your Internet Connection",Toast.LENGTH_SHORT).show();

                        }
                    }else {
                        FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) IAListDetailFragment.newInstance()).addToBackStack("tag").commit();

                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void getSearchIA() {
        isSearch=true;
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity(), SSLTrustHelper.getTrustAllStack());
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
                        add_adapter();
                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        MyProgressDialog.hideDialog();
                     //   Toast.makeText(getActivity(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                    add_adapter();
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
            if (ConnectivityReceiver.isConnected()) {
                getSearchIA();
            } else {
                Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

            }
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if(isConnected)
        {
            setStateSpinner();

            getTrainingCenterList();
        }
        else
        {
            Toast.makeText(getActivity(),"Please Check Your Internet Connection",Toast.LENGTH_SHORT).show();

        }
    }
}
