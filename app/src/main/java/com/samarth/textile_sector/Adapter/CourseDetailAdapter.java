package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.GPSTracker;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Fragment.CoursesDetailTab;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.CourseSpinnerModel;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import com.samarth.textile_sector.Activity.MyApplication;
import okhttp3.RequestBody;

;

public class CourseDetailAdapter extends ArrayAdapter<CourseSpinnerModel> implements ConnectivityReceiver.ConnectivityReceiverListener {

    public static ArrayList<CourseSpinnerModel> trainerList;
    LayoutInflater vi;
    int Resource;
    String realPath;
    ViewHolder holder;
    JSONArray jArray;
    Context context;
    Session session;
    ArrayList<CourseSpinnerModel> array_course;
    private Bitmap mBitmap;
    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    private static final int REQUEST_GALLERY = 1002;

    private final CharSequence[] items = {"Take Photo"};
    private LinearLayout upload_total_classromm;
    private Uri selectedImageUri;
    String Course;
    GPSTracker gpsTracker;
    HashMap<String, ArrayList<CourseSpinnerModel>> map_course;

    public CourseDetailAdapter( Context context, int resource, ArrayList<CourseSpinnerModel> objects, String Course) {
        super(context, resource, objects);
        vi = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        Resource = resource;
        trainerList = objects;
        this.context = context;
        this.Course = Course;
        map_course = new HashMap<>();
        session = new Session(context);

    }


    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {

    }

    static class ViewHolder {

        public TextView no_of_seats, classroom_course, no_of_batch, NSQF_level, labs_course, State_name, Center_name, infrastructureName, class_room, DistrictName, trainer_experience, trainer_training;
        ImageView class_room_image;
        LinearLayout View_icon, delete_icon;
        Spinner decision_making;
        String desision;
        EditText remarks, total_hours_verify, no_of_batch_proposed_verify, practical_hours_verify, theoratical_hours_verify, nsqf_count_verify, coursecode_count_verify, classroom_count_verify, lab_count_verify;
        Button decision_Submit;
        String coursecode_count_verify_count, remarks_count, theoratical_hours_verify_count, practical_hours_verify_count, total_hours_verify_counnt, NSQF_level_counnt, no_of_batch_count, lab_count, class_room_count;
        RecyclerView course_horizontal_recycler_view;
       /* HorizontalImageListAdapter CoursehorizontalgetAdapters;
        ArrayList<String> course_imaage_list=new ArrayList<>();*/
    }

    @NonNull
    @Override
    public View getView(final int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View v = convertView;
        if (v == null) {
            holder = new ViewHolder();
            v = vi.inflate(Resource, parent, false);

            holder.infrastructureName = (TextView) v.findViewById(R.id.course_list);
            holder.Center_name = (TextView) v.findViewById(R.id.course_code_list);
            holder.State_name = (TextView) v.findViewById(R.id.theoriticat_hours_training);
            holder.labs_course = (TextView) v.findViewById(R.id.labs_course);
            holder.classroom_course = (TextView) v.findViewById(R.id.classroom_course);
            holder.NSQF_level = (TextView) v.findViewById(R.id.NSQF_level);
            holder.no_of_batch = (TextView) v.findViewById(R.id.no_of_batch);
            holder.class_room = (TextView) v.findViewById(R.id.practical_hour_list);
            holder.DistrictName = (TextView) v.findViewById(R.id.course_total_hour_list);



            //  holder.delete_icon = (LinearLayout) v.findViewById(R.id.delete_icon);
            //  holder.View_icon = (LinearLayout) v.findViewById(R.id.View_icon);
            if (Course.equalsIgnoreCase("Course Details")) {

            } else {

                /*    holder.course_horizontal_recycler_view=(RecyclerView)v.findViewById(R.id.course_horizontal_recycler_view);*/
            }


            v.setTag(holder);
        } else {
            holder = (ViewHolder) v.getTag();
        }
        try {
            holder.infrastructureName.setEnabled(false);
            holder.Center_name.setEnabled(false);
            holder.State_name.setEnabled(false);
            holder.labs_course.setEnabled(false);
            holder.classroom_course.setEnabled(false);
            holder.NSQF_level.setEnabled(false);
            holder.no_of_batch.setEnabled(false);
            holder.class_room.setEnabled(false);
            holder.DistrictName.setEnabled(false);


           /* holder.Center_name.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.State_name.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.labs_course.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.classroom_course.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.NSQF_level.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.no_of_batch.setBackgroundColor(Color.parseColor("#D3D3D3"));

            holder.class_room.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.DistrictName.setBackgroundColor(Color.parseColor("#D3D3D3"));*/
            int pos=position+1;
            holder.infrastructureName.setText(pos+": "+trainerList.get(position).getCourseName());
            holder.Center_name.setText(trainerList.get(position).getSectorID());
            holder.State_name.setText(trainerList.get(position).getTheoryHr());
            holder.class_room.setText(trainerList.get(position).getLabHr());
            holder.DistrictName.setText(trainerList.get(position).getHors());
            holder.NSQF_level.setText(trainerList.get(position).getNSQF());
            holder.no_of_batch.setText(trainerList.get(position).getNoOfBactch());
            holder.labs_course.setText(trainerList.get(position).getLabRoom());
            holder.classroom_course.setText(trainerList.get(position).getClassRoom());

        }
        catch (Exception e)
        {
            e.printStackTrace();
        }




        if (Course.equalsIgnoreCase("Course Details")) {
            array_course = new ArrayList<>();

            Log.e("POSITION ", "" + position);
           /* holder.decision_Submit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.e("DECISION", holder.remarks_count + "& " + holder.desision + ", ");
                    if (Course.equalsIgnoreCase("Course Details")) {
                        array_course = new ArrayList<>();
                        Log.e("POSITION ", "" + position);
                        sendData("" + trainerList.get(position).getId(), trainerList.get(position).getCourseName(), trainerList.get(position).getVerifyCourse_Code(), trainerList.get(position).getVerifyThe_Hours(), trainerList.get(position).getVerifyPractical_Hour(), trainerList.get(position).getVerifyTotal_hours(), trainerList.get(position).getVerifyNSQF_Level(), trainerList.get(position).getVerifyBatch_Proposed(), trainerList.get(position).getVerifyLabs(), trainerList.get(position).getVerifyClass_Room());
                    }
                }
            });*/
            //  sendData("" + trainerList.get(position).getId(), trainerList.get(position).getCourseName(), trainerList.get(position).getVerifyCourse_Code(), trainerList.get(position).getVerifyThe_Hours(), trainerList.get(position).getVerifyPractical_Hour(), trainerList.get(position).getVerifyTotal_hours(), trainerList.get(position).getVerifyNSQF_Level(), trainerList.get(position).getVerifyBatch_Proposed(), trainerList.get(position).getVerifyLabs(), trainerList.get(position).getVerifyClass_Room());

        } else {


        }


        return v;
    }

