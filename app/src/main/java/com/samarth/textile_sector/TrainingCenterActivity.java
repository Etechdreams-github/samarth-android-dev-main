package com.samarth.textile_sector;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.StringRequest;

import com.samarth.textile_sector.Activity.LoginActivity;
import com.samarth.textile_sector.Common.CommonUrl;
import com.samarth.textile_sector.Common.Session;
import com.samarth.textile_sector.Common.Utilities;
import com.samarth.textile_sector.Fragment.CourseFragment;
import com.samarth.textile_sector.Fragment.IAListDetailFragment;
import com.samarth.textile_sector.Model.ConnectivityReceiver;
import com.samarth.textile_sector.Activity.MyApplication;

import com.google.android.material.navigation.NavigationView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class TrainingCenterActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener,ConnectivityReceiver.ConnectivityReceiverListener{
   public static Toolbar toolbar;
    public ActionBarDrawerToggle mDrawerToggle;
    public DrawerLayout mDrawerLayout;
    String page,imageTempName;
    int position;
    Session session;
    public static TextView toolbar_tittle;
    EditText input_password,old_password, confirm_password;
    Button submit_password;
    public static int scheme_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.training_center_activity_main) ;
         toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("");

        toolbar_tittle = findViewById(R.id.toolbar_tittle);
        Log.e("TRAINING CENTER ", Objects.requireNonNull(getIntent().getStringExtra("training_center_name")));
        toolbar_tittle.setText(getIntent().getStringExtra("training_center_name"));
        session=new Session(getApplicationContext());
        session.saveTrainingCenterName(getIntent().getStringExtra("training_center_name"));
        scheme_id=getIntent().getIntExtra("scheme_id",1);
        setSupportActionBar(toolbar);
        session=new Session(getApplicationContext());
        page=getIntent().getStringExtra("PAGE");
        if (savedInstanceState == null) {
            Fragment fragment = null;
           // Bundle bundle=new Bundle();
           // bundle.putString("PAGE",page);
           // TrainingCenterDetailsTab.setAr

            try {
                fragment = new CourseFragment(0);
            } catch (Exception e) {
                e.printStackTrace();
            }

            FragmentManager fragmentManager = getSupportFragmentManager();
            assert fragment != null;
            fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("tag").commit();
        }



        mDrawerLayout = findViewById(R.id.drawer_layout);
        mDrawerToggle = new ActionBarDrawerToggle(
                this, mDrawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        mDrawerLayout.setDrawerListener(mDrawerToggle);
        mDrawerToggle.syncState();

        //getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu_camera);
        Objects.requireNonNull(getSupportActionBar()).setHomeButtonEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        toolbar.setNavigationIcon(null);
        NavigationView navigationView =  findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();

        StrictMode.setThreadPolicy(policy);
    }

    /**
     * Set capture image to database and set to image preview
     *
     * @param data
     */
    private void onCaptureImageResult(Intent data) {

        Bundle extras = data.getExtras();
        assert extras != null;
        Bitmap imageBitmap = (Bitmap) extras.get("data");

        // CALL THIS METHOD TO GET THE URI FROM THE BITMAP
        assert imageBitmap != null;
        Uri tempUri = getImageUri(getApplicationContext(), imageBitmap, imageTempName);
        String picturePath = getRealPathFromURI(tempUri);
        Log.e("PICTURE PATH",""+picturePath);
        session.setImagePath(picturePath);
        session.setImagePosition(position);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_CANCELED) {
            if (requestCode == 100) {
                onCaptureImageResult(data);
            }
        }
    }

    public Uri getImageUri(Context inContext, Bitmap inImage, String imageName) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, imageName, null);
        return Uri.parse(path);
    }

    public String getRealPathFromURI(Uri uri) {
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        assert cursor != null;
        cursor.moveToFirst();
        int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
        return cursor.getString(idx);
    }

    public Bitmap convertSrcToBitmap(String imageSrc) {
        Bitmap myBitmap = null;
        File imgFile = new File(imageSrc);
        if (imgFile.exists()) {
            myBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
        }
        return myBitmap;
    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        DrawerLayout drawer =  findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.putExtra("Activity","TrainingCenter");
            intent.putExtra("scheme_id",scheme_id);
            Log.d("training","scheme_id="+scheme_id);
            startActivity(intent);
            finish();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement

        if (id == R.id.home_image) {
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
//        // Handle navigation view item clicks here.
//        int id = item.getItemId();
//        Fragment fragment = null;
//        Class fragmentClass = null;
//
//        try {
//            if (id == R.id.home) {
//                fragmentClass=IAListDetailFragment.class;
//
//            } else if (id == R.id.change_password) {
//                openChangePassword();
//
//            } else
//            if (id == R.id.logout) {
//                logoutHandler();
//            }
//            fragment = (Fragment) fragmentClass.newInstance();
//            FragmentManager fragmentManager = getSupportFragmentManager();
//            fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
//          /*  if (id == R.id.nav_camera) {
//                fragmentClass = FragmentOne.class;
//            } else if (id == R.id.nav_gallery) {
//                fragmentClass = FragmentTwo.class;
//            } else if (id == R.id.nav_slideshow) {
//                fragmentClass = FragmentOne.class;
//            } else if (id == R.id.nav_manage) {
//                fragmentClass = FragmentTwo.class;
//            } else if (id == R.id.nav_share) {
//                fragmentClass = FragmentOne.class;
//            } else if (id == R.id.nav_send) {
//                fragmentClass = FragmentTwo.class;
//            }*/
//          if(fragmentClass==CourseFragment.class)
//          {
//              CourseFragment courseFragment= new CourseFragment(0);
//              fragment = (Fragment) courseFragment.newInstance();
//          }
//          else {
//              fragment = (Fragment) fragmentClass.newInstance();
//          }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        try {
//            FragmentManager fragmentManager = getSupportFragmentManager();
//            fragmentManager.beginTransaction().replace(R.id.flContent, fragment).addToBackStack("tag").commit();
//        }
//        catch (NullPointerException e)
//        {
//            e.printStackTrace();
//        }
//
//
//        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
//        drawer.closeDrawer(GravityCompat.START);'


        // Handle navigation view item clicks here.
        int id = item.getItemId();
        Fragment fragment = null;
        Class fragmentClass = null;

        try {
            if (id == R.id.home) {
                fragmentClass=IAListDetailFragment.class;

            } else if (id == R.id.change_password) {
                openChangePassword();

            } else
            if (id == R.id.logout) {
                logoutHandler();
            }
          /*  if (id == R.id.nav_camera) {
                fragmentClass = FragmentOne.class;
            } else if (id == R.id.nav_gallery) {
                fragmentClass = FragmentTwo.class;
            } else if (id == R.id.nav_slideshow) {
                fragmentClass = FragmentOne.class;
            } else if (id == R.id.nav_manage) {
                fragmentClass = FragmentTwo.class;
            } else if (id == R.id.nav_share) {
                fragmentClass = FragmentOne.class;
            } else if (id == R.id.nav_send) {
                fragmentClass = FragmentTwo.class;
            }
            fragment = (Fragment) fragmentClass.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
        }
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
*/
            fragment = (Fragment) fragmentClass.newInstance();
            FragmentManager fragmentManager = getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.flContent, fragment).commit();
        } catch (Exception e) {
            e.printStackTrace();
        }

        DrawerLayout drawer =  findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }
    public void logoutHandler() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        alertDialog.setTitle("Samarth");
        alertDialog.setMessage("Are you sure you want to logout ?");
        alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                Intent i = new Intent(getApplicationContext(), LoginActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                finish();

            }
        });

        alertDialog.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            // do something when the button is clicked
            public void onClick(DialogInterface arg0, int arg1) {
                arg0.dismiss();
            }
        });

        AlertDialog dialog = alertDialog.create();
        dialog.show();
        Button b = dialog.getButton(DialogInterface.BUTTON_NEGATIVE);

        if (b != null) {
            b.setTextColor(Color.RED);
        }
        Button b1 = dialog.getButton(DialogInterface.BUTTON_POSITIVE);

        if (b1 != null) {
            b1.setTextColor(Color.GREEN);
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        showSnack(isConnected);
    }
    private void showSnack(boolean isConnected) {
        String message;
        int color;
        if (isConnected) {
            message = "Good! Connected to Internet";
            color = Color.WHITE;
        } else {
            message = "Sorry! Not connected to internet";
            color = Color.RED;
        }

        // Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }


    public void openChangePassword() {
        final Dialog dialog = new Dialog(TrainingCenterActivity.this);
// Include dialog.xml file
        dialog.requestWindowFeature(Window.FEATURE_OPTIONS_PANEL);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
// dialog.setTitle("Forget Password");
        dialog.setContentView(R.layout.change_password);
        dialog.setCancelable(true);
// Set dialog title
        dialog.show();
        old_password = (EditText) dialog.findViewById(R.id.user_name);
        input_password = (EditText) dialog.findViewById(R.id.input_password);
        input_password.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {

//                if(!Validation.isValidPassword(editable.toString()))
//                {
//                    input_password.setError("Password should contain 1 small letter,1 special Characters ,1 Digit,1 capital letter.");
//                }

            }
        });

        confirm_password = (EditText) dialog.findViewById(R.id.confirm_password);
        confirm_password.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {



            }
        });
        submit_password = (Button) dialog.findViewById(R.id.submit_password);
        old_password.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
