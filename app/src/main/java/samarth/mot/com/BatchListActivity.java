package samarth.mot.com;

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
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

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
import java.util.Map;

import samarth.mot.com.Activity.Login_Separation;
import samarth.mot.com.Adapter.BatchAdapter;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.NetworkRequest;
import samarth.mot.com.Common.OnLoadMoreListener;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.Model.Batch;
import samarth.mot.com.Model.ConnectivityReceiver;

public class BatchListActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, ConnectivityReceiver.ConnectivityReceiverListener {
    public static Toolbar toolbar;
    public static TextView toolbar_tittle;
    EditText input_password, old_password, confirm_password;
    Button submit_password;
    Session session;
    ArrayList<Object> batches = new ArrayList<>();
    int current_page = 0;
    private boolean end=false;
    private RecyclerView recyclerView;
    private BatchAdapter adapter;
    private SwipeRefreshLayout refreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_batch_list);
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitle("");
        session = new Session(getApplicationContext());
        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);
        toolbar_tittle.setText("List Of Active Batch");
        setSupportActionBar(toolbar);


        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.setDrawerListener(toggle);
        toggle.syncState();
        // getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu_camera);
        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);



        refreshLayout = (SwipeRefreshLayout) findViewById(R.id.swipeRefreshLayout);
        refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                current_page = 0;
                getBatches(current_page);
            }
        });



        recyclerView = (RecyclerView) findViewById(R.id.list);
        // Set the adapter

        final GridLayoutManager manager = new GridLayoutManager(this, 1);
