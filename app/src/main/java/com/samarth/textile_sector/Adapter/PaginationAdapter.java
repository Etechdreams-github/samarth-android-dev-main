package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Fragment.TrainingCenterList;
import com.samarth.textile_sector.MainActivity;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;

import java.util.List;

;

public class PaginationAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int ITEM = 0;
    private static final int LOADING = 1;

    private List<Infrastructure> trainerList;
    private Context context;
    Session session;

    private boolean isLoadingAdded = false;

    public PaginationAdapter(Context context, List<Infrastructure> trainerList) {
        this.context = context;
        session = new Session(context);
        this.trainerList = trainerList;
    }

    public List<Infrastructure> getMovies() {
        return trainerList;
    }

    public void setMovies(List<Infrastructure> trainerList) {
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
        View v1 = inflater.inflate(R.layout.ialist_fragement_item, parent, false);
        viewHolder = new MovieVH(v1);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {


        switch (getItemViewType(position)) {
            case ITEM:
                MovieVH movieVH = (MovieVH) holder;


                final int pos = position + 1;
//                if (position % 2 == 0) {
//                    movieVH.ia_layout.setBackgroundResource(R.drawable.button_rounded_corners_red);
//                } else {
//                    movieVH.ia_layout.setBackgroundResource(R.drawable.button_rounded_corners_blue);
//                }
                movieVH.infrastructureName.setText(pos + ": " + trainerList.get(position).getInfrastructure_name());
                movieVH.Center_name.setText("" + trainerList.get(position).getCenter_Name());
                movieVH.State_name.setText("" + trainerList.get(position).getState_Name());
                movieVH.no_of_training_center.setText("" + trainerList.get(position).getTotal_count());
                movieVH.scheme_type.setText("" + (trainerList.get(position).getSchemeId()==2?"Upskilling":"Entry Level"));
                Log.d("pagination","infra="+trainerList.get(position).getInfrastructure_name()+" center="+trainerList.get(position).getCenter_Name()+" count="+trainerList.get(position).getTotal_count());

                movieVH.Status.setText("" + trainerList.get(position).getTotal_ClassRoom());
                movieVH.lab_detail.setVisibility(View.GONE);
                movieVH.class_room.setVisibility(View.GONE);
                movieVH.View_icon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (Common.isNetworkAvailable(context)) {
                            session.setIAName(trainerList.get(position).getInfrastructure_name());
                            session.setOrgID(trainerList.get(position).getId());
                            try {
                                FragmentTransaction transactions = ((MainActivity) context).getSupportFragmentManager().beginTransaction();
                                transactions.replace(R.id.flContent, (Fragment) TrainingCenterList.newInstance(trainerList.get(position).getSchemeId())).addToBackStack("tag").commit();
                            }
                            catch (Exception e)
                            {
                                FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
                                transactions.replace(R.id.flContent, (Fragment) TrainingCenterList.newInstance(trainerList.get(position).getSchemeId())).addToBackStack("tag").commit();
                            }
                        } else {
                            Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                movieVH.delete_icon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                    }
                });
                break;
            case LOADING:
//                Do nothing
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

    /*
   Helpers
   _________________________________________________________________________________________________
    */

    public void add(Infrastructure mc) {
        trainerList.add(mc);
        notifyItemInserted(trainerList.size() - 1);
    }

    public void addAll(List<Infrastructure> mcList) {
        for (Infrastructure mc : mcList) {
            add(mc);
        }
    }

    public void remove(Infrastructure city) {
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
        add(new Infrastructure());
    }

    public void removeLoadingFooter() {
        isLoadingAdded = false;

        int position = trainerList.size() - 1;
        Infrastructure item = getItem(position);

        if (item != null) {
            trainerList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public Infrastructure getItem(int position) {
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
        public TextView lab_detail, Status, State_name, Center_name, infrastructureName, class_room, DistrictName, trainer_experience, trainer_training,no_of_training_center,scheme_type;
        LinearLayout View_icon, delete_icon, ia_layout;

        public MovieVH(View itemView) {
            super(itemView);
            infrastructureName = (TextView) itemView.findViewById(R.id.infrastructureName);
            State_name = (TextView) itemView.findViewById(R.id.State_name);
            Center_name = (TextView) itemView.findViewById(R.id.Address);
            Status = (TextView) itemView.findViewById(R.id.Status);
            lab_detail = (TextView) itemView.findViewById(R.id.lab_detail);
            class_room = (TextView) itemView.findViewById(R.id.class_room);
            no_of_training_center = (TextView) itemView.findViewById(R.id.no_of_training_center);
            scheme_type = (TextView) itemView.findViewById(R.id.scheme_type);
            View_icon = (LinearLayout) itemView.findViewById(R.id.View_icon);
            ia_layout = (LinearLayout) itemView.findViewById(R.id.ia_layout);
            delete_icon = (LinearLayout) itemView.findViewById(R.id.delete_icon);
        }
    }


    protected class LoadingVH extends RecyclerView.ViewHolder {

        public LoadingVH(View itemView) {
            super(itemView);
        }
    }


}