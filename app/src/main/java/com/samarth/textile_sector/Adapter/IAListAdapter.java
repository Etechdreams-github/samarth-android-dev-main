package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Fragment.IAListDetailFragment;
import com.samarth.textile_sector.MainActivity;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;

import java.util.ArrayList;

public class IAListAdapter extends ArrayAdapter<Infrastructure> {

    ArrayList<Infrastructure> trainerList;
    LayoutInflater vi;
    int Resource;
    TrainingInfrastructureListAdapter.ViewHolder holder;
    Session session;
    Context context;


    public IAListAdapter(Context context, int resource, ArrayList<Infrastructure> objects) {
        super(context, resource, objects);
        vi = (LayoutInflater) context .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        Resource = resource;
        trainerList = objects;
        this.context=context;
        session=new Session(context);
    }

    static class ViewHolder {

        public TextView infrastructureName, class_room, lab_detail, trainer_experience, trainer_training;
        LinearLayout View_icon,delete_icon;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        // convert view = design
        View v = convertView;
        if (v == null) {
            holder = new TrainingInfrastructureListAdapter.ViewHolder();
            v = vi.inflate(Resource, null);

            holder.infrastructureName = (TextView) v.findViewById(R.id.infrastructureName);
            holder.class_room = (TextView) v.findViewById(R.id.class_room);
            holder.lab_detail = (TextView) v.findViewById(R.id.lab_detail);
            holder.View_icon = (LinearLayout) v.findViewById(R.id.View_icon);
            holder.delete_icon = (LinearLayout) v.findViewById(R.id.delete_icon);

            v.setTag(holder);
        } else {
            holder = (TrainingInfrastructureListAdapter.ViewHolder) v.getTag();
        }

        holder.infrastructureName.setText(trainerList.get(position).getInfrastructure_name());
        holder.class_room.setText("No. Of Center  "+trainerList.get(position).getTotal_ClassRoom());
        holder.lab_detail.setText(" "+trainerList.get(position).getTotal_Labs());
        holder.View_icon .setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                session.setOrgID(trainerList.get(position).getId());
                FragmentTransaction transactions = ((MainActivity)context).getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) IAListDetailFragment.newInstance()).addToBackStack("tag").commit();
            }
        });
        holder.delete_icon .setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

        return v;
    }
}
