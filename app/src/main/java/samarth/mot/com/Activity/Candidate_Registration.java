package samarth.mot.com.Activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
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
import samarth.mot.com.Adapter.CatogerySpinnerAdapter;
import samarth.mot.com.Adapter.CourseInSpinnerAdapter;
import samarth.mot.com.Adapter.DistrictSpinnerAdapter;
import samarth.mot.com.Adapter.PreDistrictSpinnerAdapter;
import samarth.mot.com.Adapter.PreStateSpinnerAdapter;
import samarth.mot.com.Adapter.QualificationSpinnerAdapter;
import samarth.mot.com.Adapter.ReligionSpinnerAdapter;
import samarth.mot.com.Adapter.StateSpinnerAdapter;
import samarth.mot.com.Adapter.TradeSpinnerAdapter;
import samarth.mot.com.Adapter.TrainingCenterAddessAdapter;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.GPSTracker;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.Common.Utility;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.Model.SpinnerModel;
import samarth.mot.com.Model.TrainingModel;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import samarth.mot.com.R;

import static java.util.Calendar.MONTH;
import static java.util.Calendar.YEAR;

public class Candidate_Registration extends AppCompatActivity implements View.OnClickListener {

    Toolbar toolbar;
    TextView toolbar_tittle, textVieImageFileName, textViewFname, textViewRemarks, textViewAadher, textViewContactNumber, textViewEmail, textViewGname,textViewGlname, textViewLname, textViewDOB;
    Spinner spinnerState,spinnerPreDistrict, spinnerPreState, spinnerCourse, spinnerPwd, spinnerTrade, spinnerQualification, spinnerMinority, spinnerCatogery, spinnerReligion, spinnerDistrict;
    ImageView imageProfile;
    ProgressBar main_progress;
    CircleImageView doc_image;
    LinearLayoutManager linearLayoutManager;
    Button buttonSave;
    RadioGroup radioGroupGender;
    RadioButton selectedRadioButton;
    LinearLayout tc_address_layout;
    Bitmap thumbnail;
    ArrayList<String> arrStateString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrStateModel;
    StateSpinnerAdapter stateSpinnerAdapter;

    private ArrayList<SpinnerModel> arrDistrictModel;
    DistrictSpinnerAdapter districtSpinnerAdapter;
    ArrayList<String> arrDistrictString = new ArrayList<String>();

    private ArrayList<SpinnerModel> arrCourseModel;
    CourseInSpinnerAdapter courseSpinnerAdapter;
    ArrayList<String> arrCourseString = new ArrayList<String>();

    ArrayList<String> arrRelegionString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrRelegionModel;
    ReligionSpinnerAdapter relegionSpinnerAdapter;

    ArrayList<String> arrCategoryString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrCategoryModel;
    CatogerySpinnerAdapter categorySpinnerAdapter;

    ArrayList<String> arrQualificationString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrQualificationModel;
    QualificationSpinnerAdapter qualificationSpinnerAdapter;

    ArrayList<String> arrTradeString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrTradeModel;
    TradeSpinnerAdapter tradeSpinnerAdapter;

    ArrayList<String> arrPreStateString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrPreStateModel;
    PreStateSpinnerAdapter preStateSpinnerAdapter;

    ArrayList<String> arrPreDistricttring = new ArrayList<String>();
    ArrayList<String> arrPreTrainingCenterstring = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrPreDistrictModel;
    private ArrayList<SpinnerModel> arrPreTrainingCentersModel;
    PreDistrictSpinnerAdapter preDistrictSpinnerAdapter;
    PreDistrictSpinnerAdapter preTrainingCenterSpinnerAdapter;

    String encodedImage="",preTrainingCenterAddress="",preTrainingCenterName="",preDistrictName = "", preDistrictID = "", preStateName = "", preStateID = "", filename = "", mCurrentPhotoPath ="",realPath1="", realPath="", stateName = "", stateID = "", distictName = "", distictID = "", courseID = "", tradeName = "", tradeID = "", qualificationName = "", qualificationID = "", pwdName = "", pwdId = "", minorityName = "", minorityID = "", catogerynName = "",
            catogeryID = "", religionName = "", religionID = "", dob_value = "", courseName = "";
    private final CharSequence[] items = {"Take Photo"};
    Uri mImageCaptureUri;
    public static  String preTrainingCenterID="";
    Session session;
    ArrayList<TrainingModel> trainingList;
    TrainingCenterAddessAdapter adapter;

    Calendar mcurrentDate, mcurrentDate_mobilization;
    int dob_mYear, dob_mMonth, dob_mDay, year, month, day;
    private static final String TAG = Candidate_Registration.class.getSimpleName();
    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    private static final int REQUEST_GALLERY = 1002;
    Uri selectedImageUri;
    GPSTracker gpsTracker;
    double latitude, longitude;
    String age_count;
    RecyclerView training_recycler;


    public static Candidate_Registration newInstance() {
        Candidate_Registration fragment = new Candidate_Registration();
        return fragment;
    }

    @SuppressLint("MissingPermission")
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();

        StrictMode.setThreadPolicy(policy);
        setContentView(R.layout.candidate_registration);
        toolbar = findViewById(R.id.toolbar_layout);
        toolbar_tittle = findViewById(R.id.toolbar_tittle);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        session = new Session(Candidate_Registration.this);

        getFields();

        textViewDOB.setOnClickListener(this);
        imageProfile.setOnClickListener(this);
        buttonSave.setOnClickListener(this);
        toolbar_tittle.setText("Candidate Registration");
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        if (Common.getLocationPermission(getApplicationContext())) {
            getLocation();
        }

