package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.GPSTracker;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Fragment.Classrom_Lab_Image_Fragment;
import com.samarth.textile_sector.Fragment.CoursesDetailTab;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Model.CourseSpinnerModel;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import com.samarth.textile_sector.Activity.MyApplication;
import okhttp3.RequestBody;

;




public class Course_lab_detail extends ArrayAdapter<CourseSpinnerModel> implements ConnectivityReceiver.ConnectivityReceiverListener {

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

    public Course_lab_detail(@NonNull Context context, int resource, @NonNull ArrayList<CourseSpinnerModel> objects, String Course) {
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

        public TextView room_name,no_of_seats, classroom_course, no_of_batch, NSQF_level, labs_course, State_name, Center_name, infrastructureName, class_room, DistrictName, trainer_experience, trainer_training;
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
            holder.room_name = (TextView) v.findViewById(R.id.room_name);
            holder.labs_course = (TextView) v.findViewById(R.id.labs_course);
            holder.classroom_course = (TextView) v.findViewById(R.id.classroom_course);
            holder.NSQF_level = (TextView) v.findViewById(R.id.NSQF_level);
            holder.no_of_batch = (TextView) v.findViewById(R.id.no_of_batch);
            holder.class_room = (TextView) v.findViewById(R.id.practical_hour_list);
            holder.DistrictName = (TextView) v.findViewById(R.id.course_total_hour_list);

            holder.lab_count_verify = (EditText) v.findViewById(R.id.lab_count_verify);
            holder.classroom_count_verify = (EditText) v.findViewById(R.id.classroom_count_verify);
            holder.coursecode_count_verify = (EditText) v.findViewById(R.id.coursecode_count_verify);
            holder.nsqf_count_verify = (EditText) v.findViewById(R.id.nsqf_count_verify);
            holder.theoratical_hours_verify = (EditText) v.findViewById(R.id.theoratical_hours_verify);
            holder.practical_hours_verify = (EditText) v.findViewById(R.id.practical_hours_verify);
            holder.no_of_batch_proposed_verify = (EditText) v.findViewById(R.id.no_of_batch_proposed_verify);
            holder.total_hours_verify = (EditText) v.findViewById(R.id.total_hours_verify);
            holder.decision_Submit = (Button) v.findViewById(R.id.decision_Submit);

            //  holder.delete_icon = (LinearLayout) v.findViewById(R.id.delete_icon);
            //  holder.View_icon = (LinearLayout) v.findViewById(R.id.View_icon);
            if (Course.equalsIgnoreCase("Course Details")) {

            } else {
                holder.no_of_seats = (TextView) v.findViewById(R.id.no_of_seats);
                holder.class_room_image = (ImageView) v.findViewById(R.id.class_room_image);
                holder.decision_making = (Spinner) v.findViewById(R.id.decision_making_class);
                holder.remarks = (EditText) v.findViewById(R.id.remarks_class);
                holder.decision_Submit = (Button) v.findViewById(R.id.decision_Submit);
                holder.View_icon = (LinearLayout) v.findViewById(R.id.View_icon);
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


            holder.Center_name.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.State_name.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.labs_course.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.classroom_course.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.NSQF_level.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.no_of_batch.setBackgroundColor(Color.parseColor("#D3D3D3"));

            holder.class_room.setBackgroundColor(Color.parseColor("#D3D3D3"));
            holder.DistrictName.setBackgroundColor(Color.parseColor("#D3D3D3"));

            if (holder.lab_count_verify.getTag() != null) {

            } else {
                holder.lab_count_verify.setTag(trainerList.get(position).getVerifyLabs());
                holder.lab_count_verify.setText((String) holder.lab_count_verify.getTag());
                holder.classroom_count_verify.setText(trainerList.get(position).getVerifyClass_Room());
                holder.coursecode_count_verify.setText(trainerList.get(position).getVerifyCourse_Code());
                holder.nsqf_count_verify.setText(trainerList.get(position).getVerifyNSQF_Level());
                holder.theoratical_hours_verify.setText(trainerList.get(position).getVerifyThe_Hours());
                holder.practical_hours_verify.setText(trainerList.get(position).getVerifyPractical_Hour());
                holder.no_of_batch_proposed_verify.setText(trainerList.get(position).getVerifyBatch_Proposed());
                holder.total_hours_verify.setText(trainerList.get(position).getVerifyTotal_hours());
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
     /*   holder.lab_count_verify.setText(trainerList.get(position).getVerifyLabs());
        holder.classroom_count_verify.setText(trainerList.get(position).getVerifyClass_Room());
        holder.coursecode_count_verify.setText(trainerList.get(position).getVerifyCourse_Code());
        holder.nsqf_count_verify.setText(trainerList.get(position).getVerifyNSQF_Level());
        holder.theoratical_hours_verify.setText(trainerList.get(position).getVerifyThe_Hours());
        holder.practical_hours_verify.setText(trainerList.get(position).getVerifyPractical_Hour());
        holder.no_of_batch_proposed_verify.setText(trainerList.get(position).getVerifyBatch_Proposed());
        holder.total_hours_verify.setText(trainerList.get(position).getVerifyTotal_hours());*/


        holder.lab_count_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                //   trainerList.get(position).setVerifyLabs(editable.toString());
                holder.lab_count_verify.setTag(position);
                trainerList.get(position).setVerifyLabs("");
                trainerList.get((Integer) holder.lab_count_verify.getTag()).setVerifyLabs(editable.toString());
                // holder.lab_count = editable.toString();
            }
        });
        holder.classroom_count_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                trainerList.get(position).setVerifyClass_Room(editable.toString());
            }
        });
        holder.coursecode_count_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                trainerList.get(position).setVerifyCourse_Code(editable.toString());
            }
        });
        holder.theoratical_hours_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                trainerList.get(position).setVerifyThe_Hours(editable.toString());
            }
        });
        holder.practical_hours_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                trainerList.get(position).setVerifyPractical_Hour(editable.toString());
            }
        });
        holder.total_hours_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                trainerList.get(position).setVerifyTotal_hours(editable.toString());
            }
        });

        holder.nsqf_count_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                trainerList.get(position).setVerifyNSQF_Level(editable.toString());
            }
        });

        holder.no_of_batch_proposed_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                trainerList.get(position).setVerifyBatch_Proposed(editable.toString());
            }
        });

        if (Course.equalsIgnoreCase("Course Details")) {

            holder.infrastructureName.setText(trainerList.get(position).getCourseName());
            holder.Center_name.setText(trainerList.get(position).getSectorID());
            holder.State_name.setText(trainerList.get(position).getTheoryHr());
            holder.class_room.setText(trainerList.get(position).getLabHr());
            holder.DistrictName.setText(trainerList.get(position).getHors());
            holder.NSQF_level.setText(trainerList.get(position).getNSQF());
            holder.no_of_batch.setText(trainerList.get(position).getNoOfBactch());
            holder.labs_course.setText(trainerList.get(position).getLabRoom());
            holder.classroom_course.setText(trainerList.get(position).getClassRoom());
            array_course = new ArrayList<>();

            Log.e("POSITION ", "" + position);
            holder.decision_Submit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.e("DECISION", holder.remarks_count + "& " + holder.desision + ", ");
                    if (Course.equalsIgnoreCase("Course Details")) {
                        array_course = new ArrayList<>();
                        Log.e("POSITION ", "" + position);
                        sendData("" + trainerList.get(position).getId(), trainerList.get(position).getCourseName(), trainerList.get(position).getVerifyCourse_Code(), trainerList.get(position).getVerifyThe_Hours(), trainerList.get(position).getVerifyPractical_Hour(), trainerList.get(position).getVerifyTotal_hours(), trainerList.get(position).getVerifyNSQF_Level(), trainerList.get(position).getVerifyBatch_Proposed(), trainerList.get(position).getVerifyLabs(), trainerList.get(position).getVerifyClass_Room());
                    }
                }
            });
            //  sendData("" + trainerList.get(position).getId(), trainerList.get(position).getCourseName(), trainerList.get(position).getVerifyCourse_Code(), trainerList.get(position).getVerifyThe_Hours(), trainerList.get(position).getVerifyPractical_Hour(), trainerList.get(position).getVerifyTotal_hours(), trainerList.get(position).getVerifyNSQF_Level(), trainerList.get(position).getVerifyBatch_Proposed(), trainerList.get(position).getVerifyLabs(), trainerList.get(position).getVerifyClass_Room());

        } else {
            holder.room_name.setText(""+Course);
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
            // GridLayoutManager availhorizontalLayoutManagaers_pv = new GridLayoutManager(getActivity(), mNoOfColumns);
            /* LinearLayoutManager availhorizontalLayoutManagaers_pv
                = new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false);
            holder.course_horizontal_recycler_view.setLayoutManager(availhorizontalLayoutManagaers_pv);*/

            holder.View_icon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //openFileChooseDialog();
                    Classrom_Lab_Image_Fragment classrom_lab_image_fragment = new Classrom_Lab_Image_Fragment();
                    Bundle bundle = new Bundle();
                    bundle.putString("Course_type", Course);
                   /* bundle.putSerializable("Classroom_Image",trainerList.get(position).getPrefilled_Image());
                    bundle.putSerializable("Classroom_Image_verify",trainerList.get(position).getVerified_Image());
                    */

                    session.setCourseId(""+trainerList.get(position).getCourseId());
                    session.setRoomId(""+trainerList.get(position).getRoomId());
                    bundle.putInt("POSITION", position);
                    bundle.putString("Course_name", trainerList.get(position).getCourseName());


                    classrom_lab_image_fragment.setArguments(bundle);
                    FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();

                    transactions.replace(R.id.flContent, (Fragment) classrom_lab_image_fragment).addToBackStack("tag").commit();
                    //  ((TrainingCenterActivity) context).captureImage(position, trainerList.get(position).getCourseName());
                }
            });
            try {
                if (trainerList.get(position).getRemarks().equalsIgnoreCase("null")) {
                    holder.remarks.setText("");
                } else {
                    holder.remarks.setText("" + trainerList.get(position).getRemarks());
                }
                if (!trainerList.get(position).getRemarks().equalsIgnoreCase("")) {
                    holder.remarks.setEnabled(false);
                    holder.remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
           /* try {
                if (trainerList.get(position).getRemarks().equalsIgnoreCase("null")) {
                    holder.remarks.setText("");
                } else {
                    holder.remarks.setText("" + trainerList.get(position).getRemarks());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            for (int k = 0; k < holder.decision_making.getCount(); k++) {
                if (holder.decision_making.getItemAtPosition(k).toString().equalsIgnoreCase(trainerList.get(position).getDecision())) {
                    holder.decision_making.setSelection(k);
                }
            }
            try {
                if (!trainerList.get(position).getDecision().equalsIgnoreCase("-Select-")) {
                    holder.remarks.setEnabled(false);
                    holder.remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
                    holder.decision_making.setEnabled(false);
                    holder.decision_making.setBackgroundColor(Color.parseColor("#D3D3D3"));
                    //  holder.decision_Submit.setVisibility(View.GONE);
                } else {
                    //  holder.decision_Submit.setVisibility(View.VISIBLE);
                }

            } catch (NullPointerException e) {
                e.printStackTrace();
            }
*/
            holder.decision_making.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {


                    holder.desision = holder.decision_making.getItemAtPosition(position).toString();


                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });
            holder.remarks.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @Override
                public void afterTextChanged(Editable editable) {
                    holder.remarks_count = editable.toString();
                }
            });

            holder.decision_Submit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.e("DECISION", holder.remarks_count + "& " + holder.desision + ", ");
                    if (Course.equalsIgnoreCase("Course Details")) {
                        array_course = new ArrayList<>();
                        Log.e("POSITION ", "" + position);
                        sendData("" + trainerList.get(position).getId(), trainerList.get(position).getCourseName(), trainerList.get(position).getVerifyCourse_Code(), trainerList.get(position).getVerifyThe_Hours(), trainerList.get(position).getVerifyPractical_Hour(), trainerList.get(position).getVerifyTotal_hours(), trainerList.get(position).getVerifyNSQF_Level(), trainerList.get(position).getVerifyBatch_Proposed(), trainerList.get(position).getVerifyLabs(), trainerList.get(position).getVerifyClass_Room());
                    } else if (Course.equalsIgnoreCase("Labs")) {
                        array_course = new ArrayList<>();
                        sendDataVerify("" + trainerList.get(position).getId(), trainerList.get(position).getCourseName(), trainerList.get(position).getVerifyCourse_Code(), trainerList.get(position).getVerifyThe_Hours(), trainerList.get(position).getVerifyPractical_Hour(), trainerList.get(position).getVerifyTotal_hours(), trainerList.get(position).getVerifyNSQF_Level(), trainerList.get(position).getVerifyBatch_Proposed(), trainerList.get(position).getVerifyLabs(), trainerList.get(position).getVerifyClass_Room());

                    } else {
                        array_course = new ArrayList<>();
                        sendDataVerify("" + trainerList.get(position).getId(), trainerList.get(position).getCourseName(), trainerList.get(position).getVerifyCourse_Code(), trainerList.get(position).getVerifyThe_Hours(), trainerList.get(position).getVerifyPractical_Hour(), trainerList.get(position).getVerifyTotal_hours(), trainerList.get(position).getVerifyNSQF_Level(), trainerList.get(position).getVerifyBatch_Proposed(), trainerList.get(position).getVerifyLabs(), trainerList.get(position).getVerifyClass_Room());

                    }
                    jArray = new JSONArray();
                    for (Map.Entry entrys : map_course.entrySet()) {
                        for (int i = 0; i < map_course.get(entrys.getKey()).size(); i++) {
                            JSONObject json_id = new JSONObject();
                            JSONObject jGroup = new JSONObject();// /sub Object
                            try {

                                jGroup.put("CourseID", map_course.get(entrys.getKey()).get(i).getId());
                                jGroup.put("CourseCode", map_course.get(entrys.getKey()).get(i).getSectorID());
                                jGroup.put("CourseName", map_course.get(entrys.getKey()).get(i).getCourseName());
                                jGroup.put("Length", map_course.get(entrys.getKey()).get(i).getLabHr());
                                jGroup.put("Width", map_course.get(entrys.getKey()).get(i).getTheoryHr());
                                jGroup.put("Area", map_course.get(entrys.getKey()).get(i).getHors());
                                if (Course.equalsIgnoreCase("Labs")) {
                                    jGroup.put("No_of_machines", map_course.get(entrys.getKey()).get(i).getClassRoom());
                                } else {
                                    jGroup.put("No_of_seats", map_course.get(entrys.getKey()).get(i).getClassRoom());
                                }
                                jGroup.put("Trai_Per_day", map_course.get(entrys.getKey()).get(i).getNoOfBactch());
                                jGroup.put("No_of_batch", map_course.get(entrys.getKey()).get(i).getLabRoom());
                                jGroup.put("no_of_cctv", map_course.get(entrys.getKey()).get(i).getNSQF());

                                jArray.put(jGroup);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    Log.e("COURSE ARRAY", "" + jArray.toString());

                    if (Course.equalsIgnoreCase("Labs")) {
                        try {
                            if (ConnectivityReceiver.isConnected()) {
                                setVerificationData(Course, session.getImagePath(), trainerList.get(position).getImageType(), trainerList.get(position).getImage_Verify(), trainerList.get(position).getImage_path());
                                Common.saveRemarks(context, "" + trainerList.get(position).getId(), "Course Details", Course, holder.desision, holder.remarks_count,Course);
                            } else {
                                Toast.makeText(context, "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        // Common.saveRemarks(context, "" + trainerList.get(position).getId(), "Course Details", "Labs",   holder.desision,  holder.remarks.getText().toString());
                    } else {
                        try {
                            if (ConnectivityReceiver.isConnected()) {
                                setVerificationData(Course, session.getImagePath(), trainerList.get(position).getImageType(), trainerList.get(position).getImage_Verify(), trainerList.get(position).getImage_path());
                                Common.saveRemarks(context, "" + trainerList.get(position).getId(), "Course Details", Course, holder.desision, holder.remarks_count,Course);
                            } else {
                                Toast.makeText(context, "Please Check Your Internet Connection", Toast.LENGTH_SHORT).show();

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }


                }
            });
            if (Course.equalsIgnoreCase("Labs")) {
                holder.no_of_seats.setText("No. of Machines");
            } else {
                holder.no_of_seats.setText("No. of Seats");
            }

            try {
                if (session.getImagePath() != null) {
                    Log.e("ADAPTER PATH", "file://" + session.getImagePosition() + "== " + session.getImagePath());
                }
                if (session.getImagePosition() == position) {
                   /* holder.course_imaage_list.add(session.getImagePath());
                    holder.CoursehorizontalgetAdapters = new HorizontalImageListAdapter(context, holder.course_imaage_list);
                    holder.course_horizontal_recycler_view.setAdapter(holder.CoursehorizontalgetAdapters);
                    holder.CoursehorizontalgetAdapters.notifyDataSetChanged();*/
                    notifyDataSetChanged();
                    Picasso.with(context).load("file://" + session.getImagePath()).into(holder.class_room_image);

                }
            } catch (Exception e) {
                holder.class_room_image.setImageResource(R.drawable.logo);
            }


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
