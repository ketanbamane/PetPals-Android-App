//package com.example.petpalsapp;
//
//import android.content.Context;
//import android.database.Cursor;
//import android.net.Uri;
//import android.os.FileUtils;
//import android.provider.MediaStore;
//import android.util.Log;
//import com.arthenica.ffmpegkit.FFmpegKit;
//
//
//
//import java.io.File;
//
//public class FFmpegUtils {
//
//    /**
//     * Trim video using FFmpegKit
//     *
//     * @param context    Context
//     * @param inputUri   Uri of selected video
//     * @param output     Output File object
//     * @param startSec   Start second (int)
//     * @param durationSec Duration in seconds (int)
//     */
//    public static void trimVideo(Context context, Uri inputUri, File output,
//                                 int startSec, int durationSec) {
//
//        String inputPath = getPathFromUri(context, inputUri);
//
//        if (inputPath == null) {
//            Log.e("FFmpegUtils", "Failed to get real path from URI");
//            return;
//        }
//
//        // FFmpeg command to trim video
//        String cmd = "-y -i \"" + inputPath + "\" " +
//                "-ss " + startSec + " -t " + durationSec +
//                " -c copy \"" + output.getAbsolutePath() + "\"";
//
//        Log.d("FFmpegUtils", "Executing command: " + cmd);
//
//        // Execute FFmpegKit command
//        FFmpegKit.execute(cmd);
//    }
//
//    /**
//     * Helper to get file path from Uri
//     */
//    private static String getPathFromUri(Context context, Uri uri) {
//        String filePath = null;
//
//        // Try MediaStore query
//        String[] proj = {MediaStore.Video.Media.DATA};
//        Cursor cursor = context.getContentResolver().query(uri, proj, null, null, null);
//        if (cursor != null) {
//            if (cursor.moveToFirst()) {
//                int idx = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA);
//                filePath = cursor.getString(idx);
//            }
//            cursor.close();
//        }
//
//        // If not found, fallback to File copy in app folder (optional)
//        if (filePath == null) {
//            filePath = FileUtils.getFilePathFromUri(context, uri); // You can implement this
//        }
//
//        return filePath;
//    }
//}
