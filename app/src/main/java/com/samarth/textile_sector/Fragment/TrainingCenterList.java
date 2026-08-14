package com.samarth.textile_sector.Fragment;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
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
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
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
import com.samarth.textile_sector.Activity.Login_Separation;
import com.samarth.textile_sector.Activity.MyApplication;
import com.samarth.textile_sector.Adapter.DistrictSpinnerAdapter;
import com.samarth.textile_sector.Adapter.StateSpinnerAdapter;
import com.samarth.textile_sector.Adapter.TrainingCenterListAdapter;
import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.MainActivity;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.Model.PaginationScrollListener;
import com.samarth.textile_sector.Model.SpinnerModel;
import com.samarth.textile_sector.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.samarth.textile_sector.Activity.MyApplication.TAG;

;

public class TrainingCenterList extends Fragment implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {

    View view;
    ListView infrastructure_listview;
    ArrayList<Infrastructure> InfrastructureList;
    // IAListDetailFragmentAdapter adapter;
    String[] IA_Name = {"1: AGA KHAN RURAL SUPPORT PROGRAMME INDIA", "2: ORION EDUTECH PVT LTD", "3: HCL info"};
    String[] Training_Center_Name = {"ISDS Training Center", "Surya Wire", "Samarth Training Center"};
    String[] State = {"ANDAMAN AND NICOBAR", "ANDHRA PRADESH", "ARUNACHAL PRADESH", "ASSAM", "BIHAR", "CHANDIGARH"};
    String[] District = {"Bongagaon", "Cacher", "Charaideo"};
    String[] Building_Size = {"2", "5", "9"};
    Toolbar toolbar;
    ProgressDialog progress;
    Session session;
    EditText search_list;
    LinearLayout no_data_found, edit_layout;
    ImageView cross;
    TextView no_data_found_text;
    private Spinner spinnerDistrict, spinnerState;
    ArrayList<String> arrDistrictString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrDistrictModel;
    DistrictSpinnerAdapter districtSpinnerAdapter;
    ArrayList<String> arrStateString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrStateModel;
    StateSpinnerAdapter stateSpinnerAdapter;
    String stateID, distictID = "";
    int value = 2;
    boolean isSearch = false;
    TrainingCenterListAdapter adapter;

    LinearLayoutManager linearLayoutManager;

    RecyclerView rv;
    ProgressBar progressBar;

    private static final int PAGE_START = 0;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private int TOTAL_PAGES = 2;
    private int currentPage = PAGE_START;
    static int scheme_id;

    public static TrainingCenterList newInstance(int sc_id) {
        TrainingCenterList fragment = new TrainingCenterList();
        scheme_id=sc_id;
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
        view = inflater.inflate(R.layout.training_infra_structure, container, false);

        InfrastructureList = new ArrayList<>();
        progress = new ProgressDialog(getActivity());
        session = new Session(getActivity());
        MainActivity.toolbar_tittle.setText(session.getIAName());
        getFields();

        cross.setOnClickListener(this);
        return view;
    }

    private void getFields() {
        infrastructure_listview = (ListView) view.findViewById(R.id.infrastructure_listview);
        search_list = (EditText) view.findViewById(R.id.search_list);
        search_list.setHint("Training Center");
        edit_layout = (LinearLayout) view.findViewById(R.id.edit_layout);
        no_data_found_text = (TextView) view.findViewById(R.id.no_data_found_text);
        no_data_found = (LinearLayout) view.findViewById(R.id.no_data_found);
        cross = (ImageView) view.findViewById(R.id.cross);
        cross.setImageResource(R.mipmap.search);

        search_list.setVisibility(View.VISIBLE);
        spinnerState = (Spinner) view.findViewById(R.id.state);
        spinnerDistrict = (Spinner) view.findViewById(R.id.district);
        arrStateModel = new ArrayList<SpinnerModel>();
        arrDistrictModel = new ArrayList<SpinnerModel>();


        stateSpinnerAdapter = new StateSpinnerAdapter(getActivity(), R.layout.sector_items, arrStateModel);
        districtSpinnerAdapter = new DistrictSpinnerAdapter(getActivity(), R.layout.sector_items, arrDistrictModel);
        cross.setTag(R.drawable.cancel_button);
        rv = (RecyclerView) view.findViewById(R.id.main_recycler);
        progressBar = (ProgressBar) view.findViewById(R.id.main_progress);
        no_data_found = (LinearLayout) view.findViewById(R.id.no_data_found);
        no_data_found_text = (TextView) view.findViewById(R.id.no_data_found_text);


        linearLayoutManager = new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false);
        rv.setLayoutManager(linearLayoutManager);

        rv.setItemAnimator(new DefaultItemAnimator());

