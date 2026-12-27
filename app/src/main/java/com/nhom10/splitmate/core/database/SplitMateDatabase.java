package com.nhom10.splitmate.core.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Tạo CSDL SQLite cục bộ và quản lý phiên bản. */
public class SplitMateDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "splitmate.db";
    private static final int DATABASE_VERSION = 1;

    private static final String CREATE_USERS = """
            CREATE TABLE users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                avatar_uri TEXT,
                phone_number TEXT
            )""";

    private static final String CREATE_GROUPS = """
            CREATE TABLE expense_groups (
                group_id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT,
                created_at INTEGER NOT NULL
            )""";

    private static final String CREATE_GROUP_MEMBERS = """
            CREATE TABLE group_members (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                group_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                joined_at INTEGER NOT NULL,
                FOREIGN KEY (group_id) REFERENCES expense_groups(group_id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
                UNIQUE(group_id, user_id)
            )""";

    private static final String CREATE_EXPENSES = """
            CREATE TABLE expenses (
                expense_id INTEGER PRIMARY KEY AUTOINCREMENT,
                group_id INTEGER NOT NULL,
                payer_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                amount REAL NOT NULL CHECK(amount > 0),
                category TEXT NOT NULL,
                split_type TEXT NOT NULL,
                receipt_image_uri TEXT,
                expense_date INTEGER NOT NULL,
                FOREIGN KEY (group_id) REFERENCES expense_groups(group_id) ON DELETE CASCADE,
                FOREIGN KEY (payer_id) REFERENCES users(user_id)
            )""";

    private static final String CREATE_SPLITS = """
            CREATE TABLE expense_splits (
                split_id INTEGER PRIMARY KEY AUTOINCREMENT,
                expense_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                owed_share REAL NOT NULL CHECK(owed_share >= 0),
                FOREIGN KEY (expense_id) REFERENCES expenses(expense_id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(user_id)
            )""";

    private static final String CREATE_SETTLEMENTS = """
            CREATE TABLE settlements (
                settlement_id INTEGER PRIMARY KEY AUTOINCREMENT,
                group_id INTEGER NOT NULL,
                from_user_id INTEGER NOT NULL,
                to_user_id INTEGER NOT NULL,
                amount REAL NOT NULL CHECK(amount > 0),
                status TEXT NOT NULL DEFAULT 'COMPLETED',
                settled_at INTEGER NOT NULL,
                FOREIGN KEY (group_id) REFERENCES expense_groups(group_id) ON DELETE CASCADE,
                FOREIGN KEY (from_user_id) REFERENCES users(user_id),
                FOREIGN KEY (to_user_id) REFERENCES users(user_id)
            )""";

    public SplitMateDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_GROUPS);
        db.execSQL(CREATE_GROUP_MEMBERS);
        db.execSQL(CREATE_EXPENSES);
        db.execSQL(CREATE_SPLITS);
        db.execSQL(CREATE_SETTLEMENTS);

        db.execSQL("CREATE INDEX idx_expenses_group_id ON expenses(group_id)");
        db.execSQL("CREATE INDEX idx_splits_expense_id ON expense_splits(expense_id)");
        db.execSQL("CREATE INDEX idx_settlements_group_id ON settlements(group_id)");
    }

    /** Xóa bảng con trước, bảng cha sau, rồi tạo lại từ đầu. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS settlements");
        db.execSQL("DROP TABLE IF EXISTS expense_splits");
        db.execSQL("DROP TABLE IF EXISTS expenses");
        db.execSQL("DROP TABLE IF EXISTS group_members");
        db.execSQL("DROP TABLE IF EXISTS expense_groups");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}
