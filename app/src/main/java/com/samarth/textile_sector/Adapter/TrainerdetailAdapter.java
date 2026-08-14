package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.samarth.textile_sector.Model.Trainer;
import com.samarth.textile_sector.R;

import java.util.ArrayList;


/**
 * @author anfer
 */
public class TrainerdetailAdapter extends ArrayAdapter<Trainer> {

    ArrayList<Trainer> trainerList;
    LayoutInflater vi;
    int Resource;
    ViewHolder holder;


    public TrainerdetailAdapter(Context context, int resource, ArrayList<Trainer> objects) {
        super(context, resource, objects);
        vi = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        Resource = resource;
        trainerList = objects;
    }

    static class ViewHolder {

        public TextView trainer_name,trainer_age,trainer_qualification,trainer_experience,trainer_training;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // convert view = design
        View v = convertView;
        if (v == null) {
            holder = new ViewHolder();
            v = vi.inflate(Resource, null);

            holder.trainer_name = (TextView) v.findViewById(R.id.trainer_name);
            holder.trainer_age = (TextView) v.findViewById(R.id.trainer_age);
            holder.trainer_qualification = (TextView) v.findViewById(R.id.trainer_qualification);
            holder.trainer_experience = (TextView) v.findViewById(R.id.trainer_exp);
            holder.trainer_training = (TextView) v.findViewById(R.id.trainer_training);

            v.setTag(holder);
        } else {
            holder = (ViewHolder) v.getTag();
        }

        holder.trainer_name.setText(trainerList.get(position).getTrainerName());
        holder.trainer_age.setText(trainerList.get(position).getTrainerAge());
        holder.trainer_qualification.setText(trainerList.get(position).getTrainerQualification());
        holder.trainer_experience.setText(trainerList.get(position).getTrainerExperience());
        holder.trainer_training.setText(trainerList.get(position).getTrainerTraining());

        return v;
    }
}




