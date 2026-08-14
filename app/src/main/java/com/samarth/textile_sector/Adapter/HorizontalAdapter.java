package com.samarth.textile_sector.Adapter;

import android.graphics.Bitmap;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;


import java.util.ArrayList;
import java.util.List;

import com.samarth.textile_sector.R;

public class HorizontalAdapter extends RecyclerView.Adapter<HorizontalAdapter.MyViewHolder> {

    private List<Bitmap> horizontalList;

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public ImageView image_cancel,imageViewIncorporate;

        public MyViewHolder(View view) {
            super(view);
            imageViewIncorporate = (ImageView) view.findViewById(R.id.image_incorporate);
            image_cancel = (ImageView) view.findViewById(R.id.image_cancel);

        }
    }


    public HorizontalAdapter(ArrayList<Bitmap> horizontalList) {
        this.horizontalList = horizontalList;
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


        holder.imageViewIncorporate.setImageBitmap(horizontalList.get(position));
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