        //Toast.makeText(getApplicationContext(), ""+gpsTracker.getLatitude(), Toast.LENGTH_SHORT).show();

    }

    public InputFilter ignoreFirstWhiteSpace() {
        return new InputFilter() {
            public CharSequence filter(CharSequence source, int start, int end,
                                       Spanned dest, int dstart, int dend) {

                for (int i = start; i < end; i++) {
                    if (Character.isWhitespace(source.charAt(i))) {
                        if (dstart == 0)
                            return "";
                    }
                }
                return null;
            }
        };
    }


    private void add_adapter() {
        main_progress.setVisibility(View.GONE);
        Log.e("InfrastructureList", "" + trainingList.size());
        adapter = new TrainingCenterAddessAdapter(Candidate_Registration.this, trainingList);
        //  adapter.addLoadingFooter();
        training_recycler.setAdapter(adapter);

        adapter.notifyDataSetChanged();

    }

    private void getFields() {
        spinnerState = (Spinner) findViewById(R.id.candidate_state);
        tc_address_layout = (LinearLayout) findViewById(R.id.tc_address_layout);
        main_progress = (ProgressBar) findViewById(R.id.main_progress);
        tc_address_layout.setVisibility(View.GONE);
        spinnerDistrict = (Spinner) findViewById(R.id.district);
        training_recycler = (RecyclerView) findViewById(R.id.training_recycler);
        linearLayoutManager = new LinearLayoutManager(Candidate_Registration.this, RecyclerView.VERTICAL, false);
        training_recycler.setLayoutManager(linearLayoutManager);

        training_recycler.setItemAnimator(new DefaultItemAnimator());
        trainingList = new ArrayList<>();
        add_adapter();
        spinnerReligion = (Spinner) findViewById(R.id.religion);
        spinnerCatogery = (Spinner) findViewById(R.id.catogery);
        spinnerMinority = (Spinner) findViewById(R.id.minority);
        spinnerQualification = (Spinner) findViewById(R.id.qualification);
        spinnerTrade = (Spinner) findViewById(R.id.trade);
        spinnerPwd = (Spinner) findViewById(R.id.pwd);
        spinnerCourse = (Spinner) findViewById(R.id.interest_course);
        spinnerPreState = (Spinner) findViewById(R.id.prefered_state);
        spinnerPreDistrict = (Spinner) findViewById(R.id.prefered_district);
      //  spinnerPreferred_training_center = (Spinner) findViewById(R.id.preferred_training_center);
        textVieImageFileName = (TextView) findViewById(R.id.fileNme);
        imageProfile = (ImageView) findViewById(R.id.user_image);
        doc_image = (CircleImageView) findViewById(R.id.doc_image);
        buttonSave = (Button) findViewById(R.id.registration_Save);
        textViewDOB = (TextView) findViewById(R.id.dob);
      //  tc_address = (TextView) findViewById(R.id.tc_address);
        textViewFname = (TextView) findViewById(R.id.fname);
        textViewLname = (TextView) findViewById(R.id.lname);
        textViewGname = (TextView) findViewById(R.id.gname);
        textViewGlname = (TextView) findViewById(R.id.glastname);
        textViewEmail = (TextView) findViewById(R.id.email);
        textViewContactNumber = (TextView) findViewById(R.id.contact_number);
        textViewAadher = (TextView) findViewById(R.id.addther);
        textViewRemarks = (TextView) findViewById(R.id.remarks);
        textViewFname.setFilters(new InputFilter[]{ignoreFirstWhiteSpace()});
        textViewLname.setFilters(new InputFilter[]{ignoreFirstWhiteSpace()});
        textViewGname.setFilters(new InputFilter[]{ignoreFirstWhiteSpace()});
        textViewGlname.setFilters(new InputFilter[]{ignoreFirstWhiteSpace()});
        textViewEmail.setFilters(new InputFilter[]{ignoreFirstWhiteSpace()});
        textViewRemarks.setFilters(new InputFilter[]{ignoreFirstWhiteSpace()});
        textViewGname.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
               if(s.length()>50)
                {
                    textViewGname.setFilters(new InputFilter[] { new InputFilter.LengthFilter(50) });
                }

            }
        });textViewGlname.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.length()>50)
                {
                    textViewGlname.setFilters(new InputFilter[] { new InputFilter.LengthFilter(50) });
                }

            }
        });
        textViewFname.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.length()>50)
                {
                    textViewFname.setFilters(new InputFilter[] { new InputFilter.LengthFilter(50) });
                }

            }
        });textViewLname.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.length()>50)
                {
                    textViewLname.setFilters(new InputFilter[] { new InputFilter.LengthFilter(50) });
                }

            }
        });
        textViewContactNumber.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() < 10) {
                    textViewContactNumber.setError("Please enter 10 digit mobile number.");
                }
                else if (textViewContactNumber.getText().toString().equalsIgnoreCase("0000000000")) {
                    textViewContactNumber.setError("Please enter valid mobile number");
                }
                else if(s.length()>10)
                {
                    textViewContactNumber.setFilters(new InputFilter[] { new InputFilter.LengthFilter(10) });
                }

            }
        });
        textViewAadher.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() < 12) {
                    textViewAadher.setError("Please enter 12 digit aadhar number.");
                }
                else if (textViewAadher.getText().toString().equalsIgnoreCase("000000000000")) {
                    textViewAadher.setError("Please enter valid aadhar number");
                }
                else if(s.length()>12)
                {
                    textViewAadher.setFilters(new InputFilter[] { new InputFilter.LengthFilter(12) });
                }

            }
        });
        radioGroupGender = (RadioGroup) findViewById(R.id.gender);

       initialize();


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            spinnerState.setPopupBackgroundResource(R.drawable.spinner);
        }

        if (ConnectivityReceiver.isConnected()) {
            setStateSpinner();
            setRelegion();
            setCatogery();
            setQualification();
            setTrade();
            setPreState();
        } else {
            Toast.makeText(getApplicationContext(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
        }


        spinnerMinority.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                minorityName = spinnerMinority.getSelectedItem().toString();
            } // to close the onItemSelected

            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spinnerPwd.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                pwdName = spinnerPwd.getSelectedItem().toString();
            } // to close the onItemSelected

            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }
    public void initialize()
    {
        arrStateModel = new ArrayList<SpinnerModel>();
        arrDistrictModel = new ArrayList<SpinnerModel>();
        arrRelegionModel = new ArrayList<SpinnerModel>();
        arrCategoryModel = new ArrayList<SpinnerModel>();
        arrQualificationModel = new ArrayList<SpinnerModel>();
        arrTradeModel = new ArrayList<SpinnerModel>();
        arrPreStateModel = new ArrayList<SpinnerModel>();
        arrPreDistrictModel = new ArrayList<SpinnerModel>();
        arrPreTrainingCentersModel = new ArrayList<SpinnerModel>();
        arrCourseModel = new ArrayList<SpinnerModel>();

        stateSpinnerAdapter = new StateSpinnerAdapter(Candidate_Registration.this, R.layout.sector_items, arrStateModel);
        districtSpinnerAdapter = new DistrictSpinnerAdapter(Candidate_Registration.this, R.layout.sector_items, arrDistrictModel);
        relegionSpinnerAdapter = new ReligionSpinnerAdapter(Candidate_Registration.this, R.layout.sector_items, arrRelegionModel);
        categorySpinnerAdapter = new CatogerySpinnerAdapter(Candidate_Registration.this, R.layout.sector_items, arrCategoryModel);
        qualificationSpinnerAdapter = new QualificationSpinnerAdapter(Candidate_Registration.this, R.layout.sector_items, arrQualificationModel);
        tradeSpinnerAdapter = new TradeSpinnerAdapter(Candidate_Registration.this, R.layout.sector_items, arrTradeModel);
        preStateSpinnerAdapter = new PreStateSpinnerAdapter(Candidate_Registration.this, R.layout.sector_items, arrPreStateModel);
        preDistrictSpinnerAdapter = new PreDistrictSpinnerAdapter(Candidate_Registration.this, R.layout.sector_items, arrPreDistrictModel);
        preTrainingCenterSpinnerAdapter = new PreDistrictSpinnerAdapter(Candidate_Registration.this, R.layout.sector_items, arrPreTrainingCentersModel);
        courseSpinnerAdapter = new CourseInSpinnerAdapter(Candidate_Registration.this, R.layout.sector_items, arrCourseModel);
    }
    private boolean getLocation() {
        gpsTracker = new GPSTracker(getApplicationContext());
        if (gpsTracker.canGetLocation()) {
            return true;
        } else {

            gpsTracker.showSettingsAlert();
            return false;
        }
    }

    private String getAge2(int year, int month, int day) {
        Calendar dob = Calendar.getInstance();
        Calendar today = Calendar.getInstance();
        dob.set(year, month, day);
        int age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR);
        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }
        Integer ageInt = new Integer(age);
        age_count = ageInt.toString();
        return age_count;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.dob) {// TODO Auto-generated method stub //To show current date in the datepicker
            mcurrentDate = Calendar.getInstance();
            dob_mYear = mcurrentDate.get(YEAR);
            dob_mMonth = mcurrentDate.get(MONTH);
            dob_mDay = mcurrentDate.get(Calendar.DAY_OF_MONTH);
            DatePickerDialog mDatePicker = new DatePickerDialog(Candidate_Registration.this, new DatePickerDialog.OnDateSetListener() {
                public void onDateSet(DatePicker datepicker, int selectedyear, int selectedmonth, int selectedday) {
                    mcurrentDate.set(YEAR, selectedyear);
                    mcurrentDate.set(MONTH, selectedmonth);
                    mcurrentDate.set(Calendar.DAY_OF_MONTH, selectedday);
                    String myFormat = "dd-MM-yyyy";
                    SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
                    dob_value = sdf.format(mcurrentDate.getTime());

                    year = selectedyear;
                    month = selectedmonth + 1;
                    day = selectedday;

                    getAge2(year, month, day);
                    int total_age = Integer.parseInt(age_count);
                    int setAge = total_age + 1;
                    if (setAge > 15) {
                        textViewDOB.setText(dob_value);
                    } else {
                        textViewDOB.setText("");
                        Toast.makeText(Candidate_Registration.this, "DOB should be more than 15 year.", Toast.LENGTH_SHORT).show();
                    }

                }
            }, dob_mYear, dob_mMonth, dob_mDay);
            mDatePicker.setTitle("Select date");
            mDatePicker.getDatePicker().setMaxDate(new Date().getTime());
            mDatePicker.show();
            Log.e("DATE OF BIRTH", "" + getAge(textViewDOB.getText().toString()));
        } else if (id == R.id.user_image) {
            boolean result = Utility.checkCameraPermission(getApplicationContext());
            if (result) {

                selectImage();

            }
        } else if (id == R.id.registration_Save) {
            if (textViewFname.getText().toString().equals("")) {
                Toast.makeText(Candidate_Registration.this, "Please enter first name", Toast.LENGTH_SHORT).show();
            } else if (textViewLname.getText().toString().equals("")) {
                Toast.makeText(Candidate_Registration.this, "Please enter last name", Toast.LENGTH_SHORT).show();
            } else if (textViewContactNumber.getText().toString().equals("")) {
                Toast.makeText(Candidate_Registration.this, "Please enter mobile number", Toast.LENGTH_SHORT).show();
            } else if (textViewContactNumber.getText().toString().length() < 10) {
                Toast.makeText(Candidate_Registration.this, "Please enter 10 digit mobile number", Toast.LENGTH_SHORT).show();
            } else if (textViewContactNumber.getText().toString().equalsIgnoreCase("0000000000")) {
                Toast.makeText(Candidate_Registration.this, "Please enter valid mobile number", Toast.LENGTH_SHORT).show();
            } else if (stateName.equalsIgnoreCase("Select State")) {
                Toast.makeText(Candidate_Registration.this, "Please select state", Toast.LENGTH_SHORT).show();
            } else if (distictName.equalsIgnoreCase("Select District")) {
                Toast.makeText(Candidate_Registration.this, "Please select district", Toast.LENGTH_SHORT).show();
            } else if (textViewDOB.getText().toString().equals("")) {
                Toast.makeText(Candidate_Registration.this, "Please enter date of birth", Toast.LENGTH_SHORT).show();
            } else if (radioGroupGender.getCheckedRadioButtonId() == -1) {
                Toast.makeText(getApplicationContext(), "Please select Gender", Toast.LENGTH_SHORT).show();
            } else if (preStateName.equalsIgnoreCase("Select Preferred State")) {
                Toast.makeText(Candidate_Registration.this, "Please select preferred state", Toast.LENGTH_SHORT).show();
            } else if (preDistrictName.equalsIgnoreCase("Select Preferred District")) {
                Toast.makeText(Candidate_Registration.this, "Please select preferred district", Toast.LENGTH_SHORT).show();
            } else if (preTrainingCenterID.equalsIgnoreCase("")) {
                Toast.makeText(Candidate_Registration.this, "Please select preferred training center", Toast.LENGTH_SHORT).show();
            } else {
                int selectedId = radioGroupGender.getCheckedRadioButtonId();
                selectedRadioButton = (RadioButton) findViewById(selectedId);
                //Toast.makeText(this, "" + selectedRadioButton.getText().toString(), Toast.LENGTH_SHORT).show();

                try {
                    if (!textViewEmail.getText().toString().trim().equalsIgnoreCase("")) {
                        if (Common.isValidEmaillId(textViewEmail.getText().toString().trim())) {
                            submitData();
                        } else {
                            Toast.makeText(getApplicationContext(), "Invalid Email Id.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        submitData();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }
    }

    private int getAge(String dobString) {

        Date date = null;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        try {
            date = sdf.parse(dobString);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        if (date == null) return 0;

        Calendar dob = Calendar.getInstance();
        Calendar today = Calendar.getInstance();

        dob.setTime(date);

        int year = dob.get(Calendar.YEAR);
        int month = dob.get(Calendar.MONTH);
        int day = dob.get(Calendar.DAY_OF_MONTH);

        dob.set(year, month + 1, day);

        int age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR);

        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }


        return age;
    }

    private void setStateSpinner() {
        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CANDIDATE_REGISTRATION + "" + "getState", new Response.Listener<String>() {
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
                        progressModel1.setSpinnerName("Select State");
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
                            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                                stateID = arrStateModel.get(position).getSpinnerID();
                                stateName = arrStateModel.get(position).getSpinnerName();
                                setdistrictSpinner();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });
                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Candidate_Registration.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setdistrictSpinner() {
        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CANDIDATE_REGISTRATION + "" + "getDistrict", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrDistrictString.clear();
                    arrDistrictString.add("Select District");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        arrDistrictModel.clear();
                        progressModel1.setSpinnerName("Select District");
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
                                distictName = arrDistrictModel.get(i).getSpinnerName();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });


                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        //   Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Candidate_Registration.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
                params.put("state_id", "" + stateID);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setRelegion() {
        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CANDIDATE_REGISTRATION + "" + "getReligion", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrRelegionString.clear();
                    arrRelegionString.add("Select");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        progressModel1.setSpinnerName("Select");
                        arrRelegionModel.add(progressModel1);
                        spinnerReligion.setAdapter(relegionSpinnerAdapter);
                        JSONArray jsonArray = ja.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            progressModel.setSpinnerID(jsonObject.getString("id"));
                            progressModel.setSpinnerName(jsonObject.getString("religion_name"));
                            arrRelegionModel.add(progressModel);
                            arrRelegionString.add(jsonObject.getString("religion_name"));
                        }
                        spinnerReligion.setAdapter(relegionSpinnerAdapter);
                        spinnerReligion.setPrompt("Select Religion");
                        spinnerReligion.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                religionID = arrRelegionModel.get(i).getSpinnerID();
                                religionName = arrRelegionModel.get(i).getSpinnerName();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });
                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        // Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Candidate_Registration.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void setCatogery() {
        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CANDIDATE_REGISTRATION + "" + "getCategory", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrCategoryString.clear();
                    arrCategoryString.add("Select");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        progressModel1.setSpinnerName("Select");
                        arrCategoryModel.add(progressModel1);
                        spinnerCatogery.setAdapter(categorySpinnerAdapter);
                        JSONArray jsonArray = ja.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            progressModel.setSpinnerID(jsonObject.getString("id"));
                            progressModel.setSpinnerName(jsonObject.getString("category_title"));
                            arrCategoryModel.add(progressModel);
                            arrCategoryString.add(jsonObject.getString("category_title"));
                        }
                        spinnerCatogery.setAdapter(categorySpinnerAdapter);
                        spinnerCatogery.setPrompt("Select Category");
                        spinnerCatogery.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                catogeryID = arrCategoryModel.get(i).getSpinnerID();
                                catogerynName = arrCategoryModel.get(i).getSpinnerName();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });
                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        // Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Candidate_Registration.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setQualification() {
        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CANDIDATE_REGISTRATION + "" + "getQualification", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrQualificationString.clear();
                    arrQualificationString.add("Select");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        progressModel1.setSpinnerName("Select");
                        arrQualificationModel.add(progressModel1);
                        spinnerQualification.setAdapter(qualificationSpinnerAdapter);
                        JSONArray jsonArray = ja.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            progressModel.setSpinnerID(jsonObject.getString("id"));
                            progressModel.setSpinnerName(jsonObject.getString("title"));
                            arrQualificationModel.add(progressModel);
                            arrQualificationString.add(jsonObject.getString("title"));
                        }
                        spinnerQualification.setAdapter(qualificationSpinnerAdapter);
                        spinnerQualification.setPrompt("Select Qualification");
                        spinnerQualification.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                qualificationID = arrQualificationModel.get(i).getSpinnerID();
                                qualificationName = arrQualificationModel.get(i).getSpinnerName();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });
                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        // Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Candidate_Registration.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setTrade() {
        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CANDIDATE_REGISTRATION + "" + "getSector", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrTradeString.clear();
                    arrTradeString.add("Select");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        progressModel1.setSpinnerName("Select");
                        arrTradeModel.add(progressModel1);
                        spinnerTrade.setAdapter(tradeSpinnerAdapter);
                        JSONArray jsonArray = ja.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            progressModel.setSpinnerID(jsonObject.getString("id"));
                            progressModel.setSpinnerName(jsonObject.getString("name"));
                            arrTradeModel.add(progressModel);
                            arrTradeString.add(jsonObject.getString("name"));
                        }
                        spinnerTrade.setAdapter(tradeSpinnerAdapter);
                        spinnerTrade.setPrompt("Select Sector");
                        spinnerTrade.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                tradeID = arrTradeModel.get(i).getSpinnerID();
                                tradeName = arrTradeModel.get(i).getSpinnerName();
                                setCourse();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {
                            }
                        });
                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        // Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Candidate_Registration.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setCourse() {
        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CANDIDATE_REGISTRATION + "" + "getCourse", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrCourseString.clear();
                    arrCourseString.add("Select");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        arrCourseModel.clear();
                        progressModel1.setSpinnerName("Select");
                        //progressModel1.setProgress_value("");
                        arrCourseModel.add(progressModel1);

                        spinnerCourse.setAdapter(courseSpinnerAdapter);
                        JSONArray jar = ja.getJSONArray("data");
                        for (int i = 0; i < jar.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject job = jar.getJSONObject(i);
                            progressModel.setSpinnerID(job.getString("id"));
                            progressModel.setSpinnerName(job.getString("course_name"));
                            arrCourseModel.add(progressModel);
                            arrCourseString.add(job.getString("course_name"));
                        }

                        spinnerCourse.setAdapter(courseSpinnerAdapter);
                        spinnerCourse.setPrompt("Select Course");
                        spinnerCourse.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                courseID = arrCourseModel.get(i).getSpinnerID();
                                courseName = arrCourseModel.get(i).getSpinnerName();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });


                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        //   Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Candidate_Registration.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
                params.put("sector_id", "" + tradeID);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setPreState() {
        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CANDIDATE_REGISTRATION + "" + "getState", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrPreStateString.clear();
                    arrPreStateString.add("Select Preferred State");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        progressModel1.setSpinnerName("Select Preferred State");
                        arrPreStateModel.add(progressModel1);
                        spinnerPreState.setAdapter(preStateSpinnerAdapter);
                        JSONArray jsonArray = ja.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            progressModel.setSpinnerID(jsonObject.getString("Id"));
                            progressModel.setSpinnerName(jsonObject.getString("State_Name"));
                            arrPreStateModel.add(progressModel);
                            arrPreStateString.add(jsonObject.getString("State_Name"));
                        }
                        spinnerPreState.setAdapter(preStateSpinnerAdapter);
                        spinnerPreState.setPrompt("Select Preferred State");
                        spinnerPreState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                preStateID = arrPreStateModel.get(i).getSpinnerID();
                                preStateName = arrPreStateModel.get(i).getSpinnerName();
                                setPreDistrict();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });
                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        // Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Candidate_Registration.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setPreDistrict() {
        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CANDIDATE_REGISTRATION + "" + "getDistrict", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrPreDistricttring.clear();
                    arrPreDistricttring.add("Select Preferred District");

                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        arrPreDistrictModel.clear();
                        progressModel1.setSpinnerName("Select Preferred District");
                        //progressModel1.setProgress_value("");
                        arrPreDistrictModel.add(progressModel1);

                        spinnerPreDistrict.setAdapter(preDistrictSpinnerAdapter);
                        JSONArray jar = ja.getJSONArray("data");
                        for (int i = 0; i < jar.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject job = jar.getJSONObject(i);
                            progressModel.setSpinnerID(job.getString("Id"));
                            progressModel.setSpinnerName(job.getString("District_Name"));
                            arrPreDistrictModel.add(progressModel);
                            arrPreDistricttring.add(job.getString("District_Name"));
                        }
                        Utilities.showLog("ArraySize" + String.valueOf(arrDistrictString.size()));

                        spinnerPreDistrict.setAdapter(preDistrictSpinnerAdapter);
                        spinnerPreDistrict.setPrompt("Select Preferred District");
                        spinnerPreDistrict.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                preDistrictID = arrPreDistrictModel.get(i).getSpinnerID();
                                preDistrictName = arrPreDistrictModel.get(i).getSpinnerName();
                                if(!preDistrictName.equalsIgnoreCase("Select Preferred District")) {
                                    tc_address_layout.setVisibility(View.VISIBLE);
                                    main_progress.setVisibility(View.VISIBLE);
                                    getPrefferedTrainingCenter();
                                }
                                else
                                {
                                    tc_address_layout.setVisibility(View.GONE);
                                    main_progress.setVisibility(View.GONE);
                                }

                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });


                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        //   Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Utilities.handleVolleyError(Candidate_Registration.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
                params.put("state_id", "" + preStateID);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void getPrefferedTrainingCenter() {
        main_progress.setVisibility(View.VISIBLE);
        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CANDIDATE_REGISTRATION + "" + "getTrainingCenter", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    trainingList=new ArrayList<>();

                    if (ja.getString("status").equalsIgnoreCase("success")) {

                        JSONArray jar = ja.getJSONArray("data");
                        for (int i = 0; i < jar.length(); i++) {
                            TrainingModel progressModel = new TrainingModel();
                            JSONObject job = jar.getJSONObject(i);
                            progressModel.setId(job.getString("Id"));
                            progressModel.setSr_no(""+i+1);
                            progressModel.setTraining_center_name(job.getString("tcName"));
                            progressModel.setTraining_center_address(job.getString("tcLocation"));
                            trainingList.add(progressModel);

                        }
                        Utilities.showLog("ArraySize" + String.valueOf(trainingList.size()));

                       add_adapter();

                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        main_progress.setVisibility(View.GONE);
                        //   Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                main_progress.setVisibility(View.GONE);
                Utilities.handleVolleyError(Candidate_Registration.this, error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("p_district", "" + preDistrictID);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }
    private void submitData() throws Exception {
        try {
            RequestBody requestBody=null;
            if(!realPath1.equalsIgnoreCase("")) {
                MyProgressDialog.showDialog(Candidate_Registration.this);
                File file = new File(realPath1);
                String contentType = file.toURL().openConnection().getContentType();
                RequestBody fileBody = RequestBody.create(MediaType.parse(contentType), file);
                final String filename = "file_" + System.currentTimeMillis() / 1000L;
                 requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("device_id", session.getDeviceId(Candidate_Registration.this))
                        .addFormDataPart("fname", textViewFname.getText().toString())
                        .addFormDataPart("lname", textViewLname.getText().toString())
                        .addFormDataPart("g_fname", textViewGname.getText().toString())
                        .addFormDataPart("g_lname", textViewGlname.getText().toString())
                        .addFormDataPart("mobile", textViewContactNumber.getText().toString())
                        .addFormDataPart("email", textViewEmail.getText().toString())
                        .addFormDataPart("adhaar_no", textViewAadher.getText().toString())
                        .addFormDataPart("domicile_state", stateID)
                        .addFormDataPart("domicile_district", distictID)
                        .addFormDataPart("dob", textViewDOB.getText().toString())
                        .addFormDataPart("gender", selectedRadioButton.getText().toString())
                        .addFormDataPart("religion_name", religionID)
                        .addFormDataPart("category", catogeryID)
                        .addFormDataPart("minority", minorityName)
                        .addFormDataPart("pwd", pwdName)
                        .addFormDataPart("qualification", qualificationID)
                        .addFormDataPart("p_state", preStateID)
                        .addFormDataPart("p_district", preDistrictID)
                        .addFormDataPart("p_sector", tradeID)
                        .addFormDataPart("p_course", courseID)
                        .addFormDataPart("p_trainingCenter", preTrainingCenterID)
                        .addFormDataPart("latitude", "" + gpsTracker.getLatitude())
                        .addFormDataPart("longitude", "" + gpsTracker.getLongitude())
                        .addFormDataPart("remarks", textViewRemarks.getText().toString())
                        .addFormDataPart("image", filename + ".jpg", fileBody)
                        .build();
            }
            else
            {
                requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("device_id", session.getDeviceId(Candidate_Registration.this))
                        .addFormDataPart("fname", textViewFname.getText().toString())
                        .addFormDataPart("lname", textViewLname.getText().toString())
                        .addFormDataPart("g_fname", textViewGname.getText().toString())
                        .addFormDataPart("g_lname", textViewGlname.getText().toString())
                        .addFormDataPart("mobile", textViewContactNumber.getText().toString())
                        .addFormDataPart("email", textViewEmail.getText().toString())
                        .addFormDataPart("adhaar_no", textViewAadher.getText().toString())
                        .addFormDataPart("domicile_state", stateID)
                        .addFormDataPart("domicile_district", distictID)
                        .addFormDataPart("dob", textViewDOB.getText().toString())
                        .addFormDataPart("gender", selectedRadioButton.getText().toString())
                        .addFormDataPart("religion_name", religionID)
                        .addFormDataPart("category", catogeryID)
                        .addFormDataPart("minority", minorityName)
                        .addFormDataPart("pwd", pwdName)
                        .addFormDataPart("qualification", qualificationID)
                        .addFormDataPart("p_state", preStateID)
                        .addFormDataPart("p_district", preDistrictID)
                        .addFormDataPart("p_sector", tradeID)
                        .addFormDataPart("p_course", courseID)
                        .addFormDataPart("p_trainingCenter", preTrainingCenterID)
                        .addFormDataPart("latitude", "" + gpsTracker.getLatitude())
                        .addFormDataPart("longitude", "" + gpsTracker.getLongitude())
                        .addFormDataPart("remarks", textViewRemarks.getText().toString())
                        .addFormDataPart("image", "")
                        .build();
            }
            Log.e("PARAMS",""+requestBody.toString());
            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(CommonUrl.CANDIDATE_REGISTRATION + "" + "addCandidate")
                    .post(requestBody)

                    .build();
            OkHttpClient okHttpClient = SSLTrustHelper.getTrustAllOkHttpClient();
            okHttpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, final IOException e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            e.printStackTrace();
                            MyProgressDialog.hideDialog();
                            Log.e("ErrorMessage", "" + e.getMessage());
                        }
                    });
                }

                @Override
                public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            MyProgressDialog.hideDialog();

                            try {
                                try {

                                    String resp=response.body().string();
                                    Log.e("RESPONSE LIST IMAGE", "response" + resp);
                                    JSONObject jsonObject = new JSONObject(resp);

                                    Toast.makeText(Candidate_Registration.this, "" + jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                                    if(jsonObject.getString("message").equalsIgnoreCase("Data save successfully")) {
                                        final Dialog dialog = new Dialog(Candidate_Registration.this);
                                        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                                        dialog.setCancelable(false);
                                        dialog.setContentView(R.layout.candidate_registration_dialog);
                                        TextView tv_ack = (TextView) dialog.findViewById(R.id.ack_num);
                                        TextView tv_name = (TextView) dialog.findViewById(R.id.name);
                                        TextView tv_number = (TextView) dialog.findViewById(R.id.number);
                                        Button buttonClose = (Button) dialog.findViewById(R.id.close);
                                        tv_ack.setText(jsonObject.getString("Registration_No"));
                                        tv_name.setText(jsonObject.getString("center_coordinator_name"));
                                        tv_number.setText(jsonObject.getString("center_coordinator_contact"));

                                        buttonClose.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                dialog.dismiss();
                                                Intent i = new Intent(Candidate_Registration.this, Login_Separation.class);
                                                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                                startActivity(i);
                                                finish();
                                            }
                                        });

                                        dialog.show();


                                    }

                                    MyProgressDialog.hideDialog();
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void openFileChooserDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(Candidate_Registration.this);
        builder.setTitle("Add Picture");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        initCameraPermission();
                        break;
                    case 1:
                        initGalleryIntent();
                        break;
                    default:
                }
            }
        });
        builder.show();
    }


    @TargetApi(Build.VERSION_CODES.M)
    private void initCameraPermission() {
        if (ContextCompat.checkSelfPermission(Candidate_Registration.this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                Toast.makeText(Candidate_Registration.this, "Permission to use Camera", Toast.LENGTH_SHORT).show();
            }
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } else {
            initCameraIntent();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length == 1 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                cameraIntent();
            } else {
                Toast.makeText(Candidate_Registration.this, "Permission denied by user", Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    private void initGalleryIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, REQUEST_GALLERY);
    }

    private void initCameraIntent() {
        Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cameraIntent, REQUEST_CAMERA);
    }
    private File createImageFile() throws IOException {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  // prefix
                ".jpg",         // suffix
                storageDir      // directory
        );

        // Save a file: path for use with ACTION_VIEW intents
        mCurrentPhotoPath  = "file:" + image.getAbsolutePath();
        Log.e("Capture Path",""+mCurrentPhotoPath );
        return image;
    }
    private File getOutputMediafile(int type) {
        File mediaStorageDir = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES), getResources().getString(R.string.app_name)
        );
        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                return null;
            }
        }
        String timeStamp = new SimpleDateFormat("yyyyHHdd_HHmmss").format(new Date());
        File mediaFile;
        if (type == 1) {
            mediaFile = new File(mediaStorageDir.getPath() + File.separator + "IMG_" + timeStamp + ".png");
        } else {
            return null;
        }
        return mediaFile;
    }




    //start Deeksha

    private void selectImage() {


                    cameraIntent();


    }



    private void cameraIntent() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
       /* mImageCaptureUri = Uri.fromFile(new File(android.os.Environment.getExternalStorageDirectory(), "temp.jpg"));

        intent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,
                mImageCaptureUri);*/

        try {
            intent.putExtra("return-data", true);

            startActivityForResult(intent, REQUEST_CAMERA);
        } catch (ActivityNotFoundException e) {
            e.printStackTrace();
        }


    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK) {
          if (requestCode == REQUEST_CAMERA)
                onCaptureImageResult(data);

        }
    }

    private static void refreshGallery(String mCurrentPhotoPath, Context
            context) {
        Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
        File f = new File(mCurrentPhotoPath);
        Uri contentUri = Uri.fromFile(f);
        mediaScanIntent.setData(contentUri);
        context.sendBroadcast(mediaScanIntent);
    }






    private void onCaptureImageResult(Intent data) {
        thumbnail = (Bitmap) data.getExtras().get("data");
       /* thumbnail = (Bitmap) data.getExtras().get("data");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        thumbnail.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
       // Bitmap.createScaledBitmap(thumbnail, 150, 106, true);
        final File destination = new File(Environment.getExternalStorageDirectory(),
                System.currentTimeMillis() + ".jpg");

        FileOutputStream fo;
        try {
            destination.createNewFile();
            fo = new FileOutputStream(destination);
            fo.write(bytes.toByteArray());
            fo.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        mImageCaptureUri = getImageUri(getApplicationContext(), thumbnail);*/

        // CALL THIS METHOD TO GET THE ACTUAL PATH

        mImageCaptureUri = getImageUri(getApplicationContext(), thumbnail);
        File finalFile = new File(getRealPathFromURI(mImageCaptureUri));
        realPath1 = finalFile.getAbsolutePath();
        doc_image.setImageBitmap(thumbnail);
        filename = realPath1.substring(realPath1.lastIndexOf("/") + 1);
        refreshGallery(realPath1, getApplicationContext());

          Log.e("CAMERA : ", "path : " + realPath1 + "filename : " + filename);



    }



    public byte[] getStringImage(Bitmap bmp) {
        byte[] imageBytes = null;

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 100, baos);
            imageBytes = baos.toByteArray();
            encodedImage = Base64.encodeToString(imageBytes, Base64.DEFAULT);

            // Log.e("encode image", "" + encodedImage);
        } catch (NullPointerException e)

        {
            e.printStackTrace();
        }
        /* new uploadToServer().execute();*/
        return imageBytes;
    }

    public Uri getImageUri(Context inContext, Bitmap inImage) {
       /* ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.PNG, 100, bytes);*/
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }

    public String getRealPathFromURI(Uri uri) {
        Cursor cursor = getApplicationContext().getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, null, null, null, null);
        cursor.moveToFirst();
        int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
        return cursor.getString(idx);
    }

    //method to get the file path from uri
    @SuppressLint("Range")
    public String getPath(Uri uri) {
        Cursor cursor = getApplicationContext().getContentResolver().query(uri, null, null, null, null);
        String path = "";
        if (cursor == null) {
            path = uri.getPath();
        } else {
            String document_id = cursor.getString(0);
            document_id = document_id.substring(document_id.lastIndexOf(":") + 1);
            cursor.close();

            cursor = getApplicationContext().getContentResolver().query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    null, MediaStore.Images.Media._ID + " = ? ", new String[]{document_id}, null);
            cursor.moveToFirst();
            path = cursor.getString(cursor.getColumnIndex(MediaStore.Images.Media.DATA));
            cursor.close();
        }
        return path;
    }











