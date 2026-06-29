package samarth.mot.com.Fragment;

import static samarth.mot.com.Model.CompressImage.compressImage;
import static samarth.mot.com.Model.CompressImage.getBitmapFromUri;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ContentValues;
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
import android.os.StrictMode;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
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

import okio.Buffer;
import samarth.mot.com.Activity.FullPdfActivity;
import samarth.mot.com.Activity.MyApplication;
import samarth.mot.com.Activity.TrainingCenter;
import samarth.mot.com.Activity.ZoomActivity;
import samarth.mot.com.Adapter.DistrictSpinnerAdapter;
import samarth.mot.com.Adapter.HorizontalAdapter;
import samarth.mot.com.Adapter.HorizontalImageListAdapter;
import samarth.mot.com.Adapter.StateSpinnerAdapter;
// import samarth.mot.com.BuildConfig;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.GPSTracker;
import samarth.mot.com.Common.MyProgressDialog;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.Utilities;
import samarth.mot.com.MainActivity;
import samarth.mot.com.Model.CompressImage;
import samarth.mot.com.Model.ConnectivityReceiver;
import samarth.mot.com.Model.SpinnerModel;
import samarth.mot.com.R;
import samarth.mot.com.TrainingCenterActivity;
import samarth.mot.com.databinding.TrainingCenterDetailsBinding;
import samarth.mot.com.helper.ImageUtils;
import samarth.mot.com.helper.RealPathUtil;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;




public class TrainingCenterDetailsTab extends Fragment implements View.OnClickListener, AdapterView.OnItemSelectedListener, ConnectivityReceiver.ConnectivityReceiverListener {
    View view;
    private static final String TAG = TrainingCenter.class.getSimpleName();
    private static final int REQUEST_CAMERA_SELFIE = 1001;
    private static final int REQUEST_CAMERA_PREMISES = 1002;
    private static final int REQUEST_CAMERA_APPAREL = 1003;
    private static final int REQUEST_CAMERA_OTHER = 1004;
    private static final int REQUEST_GALLERY = 1005;
    String  stateID = "", distictID = "",  stateName, distictName;
    LinearLayout linearlayoutMain, gone2, gone1, linearLayoutRural;
    ProgressDialog progress;
    GPSTracker gpsTracker;
    String IMAGE_TYPE, IMAGE_PATH_BUILDING, IMAGE_TYPE_BUILDING, IMAGE_PATH;
    private Bitmap mBitmap = null;
    private final CharSequence[] items = {"Take Photo"};
    private Uri selectedImageUri;
    TextView latLocationText;
    public static String realPath1;
    CircleImageView imageView;
    RadioGroup radioGroup;
    Button infraSubmit;
    Session session;
    String responseMessage = "";
    EditText remarks;
    EditText remarks2, co_mobnumber, co_email, co_name, contact_phone, contact_designation, contact_email, contact_name, editTrainingCenterName;

    EditText editPinCode, editAddressLineOne;

//    int scheme_id;

    private ImageView building_upload_pv, buttonChoose;
    Spinner spinnerState, spinnerDistrict;
    public static String localRealPath = "", realPath = "", decision = "-Select-", decision2, moduleName, subModuleName, decisionValue, remarksValue;
    ImageView imageOwner;
    int isSubmitted = 0;
    Button nextSecondTab, next;
    boolean isRemark = false;
    ArrayList<String> arrStateString = new ArrayList<>();
    private ArrayList<SpinnerModel> arrStateModel;
    StateSpinnerAdapter stateSpinnerAdapter;
    RecyclerView horizontal_recycler_view, horizontal_recycler_view_pv, horizontal_recycler_view_owner, horizontal_recycler_view_owner_pv;
    private HorizontalAdapter horizontalAdapter;
    private HorizontalAdapter horizontalAdapters;
    private HorizontalImageListAdapter horizontalAdaptersupload_pv, horizontalgetAdapters, horizontalAdaptersupload_owner_pv, horizontalAdaptersupload_owner;
    ArrayList<String> arrDistrictString = new ArrayList<>();
    private ArrayList<SpinnerModel> arrDistrictModel;
    DistrictSpinnerAdapter districtSpinnerAdapter;
    private ArrayList<Bitmap> horizontalList, horizontalListowner;
    private ArrayList<String> horizontalListBuildingowner_pv, horizontalListBuilding, horizontalListBuildingUpload, horizontalListBuildingowner;
    Spinner decision_making2, decision_makings;
    private LinearLayout linearSecond;
    RadioButton Private_Organization, Organization_Under_Ministry;
    LinearLayout district_spinner_layout, state_spinner_layout;
    RadioButton yes, no;
    RadioGroup update_coord;
    EditText center_name, center_designation, center_mobileumber;
    Button buttonClose;
    Dialog dialog;
    private long mLastClickTime;
    Button tc_not_found;
    ImageView imgSelfiImage;
    LinearLayout uploadSelfi;
    TrainingCenterDetailsBinding viewBinding;

    public TrainingCenterDetailsTab() {

    }

