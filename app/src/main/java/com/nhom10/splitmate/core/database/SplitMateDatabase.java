package com.nhom10.splitmate.core.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Khởi tạo CSDL SQLite cục bộ, quản lý kết nối và phiên bản. */
public class SplitMateDatabase extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "splitmate.db";
    public static final int DATABASE_VERSION = 1;

    public static final String T_USERS = "users";
    public static final String T_GROUPS = "expense_groups";
    public static final String T_GROUP_MEMBERS = "group_members";
    public static final String T_EXPENSES = "expenses";
    public static final String T_SPLITS = "expense_splits";
    public static final String T_SETTLEMENTS = "settlements";

    private static final String[] CREATE_STATEMENTS = {
            "CREATE TABLE " + T_USERS + " ("
                    + "user_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "name TEXT NOT NULL,"
                    + "avatar_uri TEXT,"
                    + "phone_number TEXT)",
            "CREATE TABLE " + T_GROUPS + " ("
                    + "group_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "title TEXT NOT NULL,"
                    + "description TEXT,"
                    + "created_at INTEGER NOT NULL)",
            "CREATE TABLE " + T_GROUP_MEMBERS + " ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "group_id INTEGER NOT NULL,"
                    + "user_id INTEGER NOT NULL,"
                    + "joined_at INTEGER NOT NULL,"
                    + "FOREIGN KEY (group_id) REFERENCES " + T_GROUPS + "(group_id) ON DELETE CASCADE,"
                    + "FOREIGN KEY (user_id) REFERENCES " + T_USERS + "(user_id) ON DELETE CASCADE,"
                    + "UNIQUE(group_id, user_id))",
            "CREATE TABLE " + T_EXPENSES + " ("
                    + "expense_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "group_id INTEGER NOT NULL,"
                    + "payer_id INTEGER NOT NULL,"
                    + "title TEXT NOT NULL,"
                    + "amount REAL NOT NULL CHECK(amount > 0),"
                    + "category TEXT NOT NULL,"
                    + "split_type TEXT NOT NULL,"
                    + "receipt_image_uri TEXT,"
                    + "expense_date INTEGER NOT NULL,"
                    + "FOREIGN KEY (group_id) REFERENCES " + T_GROUPS + "(group_id) ON DELETE CASCADE,"
                    + "FOREIGN KEY (payer_id) REFERENCES " + T_USERS + "(user_id))",
            "CREATE TABLE " + T_SPLITS + " ("
                    + "split_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "expense_id INTEGER NOT NULL,"
                    + "user_id INTEGER NOT NULL,"
                    + "owed_share REAL NOT NULL CHECK(owed_share >= 0),"
                    + "FOREIGN KEY (expense_id) REFERENCES " + T_EXPENSES + "(expense_id) ON DELETE CASCADE,"
                    + "FOREIGN KEY (user_id) REFERENCES " + T_USERS + "(user_id))",
            "CREATE TABLE " + T_SETTLEMENTS + " ("
                    + "settlement_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "group_id INTEGER NOT NULL,"
                    + "from_user_id INTEGER NOT NULL,"
                    + "to_user_id INTEGER NOT NULL,"
                    + "amount REAL NOT NULL CHECK(amount > 0),"
                    + "status TEXT NOT NULL DEFAULT 'COMPLETED',"
                    + "settled_at INTEGER NOT NULL,"
                    + "FOREIGN KEY (group_id) REFERENCES " + T_GROUPS + "(group_id) ON DELETE CASCADE,"
                    + "FOREIGN KEY (from_user_id) REFERENCES " + T_USERS + "(user_id),"
                    + "FOREIGN KEY (to_user_id) REFERENCES " + T_USERS + "(user_id))",
            "CREATE INDEX idx_expenses_group_id ON " + T_EXPENSES + "(group_id)",
            "CREATE INDEX idx_splits_expense_id ON " + T_SPLITS + "(expense_id)",
            "CREATE INDEX idx_settlements_group_id ON " + T_SETTLEMENTS + "(group_id)",
    };

    private static volatile SplitMateDatabase instance;

    public static SplitMateDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (SplitMateDatabase.class) {
                if (instance == null) instance = new SplitMateDatabase(context.getApplicationContext());
            }
        }
        return instance;
    }

    private SplitMateDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        for (String sql : CREATE_STATEMENTS) db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        String[] tables = {T_SETTLEMENTS, T_SPLITS, T_EXPENSES, T_GROUP_MEMBERS, T_GROUPS, T_USERS};
        for (String t : tables) db.execSQL("DROP TABLE IF EXISTS " + t);
        onCreate(db);
    }
}
