package com.example.petpalsapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.net.Uri;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

public class AppDBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "petpalsAppData.db";
    public static final int DB_VERSION =1;

    // Tables......................................................................................................
    private static final String TABLE_USER = "appuser";
    private static final String TABLE_PETS = "petListData";
    private static final String TABLE_LIKED = "likedPost";
    private static final String TABLE_SPECIALIST = "specialist";
    private static final String TABLE_APPOINTMENT = "appointmnet";
    private static final String TABLE_POST = "post";
    private static final String TABLE_AUTH = "authentication_info";


    Context context;

    public AppDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Table Users (Basic User Info)
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_USER + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE, " +
                "role TEXT, " +
                "password TEXT, " +
                "email TEXT, " +
                "mobile TEXT, " +
                "Image BLOB, " +
                "accountState TEXT DEFAULT 'Active'" + // v10 badal
                ");");

        // 2. Specialist Table (Vet Doctors details)
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SPECIALIST + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "vetName TEXT, " +
                "clinicname TEXT,"+
                "specialist TEXT, " +
                "openTime TEXT, " +
                "closeTime TEXT, " +
                "location TEXT, " +
                "drName TEXT, " +
                "FOREIGN KEY(vetName) REFERENCES " + TABLE_USER + "(username) ON DELETE CASCADE" +
                ");");

        // 3. Appointment Table (Booking Vets)
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_APPOINTMENT + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "vetName TEXT, " +
                "date TEXT,"+
                "time TEXT, " +
                "reason TEXT, " +
                "drName TEXT, " +
                "patientName TEXT, " +
                "status TEXT DEFAULT 'Pending', " + // v2 badal
                "FOREIGN KEY(vetName) REFERENCES " + TABLE_USER + "(username) ON DELETE CASCADE" +
                ");");

        // 4. Pet Listing Table (Updated v12 Structure)
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PETS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "Image BLOB, " +
                "petName TEXT, " +
                "petBreed TEXT, " +
                "petAge TEXT, " +
                "petGender TEXT, " +
                "petType TEXT, " +
                "petDescribe TEXT, " +
                "petListedBy TEXT, " +
                "location TEXT, " +
                "petPrice TEXT DEFAULT '0', " +
                "status TEXT DEFAULT 'Available'" +
                ");");

        // 5. Adoption Requests Table (New Booking Table)
        db.execSQL("CREATE TABLE AdoptionRequests (" +
                "request_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "pet_id_fk INTEGER, " +
                "adopter_username_fk TEXT, " +
                "adopter_email TEXT, " +
                "adopter_phone TEXT, " +
                "adopter_location TEXT, " +
                "request_status TEXT DEFAULT 'Pending', " +
                "payment_status TEXT DEFAULT 'Unpaid', " +
                "transaction_id TEXT, " +
                "FOREIGN KEY(pet_id_fk) REFERENCES " + TABLE_PETS + "(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(adopter_username_fk) REFERENCES " + TABLE_USER + "(username) ON DELETE CASCADE" +
                ");");

        // 6. Specialist/Shelter Authentication Table (Approval System)
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_AUTH + " (" +
                "auth_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username_fk TEXT, " +
                "license_number TEXT, " +
                "location_address TEXT, " +
                "full_name TEXT, " + // v9 badal
                "approval_status TEXT DEFAULT 'Pending', " +
                "FOREIGN KEY (username_fk) REFERENCES " + TABLE_USER + "(username) ON DELETE CASCADE" +
                ");");

        // 7. Shelter Bank Account Details (UPI/Payments)
        db.execSQL("CREATE TABLE AccountInfo (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username_fk TEXT UNIQUE, " +
                "upi_id TEXT, " +
                "account_holder TEXT, " +
                "FOREIGN KEY(username_fk) REFERENCES " + TABLE_USER + "(username) ON DELETE CASCADE)");

        // 8. Social Post & Interaction Tables
        db.execSQL("CREATE TABLE IF NOT EXISTS post (" +
                "post_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "postby TEXT, " +
                "content TEXT, " +
                "image BLOB, " +
                "status TEXT, " +
                "FOREIGN KEY(postby) REFERENCES " + TABLE_USER + "(username) ON DELETE CASCADE);");

        db.execSQL("CREATE TABLE IF NOT EXISTS postLikes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "postId INTEGER, " +
                "likedBy TEXT, " +
                "FOREIGN KEY(postId) REFERENCES post(post_id) ON DELETE CASCADE);");

        db.execSQL("CREATE TABLE IF NOT EXISTS postComments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "postId INTEGER, " +
                "commentedBy TEXT, " +
                "comment TEXT, " +
                "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(postId) REFERENCES post(post_id) ON DELETE CASCADE);");

        // 9. Reels & Reel Interactions
        db.execSQL("CREATE TABLE IF NOT EXISTS reels (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, videoPath TEXT, caption TEXT, postedBy TEXT, status TEXT, timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(postedBy) REFERENCES " + TABLE_USER + "(username) ON DELETE CASCADE);");

        db.execSQL("CREATE TABLE IF NOT EXISTS reel_likes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, reelId INTEGER, username TEXT, timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(reelId) REFERENCES reels(id) ON DELETE CASCADE);");

        db.execSQL("CREATE TABLE IF NOT EXISTS reel_comments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, reelId INTEGER, username TEXT, commentText TEXT, timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(reelId) REFERENCES reels(id) ON DELETE CASCADE);");

        // 10. Routine/Medical Records Table (PDF/Signatures)
        db.execSQL("CREATE TABLE routine_table (" +
                "routine_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "appointment_id INTEGER, " +
                "pet_name TEXT, " +
                "pet_age TEXT, " +
                "doctor_notes TEXT, " +
                "next_visit_date TEXT, " +
                "is_vaccination INTEGER, " +
                "vaccine_name TEXT, " +
                "signature_path TEXT, " +
                "pdf_path TEXT, " +
                "FOREIGN KEY(appointment_id) REFERENCES " + TABLE_APPOINTMENT + "(id) ON DELETE CASCADE)");

        // 11. Liked Pets (Favorites)
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_LIKED + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "petId INTEGER, " +
                "likedBy TEXT, " +
                "FOREIGN KEY(petId) REFERENCES " + TABLE_PETS + "(id) ON DELETE CASCADE" +
                ");");


        ContentValues cv = new ContentValues();
        cv.put("username", "admin");
        cv.put("role", "admin");
        cv.put("password", "admin");
        cv.put("email", "admin");
        cv.put("mobile", "9765436796");

        db.insert(TABLE_USER, null, cv);

    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

