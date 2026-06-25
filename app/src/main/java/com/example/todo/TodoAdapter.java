package com.example.todo;

import android.content.Context;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder>
{
    private final Context context;
    private List<Todo> todoList;
    private final OnTodoClickListener listener;

    public interface OnTodoClickListener {
        void onTodoClick(Todo todo);
        void onDeleteClick(Todo todo, int position);
        void onStatusToggle(Todo todo, int position);
    }

    public TodoAdapter(Context context, List<Todo> todoList, OnTodoClickListener listener) {
        this.context  = context;
        this.todoList = todoList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_todo, parent, false);
        return new TodoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        Todo todo = todoList.get(position);

        holder.tvTitle.setText(todo.getTitle());
        holder.tvDescription.setText(todo.getDescription() != null ? todo.getDescription() : "");
        holder.tvStatus.setText(todo.getStatus().replace("_", " ").toUpperCase());
        holder.tvPriority.setText(todo.getPriority().toUpperCase());
        holder.tvDueDate.setText(todo.getDueDate() != null ? "Due: " + todo.getDueDate() : "No due date");

        // ─── Priority color ───────────────────────────────────
        switch (todo.getPriority()) {
            case "high":   holder.tvPriority.setBackgroundColor(Color.parseColor("#FFCDD2")); break;
            case "medium": holder.tvPriority.setBackgroundColor(Color.parseColor("#FFF9C4")); break;
            default:       holder.tvPriority.setBackgroundColor(Color.parseColor("#C8E6C9")); break;
        }

        // ─── Status color ─────────────────────────────────────
        switch (todo.getStatus()) {
            case "completed":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#A5D6A7"));
                holder.tvStatus.setTextColor(Color.parseColor("#1B5E20"));
                break;
            case "in_progress":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#90CAF9"));
                holder.tvStatus.setTextColor(Color.parseColor("#0D47A1"));
                break;
            default:
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FFECB3"));
                holder.tvStatus.setTextColor(Color.parseColor("#E65100"));
                break;
        }

        // ─── Click listeners ──────────────────────────────────
        holder.cardView.setOnClickListener(v -> listener.onTodoClick(todo));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(todo, holder.getAdapterPosition()));
        holder.cbDone.setChecked("completed".equals(todo.getStatus()));
        holder.cbDone.setOnClickListener(v -> listener.onStatusToggle(todo, holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() { return todoList.size(); }

    public void updateList(List<Todo> newList) {
        this.todoList = newList;
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        todoList.remove(position);
        notifyItemRemoved(position);
    }

    // ─── ViewHolder ───────────────────────────────────────────
    static class TodoViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvTitle, tvDescription, tvStatus, tvPriority, tvDueDate;
        ImageButton btnDelete;
        CheckBox cbDone;

        TodoViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView      = itemView.findViewById(R.id.card_todo);
            tvTitle       = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvStatus      = itemView.findViewById(R.id.tv_status);
            tvPriority    = itemView.findViewById(R.id.tv_priority);
            tvDueDate     = itemView.findViewById(R.id.tv_due_date);
            btnDelete     = itemView.findViewById(R.id.btn_delete);
            cbDone        = itemView.findViewById(R.id.cb_done);
        }
    }

}
