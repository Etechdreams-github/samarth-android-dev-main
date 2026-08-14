package com.samarth.textile_sector.Fragment;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toolbar;

import androidx.fragment.app.Fragment;

import com.samarth.textile_sector.Adapter.IAListAdapter;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class ZoomFragment extends Fragment {

    View view;
    ListView infrastructure_listview;
    ArrayList<Infrastructure> InfrastructureList;
    IAListAdapter adapter;
    String[] infrastructure_name = {"ISDS Training Center", "Surya Wire", "Samarth Training Center"};
    String[] classroom = {"1", "2", "3"};
    String[] lab = {"24-05-2018","25-05-2018", "26-05-2018"};
    Toolbar toolbar;
    ProgressDialog progress;
    Session session;
    ImageView zoom_image;
    public static ZoomFragment newInstance() {
        ZoomFragment fragment=new ZoomFragment();
        return  fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.zoom_fragment, container, false);
        InfrastructureList = new ArrayList<>();
        progress = new ProgressDialog(getActivity());
        session = new Session(getActivity());

        getFields();

        return view;
    }

    public void getFields() {
        zoom_image=(ImageView) view.findViewById(R.id.zoom_image);
        String byteArray = getArguments().getString("ZOOMIMAGE");
        //Bitmap bmp = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
        if(byteArray.contains("storage"))
        {
            try {
                Picasso.with(getActivity()).load("file://"+byteArray).into(zoom_image);
            } catch (Exception e) {
                zoom_image.setImageResource(R.drawable.logo);
            }
        }else {
            try {
                Picasso.with(getActivity()).load(byteArray).into(zoom_image);
            } catch (Exception e) {
                e.printStackTrace();
                zoom_image.setImageResource(R.drawable.logo);
            }
        }

    }
    @Override
    public void onResume() {
        // TODO Auto-generated method stub
        super.onResume();

        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {

            /* private boolean doubleBackToExitPressedOnce;*/

            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if (event.getAction() == KeyEvent.ACTION_UP
                        && keyCode == KeyEvent.KEYCODE_BACK) {


                  getActivity().getSupportFragmentManager().popBackStack();


                    return true;
                }
                return false;
            }
        });}
}
