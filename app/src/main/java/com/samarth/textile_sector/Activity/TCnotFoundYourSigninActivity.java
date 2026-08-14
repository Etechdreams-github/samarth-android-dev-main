package com.samarth.textile_sector.Activity;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.samarth.textile_sector.Common.PaintView;
import com.samarth.textile_sector.Fragment.TCnotFoundFinalReportsFragment;
import com.samarth.textile_sector.R;

import java.io.ByteArrayOutputStream;

public class TCnotFoundYourSigninActivity extends AppCompatActivity {
    private PaintView mPaintView;
    private LinearLayout mLlCanvas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_your_sign);
        mLlCanvas = (LinearLayout) findViewById(R.id.llCanvas);
        mPaintView = new PaintView(this, null);
        mLlCanvas.addView(mPaintView, 0);
        mPaintView.requestFocus();

        //Toast.makeText(getApplicationContext(), "" + currentTimeStamp, Toast.LENGTH_SHORT).show();
    }

    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnReset) {
            mPaintView = new PaintView(this, null);
            mLlCanvas.addView(mPaintView, 0);
            mPaintView.requestFocus();
        } else if (id == R.id.btnSave) {
            saveBitmap();
        }
    }

    private void saveBitmap() {
        if (mPaintView.arl.size() == 0) {
            Toast.makeText(this, "Sign fail", Toast.LENGTH_LONG).show();
            return;
        }
        View view = (View) mLlCanvas.getChildAt(0);
        view.setDrawingCacheEnabled(true);
        Bitmap bitmap = Bitmap.createBitmap(view.getDrawingCache());
        view.setDrawingCacheEnabled(false);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] byteArray = stream.toByteArray();
        String encoded = Base64.encodeToString(byteArray, Base64.DEFAULT);

        if (TCnotFoundFinalReportsFragment.imageOption.equalsIgnoreCase("firstSign")) {
            Intent intent = new Intent();
            intent.putExtra(TCnotFoundFinalReportsFragment.KEY_SIGN, encoded);
            intent.putExtra(TCnotFoundFinalReportsFragment.KEY_SIGN2, "firstSign");
            setResult(Activity.RESULT_OK, intent);
            finish();
        }
        if (TCnotFoundFinalReportsFragment.imageOption.equalsIgnoreCase("secondSign")) {
            Intent intent = new Intent();
            intent.putExtra(TCnotFoundFinalReportsFragment.KEY_SIGN3, encoded);
            intent.putExtra(TCnotFoundFinalReportsFragment.KEY_SIGN2, "secondSign");
            setResult(Activity.RESULT_OK, intent);
            finish();
        }


    }


}
