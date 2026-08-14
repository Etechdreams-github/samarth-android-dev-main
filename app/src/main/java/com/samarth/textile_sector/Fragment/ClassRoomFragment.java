package com.samarth.textile_sector.Fragment;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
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

import com.samarth.textile_sector.Activity.Classrom_Lab_Image_Activity;
import com.samarth.textile_sector.Activity.MyApplication;
import com.samarth.textile_sector.Adapter.Course_Detail_Adapter;
import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.GPSTracker;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.CourseSpinnerModel;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;

public class ClassRoomFragment extends Fragment implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {

    View view;

    ArrayList<CourseSpinnerModel> walletlist_classroom;
    ArrayList<Infrastructure> InfrastructureList;
    Course_Detail_Adapter adapter;

    Toolbar toolbar;
    ProgressDialog progress;
    Session session;
    JSONArray jArray;
    String IMAGE_PATH = "", Course_name, CourseCode, room_id, Course_id;
    public static ArrayList<CourseSpinnerModel> image_classroom;
    ImageView cross;
    GPSTracker gpsTracker;
    Button decision_Submit;
    int image_count = 0, isSubmitted = 0;
    public TextView white_board, room_name, no_of_seats, classroom_course, no_of_batch, NSQF_level, labs_course, State_name, Center_name, infrastructureName, class_room, DistrictName, trainer_experience, trainer_training;
    LinearLayout View_icon;
    EditText remarks_class, total_hours_verify, no_of_batch_proposed_verify, practical_hours_verify, theoratical_hours_verify, white_board_verify, nsqf_count_verify, coursecode_count_verify, classroom_count_verify, lab_count_verify;

    String remarks_count;

    public static ClassRoomFragment newInstance() {
        ClassRoomFragment fragment = new ClassRoomFragment();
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
        view = inflater.inflate(R.layout.course_listview_new_row, container, false);
        session = new Session(getActivity());
        TrainingCenterActivity.toolbar_tittle.setText("" + session.getCourseName());
        walletlist_classroom = new ArrayList<>();
        progress = new ProgressDialog(getActivity());


        getFields();
        decision_Submit.setOnClickListener(this);

        return view;
    }

