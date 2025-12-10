package samarth.mot.com.Adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import samarth.mot.com.Activity.LabRoomActivity;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Fragment.Lab_Room_Fragment;
import samarth.mot.com.Model.Infrastructure;
import samarth.mot.com.R;
import samarth.mot.com.TrainingCenterActivity;

import java.util.List;

;

public class Lab_list_adapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int ITEM = 0;
    private static final int LOADING = 1;

    private List<Infrastructure> trainerList;
    private Context context;
    Session session;

    private boolean isLoadingAdded = false;

    public Lab_list_adapter(Context context, List<Infrastructure> trainerList) {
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
        View v1 = inflater.inflate(R.layout.class_room_list_item, parent, false);
        viewHolder = new MovieVH(v1);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {


        switch (getItemViewType(position)) {
            case ITEM:
                MovieVH movieVH = (MovieVH) holder;
                movieVH.ClassRoom_Name.setText(""+ trainerList.get(position).getClassRoomName());
                movieVH.Course_Name.setText("" + trainerList.get(position).getCourse_Name());
                Typeface font = Typeface.createFromAsset(context.getAssets(), "fontawesome-webfont.ttf");
                if(trainerList.get(position).getRemarks())
                {
                    movieVH.Verified_Status.setText(Html.fromHtml("<font color='#99c023'>" + "&#xf00c;" + "</font>"));

                }
                else
                {
                    movieVH.Verified_Status.setText(Html.fromHtml("<font color='#FF0000'>"+"&#xf057;"+"</font>"));

                }
                movieVH.Verified_Status.setTypeface(font);

                movieVH.classroom_layout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Lab_Room_Fragment classRoomFragment=new Lab_Room_Fragment();
                        session.setCourseId(""+trainerList.get(position).getCourse_Id());
                        session.setRoomId(""+trainerList.get(position).getRoom_Id());
                        session.setCourseType("Labs");
                        session.setCourseName(""+trainerList.get(position).getClassRoomName());
                        FragmentTransaction transactionss = ((TrainingCenterActivity)context).getSupportFragmentManager().beginTransaction();
                        transactionss.replace(R.id.flContent, (Fragment) classRoomFragment.newInstance()).addToBackStack("tag").commit();


//                        Intent i=new Intent(context, LabRoomActivity.class);
//                        context.startActivity(i);

                    }
                });
                //  movieVH.Verified_Status.setText("" + trainerList.get(position).getVerifiedStatus());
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
        public TextView ClassRoom_Name, Course_Name, Verified_Status;
        public LinearLayout classroom_layout;

        public MovieVH(View itemView) {
            super(itemView);
            ClassRoom_Name = (TextView) itemView.findViewById(R.id.class_room_name);
            Course_Name = (TextView) itemView.findViewById(R.id.course_name);
            Verified_Status = (TextView) itemView.findViewById(R.id.verify_status);
            classroom_layout = (LinearLayout) itemView.findViewById(R.id.classroom_layout);

        }
    }


    protected class LoadingVH extends RecyclerView.ViewHolder {

        public LoadingVH(View itemView) {
            super(itemView);
        }
    }



}
