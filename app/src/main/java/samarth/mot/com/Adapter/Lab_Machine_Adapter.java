
package samarth.mot.com.Adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import samarth.mot.com.Activity.Lab_machine_image_activity;
import samarth.mot.com.Common.Session;
import samarth.mot.com.Fragment.Lab_Room_Fragment;
import samarth.mot.com.Model.Infrastructure;
import samarth.mot.com.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Lab_Machine_Adapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int ITEM = 0;
    private static final int LOADING = 1;

    private List<Infrastructure> trainerList;
    private ArrayList<Infrastructure> array_machine;
    private Context context;
    Session session;
    public static JSONArray jsonArray;
    JSONObject jsonObject;
    int isSubmitted;
    public Fragment fragment = null;
    private boolean isLoadingAdded = false;

    public Lab_Machine_Adapter(Context context, List<Infrastructure> trainerList, int isSubmitted) {
        this.context = context;
        session = new Session(context);
        this.trainerList = trainerList;
        jsonObject = new JSONObject();
        jsonArray = new JSONArray();
        this.isSubmitted = isSubmitted;
    }

    public Lab_Machine_Adapter(Fragment fragment,Context context, List<Infrastructure> trainerList, int isSubmitted) {
        this.context = context;
        this.fragment = fragment;
        session = new Session(context);
        this.trainerList = trainerList;
        jsonObject = new JSONObject();
        jsonArray = new JSONArray();
        this.isSubmitted = isSubmitted;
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
        View v1 = inflater.inflate(R.layout.lab_machine_list_item, parent, false);
        viewHolder = new MovieVH(v1);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {

        holder.setIsRecyclable(false);
        switch (getItemViewType(position)) {
            case ITEM:
                Log.d("lab","adapter pos="+position+" number="+trainerList.get(position).getMachineNameVerify());
                final MovieVH movieVH = (MovieVH) holder;
                movieVH.machine_name.setText("" + trainerList.get(position).getMachineName());

                if (movieVH.machine_name_verify.getTag() != null) {

                } else {
                    if (isSubmitted != 0) {
                        movieVH.machine_name_verify.setBackgroundResource(0);
                        movieVH.machine_name_verify.setEnabled(false);
//                        movieVH.machine_name_verify.setBackgroundColor(Color.RED);
                    } else {
                        //if(trainerList.get(position).getMachineNameVerify().equalsIgnoreCase("")) {
                        movieVH.machine_name_verify.setBackgroundResource(R.drawable.selector_background);
                        movieVH.machine_name_verify.setEnabled(true);
                       /* }
                        else
                        {
                            movieVH.machine_name_verify.setBackgroundResource(0);
                            movieVH.machine_name_verify.setEnabled(false);
                        }*/
                    }
                    movieVH.machine_name_verify.setTag(trainerList.get(position).getMachineNameVerify());
                    movieVH.machine_name_verify.setText((String) movieVH.machine_name_verify.getTag());

                }

                movieVH.machine_name_verify.setText(trainerList.get(position).getMachineNameVerify());

//
//                movieVH.classroom_lab_image_upload_layout.setFocusable(true);
//                movieVH.classroom_lab_image_upload_layout.setFocusableInTouchMode(true);
//                movieVH.classroom_lab_image_upload_layout.setClickable(true);
//                movieVH.classroom_lab_image_upload_layout.setOnTouchListener(new View.OnTouchListener() {
//                    @Override
//                    public boolean onTouch(View view, MotionEvent motionEvent) {
//                        switch (motionEvent.getAction()) {
//                            case MotionEvent.ACTION_DOWN:
//                                Log.e("PRINT","DOWN");
//                                openMachineImage(position);
//                                break;
//                        }
//
//                        return true;
//                    }
//                });

                movieVH.classroom_lab_image_upload_layout.setTag(position);
                movieVH.classroom_lab_image_upload_layout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int pos=Integer.parseInt(view.getTag().toString());
                        openMachineImage(position);
                    }
                });


                movieVH.machine_name_verify.setFocusableInTouchMode(true);
                movieVH.machine_name_verify.setFocusable(true);
                movieVH.machine_name_verify.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                    @Override
                    public void onFocusChange(View v, final boolean hasFocus) {
                        movieVH.machine_name_verify.post(new Runnable() {
                            @Override
                            public void run() {
                                if (!hasFocus) {
                                    movieVH.machine_name_verify.setFocusable(true);
                                    movieVH.machine_name_verify.setFocusableInTouchMode(true);
                                    InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                                    imm.showSoftInput(movieVH.machine_name_verify, InputMethodManager.SHOW_IMPLICIT);
                                } else {
                                    movieVH.machine_name_verify.setFocusableInTouchMode(true);
                                    movieVH.machine_name_verify.setFocusable(true);
                                }

                            }
                        });
                    }
                });


