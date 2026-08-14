package com.samarth.textile_sector.Fragment;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.samarth.textile_sector.Activity.Add_Classroom_Activity;
import com.samarth.textile_sector.Activity.Login_Separation;
import com.samarth.textile_sector.Activity.MyApplication;
import com.samarth.textile_sector.Adapter.class_room_list_adapter;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.MainActivity;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.Model.PaginationScrollListener;
import com.samarth.textile_sector.R;

;

public class Class_room_list_fragment extends Fragment implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {

    View view;
    RecyclerView infrastructure_listview;
    ArrayList<Infrastructure> InfrastructureList;
    // IAListDetailFragmentAdapter adapter;
    String[] IA_Name = {"1: AGA KHAN RURAL SUPPORT PROGRAMME INDIA", "2: ORION EDUTECH PVT LTD", "3: HCL info"};
    String[] Training_Center_Name = {"ISDS Training Center", "Surya Wire", "Samarth Training Center"};
    String[] State = {"ANDAMAN AND NICOBAR", "ANDHRA PRADESH", "ARUNACHAL PRADESH", "ASSAM", "BIHAR", "CHANDIGARH"};
    String[] District = {"Bongagaon", "Cacher", "Charaideo"};
    String[] Building_Size = {"2", "5", "9"};
    Toolbar toolbar;
//    ProgressDialog progress;
    Session session;
    EditText search_list;
    LinearLayout no_data_found;
    ImageView cross;
    TextView no_data_found_text;

    boolean isSearch = false;
    class_room_list_adapter adapter;

    LinearLayoutManager linearLayoutManager;

    RecyclerView rv;
    ProgressBar progressBar;

    private static final int PAGE_START = 0;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private int TOTAL_PAGES = 2;
    private int currentPage = PAGE_START;
    public Button course_next_button;
    FloatingActionButton fab;

    public static Class_room_list_fragment newInstance() {
        Class_room_list_fragment fragment = new Class_room_list_fragment();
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
        view = inflater.inflate(R.layout.class_room_list_fragment, container, false);
        MainActivity.toolbar.setTitle("Class Room");
        InfrastructureList = new ArrayList<>();
//        progress = new ProgressDialog(getActivity());
        session = new Session(getActivity());

        getFields();
        course_next_button.setOnClickListener(this);
        return view;
    }

    private void getFields() {


        no_data_found_text = (TextView) view.findViewById(R.id.no_data_found_text);
        no_data_found = (LinearLayout) view.findViewById(R.id.no_data_found);
        course_next_button = (Button) view.findViewById(R.id.course_next_button);
        fab = (FloatingActionButton) view.findViewById(R.id.fab);

        rv = (RecyclerView) view.findViewById(R.id.class_room_recycler_view);
        progressBar = (ProgressBar) view.findViewById(R.id.main_progress);
        no_data_found = (LinearLayout) view.findViewById(R.id.no_data_found);
        no_data_found_text = (TextView) view.findViewById(R.id.no_data_found_text);


        linearLayoutManager = new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false);
        rv.setLayoutManager(linearLayoutManager);

        rv.setItemAnimator(new DefaultItemAnimator());

        add_adapter();
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity(), Add_Classroom_Activity.class);

                startActivity(intent);
            }
        });
        rv.addOnScrollListener(new PaginationScrollListener(linearLayoutManager) {
            @Override
            protected void loadMoreItems() {
                isLoading = true;
                currentPage += 1;
                if (ConnectivityReceiver.isConnected()) {


                    getTrainingCenterList(currentPage);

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


    }


    private void getTrainingCenterList(final int page) {

        progressBar.setVisibility(View.VISIBLE);

        RequestQueue queue = Volley.newRequestQueue(getActivity());
        if (page == 0) {
            no_data_found.setVisibility(View.VISIBLE);
            no_data_found_text.setText("Please Wait...");
        } else {
            no_data_found.setVisibility(View.GONE);
            no_data_found_text.setText("");
        }
        if (isSearch) {
            currentPage = 0;
            InfrastructureList.clear();
        }
        isSearch = false;
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CLASSROOM_LIST, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                isLoading = false;
                Log.d("classroom","response="+response);

                MyProgressDialog.hideDialog();
                progressBar.setVisibility(View.GONE);
//                if(progress.isShowing())
//                    progress.dismiss();
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONObject jsondata = ja.getJSONObject("data");
                        //TOTAL_PAGES = jsondata.getInt("totaldatacount");
                        JSONArray jsonArray = jsondata.getJSONArray("TotalClassRoom");
                        if (jsonArray.length() != 0) {
                            for (int i = 0; i < jsonArray.length(); i++) {

                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                Infrastructure infrastructure = new Infrastructure();
                                infrastructure.setClassRoomName(jsonObject.getString("rm_name"));
                                infrastructure.setCourse_Name(jsonObject.getString("course_name"));
                                infrastructure.setCourse_Id(jsonObject.getString("cid"));
                                infrastructure.setRoom_Id(jsonObject.getString("roomid"));
                                try {
                                    JSONObject json = jsonObject.getJSONObject("DecisionDetail");
                                    if (json.getString("remarks").equalsIgnoreCase("")) {
                                        infrastructure.setRemarks(false);
                                    } else {
                                        infrastructure.setRemarks(true);
                                    }
                                } catch (Exception e) {
                                    infrastructure.setRemarks(false);
                                }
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
                params.put("centerid", "" + session.getCenterID());
                Log.e("IA PARAM", "" + params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }


    private void add_adapter() {
        Log.e("InfrastructureList", "" + InfrastructureList.size());
        adapter = new class_room_list_adapter(getActivity(), InfrastructureList);
        //  adapter.addLoadingFooter();
        rv.setAdapter(adapter);

        adapter.notifyDataSetChanged();


    }


    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.course_next_button) {
            CourseFragment coursesDetailTab = new CourseFragment(3);
            FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
            transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
        }

    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected) {


            getTrainingCenterList(0);
        } else {
            Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

        }

    }

    @Override
    public void onResume() {
        super.onResume();
        currentPage = 0;
        InfrastructureList.clear();
        if (ConnectivityReceiver.isConnected()) {

            getTrainingCenterList(currentPage);
        } else {
            Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

        }
        MyApplication.getInstance().setConnectivityListener(this);

        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {

            /* private boolean doubleBackToExitPressedOnce;*/

            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP
                        && keyCode == KeyEvent.KEYCODE_BACK) {


                    CourseFragment coursesDetailTab = new CourseFragment(1);
                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();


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