//        // v2 : appointment table मध्ये status column add
//        if (oldVersion < 2) {
//            try {
//                db.execSQL(
//                        "ALTER TABLE " + TABLE_APPOINTMENT +
//                                " ADD COLUMN status TEXT DEFAULT 'Pending'"
//                );
//            } catch (Exception e) {
//                Log.e("DB_UPGRADE", "status column already exists");
//            }
//        }
//
//        // v3 : petListData मध्ये adoption related columns (जर आधी नसतील तर)
//        if (oldVersion < 3) {
//            try {
//                db.execSQL("ALTER TABLE " + TABLE_PETS + " ADD COLUMN adoptionRequestBy TEXT");
//                db.execSQL("ALTER TABLE " + TABLE_PETS + " ADD COLUMN adopterEmail TEXT");
//                db.execSQL("ALTER TABLE " + TABLE_PETS + " ADD COLUMN adopterPhone TEXT");
//                db.execSQL("ALTER TABLE " + TABLE_PETS + " ADD COLUMN adopterLocation TEXT");
//            } catch (Exception e) {
//                Log.e("DB_UPGRADE", "pet adoption columns already exist");
//            }
//        }
//
//        // v4 : add post table
//        if (oldVersion < 4) {
//            try {
//                db.execSQL(
//                        "CREATE TABLE IF NOT EXISTS post (" +
//                                "post_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                                "postby TEXT, " +
//                                "content TEXT, " +
//                                "image BLOB, " +
//                                "status TEXT, " +
//                                "FOREIGN KEY(postby) REFERENCES appuser(username) ON DELETE CASCADE" +
//                                ");"
//                );
//            } catch (Exception e) {
//                Log.e("DB_UPGRADE", "post table already exists");
//            }
//        }
//
//        if (oldVersion < 5) {
//            try {
//                // Create postLikes table
//                db.execSQL(
//                        "CREATE TABLE IF NOT EXISTS postLikes (" +
//                                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                                "postId INTEGER, " +
//                                "likedBy TEXT, " +
//                                "FOREIGN KEY(postId) REFERENCES post(post_id) ON DELETE CASCADE" +
//                                ");"
//                );
//
//                // Create postComments table
//                db.execSQL(
//                        "CREATE TABLE IF NOT EXISTS postComments (" +
//                                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                                "postId INTEGER, " +
//                                "commentedBy TEXT, " +
//                                "comment TEXT, " +
//                                "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, " +
//                                "FOREIGN KEY(postId) REFERENCES post(post_id) ON DELETE CASCADE" +
//                                ");"
//                );
//
//            } catch (Exception e) {
//                Log.e("DB_UPGRADE", "Error creating postLikes or postComments: " + e.getMessage());
//            }
//        }
//
//        if (oldVersion < 6) {
//            db.execSQL(
//                    "CREATE TABLE IF NOT EXISTS reels (" +
//                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
//                            "videoPath TEXT," +
//                            "caption TEXT," +
//                            "postedBy TEXT," +
//                            "status TEXT," +
//                            "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP," +
//                            "FOREIGN KEY(postedBy) REFERENCES appuser(username) ON DELETE CASCADE" +
//                            ");"
//            );
//        }
//        if (oldVersion < 7) {
//            // New table for likes
//            db.execSQL(
//                    "CREATE TABLE IF NOT EXISTS reel_likes (" +
//                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
//                            "reelId INTEGER," +
//                            "username TEXT," +
//                            "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP," +
//                            "FOREIGN KEY(reelId) REFERENCES reels(id) ON DELETE CASCADE" +
//                            ");"
//            );
//
//            // New table for comments
//            db.execSQL(
//                    "CREATE TABLE IF NOT EXISTS reel_comments (" +
//                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
//                            "reelId INTEGER," +
//                            "username TEXT," +
//                            "commentText TEXT," +
//                            "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP," +
//                            "FOREIGN KEY(reelId) REFERENCES reels(id) ON DELETE CASCADE" +
//                            ");"
//            );
//        }
//
//        if(oldVersion <8){
//            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_AUTH + " (" +
//                    "auth_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                    "username_fk TEXT, " +
//                    "license_number TEXT, " +
//                    "location_address TEXT, " +
//                    "approval_status TEXT DEFAULT 'Pending', " +
//                    "FOREIGN KEY (username_fk) REFERENCES " + TABLE_USER + "(username) " +
//                    "ON DELETE CASCADE ON UPDATE CASCADE" +
//                    ");");
//        }
//        if (oldVersion < 9) { // Version number vadhva
//            try {
//                db.execSQL("ALTER TABLE " + TABLE_AUTH + " ADD COLUMN full_name TEXT");
//            } catch (Exception e) {
//                // Jar column aadhi pasunch asel tar error yenar nahi
//            }
//        }
//        if (oldVersion < 10) { // Version number vadhva
//            db.execSQL("ALTER TABLE " + TABLE_USER + " ADD COLUMN accountState TEXT DEFAULT 'Active'");
//        }
//        if (oldVersion < 11) {
//            db.execSQL("CREATE TABLE AccountInfo (" +
//                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                    "username_fk TEXT UNIQUE, " +
//                    "upi_id TEXT, " +
//                    "account_holder TEXT, " +
//                    "FOREIGN KEY(username_fk) REFERENCES appuser(username) ON DELETE CASCADE)");
//        }
//        if (oldVersion < 12) {
//            // 1. Juna mix jhalela table drop kara
//            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PETS);
//
//            // 2. Navin Pet Listing Table (Clean Structure)
//            db.execSQL("CREATE TABLE " + TABLE_PETS + " (" +
//                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                    "Image BLOB, " +
//                    "petName TEXT, " +
//                    "petBreed TEXT, " +
//                    "petAge TEXT, " +
//                    "petGender TEXT, " +
//                    "petType TEXT, " +
//                    "petDescribe TEXT, " +
//                    "petListedBy TEXT, " +
//                    "location TEXT, " +
//                    "petPrice TEXT DEFAULT '0', " +
//                    "status TEXT DEFAULT 'Available'" +
//                    ");");
//
//            // 3. Navin Adoption Requests Table (Booking sathi)
//            db.execSQL("CREATE TABLE AdoptionRequests (" +
//                    "request_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                    "pet_id_fk INTEGER, " +
//                    "adopter_username_fk TEXT, " +
//                    "adopter_email TEXT, " +
//                    "adopter_phone TEXT, " +
//                    "adopter_location TEXT, " +
//                    "request_status TEXT DEFAULT 'Pending', " + // Pending, Accepted, Rejected
//                    "payment_status TEXT DEFAULT 'Unpaid', " + // Unpaid, Verification Pending, Paid
//                    "transaction_id TEXT, " +
//                    "FOREIGN KEY(pet_id_fk) REFERENCES " + TABLE_PETS + "(id) ON DELETE CASCADE, " +
//                    "FOREIGN KEY(adopter_username_fk) REFERENCES " + TABLE_USER + "(username) ON DELETE CASCADE" +
//                    ");");
//        }
//        if(oldVersion < 13){
//
//            String CREATE_ROUTINE_TABLE = "CREATE TABLE routine_table (" +
//                    "routine_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                    "appointment_id INTEGER, " +
//                    "pet_name TEXT, " +
//                    "pet_age TEXT, " +
//                    "doctor_notes TEXT, " +
//                    "next_visit_date TEXT, " +
//                    "is_vaccination INTEGER, " +
//                    "vaccine_name TEXT, " +
//                    "signature_path TEXT, " +
//                    "pdf_path TEXT, " +
//                    "FOREIGN KEY(appointment_id) REFERENCES appointmnet(id))";
//
//            db.execSQL(CREATE_ROUTINE_TABLE);
//        }


    }



    // USER METHODS   for user authenticaions ------------------------------------------------------------------------

    public boolean bookAdoptionRequest(int petId, String username, String email, String phone, String loc) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("pet_id_fk", petId);
        cv.put("adopter_username_fk", username);
        cv.put("adopter_email", email);
        cv.put("adopter_phone", phone);
        cv.put("adopter_location", loc);
        // request_status aani payment_status default 'Pending' aani 'Unpaid' rahtil

        long res = db.insert("AdoptionRequests", null, cv);
        return res != -1;
    }

    public String getAccountState(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String state = "Active";
        Cursor cursor = db.rawQuery("SELECT accountState FROM " + TABLE_USER + " WHERE username = ?", new String[]{username});
        if (cursor.moveToFirst()) {
            state = cursor.getString(0);
        }
        cursor.close();
        return state;
    }
    public boolean insertAccountDetails(String username, String upi, String holder) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username_fk", username);
        cv.put("account_holder", holder);
        long result = db.insertWithOnConflict("AccountInfo", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();

        return result != -1;
    }

    public boolean updateAccountState(String username, String newState) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("accountState", newState); // 'Active' kiva 'Blocked'
        int result = db.update(TABLE_USER, cv, "username = ?", new String[]{username});
        return result > 0;
    }

    public Cursor getAllAdopters() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM appuser WHERE role = 'ADOPTER'", null);
    }
    public Cursor getPendingRequests(String roleType) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery("SELECT u.username, u.mobile, a.license_number, a.approval_status " +
                "FROM appuser u " +
                "INNER JOIN authentication_info a ON u.username = a.username_fk " +
                "WHERE u.role = ? AND a.approval_status = 'Pending'", new String[]{roleType});
    }
    public boolean updateApprovalStatus(String username, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("approval_status", newStatus);

        int result = db.update("authentication_info", cv, "username_fk = ?", new String[]{username});
        db.close();
        return result > 0;
    }


    public boolean insertuserdata(String username, String role, String password, String email, String mobile) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("role", role);
        cv.put("password", password);
        cv.put("email", email);
        cv.put("mobile", mobile);

        long result = db.insert(TABLE_USER, null, cv);
        db.close();
        return result != -1;
    }
    public boolean inserIntoSpecialist(String vetName, String specialist){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("vetName", vetName);
        cv.put("specialist", specialist);

        long result = db.insert(TABLE_SPECIALIST, null, cv);
        db.close();
        return result != -1;
    }

    public boolean checkExitsUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABLE_USER + " WHERE username = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
    public String getShelterStatus(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String status = "";


        Cursor cursor = db.rawQuery("SELECT approval_status FROM authentication_info WHERE username_fk = ?", new String[]{username});

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                status = cursor.getString(0);
            }
            cursor.close();
        }
        return status;
    }
    public String getLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT role FROM " + TABLE_USER + " WHERE username = ? AND password = ?", new String[]{username, password});

        String role = null;
        if (cursor.moveToFirst()) {
            role = cursor.getString(0);
        }
        cursor.close();
        return role;
    }

    private byte[] convertImageToBytes(Uri uri) {
        if (uri == null) return null;

        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;

            ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                byteBuffer.write(buffer, 0, len);
            }

            return byteBuffer.toByteArray();

        } catch (Exception e) {
            Log.e("DB_ERROR", "convertImageToBytes: " + e.getMessage());
            return null;
        }
    }

    public boolean updateHalfInfo(String oldUsername, String username, String mobileNo, String email, Uri imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("mobile", mobileNo);
        cv.put("email", email);

        byte[] imageBytes = convertImageToBytes(imageUri);
        if (imageBytes != null) cv.put("Image", imageBytes);

        Cursor cursor = db.rawQuery("select * from " + TABLE_USER + " where username = ?", new String[]{oldUsername});
        if (cursor.getCount() > 0) {
            long result = db.update(TABLE_USER, cv, "username=?", new String[]{oldUsername});
            return result != -1;
        } else return false;
    }

    public boolean updateFullInfo(String oldUsername, String username, String mobileNo, String email, String password, Uri imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("mobile", mobileNo);
        cv.put("email", email);
        cv.put("password", password);

        byte[] imageBytes = convertImageToBytes(imageUri);
        if (imageBytes != null) cv.put("Image", imageBytes);

        Cursor cursor = db.rawQuery("select * from " + TABLE_USER + " where username = ?", new String[]{oldUsername});
        if (cursor.getCount() > 0) {
            long result = db.update(TABLE_USER, cv, "username=?", new String[]{oldUsername});
            return result != -1;
        } else return false;
    }

    public Cursor fetchUserData(String Logedusername) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.rawQuery("select * from " + TABLE_USER + " where username=?", new String[]{Logedusername});
    }
    public boolean updatePassword(String username, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("password", newPassword);
        int result = db.update(TABLE_USER, contentValues, "username = ?", new String[]{username});
        return result > 0;
    }

    public Boolean updateCentreInfo(String username,String centerName,String Location,String Specialist,String OpeningTime,String ClosingTime,String drName){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("clinicname",centerName);
        cv.put("location",Location);
        cv.put("specialist",Specialist);
        cv.put("openTime",OpeningTime);
        cv.put("closeTime ",ClosingTime);
        cv.put("drName ",drName);
        Cursor cursor = db.rawQuery("select * from " + TABLE_SPECIALIST + " where vetName = ?", new String[]{username});
        if (cursor.getCount() > 0) {
            long result = db.update(TABLE_SPECIALIST, cv, "vetName=?", new String[]{username});
            return result != -1;
        } else return false;
    }

    public Cursor fetchVetWithDetails() {
        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT " +
                        "u.Image, " +
                        "s.id, s.vetName, s.clinicname, s.specialist, " +
                        "s.openTime, s.closeTime, s.location, s.drName " +
                        "FROM " + TABLE_SPECIALIST + " s " +
                        "INNER JOIN " + TABLE_USER + " u " +
                        "ON s.vetName = u.username " +
                        "WHERE s.vetName IS NOT NULL AND s.vetName != '' " +
                        "AND s.clinicname IS NOT NULL AND s.clinicname != '' " +
                        "AND s.specialist IS NOT NULL AND s.specialist != '' " +
                        "AND s.location IS NOT NULL AND s.location != '' " +
                        "AND s.drName IS NOT NULL AND s.drName != ''";

        return db.rawQuery(query, null);
    }
    public Cursor fetchVetWithDetailsBySpecialist(String[] specialists) {

        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder whereClause = new StringBuilder();
        String[] args = new String[specialists.length];

        for (int i = 0; i < specialists.length; i++) {
            whereClause.append(" (',' || s.specialist || ',') LIKE ? ");
            args[i] = "%," + specialists[i] + ",%";

            if (i < specialists.length - 1) {
                whereClause.append(" OR ");
            }
        }

        String query =
                "SELECT " +
                        "u.Image, " +
                        "s.id, s.vetName, s.clinicname, s.specialist, " +
                        "s.openTime, s.closeTime, s.location, s.drName " +
                        "FROM " + TABLE_SPECIALIST + " s " +
                        "INNER JOIN " + TABLE_USER + " u " +
                        "ON s.vetName = u.username " +
                        "WHERE (" + whereClause.toString() + ") " +

                        "AND u.Image IS NOT NULL " +
                        "AND s.vetName IS NOT NULL " +
                        "AND s.clinicname IS NOT NULL " +
                        "AND s.specialist IS NOT NULL " +
                        "AND s.openTime IS NOT NULL " +
                        "AND s.closeTime IS NOT NULL " +
                        "AND s.location IS NOT NULL " +
                        "AND s.drName IS NOT NULL " +


                        "ORDER BY RANDOM()";


        return db.rawQuery(query, args);
    }

    public Cursor searchVets(String searchText) {

        SQLiteDatabase db = this.getReadableDatabase();

        String[] words = searchText.trim().split("\\s+");

        StringBuilder whereClause = new StringBuilder();
        ArrayList<String> argsList = new ArrayList<>();

        for (int i = 0; i < words.length; i++) {

            whereClause.append("(" +
                    "s.vetName LIKE ? OR " +
                    "s.specialist LIKE ? OR " +
                    "s.location LIKE ? OR " +
                    "s.clinicname LIKE ? OR " +
                    "s.drName LIKE ?" +
                    ")");

            if (i < words.length - 1) {
                whereClause.append(" AND ");
            }

            for (int j = 0; j < 5; j++) {
                argsList.add("%" + words[i] + "%");
            }
        }

        String query =
                "SELECT " +
                        "u.Image, " +
                        "s.id, s.vetName, s.clinicname, s.specialist, " +
                        "s.openTime, s.closeTime, s.location, s.drName " +
                        "FROM " + TABLE_SPECIALIST + " s " +
                        "INNER JOIN " + TABLE_USER + " u " +
                        "ON s.vetName = u.username " +
                        "WHERE (" + whereClause + ") " +


                        "AND u.Image IS NOT NULL " +
                        "AND s.vetName IS NOT NULL " +
                        "AND s.clinicname IS NOT NULL " +
                        "AND s.specialist IS NOT NULL " +
                        "AND s.openTime IS NOT NULL " +
                        "AND s.closeTime IS NOT NULL " +
                        "AND s.location IS NOT NULL " +
                        "AND s.drName IS NOT NULL " +


                        "ORDER BY RANDOM()";

        String[] args = argsList.toArray(new String[0]);
        return db.rawQuery(query, args);
    }



    // PET METHODS -------------------------------------------------------------------------------------------------

    private byte[] uriToBytes(Uri uri) {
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
            Log.e("DB_ERROR", "Image conversion error: " + e.getMessage());
            return null;
        }
    }


    public boolean updateListData(Context context, Uri imageUri, String name, String breed,
                                  String age, String gender, String type, String description,
                                  String username, String location, int recordId) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();


        if (imageUri != null) {
            cv.put("Image", uriToBytes(imageUri));
        }

        cv.put("petName", name);
        cv.put("petBreed", breed);
        cv.put("petAge", age);
        cv.put("petGender", gender);
        cv.put("petType", type);
        cv.put("petDescribe", description);
        cv.put("location", location);


        long result = db.update(TABLE_PETS, cv, "id=?", new String[]{String.valueOf(recordId)});
        db.close();

        return result != -1;
    }

    public Cursor showPetList(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_PETS + " WHERE petListedBy=? ORDER BY id DESC", new String[]{username});
    }

    public boolean deletePet(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_PETS, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean requestAdoption(int petId, String adoptionrequestBy, String adopterEmail, String adopterPhone, String adopterLocation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("adoptionRequestBy", adoptionrequestBy);
        cv.put("adopterEmail", adopterEmail);
        cv.put("adopterPhone", adopterPhone);
        cv.put("adopterLocation", adopterLocation);
        cv.put("status", "Pending");

        Cursor cursor = db.rawQuery("select * from " + TABLE_PETS + " where id = ?", new String[]{String.valueOf(petId)});
        if (cursor.getCount() > 0) {
            long result = db.update(TABLE_PETS, cv, "id=?", new String[]{String.valueOf(petId)});
            return result != -1;
        } else return false;
    }

    public boolean cancelAdoption(int petId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", "Available");
        cv.put("adoptionRequestBy", "");
        cv.put("adopterEmail", "");
        cv.put("adopterPhone", "");
        cv.put("adopterLocation", "");

        Cursor cursor = db.rawQuery("select * from " + TABLE_PETS + " where id = ?", new String[]{String.valueOf(petId)});
        if (cursor.getCount() > 0) {
            long result = db.update(TABLE_PETS, cv, "id=?", new String[]{String.valueOf(petId)});
            return result != -1;
        } else return false;
    }

    public boolean AdoptionAccept(int petId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", "Accepted");

        Cursor cursor = db.rawQuery("select * from " + TABLE_PETS + " where id = ?", new String[]{String.valueOf(petId)});
        if (cursor.getCount() > 0) {
            long result = db.update(TABLE_PETS, cv, "id=?", new String[]{String.valueOf(petId)});
            return result != -1;
        } else return false;
    }

    ///  Likes methods-----------------------------------------------------------------------------------------------------

    public boolean isLiked(int petId, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM " + TABLE_LIKED + " WHERE petId=? AND likedBy=?",
                new String[]{String.valueOf(petId), username}
        );
        boolean liked = cursor.getCount() > 0;
        cursor.close();
        return liked;
    }

    public boolean doLikePost(int petId, String username) {
        SQLiteDatabase db = this.getWritableDatabase();  // FIXED
        ContentValues cv = new ContentValues();
        cv.put("petId", petId);
        cv.put("likedBy", username);

        long result = db.insert(TABLE_LIKED, null, cv);
        return result != -1;
    }

    public boolean doUnlikePost(int petId, String username) {
        SQLiteDatabase db = this.getWritableDatabase(); // FIXED
        return db.delete(TABLE_LIKED, "petId=? AND likedBy=?",
                new String[]{String.valueOf(petId), username}) > 0;
    }


    //fetch data
    public Cursor getLikedPetsWithDetails(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT petListData.* FROM petListData " +
                        "INNER JOIN likedPost ON petListData.id = likedPost.petId " +
                        "WHERE likedPost.likedBy = ?",
                new String[]{username}
        );
    }

    public boolean isAdoptionRequested(int petId, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM petListData WHERE id=? AND adoptionRequestBy =?",
                new String[]{String.valueOf(petId), username}
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }


    public boolean requestAppointment(String vetName, String date, String time,
                                      String reason, String drName, String patientName) {

        SQLiteDatabase db = this.getWritableDatabase();

        // Check if slot already booked
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_APPOINTMENT +
                        " WHERE vetName=? AND date=? AND time=?",
                new String[]{vetName, date, time}
        );

        if (cursor.getCount() > 0) {
            cursor.close();
            return false; // Slot already booked
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put("vetName", vetName);
        cv.put("date", date);
        cv.put("time", time);
        cv.put("reason", reason);
        cv.put("drName", drName);
        cv.put("patientName", patientName);
        cv.put("status", "Pending");
        long result = db.insert(TABLE_APPOINTMENT, null, cv);
        return result != -1;
    }
    public boolean updateAppointmentStatus(int appointmentId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);

        int result = db.update(
                TABLE_APPOINTMENT,
                cv,
                "id=?",
                new String[]{String.valueOf(appointmentId)}
        );

        return result > 0;
    }

    public boolean deleteAppointment(int appointmentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_APPOINTMENT, "id=?", new String[]{String.valueOf(appointmentId)}) > 0;
    }
    public Cursor getTodaysAppointmentsForVet(String vetname, String todayDate) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM appointmnet WHERE vetName=? AND date=? AND status IN ('Accepted','In Progress','Passed') " +
                        "ORDER BY " +
                        "CASE status " +
                        "WHEN 'In Progress' THEN 1 " + // In Progress nehamich top la pahije
                        "ELSE 2 END, " +
                        "id ASC", // Jya sequence ne booking jhali to sequence (First Come First Serve)
                new String[]{vetname, todayDate}
        );
    }
    public Cursor getAppointmentById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM appointmnet WHERE id=?", new String[]{String.valueOf(id)});
    }
    // ================= POST METHODS =================

    public boolean insertPost(String postBy, String content, Uri imageUri, String status) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("postby", postBy);
        cv.put("content", content);
        cv.put("status", status);

        if (imageUri != null) {
            cv.put("image", uriToBytes(imageUri));
        }

        long result = db.insert("post", null, cv);
        return result != -1;
    }
    public boolean updatePostStatus(int postId, String status) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);

        int result = db.update(
                "post",
                cv,
                "post_id=?",
                new String[]{String.valueOf(postId)}
        );

        return result > 0;
    }
    public boolean deletePost(int postId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "post",
                "post_id=?",
                new String[]{String.valueOf(postId)}
        );

        return result > 0;
    }

    public void updatePost(int postId, String content, Uri imageUri) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("content", content);

        if (imageUri != null) {
            try {
                byte[] img = ImageUtils.uriToBytes(context, imageUri);
                cv.put("image", img);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        db.update("post", cv, "post_id=?", new String[]{String.valueOf(postId)});
    }
    // Likes
    public boolean isPostLiked(int postId, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM postLikes WHERE postId=? AND likedBy=?",
                new String[]{String.valueOf(postId), username}
        );
        boolean liked = cursor.getCount() > 0;
        cursor.close();
        return liked;
    }

    public boolean likePost(int postId, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("postId", postId);
        cv.put("likedBy", username);
        long result = db.insert("postLikes", null, cv);
        return result != -1;
    }

    public boolean unlikePost(int postId, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("postLikes", "postId=? AND likedBy=?", new String[]{String.valueOf(postId), username}) > 0;
    }

    // Comments
    public boolean addComment(int postId, String commentedBy, String comment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("postId", postId);
        cv.put("commentedBy", commentedBy);
        cv.put("comment", comment);
        long result = db.insert("postComments", null, cv);
        return result != -1;
    }

    public Cursor getComments(int postId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT postId, commentedBy, comment, timestamp FROM postComments WHERE postId=? ORDER BY timestamp ASC",
                new String[]{String.valueOf(postId)}
        );
    }

    public int getLikesCount(int postId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM postLikes WHERE postId=?", new String[]{String.valueOf(postId)});
        int count = 0;
        if(cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }
    public Cursor getDraftPosts(String username) {
        return getReadableDatabase().rawQuery(
                "SELECT post_id, content, image FROM post WHERE postby=? AND status='DRAFT' ORDER BY post_id DESC",
                new String[]{username}
        );
    }

//    public void updatePostStatus(int postId, String status) {
//        getWritableDatabase().execSQL(
//                "UPDATE post SET status=? WHERE post_id=?",
//                new Object[]{status, postId}
//        );
//
//    }
public boolean insertReel(String videoPath, String caption,
                          String postedBy, String status) {

    SQLiteDatabase db = getWritableDatabase();
    ContentValues cv = new ContentValues();

    cv.put("videoPath", videoPath);
    cv.put("caption", caption);
    cv.put("postedBy", postedBy);
    cv.put("status", status);

    long res = db.insert("reels", null, cv);
    return res != -1;
}
    // Check if user liked a reel
    public boolean isReelLikedByUser(int reelId, String username) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM reel_likes WHERE reelId=? AND username=?",
                new String[]{String.valueOf(reelId), username}
        );
        boolean liked = cursor.getCount() > 0;
        cursor.close();
        return liked;
    }

    // Like a reel
    public void likeReel(int reelId, String username) {
        getWritableDatabase().execSQL(
                "INSERT INTO reel_likes (reelId, username) VALUES (?, ?)",
                new Object[]{reelId, username}
        );
    }

    // Unlike a reel
    public void unlikeReel(int reelId, String username) {
        getWritableDatabase().execSQL(
                "DELETE FROM reel_likes WHERE reelId=? AND username=?",
                new Object[]{reelId, username}
        );
    }

    // Get like count
    public int getLikeCount(int reelId) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) as cnt FROM reel_likes WHERE reelId=?",
                new String[]{String.valueOf(reelId)}
        );
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(cursor.getColumnIndexOrThrow("cnt"));
        }
        cursor.close();
        return count;
    }
    // AppDBHelper.java मध्ये
    public Cursor getReelComments(int reelId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM reel_comments WHERE reelId=? ORDER BY timestamp ASC",
                new String[]{String.valueOf(reelId)}
        );
    }

    public boolean addReelComment(int reelId, String username, String commentText) {
        if (commentText == null || commentText.trim().isEmpty()) return false;

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("reelId", reelId);
        cv.put("username", username != null ? username : "Guest");
        cv.put("commentText", commentText.trim());

        long result = db.insert("reel_comments", null, cv);
        return result != -1;
    }
    public byte[] getUserProfileImage(String username) {

        if (username == null || username.isEmpty()) return null;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        byte[] imageBytes = null;

        try {
            cursor = db.rawQuery(
                    "SELECT Image FROM " + TABLE_USER + " WHERE username = ?",
                    new String[]{username}
            );

            if (cursor.moveToFirst()) {
                imageBytes = cursor.getBlob(
                        cursor.getColumnIndexOrThrow("Image")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }

        return imageBytes;
    }

    public Cursor getMyReels(String username) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT id, videoPath, caption, status FROM reels WHERE postedBy=? and status='POSTED' ORDER BY id DESC",
                new String[]{username}
        );
    }


    public boolean moveReelToDraft(int reelId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", "DRAFT");
        return db.update("reels", cv, "id=?", new String[]{String.valueOf(reelId)}) > 0;
    }


    public boolean deleteReel(int reelId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("reels", "id=?", new String[]{String.valueOf(reelId)}) > 0;
    }

    public void updateReelStatus(int reelId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        db.update("reels", cv, "id=?", new String[]{String.valueOf(reelId)});
        db.close();
    }
    public boolean insertAuthInfo(String username, String license, String location,String fullName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("username_fk", username);
        cv.put("license_number", license);
        cv.put("location_address", location);
        cv.put("approval_status", "Pending");
        cv.put("full_name", fullName);

        long result = db.insert("authentication_info", null, cv);
        db.close();

        return result != -1;
    }
    public boolean deleteUser(String username) {
        SQLiteDatabase db = this.getWritableDatabase();


        db.delete("authentication_info", "username_fk = ?", new String[]{username});

        int result = db.delete("appuser", "username = ?", new String[]{username});

        db.close();


        return result > 0;
    }
    public String getShelterLocation(String username) {
        String shelterLoc = "";
        SQLiteDatabase db = this.getReadableDatabase();


        Cursor cursor = db.rawQuery("SELECT location_address FROM " + TABLE_AUTH + " WHERE username_fk = ?", new String[]{username});

        if (cursor != null && cursor.moveToFirst()) {
            shelterLoc = cursor.getString(0);
            cursor.close();
        }
        return shelterLoc;
    }

    public boolean addPetListing(byte[] imageBytes, String name, String breed, String age,
                                 String gender, String type, String desc, String owner,
                                 String loc, String price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("Image", imageBytes);
        cv.put("petName", name);
        cv.put("petBreed", breed);
        cv.put("petAge", age);
        cv.put("petGender", gender);
        cv.put("petType", type);
        cv.put("petDescribe", desc);
        cv.put("petListedBy", owner);
        cv.put("location", loc);
        cv.put("petPrice", price);
        cv.put("status", "Available");

        long res = db.insert(TABLE_PETS, null, cv);
        db.close();
        return res != -1;
    }

    public boolean updatePetStatus(int id, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", newStatus);
        return db.update("petListData", cv, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }


    public boolean updatePetListing(Context context, Uri uri, String name, String breed, String age,
                                    String gender, String type, String desc, String owner,
                                    String loc, String price, int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        if (uri != null) {
            cv.put("Image", ImageUtils.uriToBytes(context, uri));
        }
        cv.put("petName", name);
        cv.put("petBreed", breed);
        cv.put("petAge", age);
        cv.put("petGender", gender);
        cv.put("petType", type);
        cv.put("petDescribe", desc);
        cv.put("location", loc);
        cv.put("petPrice", price);

        return db.update("petListData", cv, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }
    public boolean requestAdoptionWithPayment(int petId, String username, String email, String phone, String location, String payStatus, String txnId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("pet_id_fk", petId);
            values.put("adopter_username_fk", username);
            values.put("adopter_email", email);
            values.put("adopter_phone", phone);
            values.put("adopter_location", location);
            values.put("payment_status", payStatus);
            values.put("transaction_id", txnId);

            long result = db.insert("AdoptionRequests", null, values);

            if (result != -1) {
                ContentValues petUpdate = new ContentValues();
                petUpdate.put("status", "Pending"); // 'Available' che 'Pending' kara
                db.update("petListData", petUpdate, "id = ?", new String[]{String.valueOf(petId)});

                db.setTransactionSuccessful();
                return true;
            }
        } finally {
            db.endTransaction();
        }
        return false;
    }
    public boolean cancelAdoptionRequest(int requestId, int petId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {

            int deleted = db.delete("AdoptionRequests", "request_id = ?", new String[]{String.valueOf(requestId)});

            if (deleted > 0) {

                ContentValues cv = new ContentValues();
                cv.put("status", "Available");

                db.update("petListData", cv, "id = ?", new String[]{String.valueOf(petId)});

                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("DB_ERROR", "Cancel Request Error: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
        return false;
    }
    public boolean updateRequestStatus(int requestId, int petId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues cvReq = new ContentValues();
            cvReq.put("request_status", status);

            ContentValues cvPet = new ContentValues();
            cvPet.put("status", "Accepted");

            int res1 = db.update("AdoptionRequests", cvReq, "request_id = ?", new String[]{String.valueOf(requestId)});
            int res2 = db.update("petListData", cvPet, "id = ?", new String[]{String.valueOf(petId)});

            return res1 > 0 && res2 > 0;
        } catch (Exception e) {
            return false;
        }
    }
    public boolean markAsAdopted(int petId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {

            ContentValues cvPet = new ContentValues();
            cvPet.put("status", "Adopted");
            int petUpdated = db.update("petListData", cvPet, "id = ?", new String[]{String.valueOf(petId)});


            ContentValues cvReq = new ContentValues();
            cvReq.put("request_status", "Completed");
            db.update("AdoptionRequests", cvReq, "pet_id_fk = ? AND request_status = 'Accepted'", new String[]{String.valueOf(petId)});

            if (petUpdated > 0) {
                db.setTransactionSuccessful();
                return true;
            }
        } catch (Exception e) {
            Log.e("DB_ERROR", "Error marking as adopted: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
        return false;
    }



    public Cursor fetchFullUserDetails(String username, String role) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (role.equalsIgnoreCase("Adopter")) {
            return db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE username = ?", new String[]{username});
        } else {
            // appuser + authentication_info + AccountInfo ya 3 tables cha JOIN
            String query = "SELECT u.*, auth.license_number, auth.location_address, acc.upi_id, acc.account_holder " +
                    "FROM " + TABLE_USER + " u " +
                    "LEFT JOIN " + TABLE_AUTH + " auth ON u.username = auth.username_fk " +
                    "LEFT JOIN AccountInfo acc ON u.username = acc.username_fk " +
                    "WHERE u.username = ?";
            return db.rawQuery(query, new String[]{username});
        }
    }

    public boolean updateUniversalUserInfo(String oldUsername, String newUsername, String phone, String email, String password,
                                           String license, String upi, String holder, String location, Uri imgUri, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {

            ContentValues userValues = new ContentValues();
            userValues.put("username", newUsername);
            userValues.put("mobile", phone);
            userValues.put("email", email);
            userValues.put("password", password);

            if (imgUri != null) {
                byte[] imgByte = convertImageToBytes(imgUri);
                if (imgByte != null) userValues.put("Image", imgByte);
            }
            db.update(TABLE_USER, userValues, "username = ?", new String[]{oldUsername});

            // 2. Extra Info update (Only for Shelter/Vet)
            if (!role.equalsIgnoreCase("Adopter")) {
                // authentication_info update
                ContentValues authValues = new ContentValues();
                authValues.put("username_fk", newUsername);
                authValues.put("license_number", license);
                authValues.put("location_address", location);
                db.insertWithOnConflict(TABLE_AUTH, null, authValues, SQLiteDatabase.CONFLICT_REPLACE);

                // AccountInfo update
                ContentValues accValues = new ContentValues();
                accValues.put("username_fk", newUsername);
                accValues.put("upi_id", upi);
                accValues.put("account_holder", holder);
                db.insertWithOnConflict("AccountInfo", null, accValues, SQLiteDatabase.CONFLICT_REPLACE);
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e("DB_UPDATE_ERROR", e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public long addRoutine(int appId, String pName, String pAge, String notes, String nextDate, int isVaccine, String vName, String sPath, String pPath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("appointment_id", appId);
        cv.put("pet_name", pName);
        cv.put("pet_age", pAge);
        cv.put("doctor_notes", notes);
        cv.put("next_visit_date", nextDate);
        cv.put("is_vaccination", isVaccine);
        cv.put("vaccine_name", vName);
        cv.put("signature_path", sPath);
        cv.put("pdf_path", pPath);

        // Insert data
        long result = db.insert("routine_table", null, cv);


        if (result != -1) {
            updateAppointmentStatus(appId, "Completed");
        }

        return result;
    }
    public Cursor getRoutineHistoryByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Ithe JOIN lavne garjeche aahe, nahitar drName milnar nahi
        String query = "SELECT r.*, a.date, a.vetName, s.drName, s.specialist " +
                "FROM routine_table r " +
                "INNER JOIN appointmnet a ON r.appointment_id = a.id " +
                "INNER JOIN specialist s ON a.vetName = s.vetName " +
                "WHERE a.patientName = ? " +
                "ORDER BY r.routine_id DESC";

        return db.rawQuery(query, new String[]{username});
    }

    public Cursor getUpcomingRoutine(String loggedUsername) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT r.*, a.date, s.drName, s.specialist, s.clinicname " +
                "FROM routine_table r " +
                "INNER JOIN appointmnet a ON r.appointment_id = a.id " +
                "INNER JOIN specialist s ON a.vetName = s.vetName " +
                "WHERE a.patientName = ? " +
                "ORDER BY a.date ASC";

        return db.rawQuery(query, new String[]{loggedUsername});
    }

    // 2. Date pramane History Baghnyasathi
    public Cursor getRoutineByDate(String loggedUsername, String selectedDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r.*, a.date, s.drName, s.specialist, s.clinicname " +
                "FROM routine_table r " +
                "INNER JOIN appointmnet a ON r.appointment_id = a.id " +
                "INNER JOIN specialist s ON a.vetName = s.vetName " +
                "WHERE a.patientName = ? AND TRIM(a.date) = TRIM(?)";

        return db.rawQuery(query, new String[]{loggedUsername, selectedDate});
    }
    public String getDoctorNameByAppointmentId(int appId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String drName = "Your Doctor";

        // Query: Specialist (s) ani Appointment (a) join kara vetName varun
        String query = "SELECT s.drName FROM " + TABLE_SPECIALIST + " s " +
                "INNER JOIN " + TABLE_APPOINTMENT + " a ON s.vetName = a.vetName " +
                "WHERE a.id = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(appId)});

        if (cursor != null && cursor.moveToFirst()) {
            drName = cursor.getString(0);
            cursor.close();
        }

        return drName;
    }
}

