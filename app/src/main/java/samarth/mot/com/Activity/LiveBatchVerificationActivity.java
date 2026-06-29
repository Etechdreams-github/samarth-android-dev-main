package samarth.mot.com.Activity;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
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
import com.google.android.material.navigation.NavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import samarth.mot.com.Adapter.LiveBatchAdapter;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.MainActivity;
import samarth.mot.com.Model.Batch;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.Model.Infrastructure;
import samarth.mot.com.R;

public class LiveBatchVerificationActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, ConnectivityReceiver.ConnectivityReceiverListener {

    public Toolbar toolbar;
    public TextView toolbar_tittle;
    EditText input_password, old_password, confirm_password;
    Button submit_password;
    Session session;
    LiveBatchAdapter adapter;
    RecyclerView recyclerView;
    List<Batch> batchList;
    private ProgressBar progressBar;
    LinearLayout noDataFoundLl;
    TextView noDataFoundTv;
    String ipId;
    String ipName;
    String tcId;
    String tcName;
    Infrastructure tc;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_batch_verification);

        toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitle("");
        session = new Session(getApplicationContext());
        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);

        ipId = getIntent().getStringExtra("ip_id");
        ipName = getIntent().getStringExtra("ip_name");
        tcId = getIntent().getStringExtra("tc_id");
        tcName = getIntent().getStringExtra("tc_name");
        tc = (Infrastructure) getIntent().getSerializableExtra("tc");

        toolbar_tittle.setText("List Of Live Batches");

        setSupportActionBar(toolbar);

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.setDrawerListener(toggle);
        toggle.syncState();
        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        progressBar = findViewById(R.id.main_progress);
        noDataFoundLl = findViewById(R.id.no_data_found);
        noDataFoundTv = findViewById(R.id.no_data_found_text);
        recyclerView = findViewById(R.id.main_recycler);
        batchList = new ArrayList<>();
        adapter = new LiveBatchAdapter(this, batchList, tc);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void getTrainingCenterList() {
        progressBar.setVisibility(View.VISIBLE);
        RequestQueue queue = Volley.newRequestQueue(this, SSLTrustHelper.getTrustAllStack());
        noDataFoundLl.setVisibility(View.VISIBLE);
        noDataFoundTv.setText("Please Wait...");

        // Build into a temporary list and only replace batchList on success
        final List<Batch> tempList = new ArrayList<>();

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.LIVE_IP__LIST, new Response.Listener<String>() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onResponse(String response) {
                progressBar.setVisibility(View.GONE);
                try {
                    Utilities.showLog("LIVE_IP__LIST response: " + response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("1")) {

                        JSONArray jsonArray = ja.getJSONArray("ip_details");
                        Utilities.showLog("Live IPs = " + jsonArray.length());

                        boolean foundMatch = false;
                        // Use a set to dedupe batch ids
                        HashSet<String> seen = new HashSet<>();

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            if (jsonObject.optString("ip_id", "").trim().equals(ipId != null ? ipId.trim() : "")) {
                                JSONArray tcJsonArray = jsonObject.getJSONArray("ip_tc_details");
                                Utilities.showLog("Live TCs = " + tcJsonArray.length());
                                for (int j = 0; j < tcJsonArray.length(); j++) {
                                    JSONObject tcJsonObject = tcJsonArray.getJSONObject(j);
                                    if (tcJsonObject.optString("tc_id", "").trim().equals(tcId != null ? tcId.trim() : "")) {
                                        JSONArray batchJsonArray = tcJsonObject.getJSONArray("tc_batch_details");
                                        Utilities.showLog("Live Batches = " + batchJsonArray.length());
                                        for (int k = 0; k < batchJsonArray.length(); k++) {
                                            JSONObject batchJsonObject = batchJsonArray.getJSONObject(k);
                                            String batchId = batchJsonObject.optString("batch_id", "").trim();
                                            if (batchId.isEmpty()) continue;
                                            if (seen.contains(batchId)) continue;
                                            seen.add(batchId);

                                            Batch batch = new Batch();
                                            batch.setIPID(ipId);
                                            batch.setName(ipName);
                                            batch.setTCID(tcId);
                                            batch.setTrainingCenterName(tcName);
                                            batch.setId(batchId);
                                            batch.setBatchStartTime(batchJsonObject.optString("batch_start_date", ""));
                                            batch.setBatchEndTime(batchJsonObject.optString("batch_end_date", ""));
                                            batch.setCourseName(batchJsonObject.optString("batch_course_name", ""));
                                            String traineeCount = batchJsonObject.optString("batch_trainee_count", "0");
                                            try {
                                                batch.setTotalStudents(Integer.parseInt(traineeCount));
                                            } catch (NumberFormatException e) {
                                                batch.setTotalStudents(0);
                                            }
                                            Log.e("batch", batchJsonObject.toString());
                                            tempList.add(batch);
                                        }
                                        foundMatch = true;
                                        break; // break tc loop
                                    }
                                }
                                if (foundMatch) break; // break ip loop
                            }
                        }

                        // Replace only on success
                        if (!tempList.isEmpty()) {
                            batchList.clear();
                            batchList.addAll(tempList);
                            adapter.notifyDataSetChanged();
                            noDataFoundLl.setVisibility(View.GONE);
                            noDataFoundTv.setText("");
                        } else {
                            // No batches in response for this tc
                            if (batchList.isEmpty()) {
                                // no previous data either -> show empty state
                                noDataFoundLl.setVisibility(View.VISIBLE);
                                noDataFoundTv.setText("No Data Found");
                            } else {
                                // keep old data visible, but inform user
                                noDataFoundLl.setVisibility(View.GONE);
                                Toast.makeText(LiveBatchVerificationActivity.this, "No batches found.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    } else {
                        // API returned status != 1
                        String msg = ja.optString("message", "Failed to load data");
                        Utilities.showLog("API status != 1: " + msg);
                        if (batchList.isEmpty()) {
                            noDataFoundLl.setVisibility(View.VISIBLE);
                            noDataFoundTv.setText(msg);
                        } else {
                            noDataFoundLl.setVisibility(View.GONE);
                            Toast.makeText(LiveBatchVerificationActivity.this, msg, Toast.LENGTH_SHORT).show();
                        }
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                    Utilities.showLog("JSON parse error: " + e.getMessage());
                    if (batchList.isEmpty()) {
                        noDataFoundLl.setVisibility(View.VISIBLE);
                        noDataFoundTv.setText("Something went wrong. Tap to retry.");
                    } else {
                        noDataFoundLl.setVisibility(View.GONE);
                        Toast.makeText(LiveBatchVerificationActivity.this, "Response error. Showing cached data.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.setVisibility(View.GONE);
                Utilities.handleVolleyError(LiveBatchVerificationActivity.this, error);
                Utilities.showLog("Volley error: " + error.toString());
                // Keep old data if present; otherwise show error message and let user retry
                if (batchList.isEmpty()) {
                    noDataFoundLl.setVisibility(View.VISIBLE);
                    noDataFoundTv.setText("Failed to load data. Tap to retry.");
                } else {
                    noDataFoundLl.setVisibility(View.GONE);
                    Toast.makeText(LiveBatchVerificationActivity.this, "Failed to refresh. Showing last loaded data.", Toast.LENGTH_SHORT).show();
                }
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("apiLogin", "fV9]T6$E");
                params.put("apiPass", "!tdFQ9MW");
                params.put("pve_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(LiveBatchVerificationActivity.this));
                Log.e("IA PARAM", "" + params);
                return params;
            }
        };

        // ensure we don't get stale cached responses
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }
/*
    private void getTrainingCenterList() {
        progressBar.setVisibility(View.VISIBLE);
        RequestQueue queue = Volley.newRequestQueue(this, SSLTrustHelper.getTrustAllStack());
        noDataFoundLl.setVisibility(View.VISIBLE);
        noDataFoundTv.setText("Please Wait...");

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.LIVE_IP__LIST, new Response.Listener<String>() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onResponse(String response) {
                progressBar.setVisibility(View.GONE);
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("1")) {
                        JSONArray jsonArray = ja.getJSONArray("ip_details");
                        Utilities.showLog("Live IPs = " + jsonArray.length());
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            if(jsonObject.getString("ip_id").equals(ipId)) {
                                JSONArray tcJsonArray = jsonObject.getJSONArray("ip_tc_details");
                                Utilities.showLog("Live TCs = " + tcJsonArray.length());
                                for (int j = 0; j < tcJsonArray.length(); j++) {
                                    JSONObject tcJsonObject = tcJsonArray.getJSONObject(j);
                                    if(tcJsonObject.getString("tc_id").equals(tcId)) {
                                        JSONArray batchJsonArray = tcJsonObject.getJSONArray("tc_batch_details");
                                        Utilities.showLog("Live Batches = " + batchJsonArray.length());
                                        batchList.clear();
                                        for (int k = 0; k < batchJsonArray.length(); k++) {
                                            JSONObject batchJsonObject = batchJsonArray.getJSONObject(k);
                                            Batch batch = new Batch();
                                            batch.setIPID(ipId);
                                            batch.setName(ipName);
                                            batch.setTCID(tcId);
                                            batch.setTrainingCenterName(tcName);
                                            batch.setId(batchJsonObject.getString("batch_id"));
                                            batch.setBatchStartTime(batchJsonObject.getString("batch_start_date"));
                                            batch.setBatchEndTime(batchJsonObject.getString("batch_end_date"));
                                            batch.setCourseName(batchJsonObject.getString("batch_course_name"));
                                            batch.setTotalStudents(Integer.parseInt(batchJsonObject.getString("batch_trainee_count")));
                                            Log.e("batch", batchJsonObject.toString());
                                            batchList.add(batch);
                                        }
                                        break;
                                    }
                                }
                            }
                        }
                        if (batchList.size() == 0) {
                            noDataFoundLl.setVisibility(View.VISIBLE);
                            noDataFoundTv.setText("No Data Found");
                        } else {
                            noDataFoundLl.setVisibility(View.GONE);
                            noDataFoundTv.setText("");

                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        noDataFoundLl.setVisibility(View.VISIBLE);
                        noDataFoundTv.setText(ja.getString("message"));
                        Toast.makeText(LiveBatchVerificationActivity.this, ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.setVisibility(View.GONE);
                Utilities.handleVolleyError(LiveBatchVerificationActivity.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("apiLogin", "fV9]T6$E");
                params.put("apiPass", "!tdFQ9MW");
                params.put("pve_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(LiveBatchVerificationActivity.this));
                Log.e("IA PARAM", "" + params);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }
*/

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.home_image) {
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();
        try {
            if (id == R.id.home) {
                Intent intent = new Intent(getApplicationContext(), LiveImplementingPartnerVerificationActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            } else if (id == R.id.change_password) {
                openChangePassword();
            } else if (id == R.id.logout) {
                logoutHandler();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    public void openChangePassword() {
        final Dialog dialog = new Dialog(LiveBatchVerificationActivity.this);
        // Include dialog.xml file
        dialog.requestWindowFeature(Window.FEATURE_OPTIONS_PANEL);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        dialog.setContentView(R.layout.change_password);
        dialog.setCancelable(true);

        dialog.show();
        old_password = (EditText) dialog.findViewById(R.id.user_name);
        input_password = (EditText) dialog.findViewById(R.id.input_password);
        input_password.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {

                //                if(!Validation.isValidPassword(editable.toString()))
                //                {
                //                    input_password.setError("Password should contain 1 small letter,1 special Characters ,1 Digit,1 capital letter.");
                //                }

            }
        });

        confirm_password = (EditText) dialog.findViewById(R.id.confirm_password);
        confirm_password.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {


            }
        });
        submit_password = (Button) dialog.findViewById(R.id.submit_password);
        old_password.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    // Toast.makeText(getApplicationContext(), "Got the focus", Toast.LENGTH_LONG).show();
                } else {
                    //Toast.makeText(getApplicationContext(), "Lost the focus", Toast.LENGTH_LONG).show();
                }
            }
        });
        /*close_change_password = (Button) dialog.findViewById(R.id.close_change_password);
        close_change_password.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
        dialog.dismiss();
        }
        });*/
        submit_password.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String email_text = old_password.getText().toString();
                String pass = input_password.getText().toString();
                String con_pass = confirm_password.getText().toString();
                // con_passs = md5(con_pass);


                if (ConnectivityReceiver.isConnected()) {

                    if (old_password.getText().toString().toString().equals("")) {
                        Toast.makeText(getApplicationContext(), "Please enter old password", Toast.LENGTH_SHORT).show();
                    } else if (input_password.getText().toString().toString().equals("")) {
                        Toast.makeText(getApplicationContext(), "Please enter new password", Toast.LENGTH_SHORT).show();
                    } else if (confirm_password.getText().toString().toString().equals("")) {
                        Toast.makeText(getApplicationContext(), "Please enter new confirm", Toast.LENGTH_SHORT).show();
                    } else if (email_text.contains(" ")) {
                        Toast.makeText(getApplicationContext(), "No Spaces Allowed !", Toast.LENGTH_SHORT).show();
                    }
                    if (!pass.equalsIgnoreCase(con_pass)) {
                        Toast.makeText(getApplicationContext(), "Password doesn't match with your Confirm Password !", Toast.LENGTH_SHORT).show();
                    } else {

                        changePasswordAPI(dialog);
                    }

                } else {

                    Toast.makeText(getApplicationContext(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }


            }
        });
    }

    private void changePasswordAPI(final Dialog dialog) {


        RequestQueue queue = Volley.newRequestQueue(getApplicationContext(), SSLTrustHelper.getTrustAllStack());

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CHANGE_PASSWORD, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();

                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Utilities.handleVolleyError(getApplicationContext(), error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(getApplicationContext()));
                params.put("password", "" + old_password.getText().toString());
                params.put("new_password", "" + input_password.getText().toString());
                params.put("confirm_new_password", "" + confirm_password.getText().toString());
                Log.e("Password PARAM", "" + params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    public void logoutHandler() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to logout ?");
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                Intent i = new Intent(getApplicationContext(), Login_Separation.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                finish();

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

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        showSnack(isConnected);
    }

    private void showSnack(boolean isConnected) {
        String message;
        int color;
        if (isConnected) {
            message = "Good! Connected to Internet";
            color = Color.WHITE;
        } else {
            message = "Sorry! Not connected to internet";
            color = Color.RED;
        }

        // Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        getTrainingCenterList();
    }
}