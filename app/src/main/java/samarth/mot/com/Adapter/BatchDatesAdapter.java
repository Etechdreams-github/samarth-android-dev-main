package samarth.mot.com.Adapter;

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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import samarth.mot.com.Activity.BatchDateImageActivity;
import samarth.mot.com.Activity.BatchDateListActivity;
import samarth.mot.com.Activity.MyApplication;
import samarth.mot.com.Common.OnLoadMoreListener;
import samarth.mot.com.Model.Batch;
import samarth.mot.com.Model.BatchDate;
import samarth.mot.com.R;

public class BatchDatesAdapter extends RecyclerView.Adapter {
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
    String id,tcid;


    public BatchDatesAdapter(Context context, ArrayList<Object> batches, RecyclerView recyclerView,String id,String tcid) {
        this.batches = batches;
        this.context = context;
        this.id=id;
        this.tcid=tcid;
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
        if (batches.get(position) instanceof BatchDate)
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
                    R.layout.adapter_batch_date, parent, false);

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

            final BatchDate batch = (BatchDate) batches.get(position);

//   Picasso.with(context)
//           .load(app.getUrl()+"wallpapers/"+image.getUrl())
//           .placeholder(R.drawable.loading)
//           .error(R.drawable.loading)
//           .into(((ViewHolder)holder).imageView);


            holder1.date.setText(batch.getBatch_start());
            holder1.practicaltime.setText(batch.getPractical_from_time() + " - " + batch.getPractical_to_time());
            holder1.theory_time.setText(batch.getTheory_from_time() + " - " + batch.getTheory_to_time());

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

                    BatchDate date = (BatchDate) batches.get(position);
                    Intent i = new Intent(context, BatchDateImageActivity.class);
                    i.putExtra("date", batch.getBatch_start());
                    i.putExtra("id", id);
                    i.putExtra("tcid", tcid);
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

        TextView date, theory_time, practicaltime;

        public ViewHolder(View view) {
            super(view);
            mView = view;
            date = (TextView) view.findViewById(R.id.date);
            theory_time = (TextView) view.findViewById(R.id.theory_time);
            practicaltime = (TextView) view.findViewById(R.id.practical_time);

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


    public String parseDate(String time) {
        String inputPattern = "yyyy-MM-dd HH:mm:ss";
        String outputPattern = "dd-MMM-yyyy h:mm a";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);

        Date date = null;
        String str = null;

        try {
            date = inputFormat.parse(time);
            str = outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return str;
    }

}
