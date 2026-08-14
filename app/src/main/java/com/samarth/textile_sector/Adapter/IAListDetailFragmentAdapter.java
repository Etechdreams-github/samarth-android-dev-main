package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Fragment.TrainingInfrastructureListFragment;
import com.samarth.textile_sector.MainActivity;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;

import java.util.ArrayList;

public class IAListDetailFragmentAdapter extends ArrayAdapter<Infrastructure> {

    ArrayList<Infrastructure> trainerList;
    LayoutInflater vi;
    int Resource;
    ViewHolder holder;
    Context context;
    Session session;


    public IAListDetailFragmentAdapter(Context context, int resource, ArrayList<Infrastructure> objects) {
        super(context, resource, objects);
        vi = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        Resource = resource;
        trainerList = objects;
        this.context = context;
        session = new Session(context);
    }

    static class ViewHolder {

        public TextView lab_detail, Status, State_name, Center_name, infrastructureName, class_room, DistrictName, trainer_experience, trainer_training;
        LinearLayout View_icon, delete_icon,ia_layout;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        // convert view = design
        View v = convertView;
        if (v == null) {
            holder = new ViewHolder();
            v = vi.inflate(Resource, null);

            holder.infrastructureName = (TextView) v.findViewById(R.id.infrastructureName);

            holder.State_name = (TextView) v.findViewById(R.id.State_name);
            holder.Center_name = (TextView) v.findViewById(R.id.Address);
            holder.Status = (TextView) v.findViewById(R.id.Status);
            holder.lab_detail = (TextView) v.findViewById(R.id.lab_detail);
            holder.class_room = (TextView) v.findViewById(R.id.class_room);
            holder.DistrictName = (TextView) v.findViewById(R.id.DistrictName);
            holder.View_icon = (LinearLayout) v.findViewById(R.id.View_icon);
            holder.ia_layout = (LinearLayout) v.findViewById(R.id.ia_layout);
            holder.delete_icon = (LinearLayout) v.findViewById(R.id.delete_icon);

            v.setTag(holder);
        } else {
            holder = (ViewHolder) v.getTag();
        }
        int pos = position + 1;
        if(position%2==0)
        {
            holder.ia_layout.setBackgroundResource(R.drawable.button_rounded_corners_red);
        }
        else
        {
            holder.ia_layout.setBackgroundResource(R.drawable.button_rounded_corners_blue);
        }
        holder.infrastructureName.setText(pos + ": " + trainerList.get(position).getInfrastructure_name());
        holder.Center_name.setText("" + trainerList.get(position).getCenter_Name());
        holder.State_name.setText("" + trainerList.get(position).getState_Name());
        holder.DistrictName.setText("" + trainerList.get(position).getTotal_count());

        holder.Status.setText("" + trainerList.get(position).getTotal_ClassRoom());
        holder.lab_detail.setVisibility(View.GONE);
        holder.class_room.setVisibility(View.GONE);
        holder.View_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (Common.isNetworkAvailable(getContext())) {
                    session.setIAName(trainerList.get(position).getInfrastructure_name());
                    session.setOrgID(trainerList.get(position).getId());
                    FragmentTransaction transactions = ((MainActivity) context).getSupportFragmentManager().beginTransaction();
                    transactions.replace(R.id.flContent, (Fragment) TrainingInfrastructureListFragment.newInstance()).addToBackStack("tag").commit();
                } else {
                    Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        });
        holder.delete_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

        return v;
    }
}
