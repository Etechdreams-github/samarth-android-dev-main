package samarth.mot.com.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import samarth.mot.com.Activity.LiveBatchVerificationActivity;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Model.Infrastructure;
import samarth.mot.com.R;

public class LiveTrainingCenterAdapter extends RecyclerView.Adapter<LiveTrainingCenterAdapter.ViewHolder> {

    List<Infrastructure> trainingCenterList;
    Context context;
    String ipId;
    String ipName;
    public LiveTrainingCenterAdapter(Context context, List<Infrastructure> trainingCenterList, String ipId, String ipName) {
        this.trainingCenterList = trainingCenterList;
        this.context = context;
        this.ipId = ipId;
        this.ipName = ipName;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView infrastructureNameTV;
        private final TextView trainingCenterTV;
        private final TextView stateTV;
        private final TextView districtTV;
        private final TextView noOfBatchesTV;
        private final TextView batchTv;

        public ViewHolder(View view) {
            super(view);

            infrastructureNameTV = (TextView) view.findViewById(R.id.infrastructureIAName);
            trainingCenterTV = (TextView) view.findViewById(R.id.infrastructureName);
            stateTV = (TextView) view.findViewById(R.id.State_name);
            districtTV = (TextView) view.findViewById(R.id.DistrictName);
            noOfBatchesTV = (TextView) view.findViewById(R.id.no_of_batch);
            batchTv = (TextView) view.findViewById(R.id.view_list);

        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.live_tc_item, viewGroup, false);

        return new ViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {

        final Infrastructure infrastructure = trainingCenterList.get(position);
        viewHolder.infrastructureNameTV.setText((position+1) + ": " + ipName);
        viewHolder.trainingCenterTV.setText(infrastructure.getInfrastructure_name());
        viewHolder.stateTV.setText(infrastructure.getState_Name());
        viewHolder.districtTV.setText(infrastructure.getCenter_Name());
        viewHolder.noOfBatchesTV.setText(infrastructure.getTotal_count());
        viewHolder.batchTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (Common.isNetworkAvailable(context)) {
                    Intent intent = new Intent(context, LiveBatchVerificationActivity.class);
                    intent.putExtra("ip_id", ipId);
                    intent.putExtra("ip_name", ipName);
                    intent.putExtra("tc_id", infrastructure.getId());
                    intent.putExtra("tc_name", infrastructure.getInfrastructure_name());
                    intent.putExtra("tc", infrastructure);

                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return trainingCenterList.size();
    }
}

