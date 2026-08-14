package com.samarth.textile_sector.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.samarth.textile_sector.Activity.LiveTrainingCenterVerificationActivity;
import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;

public class LiveImplementingPartnerAdapter extends RecyclerView.Adapter<LiveImplementingPartnerAdapter.ViewHolder> {

    List<Infrastructure> trainerList;
    Context context;
    public LiveImplementingPartnerAdapter(Context context, List<Infrastructure> trainerList) {
        this.trainerList = trainerList;
        this.context = context;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView infrastructureNameTV;
        private final TextView stateTV;
        private final TextView districtTV;
        private final TextView schemeTypeTV;
        private final TextView noOfTcTV;
        private final TextView tcTv;

        public ViewHolder(View view) {
            super(view);

            infrastructureNameTV = (TextView) view.findViewById(R.id.infrastructureName);
            stateTV = (TextView) view.findViewById(R.id.State_name);
            districtTV = (TextView) view.findViewById(R.id.Address);
            schemeTypeTV = (TextView) view.findViewById(R.id.scheme_type);
            noOfTcTV = (TextView) view.findViewById(R.id.no_of_training_center);
            tcTv = (TextView) view.findViewById(R.id.view_list);

        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.ialist_fragement_item, viewGroup, false);

        return new ViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {

        final Infrastructure infrastructure = trainerList.get(position);
        viewHolder.infrastructureNameTV.setText((position+1) + ": " + infrastructure.getInfrastructure_name());
        viewHolder.stateTV.setText(infrastructure.getState_Name());
        viewHolder.districtTV.setText(infrastructure.getCenter_Name());
        viewHolder.schemeTypeTV.setText(infrastructure.getSchemeId() == 2 ? "Upskilling" : "Entry Level");
        viewHolder.noOfTcTV.setText(infrastructure.getTotal_count());
        viewHolder.tcTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (Common.isNetworkAvailable(context)) {
                    Intent intent = new Intent(context, LiveTrainingCenterVerificationActivity.class);
                    intent.putExtra("ip_name", infrastructure.getInfrastructure_name());
                    intent.putExtra("ip_id", infrastructure.getId());
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return trainerList.size();
    }
}

