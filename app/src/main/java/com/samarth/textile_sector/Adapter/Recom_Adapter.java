package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.MyProgressDialog;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Fragment.RecommondedFragment;
import com.samarth.textile_sector.Model.RecomModel;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import com.samarth.textile_sector.Activity.MyApplication;
import okhttp3.RequestBody;

public class Recom_Adapter extends ArrayAdapter<RecomModel> {

    ArrayList<RecomModel> trainerList;
    LayoutInflater vi;
    int Resource;
    String realPath;
     ViewHolder holder;
    JSONArray jArray;
    Context context;
    Session session;
    ArrayList<RecomModel> array_course;
    private Bitmap mBitmap;
    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    private static final int REQUEST_GALLERY = 1002;

    private final CharSequence[] items = {"Take Photo"};
    private LinearLayout upload_total_classromm;
    private Uri selectedImageUri;
    String Course;

    HashMap<String, ArrayList<RecomModel>> map_course;

    public Recom_Adapter(@NonNull Context context, int resource, @NonNull ArrayList<RecomModel> objects, String Course) {
        super(context, resource, objects);
        vi = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        Resource = resource;
        trainerList = objects;
        this.context = context;
        this.Course = Course;
        map_course = new HashMap<>();
        array_course = new ArrayList<>();
        session = new Session(context);

    }

    @Override
    public int getCount() {
        return trainerList.size();
    }

     class ViewHolder {

        public TextView sector, course, machine, no_of_seats, seats, classroom_course, NSQF_level, labs_course, State_name, Center_name, infrastructureName, class_room, DistrictName, trainer_experience, trainer_training;
        public  EditText remarks, course_verify, machine_verify, sector_verify, seats_verify;
        public Button decision_Submit;
        public  String course_verify_String, sector_verify_String="", seats_verify_String, machine_verify_String,remarks_string="";

    }

