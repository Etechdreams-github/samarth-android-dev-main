package com.samarth.textile_sector.Adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.samarth.textile_sector.Activity.Lab_Image_Activity;
import com.samarth.textile_sector.Activity.Lab_machine_image_activity;
import com.samarth.textile_sector.Activity.SplashScreen;
import com.samarth.textile_sector.Activity.ZoomActivity;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Model.ImageModel;
import com.samarth.textile_sector.R;

import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LabMachineVerifyImageAdapter extends RecyclerView.Adapter<LabMachineVerifyImageAdapter.MyViewHolder> {

    private List<ImageModel> horizontalList;
    Context context;
    String delete;
    Session session;
    int isSubmitted;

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


    public LabMachineVerifyImageAdapter(Context context, ArrayList<ImageModel> horizontalList, String delete, int isSubmitted) {
        this.horizontalList = horizontalList;
        this.context = context;
        this.delete = delete;
        this.isSubmitted = isSubmitted;
        session = new Session(context);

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
        if (horizontalList.get(position).getImagePath().contains("storage")) {
            try {
                Picasso.with(context).load("file://" + horizontalList.get(position).getImagePath()).into(holder.imageViewIncorporate);
                holder.cross_layout.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                holder.cross_layout.setVisibility(View.GONE);
                holder.imageViewIncorporate.setImageResource(R.drawable.logo);
            }
        } else {

//Picasso.with(context).load(horizontalList.get(position)).into(holder.imageViewIncorporate);
            if (!horizontalList.get(position).getImagePath().equalsIgnoreCase("")) {
                try {

                    Picasso.with(context).load(horizontalList.get(position).getImagePath()).resize(SplashScreen.getWidth, SplashScreen.getHeight).onlyScaleDown().into(holder.imageViewIncorporate);
                    if (delete.equalsIgnoreCase("NoDelete")) {
                        holder.cross_layout.setVisibility(View.GONE);
                    } else {
                        holder.cross_layout.setVisibility(View.VISIBLE);
                    }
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
//                ZoomFragment zoomFragment = new ZoomFragment();
//                Bundle bundle = new Bundle();
////                holder.imageViewIncorporate.buildDrawingCache();
////                Bitmap bmp= holder.imageViewIncorporate.getDrawingCache();
////                ByteArrayOutputStream stream = new ByteArrayOutputStream();
////                bmp.compress(Bitmap.CompressFormat.PNG, 100, stream);
////                byte[] byteArray = stream.toByteArray();
//                bundle.putString("ZOOMIMAGE", horizontalList.get(position).getImagePath().toString());
//                zoomFragment.setArguments(bundle);
//
//                FragmentTransaction transactions = ((TrainingCenterActivity) context).getSupportFragmentManager().beginTransaction();
//                transactions.replace(R.id.flContent, (Fragment) zoomFragment).addToBackStack("tag").commit();

                Intent intent = new Intent(context, ZoomActivity.class);
                intent.putExtra("ZOOMIMAGE", horizontalList.get(position).getImagePath().toString());
                intent.putExtra("Course_name", Lab_Image_Activity.Course_name);
                context.startActivity(intent);

            }
        });
        if (isSubmitted != 0) {
            holder.image_cancel.setVisibility(View.INVISIBLE);
        } else {
            holder.image_cancel.setVisibility(View.VISIBLE);
        }
        holder.image_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Samarth");
                builder.setMessage("Are you sure you want to delete image?");
                builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        Log.e("IMAGE_id", "" + horizontalList.get(position).getId());
                        deleteRoomVerifyImages(context, horizontalList.get(position).getId());
                        horizontalList.remove(position);
                        notifyDataSetChanged();
                    }
                });
                builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Do nothing
                        dialog.dismiss();
                    }
                });
                AlertDialog alert = builder.create();
                alert.show();
            }
        });

    }

    public void deleteRoomVerifyImages(final Context context, final String image_id) {
        // MyProgressDialog.showDialog(getActivity());
        RequestQueue queue = Volley.newRequestQueue(context);
        StringRequest postRequest = new StringRequest(Request.Method.POST, CommonUrl.DELETE_IMAGE,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // MyProgressDialog.hideDialog();
                        Log.e("ThreeReports", "" + response);
                        JSONObject jsonObject = null;
                        try {
                            jsonObject = new JSONObject(response);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        try {
                            if (jsonObject.getString("status").equalsIgnoreCase("success")) {
                                Log.e("RESPONSE", "" + response.toString());

                            } else if (jsonObject.getString("status").equalsIgnoreCase("Fail")) {
                                // Toast.makeText(getActivity(), jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap();
                params.put("user_id", session.getUserID());
                params.put("device_id", session.getDeviceId(context));
                params.put("pia_id", session.getORGID());
                params.put("tc_id", session.getCenterID());
                params.put("course_id", session.getCourseId());
                params.put("room_id", session.getRoomId());
                params.put("image_id", image_id);
                params.put("machine_id", Lab_machine_image_activity.machineID);
                Log.e("DELETE IMAGE", "" + params.toString());
                return params;
            }
        };
        postRequest.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(postRequest);
    }

    @Override
    public int getItemCount() {
        return horizontalList.size();
    }
}
