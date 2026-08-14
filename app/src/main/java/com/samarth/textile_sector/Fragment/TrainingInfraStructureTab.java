package com.samarth.textile_sector.Fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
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
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import com.samarth.textile_sector.Activity.MyApplication;
import com.samarth.textile_sector.Activity.TrainingCenter;
import com.samarth.textile_sector.Adapter.HorizontalImageListAdapter;
import com.samarth.textile_sector.Adapter.HorizontalVerifyImageListAdapter;
import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.GPSTracker;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.Model.CompressImage;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.ImageModel;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.helper.ImageUtils;
import com.samarth.textile_sector.helper.RealPathUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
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

;


public class TrainingInfraStructureTab extends Fragment implements View.OnClickListener, ConnectivityReceiver.ConnectivityReceiverListener {
    View view;

    Session session;
    GPSTracker gpsTracker;
    Button infraSubmit, back_tarining_center;
    EditText cctv_info_pv, male_washroom_info_pv, computer_systems_name_pv, lcd_name_pv, female_washroom_info_pv, training_center_name_info_pv, verify, verify_pv, drinking_water_pv, drinking_water, male_washroom, batch_size, total_batch, female_washroom, lab_no, no_of_classw, maximum_batch, no_of_students, cctv, no_adhar, working_hours, remarks, training_hours, editTrainingCenterName;
    Spinner power_back_pv, internet_spinner_pv, availability_of_ramps_info_pv, first_aid_kit, power_back, internet_spinner, fire_fight;
    private static final String TAG = TrainingCenter.class.getSimpleName();
    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    private static final int REQUEST_GALLERY = 1002;
    int image_id;
    Uri selectedImageUri;
    boolean isRemark = false;
    String infra_id = "", realPath1, realPath, IMAGE_PATH_AVAIL, IMAGE_TYPE_AVAIL, IMAGE_PATH_RECEPTION, IMAGE_TYPE_RECEPTION, IMAGE_TYPE_CCTV, IMAGE_PATH_CCTV, IMAGE_PATH_FEMALE, IMAGE_PATH_INTERNET, IMAGE_PATH_POWER, IMAGE_PATH_FIRE_FIGHT, IMAGE_PATH_DRINKING_WATER, IMAGE_TYPE_DRINKING_WATER, IMAGE_TYPE_FIRE_FIGHT, IMAGE_TYPE_POWER, IMAGE_TYPE_INTERNET, IMAGE_TYPE_FEMALE, IMAGE_TYPE_MALE, IMAGE_PATH_MALE;
    Bitmap mBitmap;
    Spinner first_aid_kit_pv, availability_of_ramps, Spinner_qualification, fire_fight_pv, decision_making;
    String desision;
    ArrayList<String> drinkingWaterhorizontalListBuilding, firefighthorizontalListBuilding, internet_spinner_imagehorizontalListBuilding, powerhorizontalListBuilding, horizontalListBuilding, femalehorizontalListBuilding, malehorizontalListBuilding, receptionhorizontalListBuilding, cctvhorizontalListBuilding, availhorizontalListBuilding;
    ArrayList<ImageModel> drinking_water_imagehorizontalListBuilding_pv, availhorizontalListBuilding_pv, cctvhorizontalListBuilding_pv, malehorizontalListBuilding_pv, femalehorizontalListBuilding_pv, areahorizontalListBuilding_pv, internet_spinner_imagehorizontalListBuilding_pv, reception_imagehorizontalListBuilding_pv, power_back_imagehorizontalListBuilding_pv, fire_fight_imagehorizontalListBuilding_pv;
    HorizontalImageListAdapter availhorizontalgetAdapterss, receptionhorizontalgetAdapterss, cctvhorizontalgetAdapterss, malehorizontalgetAdapterss, femalehorizontalgetAdapterss, drinkingWaterhorizontalgetAdapters, firefighthorizontalgetAdapters, powerhorizontalgetAdapters, areahorizontalgetAdapters, internet_spinnerhorizontalgetAdapterss;
    HorizontalVerifyImageListAdapter malehorizontalgetAdapters, femalehorizontalgetAdapters, availhorizontalgetAdapters, internet_spinnerhorizontalgetAdapters, power_backhorizontalgetAdapters, fire_fighthorizontalgetAdapters, receptionhorizontalgetAdapters, cctvhorizontalgetAdapters, drinking_waterhorizontalgetAdapters;
    ImageView area_camera_upload;
    LinearLayout fighting, tc_linear, power_linear, people, first_aid_layout, infra_gone1, area_View_icon, loader_layout;
    ImageView availability_of_ramps_image, cctv_image, male_washroom_image, female_washroom_image, area_image, internet_spinner_image, power_back_image, fire_fight_image, reception_image, drinking_water_image_infra;
    RecyclerView drinking_water_horizontal_recycler_view, drinking_water_horizontal_recycler_view_pv, reception_horizontal_recycler_view_pv, reception_horizontal_recycler_view, male_horizontal_recycler_view, availability_horizontal_recycler_view_pv, availability_horizontal_recycler_view, cctv_horizontal_recycler_view_pv, cctv_horizontal_recycler_view, male_horizontal_recycler_view_pv, female_horizontal_recycler_view_pv, female_horizontal_recycler_view, internet_spinner_horizontal_recycler_view, fire_fight_horizontal_recycler_view, internet_spinner_horizontal_recycler_view_pv, power_back_horizontal_recycler_view, power_back_horizontal_recycler_view_pv, fire_fight_horizontal_recycler_view_pv, area_horizontal_recycler_view, area_horizontal_recycler_view_pv;
    private final CharSequence[] items = {"Take Photo"};
    JSONArray jArray;
    HashMap hm;
    EditText lcd_name, computer_systems_name, batch_size_pv, no_adhar_pv, lab_no_pv, no_of_classw_pv, training_center_name_pv;
    public HashMap<String, String> map_course;
    ArrayList<String> array_course;
    int mNoOfColumns, isSubmitted = 0;
    List<String> values;
    private boolean isRequestInProgress = false;

    ArrayList<String> yourArray;
    String classRomm = " ", labRoom = " ", power_back_text = "", internet_spinner_text = "", fire_fight_text = "", firstKit = " ", adhar = " ", femaleWashroom = " ", maleWashroom = " ", lcdProjector = " ", computerSystems = " ";
    ProgressBar main_progress;


    public static TrainingInfraStructureTab newInstance() {
        TrainingInfraStructureTab fragment = new TrainingInfraStructureTab();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.training_infrastructure_new, container, false);
        //view = inflater.inflate(R.layout.training_infrastructure_new, container, false);

        session = new Session(getActivity());
        horizontalListBuilding = new ArrayList<>();
        internet_spinner_imagehorizontalListBuilding = new ArrayList<>();
        powerhorizontalListBuilding = new ArrayList<>();
        firefighthorizontalListBuilding = new ArrayList<>();
        drinkingWaterhorizontalListBuilding = new ArrayList<>();
        femalehorizontalListBuilding = new ArrayList<>();
        malehorizontalListBuilding = new ArrayList<>();
        receptionhorizontalListBuilding = new ArrayList<>();
        cctvhorizontalListBuilding = new ArrayList<>();
        availhorizontalListBuilding = new ArrayList<>();

        areahorizontalListBuilding_pv = new ArrayList<>();
        internet_spinner_imagehorizontalListBuilding_pv = new ArrayList<>();
        drinking_water_imagehorizontalListBuilding_pv = new ArrayList<>();
        reception_imagehorizontalListBuilding_pv = new ArrayList<>();
        power_back_imagehorizontalListBuilding_pv = new ArrayList<>();
        fire_fight_imagehorizontalListBuilding_pv = new ArrayList<>();

        femalehorizontalListBuilding_pv = new ArrayList<>();
        malehorizontalListBuilding_pv = new ArrayList<>();
        cctvhorizontalListBuilding_pv = new ArrayList<>();
        availhorizontalListBuilding_pv = new ArrayList<>();

        getFields();
      /*  area_View_icon.setOnClickListener(this);
        female_washroom_View_icon.setOnClickListener(this);
        male_washroom_View_icon.setOnClickListener(this);
        cctv_View_icon.setOnClickListener(this);
        availability_of_ramps_View_icon.setOnClickListener(this);*/
        availability_of_ramps_image.setOnClickListener(this);
        cctv_image.setOnClickListener(this);
        male_washroom_image.setOnClickListener(this);
        female_washroom_image.setOnClickListener(this);
        area_image.setOnClickListener(this);
        drinking_water_image_infra.setOnClickListener(this);
        fire_fight_image.setOnClickListener(this);
        internet_spinner_image.setOnClickListener(this);
        power_back_image.setOnClickListener(this);
        reception_image.setOnClickListener(this);


        fire_fight.setEnabled(false);
        first_aid_kit.setEnabled(false);
        internet_spinner.setEnabled(false);
        power_back.setEnabled(false);


