package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.samarth.textile_sector.Activity.MapsActivity;
import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.GeocodingLocation;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.MainActivity;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;

import java.util.ArrayList;

public class TrainingInfrastructureListAdapter extends ArrayAdapter<Infrastructure> {

    ArrayList<Infrastructure> trainerList;
    LayoutInflater vi;
    int Resource;
    ViewHolder holder;
    Session session;
    Context context;
    String locationAddress;
    String[] strings;
    StringBuilder stringBuilder;
    Intent intent;

    public TrainingInfrastructureListAdapter(Context context, int resource, ArrayList<Infrastructure> objects) {
        super(context, resource, objects);
        vi = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        Resource = resource;
        trainerList = objects;
        this.context = context;
        session = new Session(context);
    }

    static class ViewHolder {

        public TextView infrastructureIAName, Status, Address, DistrictName, State_name, Center_name, infrastructureName, class_room, lab_detail, trainer_experience, trainer_training;
        LinearLayout accept_lay, map, View_icon, delete_icon;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        // convert view = design
        View v = convertView;
        if (v == null) {
            holder = new ViewHolder();
            v = vi.inflate(Resource, null);

            holder.infrastructureName = (TextView) v.findViewById(R.id.infrastructureName);
            holder.infrastructureIAName = (TextView) v.findViewById(R.id.infrastructureIAName);

            holder.State_name = (TextView) v.findViewById(R.id.State_name);
            holder.Address = (TextView) v.findViewById(R.id.Address);
            holder.Status = (TextView) v.findViewById(R.id.Status);
            holder.lab_detail = (TextView) v.findViewById(R.id.lab_detail);
            holder.class_room = (TextView) v.findViewById(R.id.class_room);
            holder.DistrictName = (TextView) v.findViewById(R.id.DistrictName);
            holder.View_icon = (LinearLayout) v.findViewById(R.id.View_icon);
            holder.View_icon = (LinearLayout) v.findViewById(R.id.View_icon);
            holder.accept_lay = (LinearLayout) v.findViewById(R.id.accept_lay);
            holder.map = (LinearLayout) v.findViewById(R.id.map);
            // holder.delete_icon = (LinearLayout) v.findViewById(R.id.delete_icon);

            v.setTag(holder);
        } else {
            holder = (ViewHolder) v.getTag();
        }

        try {
            int pos = position + 1;
            holder.infrastructureIAName.setText(pos + ": " + trainerList.get(position).getIAInfrastructure_name());
            holder.infrastructureName.setText(trainerList.get(position).getInfrastructure_name());
            holder.Address.setText("" + trainerList.get(position).getAddress());
            holder.State_name.setText("" + trainerList.get(position).getState_Name());
            holder.DistrictName.setText("" + trainerList.get(position).getDistrict_name());
            holder.class_room.setText("" + trainerList.get(position).getTotal_ClassRoom());
            holder.lab_detail.setText("" + trainerList.get(position).getTotal_Labs());

            if (trainerList.get(position).getStatus().equalsIgnoreCase("-Select-")) {
                holder.Status.setText("Pending");
            } else {
                holder.Status.setText("" + trainerList.get(position).getStatus());
            }

        } catch (IndexOutOfBoundsException e) {

        }

        holder.View_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                if (Common.isNetworkAvailable(getContext())) {
                    Intent intent = new Intent(context, TrainingCenterActivity.class);
                    Log.e("CENTER_ID", "" + trainerList.get(position).getId());
                    session.setCenterID(trainerList.get(position).getId());
                    intent.putExtra("VIEW", "view");
                    context.startActivity(intent);
                    ((MainActivity) context).finish();
                } else {
                    Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }

            }
        });
        holder.accept_lay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, TrainingCenterActivity.class);
                Log.e("CENTER_ID", "" + trainerList.get(position).getId());
                session.setCenterID(trainerList.get(position).getId());
                intent.putExtra("VIEW", "accept");
                context.startActivity(intent);
                ((MainActivity) context).finish();
            }
        });
//        holder.accept_lay.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(context, TrainingCenterActivity.class);
//                Log.e("CENTER_ID", "" + trainerList.get(position).getId());
//                session.setCenterID(trainerList.get(position).getId());
//                context.startActivity(intent);
//                ((MainActivity) context).finish();
//
//            }
//        });
        holder.map.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GeocodingLocation locationAddress = new GeocodingLocation();
                locationAddress.getAddressFromLocation(trainerList.get(position).getAddress(),
                        getContext(), new GeocoderHandler());

                Intent intent = new Intent(context, MapsActivity.class);
                intent.putExtra("Address", trainerList.get(position).getAddress());
                context.startActivity(intent);

            }
        });


        return v;
    }

    public class GeocoderHandler extends Handler {
        @Override
        public void handleMessage(Message message) {

            switch (message.what) {
                case 1:
                    Bundle bundle = message.getData();
                    locationAddress = bundle.getString("address");
                    break;
                default:
                    locationAddress = null;
            }
            try {
                stringBuilder = new StringBuilder(locationAddress);
                strings = stringBuilder.toString().split(",");

                session.setLat(strings[0]);
                session.setLongitude(strings[1]);
            } catch (Exception e) {
                e.printStackTrace();
            }


        }
    }
}