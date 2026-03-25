package com.example.smartnotesapp; // change to your package

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class NotesDatabase extends SQLiteOpenHelper {

    private static final String DB_NAME = "notesdb";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "notes";
    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_CONTENT = "content";
    private static final String COL_DATE = "date";

    public NotesDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String q = "CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT, "
                + COL_CONTENT + " TEXT, "
                + COL_DATE + " TEXT)";
        db.execSQL(q);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public long addNote(String title, String content, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_TITLE, title);
        v.put(COL_CONTENT, content);
        v.put(COL_DATE, date);
        long id = db.insert(TABLE, null, v);
        db.close();
        return id;
    }

    public ArrayList<Note> getAllNotes() {
        ArrayList<Note> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY " + COL_ID + " DESC", null);
        if (c.moveToFirst()) {
            do {
                int id = c.getInt(c.getColumnIndexOrThrow(COL_ID));
                String title = c.getString(c.getColumnIndexOrThrow(COL_TITLE));
                String content = c.getString(c.getColumnIndexOrThrow(COL_CONTENT));
                String date = c.getString(c.getColumnIndexOrThrow(COL_DATE));
                list.add(new Note(id, title, content, date));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    public int updateNote(int id, String title, String content, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_TITLE, title);
        v.put(COL_CONTENT, content);
        v.put(COL_DATE, date);
        int rows = db.update(TABLE, v, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public int deleteNote(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}