// Toast.makeText(getApplicationContext(), "Got the focus", Toast.LENGTH_LONG).show();
                } else {
//Toast.makeText(getApplicationContext(), "Lost the focus", Toast.LENGTH_LONG).show();
                }
            }
        });

        submit_password.setOnClickListener(v -> {

            String email_text = old_password.getText().toString();
            String  pass = input_password.getText().toString();
            //passs = md5(pass);
            String  con_pass = confirm_password.getText().toString();
            // con_passs = md5(con_pass);


               // check for Internet status
            if (ConnectivityReceiver.isConnected()) {
               // Internet Connection exists
                if (email_text.contains(" ")) {
                    Toast.makeText(getApplicationContext(), "Please enter old password !", Toast.LENGTH_SHORT).show();
                } else if (pass.contains(" ")) {
                    Toast.makeText(getApplicationContext(), "Please enter new password !", Toast.LENGTH_SHORT).show();
                } else if (con_pass.contains(" ")) {
                    Toast.makeText(getApplicationContext(), "Please enter confirm password !", Toast.LENGTH_SHORT).show();
                } else if (!pass.equalsIgnoreCase(con_pass)) {
                    Toast.makeText(getApplicationContext(), "Password doesn't match with your Confirm Password !", Toast.LENGTH_SHORT).show();
                } else {

                    changePasswordAPI(dialog);
                }

            } else {
// Internet connection doesn't exist
                Toast.makeText(getApplicationContext(), "No Internet Connection", Toast.LENGTH_SHORT).show();
            }


        });
    }
    private void changePasswordAPI(final Dialog dialog) {


        RequestQueue queue = MyApplication.getInstance().getRequestQueue();

        StringRequest request = new StringRequest(Request.Method.POST, CommonUrl.CHANGE_PASSWORD, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                try {
                    Utilities.showLog(response);
                    JSONObject ja = new JSONObject(response);
                    if (ja.getString("status").equalsIgnoreCase("success")) {
                        Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();

                    } else if (ja.getString("status").equalsIgnoreCase("fail")) {
                        Toast.makeText(getApplicationContext(), ja.getString("message"), Toast.LENGTH_SHORT).show();
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, error -> {

            Utilities.handleVolleyError(getApplicationContext(), error);
            Utilities.showLog(error.toString());
        }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap<>();
                params.put("user_id", "" + session.getUserID());
                params.put("device_id", session.getDeviceId(getApplicationContext()));
                params.put("password", "" + old_password.getText().toString());
                params.put("new_password", "" + input_password.getText().toString());
                params.put("confirm_new_password", "" + confirm_password.getText().toString());
                Log.e("Password PARAM", "" + params);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }
}
