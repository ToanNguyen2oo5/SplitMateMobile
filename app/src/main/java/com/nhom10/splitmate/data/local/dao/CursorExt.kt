package com.nhom10.splitmate.data.local.dao

import android.database.Cursor

internal fun Cursor.long(column: String): Long = getLong(getColumnIndexOrThrow(column))
internal fun Cursor.double(column: String): Double = getDouble(getColumnIndexOrThrow(column))
internal fun Cursor.string(column: String): String = getString(getColumnIndexOrThrow(column))
internal fun Cursor.stringOrNull(column: String): String? {
    val idx = getColumnIndexOrThrow(column)
    return if (isNull(idx)) null else getString(idx)
}

internal inline fun <T> Cursor.mapAll(transform: (Cursor) -> T): List<T> = use {
    val list = ArrayList<T>(count)
    while (moveToNext()) list += transform(this)
    list
}
