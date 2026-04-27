package com.example.petpalsapp;

import android.content.Context;

import java.io.File;

public class ReelUtils {

    public static File getReelsFolder(Context context) {

        File reelsDir = new File(
                context.getExternalFilesDir(null),
                "reels"
        );

        if (!reelsDir.exists()) {
            reelsDir.mkdirs(); // 👈 folder create
        }

        return reelsDir;
    }
}
