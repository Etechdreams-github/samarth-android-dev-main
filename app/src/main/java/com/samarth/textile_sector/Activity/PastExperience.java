package com.samarth.textile_sector.Activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.samarth.textile_sector.Adapter.PastExperienceAdapter;
import com.samarth.textile_sector.Common.ExpendableListViews;
import com.samarth.textile_sector.Model.PastExperienceModel;
import com.samarth.textile_sector.R;

import java.util.ArrayList;

/**
 * Created by HSTPL on 2/8/2018.
 */


public class PastExperience extends AppCompatActivity implements View.OnClickListener {
    Toolbar toolbar;
    private ArrayList<PastExperienceModel> productList;
    PastExperienceAdapter pastExperienceAdapter;
    ExpendableListViews expendableListViews;
    public static LinearLayout linearLayoutTopField, linearLayoutAddProjectTittle;
    public static Button buttonNext,buttonUpdate, buttonAddProject;
    public static HorizontalScrollView horizontalScrollView;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.past_xperience);

        overridePendingTransition(R.anim.enter_from_right, 0);


        toolbar = (Toolbar) findViewById(R.id.trainer_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Past Experience of Training in the Textile Sector");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(true);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });


        getFieldID();

        buttonAddProject.setOnClickListener(this);

    }

    private void getFieldID() {
        linearLayoutAddProjectTittle = (LinearLayout) findViewById(R.id.add_project_tittle);
        linearLayoutTopField = (LinearLayout) findViewById(R.id.top_field);
        buttonAddProject = (Button) findViewById(R.id.add_project);
        buttonUpdate = (Button) findViewById(R.id.update);
        buttonNext = (Button) findViewById(R.id.button_click);
        horizontalScrollView = (HorizontalScrollView) findViewById(R.id.horizontal_layout);


        linearLayoutAddProjectTittle.setVisibility(View.GONE);
        linearLayoutTopField.setVisibility(View.GONE);


        getValue();
        populateList();


    }

    public void getValue() {
        productList = new ArrayList<PastExperienceModel>();
        expendableListViews = (ExpendableListViews) findViewById(R.id.listview);
        pastExperienceAdapter = new PastExperienceAdapter(this, productList);
        expendableListViews.setAdapter(pastExperienceAdapter);
        pastExperienceAdapter.notifyDataSetChanged();

    }

    private void populateList() {

        PastExperienceModel item1, item2, item3, item4, item5;

        item1 = new PastExperienceModel("1", "2018", "7264874872", "Apparel", "testing", "12", "1200", "1100");
        productList.add(item1);

        item2 = new PastExperienceModel("2", "2018", "7264874872", "Apparel", "testing", "12", "1200", "1100");
        productList.add(item2);

        item3 = new PastExperienceModel("3", "2018", "7264874872", "Apparel", "testing", "12", "1200", "1100");
        productList.add(item3);

        item4 = new PastExperienceModel("4", "2018", "7264874872", "Apparel", "testing", "12", "1200", "1100");
        productList.add(item4);

        item5 = new PastExperienceModel("5", "2018", "7264874872", "Apparel", "testing", "12", "1200", "1100");
        productList.add(item5);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.add_project) {
            linearLayoutAddProjectTittle.setVisibility(View.VISIBLE);
            linearLayoutTopField.setVisibility(View.VISIBLE);
        }
    }
}