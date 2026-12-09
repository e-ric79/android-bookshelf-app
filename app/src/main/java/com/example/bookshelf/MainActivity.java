package com.example.bookshelf;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BookDbHelper db;
    private EditText etTitle, etAuthor, etYear, etSearch;
    private CheckBox cbAvailable;
    private TextView tvCount;
    private ListView lvBooks;

    private ArrayAdapter<Book> adapter;
    private final List<Book> shown = new ArrayList<>();
    private Book selected = null;   // the book currently loaded in the form

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new BookDbHelper(this);

        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etYear = findViewById(R.id.etYear);
        etSearch = findViewById(R.id.etSearch);
        cbAvailable = findViewById(R.id.cbAvailable);
        tvCount = findViewById(R.id.tvCount);
        lvBooks = findViewById(R.id.lvBooks);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, shown);
        lvBooks.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        btnAdd.setOnClickListener(v -> addBook());
        btnUpdate.setOnClickListener(v -> updateBook());
        btnDelete.setOnClickListener(v -> confirmDelete());

        // Tapping a row loads that book into the form for editing
        lvBooks.setOnItemClickListener((parent, view, position, id) -> {
            selected = shown.get(position);
            etTitle.setText(selected.title);
            etAuthor.setText(selected.author);
            etYear.setText(String.valueOf(selected.yearPublished));
            cbAvailable.setChecked(selected.available);
        });

        // Live title search
        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { refresh(); }
            public void afterTextChanged(Editable s) {}
        });

        refresh();
    }

    // ---------- Validation ----------

    // Returns a Book built from the form, or null if input is invalid
    private Book readForm() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String yearText = etYear.getText().toString().trim();

        if (title.isEmpty() || author.isEmpty() || yearText.isEmpty()) {
            toast("No empty fields allowed");
            return null;
        }

        int year = Integer.parseInt(yearText);
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        if (year < 1000 || year > currentYear) {
            toast("Year must be between 1000 and " + currentYear);
            return null;
        }

        long id = (selected != null) ? selected.id : 0;
        return new Book(id, title, author, year, cbAvailable.isChecked());
    }

    // ---------- CRUD actions ----------

    private void addBook() {
        Book b = readForm();
        if (b == null) return;
        db.addBook(b);
        toast("Book added");
        clearForm();
        refresh();
    }

    private void updateBook() {
        if (selected == null) {
            toast("Tap a book in the list first");
            return;
        }
        Book b = readForm();
        if (b == null) return;
        db.updateBook(b);
        toast("Book updated");
        clearForm();
        refresh();
    }

    private void confirmDelete() {
        if (selected == null) {
            toast("Tap a book in the list first");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Delete book")
                .setMessage("Delete \"" + selected.title + "\"? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteBook(selected.id);
                    toast("Book deleted");
                    clearForm();
                    refresh();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ---------- Helpers ----------

    private void refresh() {
        shown.clear();
        shown.addAll(db.getBooks(etSearch.getText().toString().trim()));
        adapter.notifyDataSetChanged();
        tvCount.setText("Total books: " + db.countBooks());
    }

    private void clearForm() {
        selected = null;
        etTitle.setText("");
        etAuthor.setText("");
        etYear.setText("");
        cbAvailable.setChecked(true);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}