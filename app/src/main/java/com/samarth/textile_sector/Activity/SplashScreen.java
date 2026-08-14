package com.samarth.textile_sector.Activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

//import com.crashlytics.android.Crashlytics;
//import io.fabric.sdk.android.Fabric;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.MainActivity;
import com.samarth.textile_sector.R;

/**
 * Created by hstpl on 07/02/18.
 */

public class SplashScreen extends Activity {
    public static String getDeviceToken;
    public static int getWidth, getHeight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.splash_screen);

/*
        final Fabric fabric = new Fabric.Builder(this)
                .kits(new Crashlytics())
                .debuggable(true)  // Enables Crashlytics debugger
                .build();
        Fabric.with(fabric);

        Crashlytics.log(Log.DEBUG, "tag", "message");
        Crashlytics.log("message");*/

        getWidth = getWindowManager().getDefaultDisplay().getWidth();
        getHeight = getWindowManager().getDefaultDisplay().getHeight();
        getDeviceToken = Settings.Secure.getString(this.getContentResolver(),
                Settings.Secure.ANDROID_ID);

        Session session = new Session(getApplicationContext());
        final Class<? extends AppCompatActivity> className = session.getUserID().equals("") ? Login_Separation.class : session.getIsLiveTcVerification() ? LiveImplementingPartnerVerificationActivity.class : MainActivity.class;
        Thread background = new Thread() {
            public void run() {
                try {
//                    sleep(1 * 1000);
//                    Intent i = new Intent(getBaseContext(),LiveVerificationFormActivity.class);
//                    i.putExtra("ip_id","1");
//                    i.putExtra("ip_name","ip_test");
//                    i.putExtra("tc_id","12");
//                    i.putExtra("tc_name","tc_test");
//                    i.putExtra("type_of_center","test_center");
//                    i.putExtra("batch_id","21");
//                    i.putExtra("no_of_trainee","9");
//                    i.putExtra("batch_start_date","9/11/22");
//                    i.putExtra("batch_end_date","9/12/22");
//                    i.putExtra("course_name","test_course");
//                    i.putExtra("coordinator_name","test_name");
//                    i.putExtra("coordinator_mobile","9876543210");
//                    i.putExtra("coordinator_email","test_email");
//


                    Intent i = new Intent(getBaseContext(),
                            Login_Separation
                            //LiveImplementingPartnerVerificationActivity
                            //MainActivity
                            .class
                    );
                    startActivity(i);
                    finish();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        background.start();


    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }


}
