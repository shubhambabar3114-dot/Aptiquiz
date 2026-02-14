package com.bob.quiz1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.bob.quiz1.Models.CategoryModel;
import com.bob.quiz1.Models.HistoryModel;
import com.bob.quiz1.Models.QuestionsModel;
import com.bob.quiz1.Models.SubCategoryModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

public class DbHelper extends SQLiteOpenHelper {

    private static final String ASSET_NAME = "AdminQuizDB.db";
    private static final String DB_NAME = "QuizDB.db";
    private static final int DB_VERSION = 8;
    private static String DB_PATH = "";
    private SQLiteDatabase mDataBase;
    private final Context mContext;

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        DB_PATH = context.getApplicationInfo().dataDir + "/databases/";
        this.mContext = context;

        try {
            createDataBase();
        } catch (IOException e) {
            throw new Error("Unable to create database");
        }
    }

    public void createDataBase() throws IOException {
        boolean dbExist = checkDataBase();

        if (!dbExist) {
            this.getReadableDatabase();
            this.close();
            try {
                copyDataBase();
            } catch (IOException e) {
                throw new Error("Error copying database");
            }
        }
    }

    private boolean checkDataBase() {
        File dbFile = new File(DB_PATH + DB_NAME);
        return dbFile.exists();
    }

    private void copyDataBase() throws IOException {
        InputStream myInput = mContext.getAssets().open(ASSET_NAME);
        String outFileName = DB_PATH + DB_NAME;
        OutputStream myOutput = new FileOutputStream(outFileName);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = myInput.read(buffer)) > 0) {
            myOutput.write(buffer, 0, length);
        }
        myOutput.flush();
        myOutput.close();
        myInput.close();
    }

    public void openDataBase() throws SQLException {
        String myPath = DB_PATH + DB_NAME;
        mDataBase = SQLiteDatabase.openDatabase(myPath, null, SQLiteDatabase.OPEN_READWRITE);
    }

    @Override
    public synchronized void close() {
        if (mDataBase != null)
            mDataBase.close();
        super.close();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (newVersion > oldVersion) {
            File dbFile = new File(DB_PATH + DB_NAME);
            if (dbFile.exists()) {
                dbFile.delete();
            }
            try {
                copyDataBase();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public ArrayList<CategoryModel> getAllCategories() {
        ArrayList<CategoryModel> categoryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM categories", null);
            if (cursor.moveToFirst()) {
                do {
                    CategoryModel model = new CategoryModel();
                    model.setKey(cursor.getString(cursor.getColumnIndexOrThrow("key_id")));
                    model.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
                    model.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));

                    try {
                        int imageIndex = cursor.getColumnIndex("category_image");
                        if (imageIndex != -1) {
                            byte[] blob = cursor.getBlob(imageIndex);
                            if (blob != null && blob.length > 0) {
                                model.setCategoryImageBlob(blob);
                            } else {
                                model.setCategoryImage(cursor.getString(imageIndex));
                            }
                        }
                    } catch (Exception e) {
                        model.setCategoryImage(cursor.getString(cursor.getColumnIndexOrThrow("category_image")));
                    }

                    categoryList.add(model);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DbHelper", "Error getting categories", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return categoryList;
    }

    public ArrayList<SubCategoryModel> getSubCategories(String categoryId) {
        ArrayList<SubCategoryModel> subCategoryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM subcategories WHERE category_fk = ?", new String[]{categoryId});
            if (cursor.moveToFirst()) {
                do {
                    SubCategoryModel model = new SubCategoryModel();
                    model.setKey(cursor.getString(cursor.getColumnIndexOrThrow("key_id")));
                    model.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("subcategory_name")));
                    subCategoryList.add(model);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DbHelper", "Error getting subcategories for categoryId: " + categoryId, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        Log.d("DbHelper", "Found " + subCategoryList.size() + " subcategories for categoryId: " + categoryId);
        return subCategoryList;
    }

    public ArrayList<QuestionsModel> getQuestions(String subCategoryId) {
        ArrayList<QuestionsModel> questions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM questions WHERE subcategory_fk = ?", new String[]{subCategoryId});
            if (cursor.moveToFirst()) {
                do {
                    questions.add(new QuestionsModel(
                            cursor.getString(cursor.getColumnIndexOrThrow("question")),
                            cursor.getString(cursor.getColumnIndexOrThrow("option_a")),
                            cursor.getString(cursor.getColumnIndexOrThrow("option_b")),
                            cursor.getString(cursor.getColumnIndexOrThrow("option_c")),
                            cursor.getString(cursor.getColumnIndexOrThrow("option_d")),
                            cursor.getString(cursor.getColumnIndexOrThrow("correct_answer"))
                    ));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DbHelper", "Error getting questions for subCategoryId: " + subCategoryId, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        Log.d("DbHelper", "Found " + questions.size() + " questions for subCategoryId: " + subCategoryId);
        return questions;
    }

    public void createHistoryTable(SQLiteDatabase db) {
        String CREATE_HISTORY_TABLE = "CREATE TABLE IF NOT EXISTS history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "total_questions INTEGER, " +
                "correct INTEGER, " +
                "wrong INTEGER, " +
                "status TEXT, " +
                "date TEXT, " +
                "category_name TEXT, " +
                "subcategory_name TEXT, " +
                "user_email TEXT)";
        db.execSQL(CREATE_HISTORY_TABLE);
    }

    public void insertHistory(HistoryModel history, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        createHistoryTable(db);

        ContentValues values = new ContentValues();
        values.put("total_questions", history.getTotalQuestions());
        values.put("correct", history.getCorrect());
        values.put("wrong", history.getWrong());
        values.put("status", history.getStatus());
        values.put("date", history.getDate());
        values.put("category_name", history.getCategoryName());
        values.put("subcategory_name", history.getSubCategoryName());
        values.put("user_email", userEmail);

        db.insert("history", null, values);
    }

    public ArrayList<HistoryModel> getRecentHistory(String userEmail) {
        ArrayList<HistoryModel> historyList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        createHistoryTable(db);

        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM history WHERE user_email = ? ORDER BY id DESC LIMIT 5", new String[]{userEmail});
            if (cursor.moveToFirst()) {
                do {
                    String catName = "";
                    String subCatName = "";
                    try {
                        catName = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
                    } catch (IllegalArgumentException e) {}

                    try {
                        subCatName = cursor.getString(cursor.getColumnIndexOrThrow("subcategory_name"));
                    } catch (IllegalArgumentException e) {}

                    if (catName == null) catName = "Unknown Category";
                    if (subCatName == null) subCatName = "Unknown SubCategory";

                    HistoryModel model = new HistoryModel(
                            cursor.getInt(cursor.getColumnIndexOrThrow("total_questions")),
                            cursor.getInt(cursor.getColumnIndexOrThrow("correct")),
                            cursor.getInt(cursor.getColumnIndexOrThrow("wrong")),
                            cursor.getString(cursor.getColumnIndexOrThrow("status")),
                            cursor.getString(cursor.getColumnIndexOrThrow("date")),
                            catName,
                            subCatName
                    );
                    historyList.add(model);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DbHelper", "Error getting history", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return historyList;
    }


    public void createUserTable(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "phone TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT)";
        db.execSQL(CREATE_USERS_TABLE);
    }

    public boolean registerUser(String name, String phone, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        createUserTable(db);

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("email", email);
        values.put("password", password);

        long result = db.insert("users", null, values);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        createUserTable(db);

        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE email = ? AND password = ?", new String[]{email, password});
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        createUserTable(db);
        Cursor cursor = db.rawQuery("SELECT name FROM users WHERE email = ?", new String[]{email});
        String name = "User";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }
}
