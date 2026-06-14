package com.example.session3a;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "foodfestdb";
    private static final int DB_VERSION = 1;

    private static final String TABLE_CATEGORY = "category";
    private static final String TABLE_ATTENDEE = "attendees";

    private static final String CAT_ID = "CategoryId";
    private static final String CAT_NAME = "Name";

    private static final String ATT_ID = "Id";
    private static final String ATT_FULLNAME = "FullName";
    private static final String ATT_EMAIL = "Email";
    private static final String ATT_PHONE = "Phone";
    private static final String ATT_CITY = "City";
    private static final String ATT_REGION = "Region";
    private static final String ATT_TICKET_TYPE = "TicketType";
    private static final String ATT_REGISTERED_AT = "RegisteredAtUtc";
    private static final String ATT_CATEGORY_ID = "CategoryId";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CATEGORY + " (" +
                CAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                CAT_NAME + " VARCHAR(80) NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_ATTENDEE + " (" +
                ATT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                ATT_FULLNAME + " VARCHAR(120) NOT NULL, " +
                ATT_EMAIL + " VARCHAR(160) NOT NULL, " +
                ATT_PHONE + " VARCHAR(40), " +
                ATT_CITY + " VARCHAR(120), " +
                ATT_REGION + " VARCHAR(60), " +
                ATT_TICKET_TYPE + " VARCHAR(40), " +
                ATT_REGISTERED_AT + " DATETIME, " +
                ATT_CATEGORY_ID + " INTEGER, " +
                "FOREIGN KEY(" + ATT_CATEGORY_ID + ") REFERENCES " +
                TABLE_CATEGORY + "(" + CAT_ID + "))");

        String[] categories = {
                "Street Food", "Desserts", "Seafood",
                "Halal", "Vegan", "Local Specialties"
        };
        for (String cat : categories) {
            ContentValues cv = new ContentValues();
            cv.put(CAT_NAME, cat);
            db.insert(TABLE_CATEGORY, null, cv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDEE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORY);
        onCreate(db);
    }

    public List<String> getAllCategoryNames() {
        List<String> names = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + CAT_NAME + " FROM " + TABLE_CATEGORY, null);
        while (cursor.moveToNext()) {
            names.add(cursor.getString(0));
        }
        cursor.close();
        return names;
    }

    public int getCategoryIdByName(String name) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + CAT_ID + " FROM " + TABLE_CATEGORY +
                        " WHERE " + CAT_NAME + "=?", new String[]{name});
        int id = -1;
        if (cursor.moveToFirst()) id = cursor.getInt(0);
        cursor.close();
        return id;
    }

    public boolean insertAttendee(Attendee a) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ATT_FULLNAME, a.getFullName());
        cv.put(ATT_EMAIL, a.getEmail());
        cv.put(ATT_PHONE, a.getPhone());
        cv.put(ATT_CITY, a.getCity());
        cv.put(ATT_REGION, a.getRegion());
        cv.put(ATT_TICKET_TYPE, a.getTicketType());
        cv.put(ATT_CATEGORY_ID, a.getCategoryId());
        cv.put(ATT_REGISTERED_AT,
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                        Locale.getDefault()).format(new Date()));
        return db.insert(TABLE_ATTENDEE, null, cv) != -1;
    }

    public int getTotalAttendees() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ATTENDEE, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public Attendee getAttendeeByIndex(int index) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT a.*, c." + CAT_NAME + " FROM " + TABLE_ATTENDEE + " a " +
                        "LEFT JOIN " + TABLE_CATEGORY + " c ON a." + ATT_CATEGORY_ID +
                        "=c." + CAT_ID + " LIMIT 1 OFFSET ?",
                new String[]{String.valueOf(index)});
        Attendee a = null;
        if (c.moveToFirst()) {
            a = new Attendee();
            a.setId(c.getInt(c.getColumnIndexOrThrow(ATT_ID)));
            a.setFullName(c.getString(c.getColumnIndexOrThrow(ATT_FULLNAME)));
            a.setEmail(c.getString(c.getColumnIndexOrThrow(ATT_EMAIL)));
            a.setPhone(c.getString(c.getColumnIndexOrThrow(ATT_PHONE)));
            a.setCity(c.getString(c.getColumnIndexOrThrow(ATT_CITY)));
            a.setRegion(c.getString(c.getColumnIndexOrThrow(ATT_REGION)));
            a.setTicketType(c.getString(c.getColumnIndexOrThrow(ATT_TICKET_TYPE)));
            a.setCategoryId(c.getInt(c.getColumnIndexOrThrow(ATT_CATEGORY_ID)));
            a.setCategoryName(c.getString(c.getColumnIndexOrThrow(CAT_NAME)));
        }
        c.close();
        return a;
    }

    public boolean updateAttendee(Attendee a) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ATT_FULLNAME, a.getFullName());
        cv.put(ATT_EMAIL, a.getEmail());
        cv.put(ATT_PHONE, a.getPhone());
        cv.put(ATT_CITY, a.getCity());
        cv.put(ATT_REGION, a.getRegion());
        cv.put(ATT_TICKET_TYPE, a.getTicketType());
        cv.put(ATT_CATEGORY_ID, a.getCategoryId());
        return db.update(TABLE_ATTENDEE, cv, ATT_ID + "=?",
                new String[]{String.valueOf(a.getId())}) > 0;
    }
}