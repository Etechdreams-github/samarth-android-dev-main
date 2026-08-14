package com.samarth.textile_sector.Fragment;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import androidx.fragment.app.Fragment;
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
import com.samarth.textile_sector.Adapter.PaginationAdapter;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.Model.PaginationScrollListener;
import com.samarth.textile_sector.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.samarth.textile_sector.Activity.MyApplication.TAG;

;

public class IAListFragment extends Fragment {

    View view;
    ListView infrastructure_listview;
    ArrayList<Infrastructure> InfrastructureList;
    //IAListAdapter adapter;
    String[] infrastructure_name = {"ISDS Training Center", "Surya Wire", "Samarth Training Center"};
    String[] classroom = {"1", "2", "3"};
    String[] lab = {"24-05-2018", "25-05-2018", "26-05-2018"};
    Toolbar toolbar;
    ProgressDialog progress;
    LinearLayout no_data_found;
    Session session;
    PaginationAdapter adapter;
    TextView no_data_found_text;
    LinearLayoutManager linearLayoutManager;

    RecyclerView rv;
    ProgressBar progressBar;

    private static final int PAGE_START = 0;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private int TOTAL_PAGES = 2;
    private int currentPage = PAGE_START;

    public static IAListFragment newInstance() {
        IAListFragment fragment = new IAListFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.training_infra_structure, container, false);
        InfrastructureList = new ArrayList<>();
        progress = new ProgressDialog(getActivity());
        session = new Session(getActivity());
        getFields();
        return view;
    }

    private void getFields() {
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

                // mocking network delay for API call

                getTrainingCenterList(currentPage);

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

        getTrainingCenterList(currentPage);


        // getTrainingCenterList();
      /*  for (int i = 0; i < infrastructure_name.length; i++) {


            Infrastructure infrastructure = new Infrastructure();
            infrastructure.setInfrastructure_name(infrastructure_name[i]);
            infrastructure.setTotal_ClassRoom(classroom[i]);
            infrastructure.setTotal_Labs(lab[i]);

            InfrastructureList.add(infrastructure);
        }*/
        //  add_adapter();
        /* getTrainingCenterList();*/


    }

    private void getTrainingCenterList(final int page) {
        progressBar.setVisibility(View.VISIBLE);
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        no_data_found.setVisibility(View.VISIBLE);
        no_data_found_text.setText("Please Wait...");
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.TRAINING_IA_LIST, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONObject jsondata = ja.getJSONObject("data");
                        JSONArray jsonArray = jsondata.getJSONArray("IAList");
                        if (jsonArray.length() != 0) {
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                Infrastructure infrastructure = new Infrastructure();
                                infrastructure.setInfrastructure_name(jsonObject.getString("Pia_Name"));
                                infrastructure.setTotal_ClassRoom(jsonObject.getString("acknowledgementdate"));
                                infrastructure.setCenter_Name(jsonObject.getString("state_name"));
                                infrastructure.setTotal_count(jsonObject.getString("total_count"));
                                infrastructure.setState_Name(jsonObject.getString("district_name"));
                                infrastructure.setId(jsonObject.getString("Id"));
                                infrastructure.setSchemeId(jsonObject.optInt("scheme_id",1));
                                InfrastructureList.add(infrastructure);
                            }
                            if (InfrastructureList.size() != 0) {
                                no_data_found.setVisibility(View.GONE);
                                adapter.notifyDataSetChanged();
                            } else {
                                no_data_found.setVisibility(View.VISIBLE);
                                no_data_found_text.setText("No Data Found");
                            }
                        } else {
                            isLastPage = true;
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
        adapter = new PaginationAdapter(getActivity(), InfrastructureList);
        //  adapter.addLoadingFooter();
        rv.setAdapter(adapter);

        adapter.notifyDataSetChanged();

    }
}