package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Model.GrievanceStatusModel;
import com.samarth.textile_sector.R;

import java.util.ArrayList;
import java.util.List;

public class SearchGrivanceListViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int ITEM = 0;
    private static final int LOADING = 1;

    private ArrayList<GrievanceStatusModel> trainerList;
    private Context context;
    Session session;

    private boolean isLoadingAdded = false;

    public SearchGrivanceListViewAdapter(Context context, ArrayList<GrievanceStatusModel> trainerList) {
        this.context = context;
        session = new Session(context);
        this.trainerList = trainerList;
    }

    public List<GrievanceStatusModel> getMovies() {
        return trainerList;
    }

    public void setMovies(ArrayList<GrievanceStatusModel> trainerList) {
        this.trainerList = trainerList;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        switch (viewType) {
            case ITEM:
                viewHolder = getViewHolder(parent, inflater);
                break;
            case LOADING:
                View v2 = inflater.inflate(R.layout.item_progress, parent, false);
                viewHolder = getViewHolder(parent, inflater);
                break;
        }
        return viewHolder;
    }

    @NonNull
    private RecyclerView.ViewHolder getViewHolder(ViewGroup parent, LayoutInflater inflater) {
        RecyclerView.ViewHolder viewHolder;
        View v1 = inflater.inflate(R.layout.grievance_fragement_item, parent, false);
        viewHolder = new MovieVH(v1);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {


        switch (getItemViewType(position)) {
            case ITEM:
                MovieVH movieVH = (MovieVH) holder;
                final int pos = position + 1;
                movieVH.grienaceName.setText( "" + trainerList.get(position).getName());
                movieVH.phone_text.setText( "" + trainerList.get(position).getPhone());
                movieVH.Category_text.setText("" + trainerList.get(position).getCategory());
                movieVH.Category_text.setText("" + trainerList.get(position).getCategory());
                movieVH.email_text.setText("" + trainerList.get(position).getEmail());
                movieVH.subject_text.setText("" + trainerList.get(position).getSubject());
                movieVH.grievance_no_text.setText("" + trainerList.get(position).getRievance_no());
                movieVH.response_text.setText("" + trainerList.get(position).getResponse());
                movieVH.grievance_status.setText("" + trainerList.get(position).getGrievance());
                movieVH.gro_comments.setText("" + trainerList.get(position).getGroComment());
                movieVH.response_status.setText("" + trainerList.get(position).getStatus());
                movieVH.response_date.setText("" + trainerList.get(position).getResponseDate());
                if(trainerList.get(position).getStatus().equalsIgnoreCase("Pending"))
                {
                    movieVH.gro_comments_layout.setVisibility(View.GONE);
                    movieVH.response_status_layout.setVisibility(View.VISIBLE);
                    movieVH.response_date_layout.setVisibility(View.GONE);
                }
                else
                {
                    movieVH.gro_comments_layout.setVisibility(View.VISIBLE);
                    movieVH.response_status_layout.setVisibility(View.GONE);
                    movieVH.response_date_layout.setVisibility(View.VISIBLE);
                }
                break;
        }

    }

    @Override
    public int getItemCount() {
        return trainerList == null ? 0 : trainerList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return (position == trainerList.size() - 1 && isLoadingAdded) ? LOADING : ITEM;
    }


    public void add(GrievanceStatusModel mc) {
        trainerList.add(mc);
        notifyItemInserted(trainerList.size() - 1);
    }

    public void addAll(List<GrievanceStatusModel> mcList) {
        for (GrievanceStatusModel mc : mcList) {
            add(mc);
        }
    }

    public void remove(GrievanceStatusModel city) {
        int position = trainerList.indexOf(city);
        if (position > -1) {
            trainerList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void clear() {
        isLoadingAdded = false;
        while (getItemCount() > 0) {
            remove(getItem(0));
        }
    }

    public boolean isEmpty() {
        return getItemCount() == 0;
    }


    public void addLoadingFooter() {
        isLoadingAdded = true;
        add(new GrievanceStatusModel());
    }

    public void removeLoadingFooter() {
        isLoadingAdded = false;

        int position = trainerList.size() - 1;
        GrievanceStatusModel item = getItem(position);

        if (item != null) {
            trainerList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public GrievanceStatusModel getItem(int position) {
        return trainerList.get(position);
    }


   /*
   View Holders
   _________________________________________________________________________________________________
    */

    /**
     * Main list's content ViewHolder
     */
    protected class MovieVH extends RecyclerView.ViewHolder {
        public TextView phone_text,grienaceName, Category_text, email_text, subject_text, response_status,response_date,grievance_no_text, grievance_status, gro_comments, response_text;
        LinearLayout gro_comments_layout, response_status_layout, response_date_layout;

        public MovieVH(View itemView) {
            super(itemView);
            grienaceName = (TextView) itemView.findViewById(R.id.grienaceName);
            phone_text = (TextView) itemView.findViewById(R.id.phone_text);
            Category_text = (TextView) itemView.findViewById(R.id.Category_text);
            email_text = (TextView) itemView.findViewById(R.id.email_text);
            subject_text = (TextView) itemView.findViewById(R.id.subject_text);
            grievance_no_text = (TextView) itemView.findViewById(R.id.grievance_no_text);
            response_text = (TextView) itemView.findViewById(R.id.response_text);
            grievance_status = (TextView) itemView.findViewById(R.id.grievance_status);
            gro_comments = (TextView) itemView.findViewById(R.id.gro_comments);
            response_date = (TextView) itemView.findViewById(R.id.response_date);
            response_status = (TextView) itemView.findViewById(R.id.response_status);
            gro_comments_layout = (LinearLayout) itemView.findViewById(R.id.gro_comments_layout);
            response_status_layout = (LinearLayout) itemView.findViewById(R.id.response_status_layout);
            response_date_layout = (LinearLayout) itemView.findViewById(R.id.response_date_layout);

        }
    }


    protected class LoadingVH extends RecyclerView.ViewHolder {

        public LoadingVH(View itemView) {
            super(itemView);
        }
    }


}