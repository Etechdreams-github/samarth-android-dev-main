package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Model.FinalReportModel;
import com.samarth.textile_sector.R;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.HashMap;

public class FinalReort_Adapter extends ArrayAdapter<FinalReportModel> {

    ArrayList<FinalReportModel> trainerList;
    LayoutInflater vi;
    int Resource;
    String realPath;
    ViewHolder holder;
    JSONArray jArray;
    Context context;
    Session session;
    ArrayList<FinalReportModel> array_course;
    private Bitmap mBitmap;
    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_CAMERA_PERMISSION = 1;
    private static final int REQUEST_GALLERY = 1002;

    private final CharSequence[] items = {"Take Photo"};
    private LinearLayout upload_total_classromm;
    private Uri selectedImageUri;
    String Course;

    HashMap<String, ArrayList<FinalReportModel>> map_course;

    public FinalReort_Adapter(@NonNull Context context, int resource, @NonNull ArrayList<FinalReportModel> objects, String Course) {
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

        public TextView sector, course, capacity;
        public EditText remarks;


    }

    @NonNull
    @Override
    public View getView(final int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        // View v = convertView;
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = vi.inflate(Resource, parent, false);

            holder.sector = (TextView) convertView.findViewById(R.id.report_course_name);
            holder.course = (TextView) convertView.findViewById(R.id.report_sector_name);
            holder.capacity = (TextView) convertView.findViewById(R.id.report_capacity_name);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }


        holder.sector.setText(trainerList.get(position).getSector());
        holder.course.setText(trainerList.get(position).getCourse());
        holder.capacity.setText(trainerList.get(position).getCapacity());


        return convertView;
    }

}