    @NonNull
    @Override
    public View getView(final int position, @Nullable View convertView, @NonNull ViewGroup parent) {
       // View v = convertView;
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = vi.inflate(Resource, parent, false);

            holder.sector = (TextView) convertView.findViewById(R.id.sector);
            holder.course = (TextView) convertView.findViewById(R.id.course);
            holder.machine = (TextView) convertView.findViewById(R.id.machine);
            holder.seats = (TextView) convertView.findViewById(R.id.seats);

            holder.sector_verify = (EditText) convertView.findViewById(R.id.sector_verify);
            holder.course_verify = (EditText) convertView.findViewById(R.id.course_verify);
            holder.machine_verify = (EditText) convertView.findViewById(R.id.machine_verify);
            holder.seats_verify = (EditText) convertView.findViewById(R.id.seats_verify);
            holder.remarks = (EditText) convertView.findViewById(R.id.remarks);
            holder.decision_Submit = (Button) convertView.findViewById(R.id.decision_Submit);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        holder.sector_verify.setEnabled(false);
        holder.course_verify.setEnabled(false);
        holder.machine_verify.setEnabled(false);
        holder.seats_verify.setEnabled(false);
        Log.e("TRAINER LIST", "" + trainerList.size());
        holder.sector_verify.setBackgroundColor(Color.parseColor("#D3D3D3"));
        holder.course_verify.setBackgroundColor(Color.parseColor("#D3D3D3"));
        holder.machine_verify.setBackgroundColor(Color.parseColor("#D3D3D3"));
        holder.seats_verify.setBackgroundColor(Color.parseColor("#D3D3D3"));

        holder.sector.setEnabled(false);
        holder.course.setEnabled(false);
        holder.machine.setEnabled(false);
        holder.seats.setEnabled(false);
        Log.e("TRAINER LIST", "" + trainerList.size());
       /* holder.sector.setBackgroundColor(Color.parseColor("#D3D3D3"));
        holder.course.setBackgroundColor(Color.parseColor("#D3D3D3"));
        holder.machine.setBackgroundColor(Color.parseColor("#D3D3D3"));
        holder.seats.setBackgroundColor(Color.parseColor("#D3D3D3"));
*/

        holder.sector.setText(trainerList.get(position).getSector());
            int pos=position+1;
        holder.course.setText(pos+": "+trainerList.get(position).getCourse());
        holder.machine.setText(trainerList.get(position).getNoofmachine());
        holder.seats.setText(trainerList.get(position).getSeats());
        if(holder.sector_verify.getTag()!=null) {

        }else {
            holder.sector_verify.setTag(trainerList.get(position).getSector_verify());
            holder.sector_verify .setText((String) holder.sector_verify.getTag());
            holder.remarks.setText(trainerList.get(position).getRemarks());
            if(!trainerList.get(position).getRemarks().equalsIgnoreCase(""))
            {
                holder.remarks.setEnabled(false);
                holder.remarks.setBackgroundColor(Color.parseColor("#D3D3D3"));
            }
            holder.course_verify .setText(trainerList.get(position).getCourse_verify());
            holder.machine_verify.setText(trainerList.get(position).getMachine_verify());
            holder.seats_verify.setText(trainerList.get(position).getSeats_verify());
        }
        /*holder.sector_verify.setTag(trainerList.get(position).getSector_verify());
        holder.sector_verify .setText((String) holder.sector_verify.getTag());*/
      /*  holder.sector_verify .setText(trainerList.get(position).getSector_verify());

        holder.course_verify .setText(trainerList.get(position).getCourse_verify());
        holder.machine_verify.setText(trainerList.get(position).getMachine_verify());
        holder.seats_verify.setText(trainerList.get(position).getSeats_verify());*/


        holder.sector_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                holder.sector_verify.setTag(position);
                trainerList.get(position).setSector_verify("");
                holder.sector_verify_String=editable.toString();
                trainerList.get((Integer)holder.sector_verify.getTag()).setSector_verify(editable.toString());
            }
        });
        holder.course_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                holder.course_verify.setTag(R.id.course_verify);
                trainerList.get(position).setCourse_verify(editable.toString());
            }
        });
        holder.machine_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                holder.machine_verify.setTag(R.id.machine_verify);
                trainerList.get(position).setMachine_verify(editable.toString());
            }
        });
        holder.seats_verify.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                holder.seats_verify.setTag(R.id.seats_verify);
                trainerList.get(position).setSeats_verify(editable.toString());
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
                holder.remarks.setTag(R.id.remarks);
               holder.remarks_string=editable.toString();
            }
        });
        if (Course.equalsIgnoreCase("course")) {
            holder.decision_Submit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    array_course = new ArrayList<>();
                    Log.e("Remarks",""+holder.remarks.getText().toString());
                    try {
                            if(holder.remarks_string.equalsIgnoreCase(""))
                            {
                                Toast.makeText(context,"Please enter remarks in particular Course & Sector . ",Toast.LENGTH_SHORT).show();
                            }
                            else {
                                setVerificationData(trainerList.get(position).getCourseId(),holder.remarks_string);
                            }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    //sendData("" + trainerList.get(position).getId(), trainerList.get(position).getSector_verify(), trainerList.get(position).getCourse_verify(), trainerList.get(position).getMachine_verify(), trainerList.get(position).getSeats_verify());


                }
            });



        }

        return convertView;
    }
    private void setVerificationData( String course_id,String remarks) throws Exception {

        MyProgressDialog.showDialog(context);

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)


                .addFormDataPart("user_id", session.getUserID())
                .addFormDataPart("device_id", session.getDeviceId(context))
                .addFormDataPart("tc_id", "" + session.getCenterID())
                .addFormDataPart("pia_id", "" + session.getORGID())
                .addFormDataPart("course_id", course_id)
                .addFormDataPart("remarks", remarks)


                .build();
        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(CommonUrl.RECOMMENDATION_REMARKS)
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
    public void sendData(String id, String sector, String course, String noofmachine, String seats) {
        RecomModel RecomModel = new RecomModel();
        RecomModel.setId(id);
        RecomModel.setSector(sector);
        RecomModel.setCourse(course);
        RecomModel.setNoofmachine(noofmachine);
        RecomModel.setSeats(seats);
        array_course.add(RecomModel);
        RecommondedFragment.map_course.put(id, array_course);
        Log.e("COURSE DETAILS", "" + RecommondedFragment.map_course);
    }
}