    public  TrainingCenterDetailsTab newInstance() {
        TrainingCenterDetailsTab fragment = new TrainingCenterDetailsTab();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        turnOnStrictMode();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        viewBinding = DataBindingUtil.inflate(
                inflater, R.layout.training_center_details, container, false);
        view = viewBinding.getRoot();


//        view = inflater.inflate(R.layout.training_center_details, container, false);


        progress = new ProgressDialog(getActivity());
        session = new Session(getActivity());
        viewBinding.buildingOwnershipLayout.setVisibility(View.GONE);


        if (Common.getLocationPermission(getActivity())) {
            getLocation();
        }

        textFieldValidation();

        infraSubmit.setOnClickListener(this);
        // building_upload.setOnClickListener(this);
        buttonChoose.setOnClickListener(this);
        uploadSelfi.setOnClickListener(this);
        viewBinding.apparelGarmentingPhotoSelect.setOnClickListener(this);
        viewBinding.premisesPhotoSelect.setOnClickListener(this);
        building_upload_pv.setOnClickListener(this);
        tc_not_found.setOnClickListener(this);
        nextSecondTab.setOnClickListener(this);
        next.setOnClickListener(this);
        // imageOwner.setOnClickListener(this);
        latLocationText.setText("Geo Location = " + "Latitude = " + gpsTracker.getLatitude() + "," + "Longitude = " + gpsTracker.getLongitude());

        update_coord.check(R.id.no);
        update_coord.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                Log.d("chk", "id" + checkedId);

                if (checkedId == R.id.yes) {
                    dialog = new Dialog(requireContext());
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setCancelable(true);
                    dialog.setContentView(R.layout.cordinator_update);
                    center_name = dialog.findViewById(R.id.center_name);
                    center_designation = dialog.findViewById(R.id.center_designation);
                    center_mobileumber = dialog.findViewById(R.id.center_mobileumber);
                    buttonClose = dialog.findViewById(R.id.update);
                    dialog.show();
                    center_designation.addTextChangedListener(new TextWatcher() {
                        @Override
                        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                        }

                        @Override
                        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                        }

                        @Override
                        public void afterTextChanged(Editable editable) {

                            if (!Common.isValidEmaillId(editable.toString())) {
                                center_designation.setError("Please enter valid email id.");
                            }


                        }
                    });
                    buttonClose.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            try {
                                if (center_name.getText().toString().equalsIgnoreCase("")) {
                                    center_name.setError("Please enter center coordinator name.");
                                } else if (center_designation.getText().toString().equalsIgnoreCase("")) {
                                    center_designation.setError("Please enter center coordinator email.");
                                } else if (!Common.isValidEmaillId(center_designation.getText().toString())) {
                                    center_designation.setError("Please enter valid center coordinator email id.");
                                } else if (center_mobileumber.getText().toString().equalsIgnoreCase("")) {
                                    center_mobileumber.setError("Please enter center coordinator mobile number.");
                                } else {
                                    // dialog.dismiss();
                                    setVerificationData(dialog);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }


                        }
                    });


                } else if (checkedId == R.id.no) {
                    // Toast.makeText(getActivity(), "No", Toast.LENGTH_SHORT).show();
                }

            }

        });


        if(TrainingCenterActivity.scheme_id==1)
            viewBinding.upskillingOptions.setVisibility(View.GONE);
        else
            viewBinding.upskillingOptions.setVisibility(View.VISIBLE);




        viewBinding.premises.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                if(i==R.id.premises_yes)
                    viewBinding.premisesImageLayout.setVisibility(View.VISIBLE);
                else
                    viewBinding.premisesImageLayout.setVisibility(View.GONE);
            }
        });
        viewBinding.apparelGarmenting.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                if(i==R.id.apparel_garmenting_yes)
                    viewBinding.apparelGarmentingImageLayout.setVisibility(View.VISIBLE);
                else
                    viewBinding.apparelGarmentingImageLayout.setVisibility(View.GONE);
            }
        });


        viewBinding.premisesImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(viewBinding.premisesImage.getTag()==null)
                    return;

                Intent intent = new Intent(getActivity(), ZoomActivity.class);
                intent.putExtra("ZOOMIMAGE", viewBinding.premisesImage.getTag().toString());
                intent.putExtra("Course_name", "Premises of Factory");
                getActivity().startActivity(intent);
            }
        });
        viewBinding.apparelGarmentingImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(viewBinding.apparelGarmentingImage.getTag()==null)
                    return;

                Intent intent = new Intent(getActivity(), ZoomActivity.class);
                intent.putExtra("ZOOMIMAGE", viewBinding.apparelGarmentingImage.getTag().toString());
                intent.putExtra("Course_name", "Photo");
                getActivity().startActivity(intent);
            }
        });



        viewBinding.downloadLeaseAgreementDoc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Object tag=view.getTag();
                if(tag!=null && tag instanceof ArrayList) {
                    ArrayList<String> list = (ArrayList<String>) view.getTag();
                    showDocDialog(list);
                }
            }
        });
        viewBinding.downloadOwnershipLessorDoc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Object tag=view.getTag();
                if(tag!=null && tag instanceof ArrayList) {
                    ArrayList<String> list = (ArrayList<String>) view.getTag();
                    showDocDialog(list);
                }
            }
        });


        return view;
    }

    public void textFieldValidation() {
        linearLayoutRural = view.findViewById(R.id.rural);
        gone1 = view.findViewById(R.id.gome1);
        gone2 = view.findViewById(R.id.gone2);
        linearlayoutMain = view.findViewById(R.id.main);
        linearSecond = view.findViewById(R.id.second);
        nextSecondTab = view.findViewById(R.id.nextSecondTab);
        next = view.findViewById(R.id.next);
        tc_not_found = view.findViewById(R.id.tc_not_found);
        imageView = view.findViewById(R.id.imageView_Upload);
        buttonChoose = view.findViewById(R.id.buttonChoose);
        building_upload_pv =  view.findViewById(R.id.building_upload_pv);
        latLocationText = view.findViewById(R.id.current_location);
        editTrainingCenterName =  view.findViewById(R.id.training_center_name);
        contact_name = view.findViewById(R.id.contact_name);
        contact_email =  view.findViewById(R.id.contact_email);
        remarks =  view.findViewById(R.id.remarks1);
        remarks2 =  view.findViewById(R.id.remarks2);
        contact_designation =  view.findViewById(R.id.contact_designation);
        contact_phone = view.findViewById(R.id.contact_phone);
        co_name =  view.findViewById(R.id.co_name);
        co_email =  view.findViewById(R.id.co_email);
        co_mobnumber =  view.findViewById(R.id.co_mobnumber);
        editAddressLineOne =  view.findViewById(R.id.address_line_one);
        editPinCode =  view.findViewById(R.id.pin_code);
        radioGroup =  view.findViewById(R.id.radioGroup);
        spinnerState =  view.findViewById(R.id.state);
        state_spinner_layout =  view.findViewById(R.id.state_spinner_layout);
        district_spinner_layout =  view.findViewById(R.id.district_spinner_layout);
        spinnerDistrict =  view.findViewById(R.id.district);
        // imageBuilding = (ImageView) view.findViewById(R.id.building_image);
        Organization_Under_Ministry =  view.findViewById(R.id.Organization_Under_Ministry);
        Private_Organization =  view.findViewById(R.id.Private_Organization);

        imageOwner =  view.findViewById(R.id.owner);
        yes =  view.findViewById(R.id.yes);
        no =  view.findViewById(R.id.no);
        update_coord =  view.findViewById(R.id.update_coord);

        decision_makings =  view.findViewById(R.id.decision_makings);
        decision_making2 =  view.findViewById(R.id.decision_making2);
        remarks2 =  view.findViewById(R.id.remarks2);

        infraSubmit = view.findViewById(R.id.save_traininh_center);
        uploadSelfi = view.findViewById(R.id.uploadSelfi);
        imgSelfiImage = view.findViewById(R.id.selfi_image);
        imgSelfiImage.setImageResource(R.drawable.user);
        realPath="";
        arrStateModel = new ArrayList<>();
        arrDistrictModel = new ArrayList<>();


        stateSpinnerAdapter = new StateSpinnerAdapter(getActivity(), R.layout.sector_items, arrStateModel);
        districtSpinnerAdapter = new DistrictSpinnerAdapter(getActivity(), R.layout.sector_items, arrDistrictModel);
        horizontal_recycler_view =  view.findViewById(R.id.horizontal_recycler_view);
        horizontal_recycler_view_owner =  view.findViewById(R.id.horizontal_recycler_view_owner);
        horizontal_recycler_view_owner_pv =  view.findViewById(R.id.horizontal_recycler_view_owner_pv);
        horizontal_recycler_view_pv =  view.findViewById(R.id.horizontal_recycler_view_pv);

        horizontalList = new ArrayList<>();
        horizontalListowner = new ArrayList<>();
        horizontalListBuilding = new ArrayList<>();
        horizontalListBuildingowner = new ArrayList<>();
        horizontalListBuildingUpload = new ArrayList<>();
        horizontalListBuildingowner_pv = new ArrayList<>();

        horizontalAdapter = new HorizontalAdapter(horizontalList);
        horizontalAdapters = new HorizontalAdapter(horizontalListowner);
        linearLayoutRural.setVisibility(View.GONE);
        linearSecond.setVisibility(View.VISIBLE);

        LinearLayoutManager horizontalLayoutManager
                = new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false);


        LinearLayoutManager horizontalLayoutManagerOwner
                = new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false);
        LinearLayoutManager horizontalLayoutManagerPv
                = new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false);
        LinearLayoutManager horizontalLayoutManagerOwnerPv
                = new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false);
        horizontal_recycler_view.setLayoutManager(horizontalLayoutManager);
        horizontal_recycler_view_owner.setLayoutManager(horizontalLayoutManagerOwner);
        horizontal_recycler_view_pv.setLayoutManager(horizontalLayoutManagerPv);
        horizontal_recycler_view_owner_pv.setLayoutManager(horizontalLayoutManagerOwnerPv);

        linearlayoutMain.setOnTouchListener((view, ev) -> {
            hideKeyboard(view);
            return false;
        });


        imgSelfiImage.setOnClickListener(view -> {
            Intent intent = new Intent(getActivity(), ZoomActivity.class);
            intent.putExtra("ZOOMIMAGE", realPath);
            intent.putExtra("Course_name", session.getPVEName());
            getActivity().startActivity(intent);
        });

        if (ConnectivityReceiver.isConnected()) {
            setStateSpinner();
            spinnerClick();

            getTrainingCenterDetail();
        }


    }


    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.tc_not_found) {
            try {
                if (realPath.equalsIgnoreCase("")) {
                    Toast.makeText(getActivity(), "Please upload a photograph of yourself in front of the training centre premises", Toast.LENGTH_SHORT).show();
                } else {
                    TCnotFoundFinalReportsFragment finalreport = new TCnotFoundFinalReportsFragment();
                    FragmentTransaction finaltransactions = getActivity().getSupportFragmentManager().beginTransaction();
                    finaltransactions.replace(R.id.flContent, finalreport.newInstance()).addToBackStack("tag").commit();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (id == R.id.save_traininh_center) {
            Log.d("TrainingCenterTab", "Save & Next clicked. isRemark=" + isRemark + ", isSubmitted=" + isSubmitted + ", realPath=" + realPath);
            if (SystemClock.elapsedRealtime() - mLastClickTime < 1000) {
                Log.d("TrainingCenterTab", "Debounce: too fast");
                return;
            }
            mLastClickTime = SystemClock.elapsedRealtime();
            if (remarks.getText().toString().equalsIgnoreCase("")) {
                Log.d("TrainingCenterTab", "Validation failed: Remarks empty");
                Toast.makeText(getActivity(), "Please fill Remarks in Contact Person & Center Coordinator", Toast.LENGTH_SHORT).show();
            } else if (realPath.equalsIgnoreCase("")) {
                Log.d("TrainingCenterTab", "Validation failed: Photograph missing");
                Toast.makeText(getActivity(), "Please upload a photograph of yourself in front of the training centre premises", Toast.LENGTH_SHORT).show();
            } else {
                Log.d("TrainingCenterTab", "Validation passed, isRemark=" + isRemark);
                if (isRemark) {
                    if (ConnectivityReceiver.isConnected()) {
                        Log.d("TrainingCenterTab", "isRemark=true, moving to CourseFragment");
                        CourseFragment coursesDetailTab = new CourseFragment(1);
                        FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();

                    } else {
                        Log.d("TrainingCenterTab", "No internet");
                        Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (isSubmitted == 0) {
                        Log.d("TrainingCenterTab", "isSubmitted=0, calling saveRemarks");
                        moduleName = "Training Center";
                        subModuleName = "Training Center";
                        decisionValue = decision;
                        remarksValue = remarks.getText().toString();
                        saveRemarks(getActivity(), realPath, "0", moduleName, subModuleName, decisionValue, remarksValue, "Training Center");
                    } else {
                        Log.d("TrainingCenterTab", "isSubmitted!=0, moving to CourseFragment");
                        CourseFragment coursesDetailTab = new CourseFragment(1);
                        FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
                    }
                }

            }
        } else if (id == R.id.building_upload_pv) {
            building_upload_pv.setTag(R.id.building_upload_pv);
            buttonChoose.setTag(0);
            uploadSelfi.setTag(0);
            // building_upload.setTag(0);
            openFileChooserDialog(REQUEST_CAMERA_OTHER);
        } else if (id == R.id.nextSecondTab) {
            if (SystemClock.elapsedRealtime() - mLastClickTime < 1000) {
                return;
            }
            mLastClickTime = SystemClock.elapsedRealtime();

            if (remarks2.getText().toString().equalsIgnoreCase("")) {
                Toast.makeText(getActivity(), "Remarks in Training Center", Toast.LENGTH_SHORT).show();
            } else if (remarks.getText().toString().equalsIgnoreCase("")) {
                Toast.makeText(getActivity(), "Please fill Decision & Remarks in Contact Person & Care Coordinator", Toast.LENGTH_SHORT).show();
            } else if (realPath.equalsIgnoreCase("")) {
                Toast.makeText(getActivity(), "Please upload a photograph of yourself in front of the training centre premises", Toast.LENGTH_SHORT).show();
            } else {
                if (isSubmitted == 0) {
                    moduleName = "Training Center";
                    subModuleName = "Contact Person";
                    decisionValue = decision2;
                    remarksValue = remarks2.getText().toString();
                    saveRemarks(getActivity(), realPath, "0", moduleName, subModuleName, decisionValue, remarksValue, "Training Center");
                    gone2.setVisibility(View.VISIBLE);
                } else {
                    CourseFragment coursesDetailTab = new CourseFragment(1);
                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) coursesDetailTab.newInstance()).addToBackStack("tag").commit();
                }
            }
        } else if (id == R.id.next) {
            if (Common.isNetworkAvailable(getActivity())) {
                FragmentTransaction transactionss = getActivity().getSupportFragmentManager().beginTransaction();
                transactionss.replace(R.id.flContent, (Fragment) TrainingInfraStructureTab.newInstance()).addToBackStack("tag").commit();
            } else {
                Toast.makeText(getActivity(), "No Internet Connection", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.buttonChoose) {
            buttonChoose.setTag(R.id.buttonChoose);
            building_upload_pv.setTag(0);
            uploadSelfi.setTag(0);
            openFileChooserDialog(REQUEST_CAMERA_OTHER);
        } else if (id == R.id.uploadSelfi) {
            try {
                if (realPath.equalsIgnoreCase("")) {
                    uploadSelfi.setTag(R.id.uploadSelfi);
                    building_upload_pv.setTag(0);
                    openFileChooserDialog(REQUEST_CAMERA_SELFIE);
                } else {
                    if (!localRealPath.equalsIgnoreCase("")) {
                        uploadSelfi.setTag(R.id.uploadSelfi);
                        building_upload_pv.setTag(0);
                        openFileChooserDialog(REQUEST_CAMERA_SELFIE);
                    } else {
                        Toast.makeText(getActivity(), "Image already added.", Toast.LENGTH_SHORT).show();
                    }

                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (id == R.id.premises_photo_select) {
            try {
                openFileChooserDialog(REQUEST_CAMERA_PREMISES);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (id == R.id.apparel_garmenting_photo_select) {
            try {
                openFileChooserDialog(REQUEST_CAMERA_APPAREL);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void spinnerClick() {


        spinnerState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                stateID = arrStateModel.get(position).getSpinnerID();
                stateName = arrStateModel.get(position).getSpinnerName();


                setdistrictSpinner();


            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


        spinnerDistrict.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    distictID = arrDistrictModel.get(position).getSpinnerID();
                    distictName = arrDistrictModel.get(position).getSpinnerName();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        decision_makings.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {

                    decision = decision_makings.getSelectedItem().toString();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        decision_making2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {

                    decision2 = decision_making2.getSelectedItem().toString();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }


    private void setVerificationData(final Dialog dialog) {
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity(), SSLTrustHelper.getTrustAllStack());
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.UPDATE_TRAINING_CENTER_BYID,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        MyProgressDialog.hideDialog();
                        Log.e("Center REsult", "" + response);
                        JSONObject jsonObject = null;
                        try {
                            jsonObject = new JSONObject(response);


                            if (jsonObject.getString("status").equalsIgnoreCase("success")) {

                                Toast.makeText(getActivity(), jsonObject.getString("message"), Toast.LENGTH_SHORT).show();


                            } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                                // Toast.makeText(getActivity(), jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                            dialog.dismiss();
                            update_coord.check(R.id.no);


                            if (ConnectivityReceiver.isConnected()) {
                                try {
                                    setStateSpinner();
                                    spinnerClick();

                                    getTrainingCenterDetail();
                                } catch (OutOfMemoryError error) {
                                    error.printStackTrace();
                                }
                            }
                        } catch (JSONException e) {
                            dialog.dismiss();
                            update_coord.check(R.id.no);

                            e.printStackTrace();

                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        MyProgressDialog.hideDialog();
                        dialog.dismiss();
                        update_coord.check(R.id.no);
                        Utilities.handleVolleyError(getActivity(), error);
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();

                params.put("pia_id", "" + session.getORGID());
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(getActivity()));
                params.put("co_name", center_name.getText().toString());
                params.put("centerid", "" + session.getCenterID());
                params.put("co_email", center_designation.getText().toString());
                params.put("co_mobnumber", center_mobileumber.getText().toString());
                params.put("created_by", "" + session.getUserID());
                Log.e("PARAMS Training", "" + params.toString());

                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }

    //    private void setVerificationData(final Dialog dialog) throws Exception {
//        if (Common.getLocationPermission(getActivity())) {
//            getLocation();
//        }
//        MyProgressDialog.showDialog(getActivity());
//
//        RequestBody requestBody = new MultipartBody.Builder()
//                .setType(MultipartBody.FORM)
//                .addFormDataPart("pia_id ", "" + session.getORGID())
//                .addFormDataPart("co_name", center_name.getText().toString())
//                .addFormDataPart("centerid", "" + session.getCenterID())
//                .addFormDataPart("co_email", center_designation.getText().toString())
//                .addFormDataPart("co_mobnumber", center_mobileumber.getText().toString())
//                .addFormDataPart("created_by", "" + session.getUserID())
//                .build();
//
//        Log.e("user_id", "" + session.getUserID());
//        Log.e("centerid", "" + session.getCenterID());
//        Log.e("pia_id", "" + session.getORGID());
//        Log.e("co_name", "" + center_name.getText().toString());
//        Log.e("co_email", "" + center_designation.getText().toString());
//        Log.e("co_mobnumber", "" + center_mobileumber.getText().toString());
//        Log.e("UPDATEURL",CommonUrl.UPDATE_TRAINING_CENTER_BYID);
//
//        okhttp3.Request request = new okhttp3.Request.Builder()
//                .url(CommonUrl.UPDATE_TRAINING_CENTER_BYID)
//                .post(requestBody)
//                .build();
//
//        OkHttpClient okHttpClient = SSLTrustHelper.getTrustAllOkHttpClient();
//        okHttpClient.newCall(request).enqueue(new Callback() {
//            @Override
//            public void onFailure(Call call, final IOException e) {
//
//                getActivity().runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        dialog.dismiss();
//                        MyProgressDialog.hideDialog();
//                    }
//                });
//            }
//
//            @Override
//            public void onResponse(Call call, final okhttp3.Response response) throws IOException {
//                getActivity().runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        try {
//                            try {
//                                dialog.dismiss();
//                                Log.e("RESPONSE Infra", "" + response.body().string());
//                                JSONObject jsonObject = new JSONObject(response.body().string());
//
//                                MyProgressDialog.hideDialog();
//                            } catch (JSONException e) {
//                                e.printStackTrace();
//                            }
//
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//
//
//                    }
//                });
//            }
//        });
//    }
    private void getTrainingCenterDetail() {
        if (dialog != null) {
            dialog.dismiss();
        }
        MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(getActivity(), SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.VIEW_TRAINING_CENTER_Detail, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Log.d("TrainingCenterTab", "getTrainingCenterDetail Response: " + response);
                MyProgressDialog.hideDialog();
                try {

                    Utilities.printLongLog(response);
//                    Utilities.showLog(response);

                    Log.e("Ajit", response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        JSONObject json = ja.getJSONObject("data");
                        JSONObject jsonObject = json.getJSONObject("TrainingCenter");


                        boolean ownership_visible=json.optInt("is_visible",0)!=0;
                        if(ownership_visible)
                        {
                            viewBinding.buildingOwnershipLayout.setVisibility(View.VISIBLE);
                            String typeofbuilding=json.optString("TypeOfBuilding");
                            if(typeofbuilding.equalsIgnoreCase("owner"))
                            {
                                //owned layout
                                viewBinding.ownedBuildingLayout.setVisibility(View.VISIBLE);
                                viewBinding.leasedBuildingLayout.setVisibility(View.GONE);
                                viewBinding.buildingType.check(R.id.owned);
                                int docAvail=json.optInt("isAgreementDocsSubmitted",0);
                                if(docAvail==1)
                                {
                                    JSONObject jdocs=json.getJSONObject("ownershipLeaseDocument");
                                    try {
                                        JSONArray  jowner=jdocs.getJSONArray("ownedOwnershipAttachment");


                                        ArrayList<String> ownerPDFList=new ArrayList<>();
                                        for(int i=0;i<jowner.length();i++)
                                        {
                                            JSONObject jobj=jowner.getJSONObject(i);
                                            ownerPDFList.add(CommonUrl.MAIN_URL + "/" + jobj.getString("image_url") + jobj.getString("image"));
                                        }

                                        viewBinding.downloadOwnerBuildingDoc.setTag(ownerPDFList);

                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                        viewBinding.downloadOwnerBuildingDoc.setText("NA");
                                        viewBinding.documentValidLayout.setVisibility(View.GONE);
                                    }

                                }
                                else
                                {
                                    viewBinding.downloadOwnerBuildingDoc.setText("NA");
                                    viewBinding.documentValidLayout.setVisibility(View.GONE);
                                }
                            }
                            else
                            {
                                //lease layout
                                viewBinding.ownedBuildingLayout.setVisibility(View.GONE);
                                viewBinding.leasedBuildingLayout.setVisibility(View.VISIBLE);
                                viewBinding.buildingType.check(R.id.leased);
                                int docAvail=json.optInt("isAgreementDocsSubmitted",0);
                                if(docAvail==1)
                                {
                                    JSONObject jdocs=json.getJSONObject("ownershipLeaseDocument");
                                    try {
                                        JSONArray  jleaseAgreement=jdocs.getJSONArray("leaseAgreementAttachment");
                                        JSONArray  jlessorownership=jdocs.getJSONArray("lessorOwnershipAttachment");


                                        ArrayList<String> leasePDFList=new ArrayList<>();
                                        for(int i=0;i<jleaseAgreement.length();i++)
                                        {
                                            JSONObject jobj=jleaseAgreement.getJSONObject(i);
                                            leasePDFList.add(CommonUrl.MAIN_URL + "/" + jobj.getString("image_url") + jobj.getString("image"));
                                        }

                                        viewBinding.downloadLeaseAgreementDoc.setTag(leasePDFList);
                                        ArrayList<String> lessorOwnershipPDFList=new ArrayList<>();
                                        for(int i=0;i<jlessorownership.length();i++)
                                        {
                                            JSONObject jobj=jlessorownership.getJSONObject(i);
                                            lessorOwnershipPDFList.add(CommonUrl.MAIN_URL + "/" + jobj.getString("image_url") + jobj.getString("image"));
                                        }

                                        viewBinding.downloadOwnershipLessorDoc.setTag(leasePDFList);


                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                        viewBinding.downloadLeaseAgreementDoc.setText("NA");
                                        viewBinding.downloadOwnershipLessorDoc.setText("NA");
                                        viewBinding.documentValidLayout.setVisibility(View.GONE);
                                    }


                                }
                                else
                                {
                                    viewBinding.downloadLeaseAgreementDoc.setText("NA");
                                    viewBinding.downloadOwnershipLessorDoc.setText("NA");
                                    viewBinding.documentValidLayout.setVisibility(View.GONE);
                                }
                            }

                        }
                        else
                            viewBinding.buildingOwnershipLayout.setVisibility(View.GONE);





                        editTrainingCenterName.setText(jsonObject.getString("tcName"));
                        if (jsonObject.getString("tcLocation").equalsIgnoreCase("null")) {
                            editAddressLineOne.setText("");
                        } else {
                            editAddressLineOne.setText(jsonObject.getString("tcLocation"));
                        }
                        editPinCode.setText(jsonObject.getString("Pin_Code"));
                        contact_name.setText(jsonObject.getString("contact_name"));
                        contact_email.setText(jsonObject.getString("contact_email"));
                        contact_designation.setText(jsonObject.getString("contact_designation"));
                        contact_phone.setText(jsonObject.getString("contact_phone"));
                        co_name.setText(jsonObject.getString("co_name"));
                        co_email.setText(jsonObject.getString("co_email"));
                        co_mobnumber.setText(jsonObject.getString("co_mobnumber"));
                        JSONArray json_building_doc = json.getJSONArray("buildimage");
                        for (int j = 0; j < json_building_doc.length(); j++) {

                            JSONObject imageObj = json_building_doc.getJSONObject(j);
                            String Image_Path = CommonUrl.MAIN_URL + "/" + imageObj.getString("image_url") + imageObj.getString("image");
                            Log.e("Building Image", "" + Image_Path);
                            horizontalListBuilding.add(Image_Path);
                            IMAGE_PATH_BUILDING = imageObj.getString("image_url");
                            IMAGE_TYPE_BUILDING = imageObj.getString("type");

                        }
                        horizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), horizontalListBuilding);
                        horizontal_recycler_view.setAdapter(horizontalgetAdapters);
                        horizontalgetAdapters.notifyDataSetChanged();
                        horizontalListBuildingUpload = new ArrayList<>();
                        JSONArray json_building_doc_verify = json.getJSONArray("buildimageverified");
                        for (int j = 0; j < json_building_doc_verify.length(); j++) {
                            JSONObject imageObj = json_building_doc_verify.getJSONObject(j);
                            String Image_Path = CommonUrl.MAIN_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                            Log.e("Building Image", "" + Image_Path);
                            horizontalListBuildingUpload.add(Image_Path);
                        }

                        horizontalAdaptersupload_pv = new HorizontalImageListAdapter(getActivity(), horizontalListBuildingUpload);
                        horizontal_recycler_view_pv.setAdapter(horizontalAdaptersupload_pv);
                        horizontalAdaptersupload_pv.notifyDataSetChanged();
                        horizontalListBuildingowner_pv = new ArrayList<>();
                        JSONArray json_building_image_verify = json.getJSONArray("building_docs_verified");
                        for (int j = 0; j < json_building_image_verify.length(); j++) {
                            JSONObject imageObj = json_building_image_verify.getJSONObject(j);
                            String Image_Path = CommonUrl.MAIN_URL + "/" + imageObj.getString("image_path") + imageObj.getString("image_name");
                            Log.e("Building Image", "" + Image_Path);
                            horizontalListBuildingowner_pv.add(Image_Path);
                        }
                        horizontalAdaptersupload_owner_pv = new HorizontalImageListAdapter(getActivity(), horizontalListBuildingowner_pv);
                        horizontal_recycler_view_owner_pv.setAdapter(horizontalAdaptersupload_owner_pv);
                        horizontalAdaptersupload_owner_pv.notifyDataSetChanged();


                        try {
                            JSONObject json_decision = json.getJSONObject("TrainingCenterDecisionDetail");
                            String decision_detail = json_decision.getString("decision");
                            String remarks_detail = json_decision.getString("remarks");
                            String premises=json_decision.getString("center_factory");
                            String segments=json_decision.getString("center_segments");

                            if(premises.equalsIgnoreCase("y"))
                                viewBinding.premises.check(R.id.premises_yes);
                            else
                                viewBinding.premises.check(R.id.premises_no);
                            if(segments.equalsIgnoreCase("y"))
                                viewBinding.apparelGarmenting.check(R.id.apparel_garmenting_yes);
                            else
                                viewBinding.apparelGarmenting.check(R.id.apparel_garmenting_no);



                            remarks.setText("" + remarks_detail);

                            for (int k = 0; k < decision_makings.getCount(); k++) {
                                if (decision_makings.getItemAtPosition(k).toString().equalsIgnoreCase(decision_detail)) {
                                    decision_makings.setSelection(k);
                                }
                            }
                           /* if (!remarks.getText().toString().equalsIgnoreCase("")) {
                                isRemark = true;
                                remarks.setEnabled(false);
                                remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                decision_makings.setEnabled(false);
                                decision_makings.setBackgroundColor(Color.parseColor("#D3D3D3"));


                            }*/
                            decision_makings.setEnabled(false);

                            decision_makings.setBackgroundColor(Color.parseColor("#D3D3D3"));
                            JSONObject json_decision_contact = json.getJSONObject("ContactPersonDecisionDetail");
                            String decision_detail_contact = json_decision_contact.getString("decision");
                            String remarks_detail_contact = json_decision_contact.getString("remarks");

                            remarks2.setText("" + remarks_detail_contact);

                            for (int k = 0; k < decision_making2.getCount(); k++) {
                                if (decision_making2.getItemAtPosition(k).toString().equalsIgnoreCase(decision_detail_contact)) {
                                    decision_making2.setSelection(k);
                                }
                            }


                           /* if (!remarks2.getText().toString().equalsIgnoreCase("")) {
                                remarks2.setEnabled(false);
                                remarks2.setBackgroundColor(Color.parseColor("#D3D3D3"));
                                decision_making2.setEnabled(false);
                                decision_making2.setBackgroundColor(Color.parseColor("#D3D3D3"));

                            }*/
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        JSONArray json_owner = json.getJSONArray("building_docs");

                        for (int j = 0; j < json_owner.length(); j++) {

                            JSONObject imageObj = json_owner.getJSONObject(j);
                            String Image_Path = CommonUrl.MAIN_URL + "/" + imageObj.getString("image_url").replace("/", "/") + imageObj.getString("image");
                            Log.e("Doc Image", "" + Image_Path);
                            horizontalListBuildingowner.add(Image_Path);
                            IMAGE_PATH = imageObj.getString("image_url");
                            IMAGE_TYPE = imageObj.getString("type");

                        }
                        horizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), horizontalListBuildingowner);
                        horizontal_recycler_view_owner.setAdapter(horizontalgetAdapters);
                        horizontalgetAdapters.notifyDataSetChanged();
                        stateID = jsonObject.getString("State_Name");
                        for (int i = 0; i < spinnerState.getCount(); i++) {

                            if (jsonObject.getString("State_Name").equalsIgnoreCase(arrStateModel.get(i).getSpinnerID())) {
                                spinnerState.setSelection(i);
                            }

                        }
                        distictID = jsonObject.getString("District_Name");
                        setdistrictSpinner();
                        try {
                            JSONObject jsonPVEImage = json.getJSONObject("pveImage");
                            realPath = CommonUrl.IMAGE_URL + jsonPVEImage.getString("image_path") + jsonPVEImage.getString("image_name");
                            Log.e("PVEImage", "" + realPath);
                            IMAGE_PATH = jsonPVEImage.getString("image_path");
                            if (!jsonPVEImage.getString("image_name").equalsIgnoreCase("")) {
                                imgSelfiImage.setVisibility(View.VISIBLE);

                                Picasso.with(getActivity()).load(realPath).placeholder(R.drawable.user).error(R.drawable.user).into(imgSelfiImage);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            if(viewBinding.apparelGarmenting.getCheckedRadioButtonId()==R.id.apparel_garmenting_yes) {
                                JSONObject segmentImage = json.getJSONObject("center_segments_image");
                                String path = CommonUrl.IMAGE_URL + segmentImage.getString("image_path") + segmentImage.getString("image_name");
//                            Log.e("PVEImage", "" + realPath);
//                            IMAGE_PATH = segmentImage.getString("image_path");
                                if (!segmentImage.getString("image_name").equalsIgnoreCase("")) {

                                    viewBinding.apparelGarmentingImage.setTag(path);
                                    Picasso.with(getActivity()).load(path).placeholder(R.mipmap.ic_launcher).error(R.mipmap.ic_launcher).into(viewBinding.apparelGarmentingImage);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            if(viewBinding.premises.getCheckedRadioButtonId()==R.id.premises_yes) {
                                JSONObject premisesImage = json.getJSONObject("center_factory_image");
                                String path = CommonUrl.IMAGE_URL + premisesImage.getString("image_path") + premisesImage.getString("image_name");
//                            Log.e("PVEImage", "" + realPath);
//                            IMAGE_PATH = segmentImage.getString("image_path");
                                if (!premisesImage.getString("image_name").equalsIgnoreCase("")) {
                                    viewBinding.premisesImage.setTag(path);
                                    Picasso.with(getActivity()).load(path).placeholder(R.mipmap.ic_launcher).error(R.mipmap.ic_launcher).into(viewBinding.premisesImage);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (jsonObject.getString("TypeOfBuilding").equalsIgnoreCase("leased")) {
                            radioGroup.check(R.id.Private_Organization);
                        } else {
                            radioGroup.check(R.id.Organization_Under_Ministry);
                        }








                       /* if (getActivity().getIntent().getStringExtra("VIEW").equalsIgnoreCase("view")) {
                            editTrainingCenterName.setEnabled(false);
                            editAddressLineOne.setEnabled(false);
                            editPincode.setEnabled(false);
                            contact_name.setEnabled(false);
                            contact_designation.setEnabled(false);
                            contact_phone.setEnabled(false);
                            contact_email.setEnabled(false);
                            co_name.setEnabled(false);
                            co_email.setEnabled(false);
                            co_mobnumber.setEnabled(false);
                            spinnerState.setEnabled(false);
                            spinnerDistrict.setEnabled(false);

                        } else if (getActivity().getIntent().getStringExtra("VIEW").equalsIgnoreCase("accept")) {*/
              /*          editTrainingCenterName.setEnabled(false);
                        editAddressLineOne.setEnabled(false);
                        editPinCode.setEnabled(false);
                        contact_name.setEnabled(false);
                        contact_designation.setEnabled(false);
                        contact_phone.setEnabled(false);
                        contact_email.setEnabled(false);
                        co_name.setEnabled(false);
                        co_email.setEnabled(false);
                        co_mobnumber.setEnabled(false);
                        spinnerState.setEnabled(false);
                        spinnerDistrict.setEnabled(false);
                        Private_Organization.setEnabled(false);
                        Organization_Under_Ministry.setEnabled(false);*/

                        state_spinner_layout.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        district_spinner_layout.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        editTrainingCenterName.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        editTrainingCenterName.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        editPinCode.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        contact_name.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        contact_designation.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        contact_phone.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        co_mobnumber.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        contact_email.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        editAddressLineOne.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        co_name.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        co_email.setBackgroundColor(Color.parseColor("#D3D3D3"));

                        isSubmitted = json.getInt("isSubmitted");
                        if (isSubmitted != 0) {
                            isRemark = true;
                            remarks.setEnabled(false);
                            remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
                            remarks2.setEnabled(false);
                            remarks2.setBackgroundColor(Color.parseColor("#D3D3D3"));
                        }
                        /* }*/

                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        Toast.makeText(getActivity(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                } catch (NullPointerException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                MyProgressDialog.hideDialog();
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
                params.put("centerid", session.getCenterID());

                Log.e("PARAMS_CENTER", "" + params.toString());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    private void saveRuralData(String image_type1, String IMAGE_PATH) throws Exception {
        MyProgressDialog.showDialog(getActivity());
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
                /*   .addFormDataPart("Latitude",  ""+gpsTracker.getLatitude())
                   .addFormDataPart("Longtitude",  ""+gpsTracker.getLongitude())*/
                .addFormDataPart("comments", "")
                .addFormDataPart("image_name", filename + ".jpg", fileBody)
                .build();
        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(CommonUrl.UPLOAD_IMAGE)
                .post(requestBody)
                .build();

        OkHttpClient okHttpClient = SSLTrustHelper.getTrustAllOkHttpClient();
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
                                JSONObject jsonObject = new JSONObject(response.body().string());
                                //Toast.makeText(getActivity(), "" + jsonObject, Toast.LENGTH_SHORT).show();
                                MyProgressDialog.hideDialog();
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }


                        } catch (IOException e) {
                            e.printStackTrace();
                        }


                    }
                });
            }
        });
    }

    private void setStateSpinner() {
        RequestQueue queue = Volley.newRequestQueue(getActivity(), SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.STATE, new Response.Listener<String>() {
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
                        progressModel1.setSpinnerName("Select");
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
                        spinnerState.setSelection(4);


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
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    private void setdistrictSpinner() {
        RequestQueue queue = Volley.newRequestQueue(getActivity(), SSLTrustHelper.getTrustAllStack());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.DISTRICT, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    arrDistrictString.clear();
                    arrDistrictString.add("Select");

                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        SpinnerModel progressModel1 = new SpinnerModel();
                        progressModel1.setSpinnerID("");
                        arrDistrictModel.clear();
                        progressModel1.setSpinnerName("Select");
                        //progressModel1.setProgress_value("");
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


                        for (int i = 0; i < arrDistrictModel.size(); i++) {
                            if (distictID.equalsIgnoreCase(arrDistrictModel.get(i).getSpinnerID())) {
                                spinnerDistrict.setSelection(i);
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
                params.put("state_id", "" + stateID);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }


    @Override

    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


    }


    public void onNothingSelected(AdapterView<?> arg0) {
        // TODO Auto-generated method stub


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


    private void openFileChooserDialog(final int requestCode) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Add Picture");
        builder.setItems(items, (dialog, which) -> {
            switch (which) {
                case 0:
                    dialog.dismiss();
                    initCameraPermission(requestCode);
                    break;
                case 1:
                    dialog.dismiss();
                    initGalleryIntent();
                    break;
                default:
            }
        });
        builder.show();
    }

    @TargetApi(Build.VERSION_CODES.M)
    private void initCameraPermission(int requestCode) {
        if (ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                Toast.makeText(getActivity(), "Permission to use Camera", Toast.LENGTH_SHORT).show();
            }
            requestPermissions(new String[]{Manifest.permission.CAMERA}, requestCode);
        } else {
            initCameraIntent(requestCode);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, @NonNull int[] grantResults) {
        if (permissions[0].equalsIgnoreCase(Manifest.permission.CAMERA)) {
            if (grantResults.length == 1 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initCameraIntent(requestCode);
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

    private void initCameraIntent(int requestCode) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "New Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From Camera");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        selectedImageUri = requireContext().getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, selectedImageUri);
        startActivityForResult(intent, requestCode);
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


    @Override
    @SuppressLint("NewApi")
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_CAMERA_SELFIE) {
                // realPath = selectedImageUri.getPath();
               // realPath1 = selectedImageUri.getPath();
                try {
                    Bitmap bmp = getBitmapFromUri(selectedImageUri, requireContext());
                    realPath = compressImage(bmp, requireContext());

                } catch (IOException e) {
                    throw new RuntimeException(e);
                }



                // realPath = CompressImage.compressImageTest( realPath1, getContext());
                //localRealPath = CompressImage.compressImage(realPath1);
                localRealPath = realPath;
                uploadSelfi.setVisibility(View.VISIBLE);
                try {
                    Picasso.with(getActivity()).load("file://" + localRealPath).into(imgSelfiImage);
                    imgSelfiImage.setVisibility(View.VISIBLE);
                } catch (Exception e) {
                    imgSelfiImage.setImageResource(R.drawable.user);

                }
            }

            else

            if (requestCode == REQUEST_CAMERA_PREMISES) {
                String path=selectedImageUri.getPath();
                String com_path= compressImage(path);
                String localPath= compressImage(path);
//                    viewBinding.premisesImage.setVisibility(View.VISIBLE);
                try {
                    Picasso.with(getActivity()).load("file://" + localPath).into(viewBinding.premisesImage);
                    viewBinding.premisesImage.setVisibility(View.VISIBLE);
                    viewBinding.premisesImage.setTag(localPath);
                } catch (Exception e) {
                    viewBinding.premisesImage.setImageResource(R.drawable.user);

                }

//                    realPath1 = selectedImageUri.getPath();
//                    realPath = CompressImage.compressImage(realPath1);
//                    localrealpath = CompressImage.compressImage(realPath1);
            }
            else

            if (requestCode == REQUEST_CAMERA_APPAREL) {
                String path=selectedImageUri.getPath();
                String com_path= compressImage(path);
                String localPath= compressImage(path);
//                    viewBinding.premisesImage.setVisibility(View.VISIBLE);
                try {
                    Picasso.with(getActivity()).load("file://" + localPath).into(viewBinding.apparelGarmentingImage);
                    viewBinding.apparelGarmentingImage.setVisibility(View.VISIBLE);
                    viewBinding.apparelGarmentingImage.setTag(localPath);
                } catch (Exception e) {
                    viewBinding.apparelGarmentingImage.setImageResource(R.drawable.user);

                }
            }


            else if (requestCode == REQUEST_GALLERY) {
                selectedImageUri = data.getData();
                realPath = RealPathUtil.getRealPathFromURI_API19(getActivity(), data.getData());
                Log.d(TAG, "real path: " + realPath);
            }


            mBitmap = ImageUtils.getScaledImage(selectedImageUri, getActivity());
            Log.e(TAG, "image 3: " + realPath);

           /* if ((Integer) building_upload.getTag() == R.id.building_upload) {
                horizontalListBuilding.add(realPath);
                horizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), horizontalListBuilding);
                horizontal_recycler_view.setAdapter(horizontalgetAdapters);
                horizontalgetAdapters.notifyDataSetChanged();
            }*/
           /* if ((Integer) buttonChoose.getTag() == R.id.buttonChoose) {
                buttonChoose.setVisibility(View.VISIBLE);
                horizontalListBuildingowner_pv.add(realPath);
                horizontalAdaptersupload_owner_pv = new HorizontalImageListAdapter(getActivity(), horizontalListBuildingowner_pv);
                horizontal_recycler_view_owner_pv.setAdapter(horizontalAdaptersupload_owner_pv);
                horizontalAdaptersupload_owner_pv.notifyDataSetChanged();
                try {
                    saveRuralData(IMAGE_TYPE, IMAGE_PATH);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if ((Integer) building_upload_pv.getTag() == R.id.building_upload_pv) {
                building_upload_pv.setVisibility(View.VISIBLE);
                horizontalListBuildingUpload.add(realPath);
                horizontalAdaptersupload_pv = new HorizontalImageListAdapter(getActivity(), horizontalListBuildingUpload);
                horizontal_recycler_view_pv.setAdapter(horizontalAdaptersupload_pv);
                horizontalAdaptersupload_pv.notifyDataSetChanged();
                try {
                    saveRuralData(IMAGE_TYPE_BUILDING, IMAGE_PATH_BUILDING);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }*/


        }
    }

    protected void hideKeyboard(View view) {
        InputMethodManager in = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        in.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
    }

    @Override
    public void onResume() {
        // TODO Auto-generated method stub
        super.onResume();
        if (dialog != null) {
            dialog.dismiss();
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

                  /*  if (linearSecond.getVisibility() == View.VISIBLE) {
                        linearLayoutRural.setVisibility(View.VISIBLE);
                        linearSecond.setVisibility(View.GONE);
                    } else {*/
                    Intent intent = new Intent(getActivity(), MainActivity.class);
                    intent.putExtra("Activity", "TrainingCenter");
                    intent.putExtra("scheme_id",TrainingCenterActivity.scheme_id);
                    getActivity().startActivity(intent);
                    getActivity().finish();
                    /*}*/


                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected) {
            setStateSpinner();
            spinnerClick();

            getTrainingCenterDetail();
        }

    }

    public void openDialog(final Context context, final String activity) {
        Log.d("TrainingCenterTab", "openDialog called for activity: " + activity);
        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Do you want to go to next page ?");
        alertDialog.setIcon(R.mipmap.ic_launcher);
        alertDialog.setCancelable(false);
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                if (ConnectivityReceiver.isConnected()) {
                    Log.e("ACTIVITY", "" + activity);
                    if (activity.equalsIgnoreCase("Training Center")) {
                        CourseFragment courseFragment = new CourseFragment(1);
                        FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) courseFragment).addToBackStack("tag").commit();
                    } else if (activity.equalsIgnoreCase("Training Infrastructure")) {
                        CourseFragment courseFragment = new CourseFragment(2);
                        FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) courseFragment).addToBackStack("tag").commit();
                    } else if (activity.equalsIgnoreCase("Classroom")) {
                        CourseFragment courseFragment = new CourseFragment(2);
                        FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) courseFragment).addToBackStack("tag").commit();
                    } else if (activity.equalsIgnoreCase("Labs")) {
                        CourseFragment courseFragment = new CourseFragment(3);
                        FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
                        transactions.replace(R.id.flContent, (Fragment) courseFragment).addToBackStack("tag").commit();
                    }
                } else {
                    Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
                    MyProgressDialog.hideDialog();
                }
            }
        });


        alertDialog.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                localRealPath ="";
                dialog.dismiss();
                MyProgressDialog.hideDialog();
            }
        });

        alertDialog.show();
    }
    private void turnOnStrictMode() {
       /* if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()   // or .detectAll() for all detectable problems
                    .penaltyLog()
                    .build());
            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder()
                    .detectLeakedSqlLiteObjects()
                    .detectLeakedClosableObjects()
                    .penaltyLog()
                    .detectActivityLeaks()
                    .build());
        }*/
    }
    public void saveRemarks(final Context context, final String realPath, final String ref_id, final String moduleName1, final String subModuleName1, final String desisionValue1, final String remarksValue1, final String activity) {
        session = new Session(context);
        MyProgressDialog.showDialog(context);
        try {
            File file = new File(realPath);
            RequestBody requestBody;
            String contentType="";

            MultipartBody.Builder builder = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("user_id", "" + session.getUserID())
                    .addFormDataPart("device_id", session.getDeviceId(context))
                    .addFormDataPart("org_id", session.getORGID())
                    .addFormDataPart("ref_id", ref_id)
                    .addFormDataPart("centerid", session.getCenterID())
                    .addFormDataPart("module_name", moduleName1)
                    .addFormDataPart("decision", (desisionValue1 == null || desisionValue1.isEmpty()) ? "0" : desisionValue1)
                    .addFormDataPart("remarks", remarksValue1)
                    .addFormDataPart("sub_module", subModuleName1)
                    .addFormDataPart("course_id", session.getCourseId())
                    .addFormDataPart("latitude", "" + gpsTracker.getLatitude())
                    .addFormDataPart("longitude", "" + gpsTracker.getLongitude())
                    .addFormDataPart("address", gpsTracker.getCompleteAddressString(getActivity(), gpsTracker.getLatitude(), gpsTracker.getLongitude()));
            if(realPath.contains("http://")||realPath.contains("https://")) {
                builder.addFormDataPart("pve_image", "");
                Log.e("pve_image", "");
            }
            else {
                contentType = file.toURL().openConnection().getContentType();
                RequestBody fileBody = RequestBody.create(MediaType.parse(contentType), file);
                final String filename = "PVE_IMAGE_" + System.currentTimeMillis() / 1000L + "_" + session.getCenterID();
                Log.d("details","selfie filename="+filename);
                builder.addFormDataPart("pve_image", filename + ".jpg", fileBody);
                Log.e("pve_image", filename + ".jpg");
            }

            if(viewBinding.premises.getCheckedRadioButtonId()==R.id.premises_yes){
                builder.addFormDataPart("center_factory", "y");
                Log.e("center_factory", "y");
                if(viewBinding.premisesImage.getTag()==null)
                {
                    Log.d("TrainingCenterTab", "saveRemarks: premisesImage tag is null");
                    MyProgressDialog.hideDialog();
                    Toast.makeText(getActivity(),"Add Premises Photo",Toast.LENGTH_SHORT).show();
                    return;

                }
                else
                {
                    try {
                        String path=viewBinding.premisesImage.getTag().toString();
                        Log.d("training center","premises tag="+path);
                        if(path.contains("http://")||path.contains("https://")) {
                            builder.addFormDataPart("center_factory_image", "");
                            Log.e("center_factory_image", "");
                        }
                        else {
                            File f = new File(path);
                            String ct = f.toURL().openConnection().getContentType();
                            RequestBody fileBody = RequestBody.create(MediaType.parse(ct), f);
                            final String filename = "PVE_PREMISES_IMAGE_" + System.currentTimeMillis() / 1000L + "_" + session.getCenterID();
                            Log.d("details", "premises filename=" + filename);
                            builder.addFormDataPart("center_factory_image", filename + ".jpg", fileBody);
                            Log.e("center_factory_image", filename + ".jpg");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();

                        Toast.makeText(getActivity(),"Add Premises Photo",Toast.LENGTH_SHORT).show();
                        MyProgressDialog.hideDialog();
                        return;
                    }
                }
            }
            else
            {
                builder.addFormDataPart("center_factory", "n");
                Log.e("center_factory", "n");
            }

            if(viewBinding.apparelGarmenting.getCheckedRadioButtonId()==R.id.apparel_garmenting_yes){
                builder.addFormDataPart("center_segments", "y");
                Log.e("center_segments", "y");
                if(viewBinding.apparelGarmentingImage.getTag()==null)
                {
                    Log.d("TrainingCenterTab", "saveRemarks: apparelGarmentingImage tag is null");
                    MyProgressDialog.hideDialog();
                    Toast.makeText(getActivity(),"Add Segments Photo",Toast.LENGTH_SHORT).show();
                    return;

                }
                else
                {
                    try {
                        String path=viewBinding.apparelGarmentingImage.getTag().toString();
                        Log.d("training center","segment tag="+path);
                        if(path.contains("http://")||path.contains("https://")) {
                            builder.addFormDataPart("center_segments_image", "");
                            Log.e("center_segments_image", "");
                        }
                        else {
                            File f = new File(path);
                            String ct = f.toURL().openConnection().getContentType();
                            RequestBody fileBody = RequestBody.create(MediaType.parse(ct), f);
                            final String filename = "PVE_SEGMENTS_IMAGE_" + System.currentTimeMillis() / 1000L + "_" + session.getCenterID();
                            Log.d("details", "segment filename=" + filename);
                            builder.addFormDataPart("center_segments_image", filename + ".jpg", fileBody);
                            Log.e("center_segments_image", filename + ".jpg");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        MyProgressDialog.hideDialog();
                        Toast.makeText(getActivity(),"Add Segments Photo",Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
            }
            else
            {
                builder.addFormDataPart("center_segments", "n");
                Log.e("center_segments", "n");
            }


            if(viewBinding.buildingOwnershipLayout.isShown() && viewBinding.documentValidLayout.isShown())
            {
                int checkid=viewBinding.documentAvailable.getCheckedRadioButtonId();
                if(checkid==-1)
                {
                    Log.d("TrainingCenterTab", "saveRemarks: documentAvailable not checked");
                    Toast.makeText(getActivity(),"Check Document Validation",Toast.LENGTH_SHORT).show();
                    return;
                }
                else
                {
                    String value="";
                    if(checkid==R.id.document_available_yes)
                        value="y";
                    else
                        value="n";
                    builder.addFormDataPart("is_doc_valid", value);
                }
            }




            requestBody=builder.build();



            Log.e("user_id", "" + session.getUserID());
            Log.e("device_id", session.getDeviceId(context));
            Log.e("org_id", session.getORGID());
            Log.e("ref_id", ref_id);
            Log.e("centerid", session.getCenterID());
            Log.e("module_name", moduleName1);
            Log.e("decision", "");
            Log.e("remarks", remarksValue1);
            Log.e("sub_module", subModuleName1);
            Log.e("Latitude", "" + gpsTracker.getLatitude());
            Log.e("Longtitude", "" + gpsTracker.getLongitude());

            Log.e("address", gpsTracker.getCompleteAddressString(getActivity(), gpsTracker.getLatitude(), gpsTracker.getLongitude()));

            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(CommonUrl.REMARKS)
                    .post(requestBody)
                    .build();

//            System.out.println("body="+bodyToString(request));

            OkHttpClient okHttpClient = SSLTrustHelper.getTrustAllOkHttpClient();
            Log.d("TrainingCenterTab", "API Call to: " + CommonUrl.REMARKS);
            okHttpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, final IOException e) {
                    Log.e("TrainingCenterTab", "API Failure: " + e.getMessage());
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            MyProgressDialog.hideDialog();
                            Toast.makeText(getActivity(), "API Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            e.printStackTrace();
                        }
                    });
                }

                @Override
                public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                    String respBody = response.body().string();
                    Log.d("TrainingCenterTab", "Raw API Response: " + respBody);

                    // Handle PHP errors/warnings being prepended to JSON
                    if (respBody.contains("{") && respBody.contains("}")) {
                        respBody = respBody.substring(respBody.indexOf("{"), respBody.lastIndexOf("}") + 1);
                        Log.d("TrainingCenterTab", "Cleaned JSON Response: " + respBody);
                    }

                    final String resp = respBody;
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                Log.d("centers","response="+resp);
                                JSONObject jsonObject = new JSONObject(resp);
                                Log.e("RESPONSE_SELFI", jsonObject.toString());
                                if (jsonObject.getString("status").equalsIgnoreCase("Data save successfully")) {
                                    Log.d("TrainingCenterTab", "Data saved successfully, opening dialog");
                                    responseMessage = jsonObject.getString("status");
                                    openDialog(context, activity);

                                } else {
                                    String msg = jsonObject.optString("message", "Data save failed");
                                    Log.e("TrainingCenterTab", "API Fail Status: " + msg);
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                                }

                                MyProgressDialog.hideDialog();
                            } catch (Exception e) {
                                Log.e("TrainingCenterTab", "JSON Exception: " + e.getMessage());
                                e.printStackTrace();
                                MyProgressDialog.hideDialog();
                                Toast.makeText(context, "Response parsing error", Toast.LENGTH_SHORT).show();
                            }





                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static String bodyToString(final okhttp3.Request request){

        try {
            final okhttp3.Request copy = request.newBuilder().build();
            final Buffer buffer = new Buffer();
            copy.body().writeTo(buffer);
            return buffer.readUtf8();
        } catch (final IOException e) {
            return "did not work";
        }
    }


    void showDocDialog(final ArrayList<String> list)
    {

        if(list.size()==1)
        {
            openPDF(list.get(0));
            return;
        }

        AlertDialog.Builder builderSingle = new AlertDialog.Builder(getActivity());
        builderSingle.setIcon(R.mipmap.ic_launcher);
        builderSingle.setTitle("Select File");

        final ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(getActivity(), android.R.layout.select_dialog_item);
        for(int i=0;i<list.size();i++)
            arrayAdapter.add("Document "+(i+1));
//        arrayAdapter.addAll(list);
        builderSingle.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        builderSingle.setAdapter(arrayAdapter, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                openPDF(list.get(which));
            }
        });
        builderSingle.show();
    }

    void openPDF(String url)
    {
        Intent i=new Intent(getActivity(), FullPdfActivity.class);
        i.putExtra("url",url);
        startActivity(i);
    }

}
