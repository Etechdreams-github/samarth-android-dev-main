package com.samarth.textile_sector.Fragment;


import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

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
import com.samarth.textile_sector.Activity.MyApplication;
import com.samarth.textile_sector.Activity.YourSignActivity;
import com.samarth.textile_sector.Adapter.FinalReort_Adapter;
import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.ExpendableListViews;
import com.samarth.textile_sector.Common.GPSTracker;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.MainActivity;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.FinalReportModel;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class FinalReportsFragment extends Fragment implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {
    View view;
    JSONArray jArray, jArray2;

    public static HashMap<String, ArrayList<FinalReportModel>> map_course;
    Session session;
    EditText recommendation_acceptance, recommendation_comments, total_capicity, remarks;
    Button buttonSubmit;
    Spinner decision_making;
    CheckBox checkBox, checkBox2;
    GPSTracker gpsTracker;
    ExpendableListViews listview;
    ArrayList<FinalReportModel> walletlist;
    FinalReort_Adapter adapter;
    ArrayList<FinalReportModel> walletlist_lab;
    ArrayList<FinalReportModel> walletlist_classroom;
    String desision, check2 = "0", check = "0";
    ArrayList<String> arrCourseString = new ArrayList<String>();
    Button imageClick2, imageClick;
    Bitmap decodedByte;


    private static final int SIGN_REQUEST_CODE = 10;
    public static final String KEY_SIGN = "signature";
    public static final String KEY_SIGN2 = "signature2";
    public static final String KEY_SIGN3 = "signature3";
    private String imgBase64 = "";
    private ImageView mImageView2, mImageView;
    public static String imageOption = "";
    String mFilePath;
    int isSubmitted=0;
    RequestBody fileBody, fileBody2;
    String filename, filename2;
    String pveCheck, ipCheck, pveSign, iaSign, imagePath, ipGetSign, pveGetSign;
    RadioGroup finalRemark;
    LinearLayout finalRemarkTextLayout;
    EditText finalRemarkEditText;


    public static FinalReportsFragment newInstance() {
        FinalReportsFragment fragment = new FinalReportsFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.finalreport, container, false);
        TrainingCenterActivity.toolbar_tittle.setText("Final Report");
        session = new Session(getActivity());

        map_course = new HashMap<>();
        jArray = new JSONArray();
        jArray2 = new JSONArray();
        getField();
        buttonSubmit.setOnClickListener(this);
        imageClick.setOnClickListener(this);
        imageClick2.setOnClickListener(this);
        if (ConnectivityReceiver.isConnected()) {
            getFinalReport();
        }
        return view;
    }

    public void getField() {
        listview = (ExpendableListViews) view.findViewById(R.id.listview_data);
        remarks = (EditText) view.findViewById(R.id.remarks);
        decision_making = (Spinner) view.findViewById(R.id.decision_making);
        buttonSubmit = (Button) view.findViewById(R.id.reco_trainere_info);
        checkBox = (CheckBox) view.findViewById(R.id.checkBox);
        checkBox2 = (CheckBox) view.findViewById(R.id.checkBox2);
        mImageView = (ImageView) view.findViewById(R.id.sign1);
        mImageView2 = (ImageView) view.findViewById(R.id.sign2);
        imageClick = (Button) view.findViewById(R.id.btnSign);
        imageClick2 = (Button) view.findViewById(R.id.btnSign2);
        finalRemark=(RadioGroup)view.findViewById(R.id.finalRemark);
        finalRemarkTextLayout=(LinearLayout)view.findViewById(R.id.final_remark_text_layout);
        finalRemarkEditText=(EditText)view.findViewById(R.id.final_remark_edit);
        walletlist = new ArrayList<>();
        walletlist_lab = new ArrayList<>();
        walletlist_classroom = new ArrayList<>();
        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    check = "1";
                } else {
                    check = "0";
                }

            }
        });
        checkBox2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    check2 = "1";
                } else {
                    check2 = "0";
                }

            }
        });

        finalRemarkTextLayout.setVisibility(View.GONE);
        finalRemark.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if(checkedId==R.id.recommended)
                    finalRemarkTextLayout.setVisibility(View.GONE);
                else
                    finalRemarkTextLayout.setVisibility(View.VISIBLE);
            }
        });




    }


    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.reco_trainere_info) {
            if (isSubmitted == 0) {
                if (buttonSubmit.getText().toString().equalsIgnoreCase("Final Submit")) {
                    //saveFinalReport();
                    try {

                        if (finalRemark.getCheckedRadioButtonId() == -1) {
                            Toast.makeText(getActivity(), "Please check final Remark", Toast.LENGTH_SHORT).show();
                        } else if (finalRemark.getCheckedRadioButtonId() == R.id.not_recommended && finalRemarkEditText.getText().toString().trim().isEmpty()) {
                            Toast.makeText(getActivity(), "Please add final Remark", Toast.LENGTH_SHORT).show();
                        } else if (check.equalsIgnoreCase("0")) {
                            Toast.makeText(getActivity(), "Firstly check the conditions", Toast.LENGTH_SHORT).show();
                        } else if (check2.equalsIgnoreCase("0")) {
                            Toast.makeText(getActivity(), "Firstly check the conditions", Toast.LENGTH_SHORT).show();
                        } else if (mImageView.getDrawable() == null) {
                            Toast.makeText(getActivity(), "Please PVE Sign", Toast.LENGTH_SHORT).show();
                        } else if (mImageView2.getDrawable() == null) {
                            Toast.makeText(getActivity(), "Please IP Sign", Toast.LENGTH_SHORT).show();
                        } else {
                            try {
                                if (ConnectivityReceiver.isConnected()) {
                                    saveRuralData();
                                } else {
                                    Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Intent activity = new Intent(getActivity(), MainActivity.class);
                    activity.putExtra("Activity", "");
                    getActivity().startActivity(activity);
                    getActivity().finish();
                }
            } else {
                Intent activity = new Intent(getActivity(), MainActivity.class);
                activity.putExtra("Activity", "");
                getActivity().startActivity(activity);
                getActivity().finish();
            }
        } else if (id == R.id.btnSign) {
            if (finalRemark.getCheckedRadioButtonId() == -1) {
                Toast.makeText(getActivity(), "Please check final Remark first", Toast.LENGTH_SHORT).show();
            } else if (finalRemark.getCheckedRadioButtonId() == R.id.not_recommended && finalRemarkEditText.getText().toString().trim().isEmpty()) {
                Toast.makeText(getActivity(), "Please add final Remark first", Toast.LENGTH_SHORT).show();
            } else if (check.equalsIgnoreCase("0")) {
                Toast.makeText(getActivity(), "Firstly check the conditions", Toast.LENGTH_SHORT).show();
            } else if (isSubmitted == 0) {
                imgBase64 = "";
                Intent mIntent = new Intent(getActivity(), YourSignActivity.class);
                startActivityForResult(mIntent, 10);
                mImageView.setVisibility(View.VISIBLE);
                imageOption = "firstSign";
            }
        } else if (id == R.id.btnSign2) {
            if (mImageView.getDrawable() == null) {
                Toast.makeText(getActivity(), "Please PVE Sign", Toast.LENGTH_SHORT).show();
            } else if (check2.equalsIgnoreCase("0")) {
                Toast.makeText(getActivity(), "Firstly check the conditions", Toast.LENGTH_SHORT).show();
            } else if (isSubmitted == 0) {
                imgBase64 = "";
                Intent mIntent2 = new Intent(getActivity(), YourSignActivity.class);
                startActivityForResult(mIntent2, 10);
                mImageView2.setVisibility(View.VISIBLE);
                imageOption = "secondSign";
            }
        }
    }


   /* private void getFinalReport() {
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.GETFINALREPORTS,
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
                            if (jsonObject.getString("status").equalsIgnoreCase("success")) {
                                JSONObject jArray = jsonObject.getJSONObject("data");
                                remarks.setText("" + jArray.getString("finalremarks"));
                                if (!jArray.getString("finalremarks").equalsIgnoreCase("")) {
                                    remarks.setEnabled(false);
                                    remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                }
                                if (!jArray.getString("totalcapacity").equalsIgnoreCase("")) {
                                    total_capicity.setEnabled(false);
                                    total_capicity.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                }
                                total_capicity.setText("" + jArray.getString("totalcapacity"));
                                if (jArray.getString("check").equalsIgnoreCase("1")) {
                                    checkBox.setChecked(true);
                                    buttonSubmit.setText("Final Submit");
                                } else {
                                    checkBox.setChecked(false);
                                    buttonSubmit.setText("Final Submit");
                                }
                                if (!jArray.getString("check").equalsIgnoreCase("1")) {
                                    checkBox.setEnabled(false);
                                    checkBox.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                }


                            } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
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
                params.put("pia_id", session.getORGID());
                params.put("tc_id", session.getCenterID());


                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }*/

    @Override
    public void onResume() {
        // TODO Auto-generated method stub
        super.onResume();
        MyApplication.getInstance().setConnectivityListener(this);
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {


            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP
                        && keyCode == KeyEvent.KEYCODE_BACK) {
                    CourseFragment coursesDetailTab = new CourseFragment(3);
                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) coursesDetailTab).addToBackStack("tag").commit();
                    return true;
                }
                return false;
            }
        });
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SIGN_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            if (data.getStringExtra(KEY_SIGN2).equalsIgnoreCase("firstSign")) {
                imgBase64 = data.getStringExtra(KEY_SIGN);
                Log.i("Sign Base64", "Sign Base64 : " + imgBase64);
                mImageView.setImageBitmap(getBitMap(imgBase64));
                Long timeStamp = System.currentTimeMillis() / 1000;
                String currentTimeStamp = timeStamp.toString();
                SaveImageToSDCard(imgBase64, "" + currentTimeStamp);
                im();
            } else {
                imgBase64 = data.getStringExtra(KEY_SIGN3);
                Log.i("Sign Base64", "Sign Base64 : " + imgBase64);
                mImageView2.setImageBitmap(getBitMap(imgBase64));
                Long timeStamp = System.currentTimeMillis() / 1000;
                String currentTimeStamp = timeStamp.toString();
                SaveImageToSDCard(imgBase64, "" + currentTimeStamp);
                im2();
                checkBox.setEnabled(false);
                for (int i = 0; i < finalRemark.getChildCount(); i++) {
                    finalRemark.getChildAt(i).setEnabled(false);
                }
                finalRemarkEditText.setEnabled(false);
                imageClick.setEnabled(false);
            }
        }
    }

    /**
     * @param encodedString
     * @return bitmap (from given string)
     */
    public Bitmap getBitMap(String encodedString) {
        try {
            byte[] decodedString = Base64.decode(encodedString, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            return bitmap;
        } catch (Exception e) {
            e.getMessage();
            return null;
        }
    }

    void SaveImageToSDCard(String Image, String photo_id) {
        try {
            byte[] imageBytes = Base64.decode(Image, Base64.DEFAULT);
            InputStream is = new ByteArrayInputStream(imageBytes);
            Bitmap image = BitmapFactory.decodeStream(is);

            if (getActivity() == null) return;
            File baseDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            if (baseDir == null) return;
            File mediaStorageDir = new File(baseDir, "Samarth");
            if (!mediaStorageDir.exists()) {
                if (!mediaStorageDir.mkdirs()) {
                    return ;
                }
            }

            /*String mBaseFolderPath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/Clubs";

            if (!new File(mBaseFolderPath).exists()) {
                new File(mBaseFolderPath).mkdir();
            }*/
            //mFilePath = mBaseFolderPath + "/" + photo_id + ".png";
            //Log.e("Ajit", "" + mFilePath);

            //String timeStamp = new SimpleDateFormat("yyyyHHdd_HHmmss").format(new Date());

            mFilePath = mediaStorageDir.getPath() + File.separator + "IMG_" + photo_id + ".png";
            File file = new File(mFilePath);

           // Toast.makeText(getActivity(), "" + file, Toast.LENGTH_SHORT).show();


            FileOutputStream stream = new FileOutputStream(file);

            if (!file.exists()) {
                file.createNewFile();
            }

            image.compress(Bitmap.CompressFormat.PNG, 100, stream);

            is.close();
            image.recycle();

            stream.flush();
            stream.close();
        } catch (Exception e) {
            Log.v("SaveFile", "" + e);
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected) {

            //  getRecommandation();
            getFinalReport();
        }
    }

    public  void openSocketTimeoutDialog( ) {

        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity());
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Unable to upload, Kindly retry.");
        alertDialog.setIcon(R.mipmap.ic_launcher);


//        if(Common.responseMessage.equalsIgnoreCase("")){
//
//        }else{
//
//        }

        alertDialog.setPositiveButton("Retry", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                if (ConnectivityReceiver.isConnected()) {

                    try {
                        saveRuralData();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        });


        alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        alertDialog.show();
    }
    private void saveRuralData() throws Exception {
        if (Common.getLocationPermission(getActivity())) {
            getLocation();
        }
        
        if (fileBody == null) {
            Toast.makeText(getActivity(), "PVE Signature missing. Please sign.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (fileBody2 == null) {
            Toast.makeText(getActivity(), "IA Signature missing. Please sign.", Toast.LENGTH_SHORT).show();
            return;
        }

        MyProgressDialog.showDialog(getActivity(), "Uploading final report...");
        
        String pveCheckValue = (check != null && !check.trim().isEmpty()) ? check.trim() : "0";
        String ipCheckValue = (check2 != null && !check2.trim().isEmpty()) ? check2.trim() : "0";

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("device_id", session.getDeviceId(getActivity()))
                .addFormDataPart("pia_id", session.getORGID())
                .addFormDataPart("tc_id", session.getCenterID())
                .addFormDataPart("user_id", session.getUserID())
                .addFormDataPart("latitude", String.valueOf(gpsTracker.getLatitude()))
                .addFormDataPart("longitude", String.valueOf(gpsTracker.getLongitude()))
                .addFormDataPart("pvesignature", filename + ".png", fileBody)
                .addFormDataPart("iasignature", filename2 + ".png", fileBody2)
                .addFormDataPart("pvecheck", pveCheckValue)
                .addFormDataPart("ipcheck", ipCheckValue)
                .addFormDataPart("remarks_Pve", finalRemark.getCheckedRadioButtonId() == R.id.recommended ? "" : finalRemarkEditText.getText().toString())
                .addFormDataPart("status_byPve", finalRemark.getCheckedRadioButtonId() == R.id.recommended ? "1" : "0")
                .build();

        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(CommonUrl.ADDFINALREPORTS)
                .post(requestBody)
                .build();

        MyApplication.getOkHttpClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, final IOException e) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    MyProgressDialog.hideDialog();
                    Log.e("FINAL_REPORT", "Failure: " + e.getMessage());
                    openSocketTimeoutDialog();
                });
            }

            @Override
            public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                final String responseData = response.body() != null ? response.body().string() : "";
                if (getActivity() == null) return;

                getActivity().runOnUiThread(() -> {
                    MyProgressDialog.hideDialog();
                    Log.d("FINAL_REPORT", "Response: " + responseData);

                    if (!response.isSuccessful()) {
                        Log.e("FINAL_REPORT", "Unsuccessful response: " + response.code());
                        openSocketTimeoutDialog();
                        return;
                    }

                    try {
                        JSONObject jsonObject = new JSONObject(responseData);
                        String status = jsonObject.optString("status", "No status from server");
                        openPopupDialog(status);
                    } catch (JSONException e) {
                        e.printStackTrace();
                        openSocketTimeoutDialog();
                    }
                });
            }
        });
    }
    public void openPopupDialog(final String response) {

        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity());
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage(response);
        alertDialog.setIcon(R.mipmap.ic_launcher);


        alertDialog.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                if (ConnectivityReceiver.isConnected()) {
                    dialog.dismiss();
                    if(response.equalsIgnoreCase("Data save successfully")) {
                        Intent i = new Intent(getActivity(), MainActivity.class);
                        i.putExtra("Activity", "");
                        startActivity(i);
                        getActivity().finish();
                    }

                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        });


        alertDialog.setNegativeButton("", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {

            }
        });

        alertDialog.show();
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


    public void im() {
        if (mFilePath == null || mFilePath.isEmpty()) return;
        try {
            File file = new File(mFilePath);
            if (file.exists()) {
                fileBody = RequestBody.create(MediaType.parse("image/png"), file);
                filename = "file_" + System.currentTimeMillis() / 1000L;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void im2() {
        if (mFilePath == null || mFilePath.isEmpty()) return;
        try {
            File file = new File(mFilePath);
            if (file.exists()) {
                fileBody2 = RequestBody.create(MediaType.parse("image/png"), file);
                filename2 = "file_" + System.currentTimeMillis() / 1000L;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void getFinalReport() {
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.GETFINALREPORTS,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        MyProgressDialog.hideDialog();
                        Log.e("ThreeReports", "" + response);
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            if (jsonObject.getString("status").equalsIgnoreCase("success")) {
                                JSONObject jArray = jsonObject.getJSONObject("data");
                                isSubmitted=jsonObject.getInt("isSubmitted");
                                pveCheck = jArray.getString("pvecheck");
                                ipCheck = jArray.getString("ipcheck");
                                iaSign = jArray.getString("iasignature");
                                pveSign = jArray.getString("pvesignature");
                                imagePath = jArray.getString("signature_path");

                                pveGetSign = CommonUrl.IMAGE_URL + imagePath + pveSign;
                                ipGetSign = CommonUrl.IMAGE_URL + imagePath + iaSign;

                                Log.e("Total", "" + pveGetSign);

                                Picasso.with(getActivity()).load(pveGetSign).into(mImageView);
                                Picasso.with(getActivity()).load(ipGetSign).into(mImageView2);
                                mImageView.setVisibility(View.VISIBLE);
                                mImageView2.setVisibility(View.VISIBLE);


                                if (jArray.getString("pvecheck").equalsIgnoreCase("1")) {
                                    checkBox.setChecked(true);
                                } else {
                                    checkBox.setChecked(false);
                                }


                                if (jArray.getString("ipcheck").equalsIgnoreCase("1")) {
                                    checkBox2.setChecked(true);
                                } else {
                                    checkBox2.setChecked(false);
                                }
                                if(isSubmitted!=0)
                                {
                                    checkBox.setEnabled(false);
                                    checkBox2.setEnabled(false);
                                }
                                else
                                {
                                    checkBox.setEnabled(true);
                                    checkBox2.setEnabled(true);
                                }


                            } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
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
                params.put("pia_id", session.getORGID());
                params.put("tc_id", session.getCenterID());
                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }

}
