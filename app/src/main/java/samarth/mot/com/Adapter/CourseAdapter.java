package samarth.mot.com.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import samarth.mot.com.Common.CommonUrl;
import samarth.mot.com.Common.SSLTrustHelper;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Common.SessionManager;
import samarth.mot.com.Model.CourseSpinnerModel;
import samarth.mot.com.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


/**
 * @author anfer
 */
public class CourseAdapter extends ArrayAdapter<CourseSpinnerModel> {
    ArrayList<CourseSpinnerModel> walletList;
    LayoutInflater vi;
    int Resource;
    Context context;
    ViewHolder holder;
    SessionManager sessionManager;
    String tcID;

    Session session;

    public CourseAdapter(Context context, int resource, ArrayList<CourseSpinnerModel> objects) {
        super(context, resource, objects);

        vi = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        Resource = resource;
        walletList = objects;
        this.context = context;
        sessionManager = new SessionManager(context);
        session = new Session(context);
    }

    static class ViewHolder {

        public LinearLayout delete;
        public TextView courseCodeList, training_hours_per_day, theoretical_training, practical_training, remarks,
                theoriticalHoursTraining, courseList, courseTotalHourList, total_training_hour, practicalHourList;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        // convert view = design
        View v = convertView;
        if (v == null) {
            holder = new ViewHolder();
            v = vi.inflate(Resource, null);

            holder.delete = (LinearLayout) v.findViewById(R.id.delete_add_course_list);
            holder.courseCodeList = (TextView) v.findViewById(R.id.course_code_list);
            holder.theoriticalHoursTraining = (TextView) v.findViewById(R.id.theoriticat_hours_training);
            holder.practicalHourList = (TextView) v.findViewById(R.id.practical_hour_list);
            holder.courseList = (TextView) v.findViewById(R.id.course_list);
            holder.courseTotalHourList = (TextView) v.findViewById(R.id.course_total_hour_list);
            holder.total_training_hour = (TextView) v.findViewById(R.id.total_training_hour);
            holder.training_hours_per_day = (TextView) v.findViewById(R.id.training_hours_per_day);
            holder.theoretical_training = (TextView) v.findViewById(R.id.theoretical_training);
            holder.practical_training = (TextView) v.findViewById(R.id.practical_training);
            holder.remarks = (TextView) v.findViewById(R.id.remarks);
            v.setTag(holder);

        } else {
            holder = (ViewHolder) v.getTag();
        }

        holder.courseCodeList.setText(walletList.get(position).getSectorID());
        holder.theoriticalHoursTraining.setText(walletList.get(position).getTheoryHr());
        holder.practicalHourList.setText(walletList.get(position).getLabHr());
        holder.courseList.setText(walletList.get(position).getCourseName());
        holder.courseTotalHourList.setText(walletList.get(position).getHors());

        holder.delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                tcID = walletList.get(position).getTcid();

                final android.app.Dialog dialog = new android.app.Dialog(getContext());
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setCancelable(true);
                dialog.setContentView(R.layout.eod_third_dialog);

                dialog.show();

                ImageView imEodCloseThird = (ImageView) dialog.findViewById(R.id.imEodCloseThird);
                Button buttonDelete = (Button) dialog.findViewById(R.id.delete);
                Button buttonCancel = (Button) dialog.findViewById(R.id.cancel);

                imEodCloseThird.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.onBackPressed();


                    }
                });
                buttonDelete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        deleteAddCourse();
                        walletList.remove(position);
                        notifyDataSetChanged();
                        dialog.onBackPressed();
                    }
                });
                buttonCancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.onBackPressed();


                    }
                });


            }
        });

        return v;
    }


    private void deleteAddCourse() {
        RequestQueue queue = Volley.newRequestQueue(context, SSLTrustHelper.getTrustAllStack());
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.GET_COURSE_COURSE_List_DELETE,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {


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
                params.put("device_id", "C9E6ECBA-6437-4D28-B853-733772FFBE19");
                params.put("traingcentercourseid", tcID);
               // params.put("courseid", AddCourses.courseID);
                params.put("centerid", session.getCenterID());

                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }


}




