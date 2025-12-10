package samarth.mot.com.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import android.os.Bundle;
import android.widget.FrameLayout;

import samarth.mot.com.Fragment.Lab_Room_Fragment;
import samarth.mot.com.R;

public class LabRoomActivity extends AppCompatActivity {

    private FrameLayout frameLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_room);
        frameLayout=(FrameLayout)findViewById(R.id.frame_layout);

        Lab_Room_Fragment myf = new Lab_Room_Fragment();

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.add(R.id.frame_layout, myf);
        transaction.commit();
    }
}
