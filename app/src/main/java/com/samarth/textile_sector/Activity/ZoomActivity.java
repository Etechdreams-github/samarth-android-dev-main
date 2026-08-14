package com.samarth.textile_sector.Activity;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.samarth.textile_sector.Adapter.IAListAdapter;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Model.Infrastructure;
import com.samarth.textile_sector.R;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class ZoomActivity extends AppCompatActivity {

    View view;
    ListView infrastructure_listview;
    ArrayList<Infrastructure> InfrastructureList;
    IAListAdapter adapter;
    String[] infrastructure_name = {"ISDS Training Center", "Surya Wire", "Samarth Training Center"};
    String[] classroom = {"1", "2", "3"};
    String[] lab = {"24-05-2018", "25-05-2018", "26-05-2018"};
    Toolbar toolbar;
    ProgressDialog progress;
    Session session;
    ImageView zoom_image;
    TextView toolbar_tittle;

    public static ZoomActivity newInstance() {
        ZoomActivity fragment = new ZoomActivity();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.zoom_activity);
        toolbar = (Toolbar) findViewById(R.id.toolbar_layout);
        toolbar_tittle = (TextView) findViewById(R.id.toolbar_tittle);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        InfrastructureList = new ArrayList<>();
        progress = new ProgressDialog(ZoomActivity.this);
        session = new Session(ZoomActivity.this);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        toolbar_tittle.setText(getIntent().getExtras().getString("Course_name"));
        getFields();
    }


    public void getFields() {
        zoom_image =findViewById(R.id.zoom_image);
        String byteArray = getIntent().getExtras().getString("ZOOMIMAGE");
        if (byteArray.contains("storage")) {
            try {
                Picasso.with(ZoomActivity.this).load("file://" + byteArray).error(R.drawable.user).placeholder(R.drawable.user).into(zoom_image);
            } catch (Exception e) {
                zoom_image.setImageResource(R.drawable.user);
            }
        } else {
            try {
                Picasso.with(ZoomActivity.this).load(byteArray).error(R.drawable.user).placeholder(R.drawable.user).into(zoom_image);
            } catch (Exception e) {
                e.printStackTrace();
                zoom_image.setImageResource(R.drawable.user);
            }
        }

    }

}
