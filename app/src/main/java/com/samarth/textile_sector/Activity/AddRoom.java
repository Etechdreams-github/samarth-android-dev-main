package com.samarth.textile_sector.Activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.samarth.textile_sector.Adapter.AddRoomAdapter;
import com.samarth.textile_sector.Common.SessionManager;
import com.samarth.textile_sector.Model.AddRoomModel;
import com.samarth.textile_sector.R;

import java.util.ArrayList;
import java.util.HashMap;


public class AddRoom extends AppCompatActivity implements View.OnClickListener, AdapterView.OnItemSelectedListener {
    Toolbar toolbar;
    ArrayList<AddRoomModel> addRoomArrayList;
    ProgressDialog progress;
    public static AddRoomAdapter adapter;
    ListView rooAddListView;
    HashMap<String, String> user_id, org_id, center_id;
    SessionManager sessionManager;
    Button buttonAddRomm, buttonAddRommList;
    EditText editAddNumberOfRomm;
    int room_length = 0;
    HorizontalScrollView horizontalScrollView;


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_room);

        toolbar = (Toolbar) findViewById(R.id.trainer_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Add Room Regarding Course");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(true);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });


        progress = new ProgressDialog(AddRoom.this);
        addRoomArrayList = new ArrayList<>();


        //addRequest();


        fieldIntialized();
        buttonAddRomm.setOnClickListener(this);
        buttonAddRommList.setOnClickListener(this);


    }

    public void fieldIntialized() {
        rooAddListView = (ListView) findViewById(R.id.room_listview);
        horizontalScrollView = (HorizontalScrollView) findViewById(R.id.roomList);
        editAddNumberOfRomm = (EditText) findViewById(R.id.room_count);
        buttonAddRomm = (Button) findViewById(R.id.add_room_next);
        buttonAddRommList = (Button) findViewById(R.id.add_room_list_next);

    }


    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.add_room_next) {
            // addRoomField(room_length);
            // horizontalScrollView.setVisibility(View.VISIBLE);


            if (editAddNumberOfRomm.getText().length() == 0) {
                Toast.makeText(this, "Please Enter Number of Romm", Toast.LENGTH_SHORT).show();
            } else {
                room_length = Integer.parseInt(editAddNumberOfRomm.getText().toString());
                addRoomField(room_length);
                horizontalScrollView.setVisibility(View.VISIBLE);
            }
        } else if (id == R.id.add_room_list_next) {
            Intent intent = new Intent(this, GenralTraining.class);
            startActivity(intent);
        }
    }


    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }


    private void addRoomField(final int room_length) {
        addRoomArrayList = new ArrayList<>();
        for (int j = 0; j < room_length; j++) {
            AddRoomModel model = new AddRoomModel();
            addRoomArrayList.add(model);
        }
        adapter = new AddRoomAdapter(AddRoom.this, R.layout.room_listview_row, addRoomArrayList);
        rooAddListView.setAdapter(adapter);
    }


}
