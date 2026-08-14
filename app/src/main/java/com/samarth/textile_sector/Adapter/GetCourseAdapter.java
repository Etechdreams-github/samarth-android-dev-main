package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.samarth.textile_sector.Model.CourseModel;
import com.samarth.textile_sector.R;


import java.util.ArrayList;


/**
 * Created by ravi on 25/5/16.
 */
public class GetCourseAdapter extends ArrayAdapter {
    private ArrayList<CourseModel> registerfor;

    private LayoutInflater linflater;

    public GetCourseAdapter(Context context, int spinner_registerfor_items, ArrayList<CourseModel> registerfor) {
        super(context, spinner_registerfor_items, registerfor);
        linflater = LayoutInflater.from(context);
        this.registerfor = registerfor;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        return getCustoView(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return getTransitView(position, convertView, parent);
    }

    public View getTransitView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = linflater.inflate(R.layout.spinner_sector_view, parent, false);
            viewHolder = new ViewHolder(convertView, position);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        viewHolder.itemTV.setText(registerfor.get(position).getCoursename());
        return convertView;
    }

    public View getCustoView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewholder;
        if (convertView == null) {
            convertView = linflater.inflate(R.layout.sector_items, parent, false);
            viewholder = new ViewHolder(convertView, position);
            convertView.setTag(viewholder);
        } else {
            viewholder = (ViewHolder) convertView.getTag();
        }
        try {
            viewholder.itemTV.setText(registerfor.get(position).getCoursename());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return convertView;
    }

    class ViewHolder {
        TextView itemTV;
        int position;

        ViewHolder(View v, int position) {

            itemTV = (TextView) v.findViewById(R.id.countrynameTV);
            this.position = position;
        }
    }


}