        return view;
    }

    public void getFields() {

        infra_gone1 = (LinearLayout) view.findViewById(R.id.infra_gone1);
        loader_layout = (LinearLayout) view.findViewById(R.id.loader_layout);
        first_aid_layout = (LinearLayout) view.findViewById(R.id.first_aid_layout);
        main_progress=view.findViewById(R.id.main_progress);
        area_image = (ImageView) view.findViewById(R.id.area_image);
        internet_spinner_image = (ImageView) view.findViewById(R.id.internet_spinner_image);
        fire_fight_image = (ImageView) view.findViewById(R.id.fire_fight_image);
        power_back_image = (ImageView) view.findViewById(R.id.power_back_image);
        reception_image = (ImageView) view.findViewById(R.id.reception_image);
        drinking_water_image_infra = (ImageView) view.findViewById(R.id.drinking_water_image_infra);
        female_washroom_image = (ImageView) view.findViewById(R.id.female_washroom_image);
        male_washroom_image = (ImageView) view.findViewById(R.id.male_washroom_image);
        cctv_image = (ImageView) view.findViewById(R.id.cctv_image);
        mNoOfColumns = ImageUtils.calculateNoOfColumns(getActivity());
        availability_of_ramps_image = (ImageView) view.findViewById(R.id.availability_of_ramps_image);
        area_horizontal_recycler_view_pv = (RecyclerView) view.findViewById(R.id.area_horizontal_recycler_view_pv);
        area_horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.area_horizontal_recycler_view);
        fire_fight_horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.fire_fight_horizontal_recycler_view);
        fire_fight_horizontal_recycler_view_pv = (RecyclerView) view.findViewById(R.id.fire_fight_horizontal_recycler_view_pv);
        female_horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.female_horizontal_recycler_view);
        internet_spinner_horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.internet_spinner_horizontal_recycler_view);
        internet_spinner_horizontal_recycler_view_pv = (RecyclerView) view.findViewById(R.id.internet_spinner_horizontal_recycler_view_pv);
        power_back_horizontal_recycler_view_pv = (RecyclerView) view.findViewById(R.id.power_back_horizontal_recycler_view_pv);
        power_back_horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.power_back_horizontal_recycler_view);
        female_horizontal_recycler_view_pv = (RecyclerView) view.findViewById(R.id.female_horizontal_recycler_view_pv);
        male_horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.male_horizontal_recycler_view);
        reception_horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.reception_horizontal_recycler_view);
        reception_horizontal_recycler_view_pv = (RecyclerView) view.findViewById(R.id.reception_horizontal_recycler_view_pv);
        drinking_water_horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.drinking_water_horizontal_recycler_view);
        drinking_water_horizontal_recycler_view_pv = (RecyclerView) view.findViewById(R.id.drinking_water_horizontal_recycler_view_pv);
        male_horizontal_recycler_view_pv = (RecyclerView) view.findViewById(R.id.male_horizontal_recycler_view_pv);
        cctv_horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.cctv_horizontal_recycler_view);
        cctv_horizontal_recycler_view_pv = (RecyclerView) view.findViewById(R.id.cctv_horizontal_recycler_view_pv);
        availability_horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.availability_horizontal_recycler_view);
        availability_horizontal_recycler_view_pv = (RecyclerView) view.findViewById(R.id.availability_horizontal_recycler_view_pv);
        decision_making = (Spinner) view.findViewById(R.id.decision_making);
        fire_fight_pv = (Spinner) view.findViewById(R.id.fire_fight_pv);
        Spinner_qualification = (Spinner) view.findViewById(R.id.Spinner_qualification);
        availability_of_ramps = (Spinner) view.findViewById(R.id.availability_of_ramps);
        first_aid_kit_pv = (Spinner) view.findViewById(R.id.first_aid_kit_pv);
        editTrainingCenterName = (EditText) view.findViewById(R.id.training_center_name);
        training_center_name_info_pv = (EditText) view.findViewById(R.id.training_center_name_info_pv);
        female_washroom_info_pv = (EditText) view.findViewById(R.id.female_washroom_info_pv);
        lcd_name_pv = (EditText) view.findViewById(R.id.lcd_name_pv);
        computer_systems_name_pv = (EditText) view.findViewById(R.id.computer_systems_name_pv);
        training_center_name_pv = (EditText) view.findViewById(R.id.training_center_name_pv);
        no_of_classw_pv = (EditText) view.findViewById(R.id.no_of_classw_pv);
        lab_no_pv = (EditText) view.findViewById(R.id.lab_no_pv);
        no_adhar_pv = (EditText) view.findViewById(R.id.no_adhar_pv);
        batch_size_pv = (EditText) view.findViewById(R.id.batch_size_pv);
        computer_systems_name = (EditText) view.findViewById(R.id.computer_systems_name);
        lcd_name = (EditText) view.findViewById(R.id.lcd_name);
        male_washroom_info_pv = (EditText) view.findViewById(R.id.male_washroom_info_pv);
        cctv_info_pv = (EditText) view.findViewById(R.id.cctv_info_pv);
        availability_of_ramps_info_pv = (Spinner) view.findViewById(R.id.availability_of_ramps_info_pv);
        internet_spinner_pv = (Spinner) view.findViewById(R.id.internet_spinner_pv);
        power_back_pv = (Spinner) view.findViewById(R.id.power_back_pv);
        training_hours = (EditText) view.findViewById(R.id.training_hours);
        remarks = (EditText) view.findViewById(R.id.remarks);
        working_hours = (EditText) view.findViewById(R.id.working_hours);
        no_of_classw = (EditText) view.findViewById(R.id.no_of_classw);
        maximum_batch = (EditText) view.findViewById(R.id.maximum_batch);
        no_of_students = (EditText) view.findViewById(R.id.no_of_students);
        lab_no = (EditText) view.findViewById(R.id.lab_no);
        female_washroom = (EditText) view.findViewById(R.id.female_washroom);
        total_batch = (EditText) view.findViewById(R.id.total_batch);
        batch_size = (EditText) view.findViewById(R.id.batch_size);
        male_washroom = (EditText) view.findViewById(R.id.male_washroom);
        drinking_water = (EditText) view.findViewById(R.id.drinking_water);
        drinking_water_pv = (EditText) view.findViewById(R.id.drinking_water_pv);
        verify_pv = (EditText) view.findViewById(R.id.verify_pv);
        verify = (EditText) view.findViewById(R.id.verify);
        no_adhar = (EditText) view.findViewById(R.id.no_adhar);
        cctv = (EditText) view.findViewById(R.id.cctv);
        first_aid_kit = (Spinner) view.findViewById(R.id.first_aid_kit);
        fire_fight = (Spinner) view.findViewById(R.id.fire_fight);
        internet_spinner = (Spinner) view.findViewById(R.id.internet_spinner);
        power_back = (Spinner) view.findViewById(R.id.power_back);
        infraSubmit = (Button) view.findViewById(R.id.save_traininh_infrastructure);
        back_tarining_center = (Button) view.findViewById(R.id.back_tarining_center);
        fighting = (LinearLayout) view.findViewById(R.id.fighting);
        tc_linear = (LinearLayout) view.findViewById(R.id.tc_linear);
        power_linear = (LinearLayout) view.findViewById(R.id.power_linear);
        people = (LinearLayout) view.findViewById(R.id.people);

        map_course = new HashMap<>();
        array_course = new ArrayList<>();

        values = new ArrayList<String>();
        yourArray = new ArrayList<String>();

        hm = new HashMap();
        jArray = new JSONArray();
        back_tarining_center.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CourseFragment trainingCenterDetailsTab = new CourseFragment(0);
                FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) trainingCenterDetailsTab.newInstance()).addToBackStack("tag").commit();
            }
        });
        infraSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (remarks.getText().toString().equalsIgnoreCase("")) {
                    Toast.makeText(getActivity(), "Please fill Decision & Remarks in Training Infra Structure", Toast.LENGTH_SHORT).show();
                } else {
                    if (isSubmitted == 0) {
                        if (ConnectivityReceiver.isConnected()) {
                            jArray = new JSONArray();
                            JSONObject jGroup = new JSONObject();// /sub Object
                            try {
                                classRomm = no_of_classw_pv.getText().toString();
                                labRoom = lab_no_pv.getText().toString();
                                if (no_of_classw_pv.getText().toString().equalsIgnoreCase("")) {
                                    Toast.makeText(getActivity(), "Please Enter Total No. of Classroom", Toast.LENGTH_SHORT).show();
                                } else if (lab_no_pv.getText().toString().equalsIgnoreCase("")) {
                                    Toast.makeText(getActivity(), "Please Enter Total No. of Lab", Toast.LENGTH_SHORT).show();
                                } else if (no_adhar_pv.getText().toString().equalsIgnoreCase("")) {
                                    Toast.makeText(getActivity(), "Please Enter No. of Aadhaar Enabled Biometric Attendance System Machines.", Toast.LENGTH_SHORT).show();
                                } else if (lcd_name_pv.getText().toString().equalsIgnoreCase("")) {
                                    Toast.makeText(getActivity(), "Please Enter LCD Projector", Toast.LENGTH_SHORT).show();
                                } else if (computer_systems_name_pv.getText().toString().equalsIgnoreCase("")) {
                                    Toast.makeText(getActivity(), "Please Enter Computer Systems", Toast.LENGTH_SHORT).show();
                                } else if (cctv_info_pv.getText().toString().equalsIgnoreCase("")) {
                                    Toast.makeText(getActivity(), "Please Enter Total No. of CCTV", Toast.LENGTH_SHORT).show();
                                } else if (internet_spinner_pv.getSelectedItem().toString().equalsIgnoreCase("-Select-")) {
                                    Toast.makeText(getActivity(), "Please Select internet connectivity", Toast.LENGTH_SHORT).show();
                                } else if (first_aid_kit_pv.getSelectedItem().toString().equalsIgnoreCase("-Select-")) {
                                    Toast.makeText(getActivity(), "Please Select availability of the first aid kit", Toast.LENGTH_SHORT).show();
                                } else if (female_washroom_info_pv.getText().toString().equalsIgnoreCase("")) {
                                    Toast.makeText(getActivity(), "Please Enter No. of Washroom for Female", Toast.LENGTH_SHORT).show();
                                } else if (male_washroom_info_pv.getText().toString().equalsIgnoreCase("")) {
                                    Toast.makeText(getActivity(), "Please Enter No. of Washroom for Male", Toast.LENGTH_SHORT).show();
                                } else if (drinking_water_pv.getText().toString().equalsIgnoreCase("")) {
                                    Toast.makeText(getActivity(), "No. of Drinking Water Facility.", Toast.LENGTH_SHORT).show();
                                } else if (fire_fight_pv.getSelectedItem().toString().equalsIgnoreCase("-Select-")) {
                                    Toast.makeText(getActivity(), "Please select availability of the firw fighting equipment", Toast.LENGTH_SHORT).show();
                                } else if (power_back_pv.getSelectedItem().toString().equalsIgnoreCase("-Select-")) {
                                    Toast.makeText(getActivity(), "Please select power backup", Toast.LENGTH_SHORT).show();
                                } else if (verify_pv.getText().toString().equalsIgnoreCase("-Select-")) {
                                    Toast.makeText(getActivity(), "Please Enter Reception Area", Toast.LENGTH_SHORT).show();
                                } else {
                                    adhar = no_adhar_pv.getText().toString();
                                    femaleWashroom = female_washroom_info_pv.getText().toString();
                                    maleWashroom = male_washroom_info_pv.getText().toString();
                                    lcdProjector = lcd_name_pv.getText().toString();
                                    computerSystems = lcd_name_pv.getText().toString();


                                    jGroup.put("no_of_classroom", classRomm);
                                    jGroup.put("no_lab", labRoom);
                                    jGroup.put("first_aid_kit", first_aid_kit_pv.getSelectedItem().toString());
                                    jGroup.put("adhar", adhar);
                                    jGroup.put("female_washroom", femaleWashroom);
                                    jGroup.put("male_washroom", maleWashroom);
                                    jGroup.put("lcd_projector", lcdProjector);
                                    jGroup.put("computer_systems", computerSystems);
                                    jGroup.put("drinking_water", drinking_water_pv.getText().toString());
                                    jGroup.put("fire_fight", fire_fight_pv.getSelectedItem().toString());
                                    jGroup.put("no_cctv", cctv_info_pv.getText().toString());
                                    jGroup.put("internet_connectivity", internet_spinner_pv.getSelectedItem().toString());
                                    jGroup.put("power_backup", power_back_pv.getSelectedItem().toString());
                                    jGroup.put("reception_area", verify_pv.getText().toString());
                                    jArray.put(jGroup);
                                    Log.e("PARAMS Infra", "" + jArray.toString());
                                    if (ConnectivityReceiver.isConnected()) {
                                        setVerificationData(jArray);
                                        Common.saveRemarks(getActivity(), "", "Training Infrastructure", "Training Infrastructure", desision, remarks.getText().toString(), "Training Infrastructure");
                                    } else {
                                        Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
                                    }
                                }


                            } catch (JSONException e) {
                                e.printStackTrace();
                            } catch (Exception e) {

                                e.printStackTrace();
                            }
                        } else {
                            Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        CourseFragment courseFragment = new CourseFragment(2);
                        FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) courseFragment).addToBackStack("tag").commit();
                    }

                }


            }
        });


        GridLayoutManager horizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
      /*  LinearLayoutManager horizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        male_horizontal_recycler_view.setLayoutManager(horizontalLayoutManagaers_pv);

        GridLayoutManager availhorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
      /*  LinearLayoutManager availhorizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        availability_horizontal_recycler_view_pv.setLayoutManager(availhorizontalLayoutManagaers_pv);

        GridLayoutManager availhorizontalLayoutManagaers = new GridLayoutManager(getActivity(), mNoOfColumns);
       /* LinearLayoutManager availhorizontalLayoutManagaers
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        availability_horizontal_recycler_view.setLayoutManager(availhorizontalLayoutManagaers);

        GridLayoutManager cctvhorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
       /* LinearLayoutManager cctvhorizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        cctv_horizontal_recycler_view_pv.setLayoutManager(cctvhorizontalLayoutManagaers_pv);

        GridLayoutManager cctvhorizontalLayoutManagaers = new GridLayoutManager(getActivity(), mNoOfColumns);
      /*  LinearLayoutManager cctvhorizontalLayoutManagaers
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        cctv_horizontal_recycler_view.setLayoutManager(cctvhorizontalLayoutManagaers);

        GridLayoutManager malehorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
      /*  LinearLayoutManager malehorizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        male_horizontal_recycler_view_pv.setLayoutManager(malehorizontalLayoutManagaers_pv);


        GridLayoutManager femalehorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
      /*  LinearLayoutManager femalehorizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        female_horizontal_recycler_view_pv.setLayoutManager(femalehorizontalLayoutManagaers_pv);

        GridLayoutManager femalehorizontalLayoutManagaers = new GridLayoutManager(getActivity(), mNoOfColumns);
       /* LinearLayoutManager femalehorizontalLayoutManagaers
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        female_horizontal_recycler_view.setLayoutManager(femalehorizontalLayoutManagaers);

        GridLayoutManager areahorizontalLayoutManagaers = new GridLayoutManager(getActivity(), mNoOfColumns);
      /*  LinearLayoutManager areahorizontalLayoutManagaers
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        area_horizontal_recycler_view.setLayoutManager(areahorizontalLayoutManagaers);

        GridLayoutManager areahorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
        /*LinearLayoutManager areahorizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        area_horizontal_recycler_view_pv.setLayoutManager(areahorizontalLayoutManagaers_pv);

        GridLayoutManager fireFighthorizontalLayoutManagaers = new GridLayoutManager(getActivity(), mNoOfColumns);
      /*  LinearLayoutManager fireFighthorizontalLayoutManagaers
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        fire_fight_horizontal_recycler_view.setLayoutManager(fireFighthorizontalLayoutManagaers);

        GridLayoutManager firefighthorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
       /* LinearLayoutManager firefighthorizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        fire_fight_horizontal_recycler_view_pv.setLayoutManager(firefighthorizontalLayoutManagaers_pv);

        GridLayoutManager internet_spinnerhorizontalLayoutManagaers = new GridLayoutManager(getActivity(), mNoOfColumns);
       /* LinearLayoutManager internet_spinnerhorizontalLayoutManagaers
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        internet_spinner_horizontal_recycler_view.setLayoutManager(internet_spinnerhorizontalLayoutManagaers);

        GridLayoutManager internet_apinnerhorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
        /*LinearLayoutManager internet_apinnerhorizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        internet_spinner_horizontal_recycler_view_pv.setLayoutManager(internet_apinnerhorizontalLayoutManagaers_pv);

        GridLayoutManager drinkingWaterhorizontalLayoutManagaers = new GridLayoutManager(getActivity(), mNoOfColumns);
      /*  LinearLayoutManager drinkingWaterhorizontalLayoutManagaers
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        drinking_water_horizontal_recycler_view.setLayoutManager(drinkingWaterhorizontalLayoutManagaers);

        GridLayoutManager drinkingWaterahorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
     /*   LinearLayoutManager drinkingWaterahorizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        drinking_water_horizontal_recycler_view_pv.setLayoutManager(drinkingWaterahorizontalLayoutManagaers_pv);

        GridLayoutManager receptionhorizontalLayoutManagaers = new GridLayoutManager(getActivity(), mNoOfColumns);
       /* LinearLayoutManager receptionhorizontalLayoutManagaers
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        reception_horizontal_recycler_view.setLayoutManager(receptionhorizontalLayoutManagaers);

        GridLayoutManager receptionhorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
      /*  LinearLayoutManager receptionhorizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        reception_horizontal_recycler_view_pv.setLayoutManager(receptionhorizontalLayoutManagaers_pv);

        GridLayoutManager powerhorizontalLayoutManagaers = new GridLayoutManager(getActivity(), mNoOfColumns);
      /*  LinearLayoutManager powerhorizontalLayoutManagaers
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        power_back_horizontal_recycler_view.setLayoutManager(powerhorizontalLayoutManagaers);

        GridLayoutManager powerhorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
       /* LinearLayoutManager powerhorizontalLayoutManagaers_pv
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);*/
        power_back_horizontal_recycler_view_pv.setLayoutManager(powerhorizontalLayoutManagaers_pv);

        // femalehorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), femalehorizontalListBuilding_pv);
        drinking_waterhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), drinking_water_imagehorizontalListBuilding_pv, "Delete", "drinkingwater", isSubmitted);
        female_horizontal_recycler_view_pv.setAdapter(femalehorizontalgetAdapters);
        drinking_water_horizontal_recycler_view_pv.setAdapter(drinking_waterhorizontalgetAdapters);
        decision_making.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {

                    desision = decision_making.getSelectedItem().toString();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        if (ConnectivityReceiver.isConnected()) {

            getTrainingCenterDetail();
        } else {
            Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
        }
    }


    private void openFileChooserDialog() {
        alertDialog();

    }

    public void alertDialog() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity());
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to upload image ?");
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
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

    @TargetApi(Build.VERSION_CODES.M)
    private void initCameraPermission() {
        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                Toast.makeText(getActivity(), "Permission to use Camera", Toast.LENGTH_SHORT).show();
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
                initCameraIntent();
            } else {
                Toast.makeText(getActivity(), "Permission denied by user", Toast.LENGTH_SHORT).show();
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
        File file = getOutputMediafile(1);
        if (file != null) {
            realPath1 = file.getAbsolutePath();
            selectedImageUri = androidx.core.content.FileProvider.getUriForFile(
                    getActivity(),
                    getActivity().getPackageName() + ".fileprovider",
                    file);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, selectedImageUri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(intent, REQUEST_CAMERA);
        }
    }

    private File getOutputMediafile(int type) {
        if (getActivity() == null) return null;
        File baseDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (baseDir == null) return null;
        File mediaStorageDir = new File(baseDir, getResources().getString(R.string.app_name));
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


    @Override
    @SuppressLint("NewApi")
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_CAMERA) {
                try {
                    // realPath1 is already set in initCameraIntent
                    realPath = CompressImage.compressImage(realPath1);
                } catch (Exception e) {
                    realPath = selectedImageUri.getPath();
                    e.printStackTrace();
                }

            } else if (requestCode == REQUEST_GALLERY) {
                selectedImageUri = data.getData();
                if (Build.VERSION.SDK_INT < 11) {
                    realPath = RealPathUtil.getRealPathFromURI_BelowAPI11(getActivity(), data.getData());
                } else if (Build.VERSION.SDK_INT < 19) {
                    realPath = RealPathUtil.getRealPathFromURI_API11to18(getActivity(), data.getData());
                } else {
                    realPath = RealPathUtil.getRealPathFromURI_API19(getActivity(), data.getData());
                }
                Log.d(TAG, "real path: " + realPath);
            }


            Log.e(TAG, "image 3: " + realPath);
            if ((Integer) drinking_water_image_infra.getTag() == R.id.drinking_water_image_infra) {
                // area_image.setImageBitmap(mBitmap);

                drinking_water_image_infra.setVisibility(View.VISIBLE);


                try {
                    if (ConnectivityReceiver.isConnected()) {
                        saveRuralData("drinkingwater", IMAGE_PATH_DRINKING_WATER, drinking_water_pv.getText().toString());

                    } else {
                        Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
          /*  if ((Integer) drinking_water_image.getTag() == R.id.drinking_water_image_infra) {
                // area_image.setImageBitmap(mBitmap);


                drinking_water_image.setVisibility(View.GONE);
                drinking_water_imagehorizontalListBuilding_pv.add(realPath);
                drinking_waterhorizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), drinking_water_imagehorizontalListBuilding_pv);
                drinking_water_horizontal_recycler_view_pv.setAdapter(drinking_waterhorizontalgetAdapters);
                drinking_waterhorizontalgetAdapters.notifyDataSetChanged();
                if (!drinking_water_pv.getText().toString().equalsIgnoreCase("")) {
                    try {
                        saveRuralData(IMAGE_TYPE_DRINKING_WATER, IMAGE_PATH_DRINKING_WATER, drinking_water_pv.getText().toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(getActivity(), "Please enter drinking water verify data.", Toast.LENGTH_SHORT).toString();
                }
            }*/
            if ((Integer) reception_image.getTag() == R.id.reception_image) {
                // area_image.setImageBitmap(mBitmap);
                reception_image.setVisibility(View.VISIBLE);


                try {
                    if (ConnectivityReceiver.isConnected()) {
                        saveRuralData("receptionarea", IMAGE_PATH_RECEPTION, verify_pv.getText().toString());

                    } else {
                        Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
            if ((Integer) fire_fight_image.getTag() == R.id.fire_fight_image) {
                // area_image.setImageBitmap(mBitmap);


                fire_fight_image.setVisibility(View.VISIBLE);


                try {
                    if (ConnectivityReceiver.isConnected()) {
                        saveRuralData("firefighting", IMAGE_PATH_FIRE_FIGHT, fire_fight_pv.getSelectedItem().toString());

                    } else {
                        Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

            if ((Integer) power_back_image.getTag() == R.id.power_back_image) {
                // area_image.setImageBitmap(mBitmap);


                power_back_image.setVisibility(View.VISIBLE);


                try {
                    if (ConnectivityReceiver.isConnected()) {
                        saveRuralData("powerbackup", IMAGE_PATH_POWER, power_back_pv.getSelectedItem().toString());

                    } else {
                        Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
            if ((Integer) internet_spinner_image.getTag() == R.id.internet_spinner_image) {
                // area_image.setImageBitmap(mBitmap);


                internet_spinner_image.setVisibility(View.VISIBLE);


                try {
                    if (ConnectivityReceiver.isConnected()) {
                        saveRuralData("internetconnectivity", IMAGE_PATH_INTERNET, internet_spinner_pv.getSelectedItem().toString());

                    } else {
                        Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
//            if ((Integer) female_washroom_image.getTag() == R.id.female_washroom_image) {
//                //  female_washroom_image.setImageBitmap(mBitmap);
//                female_washroom_image.setVisibility(View.VISIBLE);
//                femalehorizontalListBuilding_pv.add(realPath);
//                femalehorizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), femalehorizontalListBuilding_pv);
//                female_horizontal_recycler_view_pv.setAdapter(femalehorizontalgetAdapters);
//                femalehorizontalgetAdapters.notifyDataSetChanged();
//
//                try {
//                    if (ConnectivityReceiver.isConnected()) {
//                        saveRuralData(IMAGE_TYPE_FEMALE, IMAGE_PATH_FEMALE, female_washroom_info_pv.getText().toString());
//                    } else {
//                        Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
//
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//
//            }
//            if ((Integer) male_washroom_image.getTag() == R.id.male_washroom_image) {
//                //male_washroom_image.setImageBitmap(mBitmap);
//
//                male_washroom_image.setVisibility(View.VISIBLE);
//                malehorizontalListBuilding_pv.add(realPath);
//                malehorizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), malehorizontalListBuilding_pv);
//                male_horizontal_recycler_view_pv.setAdapter(malehorizontalgetAdapters);
//                malehorizontalgetAdapters.notifyDataSetChanged();
//
//                try {
//                    if (ConnectivityReceiver.isConnected()) {
//                        saveRuralData(IMAGE_TYPE_MALE, IMAGE_PATH_MALE, male_washroom_info_pv.getText().toString());
//                    } else {
//                        Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
//
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//
//            }
            if ((Integer) cctv_image.getTag() == R.id.cctv_image) {
                cctv_image.setVisibility(View.VISIBLE);
                try {
                    if (ConnectivityReceiver.isConnected()) {
                        saveRuralData("totalcctv", IMAGE_PATH_CCTV, cctv_info_pv.getText().toString());
                    } else {
                        Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
            if ((Integer) availability_of_ramps_image.getTag() == R.id.availability_of_ramps_image) {
                availability_of_ramps_image.setVisibility(View.VISIBLE);
                try {
                    if (ConnectivityReceiver.isConnected()) {
                        saveRuralData("divang", IMAGE_PATH_AVAIL, availability_of_ramps_info_pv.getSelectedItem().toString());
                    } else {
                        Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }


        }
    }

    @Override
    public void onResume() {
        // TODO Auto-generated method stub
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

                    CourseFragment coursesDetailTab = new CourseFragment(0);
                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();

//                    TrainingCenterDetailsTab coursesDetailTab = new TrainingCenterDetailsTab();
//                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
//                    transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();


                    return true;
                }
                return false;
            }
        });
    }

    public void SaveVerifyData(String image_type, String verify_name, String image_path) {
        JSONObject jsonObject_type = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("Image Type", image_type);
            jsonObject.put("Verify Name", verify_name);
            jsonObject.put("Image Path", image_path);
            jsonObject_type.put(image_type, jsonObject);
            jArray.put(jsonObject_type.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    private void clearDataLists() {
        if (malehorizontalListBuilding_pv != null) malehorizontalListBuilding_pv.clear();
        if (femalehorizontalListBuilding_pv != null) femalehorizontalListBuilding_pv.clear();
        if (drinking_water_imagehorizontalListBuilding_pv != null) drinking_water_imagehorizontalListBuilding_pv.clear();
        if (fire_fight_imagehorizontalListBuilding_pv != null) fire_fight_imagehorizontalListBuilding_pv.clear();
        if (cctvhorizontalListBuilding_pv != null) cctvhorizontalListBuilding_pv.clear();
        if (internet_spinner_imagehorizontalListBuilding_pv != null) internet_spinner_imagehorizontalListBuilding_pv.clear();
        if (power_back_imagehorizontalListBuilding_pv != null) power_back_imagehorizontalListBuilding_pv.clear();
        if (availhorizontalListBuilding_pv != null) availhorizontalListBuilding_pv.clear();
        if (reception_imagehorizontalListBuilding_pv != null) reception_imagehorizontalListBuilding_pv.clear();
        if (malehorizontalListBuilding != null) malehorizontalListBuilding.clear();
        if (femalehorizontalListBuilding != null) femalehorizontalListBuilding.clear();
        if (cctvhorizontalListBuilding != null) cctvhorizontalListBuilding.clear();
        if (receptionhorizontalListBuilding != null) receptionhorizontalListBuilding.clear();
        if (drinkingWaterhorizontalListBuilding != null) drinkingWaterhorizontalListBuilding.clear();
        if (firefighthorizontalListBuilding != null) firefighthorizontalListBuilding.clear();
        if (powerhorizontalListBuilding != null) powerhorizontalListBuilding.clear();
        if (internet_spinner_imagehorizontalListBuilding != null) internet_spinner_imagehorizontalListBuilding.clear();
        if (availhorizontalListBuilding != null) availhorizontalListBuilding.clear();
        if (horizontalListBuilding != null) horizontalListBuilding.clear();
    }


    private void getTrainingCenterDetail() {
        if (isRequestInProgress) return;
        isRequestInProgress = true;

        loader_layout.setVisibility(View.VISIBLE);
        final long startTime = System.currentTimeMillis();
        final String requestTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", java.util.Locale.getDefault()).format(new java.util.Date());
        Log.e("PERFORMANCE_LOG", "Request Sent at: " + requestTime + " to " + CommonUrl.VIEW_TRAINING_INFRASTRUCTURE_Detail);

        RequestQueue queue = MyApplication.getInstance().getRequestQueue();
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.VIEW_TRAINING_INFRASTRUCTURE_Detail, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                long endTime = System.currentTimeMillis();
                String responseTimeStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", java.util.Locale.getDefault()).format(new java.util.Date());
                Log.e("PERFORMANCE_LOG", "Response Received at: " + responseTimeStr);
                Log.e("PERFORMANCE_LOG", "Total Time Taken (Request to Response): " + (endTime - startTime) + " ms (" + (endTime - startTime) / 1000.0 + " seconds)");
                isRequestInProgress = false;
                try {
                    // Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        clearDataLists();
                        JSONObject jsonObjects = ja.getJSONObject("data");
                        isSubmitted = jsonObjects.getInt("isSubmitted");
                        JSONObject jsonObject = jsonObjects.getJSONObject("profile");
                        infra_id = jsonObject.getString("id");
                        editTrainingCenterName.setText(jsonObject.getString("TotalInfraArea"));
                        training_hours.setText(jsonObject.getString("trainingHourPerDay"));
                        working_hours.setText(jsonObject.getString("workingHourPerDay"));
                        no_of_classw.setText(jsonObject.getString("classroomNo"));
                        lab_no.setText(jsonObject.getString("labNo"));
                        female_washroom.setText(jsonObject.getString("femaleWashroom"));
                        male_washroom.setText(jsonObject.getString("maleWashroom"));
                        computer_systems_name.setText("");
                        lcd_name.setText("");
                        verify.setText(jsonObject.getString("receptionarea"));
                        no_of_students.setText(jsonObject.getString("studentRatio"));
                        maximum_batch.setText(jsonObject.getString("batchProposed"));
                        total_batch.setText(jsonObject.getString("batchProposedPerAnnum"));
                        batch_size.setText(jsonObject.getString("batchSize"));
                        drinking_water.setText(jsonObject.getString("waterCooler"));
                        verify.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        verify.setEnabled(false);
                        if (jsonObject.getString("firstAidkit").equalsIgnoreCase("Yes")) {
                            first_aid_kit.setSelection(1);
                        } else if (jsonObject.getString("firstAidkit").equalsIgnoreCase("No")) {
                            first_aid_kit.setSelection(2);
                        } else {
                            first_aid_kit.setSelection(0);
                        }
                        if (jsonObject.getString("firefight").equalsIgnoreCase("Yes")) {
                            fire_fight.setSelection(1);
                        } else if (jsonObject.getString("firefight").equalsIgnoreCase("No")) {
                            fire_fight.setSelection(2);
                        } else {
                            fire_fight.setSelection(0);
                        }
                        fire_fight.setEnabled(false);
                        if (jsonObject.getString("internet").equalsIgnoreCase("Yes")) {
                            internet_spinner.setSelection(1);
                            internet_spinner.setEnabled(false);
                            internet_spinner.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        } else if (jsonObject.getString("internet").equalsIgnoreCase("No")) {
                            internet_spinner.setSelection(2);
                        } else {
                            internet_spinner.setSelection(0);
                        }
                        internet_spinner.setEnabled(false);

                        if (jsonObject.getString("powerBackup").equalsIgnoreCase("Yes")) {
                            power_back.setSelection(1);
                            power_back.setEnabled(false);
                            power_back.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        } else if (jsonObject.getString("powerBackup").equalsIgnoreCase("No")) {
                            power_back.setSelection(2);
                        } else {
                            power_back.setSelection(0);
                        }
                        if (jsonObject.getString("trainerQualification").equalsIgnoreCase("Yes")) {
                            Spinner_qualification.setSelection(1);
                        } else if (jsonObject.getString("trainerQualification").equalsIgnoreCase("No")) {
                            Spinner_qualification.setSelection(2);
                        } else {
                            Spinner_qualification.setSelection(0);
                        }
                        if (jsonObject.getString("rampLift").equalsIgnoreCase("Yes")) {
                            availability_of_ramps.setSelection(1);
                            availability_of_ramps.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        } else if (jsonObject.getString("rampLift").equalsIgnoreCase("No")) {
                            availability_of_ramps.setSelection(2);
                        } else {
                            availability_of_ramps.setSelection(0);
                        }
                        availability_of_ramps.setEnabled(false);

                        cctv.setText(jsonObject.getString("ccTv"));
                        no_adhar.setText(jsonObject.getString("aebasMachine"));







                        JSONArray json_building_doc = jsonObjects.getJSONArray("malewashroom_verified_image");
                        for (int j = 0; j < json_building_doc.length(); j++) {

                            JSONObject imageObj = json_building_doc.getJSONObject(j);
                            String Image_Path = CommonUrl.IMAGE_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                            Log.e("Building Image", "" + Image_Path);
                            ImageModel imageModel = new ImageModel();
                            imageModel.setId(imageObj.getString("id"));
                            if (imageObj.getString("image_name").equalsIgnoreCase("")) {
                                imageModel.setImagePath("");
                            } else {
                                imageModel.setImagePath(Image_Path);
                            }
                            malehorizontalListBuilding_pv.add(imageModel);
                        }
                        malehorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), malehorizontalListBuilding_pv, "Delete", "malewashroom", isSubmitted);
                        male_horizontal_recycler_view_pv.setAdapter(malehorizontalgetAdapters);
                        malehorizontalgetAdapters.notifyDataSetChanged();

                        JSONArray json_building_doc_female = jsonObjects.getJSONArray("femalewashroom_verified_image");
                        if (json_building_doc_female.length() != 0) {
                            for (int j = 0; j < json_building_doc_female.length(); j++) {

                                JSONObject imageObj = json_building_doc_female.getJSONObject(j);
                                String Image_Path = CommonUrl.IMAGE_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                                Log.e("Building Image", "" + Image_Path);
                                ImageModel imageModel = new ImageModel();
                                imageModel.setId(imageObj.getString("id"));
                                if (imageObj.getString("image_name").equalsIgnoreCase("")) {
                                    imageModel.setImagePath("");
                                } else {
                                    imageModel.setImagePath(Image_Path);
                                }
                                femalehorizontalListBuilding_pv.add(imageModel);
                                female_washroom_info_pv.setText(imageObj.getString("comments"));


                                if (female_washroom_info_pv.getText().length() > 0) {

                                    female_washroom_info_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                } else {

                                }

                            }
                        }
                        femalehorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), femalehorizontalListBuilding_pv, "Delete", IMAGE_TYPE_FEMALE, isSubmitted);
                        female_horizontal_recycler_view_pv.setAdapter(femalehorizontalgetAdapters);
                        femalehorizontalgetAdapters.notifyDataSetChanged();

                        JSONArray json_building_doc_drinking = jsonObjects.getJSONArray("drinkingwater_verified_image");
                        for (int j = 0; j < json_building_doc_drinking.length(); j++) {

                            JSONObject imageObj = json_building_doc_drinking.getJSONObject(j);
                            String Image_Path = CommonUrl.IMAGE_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                            Log.e("Building Image", "" + Image_Path);
                            ImageModel imageModel = new ImageModel();
                            imageModel.setId(imageObj.getString("id"));
                            if (imageObj.getString("image_name").equalsIgnoreCase("")) {
                                imageModel.setImagePath("");
                            } else {
                                imageModel.setImagePath(Image_Path);
                            }
                            drinking_water_imagehorizontalListBuilding_pv.add(imageModel);


                        }
                        drinking_waterhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), drinking_water_imagehorizontalListBuilding_pv, "Delete", "drinkingwater", isSubmitted);
                        drinking_water_horizontal_recycler_view_pv.setAdapter(drinking_waterhorizontalgetAdapters);
                        drinking_waterhorizontalgetAdapters.notifyDataSetChanged();

                        JSONArray json_building_doc_fire = jsonObjects.getJSONArray("firefighting_verified_image");
                        for (int j = 0; j < json_building_doc_fire.length(); j++) {

                            JSONObject imageObj = json_building_doc_fire.getJSONObject(j);
                            String Image_Path = CommonUrl.IMAGE_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                            Log.e("Building Image", "" + Image_Path);
                            ImageModel imageModel = new ImageModel();
                            imageModel.setId(imageObj.getString("id"));
                            if (imageObj.getString("image_name").equalsIgnoreCase("")) {
                                imageModel.setImagePath("");
                            } else {
                                imageModel.setImagePath(Image_Path);
                            }
                            fire_fight_imagehorizontalListBuilding_pv.add(imageModel);


                        }
                        fire_fighthorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), fire_fight_imagehorizontalListBuilding_pv, "Delete", "firefighting", isSubmitted);
                        fire_fight_horizontal_recycler_view_pv.setAdapter(fire_fighthorizontalgetAdapters);
                        fire_fighthorizontalgetAdapters.notifyDataSetChanged();

                        JSONArray json_building_doc_cctv = jsonObjects.getJSONArray("totalcctv_verified_image");
                        for (int j = 0; j < json_building_doc_cctv.length(); j++) {

                            JSONObject imageObj = json_building_doc_cctv.getJSONObject(j);
                            String Image_Path = CommonUrl.IMAGE_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                            Log.e("Building Image", "" + Image_Path);
                            ImageModel imageModel = new ImageModel();
                            imageModel.setId(imageObj.getString("id"));
                            if (imageObj.getString("image_name").equalsIgnoreCase("")) {
                                imageModel.setImagePath("");
                            } else {
                                imageModel.setImagePath(Image_Path);
                            }
                            cctvhorizontalListBuilding_pv.add(imageModel);


                        }
                        cctvhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), cctvhorizontalListBuilding_pv, "Delete", "totalcctv", isSubmitted);
                        cctv_horizontal_recycler_view_pv.setAdapter(cctvhorizontalgetAdapters);
                        cctvhorizontalgetAdapters.notifyDataSetChanged();

                        JSONArray json_building_doc_internet = jsonObjects.getJSONArray("internetconnectivity_verified_image");
                        for (int j = 0; j < json_building_doc_internet.length(); j++) {

                            JSONObject imageObj = json_building_doc_internet.getJSONObject(j);
                            String Image_Path = CommonUrl.IMAGE_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                            Log.e("Building Image", "" + Image_Path);
                            ImageModel imageModel = new ImageModel();
                            imageModel.setId(imageObj.getString("id"));
                            if (imageObj.getString("image_name").equalsIgnoreCase("")) {
                                imageModel.setImagePath("");
                            } else {
                                imageModel.setImagePath(Image_Path);
                            }
                            internet_spinner_imagehorizontalListBuilding_pv.add(imageModel);


                        }
                        internet_spinnerhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), internet_spinner_imagehorizontalListBuilding_pv, "Delete", "internetconnectivity", isSubmitted);
                        internet_spinner_horizontal_recycler_view_pv.setAdapter(internet_spinnerhorizontalgetAdapters);
                        internet_spinnerhorizontalgetAdapters.notifyDataSetChanged();

                        JSONArray json_building_doc_power = jsonObjects.getJSONArray("powerbackup_verified_image");
                        for (int j = 0; j < json_building_doc_power.length(); j++) {

                            JSONObject imageObj = json_building_doc_power.getJSONObject(j);
                            String Image_Path = CommonUrl.IMAGE_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                            Log.e("Building Image", "" + Image_Path);
                            ImageModel imageModel = new ImageModel();
                            imageModel.setId(imageObj.getString("id"));
                            if (imageObj.getString("image_name").equalsIgnoreCase("")) {
                                imageModel.setImagePath("");
                            } else {
                                imageModel.setImagePath(Image_Path);
                            }
                            power_back_imagehorizontalListBuilding_pv.add(imageModel);


                        }
                        power_backhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), power_back_imagehorizontalListBuilding_pv, "Delete", "powerbackup", isSubmitted);
                        power_back_horizontal_recycler_view_pv.setAdapter(power_backhorizontalgetAdapters);
                        power_backhorizontalgetAdapters.notifyDataSetChanged();
                        JSONArray json_building_doc_avail = jsonObjects.getJSONArray("divang_verified_image");
                        for (int j = 0; j < json_building_doc_avail.length(); j++) {

                            JSONObject imageObj = json_building_doc_avail.getJSONObject(j);
                            String Image_Path = CommonUrl.IMAGE_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                            Log.e("Building Image", "" + Image_Path);
                            ImageModel imageModel = new ImageModel();
                            imageModel.setId(imageObj.getString("id"));
                            if (imageObj.getString("image_name").equalsIgnoreCase("")) {
                                imageModel.setImagePath("");
                            } else {
                                imageModel.setImagePath(Image_Path);
                            }
                            availhorizontalListBuilding_pv.add(imageModel);


                            if (imageObj.getString("comments").equalsIgnoreCase("Yes")) {
                                availability_of_ramps_info_pv.setSelection(1);
                                availability_of_ramps_info_pv.setEnabled(false);
                            } else if (imageObj.getString("comments").equalsIgnoreCase("No")) {
                                availability_of_ramps_info_pv.setSelection(2);
                            } else {
                                availability_of_ramps_info_pv.setSelection(0);
                            }


                        }
                        availhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), availhorizontalListBuilding_pv, "Delete", "divang", isSubmitted);
                        availability_horizontal_recycler_view_pv.setAdapter(availhorizontalgetAdapters);
                        availhorizontalgetAdapters.notifyDataSetChanged();

                        JSONArray json_building_doc_reception = jsonObjects.getJSONArray("receptionarea_verified_image");
                        for (int j = 0; j < json_building_doc_reception.length(); j++) {

                            JSONObject imageObj = json_building_doc_reception.getJSONObject(j);
                            String Image_Path = CommonUrl.IMAGE_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                            Log.e("Building Image", "" + Image_Path);
                            ImageModel imageModel = new ImageModel();
                            imageModel.setId(imageObj.getString("id"));
                            if (imageObj.getString("image_name").equalsIgnoreCase("")) {
                                imageModel.setImagePath("");
                            } else {
                                imageModel.setImagePath(Image_Path);
                            }

                            reception_imagehorizontalListBuilding_pv.add(imageModel);


                        }
                        receptionhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), reception_imagehorizontalListBuilding_pv, "Delete", "receptionarea", isSubmitted);
                        reception_horizontal_recycler_view_pv.setAdapter(receptionhorizontalgetAdapters);
                        receptionhorizontalgetAdapters.notifyDataSetChanged();

                        try {
                            JSONArray jsonarray_male = jsonObjects.getJSONArray("malewashroom_image");
                            for (int k = 0; k < jsonarray_male.length(); k++) {
                                JSONObject json_male = jsonarray_male.getJSONObject(k);
                                String image_path_male = CommonUrl.IMAGE_URL + "/" + json_male.getString("image_url") + json_male.getString("image");
                                malehorizontalListBuilding.add(image_path_male);
                                IMAGE_TYPE_MALE = json_male.getString("type");
                                IMAGE_PATH_MALE = json_male.getString("image_url");

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            JSONArray jsonarray_female = jsonObjects.getJSONArray("femalewashroom_image");
                            for (int k = 0; k < jsonarray_female.length(); k++) {
                                JSONObject json_female = jsonarray_female.getJSONObject(k);
                                String image_path_female = CommonUrl.IMAGE_URL + "/" + json_female.getString("image_url") + json_female.getString("image");
                                femalehorizontalListBuilding.add(image_path_female);
                                IMAGE_TYPE_FEMALE = json_female.getString("type");
                                IMAGE_PATH_FEMALE = json_female.getString("image_url");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            JSONArray jsonarray_cctv = jsonObjects.getJSONArray("totalcctv_image");
                            for (int k = 0; k < jsonarray_cctv.length(); k++) {
                                JSONObject json_cctv = jsonarray_cctv.getJSONObject(k);
                                String image_path_cctv = CommonUrl.IMAGE_URL + "/" + json_cctv.getString("image_url") + json_cctv.getString("image");
                                cctvhorizontalListBuilding.add(image_path_cctv);
                                IMAGE_TYPE_CCTV = json_cctv.getString("type");
                                IMAGE_PATH_CCTV = json_cctv.getString("image_url");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            JSONArray jsonarray_cctv = jsonObjects.getJSONArray("receptionarea_image");
                            for (int k = 0; k < jsonarray_cctv.length(); k++) {
                                JSONObject json_reception = jsonarray_cctv.getJSONObject(k);
                                String image_path_reception = CommonUrl.IMAGE_URL + "/" + json_reception.getString("image_url") + json_reception.getString("image");
                                receptionhorizontalListBuilding.add(image_path_reception);
                                IMAGE_TYPE_RECEPTION = json_reception.getString("type");
                                IMAGE_PATH_RECEPTION = json_reception.getString("image_url");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            JSONArray jsonarray_cctv = jsonObjects.getJSONArray("drinkingwater_image");
                            for (int k = 0; k < jsonarray_cctv.length(); k++) {
                                JSONObject json_reception = jsonarray_cctv.getJSONObject(k);
                                String image_path_reception = CommonUrl.IMAGE_URL + "/" + json_reception.getString("image_url") + json_reception.getString("image");
                                drinkingWaterhorizontalListBuilding.add(image_path_reception);
                                IMAGE_TYPE_DRINKING_WATER = json_reception.getString("type");
                                IMAGE_PATH_DRINKING_WATER = json_reception.getString("image_url");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        try {
                            JSONArray jsonarray_cctv = jsonObjects.getJSONArray("firefighting_image");
                            for (int k = 0; k < jsonarray_cctv.length(); k++) {
                                JSONObject json_reception = jsonarray_cctv.getJSONObject(k);
                                String image_path_reception = CommonUrl.IMAGE_URL + "/" + json_reception.getString("image_url") + json_reception.getString("image");
                                firefighthorizontalListBuilding.add(image_path_reception);
                                IMAGE_TYPE_FIRE_FIGHT = json_reception.getString("type");
                                IMAGE_PATH_FIRE_FIGHT = json_reception.getString("image_url");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            JSONArray jsonarray_cctv = jsonObjects.getJSONArray("powerbackup_image");
                            for (int k = 0; k < jsonarray_cctv.length(); k++) {
                                JSONObject json_reception = jsonarray_cctv.getJSONObject(k);
                                String image_path_reception = CommonUrl.IMAGE_URL + "/" + json_reception.getString("image_url") + json_reception.getString("image");
                                powerhorizontalListBuilding.add(image_path_reception);
                                IMAGE_TYPE_POWER = json_reception.getString("type");
                                IMAGE_PATH_POWER = json_reception.getString("image_url");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        try {
                            JSONArray jsonarray_cctv = jsonObjects.getJSONArray("internetconnectivity");
                            for (int k = 0; k < jsonarray_cctv.length(); k++) {
                                JSONObject json_reception = jsonarray_cctv.getJSONObject(k);
                                String image_path_reception = CommonUrl.IMAGE_URL + "/" + json_reception.getString("image_url") + json_reception.getString("image");
                                internet_spinner_imagehorizontalListBuilding.add(image_path_reception);
                                IMAGE_TYPE_INTERNET = json_reception.getString("type");
                                IMAGE_PATH_INTERNET = json_reception.getString("image_url");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            JSONArray jsonarray_cctv = jsonObjects.getJSONArray("divang_image");
                            for (int k = 0; k < jsonarray_cctv.length(); k++) {
                                JSONObject json_reception = jsonarray_cctv.getJSONObject(k);
                                String image_path_reception = CommonUrl.IMAGE_URL + "/" + json_reception.getString("image_url") + json_reception.getString("image");
                                availhorizontalListBuilding.add(image_path_reception);
                                IMAGE_TYPE_AVAIL = json_reception.getString("type");
                                IMAGE_PATH_AVAIL = json_reception.getString("image_url");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            JSONObject json_decision_contact = jsonObjects.getJSONObject("DecisionDetail");
                            String decision_detail_contact = json_decision_contact.getString("decision");
                            String remarks_detail_contact = json_decision_contact.getString("remarks");

                            remarks.setText("" + remarks_detail_contact);

                            for (int k = 0; k < decision_making.getCount(); k++) {
                                if (decision_making.getItemAtPosition(k).toString().equalsIgnoreCase(decision_detail_contact)) {
                                    decision_making.setSelection(k);
                                }
                            }


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        areahorizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), horizontalListBuilding);
                        area_horizontal_recycler_view.setAdapter(areahorizontalgetAdapters);
                        areahorizontalgetAdapters.notifyDataSetChanged();
                        powerhorizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), powerhorizontalListBuilding);
                        power_back_horizontal_recycler_view.setAdapter(powerhorizontalgetAdapters);
                        powerhorizontalgetAdapters.notifyDataSetChanged();
                        firefighthorizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), firefighthorizontalListBuilding);
                        fire_fight_horizontal_recycler_view.setAdapter(firefighthorizontalgetAdapters);
                        firefighthorizontalgetAdapters.notifyDataSetChanged();
                        internet_spinnerhorizontalgetAdapterss = new HorizontalImageListAdapter(getActivity(), internet_spinner_imagehorizontalListBuilding);
                        internet_spinner_horizontal_recycler_view.setAdapter(internet_spinnerhorizontalgetAdapterss);
                        internet_spinnerhorizontalgetAdapterss.notifyDataSetChanged();
                        drinkingWaterhorizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), drinkingWaterhorizontalListBuilding);
                        drinking_water_horizontal_recycler_view.setAdapter(drinkingWaterhorizontalgetAdapters);
                        drinkingWaterhorizontalgetAdapters.notifyDataSetChanged();
                        femalehorizontalgetAdapterss = new HorizontalImageListAdapter(getActivity(), femalehorizontalListBuilding);
                        female_horizontal_recycler_view.setAdapter(femalehorizontalgetAdapterss);
                        femalehorizontalgetAdapterss.notifyDataSetChanged();
                        malehorizontalgetAdapterss = new HorizontalImageListAdapter(getActivity(), malehorizontalListBuilding);
                        male_horizontal_recycler_view.setAdapter(malehorizontalgetAdapterss);
                        malehorizontalgetAdapterss.notifyDataSetChanged();
                        receptionhorizontalgetAdapterss = new HorizontalImageListAdapter(getActivity(), receptionhorizontalListBuilding);
                        reception_horizontal_recycler_view.setAdapter(receptionhorizontalgetAdapterss);
                        receptionhorizontalgetAdapterss.notifyDataSetChanged();
                        cctvhorizontalgetAdapterss = new HorizontalImageListAdapter(getActivity(), cctvhorizontalListBuilding);
                        cctv_horizontal_recycler_view.setAdapter(cctvhorizontalgetAdapterss);
                        cctvhorizontalgetAdapterss.notifyDataSetChanged();
                        availhorizontalgetAdapterss = new HorizontalImageListAdapter(getActivity(), availhorizontalListBuilding);
                        availability_horizontal_recycler_view.setAdapter(availhorizontalgetAdapterss);
                        availhorizontalgetAdapterss.notifyDataSetChanged();

                        editTrainingCenterName.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        training_hours.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        working_hours.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        no_of_classw.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        lab_no.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        female_washroom.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        lcd_name.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        computer_systems_name.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        male_washroom.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        drinking_water.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        no_adhar.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        cctv.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        no_of_students.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        maximum_batch.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        total_batch.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        batch_size.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        first_aid_layout.setBackgroundColor(Color.parseColor("#D3D3D3"));

                        editTrainingCenterName.setEnabled(false);
                        training_hours.setEnabled(false);
                        working_hours.setEnabled(false);
                        no_of_classw.setEnabled(false);
                        first_aid_layout.setEnabled(false);
                        lab_no.setEnabled(false);
                        female_washroom.setEnabled(false);
                        lcd_name.setEnabled(false);
                        computer_systems_name.setEnabled(false);
                        male_washroom.setEnabled(false);
                        drinking_water.setEnabled(false);
                        no_adhar.setEnabled(false);
                        cctv.setEnabled(false);
                        no_of_students.setEnabled(false);
                        maximum_batch.setEnabled(false);
                        total_batch.setEnabled(false);
                        batch_size.setEnabled(false);
                        try {
                            JSONArray jsonArray = jsonObjects.optJSONArray("verified_data");
                            if (jsonArray != null) {
                                for (int k = 0; k < jsonArray.length(); k++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(k);

                                if (jsonObject1.getString("power_backup").equalsIgnoreCase("Yes")) {
                                    power_back_pv.setSelection(1);

                                } else if (jsonObject1.getString("power_backup").equalsIgnoreCase("No")) {
                                    power_back_pv.setSelection(2);
                                } else {
                                    power_back_pv.setSelection(0);
                                }


                                if (jsonObject1.getString("fire_fight").equalsIgnoreCase("Yes")) {
                                    fire_fight_pv.setSelection(1);

                                    fighting.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                } else if (jsonObject1.getString("fire_fight").equalsIgnoreCase("No")) {
                                    fire_fight_pv.setSelection(2);
                                } else {
                                    fire_fight_pv.setSelection(0);
                                }

                                if (jsonObject1.getString("internet_connectivity").equalsIgnoreCase("Yes")) {
                                    internet_spinner_pv.setSelection(1);

                                } else if (jsonObject1.getString("internet_connectivity").equalsIgnoreCase("No")) {
                                    internet_spinner_pv.setSelection(2);
                                } else {
                                    internet_spinner_pv.setSelection(0);
                                }


                                drinking_water_pv.setText(jsonObject1.getString("drinking_water"));

                                cctv_info_pv.setText(jsonObject1.getString("no_cctv"));

                                verify_pv.setText(jsonObject1.getString("reception_area"));

                                male_washroom_info_pv.setText(jsonObject1.getString("male_washroom"));

                                computer_systems_name_pv.setText(jsonObject1.getString("computer_systems"));

                                no_of_classw_pv.setText(jsonObject1.getString("no_of_classroom"));

                                lab_no_pv.setText(jsonObject1.getString("no_lab"));

                                if (jsonObject1.getString("first_aid_kit").equalsIgnoreCase("Yes")) {

                                    first_aid_kit_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                    first_aid_kit_pv.setSelection(1);
                                } else if (jsonObject1.getString("first_aid_kit").equalsIgnoreCase("No")) {

                                    first_aid_kit_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                    first_aid_kit_pv.setSelection(2);
                                } else {
                                    first_aid_kit_pv.setSelection(0);
                                }

                                no_adhar_pv.setText(jsonObject1.getString("adhar"));

                                female_washroom_info_pv.setText(jsonObject1.getString("female_washroom"));

                                lcd_name_pv.setText(jsonObject1.getString("lcd_projector"));
                            }
                        }
                    } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (isSubmitted != 0) {
                            verify_pv.setEnabled(false);
                            verify_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            power_back_pv.setEnabled(false);

                            internet_spinner_pv.setEnabled(false);

                            fire_fight_pv.setEnabled(false);

                            cctv_info_pv.setEnabled(false);
                            cctv_info_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            drinking_water_pv.setEnabled(false);
                            drinking_water_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            male_washroom_info_pv.setEnabled(false);
                            male_washroom_info_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            computer_systems_name_pv.setEnabled(false);
                            computer_systems_name_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            lcd_name_pv.setEnabled(false);
                            lcd_name_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            female_washroom_info_pv.setEnabled(false);
                            female_washroom_info_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            no_adhar_pv.setEnabled(false);
                            no_adhar_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            first_aid_kit_pv.setEnabled(false);

                            lab_no_pv.setEnabled(false);
                            lab_no_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            no_of_classw_pv.setEnabled(false);
                            no_of_classw_pv.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            isRemark = true;
                            remarks.setEnabled(false);
                            decision_making.setEnabled(false);
                            remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
                            decision_making.setBackgroundColor(Color.parseColor("#D3D3D3"));


                        } else {
                            verify_pv.setEnabled(true);
                            cctv_info_pv.setEnabled(true);
                            drinking_water_pv.setEnabled(true);
                            fire_fight_pv.setEnabled(true);
                            power_back_pv.setEnabled(true);
                            internet_spinner_pv.setEnabled(true);
                            male_washroom_info_pv.setEnabled(true);
                            computer_systems_name_pv.setEnabled(true);
                            lcd_name_pv.setEnabled(true);
                            female_washroom_info_pv.setEnabled(true);
                            no_adhar_pv.setEnabled(true);
                            first_aid_kit_pv.setEnabled(true);
                            lab_no_pv.setEnabled(true);
                            no_of_classw_pv.setEnabled(true);
                            isRemark = true;
                            remarks.setEnabled(true);
                            decision_making.setEnabled(true);

                        }


                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        Toast.makeText(getActivity(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                loader_layout.setVisibility(View.GONE);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                long endTime = System.currentTimeMillis();
                String responseTimeStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", java.util.Locale.getDefault()).format(new java.util.Date());
                Log.e("PERFORMANCE_LOG", "Error Received at: " + responseTimeStr);
                Log.e("PERFORMANCE_LOG", "Total Time Taken (Request to Error): " + (endTime - startTime) + " ms (" + (endTime - startTime) / 1000.0 + " seconds)");
                isRequestInProgress = false;
                MyProgressDialog.hideDialog();
                Utilities.handleVolleyError(getActivity(), error);
                // Utilities.showLog(error.toString());
                loader_layout.setVisibility(View.GONE);
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", getActivity() != null ? session.getDeviceId(getActivity()) : "");
                params.put("org_id", session.getORGID());
                params.put("centerid", session.getCenterID());
                Log.e("Verify_Infra", "" + params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(60000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void setVerificationData(JSONArray jArray) throws Exception {
        if (Common.getLocationPermission(getActivity())) {
            getLocation();
        }
        MyProgressDialog.showDialog(getActivity(), getString(R.string.saving_data));

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("ref_id", infra_id)
                .addFormDataPart("user_id", session.getUserID())
                .addFormDataPart("device_id", session.getDeviceId(getActivity()))
                .addFormDataPart("centerid", "" + session.getCenterID())
                .addFormDataPart("org_id", "" + session.getORGID())
                .addFormDataPart("Modulename", "Infra")
                .addFormDataPart("Latitude", "" + gpsTracker.getLatitude())
                .addFormDataPart("Longtitude", "" + gpsTracker.getLongitude())
                .addFormDataPart("infra_verify", jArray.toString())
                .build();


        Log.e("ref_id", "" + infra_id);
        Log.e("user_id", "" + session.getUserID());
        Log.e("centerid", "" + session.getCenterID());
        Log.e("org_id", "" + session.getORGID());
        Log.e("jArray.toString()", "" + jArray.toString());

        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(CommonUrl.VERIFICATION_INFRA)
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
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            try {
                                MyProgressDialog.hideDialog();
                                String resp = Utilities.cleanJson(response.body().string());
                                JSONObject jsonObject = new JSONObject(resp);
                                Log.e("RESPONSE Infra", "" + jsonObject.toString());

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
    }


    private void saveRuralData(final String image_type1, final String IMAGE_PATH, final String verify_Comments) throws Exception {
        if (Common.getLocationPermission(getActivity())) {
            getLocation();
        }
        try {
            MyProgressDialog.showDialog(getActivity(), getString(R.string.saving_data));
            File file = new File(realPath);
            String contentType = file.toURL().openConnection().getContentType();
            RequestBody fileBody = RequestBody.create(MediaType.parse(contentType), file);
            final String filename = "file_" + System.currentTimeMillis() / 1000L;
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("device_id", session.getDeviceId(getActivity()))
                    .addFormDataPart("verified_by", session.getUserID())
                    .addFormDataPart("pia_id", session.getORGID())
                    .addFormDataPart("tc_id", session.getCenterID())
                    .addFormDataPart("image_type", image_type1)
                    .addFormDataPart("image_path", IMAGE_PATH)
                    .addFormDataPart("Latitude", "" + gpsTracker.getLatitude())
                    .addFormDataPart("Longtitude", "" + gpsTracker.getLongitude())
                    .addFormDataPart("comments", verify_Comments)
                    .addFormDataPart("image_name", filename + ".jpg", fileBody)
                    .build();
            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(CommonUrl.UPLOAD_IMAGE)
                    .post(requestBody)

                    .build();
            Log.e("requestBody ", "" + requestBody.toString());
            Log.e("verified_by ", "" + session.getUserID());
            Log.e("pia_id ", "" + session.getORGID());
            Log.e("tc_id ", "" + session.getCenterID());
            Log.e("image_type ", "" + image_type1);
            Log.e("image_path ", "" + IMAGE_PATH);


            OkHttpClient okHttpClient = MyApplication.getOkHttpClient();


            okHttpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, final IOException e) {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            e.printStackTrace();
                            MyProgressDialog.hideDialog();
                            Log.e("ErrorMessage", "" + e.getMessage());

                            openSocketTimeoutDialog(getActivity(), image_type1, IMAGE_PATH, verify_Comments);


                        }
                    });
                }

                @Override
                public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                    final String resp = Utilities.cleanJson(response.body().string());
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Log.e("RESPONSE LIST IMAGE", "" + resp);
                            try {
                                try {
                                    JSONObject jsonObject = new JSONObject(resp);
                                    if (jsonObject.getString("status").equalsIgnoreCase("Data save successfully")) {
                                        Log.e("RESPONSE", "" + response.toString());
                                        image_id = jsonObject.getInt("image_id");
                                        if (image_type1.equalsIgnoreCase("drinkingwater")) {
                                            ImageModel imageModel = new ImageModel();
                                            imageModel.setId("" + image_id);
                                            imageModel.setImagePath(realPath);
                                            drinking_water_imagehorizontalListBuilding_pv.add(imageModel);
                                            drinking_waterhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), drinking_water_imagehorizontalListBuilding_pv, "Delete", "drinkingwater", isSubmitted);
                                            drinking_water_horizontal_recycler_view_pv.setAdapter(drinking_waterhorizontalgetAdapters);
                                            drinking_waterhorizontalgetAdapters.notifyDataSetChanged();
                                        } else if (image_type1.equalsIgnoreCase("receptionarea")) {
                                            ImageModel imageModel = new ImageModel();
                                            imageModel.setId("" + image_id);
                                            imageModel.setImagePath(realPath);
                                            reception_imagehorizontalListBuilding_pv.add(imageModel);
                                            receptionhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), reception_imagehorizontalListBuilding_pv, "Delete", "receptionarea", isSubmitted);
                                            reception_horizontal_recycler_view_pv.setAdapter(receptionhorizontalgetAdapters);
                                            receptionhorizontalgetAdapters.notifyDataSetChanged();
                                        } else if (image_type1.equalsIgnoreCase("firefighting")) {
                                            ImageModel imageModel = new ImageModel();
                                            imageModel.setId("" + image_id);
                                            imageModel.setImagePath(realPath);
                                            fire_fight_imagehorizontalListBuilding_pv.add(imageModel);
                                            fire_fighthorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), fire_fight_imagehorizontalListBuilding_pv, "Delete", "firefighting", isSubmitted);
                                            fire_fight_horizontal_recycler_view_pv.setAdapter(fire_fighthorizontalgetAdapters);
                                            fire_fighthorizontalgetAdapters.notifyDataSetChanged();
                                        } else if (image_type1.equalsIgnoreCase("powerbackup")) {
                                            ImageModel imageModel = new ImageModel();
                                            imageModel.setId("" + image_id);
                                            imageModel.setImagePath(realPath);
                                            power_back_imagehorizontalListBuilding_pv.add(imageModel);
                                            power_backhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), power_back_imagehorizontalListBuilding_pv, "Delete", "powerbackup", isSubmitted);
                                            power_back_horizontal_recycler_view_pv.setAdapter(power_backhorizontalgetAdapters);
                                            power_backhorizontalgetAdapters.notifyDataSetChanged();
                                        } else if (image_type1.equalsIgnoreCase("internetconnectivity")) {
                                            ImageModel imageModel = new ImageModel();
                                            imageModel.setId("" + image_id);
                                            imageModel.setImagePath(realPath);
                                            internet_spinner_imagehorizontalListBuilding_pv.add(imageModel);
                                            internet_spinnerhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), internet_spinner_imagehorizontalListBuilding_pv, "Delete", "internetconnectivity", isSubmitted);
                                            internet_spinner_horizontal_recycler_view_pv.setAdapter(internet_spinnerhorizontalgetAdapters);
                                            internet_spinnerhorizontalgetAdapters.notifyDataSetChanged();
                                        } else if (image_type1.equalsIgnoreCase("totalcctv")) {
                                            ImageModel imageModel = new ImageModel();
                                            imageModel.setId("" + image_id);
                                            imageModel.setImagePath(realPath);
                                            cctvhorizontalListBuilding_pv.add(imageModel);
                                            cctvhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), cctvhorizontalListBuilding_pv, "Delete", "totalcctv", isSubmitted);
                                            cctv_horizontal_recycler_view_pv.setAdapter(cctvhorizontalgetAdapters);
                                            cctvhorizontalgetAdapters.notifyDataSetChanged();
                                        } else if (image_type1.equalsIgnoreCase("divang")) {
                                            ImageModel imageModel = new ImageModel();
                                            imageModel.setId("" + image_id);
                                            imageModel.setImagePath(realPath);
                                            availhorizontalListBuilding_pv.add(imageModel);
                                            availhorizontalgetAdapters = new HorizontalVerifyImageListAdapter(getActivity(), availhorizontalListBuilding_pv, "Delete", "divang", isSubmitted);
                                            availability_horizontal_recycler_view_pv.setAdapter(availhorizontalgetAdapters);
                                            availhorizontalgetAdapters.notifyDataSetChanged();
                                        }
                                    } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                                        // Toast.makeText(getActivity(), jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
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

    public void openSocketTimeoutDialog(final Context context, final String image_type1, final String IMAGE_PATH, final String verify_Comments) {

        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Unable to upload, Kindly retry.");
        alertDialog.setIcon(R.mipmap.ic_launcher);


        alertDialog.setPositiveButton("Retry", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                if (ConnectivityReceiver.isConnected()) {

                    try {
                        saveRuralData(image_type1, IMAGE_PATH, verify_Comments);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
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


    private boolean getLocation() {
        gpsTracker = new GPSTracker(getActivity());
        if (gpsTracker.canGetLocation()) {
            return true;
        } else {

            gpsTracker.showSettingsAlert();
            return false;
        }
    }

    @Override
    public void onClick(View view) {
        int id = (view.getId());
        if (id == R.id.area_image) {
            if (isSubmitted == 0) {
                area_image.setTag(R.id.area_image);
                availability_of_ramps_image.setTag(0);
                male_washroom_image.setTag(0);
                fire_fight_image.setTag(0);
                female_washroom_image.setTag(0);
                cctv_image.setTag(0);
                openFileChooserDialog();
            }
         /*   ZoomFragment zoomFragment=new ZoomFragment();
            Bundle bundle=new Bundle();
            area_image.buildDrawingCache();
            Bitmap bmp= area_image.getDrawingCache();
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.PNG, 100, stream);
            byte[] byteArray = stream.toByteArray();
            bundle.putByteArray("ZOOMIMAGE",byteArray);
                zoomFragment.setArguments(bundle);
            FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
            transactions.replace(R.id.flContent, (Fragment) zoomFragment).addToBackStack("tag").commit();*/
        } else if (id == R.id.female_washroom_image) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(getActivity())) {
                    if (!female_washroom_info_pv.getText().toString().equalsIgnoreCase("")) {
                        try {
                            if (ConnectivityReceiver.isConnected()) {
                                area_image.setTag(0);
                                availability_of_ramps_image.setTag(0);
                                male_washroom_image.setTag(0);
                                female_washroom_image.setTag(R.id.female_washroom_image);
                                cctv_image.setTag(0);
                                reception_image.setTag(0);
                                drinking_water_image_infra.setTag(0);
                                fire_fight_image.setTag(0);
                                power_back_image.setTag(0);
                                internet_spinner_image.setTag(0);
                                openFileChooserDialog();
                            } else {
                                Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        Toast.makeText(getActivity(), "Please enter Female washroom verify data.", Toast.LENGTH_SHORT).show();
                    }

                /*ZoomFragment zoomFragment_femal=new ZoomFragment();
                Bundle bundle_female=new Bundle();
                female_washroom_image.buildDrawingCache();
                Bitmap bmp_female= female_washroom_image.getDrawingCache();
                ByteArrayOutputStream stream_female = new ByteArrayOutputStream();
                bmp_female.compress(Bitmap.CompressFormat.PNG, 100, stream_female);
                byte[] byteArray_female = stream_female.toByteArray();
                bundle_female.putByteArray("ZOOMIMAGE",byteArray_female);
                zoomFragment_femal.setArguments(bundle_female);
                FragmentTransaction transactions_female= getActivity().getSupportFragmentManager().beginTransaction();
                transactions_female.replace(R.id.flContent, (Fragment) zoomFragment_femal).addToBackStack("tag").commit();*/

                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (id == R.id.male_washroom_image) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(getActivity())) {
                    if (!male_washroom_info_pv.getText().toString().equalsIgnoreCase("")) {
                        try {
                            if (ConnectivityReceiver.isConnected()) {
                                area_image.setTag(0);
                                availability_of_ramps_image.setTag(0);
                                male_washroom_image.setTag(R.id.male_washroom_image);
                                female_washroom_image.setTag(0);
                                cctv_image.setTag(0);
                                reception_image.setTag(0);
                                drinking_water_image_infra.setTag(0);
                                fire_fight_image.setTag(0);
                                power_back_image.setTag(0);
                                internet_spinner_image.setTag(0);
                                openFileChooserDialog();
                            } else {
                                Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        Toast.makeText(getActivity(), "Please enter male washroom verify data.", Toast.LENGTH_SHORT).show();
                    }


               /* ZoomFragment zoomFragment_male=new ZoomFragment();
                Bundle bundle_male=new Bundle();
                male_washroom_image.buildDrawingCache();
                Bitmap bmp_male= male_washroom_image.getDrawingCache();
                ByteArrayOutputStream stream_male = new ByteArrayOutputStream();
                bmp_male.compress(Bitmap.CompressFormat.PNG, 100, stream_male);
                byte[] byteArray_male = stream_male.toByteArray();
                bundle_male.putByteArray("ZOOMIMAGE",byteArray_male);
                zoomFragment_male.setArguments(bundle_male);
                FragmentTransaction transactions_male = getActivity().getSupportFragmentManager().beginTransaction();
                transactions_male.replace(R.id.flContent, (Fragment) zoomFragment_male).addToBackStack("tag").commit();*/

                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (id == R.id.availability_of_ramps_image) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(getActivity())) {
                    if (!availability_of_ramps_info_pv.getSelectedItem().toString().equalsIgnoreCase("-Select-")) {
                        try {
                            if (ConnectivityReceiver.isConnected()) {
                                area_image.setTag(0);
                                availability_of_ramps_image.setTag(R.id.availability_of_ramps_image);
                                male_washroom_image.setTag(0);
                                female_washroom_image.setTag(0);
                                reception_image.setTag(0);
                                drinking_water_image_infra.setTag(0);
                                power_back_image.setTag(0);
                                internet_spinner_image.setTag(0);
                                fire_fight_image.setTag(0);
                                cctv_image.setTag(0);
                                openFileChooserDialog();
                            } else {
                                Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        Toast.makeText(getActivity(), "Please select Availability of Ramps, Lifts and Toilets For DIVYANG People  verify data.", Toast.LENGTH_SHORT).show();
                    }

               /* ZoomFragment zoomFragment_availability=new ZoomFragment();
                Bundle bundle_avail=new Bundle();
                availability_of_ramps_image.buildDrawingCache();
                Bitmap bmp_avail= availability_of_ramps_image.getDrawingCache();
                ByteArrayOutputStream stream_avail = new ByteArrayOutputStream();
                bmp_avail.compress(Bitmap.CompressFormat.PNG, 100, stream_avail);
                byte[] byteArray_avail = stream_avail.toByteArray();
                bundle_avail.putByteArray("ZOOMIMAGE",byteArray_avail);
                zoomFragment_availability.setArguments(bundle_avail);
                FragmentTransaction transactions_avail = getActivity().getSupportFragmentManager().beginTransaction();
                transactions_avail.replace(R.id.flContent, (Fragment) zoomFragment_availability).addToBackStack("tag").commit();*/

                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (id == R.id.cctv_image) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(getActivity())) {
                    if (!cctv_info_pv.getText().toString().equalsIgnoreCase("")) {
                        try {
                            if (ConnectivityReceiver.isConnected()) {
                                area_image.setTag(0);
                                availability_of_ramps_image.setTag(0);
                                male_washroom_image.setTag(0);
                                female_washroom_image.setTag(0);
                                cctv_image.setTag(R.id.cctv_image);
                                reception_image.setTag(0);
                                reception_image.setTag(0);
                                drinking_water_image_infra.setTag(0);
                                power_back_image.setTag(0);
                                fire_fight_image.setTag(0);
                                internet_spinner_image.setTag(0);
                                openFileChooserDialog();
                            } else {
                                Toast.makeText(getActivity(), "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        Toast.makeText(getActivity(), "Please enter CCTV verify data.", Toast.LENGTH_SHORT).show();
                    }

               /* ZoomFragment zoomFragment_cctv=new ZoomFragment();
                Bundle bundle_cctv=new Bundle();
                cctv_image.buildDrawingCache();
                Bitmap bmp_cctv= cctv_image.getDrawingCache();
                ByteArrayOutputStream stream_cctv = new ByteArrayOutputStream();
                bmp_cctv.compress(Bitmap.CompressFormat.PNG, 100, stream_cctv);
                byte[] byteArray_cctv = stream_cctv.toByteArray();
                bundle_cctv.putByteArray("ZOOMIMAGE",byteArray_cctv);
                zoomFragment_cctv.setArguments(bundle_cctv);
                FragmentTransaction transactions_cctv = getActivity().getSupportFragmentManager().beginTransaction();
                transactions_cctv.replace(R.id.flContent, (Fragment) zoomFragment_cctv).addToBackStack("tag").commit();*/

                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (id == R.id.reception_image) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(getActivity())) {
                    if (!verify_pv.getText().toString().equalsIgnoreCase("")) {
                        area_image.setTag(0);
                        availability_of_ramps_image.setTag(0);
                        male_washroom_image.setTag(0);
                        female_washroom_image.setTag(0);
                        cctv_image.setTag(0);

                        drinking_water_image_infra.setTag(0);
                        power_back_image.setTag(0);
                        fire_fight_image.setTag(0);
                        internet_spinner_image.setTag(0);
                        reception_image.setTag(R.id.reception_image);
                        openFileChooserDialog();
                    } else {
                        Toast.makeText(getActivity(), "Please enter reception area verify data.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (id == R.id.drinking_water_image_infra) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(getActivity())) {
                    if (!drinking_water_pv.getText().toString().equalsIgnoreCase("")) {
                        area_image.setTag(0);
                        availability_of_ramps_image.setTag(0);
                        male_washroom_image.setTag(0);
                        female_washroom_image.setTag(0);
                        cctv_image.setTag(0);
                        reception_image.setTag(0);
                        power_back_image.setTag(0);
                        fire_fight_image.setTag(0);
                        internet_spinner_image.setTag(0);
                        drinking_water_image_infra.setTag(R.id.drinking_water_image_infra);
                        openFileChooserDialog();
                    } else {
                        Toast.makeText(getActivity(), "Please enter drinking water verify data.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (id == R.id.power_back_image) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(getActivity())) {
                    if (power_back_pv.getSelectedItem().toString().equalsIgnoreCase("Yes")) {
                        area_image.setTag(0);
                        availability_of_ramps_image.setTag(0);
                        male_washroom_image.setTag(0);
                        female_washroom_image.setTag(0);
                        cctv_image.setTag(0);
                        reception_image.setTag(0);
                        drinking_water_image_infra.setTag(0);
                        internet_spinner_image.setTag(0);
                        fire_fight_image.setTag(0);
                        power_back_image.setTag(R.id.power_back_image);
                        openFileChooserDialog();
                    } else if (power_back_pv.getSelectedItem().toString().equalsIgnoreCase("No")) {
                        Toast.makeText(getActivity(), "Please select yes to get Power verify data.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getActivity(), "Please select Power verify data.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (id == R.id.internet_spinner_image) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(getActivity())) {
                    if (internet_spinner_pv.getSelectedItem().toString().equalsIgnoreCase("Yes")) {
                        area_image.setTag(0);
                        availability_of_ramps_image.setTag(0);
                        male_washroom_image.setTag(0);
                        female_washroom_image.setTag(0);
                        cctv_image.setTag(0);
                        reception_image.setTag(0);
                        drinking_water_image_infra.setTag(0);
                        power_back_image.setTag(0);
                        fire_fight_image.setTag(0);
                        internet_spinner_image.setTag(R.id.internet_spinner_image);
                        openFileChooserDialog();
                    } else if (internet_spinner_pv.getSelectedItem().toString().equalsIgnoreCase("No")) {
                        Toast.makeText(getActivity(), "Please select Yes to get internet availability verify data.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getActivity(), "Please select internet availability verify data.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (id == R.id.fire_fight_image) {
            if (isSubmitted == 0) {
                if (Common.isNetworkAvailable(getActivity())) {
                    if (fire_fight_pv.getSelectedItem().toString().equalsIgnoreCase("Yes")) {
                        area_image.setTag(0);
                        availability_of_ramps_image.setTag(0);
                        male_washroom_image.setTag(0);
                        female_washroom_image.setTag(0);
                        cctv_image.setTag(0);
                        reception_image.setTag(0);
                        drinking_water_image_infra.setTag(0);
                        power_back_image.setTag(0);
                        internet_spinner_image.setTag(0);
                        fire_fight_image.setTag(R.id.fire_fight_image);
                        openFileChooserDialog();
                    } else if (fire_fight_pv.getSelectedItem().toString().equalsIgnoreCase("No")) {
                        Toast.makeText(getActivity(), "Please select Yes to get Fire Fighting Equipment data.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getActivity(), "Please select  Fire Fighting Equipment data.", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        }

    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected) {
            getTrainingCenterDetail();
        }

    }


}
