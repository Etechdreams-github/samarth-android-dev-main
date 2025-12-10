package samarth.mot.com.Activity;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.View;

import samarth.mot.com.R;


public class TrainingInfrastructure extends AppCompatActivity {
    Toolbar toolbar;


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.training_infrastructure);

        toolbar = (Toolbar) findViewById(R.id.trainer_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Training Infrastructure");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(true);


        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });


    }


}
