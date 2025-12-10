package samarth.mot.com.Activity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;

import samarth.mot.com.Common.PaintView;
import samarth.mot.com.Fragment.FinalReportsFragment;
import samarth.mot.com.R;


public class LiveVerificationSignActivity extends AppCompatActivity {
    private PaintView mPaintView;
    private LinearLayout mLlCanvas;
    private String signee;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_your_sign);
        signee = getIntent().getStringExtra("signee");
        mLlCanvas = (LinearLayout) findViewById(R.id.llCanvas);
        mPaintView = new PaintView(this, null);
        mLlCanvas.addView(mPaintView, 0);
        mPaintView.requestFocus();
    }

    @SuppressLint("NonConstantResourceId")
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

        if (signee.equalsIgnoreCase("tc")) {
            Intent intent = new Intent();
            intent.putExtra("sign", encoded);
            intent.putExtra("signee", "tc");
            setResult(Activity.RESULT_OK, intent);
            finish();
        }
        else if (signee.equalsIgnoreCase("vo")) {
            Intent intent = new Intent();
            intent.putExtra("sign", encoded);
            intent.putExtra("signee", "vo");
            setResult(Activity.RESULT_OK, intent);
            finish();
        }
    }
}
