package com.samarth.textile_sector.Adapter;

import android.app.Activity;
import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.samarth.textile_sector.Activity.Candidate_Registration;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Model.TrainingModel;
import com.samarth.textile_sector.R;

import java.util.List;
import java.util.Locale;

public class TrainingCenterAddessAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int ITEM = 0;
    private static final int LOADING = 1;
    private static RadioButton lastChecked = null;
    private static int lastCheckedPos = 0;
    String locationAddress;
    String[] strings;
    StringBuilder stringBuilder;
    private List<TrainingModel> trainerList;
    private Activity context;
    Session session;
    public static String tcName;


    private boolean isLoadingAdded = false;

    public TrainingCenterAddessAdapter(Activity context, List<TrainingModel> trainerList) {
        this.context = context;
        session = new Session(context);
        this.trainerList = trainerList;
    }

    public List<TrainingModel> getMovies() {
        return trainerList;
    }

    public void setMovies(List<TrainingModel> trainerList) {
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
        View v1 = inflater.inflate(R.layout.training_center_address_list_item, parent, false);
        viewHolder = new MovieVH(v1);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {


        switch (getItemViewType(position)) {
            case ITEM:
                MovieVH movieVH = (MovieVH) holder;


                try {
                    int pos = position + 1;

                    movieVH.TrainingCenterName.setText(trainerList.get(position).getTraining_center_name());
                    movieVH.TrainingCenterAddress.setText("" + trainerList.get(position).getTraining_center_address());
                    movieVH.Sr_no.setText("" + trainerList.get(position).getSr_no());
                    movieVH.Select_TrainingCenter.setChecked(trainerList.get(position).isChecked());
                    movieVH.Select_TrainingCenter.setTag(new Integer(position));

                    //for default check in first item
                    if(position == 0 && trainerList.get(0).isChecked() && movieVH.Select_TrainingCenter.isChecked())
                    {
                        lastChecked = movieVH.Select_TrainingCenter;
                        lastCheckedPos = 0;
                    }
                    movieVH.Select_TrainingCenter.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Candidate_Registration.preTrainingCenterID=trainerList.get(position).getId();
                            Log.e("Training Id",""+ Candidate_Registration.preTrainingCenterID);
                            RadioButton cb = (RadioButton) v;
                            int clickedPos = ((Integer)cb.getTag()).intValue();

                            if(cb.isChecked())
                            {
                                if(lastChecked != null)
                                {
                                    lastChecked.setChecked(false);
                                    trainerList.get(lastCheckedPos).setChecked(false);
                                }

                                lastChecked = cb;
                                lastCheckedPos = clickedPos;
                            }
                            else
                                lastChecked = null;

                            trainerList.get(clickedPos).setChecked(cb.isChecked());
                        }
                    });
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }

                break;
            case LOADING:
//                Do nothing
                break;
        }

    }

    public class GeocoderHandler extends Handler {
        String address;


        public GeocoderHandler(String address) {
            this.address = address;
        }

        @Override
        public void handleMessage(Message message) {

            switch (message.what) {
                case 1:
                    Bundle bundle = message.getData();
                    try {
                        locationAddress = bundle.getString("address");
                    } catch (Exception e) {
                        locationAddress = address;
                    }
                    break;

            }
            try {
                stringBuilder = new StringBuilder(locationAddress);

                strings = stringBuilder.toString().split(",");

                session.setLat(strings[0]);
                session.setLongitude(strings[1]);
            } catch (Exception e) {
                stringBuilder = new StringBuilder(address);
                convertAddress(context, address);

                e.printStackTrace();
            }


        }
    }

    public void convertAddress(Context context, String address) {
        if (address != null && !address.isEmpty()) {
            try {
                Geocoder coder = new Geocoder(context, Locale.UK);
                List<Address> addressList = coder.getFromLocationName(address, 0);
                if (addressList != null && addressList.size() > 0) {
                    double lat = addressList.get(0).getLatitude();
                    double lng = addressList.get(0).getLongitude();
                    session.setLat("" + lat);
                    session.setLongitude("" + lng);
                }
            } catch (Exception e) {
                e.printStackTrace();
            } // end catch
        } // end if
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

    public void add(TrainingModel mc) {
        trainerList.add(mc);
        notifyItemInserted(trainerList.size() - 1);
    }

    public void addAll(List<TrainingModel> mcList) {
        for (TrainingModel mc : mcList) {
            add(mc);
        }
    }

    public void remove(TrainingModel city) {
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
        add(new TrainingModel());
    }

    public void removeLoadingFooter() {
        isLoadingAdded = false;

        int position = trainerList.size() - 1;
        TrainingModel item = getItem(position);

        if (item != null) {
            trainerList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public TrainingModel getItem(int position) {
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
        public TextView TrainingCenterName, TrainingCenterAddress, Sr_no;
        RadioButton Select_TrainingCenter;

        public MovieVH(View v) {
            super(v);
            TrainingCenterName = (TextView) v.findViewById(R.id.TrainingCenterName);
            TrainingCenterAddress = (TextView) v.findViewById(R.id.TrainingCenterAddress);

            Sr_no = (TextView) v.findViewById(R.id.Sr_no);
            Select_TrainingCenter = (RadioButton) v.findViewById(R.id.Select_TrainingCenter);

        }
    }


    protected class LoadingVH extends RecyclerView.ViewHolder {

        public LoadingVH(View itemView) {
            super(itemView);
        }
    }
}
