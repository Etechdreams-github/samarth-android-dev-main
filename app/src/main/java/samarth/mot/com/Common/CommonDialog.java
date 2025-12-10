package samarth.mot.com.Common;

import android.content.Context;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;

import samarth.mot.com.R;


public class CommonDialog {


    public static void showEodThirdDialog(Context activity) {
        final android.app.Dialog dialog = new android.app.Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setContentView(R.layout.eod_third_dialog);

        dialog.show();

        ImageView imEodCloseThird =  dialog.findViewById(R.id.imEodCloseThird);

        imEodCloseThird.setOnClickListener(view -> dialog.onBackPressed());
    }


}
