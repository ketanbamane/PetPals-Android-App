package com.example.petpalsapp;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ImageUtils {

    public static byte[] uriToBytes(Context context, Uri uri) {

        if (uri == null) return null;

        try {
            InputStream is = context.getContentResolver().openInputStream(uri);
            if (is == null) return null;

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] data = new byte[1024];
            int len;

            while ((len = is.read(data)) != -1) {
                buffer.write(data, 0, len);
            }

            is.close();
            return buffer.toByteArray();

        } catch (Exception e) {
            Log.e("ImageUtils", "Error converting uri to bytes: " + e.getMessage());
            return null;
        }
    }
}
