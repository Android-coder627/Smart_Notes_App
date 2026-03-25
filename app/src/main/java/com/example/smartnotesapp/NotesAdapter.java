package com.example.smartnotesapp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.widget.Filter;
import android.widget.Filterable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.VH> implements Filterable {

    private Context context;
    private ArrayList<Note> notes;
    private ArrayList<Note> allNotes;
    private NotesDatabase db;

    public NotesAdapter(Context context, ArrayList<Note> notes, NotesDatabase db) {
        this.context = context;
        this.notes = notes;
        this.db = db;
        this.allNotes = new ArrayList<>(notes);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_note, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Note n = notes.get(position);
        holder.tvTitle.setText(n.getTitle());
        holder.tvContent.setText(n.getContent());
        holder.tvDate.setText(n.getDate());

        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, AddNoteActivity.class);
            i.putExtra("id", n.getId());
            i.putExtra("title", n.getTitle());
            i.putExtra("content", n.getContent());
            context.startActivity(i);
        });

        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete note")
                    .setMessage("Are you sure you want to delete this note?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        db.deleteNote(n.getId());
                        notes.remove(position);
                        notifyItemRemoved(position);
                        Toast.makeText(context, "Note deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvDate;
        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvContent = itemView.findViewById(R.id.tvContent);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }

    public void setNotes(ArrayList<Note> list) {
        notes = list;
        allNotes = new ArrayList<>(list); // update backup too
        notifyDataSetChanged();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                ArrayList<Note> filteredList = new ArrayList<>();
                if (constraint == null || constraint.length() == 0) {
                    filteredList.addAll(allNotes);
                } else {
                    String filterPattern = constraint.toString().toLowerCase().trim();
                    for (Note note : allNotes) {
                        if (note.getTitle().toLowerCase().contains(filterPattern)
                                || note.getContent().toLowerCase().contains(filterPattern)) {
                            filteredList.add(note);
                        }
                    }
                }
                FilterResults results = new FilterResults();
                results.values = filteredList;
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                notes.clear();
                notes.addAll((ArrayList<Note>) results.values);
                notifyDataSetChanged();
            }
        };
    }
    public ArrayList<Note> getNotes(){
        return notes;
    }
}