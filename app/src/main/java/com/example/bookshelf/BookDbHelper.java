package com.example.bookshelf;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class BookDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "library.db";
    private static final int DB_VERSION = 1;

    public BookDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE books ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT NOT NULL, "
                + "author TEXT NOT NULL, "
                + "year_published INTEGER NOT NULL, "
                + "available INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS books");
        onCreate(db);
    }

    private ContentValues toValues(Book b) {
        ContentValues v = new ContentValues();
        v.put("title", b.title);
        v.put("author", b.author);
        v.put("year_published", b.yearPublished);
        v.put("available", b.available ? 1 : 0);
        return v;
    }

    public long addBook(Book b) {
        return getWritableDatabase().insert("books", null, toValues(b));
    }

    public int updateBook(Book b) {
        return getWritableDatabase().update("books", toValues(b),
                "id = ?", new String[]{String.valueOf(b.id)});
    }

    public int deleteBook(long id) {
        return getWritableDatabase().delete("books",
                "id = ?", new String[]{String.valueOf(id)});
    }

    // Empty query returns every book; otherwise filters by title
    public List<Book> getBooks(String titleQuery) {
        List<Book> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query("books", null,
                "title LIKE ?", new String[]{"%" + titleQuery + "%"},
                null, null, "title COLLATE NOCASE ASC");
        while (c.moveToNext()) {
            list.add(new Book(
                    c.getLong(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("title")),
                    c.getString(c.getColumnIndexOrThrow("author")),
                    c.getInt(c.getColumnIndexOrThrow("year_published")),
                    c.getInt(c.getColumnIndexOrThrow("available")) == 1));
        }
        c.close();
        return list;
    }

    public long countBooks() {
        return DatabaseUtils.queryNumEntries(getReadableDatabase(), "books");
    }
}