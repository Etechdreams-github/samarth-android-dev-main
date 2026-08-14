package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.samarth.textile_sector.Activity.MapsActivity;
import com.samarth.textile_sector.Common.Common;
import com.samarth.textile_sector.Common.GeocodingLocation;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.MainActivity;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;

import java.util.List;
import java.util.Locale;

;

public class TrainingCenterListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int ITEM = 0;
    private static final int LOADING = 1;
    String locationAddress;
    String[] strings;
    StringBuilder stringBuilder;
    private List<Infrastructure> trainerList;
    private Context context;
    Session session;
    public static String tcName;

    private boolean isLoadingAdded = false;
    int scheme_id;

    public TrainingCenterListAdapter(Context context, List<Infrastructure> trainerList,int scheme_id) {
        this.context = context;
        session = new Session(context);
        this.trainerList = trainerList;
        this.scheme_id=scheme_id;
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
        View v1 = inflater.inflate(R.layout.ialist_fragement_item3_map, parent, false);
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
                    movieVH.infrastructureIAName.setText(pos + ": " + trainerList.get(position).getIAInfrastructure_name());
                    movieVH.infrastructureName.setText(trainerList.get(position).getInfrastructure_name());
                    movieVH.Address.setText("" + trainerList.get(position).getAddress());
                    movieVH.State_name.setText("" + trainerList.get(position).getState_Name());
                    movieVH.DistrictName.setText("" + trainerList.get(position).getDistrict_name());
                    movieVH.class_room.setText("" + trainerList.get(position).getTotal_ClassRoom());
                    movieVH.lab_detail.setText("" + trainerList.get(position).getTotal_Labs());

                    if (trainerList.get(position).getStatus().equalsIgnoreCase("-Select-")) {
                        movieVH.Status.setText("Pending");
                    } else {
                        movieVH.Status.setText("" + trainerList.get(position).getStatus());
                    }

                } catch (IndexOutOfBoundsException e) {

                }

                movieVH.View_icon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {


                        if (Common.isNetworkAvailable(context)) {
                            try {

                                Intent intent = new Intent(context, TrainingCenterActivity.class);
                                Log.e("CENTER_ID", "" + trainerList.get(position).getId());
                                session.setCenterID(trainerList.get(position).getId());
                                intent.putExtra("scheme_id",scheme_id);
                                intent.putExtra("VIEW", "view");
                                intent.putExtra("training_center_name", trainerList.get(position).getInfrastructure_name());
                                context.startActivity(intent);
                                ((MainActivity) context).finish();
                            } catch (Exception e) {
                                Intent intent = new Intent(context, TrainingCenterActivity.class);
                                Log.e("CENTER_ID", "" + trainerList.get(position).getId());
                                session.setCenterID(trainerList.get(position).getId());
                                intent.putExtra("VIEW", "view");
                                intent.putExtra("scheme_id",scheme_id);
                                intent.putExtra("training_center_name", trainerList.get(position).getInfrastructure_name());
                                context.startActivity(intent);
                                ((TrainingCenterActivity) context).finish();
                            }
                        } else {
                            Toast.makeText(context, "No Internet Connection", Toast.LENGTH_SHORT).show();
                        }

                    }
                });
                movieVH.accept_lay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(context, TrainingCenterActivity.class);
                        Log.e("CENTER_ID", "" + trainerList.get(position).getId());
                        session.setCenterID(trainerList.get(position).getId());
                        intent.putExtra("VIEW", "accept");

                        context.startActivity(intent);
                        ((MainActivity) context).finish();
                    }
                });

                tcName = trainerList.get(position).getInfrastructure_name();


//                int pos = position + 1;
//                if(position%2==0)
//                {
//                    movieVH.ia_layout.setBackgroundResource(R.drawable.button_rounded_corners_red);
//                }
//                else
//                {
//                    movieVH.ia_layout.setBackgroundResource(R.drawable.button_rounded_corners_blue);
//                }

//        movieVH.accept_lay.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(context, TrainingCenterActivity.class);
//                Log.e("CENTER_ID", "" + trainerList.get(position).getId());
//                session.setCenterID(trainerList.get(position).getId());
//                context.startActivity(intent);
//                ((MainActivity) context).finish();
//
//            }
//        });
                movieVH.map.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        GeocodingLocation locationAddress = new GeocodingLocation();
                        locationAddress.getAddressFromLocation(trainerList.get(position).getAddress(),
                                context, new GeocoderHandler(trainerList.get(position).getAddress()));

                        Intent intent = new Intent(context, MapsActivity.class);
                        intent.putExtra("Address", trainerList.get(position).getAddress());
                        Toast.makeText(context, "" + trainerList.get(position).getAddress(), Toast.LENGTH_SHORT).show();
                        context.startActivity(intent);

                    }
                });

                break;
            case LOADING:
//                Do nothing
                break;
        }

    }

    public class GeocoderHandler extends Handler {
        String address;


        public GeocoderHandler(String address) {
            this.address=address;
        }

        @Override
        public void handleMessage(Message message) {

            switch (message.what) {
                case 1:
                    Bundle bundle = message.getData();
                    try {
                        locationAddress = bundle.getString("address");
                    }
                    catch (Exception e)
                    {
                        locationAddress=address;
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
                convertAddress(context,address);

                e.printStackTrace();
            }


        }
    }
    public void convertAddress(Context context,String address) {
        if (address != null && !address.isEmpty()) {
            try {
                Geocoder coder = new Geocoder(context, Locale.UK);
                List<Address> addressList = coder.getFromLocationName(address, 0);
                if (addressList != null && addressList.size() > 0) {
                    double lat = addressList.get(0).getLatitude();
                    double lng = addressList.get(0).getLongitude();
                    session.setLat(""+lat);
                    session.setLongitude(""+lng);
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
        public TextView infrastructureIAName, Status, Address, DistrictName, State_name, Center_name, infrastructureName, class_room, lab_detail, trainer_experience, trainer_training;
        LinearLayout accept_lay, ia_layout, map, View_icon, delete_icon;

        public MovieVH(View v) {
            super(v);
            infrastructureName = (TextView) v.findViewById(R.id.infrastructureName);
            infrastructureIAName = (TextView) v.findViewById(R.id.infrastructureIAName);

            State_name = (TextView) v.findViewById(R.id.State_name);
            Address = (TextView) v.findViewById(R.id.Address);
            Status = (TextView) v.findViewById(R.id.Status);
            lab_detail = (TextView) v.findViewById(R.id.lab_detail);
            class_room = (TextView) v.findViewById(R.id.class_room);
            DistrictName = (TextView) v.findViewById(R.id.DistrictName);
            View_icon = (LinearLayout) v.findViewById(R.id.View_icon);
            View_icon = (LinearLayout) v.findViewById(R.id.View_icon);
            accept_lay = (LinearLayout) v.findViewById(R.id.accept_lay);
            map = (LinearLayout) v.findViewById(R.id.map);
            ia_layout = (LinearLayout) v.findViewById(R.id.ia_layout);
        }
    }


    protected class LoadingVH extends RecyclerView.ViewHolder {

        public LoadingVH(View itemView) {
            super(itemView);
        }
    }
}