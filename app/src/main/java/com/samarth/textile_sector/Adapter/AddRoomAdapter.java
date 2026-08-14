package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.samarth.textile_sector.Activity.UpdateAddRoom;
import com.samarth.textile_sector.Common.SessionManager;
import com.samarth.textile_sector.Model.AddRoomModel;
import com.samarth.textile_sector.R;

import java.util.ArrayList;


/**
 * @author anfer
 */
public class AddRoomAdapter extends ArrayAdapter<AddRoomModel> {
    ArrayList<AddRoomModel> addRoomArrayList;
    LayoutInflater vi;
    int Resource;
    Context context;
    ViewHolder holder;
    SessionManager sessionManager;
    Boolean ViewClick = false;

    public AddRoomAdapter(Context context, int resource, ArrayList<AddRoomModel> objects) {
        super(context, resource, objects);
        vi = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        Resource = resource;
        addRoomArrayList = objects;
        this.context = context;
        sessionManager = new SessionManager(context);
    }

    static class ViewHolder {


        public TextView txtDeleteAddRoom,txtUpdateRoom,candidate_details, training_hours_per_day, theoretical_training, practical_training, remarks,
                dom_details, machint_tupe_proposed, mc_avalable_report, total_training_hour, contactnumber_details;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        // convert view = design
        View v = convertView;
        if (v == null) {
            holder = new ViewHolder();
            v = vi.inflate(Resource, null);

            holder.txtDeleteAddRoom = (TextView) v.findViewById(R.id.delete_add_room);
            holder.txtUpdateRoom = (TextView)v.findViewById(R.id.update_add_room);
//            holder.candidate_details = (TextView) v.findViewById(R.id.candidate_details);
//            holder.dom_details = (TextView) v.findViewById(R.id.dom_details);
//            holder.contactnumber_details = (TextView) v.findViewById(R.id.contactnumber_details);
//            holder.machint_tupe_proposed = (TextView) v.findViewById(R.id.machint_tupe_proposed);
//            holder.mc_avalable_report = (TextView) v.findViewById(R.id.mc_avalable_report);
//            holder.total_training_hour = (TextView) v.findViewById(R.id.total_training_hour);
//            holder.training_hours_per_day = (TextView) v.findViewById(R.id.training_hours_per_day);
//            holder.theoretical_training = (TextView) v.findViewById(R.id.theoretical_training);
//            holder.practical_training = (TextView) v.findViewById(R.id.practical_training);
//            holder.remarks = (TextView) v.findViewById(R.id.remarks);
            v.setTag(holder);

        } else {
            holder = (ViewHolder) v.getTag();
        }


        holder.txtDeleteAddRoom.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                addRoomArrayList.remove(position);
                notifyDataSetChanged();
            }
        });

        holder.txtUpdateRoom.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
               Intent intent = new Intent(getContext(), UpdateAddRoom.class);
               context.startActivity(intent);
            }
        });


        return v;
    }
}