//                movieVH.machine_name_verify.setOnTouchListener(new View.OnTouchListener() {
//                    @Override
//                    public boolean onTouch(View v, MotionEvent event) {
//                        Toast.makeText(context,"clicked",Toast.LENGTH_LONG).show();
//                        return false;
//                    }
//                });

                movieVH.machine_name_verify.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//                        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
//                        imm.showSoftInput(movieVH.machine_name_verify, InputMethodManager.SHOW_IMPLICIT);
                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//                        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
//                        imm.showSoftInput(movieVH.machine_name_verify, InputMethodManager.SHOW_IMPLICIT);
                    }

                    @Override
                    public void afterTextChanged(Editable editable) {
                        // movieVH.machine_name_verify.setTag(position);
//                        trainerList.get(position).setMachineNameVerify("");
//                        trainerList.get((Integer) movieVH.machine_name_verify.getTag()).setMachineNameVerify(editable.toString());

                        movieVH.machine_name_verify.setTag(position);
//                        trainerList.get(position).setMachineNameVerify(editable.toString());

                        Log.e("INPUT", editable.toString());
                        addMachineData(trainerList.get(position).getMachineId(), editable.toString());

                    }
                });
                movieVH.machine_name_verify.setTag(position);

                break;
            case LOADING:
//                Do nothing
                break;
        }

    }

    public void openMachineImage(int position) {
        Intent intents = new Intent(context, Lab_machine_image_activity.class);
        intents.putExtra("Course_type", session.getCourseType());
        intents.putExtra("Course_name", session.getCourseName());
        intents.putExtra("machine_name", trainerList.get(position).getMachineName());
        intents.putExtra("machine_id", trainerList.get(position).getMachineId());
        intents.putExtra("isSubmitted", isSubmitted);
        session.setCourseId("" + session.getCourseId());
        session.setRoomId("" + session.getRoomId());
        session.setMachineId("" + trainerList.get(position).getMachineId());
        if (fragment!=null)
            fragment.startActivityForResult(intents,212);
        else
            ((Activity)context).startActivity(intents);
    }

    public void addMachineData(String machine_id, String machine_name) {
        try {
            array_machine = new ArrayList<>();
            sendData(machine_id, machine_name);
            Log.e("MACHINE JSON", "" + machine_name);
        } catch (Exception e) {
            e.printStackTrace();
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

    public long getItemId(int position) {
        return position;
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

    public void sendData(String id, String verifyname) {
        Infrastructure courseSpinnerModel = new Infrastructure();
        courseSpinnerModel.setMachineId(id);
        courseSpinnerModel.setMachineNameVerify(verifyname);

        array_machine.add(courseSpinnerModel);
        Lab_Room_Fragment.map_machine.put(id, array_machine);
        for (int i = 0; i < array_machine.size(); i++) {
            Log.e("Machine list", "" + array_machine.get(i).getMachineNameVerify());
        }
        Log.e("Machine DETAILS", "" + Lab_Room_Fragment.map_machine.toString());
    }

    protected class MovieVH extends RecyclerView.ViewHolder {
        public TextView machine_name, machine_name_verify;
        LinearLayout classroom_lab_image_upload_layout;

        public MovieVH(View itemView) {
            super(itemView);
            machine_name = (TextView) itemView.findViewById(R.id.machine_name);
            machine_name_verify = (TextView) itemView.findViewById(R.id.machine_name_verify);
            classroom_lab_image_upload_layout = (LinearLayout) itemView.findViewById(R.id.classroom_lab_image_upload_layout);
        }
    }


    protected class LoadingVH extends RecyclerView.ViewHolder {
        public LoadingVH(View itemView) {
            super(itemView);
        }
    }


}
