package samarth.mot.com.Adapter;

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

import samarth.mot.com.Activity.LiveTrainingCenterVerificationActivity;
import samarth.mot.com.Activity.LiveVerificationFormActivity;
import samarth.mot.com.Common.Common;
import samarth.mot.com.Model.Batch;
import samarth.mot.com.Model.Infrastructure;
import samarth.mot.com.R;

public class LiveBatchAdapter extends RecyclerView.Adapter<LiveBatchAdapter.ViewHolder> {

    List<Batch> batchList;
    Context context;
    Infrastructure infrastructure;
    public LiveBatchAdapter(Context context, List<Batch> batchList, Infrastructure infrastructure) {
        this.batchList = batchList;
        this.context = context;
        this.infrastructure = infrastructure;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView trainingCenterTV;
        private final TextView batchIdTV;
        private final TextView batchStartDateTV;
        private final TextView batchEndDateTV;
        private final TextView auditTv;

        public ViewHolder(View view) {
            super(view);

            trainingCenterTV = (TextView) view.findViewById(R.id.training_center);
            batchIdTV = (TextView) view.findViewById(R.id.batch_id);
            batchStartDateTV = (TextView) view.findViewById(R.id.batch_start_date);
            batchEndDateTV = (TextView) view.findViewById(R.id.batch_end_date);
            auditTv = (TextView) view.findViewById(R.id.view_list);

        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.live_batch_item, viewGroup, false);

        return new ViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {

        final Batch batch = batchList.get(position);
        viewHolder.trainingCenterTV.setText((position+1) + ": " + batch.getTrainingCenterName());
        viewHolder.batchIdTV.setText(batch.getId());
        viewHolder.batchStartDateTV.setText(batch.getBatchStartTime());
        viewHolder.batchEndDateTV.setText(batch.getBatchEndTime());
        viewHolder.auditTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (Common.isNetworkAvailable(context)) {
                    Intent intent = new Intent(context, LiveVerificationFormActivity.class);
                    intent.putExtra("ip_id", batch.getIPID());
                    intent.putExtra("ip_name", batch.getName());
                    intent.putExtra("tc_id", batch.getTCID());
                    intent.putExtra("tc_name", batch.getTrainingCenterName());
                    intent.putExtra("type_of_center", infrastructure.getTypeOfCenter());
                    intent.putExtra("batch_id", batch.getId());
                    intent.putExtra("no_of_trainee", String.valueOf(batch.getTotalStudents()));
                    intent.putExtra("batch_start_date", batch.getBatchStartTime());
                    intent.putExtra("batch_end_date", batch.getBatchEndTime());
                    intent.putExtra("course_name", batch.getCourseName());
                    intent.putExtra("coordinator_name", infrastructure.getCoordinatorName());
                    intent.putExtra("coordinator_mobile", infrastructure.getCoordinatorMobile());
                    intent.putExtra("coordinator_email", infrastructure.getCoordinatorEmail());
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return batchList.size();
    }
}

