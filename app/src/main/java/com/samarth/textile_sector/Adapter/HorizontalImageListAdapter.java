package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.samarth.textile_sector.Activity.SplashScreen;
import com.samarth.textile_sector.Fragment.ZoomFragment;
import com.samarth.textile_sector.R;
import com.samarth.textile_sector.TrainingCenterActivity;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

;

public class HorizontalImageListAdapter extends RecyclerView.Adapter<HorizontalImageListAdapter.MyViewHolder> {

    private List<String> horizontalList;
    Context context;

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public ImageView image_cancel, imageViewIncorporate;
        public LinearLayout cross_layout;

        public MyViewHolder(View view) {
            super(view);
            imageViewIncorporate = (ImageView) view.findViewById(R.id.image_incorporate);
            image_cancel = (ImageView) view.findViewById(R.id.image_cancel);
            cross_layout = (LinearLayout) view.findViewById(R.id.cross_layout);

        }
    }


    public HorizontalImageListAdapter(Context context, ArrayList<String> horizontalList) {
        this.horizontalList = horizontalList;
        this.context = context;

    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.horizontal_item_view, parent, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int position) {
        // holder.txtView.setText(horizontalList.get(position));
        if (horizontalList.get(position).contains("storage")) {
            try {
                Picasso.with(context).load("file://" + horizontalList.get(position)).into(holder.imageViewIncorporate);
                holder.cross_layout.setVisibility(View.GONE);
            } catch (Exception e) {
                holder.cross_layout.setVisibility(View.GONE);
                holder.imageViewIncorporate.setImageResource(R.drawable.logo);
            }
        } else {

//Picasso.with(context).load(horizontalList.get(position)).into(holder.imageViewIncorporate);
            if (!horizontalList.get(position).equalsIgnoreCase("")) {
                try {

                    Picasso.with(context).load(horizontalList.get(position)).resize(SplashScreen.getWidth, SplashScreen.getHeight).onlyScaleDown().into(holder.imageViewIncorporate);
                    holder.cross_layout.setVisibility(View.GONE);
                } catch (Exception e) {
                    e.printStackTrace();
                    holder.cross_layout.setVisibility(View.GONE);
                    holder.imageViewIncorporate.setImageResource(R.drawable.logo);
                } catch (OutOfMemoryError e) {
                    holder.cross_layout.setVisibility(View.GONE);
                    e.printStackTrace();
                }

            }


        }
        holder.imageViewIncorporate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ZoomFragment zoomFragment = new ZoomFragment();
                Bundle bundle = new Bundle();
                bundle.putString("ZOOMIMAGE", horizontalList.get(position).toString());
                zoomFragment.setArguments(bundle);

                FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
                transactions.replace(R.id.flContent, (Fragment) zoomFragment).addToBackStack("tag").commit();
            }
        });
        holder.image_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                horizontalList.remove(position);
                notifyDataSetChanged();
            }
        });

    }

    @Override
    public int getItemCount() {
        return horizontalList.size();
    }
}