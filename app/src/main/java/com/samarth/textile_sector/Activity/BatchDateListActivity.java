package com.samarth.textile_sector.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.os.Bundle;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.samarth.textile_sector.Adapter.BatchDatesAdapter;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.NetworkRequest;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Model.BatchDate;
import com.samarth.textile_sector.R;

public class BatchDateListActivity extends AppCompatActivity {


    String id, tcId;
    private SwipeRefreshLayout refreshLayout;
    private int current_page=0;
     RecyclerView recyclerView;
     boolean end=false;
    ArrayList<Object> dates=new ArrayList<>();
    private Session session;
    private BatchDatesAdapter adapter;
    String current_date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_batch_date_list);
        id=getIntent().getStringExtra("id");
        tcId =getIntent().getStringExtra("tcid");
        getSupportActionBar().setTitle("Batch id - "+id);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        session = new Session(getApplicationContext());

        refreshLayout =  findViewById(R.id.swipeRefreshLayout);
        refreshLayout.setOnRefreshListener(() -> {
            current_page = 0;
            getDates(current_page);
        });



        recyclerView = findViewById(R.id.list);
        // Set the adapter

        final GridLayoutManager manager = new GridLayoutManager(this, 1);

        recyclerView.setLayoutManager(manager);
        adapter = new BatchDatesAdapter(this, dates, recyclerView,id, tcId);
        recyclerView.setAdapter(adapter);

        getDates(current_page);

    }

    void getDates(final int page) {

        try {
            // Show loader only on first page
            if (page == 0) {
                refreshLayout.setRefreshing(true);
                dates.clear();
                end = false;
            }

            String url = CommonUrl.BATCH_DATE_LIST;
            boolean get = false;
            NetworkRequest request = new NetworkRequest(this, url);

            Map<String, String> params = new HashMap<>();
            params.put("device_id", session.getDeviceId(this));
            params.put("user_id", session.getUserID());
            params.put("tc_id", tcId);
            params.put("batch_id", id);
            params.put("page", page + "");
            request.setParams(params);

            request.makeRequest(new NetworkRequest.listeners() {
                @Override
                public void onResponse(String response) {
                    try {
                        refreshLayout.setRefreshing(false);
                        MyProgressDialog.hideDialog();

                        JSONObject json = new JSONObject(response);

                        if (json.getString("status").equalsIgnoreCase("success")) {

                            JSONObject data = json.getJSONObject("data");
                            current_date = data.getString("current_date");

                            JSONArray jarr = data.getJSONArray("batchesTime");
                            if (jarr.length() == 0) end = true;

                            if (!dates.isEmpty() && dates.get(dates.size() - 1) == null)
                                dates.remove(dates.size() - 1);

                            for (int i = 0; i < jarr.length(); i++) {
                                JSONObject jobj = jarr.getJSONObject(i);

                                BatchDate batch = new BatchDate();
                                batch.setBatch_start(jobj.getString("batch_start"));
                                batch.setTheory_from_time(jobj.getString("theory_from_time"));
                                batch.setTheory_to_time(jobj.getString("theory_to_time"));
                                batch.setTotal_theory_time(jobj.getString("total_theory_time"));
                                batch.setPractical_from_time(jobj.getString("practical_from_time"));
                                batch.setPractical_to_time(jobj.getString("practical_to_time"));
                                batch.setTotal_practical_time(jobj.getString("total_practical_time"));

                                dates.add(batch);
                            }

                            adapter.setLoaded();
                            adapter.notifyDataSetChanged();
                        }

                    } catch (Exception e) {
                        refreshLayout.setRefreshing(false);
                    }
                }

                @Override
                public void onError(String error) {
                    refreshLayout.setRefreshing(false);
                    Toast.makeText(getApplicationContext(), R.string.server_error, Toast.LENGTH_SHORT).show();
                    MyProgressDialog.hideDialog();
                }
            }, get);

        } catch (Exception ex) {
            ex.printStackTrace();
            refreshLayout.setRefreshing(false);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }
}
