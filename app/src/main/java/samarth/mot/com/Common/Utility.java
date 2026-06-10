package samarth.mot.com.Common;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class Utility {

    public static final int CAMERA_PERMISSION_CODE = 201;

    public static boolean checkCameraPermission(final Context context) {

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
        ) != PackageManager.PERMISSION_GRANTED) {

            requestCameraPermission(context);
            return false;
        }

        return true;
    }

    private static void requestCameraPermission(final Context context) {

        if (ActivityCompat.shouldShowRequestPermissionRationale(
                (Activity) context,
                Manifest.permission.CAMERA)) {

            new AlertDialog.Builder(context)
                    .setTitle("Camera Permission Required")
                    .setMessage("Camera permission is required to capture photos.")
                    .setCancelable(true)
                    .setPositiveButton(android.R.string.ok,
                            (dialog, which) ->
                                    ActivityCompat.requestPermissions(
                                            (Activity) context,
                                            new String[]{Manifest.permission.CAMERA},
                                            CAMERA_PERMISSION_CODE))
                    .show();

        } else {
            ActivityCompat.requestPermissions(
                    (Activity) context,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE);
        }
    }
}

/*
public class Utility {

    public static final int STORAGE_PERMISSION_CODE = 123;

    public static boolean checkPermission(final Context context) {

        // Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_IMAGES
            ) != PackageManager.PERMISSION_GRANTED) {

                requestPermission(context,
                        Manifest.permission.READ_MEDIA_IMAGES);

                return false;
            }
            return true;
        }

        // Android 6 – 12
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED) {

                requestPermission(context,
                        Manifest.permission.READ_EXTERNAL_STORAGE);

                return false;
            }
            return true;
        }

        // Below Android 6
        return true;
    }

    private static void requestPermission(final Context context, final String permission) {

        if (ActivityCompat.shouldShowRequestPermissionRationale(
                (Activity) context, permission)) {

            new AlertDialog.Builder(context)
                    .setTitle("Permission Required")
                    .setMessage("Storage permission is required to select images")
                    .setCancelable(true)
                    .setPositiveButton(android.R.string.ok,
                            (dialog, which) ->
                                    ActivityCompat.requestPermissions(
                                            (Activity) context,
                                            new String[]{permission},
                                            STORAGE_PERMISSION_CODE))
                    .show();

        } else {
            ActivityCompat.requestPermissions(
                    (Activity) context,
                    new String[]{permission},
                    STORAGE_PERMISSION_CODE);
        }
    }
}*/
