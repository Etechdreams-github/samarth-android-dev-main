package samarth.mot.com.Activity;


import android.Manifest;
import android.annotation.TargetApi;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ContentUris;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.os.StrictMode;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Base64OutputStream;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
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
import samarth.mot.com.Adapter.GrivanceAdapter;
import samarth.mot.com.Adapter.SearchGrivanceListViewAdapter;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.GPSTracker;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.Common.Utility;
import samarth.mot.com.Model.CompressImage;
import samarth.mot.com.Model.DropdownData;
import samarth.mot.com.Model.GrievanceStatusModel;
import samarth.mot.com.Model.SpinnerModel;
import samarth.mot.com.R;
import samarth.mot.com.helper.RealPathUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;

public class Public_Grievance extends AppCompatActivity implements View.OnClickListener {
    private static final String SEARCH_STATUS_UNAVAILABLE_MESSAGE = "Grievance status lookup is unavailable right now. Please contact Samarth helpline at 1800-258-7150.";

    Toolbar toolbar;
    TextView toolbar_tittle, textViewName, textViewEmail, textViewSubject, textViewPhone, textVieImageFileName, textViewGrivance;
    Button buttonGrivance, buttonSearch;
    GPSTracker gpsTracker;
    private static final int REQUEST_WRITE_PERMISSION = 786;
    private int PICK_PDF_REQUEST = 1;
    ImageView imageClick;
    private static final String TAG = Candidate_Registration.class.getSimpleName();
    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    private static final int REQUEST_DOCUMENT_PERMISSION = 2;
    private static final int REQUEST_GALLERY = 1002;
    Uri selectedImageUri;
//    private final CharSequence[] items = {"Take Photo", "Select Photo"};
    private final CharSequence[] items = {"Take Photo"};

    String lastVal="",encodedFile="",file_size="",realPath1 = "", realPath = "", filename = "";

    ArrayList<String> arrGrivanceString = new ArrayList<String>();
    private ArrayList<SpinnerModel> arrGrivanceModel;
    GrivanceAdapter grivanceSpinnerAdapter;
    Spinner spinnerGrivance;
    Bitmap pdf;
    Session session;
    LinearLayout no_data_found;
    String grivanceName = "", grivanceID = "";
    LinearLayout linearLayoutSearchField, linearLayoutFillForm;
    ImageView imageSearch, buttonRegister;
    private static final String JSON_URL = CommonUrl.GET_GRIVANCE_LIST;

    RecyclerView listView;
    ArrayList<GrievanceStatusModel> heroList;
    EditText grievance_no;
    LinearLayoutManager linearLayoutManager;
    SearchGrivanceListViewAdapter adapter;
    ProgressBar progressBar;
    TextView no_data_found_text;
    Button search_grivance;

    Spinner genderSpinner;
    Spinner countrySpinner;
    Spinner stateSpinner;
    Spinner grievanceSpinner;
    Spinner schemeSpinner;
    Spinner ipSpinner;
    Spinner tcSpinner;
    Spinner courseSpinner;

    String[] genders = new String[]{"Male", "Female", "Other"};
    String[] countries = new String[]{"India"};
    DropdownData[] states;
    String[] grievanceCategories = new String[]{"Training quality", "Placement", "Assessment", "Certification"};
    DropdownData[] schemes = new DropdownData[]{new DropdownData(0, "Select"), new DropdownData(1, "Entry"), new DropdownData(2, "UP Skilling")};
    List<DropdownData> ips = new ArrayList<DropdownData>();
    List<DropdownData> tcs = new ArrayList<DropdownData>();
    List<DropdownData> courses = new ArrayList<DropdownData>();

    ArrayAdapter<DropdownData> ipAdapter;
    ArrayAdapter<DropdownData> tcAdapter;
    ArrayAdapter<DropdownData> courseAdapter;

    private TextView textViewAddress;
    private TextView textViewTrainingCenterId;
    private TextView textViewBatchId;
    private TextView textViewEnrollmentId;
    private TextView textViewGrievanceDetails;

