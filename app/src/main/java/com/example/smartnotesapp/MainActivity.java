package com.example.smartnotesapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.SearchView.SearchAutoComplete;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    NotesDatabase db;
    RecyclerView rv;
    NotesAdapter adapter;
    FloatingActionButton fab;
    Note deletedNote;
    int deletedPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Smart Notes");

        db = new NotesDatabase(this);
        rv = findViewById(R.id.notesRecyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new NotesAdapter(this, new ArrayList<>(), db);
        rv.setAdapter(adapter);

        fab = findViewById(R.id.fabAddNote);
        fab.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddNoteActivity.class)));

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                deletedPosition = viewHolder.getAdapterPosition();
                deletedNote = adapter.getNotes().get(deletedPosition);

                db.deleteNote(deletedNote.getId());
                adapter.getNotes().remove(deletedPosition);
                adapter.notifyItemRemoved(deletedPosition);

                Snackbar.make(rv, "Note deleted", Snackbar.LENGTH_LONG)
                        .setAction("Undo", v -> {
                            db.addNote(deletedNote.getTitle(), deletedNote.getContent(), deletedNote.getDate());
                            loadNotes();
                        })
                        .show();
            }
        }).attachToRecyclerView(rv);

        loadNotes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    private void loadNotes() {
        ArrayList<Note> list = db.getAllNotes();
        adapter.setNotes(list);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_search, menu);

        SearchView searchView = (SearchView) menu.findItem(R.id.action_search).getActionView();
        searchView.setQueryHint("Search Notes...");
        searchView.setIconifiedByDefault(true);

        int textId = searchView.getContext().getResources().getIdentifier("android:id/search_src_text", null, null);
        @SuppressLint("RestrictedApi") SearchAutoComplete textView = searchView.findViewById(textId);

        if (textView != null) {
            textView.setTextColor(getResources().getColor(android.R.color.white));
            textView.setHintTextColor(getResources().getColor(android.R.color.darker_gray));
        }

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.getFilter().filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return false;
            }
        });

        return true;
    }
}