package com.example.petpalsapp;

import android.telephony.SmsManager;
import java.util.ArrayList;

public class SentMessageClass {

    public static void SentMessage(String mobilenumber, String Message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();

            // Message la 160 characters chya parts madhe divide karto
            ArrayList<String> parts = smsManager.divideMessage(Message);

            // sendMultipartTextMessage mule purna message (kitihi mottha) jato
            smsManager.sendMultipartTextMessage(mobilenumber, null, parts, null, null);

        } catch (Exception e) {
            e.printStackTrace();
            // Optional: Jar error ala tar tula kalel
        }
    }
}