    public static Public_Grievance newInstance() {
        Public_Grievance fragment = new Public_Grievance();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.public_grivance);
        toolbar = (Toolbar) findViewById(R.id.toolbar_layout);
        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);
        grievance_no = (EditText) findViewById(R.id.grievance_no);
        search_grivance = (Button) findViewById(R.id.search_grivance);
        // grievance_no.addTextChangedListener(new PhoneNumberTextWatcher(grievance_no));
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar_tittle.setText("Public Grievance");
        heroList = new ArrayList<>();
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        getFields();
        progressBar = (ProgressBar) findViewById(R.id.main_progress);
        no_data_found = (LinearLayout) findViewById(R.id.no_data_found);
        no_data_found_text = (TextView) findViewById(R.id.no_data_found_text);
        buttonGrivance.setOnClickListener(this);
        imageClick.setOnClickListener(this);
        imageSearch.setOnClickListener(this);
        buttonRegister.setOnClickListener(this);
        search_grivance.setOnClickListener(this);


        session = new Session(getApplicationContext());
        getLocation();
        setGrivanceCat();

        listView = (RecyclerView) findViewById(R.id.main_recycler);

        linearLayoutManager = new LinearLayoutManager(Public_Grievance.this, RecyclerView.VERTICAL, false);
        listView.setLayoutManager(linearLayoutManager);

        listView.setItemAnimator(new DefaultItemAnimator());
        heroList = new ArrayList<>();
        add_adapter();


        //oadHeroList();

        textViewAddress = findViewById(R.id.address_et);
        textViewTrainingCenterId = findViewById(R.id.training_center_id_et);
        textViewBatchId = findViewById(R.id.batch_id_et);
        textViewEnrollmentId = findViewById(R.id.enrollment_id_et);
        textViewGrievanceDetails = findViewById(R.id.grievance_details_et);

        genderSpinner = findViewById(R.id.gender_spinner);
        countrySpinner = findViewById(R.id.country_spinner);
        stateSpinner = findViewById(R.id.state_spinner);
        grievanceSpinner = findViewById(R.id.grievance_spinner);
        schemeSpinner = findViewById(R.id.scheme_spinner);
        ipSpinner = findViewById(R.id.ip_spinner);
        tcSpinner = findViewById(R.id.tc_spinner);
        courseSpinner = findViewById(R.id.course_spinner);

        initGenderSpinner();
        initCountrySpinner();
        getStates();
        initGrievanceSpinner();
        initSchemeSpinner();
        initIpSpinner();
        initTcSpinner();
        initCourseSpinner();

    }

    private void initGenderSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, genders);
        genderSpinner.setAdapter(adapter);
    }

    private void initCountrySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, countries);
        countrySpinner.setAdapter(adapter);
    }

    private void initStateSpinner() {
        ArrayAdapter<DropdownData> adapter = new ArrayAdapter<DropdownData>(this, android.R.layout.simple_spinner_dropdown_item, states);
        stateSpinner.setAdapter(adapter);
    }

    private void initGrievanceSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, grievanceCategories);
        grievanceSpinner.setAdapter(adapter);
    }

    private void initSchemeSpinner() {
        ArrayAdapter<DropdownData> adapter = new ArrayAdapter<DropdownData>(this, android.R.layout.simple_spinner_dropdown_item, schemes);
        schemeSpinner.setAdapter(adapter);
        schemeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position == 0) {
                    ips.clear();
                    ips.add(new DropdownData(0, "Select"));

                    tcs.clear();
                    tcs.add(new DropdownData(0, "Select"));

                    courses.clear();
                    courses.add(new DropdownData(0, "Select"));

                    ipAdapter.notifyDataSetChanged();
                    tcAdapter.notifyDataSetChanged();
                    courseAdapter.notifyDataSetChanged();

                } else {
                    DropdownData scheme = schemes[position];
                    getIps(scheme.getId());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void initIpSpinner() {
        ips.add(new DropdownData(0, "Select"));
        ipAdapter = new ArrayAdapter<DropdownData>(this, android.R.layout.simple_spinner_dropdown_item, ips);
        ipSpinner.setAdapter(ipAdapter);
        ipSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position == 0) {
                    tcs.clear();
                    tcs.add(new DropdownData(0, "Select"));

                    courses.clear();
                    courses.add(new DropdownData(0, "Select"));

                    tcAdapter.notifyDataSetChanged();
                    courseAdapter.notifyDataSetChanged();
                } else {
                    DropdownData ip = ips.get(position);
                    getTcs(ip.getId());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void initTcSpinner() {
        tcs.add(new DropdownData(0, "Select"));
        tcAdapter = new ArrayAdapter<DropdownData>(this, android.R.layout.simple_spinner_dropdown_item, tcs);
        tcSpinner.setAdapter(tcAdapter);
        tcSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position == 0) {
                    courses.clear();
                    courses.add(new DropdownData(0, "Select"));

                    courseAdapter.notifyDataSetChanged();
                } else {
                    DropdownData tc = tcs.get(position);
                    getCourses(tc.getId());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void initCourseSpinner() {
        courses.add(new DropdownData(0, "Select"));
        courseAdapter = new ArrayAdapter<DropdownData>(this, android.R.layout.simple_spinner_dropdown_item, courses);
        courseSpinner.setAdapter(courseAdapter);
        courseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position == 0) {

                } else {

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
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

    private void add_adapter() {
        Log.e("InfrastructureList", "" + heroList.size());
        adapter = new SearchGrivanceListViewAdapter(Public_Grievance.this, heroList);
        //  adapter.addLoadingFooter();
        listView.setAdapter(adapter);

        adapter.notifyDataSetChanged();

    }

    private void getFields() {
        textViewName = (TextView) findViewById(R.id.name);
        spinnerGrivance = (Spinner) findViewById(R.id.candidate_grivance_cat);
        textViewEmail = (TextView) findViewById(R.id.email);
        textViewPhone = (TextView) findViewById(R.id.phon_number);
        textViewSubject = (TextView) findViewById(R.id.subject);
        linearLayoutFillForm = (LinearLayout) findViewById(R.id.fill_form);
        linearLayoutSearchField = (LinearLayout) findViewById(R.id.search_field);
        textViewGrivance = (TextView) findViewById(R.id.public_remarks);
        textVieImageFileName = (TextView) findViewById(R.id.fileNme);
        buttonGrivance = (Button) findViewById(R.id.grivance_Save);
        buttonRegister = (ImageView) findViewById(R.id.register);
        imageSearch = (ImageView) findViewById(R.id.search);
        imageClick = (ImageView) findViewById(R.id.user_image);
        //textViewName.setFilters(new InputFilter[]{ignoreFirstWhiteSpace()});
        textViewEmail.setFilters(new InputFilter[]{ignoreFirstWhiteSpace()});
        textViewSubject.setFilters(new InputFilter[]{ignoreFirstWhiteSpace()});
        textViewGrivance.setFilters(new InputFilter[]{ignoreFirstWhiteSpace()});
        textViewName.addTextChangedListener(new TextWatcher() {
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
                    textViewName.setFilters(new InputFilter[] { new InputFilter.LengthFilter(50) });
                }

            }
        });
        textViewSubject.addTextChangedListener(new TextWatcher() {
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
                    textViewSubject.setFilters(new InputFilter[] { new InputFilter.LengthFilter(50) });
                }

            }
        });
        textViewPhone.addTextChangedListener(new TextWatcher(){
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() < 10) {
                    textViewPhone.setError("Please enter 10 digit mobile number.");
                }
                else if (textViewPhone.getText().toString().equalsIgnoreCase("0000000000")) {
                    textViewPhone.setError("Please enter valid mobile number");
                }
                else if(s.length()>10)
                {
                    textViewPhone.setFilters(new InputFilter[] { new InputFilter.LengthFilter(10) });
                }
            }
        });
        arrGrivanceModel = new ArrayList<SpinnerModel>();
        grivanceSpinnerAdapter = new GrivanceAdapter(Public_Grievance.this, R.layout.sector_items, arrGrivanceModel);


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
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.grivance_Save) {
            if (textViewName.getText().toString().equals("")) {
                Toast.makeText(Public_Grievance.this, "Please enter name", Toast.LENGTH_SHORT).show();
            } else if (states == null || states.length == 0) {
                Toast.makeText(Public_Grievance.this, "Please select a state", Toast.LENGTH_SHORT).show();
            } else if (textViewEmail.getText().toString().equals("")) {
                Toast.makeText(Public_Grievance.this, "Please enter email", Toast.LENGTH_SHORT).show();
            } else if (!Common.isValidEmaillId(textViewEmail.getText().toString().trim())) {
                Toast.makeText(getApplicationContext(), "Please enter a valid email", Toast.LENGTH_SHORT).show();
            } else if (textViewPhone.getText().toString().length() < 10) {
                Toast.makeText(Public_Grievance.this, "Please enter 10 digit mobile number", Toast.LENGTH_SHORT).show();
            } else if (textViewPhone.getText().toString().equals("0000000000")) {
                Toast.makeText(Public_Grievance.this, "Please enter valid mobile number", Toast.LENGTH_SHORT).show();
            } else {
                submitGrievance();
            }
        } else if (id == R.id.user_image) {
            if (Utility.checkCameraPermission(getApplicationContext())) {
                openFileChooserDialog();
            }
        } else if (id == R.id.register) {
            linearLayoutFillForm.setVisibility(View.VISIBLE);
            linearLayoutSearchField.setVisibility(View.GONE);
            imageSearch.setVisibility(View.VISIBLE);
            buttonRegister.setVisibility(View.GONE);
            toolbar_tittle.setText("Grievance Registration");
        } else if (id == R.id.search_grivance) {
            if (grievance_no.getText().toString().equals("")) {
                Toast.makeText(Public_Grievance.this, "Please enter acknowledgement number", Toast.LENGTH_SHORT).show();
            } else {
                heroList.clear();
                adapter.notifyDataSetChanged();
                searchGrievanceList();
            }
        } else if (id == R.id.search) {
            linearLayoutFillForm.setVisibility(View.GONE);
            linearLayoutSearchField.setVisibility(View.VISIBLE);
            imageSearch.setVisibility(View.GONE);
            buttonRegister.setVisibility(View.VISIBLE);
            toolbar_tittle.setText("Public Grievance");
        }
    }

    private void submitData() throws Exception {
        try {
            RequestBody requestBody = null;
            RequestBody fileBody = null;
            MyProgressDialog.showDialog(Public_Grievance.this);
            if(realPath!=null){
            File file = new File(realPath);
            String contentType = file.toURL().openConnection().getContentType();
             fileBody = RequestBody.create(MediaType.parse(contentType), file);
                }
            final String filename = "file_" + System.currentTimeMillis() / 1000L;
try {
    if (realPath.equalsIgnoreCase("") | realPath == null) {
        requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("name", textViewName.getText().toString())
                .addFormDataPart("category", grivanceName)
                .addFormDataPart("phone", textViewPhone.getText().toString())
                .addFormDataPart("email", textViewEmail.getText().toString())
                .addFormDataPart("grievance", textViewGrivance.getText().toString())
                .addFormDataPart("subject", textViewSubject.getText().toString())

                .addFormDataPart("image", "")

                .build();
    } else {
        requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("name", textViewName.getText().toString())
                .addFormDataPart("category", grivanceName)
                .addFormDataPart("phone", textViewPhone.getText().toString())
                .addFormDataPart("email", textViewEmail.getText().toString())
                .addFormDataPart("grievance", textViewGrivance.getText().toString())
                .addFormDataPart("subject", textViewSubject.getText().toString())

                .addFormDataPart("image", filename + ".jpg", fileBody)

                .build();
    }
}
catch (NullPointerException e)
{
    requestBody = new MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("name", textViewName.getText().toString())
            .addFormDataPart("category", grivanceName)
            .addFormDataPart("phone", textViewPhone.getText().toString())
            .addFormDataPart("email", textViewEmail.getText().toString())
            .addFormDataPart("grievance", textViewGrivance.getText().toString())
            .addFormDataPart("subject", textViewSubject.getText().toString())

            .addFormDataPart("image", "")

            .build();
}
                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(CommonUrl.GRIVANCE)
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
                            Log.e("RESPONSE LIST IMAGE", "" + response.toString());
                            try {
                                try {
                                    JSONObject jsonObject = new JSONObject(response.body().string());
                                    Toast.makeText(Public_Grievance.this, "" + jsonObject.getString("message"), Toast.LENGTH_SHORT).show();


                                    final Dialog dialog = new Dialog(Public_Grievance.this);
                                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                                    dialog.setCancelable(false);
                                    dialog.setContentView(R.layout.project_detail_dialog);
                                    TextView tvProjectTitle = (TextView) dialog.findViewById(R.id.tv_project_title);
                                    TextView tv_sanction_amount_h = (TextView) dialog.findViewById(R.id.tv_sanction_amount_h);
                                    Button buttonClose = (Button) dialog.findViewById(R.id.close);
                                    tv_sanction_amount_h.setText(jsonObject.getString("Acknowledgement No."));

                                    buttonClose.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            dialog.dismiss();
                                            linearLayoutFillForm.setVisibility(View.GONE);
                                            linearLayoutSearchField.setVisibility(View.VISIBLE);
                                            imageSearch.setVisibility(View.GONE);
                                            buttonRegister.setVisibility(View.VISIBLE);
                                            toolbar_tittle.setText("Public Grievance");

                                        }
                                    });

                                    dialog.show();

                                    textViewName.setText("");
                                    textViewEmail.setText("");
                                    textViewPhone.setText("");
                                    textViewGrivance.setText("");
                                    textViewSubject.setText("");
                                    spinnerGrivance.setSelection(0);
                                    textVieImageFileName.setText("");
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
    private void getDocument() {
        try {
            Intent intent = new Intent();
            intent.setType("application/pdf");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent,"Select Pdf"),PICK_PDF_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this,"You can't select",Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(int requestCode,int result,Intent data) {
        // TODO Auto-generated method stub
        super.onActivityResult(requestCode,result,data);
        if (result == RESULT_OK) {
            if (requestCode == REQUEST_CAMERA) {
                try {
                    realPath1 = selectedImageUri.getPath();
                    realPath = CompressImage.compressImage(realPath1);
                    File file = new File(realPath);
                    try {
                        String contentType = file.toURL().openConnection().getContentType();
                        RequestBody fileBody = RequestBody.create(MediaType.parse(contentType), file);
                        filename = "file_" + System.currentTimeMillis() / 1000L;
                        textVieImageFileName.setText("" + filename);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                } catch (Exception e) {
                    realPath1 = selectedImageUri.getPath();
                    e.printStackTrace();
                }

            } else if (requestCode == REQUEST_GALLERY) {
                selectedImageUri = data.getData();
                if (Build.VERSION.SDK_INT < 11) {
                    realPath = RealPathUtil.getRealPathFromURI_BelowAPI11(Public_Grievance.this, data.getData());
                } else if (Build.VERSION.SDK_INT < 19) {
                    realPath = RealPathUtil.getRealPathFromURI_API11to18(Public_Grievance.this, data.getData());
                } else {
                    realPath = RealPathUtil.getRealPathFromURI_API19(Public_Grievance.this, data.getData());
                }
                File file = new File(realPath);
                try {
                    String contentType = file.toURL().openConnection().getContentType();
                    RequestBody fileBody = RequestBody.create(MediaType.parse(contentType), file);
                    filename = "file_" + System.currentTimeMillis() / 1000L;
                    textVieImageFileName.setText("" + filename);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }else {
                Uri fileuri = data.getData();
                realPath = getFileNameByUri(this, fileuri);

                getFileName(data.getData());

                try {
                    pdf = getBitmapFromUri(fileuri);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private Bitmap getBitmapFromUri(Uri uri) throws IOException {
        ParcelFileDescriptor parcelFileDescriptor =
                getContentResolver().openFileDescriptor(uri,"r");
        FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
        Bitmap image = BitmapFactory.decodeFileDescriptor(fileDescriptor);
        parcelFileDescriptor.close();
        return image;
    }

    private String getFileNameByUri(Context context, Uri uri) {
        String filepath = "";//default fileName
        File file;
        if (uri.getScheme().toString().compareTo("content") == 0) {
            Cursor cursor = context.getContentResolver().query(uri,new String[]{MediaStore.Images.ImageColumns.DATA,MediaStore.Images.Media.ORIENTATION},null,null,null);
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String mImagePath = cursor.getString(column_index);
            cursor.close();
            filepath = mImagePath;
        } else if (uri.getScheme().compareTo("filefile") == 0) {
            try {
                file = new File(new URI(uri.toString()));
                if (file.exists())
                    filepath = file.getAbsolutePath();
                getStringFile(file);
            } catch (URISyntaxException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            filepath = uri.getPath();
        }
        return filepath;
    }
    public boolean getName(String fileName) {
        String filePathInLowerCase = fileName.toLowerCase();
        if (filePathInLowerCase.endsWith(".pdf")) {
            return true;
        } else if (filePathInLowerCase.endsWith(".PDF")) {
            return true;
        } else if (filePathInLowerCase.endsWith(".doc")) {
            return true;
        } else if (filePathInLowerCase.endsWith(".docx")) {
            return true;
        }else if (filePathInLowerCase.endsWith(".png")) {
            return true;
        }else if (filePathInLowerCase.endsWith(".PNG")) {
            return true;
        }
        else if (filePathInLowerCase.endsWith(".JPEG")) {
            return true;
        }
        else if (filePathInLowerCase.endsWith(".jpg")) {
            return true;
        }else return false;
    }
    public void getFileName(Uri uri) {
        try {
            Log.e("URI","" + uri.toString());

            if (uri.toString().contains("/storage")) {
                String fileNames = uri.getLastPathSegment();
                String path = fileNames;//it contain your path of image..im using a temp string..
                filename = path.substring(path.lastIndexOf("/") + 1);

                if (getName(filename)) {
                    textVieImageFileName.setText("" + filename);
                    try {
                        File file = new File(new URI(uri.toString()));
                        filename = getFileSize(file);
                        getStringFile(file);
                    } catch (URISyntaxException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(getApplicationContext(),"Please select only .pdf,.doc and .docx file.",Toast.LENGTH_SHORT).show();
                }

                Log.e("FileName & Path","" + filename + "," + path + "," + filename);
            } else {
                Cursor returnCursor =
                        getContentResolver().query(uri,null,null,null,null);

                int nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                int sizeIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);


                returnCursor.moveToFirst();
                file_size = String.valueOf(Long.toString(returnCursor.getLong(sizeIndex)));
                filename = returnCursor.getString(nameIndex);

                textVieImageFileName.setText(returnCursor.getString(nameIndex));
                realPath = getPath(getApplicationContext(),uri);
                //docFilePath = GoogleDrivepath( uri);
                if(realPath==null)
                {
                    realPath="https://drive.google.com/drive/#search?q="+filename;
                }
                Log.e("FileNames & Path","" + filename + "," + realPath + "," + file_size);

                if (getName(filename)) {
                    textVieImageFileName.setText(returnCursor.getString(nameIndex));
                    try {
                        File file = new File(realPath);
                        file_size = getFileSize(file);
                        getStringFile(file);
                    } catch (Exception e) {
                        // TODO Auto-generated catch block
                        realPath = GoogleDrivepath(uri);
                        e.printStackTrace();
                    }
                }
                Log.e("FileName & Paths","" + filename + "," + realPath + "," + file_size);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static final DecimalFormat format = new DecimalFormat("#.##");
    private static final long MB = 1024 * 1024;
    private static final long KB = 1024;

    public String getFileSize(File file) {

        if (!file.isFile()) {
            throw new IllegalArgumentException("Expected a file");
        }
        final double length = file.length();

        if (length > MB) {
            return format.format(length / MB) + " MB";
        }
        if (length > KB) {
            return format.format(length / KB) + " KB";
        }
        return format.format(length) + " B";
    }

    public  String getPath(final Context context,final Uri uri) {

        final boolean isKitKat = Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT;

        // DocumentProvider
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            if (isKitKat && DocumentsContract.isDocumentUri(context,uri)) {
                // ExternalStorageProvider
                if (isExternalStorageDocument(uri)) {
                    final String docId = DocumentsContract.getDocumentId(uri);
                    final String[] split = docId.split(":");
                    final String type = split[0];

                    if ("primary".equalsIgnoreCase(type)) {
                        return Environment.getExternalStorageDirectory() + "/" + split[1];
                    }

                    // TODO handle non-primary volumes
                }
                // DownloadsProvider
                else if (isDownloadsDocument(uri)) {

                    String id = null;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                        id = DocumentsContract.getDocumentId(uri);
                    }
                    final Uri contentUri = ContentUris.withAppendedId(
                            Uri.parse("content://downloads/public_downloads"),Long.valueOf(id));

                    return getDataColumn(context,contentUri,null,null);
                } else if (isDriveDocument(uri)) {

                    String id = null;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                        id = "" + 237;
                    }
                    if(uri.toString().contains("content://com.google.android.apps.docs.storage/document/"))
                    {
                        if(isDriveDocument(uri)) {
                            return uri.getEncodedPath();
                        }
                        return getDataColumn(context, uri, null, null);
                    }else if(uri.toString().equalsIgnoreCase("content://com.google.android.apps.docs.storage.legacy/"))
                    {
                        if(isDriveDocument(uri)) {
                            return uri.getLastPathSegment();
                        }
                        return getDataColumn(context, uri, null, null);
                    } else{
                        final Uri contentUri = ContentUris.withAppendedId(
                                Uri.parse("content://Android/data/com.google.android.apps.docs/files"), Long.valueOf(id));

                        return getDataColumn(context, contentUri, null, null);
                    }
                }

                // MediaProvider
                else if (isMediaDocument(uri)) {
                    String docId = null;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                        docId = DocumentsContract.getDocumentId(uri);
                    }
                    final String[] split = docId.split(":");
                    final String type = split[0];

                    Uri contentUri = null;
                    if ("image".equals(type)) {
                        contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    } else if ("video".equals(type)) {
                        contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                    } else if ("audio".equals(type)) {
                        contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                    }

                    final String selection = "_id=?";
                    final String[] selectionArgs = new String[]{
                            split[1]
                    };

                    return getDataColumn(context,contentUri,selection,selectionArgs);
                }
            }
            // MediaStore (and general)
            else if ("content".equalsIgnoreCase(uri.getScheme())) {
                if (isGooglePhotosUri(uri))
                    return uri.getLastPathSegment();

                return getDataColumn(context,uri,null,null);
            }
            // File
            else if ("file".equalsIgnoreCase(uri.getScheme())) {
                return uri.getPath();
            }
        }

        return null;
    }







    public static String getDataColumn(Context context,Uri uri,String selection,
                                       String[] selectionArgs) {

        Cursor cursor = null;
        final String column = "_data";
        final String[] projection = {
                column
        };

        try {
            cursor = context.getContentResolver().query(uri,projection,selection,selectionArgs,
                    null);
            if (cursor != null && cursor.moveToFirst()) {
                final int column_index = cursor.getColumnIndexOrThrow(column);
                return cursor.getString(column_index);
            }
        } finally {
            if (cursor != null)
                cursor.close();
        }
        return null;
    }


    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is ExternalStorageProvider.
     */
    public static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }

    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is DownloadsProvider.
     */
    public static boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is MediaProvider.
     */
    public static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }

    public static boolean isDriveDocument(Uri uri) {
        return "com.google.android.apps.docs.storage".equals(uri.getAuthority());
    }
    public static boolean isGooglePhotosUri(Uri uri) {
        return "com.google.android.apps.photos.content".equals(uri.getAuthority());
    }

    public String getStringFile(File f) {
        InputStream inputStream = null;
        encodedFile = "";
        try {
            inputStream = new FileInputStream(f.getAbsolutePath());
            byte[] buffer = new byte[10240];//specify the size to allow
            int bytesRead;
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            Base64OutputStream output64 = new Base64OutputStream(output, Base64.DEFAULT);
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                output64.write(buffer,0,bytesRead);
            }
            output64.close();
            encodedFile = output.toString();
        } catch (FileNotFoundException e1) {
            e1.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        lastVal = encodedFile;
        return lastVal;
    }

    private String GoogleDrivepath(Uri _uri) {

        String filePath = null;

        Log.d("","URI = " + _uri);
        if (_uri != null && "content".equals(_uri.getScheme())) {
            Cursor cursor = this.getContentResolver().query(_uri,new String[]{MediaStore.Files.FileColumns.DATA},null,null,null);
            cursor.moveToFirst();
            filePath = cursor.getString(0);
            cursor.close();
        } else {
            filePath = _uri.getPath();
        }
        Log.d("","Chosen path = " + filePath);
        return filePath;
    }

    private Boolean checkOtherFileType(String filePath) {
        String filePathInLowerCase = filePath.toLowerCase();
        if (filePathInLowerCase.endsWith(".pdf")) {
            return true;
        }
        return false;
    }




    private void openFileChooserDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(Public_Grievance.this);
        builder.setTitle("Add Picture");
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.M)
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        initCameraPermission();
                        break;
                    /*case 1:
                        initDoucumentPermission();

                        break;*/
                    default:
                }
            }
        });
        builder.show();
    }


    @TargetApi(Build.VERSION_CODES.M)
    private void initCameraPermission() {
        if (ContextCompat.checkSelfPermission(Public_Grievance.this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                Toast.makeText(Public_Grievance.this, "Permission to use Camera", Toast.LENGTH_SHORT).show();
            }
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } else {
            initCameraIntent();
        }
    }
    @RequiresApi(api = Build.VERSION_CODES.M)
    private void initDoucumentPermission() {
        if (ContextCompat.checkSelfPermission(Public_Grievance.this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.READ_EXTERNAL_STORAGE)) {
                Toast.makeText(Public_Grievance.this, "Permission to use document", Toast.LENGTH_SHORT).show();
            }
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_DOCUMENT_PERMISSION);
        } else {
            getDocument();
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length == 1 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initCameraIntent();

            } else {
                Toast.makeText(Public_Grievance.this, "Permission denied by user", Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
        if (requestCode == REQUEST_DOCUMENT_PERMISSION) {
            if (grantResults.length >0  &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
               getDocument();

            } else {
                Toast.makeText(Public_Grievance.this, "Permission denied by user for document", Toast.LENGTH_SHORT).show();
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
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        File file = getOutputMediafile(1);
        selectedImageUri = Uri.fromFile(file);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, selectedImageUri);
        if (intent.resolveActivity(Public_Grievance.this.getPackageManager()) != null) {
            StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
            StrictMode.setVmPolicy(builder.build());
            startActivityForResult(intent, REQUEST_CAMERA);
        }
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



    private void setGrivanceCat() {
        progressBar.setVisibility(View.GONE);
        RequestQueue queue = Volley.newRequestQueue(Public_Grievance.this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.GET_CATOEGRY + "" + "getCategory", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrGrivanceString.clear();
                    arrGrivanceString.add("Select Category");
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        progressModel1.setSpinnerName("Select Category");
                        arrGrivanceModel.add(progressModel1);
                        spinnerGrivance.setAdapter(grivanceSpinnerAdapter);
                        JSONArray jsonArray = ja.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            SpinnerModel progressModel = new SpinnerModel();
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            progressModel.setSpinnerID(jsonObject.getString("id"));
                            progressModel.setSpinnerName(jsonObject.getString("category"));
                            arrGrivanceModel.add(progressModel);
                            arrGrivanceString.add(jsonObject.getString("category"));
                        }
                        spinnerGrivance.setAdapter(grivanceSpinnerAdapter);
                        spinnerGrivance.setPrompt("Select Category");
                        spinnerGrivance.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                                grivanceID = arrGrivanceModel.get(position).getSpinnerID();
                                grivanceName = arrGrivanceModel.get(position).getSpinnerName();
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
                /*Utilities.handleVolleyError(Public_Grievance.this, error);
                Utilities.showLog(error.toString());*/
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("device_id", session.getDeviceId(Public_Grievance.this));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void searchGrievanceList() {
        progressBar.setVisibility(View.VISIBLE);
        no_data_found.setVisibility(View.VISIBLE);
        no_data_found_text.setText("Please Wait...");
        //creating a string request to send request to the url
        RequestQueue queue = Volley.newRequestQueue(this, SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.GET_GRIVANCE_LIST, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                progressBar.setVisibility(View.GONE);
                if (!isJsonResponse(response)) {
                    showSearchStatusUnavailable();
                    Log.e(TAG, "Unexpected grievance search response: " + response);
                    return;
                }

                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);


                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONArray dataArray = ja.getJSONArray("data");

                        for (int i = 0; i < dataArray.length(); i++) {

                            JSONObject dataObject = dataArray.getJSONObject(i);
                            GrievanceStatusModel grievanceStatusModel = new GrievanceStatusModel();
                            grievanceStatusModel.setId(dataObject.getString("id"));
                            grievanceStatusModel.setName(dataObject.getString("name"));
                            grievanceStatusModel.setCategory(dataObject.getString("category"));
                            grievanceStatusModel.setPhone(dataObject.getString("phone"));
                            grievanceStatusModel.setEmail(dataObject.getString("email"));
                            grievanceStatusModel.setSubject(dataObject.getString("subject"));
                            grievanceStatusModel.setGrievance(dataObject.getString("grievance"));
                            grievanceStatusModel.setRievance_no(dataObject.getString("grievance_no"));
                            if(dataObject.getString("reply_date").equalsIgnoreCase("null"))
                            {
                                grievanceStatusModel.setResponseDate("N/A");
                            }
                            else {
                                grievanceStatusModel.setResponseDate(dataObject.getString("reply_date"));
                            }

                            if(dataObject.getString("reply").equalsIgnoreCase("null"))
                            {
                                grievanceStatusModel.setGroComment("N/A");
                            }
                            else {
                                grievanceStatusModel.setGroComment(dataObject.getString("reply"));
                            }
                            if(dataObject.getString("status").equalsIgnoreCase("null"))
                            {
                                grievanceStatusModel.setStatus("N/A");
                            }else {
                                if(dataObject.getString("status").equalsIgnoreCase("1"))
                                {
                                    grievanceStatusModel.setStatus("Pending");
                                }
                                else {
                                    grievanceStatusModel.setStatus("Completed");
                                }
                            }

                            //adding the hero to herolist
                            heroList.add(grievanceStatusModel);
                        }

                        add_adapter();

                        //add_adapter();
                        if (heroList.size() != 0) {
                            no_data_found.setVisibility(View.GONE);
                            no_data_found_text.setText("");
                            adapter.notifyDataSetChanged();
                        } else {
                            no_data_found.setVisibility(View.VISIBLE);
                            no_data_found_text.setText("No Data Found");
                        }

                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        progressBar.setVisibility(View.GONE);
                        no_data_found.setVisibility(View.VISIBLE);
                        no_data_found_text.setText(ja.optString("message", "No Data Found"));
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                    showSearchStatusUnavailable();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressBar.setVisibility(View.GONE);
                showSearchStatusUnavailable();
                Utilities.handleVolleyError(getApplicationContext(), error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("grievance_no", grievance_no.getText().toString());
                Log.e("Grievance PARAM", "" + params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private boolean isJsonResponse(String response) {
        if (response == null) {
            return false;
        }

        String trimmedResponse = response.trim();
        return trimmedResponse.startsWith("{") || trimmedResponse.startsWith("[");
    }

    private void showSearchStatusUnavailable() {
        no_data_found.setVisibility(View.VISIBLE);
        no_data_found_text.setText(SEARCH_STATUS_UNAVAILABLE_MESSAGE);
        heroList.clear();
        adapter.notifyDataSetChanged();
        Toast.makeText(Public_Grievance.this, SEARCH_STATUS_UNAVAILABLE_MESSAGE, Toast.LENGTH_LONG).show();
    }


    /*APIs */
    private void getStates() {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext(), SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.GET_STATES, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Log.e(TAG, "State response = " + response);
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONArray jsonArray = ja.getJSONArray("data");
                        states = new DropdownData[jsonArray.length()];
                        for(int i = 0; i<jsonArray.length(); i++) {
                            JSONObject state = (JSONObject) jsonArray.get(i);
                            states[i] = new DropdownData(state.getInt("Id"), state.getString("State_Name"));
                        }
                        initStateSpinner();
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
                params.put("device_id", session.getDeviceId(getApplicationContext()));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    private void getIps(final int schemeId) {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext(), SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.GET_IPS, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Log.e(TAG, "Ips response = " + response);
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONArray jsonArray = ja.getJSONArray("data");
                        ips.clear();
                        ips.add(new DropdownData(0, "Select"));
                        for(int i = 0; i<jsonArray.length(); i++) {
                            JSONObject state = (JSONObject) jsonArray.get(i);
                            ips.add(new DropdownData(state.getInt("Id"), state.getString("Pia_Name")));
                        }
                        ipAdapter.notifyDataSetChanged();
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
                params.put("device_id", session.getDeviceId(getApplicationContext()));
                params.put("scheme_id", String.valueOf(schemeId));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    private void getTcs(final int ipId) {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext(), SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.GET_TCS, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Log.e(TAG, "Tcs response = " + response);
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONArray jsonArray = ja.getJSONArray("data");
                        tcs.clear();
                        tcs.add(new DropdownData(0, "Select"));
                        for(int i = 0; i<jsonArray.length(); i++) {
                            JSONObject state = (JSONObject) jsonArray.get(i);
                            tcs.add(new DropdownData(state.getInt("id"), state.getString("tcName")));
                        }
                        tcAdapter.notifyDataSetChanged();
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
                params.put("device_id", session.getDeviceId(getApplicationContext()));
                params.put("ip_id", String.valueOf(ipId));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    private void getCourses(final int tcId) {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext(), SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.GET_COURSES, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Log.e(TAG, "Course response = " + response);
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONArray jsonArray = ja.getJSONArray("data");
                        courses.clear();
                        courses.add(new DropdownData(0, "Select"));
                        for(int i = 0; i<jsonArray.length(); i++) {
                            JSONObject state = (JSONObject) jsonArray.get(i);
                            courses.add(new DropdownData(state.getInt("id"), state.getString("course_name")));
                        }
                        courseAdapter.notifyDataSetChanged();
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
                params.put("device_id", session.getDeviceId(getApplicationContext()));
                params.put("tc_id", String.valueOf(tcId));
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    private void submitGrievance() {
        final ProgressDialog dialog = new ProgressDialog(this);
        dialog.setMessage("Submitting grievance.. Please wait..");
        dialog.show();

        RequestQueue queue = Volley.newRequestQueue(getApplicationContext(), SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.SAVE_GRIEVANCE, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                dialog.dismiss();
                Log.e(TAG, "Save response = " + response);
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        showSuccessDialog(ja.getString("message"));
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
                dialog.dismiss();
                Utilities.handleVolleyError(getApplicationContext(), error);
                Utilities.showLog(error.toString());
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("device_id", session.getDeviceId(getApplicationContext()));

                params.put("name", textViewName.getText().toString());
                params.put("gender", genders[genderSpinner.getSelectedItemPosition()]);
                params.put("country", countries[countrySpinner.getSelectedItemPosition()]);
                params.put("state_id", String.valueOf(states[stateSpinner.getSelectedItemPosition()].getId()));
                params.put("address", textViewAddress.getText().toString());
                params.put("mobile_number", textViewPhone.getText().toString());
                params.put("email_id", textViewEmail.getText().toString());
                params.put("grievance_category", grievanceCategories[grievanceSpinner.getSelectedItemPosition()]);
                params.put("scheme_id", String.valueOf(schemes[schemeSpinner.getSelectedItemPosition()].getId()));
                params.put("ip_id", String.valueOf(ips.get(ipSpinner.getSelectedItemPosition()).getId()));
                params.put("tc_id", String.valueOf(tcs.get(tcSpinner.getSelectedItemPosition()).getId()));
                params.put("course_id", String.valueOf(courses.get(courseSpinner.getSelectedItemPosition()).getId()));
                params.put("training_center_id", textViewTrainingCenterId.getText().toString());
                params.put("batch_id", textViewBatchId.getText().toString());
                params.put("enrollment_id", textViewEnrollmentId.getText().toString());
                params.put("grievance_details", textViewGrievanceDetails.getText().toString());

                Log.e(TAG, params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    private void showSuccessDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Grievance Registration")
                .setMessage(message)
                // Specifying a listener allows you to take an action before dismissing the dialog.
                // The dialog is automatically dismissed when a dialog button is clicked.
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        onBackPressed();
                        onBackPressed();
                    }
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    @Override
    public void onBackPressed() {

        if(toolbar_tittle.getText().toString().equalsIgnoreCase("Grievance Registration")) {
            linearLayoutFillForm.setVisibility(View.GONE);
            linearLayoutSearchField.setVisibility(View.VISIBLE);
            imageSearch.setVisibility(View.GONE);
            buttonRegister.setVisibility(View.VISIBLE);
            toolbar_tittle.setText("Public Grievance");
        }
        else
        {
            super.onBackPressed();
        }
    }
}

