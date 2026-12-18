package com.nhom10.splitmate.data.local.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Khởi tạo CSDL SQLite cục bộ, quản lý kết nối và phiên bản. */
class SplitMateDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        CREATE_STATEMENTS.forEach(db::execSQL)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        listOf(
            T_SETTLEMENTS, T_SPLITS, T_EXPENSES, T_GROUP_MEMBERS, T_GROUPS, T_USERS
        ).forEach { db.execSQL("DROP TABLE IF EXISTS $it") }
        onCreate(db)
    }

    companion object {
        const val DATABASE_NAME = "splitmate.db"
        const val DATABASE_VERSION = 1

        const val T_USERS = "users"
        const val T_GROUPS = "expense_groups"
        const val T_GROUP_MEMBERS = "group_members"
        const val T_EXPENSES = "expenses"
        const val T_SPLITS = "expense_splits"
        const val T_SETTLEMENTS = "settlements"

        private val CREATE_STATEMENTS = listOf(
            """
            CREATE TABLE $T_USERS (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                avatar_uri TEXT,
                phone_number TEXT
            )""",
            """
            CREATE TABLE $T_GROUPS (
                group_id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT,
                created_at INTEGER NOT NULL
            )""",
            """
            CREATE TABLE $T_GROUP_MEMBERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                group_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                joined_at INTEGER NOT NULL,
                FOREIGN KEY (group_id) REFERENCES $T_GROUPS(group_id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES $T_USERS(user_id) ON DELETE CASCADE,
                UNIQUE(group_id, user_id)
            )""",
            """
            CREATE TABLE $T_EXPENSES (
                expense_id INTEGER PRIMARY KEY AUTOINCREMENT,
                group_id INTEGER NOT NULL,
                payer_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                amount REAL NOT NULL CHECK(amount > 0),
                category TEXT NOT NULL,
                split_type TEXT NOT NULL,
                receipt_image_uri TEXT,
                expense_date INTEGER NOT NULL,
                FOREIGN KEY (group_id) REFERENCES $T_GROUPS(group_id) ON DELETE CASCADE,
                FOREIGN KEY (payer_id) REFERENCES $T_USERS(user_id)
            )""",
            """
            CREATE TABLE $T_SPLITS (
                split_id INTEGER PRIMARY KEY AUTOINCREMENT,
                expense_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                owed_share REAL NOT NULL CHECK(owed_share >= 0),
                FOREIGN KEY (expense_id) REFERENCES $T_EXPENSES(expense_id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES $T_USERS(user_id)
            )""",
            """
            CREATE TABLE $T_SETTLEMENTS (
                settlement_id INTEGER PRIMARY KEY AUTOINCREMENT,
                group_id INTEGER NOT NULL,
                from_user_id INTEGER NOT NULL,
                to_user_id INTEGER NOT NULL,
                amount REAL NOT NULL CHECK(amount > 0),
                status TEXT NOT NULL DEFAULT 'COMPLETED',
                settled_at INTEGER NOT NULL,
                FOREIGN KEY (group_id) REFERENCES $T_GROUPS(group_id) ON DELETE CASCADE,
                FOREIGN KEY (from_user_id) REFERENCES $T_USERS(user_id),
                FOREIGN KEY (to_user_id) REFERENCES $T_USERS(user_id)
            )""",
            "CREATE INDEX idx_expenses_group_id ON $T_EXPENSES(group_id)",
            "CREATE INDEX idx_splits_expense_id ON $T_SPLITS(expense_id)",
            "CREATE INDEX idx_settlements_group_id ON $T_SETTLEMENTS(group_id)",
        )

        @Volatile
        private var instance: SplitMateDatabase? = null

        fun getInstance(context: Context): SplitMateDatabase =
            instance ?: synchronized(this) {
                instance ?: SplitMateDatabase(context).also { instance = it }
            }
    }
}
