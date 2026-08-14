package com.samarth.textile_sector.Adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.samarth.textile_sector.Activity.PastExperience;
import com.samarth.textile_sector.Model.PastExperienceModel;
import com.samarth.textile_sector.R;

import java.util.ArrayList;

/**
 * @author anfer
 */
public class PastExperienceAdapter extends BaseAdapter {
    public ArrayList<PastExperienceModel> productList;
    Activity activity;

    public PastExperienceAdapter(Activity activity, ArrayList<PastExperienceModel> productList) {
        super();
        this.activity = activity;
        this.productList = productList;
    }

    @Override
    public int getCount() {
        return productList.size();
    }

    @Override
    public Object getItem(int position) {
        return productList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    private class ViewHolder {
        TextView mSNo;
        TextView mProduct;
        TextView mCategory;
        TextView mPrice, txtSchemeName, txtDuration, txtNumberPlacment, txtRrainedCandidate;
        ImageView imgeViewPastTrainingEdit;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        ViewHolder holder;
        LayoutInflater inflater = activity.getLayoutInflater();

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.past_exp_listview_row, null);
            holder = new ViewHolder();
            holder.mSNo = (TextView) convertView.findViewById(R.id.sNo);
            holder.mProduct = (TextView) convertView.findViewById(R.id.product);
            holder.mCategory = (TextView) convertView.findViewById(R.id.category);
            holder.mPrice = (TextView) convertView.findViewById(R.id.price);
            holder.txtSchemeName = (TextView) convertView.findViewById(R.id.scheme_name);
            holder.txtDuration = (TextView) convertView.findViewById(R.id.duration);
            holder.txtRrainedCandidate = (TextView) convertView.findViewById(R.id.trained_candidate);
            holder.txtNumberPlacment = (TextView) convertView.findViewById(R.id.number_placment);
            holder.imgeViewPastTrainingEdit = (ImageView) convertView.findViewById(R.id.past_training_edit);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        PastExperienceModel item = productList.get(position);
        holder.mSNo.setText(item.getsNo().toString());
        holder.mProduct.setText(item.getYear().toString());
        holder.mCategory.setText(item.getWorkOder().toString());
        holder.mPrice.setText(item.getCourse().toString());
        holder.txtRrainedCandidate.setText(item.getScheme().toString());
        holder.txtSchemeName.setText(item.getScheme().toString());
        holder.txtDuration.setText(item.getDurationTraining().toString());
        holder.txtRrainedCandidate.setText(item.getTrainedCandidate().toString());
        holder.txtNumberPlacment.setText(item.getNumberPlacement().toString());


        holder.imgeViewPastTrainingEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PastExperience.linearLayoutAddProjectTittle.setVisibility(View.VISIBLE);
                PastExperience.linearLayoutTopField.setVisibility(View.VISIBLE);
                PastExperience.buttonUpdate.setVisibility(View.VISIBLE);
                PastExperience.horizontalScrollView.setVisibility(View.GONE);
                PastExperience.buttonNext.setVisibility(View.GONE);
            }
        });

        return convertView;
    }

}