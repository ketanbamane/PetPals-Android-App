package com.example.petpalsapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

public class AddRowsTableDB {

    public void insertDummyData(Context context) {
        AppDBHelper db = new AppDBHelper(context);

        // Shelters sathi Dummy Data
        // Format: username, license, location
//        db.insertAuthInfo("ketan3", "MH-SH-2024-001", "Mumbai");
//        db.insertAuthInfo("shelterOne", "MH-SH-2024-882", "Pune");
//        db.insertAuthInfo("shelterTwo", "MH-SH-2025-419", "Nagpur");
//        db.insertAuthInfo("shelterThree", "MH-SH-2025-056", "Nashik");
//        db.insertAuthInfo("shelterFour", "MH-SH-2025-773", "Thane");

        // Vets sathi Dummy Data (Tu dilaelya usernames nusar)
//        db.insertAuthInfo("ketan2", "VCI-MAH-1102", "Dadar");
//        db.insertAuthInfo("kasturi", "VCI-MAH-4598", "Kothrud");
//        db.insertAuthInfo("milind", "VCI-MAH-3321", "Aurangabad");
//        db.insertAuthInfo("swanand", "VCI-MAH-9088", "Solapur");
//        db.insertAuthInfo("vedpathak", "VCI-MAH-5567", "Kolhapur");
//        db.insertAuthInfo("anoop", "VCI-MAH-6678", "Nagpur");
//        db.insertAuthInfo("sagar", "VCI-MAH-7789", "Nashik");
        //db.insertAuthInfo("kalpesh", "VCI-MAH-8890", "Thane");

        db.insertuserdata("admin", "admin", "admin", "admin", "9765436796");

        //db.deleteUser("somesh");
    }
    public void initializeShelterAccounts(Context context) {
        AppDBHelper dbHelper = new AppDBHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();


        // 2. Shelters sathi UPI aani Holder Name chi data entries
        // Format: INSERT OR REPLACE vapralya mule data update pan hoto aani navin asel tar add pan hoto.

//         Ketan Shelter
//        db.execSQL("INSERT OR REPLACE INTO AccountInfo (username_fk, upi_id, account_holder) " +
//                "VALUES ('ketan3', 'bamaneketan205@okhdfcbank', 'Ketan Shelter House')");

//        // Happy Paws
//        db.execSQL("INSERT OR REPLACE INTO AccountInfo (username_fk, upi_id, account_holder) " +
//                "VALUES ('shelter', 'prachibamane019@oksbi', 'Happy Paws Shelter')");
//
//        // Vidarbha Pet Care
//        db.execSQL("INSERT OR REPLACE INTO AccountInfo (username_fk, upi_id, account_holder) " +
//                "VALUES ('shelterTwo', 'prachibamane019@oksbi', 'Vidarbha Pet Care')");
//
//        // Nashik Animal Home
//        db.execSQL("INSERT OR REPLACE INTO AccountInfo (username_fk, upi_id, account_holder) " +
//                "VALUES ('shelterThree', 'prachibamane019@oksbi', 'Nashik Animal Home')");
//
//        // Thane Rescue Center
//        db.execSQL("INSERT OR REPLACE INTO AccountInfo (username_fk, upi_id, account_holder) " +
//                "VALUES ('shelterFour', 'prachibamane019@oksbi', 'Thane Rescue Center')");
//
//        db.close();
    }
    public void updateFullNameManually(Context context) {
        AppDBHelper dbHelper = new AppDBHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 1. Shelters sathi update
//        db.execSQL("UPDATE authentication_info SET full_name = 'Ketan Shelter House' WHERE username_fk = 'ketan3'");
//        db.execSQL("UPDATE authentication_info SET full_name = 'Happy Paws Shelter' WHERE username_fk = 'shelterOne'");
//        db.execSQL("UPDATE authentication_info SET full_name = 'Vidarbha Pet Care' WHERE username_fk = 'shelterTwo'");
//        db.execSQL("UPDATE authentication_info SET full_name = 'Nashik Animal Home' WHERE username_fk = 'shelterThree'");
//        db.execSQL("UPDATE authentication_info SET full_name = 'Thane Rescue Center' WHERE username_fk = 'shelterFour'");
        //db.execSQL("UPDATE authentication_info SET full_name = 'Animal Home' WHERE username_fk = 'santosh'");
        // 2. Vets sathi update
//        db.execSQL("UPDATE authentication_info SET full_name = 'Dr. Ketan Patil' WHERE username_fk = 'ketan2'");
//        db.execSQL("UPDATE authentication_info SET full_name = 'Dr. Kasturi Deshpande' WHERE username_fk = 'kasturi'");
//        db.execSQL("UPDATE authentication_info SET full_name = 'Dr. Milind Kulkarni' WHERE username_fk = 'milind'");
//        db.execSQL("UPDATE authentication_info SET full_name = 'Dr. Swanand Joshi' WHERE username_fk = 'swanand'");
//        db.execSQL("UPDATE authentication_info SET full_name = 'Dr. Vedpathak Shinde' WHERE username_fk = 'vedpathak'");
//        db.execSQL("UPDATE authentication_info SET full_name = 'Dr. Anoop Deshmukh' WHERE username_fk = 'anoop'");
//        db.execSQL("UPDATE authentication_info SET full_name = 'Dr. Sagar More' WHERE username_fk = 'santosh'");
        //db.execSQL("UPDATE authentication_info SET full_name = 'Dr. Kalpesh Bhoir' WHERE username_fk = 'kalpesh'");

        db.close();
    }
    // Tu banavleli method (Dynamic data sathi)
    public void insertUserData(Context context, String username, String license, String location) {
        AppDBHelper db = new AppDBHelper(context);
       // db.insertAuthInfo(username, license, location);
    }
    public void setAllUsersActive(Context context) {
        AppDBHelper dbHelper = new AppDBHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            // Sarv users chi accountState 'Active' karnyasaathi
            db.execSQL("UPDATE  appuser SET accountState = 'Active'");

            // Jar tula specific users sathi manually query lihaychi asel tar ashi lihita yeil:
            // db.execSQL("UPDATE appuser SET accountState = 'Active' WHERE username = 'ketan2'");

            Log.d("DB_UPDATE", "All users set to Active successfully.");
        } catch (Exception e) {
            Log.e("DB_ERROR", "Error updating accountState: " + e.getMessage());
        } finally {
            db.close();
        }
    }
    public void updateApprovalStatus(Context context) {
        AppDBHelper dbHelper = new AppDBHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            // 'ketan4' sathi status 'Approved' karne
            String query = "UPDATE authentication_info SET approval_status = 'Approved' WHERE username_fk = 'ketan4'";
            db.execSQL(query);

            // Jar tula ajun users update krayche astil tar khali add karu shakto
            // db.execSQL("UPDATE authentication_info SET approval_status = 'Approved' WHERE username_fk = 'username_it_he_taka'");

            Log.d("DB_UPDATE", "Status Updated Successfully for ketan4");
        } catch (Exception e) {
            Log.e("DB_UPDATE", "Error updating status: " + e.getMessage());
        } finally {
            db.close();
        }
    }
}