// End Deeksha
}


//    private void setMiority() {
//        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
//        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.STATE, new Response.Listener<String>() {
//            @Override
//            public void onResponse(String response) {
//                try {
//                    Utilities.showLog(response);
//                    JSONObject ja = new JSONObject(response);
//                    arrMinorityString.clear();
//                    arrMinorityString.add("Select");
//                    if (ja.getString("status").equalsIgnoreCase("success")) {
//                        SpinnerModel progressModel1 = new SpinnerModel();
//                        progressModel1.setSpinnerID("");
//                        progressModel1.setSpinnerName("Select");
//                        arrMinorityModel.add(progressModel1);
//                        spinnerMinority.setAdapter(minoritySpinnerAdapter);
//                        JSONArray jsonArray = ja.getJSONArray("data");
//                        for (int i = 0; i < jsonArray.length(); i++) {
//                            SpinnerModel progressModel = new SpinnerModel();
//                            JSONObject jsonObject = jsonArray.getJSONObject(i);
//                            progressModel.setSpinnerID(jsonObject.getString("Id"));
//                            progressModel.setSpinnerName(jsonObject.getString("title"));
//                            arrMinorityModel.add(progressModel);
//                            arrMinorityString.add(jsonObject.getString("title"));
//                        }
//                        spinnerMinority.setAdapter(minoritySpinnerAdapter);
//                        spinnerMinority.setPrompt("Select Religion");
//                        spinnerMinority.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//                            @Override
//                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
//                                minorityID = arrMinorityModel.get(i).getSpinnerID();
//                                minorityName = arrMinorityModel.get(i).getSpinnerName();
//                            }
//
//                            @Override
//                            public void onNothingSelected(AdapterView<?> adapterView) {
//
//                            }
//                        });
//                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
//                        // Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
//                    }
//
//
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//
//
//            }
//        }, new Response.ErrorListener() {
//            @Override
//            public void onErrorResponse(VolleyError error) {
//                Utilities.handleVolleyError(Candidate_Registration.this, error);
//                Utilities.showLog(error.toString());
//            }
//        }
//        ) {
//            @Override
//            protected Map<String, String> getParams() throws AuthFailureError {
//                HashMap<String, String> params = new HashMap();
//                params.put("user_id", "" + session.getUserID());
//                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
//                return params;
//            }
//        };
//
//        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//        queue.add(request);
//
//    }
//
//    private void setPWd() {
//        RequestQueue queue = Volley.newRequestQueue(Candidate_Registration.this, SSLTrustHelper.getTrustAllStack());
//        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.STATE, new Response.Listener<String>() {
//            @Override
//            public void onResponse(String response) {
//                try {
//                    Utilities.showLog(response);
//                    JSONObject ja = new JSONObject(response);
//                    arrPwdString.clear();
//                    arrPwdString.add("Select");
//                    if (ja.getString("status").equalsIgnoreCase("success")) {
//                        SpinnerModel progressModel1 = new SpinnerModel();
//                        progressModel1.setSpinnerID("");
//                        progressModel1.setSpinnerName("Select");
//                        arrPwdModel.add(progressModel1);
//                        spinnerPwd.setAdapter(pwdSpinnerAdapter);
//                        JSONArray jsonArray = ja.getJSONArray("data");
//                        for (int i = 0; i < jsonArray.length(); i++) {
//                            SpinnerModel progressModel = new SpinnerModel();
//                            JSONObject jsonObject = jsonArray.getJSONObject(i);
//                            progressModel.setSpinnerID(jsonObject.getString("Id"));
//                            progressModel.setSpinnerName(jsonObject.getString("title"));
//                            arrPwdModel.add(progressModel);
//                            arrPwdString.add(jsonObject.getString("title"));
//                        }
//                        spinnerPwd.setAdapter(pwdSpinnerAdapter);
//                        spinnerPwd.setPrompt("Select Religion");
//                        spinnerPwd.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//                            @Override
//                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
//                                pwdId = arrPwdModel.get(i).getSpinnerID();
//                                pwdName = arrPwdModel.get(i).getSpinnerName();
//                            }
//
//                            @Override
//                            public void onNothingSelected(AdapterView<?> adapterView) {
//
//                            }
//                        });
//                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
//                        // Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
//                    }
//
//
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//
//
//            }
//        }, new Response.ErrorListener() {
//            @Override
//            public void onErrorResponse(VolleyError error) {
//                Utilities.handleVolleyError(Candidate_Registration.this, error);
//                Utilities.showLog(error.toString());
//            }
//        }
//        ) {
//            @Override
//            protected Map<String, String> getParams() throws AuthFailureError {
//                HashMap<String, String> params = new HashMap();
//                params.put("user_id", "" + session.getUserID());
//                params.put("device_id", session.getDeviceId(Candidate_Registration.this));
//                return params;
//            }
//        };
//
//        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//        queue.add(request);
//
//    }


