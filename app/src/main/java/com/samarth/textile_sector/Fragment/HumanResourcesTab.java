package com.samarth.textile_sector.Fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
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
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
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
import com.samarth.textile_sector.Activity.TrainingCenter;
import com.samarth.textile_sector.Adapter.HorizontalAdapter;
import com.samarth.textile_sector.Adapter.HorizontalImageListAdapter;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;
import com.samarth.textile_sector.helper.ImageUtils;
import com.samarth.textile_sector.helper.RealPathUtil;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

;


public class HumanResourcesTab extends Fragment implements View.OnClickListener {
    View view;
    LinearLayout upload_cirtificate_document;
    Spinner trainner_done;
    EditText editTrainingCenterName, trainerExperience, trainerQualification, designation;
    RecyclerView horizontal_recycler_view;
    private HorizontalAdapter horizontalAdapter;
    ImageView upload_document_image;
    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    private static final int REQUEST_GALLERY = 1002;
    private Bitmap mBitmap;
    private final CharSequence[] items = {"Take Photo"};
    private LinearLayout upload_total_classromm;
    private Uri selectedImageUri;
    String realPath = "", realPath1 = "";
    private static final String TAG = TrainingCenter.class.getSimpleName();
    int flag = 0;
    private ArrayList<Bitmap> horizontalList;
    TrainingCenterActivity trainingCenterActivity;
    Session session;
    Button human_resources, add_trainere_info;
    HorizontalImageListAdapter horizontalgetAdapters;
    ArrayList<String> horizontalListBuildingowner;

    public static HumanResourcesTab newInstance() {
        HumanResourcesTab fragment = new HumanResourcesTab();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.human_resources, container, false);
        TrainingCenterActivity.toolbar.setTitle("Human Resources");
        session = new Session(getActivity());
        horizontalListBuildingowner = new ArrayList<>();
        getField();
        trainner_done.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (trainner_done.getItemAtPosition(i).toString().equalsIgnoreCase("Yes")) {
                    upload_cirtificate_document.setVisibility(View.VISIBLE);
                } else {
                    upload_cirtificate_document.setVisibility(View.GONE);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        LinearLayoutManager horizontalLayoutManagaer
                = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        horizontal_recycler_view.setLayoutManager(horizontalLayoutManagaer);

        upload_document_image.setOnClickListener(this);
        add_trainere_info.setOnClickListener(this);
        human_resources.setOnClickListener(this);
        return view;
    }

    public void getField() {
        upload_cirtificate_document = (LinearLayout) view.findViewById(R.id.upload_cirtificate_document);
        editTrainingCenterName = (EditText) view.findViewById(R.id.editTrainingCenterName);
        designation = (EditText) view.findViewById(R.id.designation);
        trainerQualification = (EditText) view.findViewById(R.id.trainerQualification);
        trainerExperience = (EditText) view.findViewById(R.id.trainerExperience);
        trainner_done = (Spinner) view.findViewById(R.id.trainner_done);
        horizontal_recycler_view = (RecyclerView) view.findViewById(R.id.horizontal_recycler_view);
        upload_document_image = (ImageView) view.findViewById(R.id.upload_document_image);
        add_trainere_info = (Button) view.findViewById(R.id.add_trainere_info);
        human_resources = (Button) view.findViewById(R.id.human_resources);

        horizontalList = new ArrayList<>();
        horizontalAdapter = new HorizontalAdapter(horizontalList);
        getTrainingCenterDetail();
    }

    private void getTrainingCenterDetail() {
        RequestQueue queue = Volley.newRequestQueue(getActivity());
        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.VIEW_HUMAN_RESOURCES_Detail, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);


                    if (ja.getString("status").equalsIgnoreCase("success")) {


                        JSONObject jsont = ja.getJSONObject("data");
                        JSONObject jsonObject = jsont.getJSONObject("trainerDetail");
                        String jsonObjects = jsont.getString("imageurl");

                        editTrainingCenterName.setText(jsonObject.getString("trainerName"));
                        designation.setText(jsonObject.getString("designation"));
                        trainerQualification.setText(jsonObject.getString("trainerQualification"));
                        trainerExperience.setText(jsonObject.getString("trainerExperience"));
                        if (jsonObject.getString("trainingDone").equalsIgnoreCase("Yes")) {
                            trainner_done.setSelection(1);
                            upload_cirtificate_document.setVisibility(View.VISIBLE);
                        } else if (jsonObject.getString("trainingDone").equalsIgnoreCase("No")) {
                            trainner_done.setSelection(2);
                            upload_cirtificate_document.setVisibility(View.GONE);
                        } else {
                            trainner_done.setSelection(0);
                            upload_cirtificate_document.setVisibility(View.GONE);
                        }
                        String Image_Path = CommonUrl.MAIN_URL + "/" + jsonObjects.replace("/", "//") + jsonObject.getString("trainer_document");
                        Log.e("Doc Image", "" + Image_Path);
                        horizontalListBuildingowner.add(Image_Path);


                        horizontalgetAdapters = new HorizontalImageListAdapter(getActivity(), horizontalListBuildingowner);
                        horizontal_recycler_view.setAdapter(horizontalgetAdapters);
                        horizontalgetAdapters.notifyDataSetChanged();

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
                params.put("org_id", session.getORGID());
                params.put("centerid", session.getCenterID());
                params.put("trainerid", session.getTrainerID());
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);

    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.upload_document_image) {
            openFileChooseDialog();
        } else if (id == R.id.add_trainere_info) {
            RecommondedFragment coursesDetailTab = new RecommondedFragment();
            FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
            transactions.replace(R.id.flContent, (Fragment) coursesDetailTab).addToBackStack("tag").commit();
        }
    }

    private void openFileChooseDialog() {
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
    public void onResume() {
        // TODO Auto-generated method stub
        super.onResume();

        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {

            /* private boolean doubleBackToExitPressedOnce;*/

            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP
                        && keyCode == KeyEvent.KEYCODE_BACK) {


                    HumanResourcesListFragment coursesDetailTab = new HumanResourcesListFragment();
                    FragmentTransaction transactions = getActivity().getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) coursesDetailTab).addToBackStack("tag").commit();


                    return true;
                }
                return false;
            }
        });
    }

    @Override
    @SuppressLint("NewApi")
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_CAMERA) {
                // realPath1 is already set in initCameraIntent
                realPath = realPath1;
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


            mBitmap = ImageUtils.getScaledImage(selectedImageUri, getActivity());
            Log.e(TAG, "image 3: " + realPath);
            horizontalList.add(mBitmap);
            horizontal_recycler_view.setAdapter(horizontalAdapter);
            horizontalAdapter.notifyDataSetChanged();

        }
    }
}
