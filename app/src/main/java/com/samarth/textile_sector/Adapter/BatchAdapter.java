package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import java.util.ArrayList;

import com.samarth.textile_sector.Activity.BatchDateListActivity;
import com.samarth.textile_sector.Activity.MyApplication;
import com.samarth.textile_sector.Common.OnLoadMoreListener;
import com.samarth.textile_sector.Model.Batch;
import com.samarth.textile_sector.R;

public class BatchAdapter extends RecyclerView.Adapter {
    private final int VIEW_ITEM = 1;
    private final int VIEW_PROG = 0;


    private ArrayList<Object> batches;

    // The minimum amount of items to have below your current scroll position
    // before loading more.
    private int visibleThreshold = 3;
    private int lastVisibleItem, totalItemCount;
    private boolean loading;
    private OnLoadMoreListener onLoadMoreListener;
    Context context;
    MyApplication app;


    public BatchAdapter(Context context, ArrayList<Object> batches, RecyclerView recyclerView) {
        this.batches = batches;
        this.context = context;
        app = MyApplication.getInstance();
        if (recyclerView.getLayoutManager() instanceof LinearLayoutManager) {

            final LinearLayoutManager linearLayoutManager = (LinearLayoutManager) recyclerView
                    .getLayoutManager();


            recyclerView
                    .addOnScrollListener(new RecyclerView.OnScrollListener() {
                        @Override
                        public void onScrolled(RecyclerView recyclerView,
                                               int dx, int dy) {
                            super.onScrolled(recyclerView, dx, dy);

                            totalItemCount = linearLayoutManager.getItemCount();
                            lastVisibleItem = linearLayoutManager
                                    .findLastVisibleItemPosition();
                            if (!loading
                                    && totalItemCount <= (lastVisibleItem + visibleThreshold)) {
                                // End has been reached
                                // Do something
                                if (onLoadMoreListener != null) {
                                    onLoadMoreListener.onLoadMore();
                                }
                                loading = true;
                            }
                        }
                    });
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (batches.get(position) instanceof Batch)
            return VIEW_ITEM;
        else
            return VIEW_PROG;

    }


    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent,
                                                      int viewType) {
        RecyclerView.ViewHolder vh;
        if (viewType == VIEW_ITEM) {
            View v = LayoutInflater.from(parent.getContext()).inflate(
                    R.layout.adapter_batch, parent, false);

            vh = new ViewHolder(v);
        } else {
            View v = LayoutInflater.from(parent.getContext()).inflate(
                    R.layout.item_progress, parent, false);

            vh = new ProgressViewHolder(v);
        }

        return vh;
    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof ViewHolder) {

            ViewHolder holder1 = ((ViewHolder) holder);

            final Batch batch = (Batch) batches.get(position);

//   Picasso.with(context)
//           .load(app.getUrl()+"wallpapers/"+image.getUrl())
//           .placeholder(R.drawable.loading)
//           .error(R.drawable.loading)
//           .into(((ViewHolder)holder).imageView);


            holder1.courseName.setText(batch.getCourseName());
            holder1.batchID.setText(batch.getId());
            holder1.startTime.setText(batch.getStartTime());
            holder1.endTime.setText(batch.getEndTime());
            holder1.batchTime.setText(batch.getBatchStartTime() + " - " + batch.getBatchEndTime());
            holder1.CenterName.setText(batch.getTrainingCenterName());
            holder1.TrainerName.setText(batch.getTrainerName());
            holder1.totalStudents.setText("" + batch.getTotalStudents());


            holder1.mView.setTag(position);


            holder1.mView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = Integer.parseInt(v.getTag().toString());
                    if (position > batches.size() - 1) {
                        Toast.makeText(context, "Please refresh page. Some error occured", Toast.LENGTH_SHORT).show();
                        return;
                    }
//                Toast.makeText(context, "position="+position, Toast.LENGTH_SHORT).show();
//                    app.setImage((Image) images.get(position));
//                    Intent i = new Intent(context, FullScreenActivity.class);
//                    context.startActivity(i);

                    Batch batch = (Batch) batches.get(position);
                    Intent i = new Intent(context, BatchDateListActivity.class);
                    i.putExtra("tcid", batch.getTCID());
                    i.putExtra("id", batch.getId());
                    context.startActivity(i);


                }
            });


        } else if (holder instanceof ProgressViewHolder) {
            ((ProgressViewHolder) holder).progressBar.setIndeterminate(true);
        }

    }

    public void setLoaded() {
        loading = false;
    }

    @Override
    public int getItemCount() {
//  int additionalContent = 0;
//  if (images.size() > 0 && LIST_AD_DELTA > 0 && images.size() > LIST_AD_DELTA) {
//   additionalContent = images.size() / LIST_AD_DELTA;
//  }
//  return images.size() + additionalContent;
        return batches.size();
    }

    public void setOnLoadMoreListener(OnLoadMoreListener onLoadMoreListener) {
        this.onLoadMoreListener = onLoadMoreListener;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public final View mView;

        TextView courseName, batchID, startTime, endTime, totalStudents, CenterName, TrainerName, batchTime;

        public ViewHolder(View view) {
            super(view);
            mView = view;
            courseName = (TextView) view.findViewById(R.id.course_name);
            batchID = (TextView) view.findViewById(R.id.batch_id);
            startTime = (TextView) view.findViewById(R.id.start_date);
            endTime = (TextView) view.findViewById(R.id.end_date);
            totalStudents = (TextView) view.findViewById(R.id.total_students);
            CenterName = (TextView) view.findViewById(R.id.training_center_name);
            TrainerName = (TextView) view.findViewById(R.id.trainer_name);
            batchTime = (TextView) view.findViewById(R.id.batch_time);
        }


    }


    public static class ProgressViewHolder extends RecyclerView.ViewHolder {
        public ProgressBar progressBar;

        public ProgressViewHolder(View v) {
            super(v);
            progressBar = (ProgressBar) v.findViewById(R.id.loadmore_progress);
        }
    }

    void setData(ArrayList<Object> batches) {
        this.batches = batches;
    }


}