//        manager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
//            @Override
//            public int getSpanSize(int position) {
//                if (images.get(position) != null) {
//                    if (images.get(position) instanceof AdView)
//                        return 2;
//                    else if (images.get(position) instanceof ArrayList)
//                        return 2;
//                    else if (images.get(position) instanceof com.facebook.ads.AdView)
//                        return 2;
//                    else return 1;
//                }
//
//                return 2;
//            }
//        });
        recyclerView.setLayoutManager(manager);
        adapter = new BatchAdapter(this, batches, recyclerView);
        recyclerView.setAdapter(adapter);
        adapter.setOnLoadMoreListener(new OnLoadMoreListener() {
            @Override
            public void onLoadMore() {
                if (end)
                    return;

                current_page++;
                getBatches(current_page);


            }
        });


        getBatches(current_page);

    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {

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
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement

        if (id == R.id.home_image) {
            Intent intent = new Intent(getApplicationContext(), BatchListActivity.class);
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

            } else if (id == R.id.change_password) {
                openChangePassword();

            } else if (id == R.id.logout) {
                logoutHandler();
            }
          /*  if (id == R.id.nav_camera) {
                fragmentClass = FragmentOne.class;
            } else if (id == R.id.nav_gallery) {
                fragmentClass = FragmentTwo.class;
            } else if (id == R.id.nav_slideshow) {
                fragmentClass = FragmentOne.class;
            } else if (id == R.id.nav_manage) {
                fragmentClass = FragmentTwo.class;
            } else if (id == R.id.nav_share) {
                fragmentClass = FragmentOne.class;
            } else if (id == R.id.nav_send) {
                fragmentClass = FragmentTwo.class;
            }
            fragment = (Fragment) fragmentClass.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
        }
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
*/

        } catch (Exception e) {
            e.printStackTrace();
        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    public void openChangePassword() {
        final Dialog dialog = new Dialog(BatchListActivity.this);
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

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CHANGE_IP_PASSWORD, new Response.Listener<String>() {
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


    void getBatches(final int page) {

        try {
            if(current_page==0)
                refreshLayout.setRefreshing(true);
            else
                refreshLayout.setRefreshing(false);
//            MyProgressDialog.showDialog(this);
            String url = CommonUrl.BATCH_LIST;
            boolean get = false;
            NetworkRequest request = new NetworkRequest(this, url);

//            JSONObject jsonBody = new JSONObject();
//            request.setBody(jsonBody);

            Map<String, String> params = new HashMap<String, String>();
            params.put("device_id", session.getDeviceId(this));
            params.put("user_id", session.getUserID());
            params.put("tc_id", session.getTCID());
            params.put("ip_id", session.getIPID());
            params.put("page", page + "");
            params.put("action", "getBatchDetail");
            request.setParams(params);

            try {
                JSONObject jsonBody = new JSONObject();
                jsonBody.put("device_id", session.getDeviceId(this));
                jsonBody.put("user_id", session.getUserID());
                jsonBody.put("tc_id", session.getTCID());
                jsonBody.put("ip_id", session.getIPID());
                jsonBody.put("page", page + "");
                jsonBody.put("action", "getBatchDetail");
                request.setBody(jsonBody);
            } catch (JSONException e) {
                e.printStackTrace();
            }


            request.makeRequest(new NetworkRequest.listeners() {
                @Override
                public void onResponse(String response) {
                    Log.d("BATCH_RESPONSE", response);
                    try {
                        refreshLayout.setRefreshing(false);
                        MyProgressDialog.hideDialog();
                        JSONObject json = new JSONObject(response);
                        if (json.getString("status").equalsIgnoreCase("success")) {

                            if(current_page==0)
                            {
                                batches.clear();
                                end=false;
                            }

                            JSONObject data = json.getJSONObject("data");
                            JSONArray jarr = data.getJSONArray("batchData");
                            if(jarr.length()==0)
                                end=true;

                            if (batches.size() > 0 && batches.get(batches.size() - 1) == null)
                                batches.remove(batches.size() - 1);

                            for (int i = 0; i < jarr.length(); i++) {
                                JSONObject jobj = jarr.getJSONObject(i);
                                Batch batch = new Batch();
                                batch.setIPID(jobj.getString("ip_id"));
                                batch.setTCID(jobj.getString("tc_id"));
                                batch.setName(jobj.getString("batch_name"));
                                batch.setLongitude(jobj.getString("longitude"));
                                batch.setLatitude(jobj.getString("latitude"));
                                batch.setId(jobj.getString("batch_id"));
                                batch.setStartTime(jobj.getString("batch_start"));
                                batch.setEndTime(jobj.getString("batch_end"));
//                                batch.setStartTime(jobj.getString("batch_created_on"));
                                batch.setCourseCode(jobj.getString("course_code"));
                                batch.setCourseName(jobj.getString("course_name"));
                                batch.setTrainingCenterName(jobj.getString("tcName"));
                                batch.setTrainerName(jobj.getString("trainer_name"));
                                batch.setBatchStartTime(jobj.getString("batch_start_time"));
                                batch.setBatchEndTime(jobj.getString("batch_end_time"));
                                batch.setTotalStudents(jobj.getInt("batch_total_students"));
                                batches.add(batch);
                            }

                            if (!end) {
                                batches.add(null);
                            }

                            adapter.setLoaded();
                            adapter.notifyDataSetChanged();



                        }
//                        JSONObject status = json.getJSONObject("status");
//                        if (status.getInt("err_cd") == 0) {
//
//
//                            viewBinding.progress.setVisibility(View.INVISIBLE);
//                            viewBinding.centerLayout.setVisibility(View.VISIBLE);
//                            JSONArray jarr_premium = json.getJSONArray("premium_games");
//                            List<GameDetail> list = Arrays.asList(gson.fromJson(jarr_premium.toString(), GameDetail[].class));
//                            premiumgames = new ArrayList<>(list);
//
//                            JSONArray jarr_free = json.getJSONArray("free_games");
//                            List<GameDetail> list2 = Arrays.asList(gson.fromJson(jarr_free.toString(), GameDetail[].class));
//                            freegames = new ArrayList<>(list2);
//
//                            freeadapter.setData(freegames);
//                            freeadapter.notifyDataSetChanged();
//
//                            premiumadapter.setData(premiumgames);
//                            premiumadapter.notifyDataSetChanged();
//
//
//                        } else {
//
//                            viewBinding.progress.setVisibility(View.INVISIBLE);
//                            handleErrorCode(status.getString("err_cd"), status.getString("err_msg_cd"));
//
////                                Toast.makeText(getApplicationContext(), R.string.youare_already_registered,Toast.LENGTH_SHORT).show();
////
//                        }
                    } catch (Exception e) {
//                        viewBinding.progress.setVisibility(View.INVISIBLE);
//                    Toast.makeText(LoginDialogActivity.this, "response="+response, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(getApplicationContext(), R.string.server_error, Toast.LENGTH_SHORT).show();
                    MyProgressDialog.hideDialog();
                }
            }, get);


        } catch (Exception uee) {
            uee.printStackTrace();
        }


    }


}
