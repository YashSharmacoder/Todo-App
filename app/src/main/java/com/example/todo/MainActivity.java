package com.example.todo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements TodoAdapter.OnTodoClickListener {

    private TodoAdapter  adapter;
    private List<Todo>   todoList;
    private ProgressBar  progressBar;
    private TextView     tvEmpty;

    // Modern Activity Result API launchers replacing startActivityForResult
    private final ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadTodos();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        RecyclerView recyclerView = findViewById(R.id.recycler_todos);
        progressBar  = findViewById(R.id.progress_bar);
        tvEmpty      = findViewById(R.id.tv_empty);
        FloatingActionButton fabAdd = findViewById(R.id.fab_add);

        todoList = new ArrayList<>();
        adapter  = new TodoAdapter(this, todoList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTodoActivity.class);
            activityResultLauncher.launch(intent);
        });

        loadTodos();
    }

    private void loadTodos() {
        showLoading(true);
        RetrofitClient.getInstance().getApi().getAllTodos()
                .enqueue(new Callback<ApiResponse<List<Todo>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<Todo>>> call,
                                           Response<ApiResponse<List<Todo>>> response) {
                        showLoading(false);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            List<Todo> data = response.body().getData();
                            todoList.clear();
                            if (data != null) {
                                todoList.addAll(data);
                            }
                            adapter.updateList(todoList);
                            tvEmpty.setVisibility(todoList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            showToast("Failed to load todos");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<Todo>>> call, Throwable t) {
                        showLoading(false);
                        showToast("Network error: " + t.getMessage());
                    }
                });
    }

    @Override
    public void onTodoClick(Todo todo) {
        Intent intent = new Intent(this, TodoDetailActivity.class);
        intent.putExtra("TODO_ID", todo.getId());
        activityResultLauncher.launch(intent);
    }

    @Override
    public void onDeleteClick(Todo todo, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Todo")
                .setMessage("Are you sure you want to delete \"" + todo.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> deleteTodo(todo, position))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onStatusToggle(Todo todo, int position) {
        String newStatus = "completed".equals(todo.getStatus()) ? "pending" : "completed";
        todo.setStatus(newStatus);

        RetrofitClient.getInstance().getApi().updateTodo(todo.getId(), todo)
                .enqueue(new Callback<ApiResponse<Todo>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Todo>> call,
                                           Response<ApiResponse<Todo>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            adapter.notifyItemChanged(position);
                            showToast(newStatus.equals("completed") ? "Marked as done!" : "Marked as pending");
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<Todo>> call, Throwable t) {
                        showToast("Failed to update status");
                    }
                });
    }

    private void deleteTodo(Todo todo, int position) {
        RetrofitClient.getInstance().getApi().deleteTodo(todo.getId())
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Void>> call,
                                           Response<ApiResponse<Void>> response) {
                        if (response.isSuccessful()) {
                            adapter.removeItem(position);
                            showToast("Todo deleted");
                            tvEmpty.setVisibility(todoList.isEmpty() ? View.VISIBLE : View.GONE);
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                        showToast("Delete failed: " + t.getMessage());
                    }
                });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}