        add_adapter();
        rv.addOnScrollListener(new PaginationScrollListener(linearLayoutManager) {
            @Override
            protected void loadMoreItems() {
                isLoading = true;
                currentPage += 1;
                if (ConnectivityReceiver.isConnected()) {
                    if (isSearch) {
                        getSearchIA(currentPage);
                    } else {
                        getTrainingCenterList(currentPage);
                    }
                } else {
                    Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public int getTotalPageCount() {
                return TOTAL_PAGES;
            }

            @Override
            public boolean isLastPage() {
                return isLastPage;
            }

            @Override
            public boolean isLoading() {
                return isLoading;
            }
        });


        // mocking network delay for API call


        if (ConnectivityReceiver.isConnected()) {
            setStateSpinner();
            getTrainingCenterList(currentPage);
        } else {
            Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

        }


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


                        //   Toast.makeText(getActivity(), ja.getString("message"), Toast.LENGTH_SHORT).show();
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


    private void getTrainingCenterList(final int page) {

        progressBar.setVisibility(View.VISIBLE);
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        no_data_found.setVisibility(View.VISIBLE);
        no_data_found_text.setText("Please Wait...");
        if (isSearch) {
            currentPage = 0;
            InfrastructureList.clear();
        }
        isSearch = false;
        Log.e("API_CALL", "URL: " + CommonUrl.TRAINING_INFRASTRUCTURE_LIST);
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.TRAINING_INFRASTRUCTURE_LIST, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                isLoading = false;


                progressBar.setVisibility(View.GONE);
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONObject jarObj = ja.getJSONObject("data");
                        JSONArray jsonArray = jarObj.getJSONArray("TrainingCenter");
                        if (jsonArray.length() != 0) {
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
                            //add_adapter();
                            if (InfrastructureList.size() != 0) {
                                no_data_found.setVisibility(View.GONE);
                                adapter.notifyDataSetChanged();
                            } else {
                                no_data_found.setVisibility(View.VISIBLE);
                                no_data_found_text.setText("No Data Found");
                            }
                        } else {
                            isLastPage = true;
                            if (page == 0) {
                                no_data_found.setVisibility(View.VISIBLE);
                                no_data_found_text.setText("No Data Found");
                            }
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
                params.put("org_id", session.getORGID());
                params.put("page", "" + page);
                Log.e("IA PARAM", "" + params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    private void loadFirstPage() {
        Log.d(TAG, "loadFirstPage: ");
        progressBar.setVisibility(View.GONE);
//        if (currentPage <= TOTAL_PAGES) adapter.addLoadingFooter();
//        else isLastPage = true;

    }

    private void loadNextPage() {
        Log.d(TAG, "loadNextPage: " + currentPage);
        //    List<Infrastructure> movies = Infrastructure.createMovies(adapter.getItemCount());

        adapter.removeLoadingFooter();
        isLoading = false;

        // adapter.addAll(movies);

//        if (currentPage != TOTAL_PAGES) adapter.addLoadingFooter();
//        else isLastPage = true;
    }

    private void add_adapter() {
        Log.e("InfrastructureList", "" + InfrastructureList.size());
        adapter = new TrainingCenterListAdapter(getActivity(), InfrastructureList,scheme_id);
        //  adapter.addLoadingFooter();
        rv.setAdapter(adapter);

        adapter.notifyDataSetChanged();

    }

    private void getSearchIA(final int currentPage) {
        isSearch = true;
        Log.e("API_CALL", "URL (Search): " + CommonUrl.TRAINING_INFRASTRUCTURE_LIST);
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.TRAINING_INFRASTRUCTURE_LIST, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                MyProgressDialog.hideDialog();
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (!isLoading) {
                        InfrastructureList.clear();
                    }
                    isLoading = false;

                    if (ja.getString("status").equalsIgnoreCase("success")) {

                        JSONObject jarObj = ja.getJSONObject("data");
                        JSONArray jsonArray = jarObj.getJSONArray("TrainingCenter");
                        if (jsonArray.length() != 0) {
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
                            //add_adapter();
                            if (InfrastructureList.size() != 0) {
                                no_data_found.setVisibility(View.GONE);
                                adapter.notifyDataSetChanged();
                            } else {
                                no_data_found.setVisibility(View.VISIBLE);
                                no_data_found_text.setText("No Data Found");
                            }
                        } else {
                            isLastPage = true;
                            InfrastructureList.clear();
                            adapter.notifyDataSetChanged();
                            no_data_found.setVisibility(View.VISIBLE);
                            no_data_found_text.setText("No Data Found");
                        }
                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        MyProgressDialog.hideDialog();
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
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
                params.put("org_id", session.getORGID());
                params.put("keyword", search_list.getText().toString());
                params.put("state_id", stateID);
                params.put("page", "" + currentPage);
                try {
                    params.put("district_id", distictID);
                } catch (NullPointerException e) {

                }
                Log.e("PARAMS TRAINING",""+params.toString());
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.cross) {
            currentPage = 0;
            if (Common.isNetworkAvailable(getContext())) {
                getSearchIA(currentPage);
            } else {
                Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected) {
            setStateSpinner();

            getTrainingCenterList(currentPage);
        } else {
            Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

        }

    }

    @Override
    public void onResume() {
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

                    if (isSearch) {
                        if (ConnectivityReceiver.isConnected()) {
                            FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                            transactions.replace(R.id.flContent, (Fragment) TrainingCenterList.newInstance(scheme_id)).addToBackStack("tag").commit();
                        } else {
                            Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                        }
                    } else {
                        FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) IAListDetailFragment.newInstance()).addToBackStack("tag").commit();

                    }


                    return true;
                }
                return false;
            }
        });
    }

    public void logoutHandler() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity());
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to logout ?");
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                Intent i = new Intent(getActivity(), Login_Separation.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                getActivity().finish();

            }
        });

        alertDialog.setNegativeButton("NO", new DialogInterface.OnClickListener() {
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
}