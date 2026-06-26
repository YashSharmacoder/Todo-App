package com.example.todo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoDetailActivity extends AppCompatActivity {
    private TextView    tvTitle, tvDescription, tvStatus, tvPriority, tvDueDate, tvCreated;
    private ProgressBar progressBar;
    private int  todoId;

    private final ActivityResultLauncher<Intent> editResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadTodo();
                    setResult(RESULT_OK);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_todo_detail);

        tvTitle       = findViewById(R.id.tv_detail_title);
        tvDescription = findViewById(R.id.tv_detail_description);
        tvStatus      = findViewById(R.id.tv_detail_status);
        tvPriority    = findViewById(R.id.tv_detail_priority);
        tvDueDate     = findViewById(R.id.tv_detail_due_date);
        tvCreated     = findViewById(R.id.tv_detail_created);
        Button btnEdit = findViewById(R.id.btn_edit);
        Button btnDelete = findViewById(R.id.btn_delete);
        progressBar   = findViewById(R.id.progress_bar);

        todoId = getIntent().getIntExtra("TODO_ID", -1);
        if (todoId == -1) { finish(); return; }

        loadTodo();

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTodoActivity.class);
            intent.putExtra("TODO_ID", todoId);
            editResultLauncher.launch(intent);
        });

        btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete Todo")
                        .setMessage("Delete this todo permanently?")
                        .setPositiveButton("Delete", (d, w) -> deleteTodo())
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }

    private void loadTodo() {
        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getInstance().getApi().getTodoById(todoId)
                .enqueue(new Callback<ApiResponse<Todo>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Todo>> call,
                                           @NonNull Response<ApiResponse<Todo>> response) {
                        progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            Todo currentTodo = response.body().getData();
                            if (currentTodo != null) {
                                bindData(currentTodo);
                            }
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Todo>> call, @NonNull Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(TodoDetailActivity.this, "Failed to load", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void bindData(Todo todo) {
        tvTitle.setText(todo.getTitle());
        tvDescription.setText(todo.getDescription() != null && !todo.getDescription().isEmpty()
                ? todo.getDescription() : "No description");
        tvStatus.setText(String.format("Status: %s", todo.getStatus().replace("_", " ").toUpperCase(Locale.ROOT)));
        tvPriority.setText(String.format("Priority: %s", todo.getPriority().toUpperCase(Locale.ROOT)));
        tvDueDate.setText(String.format("Due Date: %s", todo.getDueDate() != null ? todo.getDueDate() : "Not set"));
        tvCreated.setText(String.format("Created: %s", todo.getCreatedAt() != null ? todo.getCreatedAt() : "-"));
    }

    private void deleteTodo() {
        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getInstance().getApi().deleteTodo(todoId)
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Void>> call,
                                           @NonNull Response<ApiResponse<Void>> response) {
                        progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful()) {
                            Toast.makeText(TodoDetailActivity.this, "Deleted!", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(TodoDetailActivity.this, "Delete failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}