    private void getFields() {
        decision_Submit = (Button) view.findViewById(R.id.decision_Submit);
        infrastructureName = (TextView) view.findViewById(R.id.course_list);
        Center_name = (TextView) view.findViewById(R.id.course_code_list);
        State_name = (TextView) view.findViewById(R.id.theoriticat_hours_training);
        room_name = (TextView) view.findViewById(R.id.room_name);
        labs_course = (TextView) view.findViewById(R.id.labs_course);
        white_board = (TextView) view.findViewById(R.id.white_board);
        classroom_course = (TextView) view.findViewById(R.id.classroom_course);
        NSQF_level = (TextView) view.findViewById(R.id.NSQF_level);
        no_of_batch = (TextView) view.findViewById(R.id.no_of_batch);
        class_room = (TextView) view.findViewById(R.id.practical_hour_list);
        DistrictName = (TextView) view.findViewById(R.id.course_total_hour_list);
        View_icon = (LinearLayout) view.findViewById(R.id.View_icon);

        lab_count_verify = (EditText) view.findViewById(R.id.lab_count_verify);
        remarks_class = (EditText) view.findViewById(R.id.remarks_class);


        theoratical_hours_verify = (EditText) view.findViewById(R.id.theoratical_hours_verify);
        practical_hours_verify = (EditText) view.findViewById(R.id.practical_hours_verify);
        no_of_batch_proposed_verify = (EditText) view.findViewById(R.id.no_of_batch_proposed_verify);
        classroom_count_verify = (EditText) view.findViewById(R.id.classroom_count_verify);
        coursecode_count_verify = (EditText) view.findViewById(R.id.coursecode_count_verify);
        nsqf_count_verify = (EditText) view.findViewById(R.id.nsqf_count_verify);
        white_board_verify = (EditText) view.findViewById(R.id.white_board_verify);
        total_hours_verify = (EditText) view.findViewById(R.id.total_hours_verify);
        View_icon.setOnClickListener(this);


        theoratical_hours_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (!practical_hours_verify.getText().toString().equalsIgnoreCase("")) {
                    int area = Integer.parseInt(theoratical_hours_verify.getText().toString()) * Integer.parseInt(editable.toString());
                    total_hours_verify.setText("" + area);

                }

            }
        });
        practical_hours_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (!theoratical_hours_verify.getText().toString().equalsIgnoreCase("")) {
                    int area = Integer.parseInt(practical_hours_verify.getText().toString()) * Integer.parseInt(editable.toString());
                    total_hours_verify.setText("" + area);

                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (ConnectivityReceiver.isConnected()) {
            addRequest();
        } else {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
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

                    CourseFragment coursesDetailTab = new CourseFragment(2);
                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();

                    return true;
                }
                return false;
            }
        });
    }

    private void addRequest() {
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = MyApplication.getInstance().getRequestQueue();
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.CLASS_ROOM_LIST,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        MyProgressDialog.hideDialog();
                        Log.e("ThreeReports", "" + response);
                        JSONObject jsonObject = null;
                        try {
                            // Updated by neeraj on 30 june from line 230 to line 230
                            // jsonObject = new JSONObject(response);
                            if (response != null) {
                                int jsonStart = response.indexOf("{");
                                if (jsonStart != -1) {
                                    String jsonPart = response.substring(jsonStart);
                                    jsonObject = new JSONObject(jsonPart);
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        try {
                            // Updated by neeraj on 30 june from line 241 to line 241
                            // if (jsonObject.getString("status").equalsIgnoreCase("Data save successfully")) {
                            if (jsonObject != null && jsonObject.optString("status").equalsIgnoreCase("Data save successfully")) {
                                JSONObject jasr = jsonObject.getJSONObject("data");

                                JSONObject json_classroom = jasr.getJSONObject("TotalClassRoom");
                                isSubmitted = jasr.getInt("isSubmitted");
                                image_count = jasr.getInt("imgCount");
                                JSONObject job = json_classroom.getJSONObject("detail");


                                CourseSpinnerModel model = new CourseSpinnerModel();

                                room_id = (job.getString("id"));
                                CourseCode = ("" + job.getString("course_code"));
                                Center_name.setText("" + CourseCode);
                                Course_id = ("" + job.getString("courseid"));
                                Course_name = (job.getString("roomname"));
                                infrastructureName.setText("" + Course_name);
                                State_name.setText("" + job.getString("width"));
                                class_room.setText("" + job.getString("length"));
                                DistrictName.setText("" + job.getString("area_min"));
                                classroom_course.setText("" + job.getString("NoofSeats"));
                                NSQF_level.setText("" + job.getString("cctv"));
                                // white_board.setText(""+job.getString("black_white_board"));


                                State_name.setEnabled(false);
                                class_room.setEnabled(false);
                                Center_name.setEnabled(false);
                                DistrictName.setEnabled(false);
                                classroom_course.setEnabled(false);
                                NSQF_level.setEnabled(false);
                                white_board.setEnabled(false);
                                Center_name.setBackgroundResource(0);
                               /* State_name.setBackgroundColor(Color.parseColor("#D3D3D3"));

                                class_room.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                DistrictName.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                classroom_course.setBackgroundColor(Color.parseColor("#D3D3D3"));*/
                                try {
                                    // Updated by neeraj on 30 june from line 282 to line 286
                                    /*
                                    JSONObject json_decision = job.getJSONObject("DecisionDetail");
                                    if (!json_decision.getString("remarks").equalsIgnoreCase("")) {
                                        remarks_class.setText("" + json_decision.getString("remarks"));

                                    }
                                    */
                                    JSONObject json_decision = job.optJSONObject("DecisionDetail");
                                    if (json_decision != null) {
                                        if (!json_decision.optString("remarks").equalsIgnoreCase("")) {
                                            remarks_class.setText("" + json_decision.optString("remarks"));
                                        }
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                                // Updated by neeraj on 30 june from line 291 to line 316
                                /*
                                if (job.getString("verifyWidth").equalsIgnoreCase("")) {

                                    theoratical_hours_verify.setText("");
                                } else {

                                    theoratical_hours_verify.setText("" + job.getString("verifyWidth"));
                                }
                                if (job.getString("verifyLength").equalsIgnoreCase("")) {
                                    practical_hours_verify.setText("");
                                } else {

                                    practical_hours_verify.setText("" + job.getString("verifyLength"));
                                }
                                if (job.getString("verifyArea").equalsIgnoreCase("")) {
                                    // total_hours_verify.setText("");
                                } else {

                                    total_hours_verify.setText("" + job.getString("verifyArea"));
                                }

                                if (job.getString("verifyno_of_cctv").equalsIgnoreCase("")) {
                                    // nsqf_count_verify.setText("");
                                } else {

                                    nsqf_count_verify.setText("" + job.getString("verifyno_of_cctv"));
                                }

                                if (job.getString("verifyblack_white_board").equalsIgnoreCase("")) {
                                    // white_board_verify.setText("");
                                } else {

                                    white_board_verify.setText("" + job.getString("verifyblack_white_board"));
                                }
                                */
                                theoratical_hours_verify.setText(job.optString("verifyWidth", ""));
                                practical_hours_verify.setText(job.optString("verifyLength", ""));
                                total_hours_verify.setText(job.optString("verifyArea", ""));
                                nsqf_count_verify.setText(job.optString("verifyno_of_cctv", ""));
                                white_board_verify.setText(job.optString("verifyblack_white_board", ""));

                                try {
                                    // Updated by neeraj on 30 june from line 318 to line 323
                                    /*
                                    if (job.getString("verifyNo_of_seats").equalsIgnoreCase("")) {
                                        // classroom_count_verify.setText("");
                                    } else {

                                        classroom_count_verify.setText("" + job.getString("verifyNo_of_seats"));
                                    }
                                    */
                                    classroom_count_verify.setText(job.optString("verifyNo_of_seats", ""));
                                } catch (Exception e) {
                                    model.setVerifyClass_Room("N/A");
                                    model.setVerifyLabs("N/A");
                                }

                                // Updated by neeraj on 30 june from line 326 to line 331
                                /*
                                if (job.getString("verifyCourseCode").equalsIgnoreCase("")) {
                                    // coursecode_count_verify.setText("");
                                } else {

                                    coursecode_count_verify.setText("" + job.getString("verifyCourseCode"));
                                }
                                */
                                coursecode_count_verify.setText(job.optString("verifyCourseCode", ""));


                                if (isSubmitted != 0) {
                                    remarks_class.setEnabled(false);
                                    remarks_class.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                    coursecode_count_verify.setEnabled(false);
                                    coursecode_count_verify.setBackgroundColor(0);
                                    classroom_count_verify.setEnabled(false);
                                    classroom_count_verify.setBackgroundColor(0);
                                    white_board_verify.setEnabled(false);
                                    white_board_verify.setBackgroundColor(0);
                                    nsqf_count_verify.setEnabled(false);
                                    nsqf_count_verify.setBackgroundColor(0);
                                    total_hours_verify.setEnabled(false);
                                    total_hours_verify.setBackgroundColor(0);
                                    practical_hours_verify.setEnabled(false);
                                    practical_hours_verify.setBackgroundColor(0);
                                    theoratical_hours_verify.setEnabled(false);
                                    theoratical_hours_verify.setBackgroundColor(0);
                                } else {
                                    remarks_class.setEnabled(true);
                                    coursecode_count_verify.setEnabled(true);
                                    coursecode_count_verify.setBackgroundResource(R.drawable.selector_background);
                                    classroom_count_verify.setEnabled(true);
                                    classroom_count_verify.setBackgroundResource(R.drawable.selector_background);
                                    white_board_verify.setEnabled(true);
                                    white_board_verify.setBackgroundResource(R.drawable.selector_background);
                                    nsqf_count_verify.setEnabled(true);
                                    nsqf_count_verify.setBackgroundResource(R.drawable.selector_background);
                                    total_hours_verify.setEnabled(true);
                                    total_hours_verify.setBackgroundResource(R.drawable.selector_background);
                                    practical_hours_verify.setEnabled(true);
                                    practical_hours_verify.setBackgroundResource(R.drawable.selector_background);
                                    theoratical_hours_verify.setEnabled(true);
                                    theoratical_hours_verify.setBackgroundResource(R.drawable.selector_background);
                                }

                                JSONArray json_array = job.getJSONArray("image");
                                image_classroom = new ArrayList<>();
                                for (int k = 0; k < json_array.length(); k++) {
                                    JSONObject jsonObject1 = json_array.getJSONObject(k);
                                    CourseSpinnerModel model_image = new CourseSpinnerModel();
                                    String Image_Path = CommonUrl.IMAGE_URL + jsonObject1.getString("image_url") + jsonObject1.getString("image");
                                    Log.e("ROOM IMAGE", "" + Image_Path);
                                    IMAGE_PATH = jsonObject1.getString("image_url");
                                    model.setImage_path(IMAGE_PATH);
                                    model_image.setImageType("Classroom");
                                    model_image.setImage_path(jsonObject1.getString("image_url"));
                                    model_image.setImage(jsonObject1.getString("image"));
                                    image_classroom.add(model_image);
                                    model.setImage(Image_Path);
                                }


                            } else if (jsonObject != null && jsonObject.optString("status").equalsIgnoreCase("Fail")) {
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
                        MyProgressDialog.hideDialog();
                        Utilities.handleVolleyError(getActivity(), error);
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
                params.put("course_id", session.getCourseId());
                params.put("ref_id", session.getRoomId());
                Log.e("PARAMS Class", "" + params.toString());

                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }


    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.View_icon) {
            //                Classrom_Lab_Image_Fragment classrom_lab_image_fragment = new Classrom_Lab_Image_Fragment();
//                Bundle bundle = new Bundle();
//                bundle.putString("Course_type", session.getCourseType());
//                bundle.putString("Course_name", Course_name);
//                bundle.putInt("isSubmitted", isSubmitted);
//
//                session.setCourseId("" + session.getCourseId());
//                session.setRoomId("" + session.getRoomId());
//
//
//                classrom_lab_image_fragment.setArguments(bundle);
//                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
//
//                transactions.replace(R.id.flContent, (Fragment) classrom_lab_image_fragment).addToBackStack("tag").commit();


            Intent intent = new Intent(getActivity(), Classrom_Lab_Image_Activity.class);
            intent.putExtra("Course_type", session.getCourseType());
            intent.putExtra("Course_name", Course_name);
            intent.putExtra("isSubmitted", isSubmitted);

            session.setCourseId("" + session.getCourseId());
            session.setRoomId("" + session.getRoomId());


            startActivity(intent);
        } else if (id == R.id.decision_Submit) {
            jArray = new JSONArray();


            JSONObject jGroup = new JSONObject();// /sub Object
            try {

                jGroup.put("CourseID", Course_id);
                jGroup.put("CourseCode", coursecode_count_verify.getText().toString());
                jGroup.put("CourseName", Course_name);
                           /* jGroup.put("Length", practical_hours_verify.getText().toString());
                            jGroup.put("Width", theoratical_hours_verify.getText().toString());*/
                jGroup.put("Area", total_hours_verify.getText().toString());
                if (session.getCourseType().equalsIgnoreCase("Labs")) {
                    jGroup.put("No_of_machines", classroom_count_verify.getText().toString());
                } else {
                    jGroup.put("No_of_seats", classroom_count_verify.getText().toString());
                }
                           /* jGroup.put("Trai_Per_day","");
                            jGroup.put("No_of_batch", "");*/
                jGroup.put("no_of_cctv", nsqf_count_verify.getText().toString());
                jGroup.put("black_white_board", white_board_verify.getText().toString());

                jArray.put(jGroup);
                try {
                    if (coursecode_count_verify.getText().toString().equalsIgnoreCase("")) {
                        Toast.makeText(getActivity(), "Please Enter Course Code", Toast.LENGTH_SHORT).show();
                    } else if (total_hours_verify.getText().toString().equalsIgnoreCase("")) {
                        Toast.makeText(getActivity(), "Please Enter Area(in Sq ft.)", Toast.LENGTH_SHORT).show();
                    } else if (classroom_count_verify.getText().toString().equalsIgnoreCase("")) {
                        Toast.makeText(getActivity(), "Please Enter No. of Seats", Toast.LENGTH_SHORT).show();
                    } else if (nsqf_count_verify.getText().toString().equalsIgnoreCase("")) {
                        Toast.makeText(getActivity(), "Please Enter No. of CCTV", Toast.LENGTH_SHORT).show();
                    } else if (white_board_verify.getText().toString().equalsIgnoreCase("")) {
                        Toast.makeText(getActivity(), "Please Enter White board /Black board", Toast.LENGTH_SHORT).show();
                    } else if (image_count == 0) {
                        Toast.makeText(getActivity(), "Please add verify classroom image", Toast.LENGTH_SHORT).show();
                    } else if (remarks_class.getText().toString().equalsIgnoreCase("")) {
                        Toast.makeText(getActivity(), "Please fill Decision & Remarks in Class room", Toast.LENGTH_SHORT).show();
                    } else {
                        setVerificationData("Class Room");
                        Common.saveRemarks(getActivity(), room_id, "Course Details", session.getCourseType(), "", remarks_class.getText().toString(), session.getCourseType());

                    }
                } catch (Exception e) {
                    Toast.makeText(getActivity(), "Please first check images in this classroom", Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


    }

    private boolean getLocation() {
        gpsTracker = new GPSTracker(getActivity());
        if (gpsTracker.canGetLocation()) {
            return true;
        } else {

            gpsTracker.showSettingsAlert();
            return false;
        }
    }

    private void setVerificationData(String courseNmae) throws Exception {
        if (Common.getLocationPermission(getActivity())) {
            getLocation();
        }
        MyProgressDialog.showDialog(getActivity());

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("user_id", session.getUserID())
                .addFormDataPart("device_id", session.getDeviceId(getActivity()))
                .addFormDataPart("centerid", "" + session.getCenterID())
                .addFormDataPart("ref_id", "" + room_id)
                .addFormDataPart("org_id", "" + session.getORGID())
                .addFormDataPart("Modulename", courseNmae)
                .addFormDataPart("Latitude", "" + gpsTracker.getLatitude())
                .addFormDataPart("Longtitude", "" + gpsTracker.getLongitude())
                .addFormDataPart("image", "")
                .addFormDataPart("image_path", "")
                .addFormDataPart("image_type", "")
                .addFormDataPart("course_verify", jArray.toString())
                .build();

        Log.e("ref_id", "" + room_id);
        Log.e("user_id", "" + session.getUserID());
        Log.e("centerid", "" + session.getCenterID());
        Log.e("org_id", "" + session.getORGID());
        Log.e("course_verify", "" + jArray.toString());


        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(CommonUrl.VERIFICATION)
                .post(requestBody)
                .build();

        OkHttpClient okHttpClient = MyApplication.getOkHttpClient();
        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, final IOException e) {

                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        MyProgressDialog.hideDialog();
                    }
                });
            }

            @Override
            public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                final String resp=response.body().string();
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            try {
                                JSONObject jsonObject = new JSONObject(resp);
                                Log.e("RESPONSE CLASSROOM", "" + jsonObject.toString());
                                //Toast.makeText(getActivity(), "" + jsonObject, Toast.LENGTH_SHORT).show();
                                MyProgressDialog.hideDialog();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }


                        } catch (Exception e) {
                            e.printStackTrace();
                        }


                    }
                });
            }
        });
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected) {
            addRequest();
        }

    }
}
