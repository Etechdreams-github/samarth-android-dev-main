package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Fragment.ZoomFragment;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;
import com.squareup.picasso.Picasso;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

public class HumanResourcesAdapter extends ArrayAdapter<Infrastructure> {

    ArrayList<Infrastructure> trainerList;
    LayoutInflater vi;
    int Resource;
    ViewHolder holder;
    Context context;
    Session session;


    public HumanResourcesAdapter(Context context, int resource, ArrayList<Infrastructure> objects) {
        super(context, resource, objects);
        vi = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        Resource = resource;
        trainerList = objects;
        this.context = context;
        session = new Session(context);
    }

    static class ViewHolder {

        public TextView State_name, Center_name, infrastructureName, class_room, DistrictName, trainer_experience, trainer_training;
        LinearLayout View_icon, delete_icon;
        ImageView imageButton;
        long duration = 500;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        // convert view = design
        View v = convertView;
        if (v == null) {
            holder = new ViewHolder();
            v = vi.inflate(Resource, null);

            holder.infrastructureName = (TextView) v.findViewById(R.id.infrastructureName);
            holder.Center_name = (TextView) v.findViewById(R.id.Address);
            holder.State_name = (TextView) v.findViewById(R.id.State_name);

            holder.class_room = (TextView) v.findViewById(R.id.class_room);
            holder.DistrictName = (TextView) v.findViewById(R.id.DistrictName);
            holder.View_icon = (LinearLayout) v.findViewById(R.id.View_icon);
            holder.delete_icon = (LinearLayout) v.findViewById(R.id.delete_icon);
            holder.imageButton = (ImageView)v.findViewById(R.id.image_button);


            v.setTag(holder);
        } else {
            holder = (ViewHolder) v.getTag();
        }

        holder.infrastructureName.setText(trainerList.get(position).getInfrastructure_name());
        holder.Center_name.setText("" + trainerList.get(position).getTotal_Labs());
        holder.State_name.setText("" + trainerList.get(position).getTotal_ClassRoom());

        holder.class_room.setText("" + trainerList.get(position).getTrainingExperience());
        holder.DistrictName.setText("" + trainerList.get(position).getTrainingDone());
        try {
            Picasso.with(context).load("" + trainerList.get(position).getTrainingImage()).into(holder.imageButton);
        } catch (Exception e) {
            holder.imageButton.setImageResource(R.drawable.logo);
        }
        holder.imageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ZoomFragment zoomFragment=new ZoomFragment();
                Bundle bundle=new Bundle();
                holder.imageButton.buildDrawingCache();
                Bitmap bmp= holder.imageButton.getDrawingCache();
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                try {
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, stream);
                }catch (Exception e)
                {
                    e.printStackTrace();
                }
                byte[] byteArray = stream.toByteArray();
                bundle.putByteArray("ZOOMIMAGE",byteArray);
                zoomFragment.setArguments(bundle);
                session.setTrainerID(trainerList.get(position).getId());
              FragmentTransaction transactions = ((TrainingCenterActivity)context).getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) zoomFragment).addToBackStack("tag").commit();
            }
        });


        return v;
    }
}