    public void sendData(String id, String course_name, String course_code, String theoryHr, String labHr, String hors, String nsqf, String no_of_batch, String lab_room, String class_room) {
        CourseSpinnerModel courseSpinnerModel = new CourseSpinnerModel();
        courseSpinnerModel.setId(id);
        courseSpinnerModel.setCourseName(course_name);
        courseSpinnerModel.setSectorID(course_code);
        courseSpinnerModel.setTheoryHr(theoryHr);
        courseSpinnerModel.setLabHr(labHr);
        courseSpinnerModel.setHors(hors);
        courseSpinnerModel.setNSQF(nsqf);
        courseSpinnerModel.setNoOfBactch(no_of_batch);
        courseSpinnerModel.setLabRoom(lab_room);
        courseSpinnerModel.setClassRoom(class_room);
        array_course.add(courseSpinnerModel);
        CoursesDetailTab.map_course.put(id, array_course);
        Log.e("COURSE DETAILS", "" + CoursesDetailTab.map_course.toString());
    }

    public void sendDataVerify(String id, String course_name, String course_code, String theoryHr, String labHr, String hors, String nsqf, String no_of_batch, String lab_room, String class_room) {
        CourseSpinnerModel courseSpinnerModel = new CourseSpinnerModel();
        courseSpinnerModel.setId(id);
        courseSpinnerModel.setCourseName(course_name);
        courseSpinnerModel.setSectorID(course_code);
        courseSpinnerModel.setTheoryHr(theoryHr);
        courseSpinnerModel.setLabHr(labHr);
        courseSpinnerModel.setHors(hors);
        courseSpinnerModel.setNSQF(nsqf);
        courseSpinnerModel.setNoOfBactch(no_of_batch);
        courseSpinnerModel.setLabRoom(lab_room);
        courseSpinnerModel.setClassRoom(class_room);
        array_course.add(courseSpinnerModel);
        map_course.put(id, array_course);
        Log.e("Classroom_Lab", "" + map_course.toString());
    }

    private boolean getLocation() {
        gpsTracker = new GPSTracker(context);
        if (gpsTracker.canGetLocation()) {
            return true;
        } else {

            gpsTracker.showSettingsAlert();
            return false;
        }
    }

    private void setVerificationData(String courseNmae, String realPath, String submodule, String IMAGE_TYPE, String IMAGE_PATH) throws Exception {
        if (Common.getLocationPermission(context)) {
            getLocation();
        }
        MyProgressDialog.showDialog(context);
        File file = new File(realPath);
        String contentType = file.toURL().openConnection().getContentType();
        RequestBody fileBody = RequestBody.create(MediaType.parse(contentType), file);
        final String filename = "file_" + System.currentTimeMillis() / 1000L;
        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("user_id", session.getUserID())
                .addFormDataPart("device_id", session.getDeviceId(context))
                .addFormDataPart("centerid", "" + session.getCenterID())
                .addFormDataPart("org_id", "" + session.getORGID())
                .addFormDataPart("Modulename", courseNmae)
                .addFormDataPart("submodule", submodule)
                .addFormDataPart("Latitude", "" + gpsTracker.getLatitude())
                .addFormDataPart("Longtitude", "" + gpsTracker.getLongitude())
                .addFormDataPart("image", filename + ".jpg", fileBody)
                .addFormDataPart("image_path", IMAGE_PATH)
                .addFormDataPart("image_type", submodule)
                .addFormDataPart("course_verify", jArray.toString())
                .build();
        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(CommonUrl.VERIFICATION)
                .post(requestBody)
                .build();

        OkHttpClient okHttpClient = MyApplication.getOkHttpClient();
        okHttpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, final IOException e) {

                ((TrainingCenterActivity) context).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        MyProgressDialog.hideDialog();
                    }
                });
            }

            @Override
            public void onResponse(Call call, final okhttp3.Response response) throws IOException {
                ((TrainingCenterActivity) context).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            try {
                                JSONObject jsonObject = new JSONObject(response.body().string());
                                Log.e("RESPONSE CLASSROOM", "" + jsonObject.toString());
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


}
