package samarth.mot.com.Activity;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;

import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.google.android.material.floatingactionbutton.FloatingActionButton;


import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;
import java.text.SimpleDateFormat;
import java.util.Date;

import samarth.mot.com.R;

import static android.os.Build.VERSION_CODES.M;

public class FullPdfActivity extends AppCompatActivity {

    private WebView webview;
    private ProgressBar progressbar;

    String url="";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView( R.layout.activity_full);


        getSupportActionBar().setTitle("Document");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        url=getIntent().getStringExtra("url");

        webview = (WebView) findViewById(R.id.webview);
        progressbar = (ProgressBar) findViewById(R.id.progressbar);
        webview.getSettings().setJavaScriptEnabled(true);
        webview.loadUrl("http://docs.google.com/viewer?url=" + url + "&embedded=true");

        webview.setWebViewClient(new WebViewClient() {

            public void onPageFinished(WebView view, String url) {
                // do your stuff here

                webview.loadUrl("javascript:(function() { " +
                        "document.querySelector('[role=\"toolbar\"]').remove();})()");
                if(Build.VERSION.SDK_INT<23)
                    progressbar.setVisibility(View.GONE);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return false;
            }

            @Override
            public void onPageCommitVisible(WebView view, String url) {
                super.onPageCommitVisible(view, url);
                progressbar.setVisibility(View.GONE);
            }
        });

//        download.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if(checkPermission()) {
//                    new DownloadFromURL().execute();
//                }
//                else
//                    requestPermission();
//            }
//        });



    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                return true;


        }
        return super.onOptionsItemSelected(item);
    }




    private boolean checkPermission() {
        if (Build.VERSION.SDK_INT < 23)
            return true;
        int result = checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if (result == PackageManager.PERMISSION_GRANTED) {

            return true;

        } else {

            return false;

        }
    }

    @TargetApi(M)
    private void requestPermission() {

        if (shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {

            Toast.makeText(this, "Please Provide Permission for image loading.", Toast.LENGTH_LONG).show();
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 2);

        } else {

            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 2);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        switch (requestCode) {
            case 2:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

//                    startActivity(new Intent(M.this,DealsActivity.class));
//                    finish();
                    Toast.makeText(getApplicationContext(), "Thank you for providing permission.", Toast.LENGTH_SHORT).show();
                    new DownloadFromURL().execute();
                } else {
//                    Toast.makeText(this,"You can not continue with out providing permission.",Toast.LENGTH_LONG).show();
//                    finish();


                    new AlertDialog.Builder(this)
                            .setTitle("Permission")
                            .setMessage("Provide Permission to download invoice")
                            .setIcon(android.R.drawable.ic_dialog_alert)
                            .setPositiveButton("Provide Permission", new DialogInterface.OnClickListener() {

                                public void onClick(DialogInterface dialog, int whichButton) {


                                    requestPermission();
                                }
                            })
                            .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    Toast.makeText(getApplicationContext(), "Invoice will not be downloaded", Toast.LENGTH_SHORT).show();
                                }
                            }).show();


                }
                break;
        }
    }


    class DownloadFromURL extends AsyncTask<String, String, String> {
        private String savedfile;
        boolean error = false;
        private ProgressDialog dialog;
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(FullPdfActivity.this);
            dialog.setMessage("Downloading Invoice..please wait");
            dialog.show();

        }

        @Override
        protected String doInBackground(String... fileUrl) {
            int count;
            try {
                URL url = new URL(FullPdfActivity.this.url);
                URLConnection urlConnection = url.openConnection();

                urlConnection.connect();
//                long file_size=-1;
//                if(Build.VERSION.SDK_INT>=24)
//                    file_size  = urlConnection.getContentLengthLong();
//                else
//                    file_size=urlConnection.getContentLength();
//
//                Log.d("download","content_length="+file_size);

                // show progress bar 0-100%
                int fileLength = urlConnection.getContentLength();
                InputStream inputStream = new BufferedInputStream(url.openStream(), 8192);

                File file;

                file = new File(Environment.getExternalStorageDirectory() + "/Aryan Motors");
                if (!file.exists()) {
                    file.mkdirs();
                }

                String str = new SimpleDateFormat("ddMMyyyy_HHmmss").format(new Date());
                str="Invoice_"+str+".pdf";

                File f = new File(file.getAbsolutePath() + "/" + str);
                Log.e("path...", "path="+f.getAbsolutePath() + "");
                savedfile = file.getAbsolutePath() + "/" + str;


                OutputStream outputStream = new FileOutputStream(f);

                byte data[] = new byte[1024];
                long total = 0;
                while ((count = inputStream.read(data)) != -1) {
                    total += count;
                    publishProgress("" + (int) ((total * 100) / fileLength));
                    outputStream.write(data, 0, count);
                }
                // flushing output
                outputStream.flush();
                // closing streams
                outputStream.close();
                inputStream.close();

                MediaScannerConnection.scanFile(FullPdfActivity.this,
                        new String[]{f.toString()}, null,
                        new MediaScannerConnection.OnScanCompletedListener() {
                            public void onScanCompleted(String path, Uri uri) {
                                Log.i("ExternalStorage", "Scanned " + path + ":");
                                Log.i("ExternalStorage", "-> uri=" + uri);

                            }
                        });


            } catch (Exception e) {
                Log.e("Error: ", e.getMessage());
                error = true;
            }
            return null;
        }

        // progress bar Updating



        @Override
        protected void onPostExecute(String file_url) {

            dialog.dismiss();




            if (error) {
                Toast.makeText(getApplicationContext(),"Failed to download. Please retry",Toast.LENGTH_SHORT).show();


            } else {
                Toast.makeText(getApplicationContext(),"Invoice Downloaded in Aryan Motors folder",Toast.LENGTH_SHORT).show();

            }


//            String imagePath = Environment.getExternalStorageDirectory().toString() + "/downloadedfile.jpg";
//            imageView.setImageDrawable(Drawable.createFromPath(imagePath));
        }
    }



}
