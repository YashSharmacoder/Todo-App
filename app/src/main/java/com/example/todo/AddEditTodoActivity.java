package com.example.todo;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.view.View;
import android.widget.*;

import java.util.Calendar;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditTodoActivity extends AppCompatActivity {

    private EditText  etTitle, etDescription, etDueDate;
    private Spinner   spStatus, spPriority;
    private Button    btnSave, btnCancel;
    private ProgressBar progressBar;

    private int todoId = -1; // -1 means "add mode"
    private Todo existingTodo;

    private final String[] STATUS_VALUES   = {"pending", "in_progress", "completed"};
    private final String[] STATUS_LABELS   = {"Pending", "In Progress", "Completed"};
    private final String[] PRIORITY_VALUES = {"low", "medium", "high"};
    private final String[] PRIORITY_LABELS = {"Low", "Medium", "High"};


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_edit_todo);

        etTitle       = findViewById(R.id.et_title);
        etDescription = findViewById(R.id.et_description);
        etDueDate     = findViewById(R.id.et_due_date);
        spStatus      = findViewById(R.id.sp_status);
        spPriority    = findViewById(R.id.sp_priority);
        btnSave       = findViewById(R.id.btn_save);
        btnCancel     = findViewById(R.id.btn_cancel);
        progressBar   = findViewById(R.id.progress_bar);

        // ─── Spinners ─────────────────────────────────────────
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, STATUS_LABELS);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(statusAdapter);

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, PRIORITY_LABELS);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPriority.setAdapter(priorityAdapter);

        // ─── Date picker ──────────────────────────────────────
        etDueDate.setOnClickListener(v -> openDatePicker());

        // ─── Check if editing ─────────────────────────────────
        if (getIntent().hasExtra("TODO_ID")) {
            todoId = getIntent().getIntExtra("TODO_ID", -1);
            setTitle("Edit Todo");
            loadTodo(todoId);
        } else {
            setTitle("Add Todo");
            spPriority.setSelection(1); // default medium
        }

        // ─── Save ─────────────────────────────────────────────
        btnSave.setOnClickListener(v -> saveTodo());

        // ─── Cancel ───────────────────────────────────────────
        btnCancel.setOnClickListener(v -> finish());
    }

    // ─── Load existing todo for editing ───────────────────────
    private void loadTodo(int id) {
        showLoading(true);
        RetrofitClient.getInstance().getApi().getTodoById(id)
                .enqueue(new Callback<ApiResponse<Todo>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Todo>> call,
                                           Response<ApiResponse<Todo>> response) {
                        showLoading(false);
                        if (response.isSuccessful() && response.body() != null) {
                            existingTodo = response.body().getData();
                            populateFields(existingTodo);
                        }
                    }
                    @Override
                    public void onFailure(Call<ApiResponse<Todo>> call, Throwable t) {
                        showLoading(false);
                        Toast.makeText(AddEditTodoActivity.this, "Failed to load todo", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ─── Fill fields when editing ─────────────────────────────
    private void populateFields(Todo todo) {
        etTitle.setText(todo.getTitle());
        etDescription.setText(todo.getDescription());
        etDueDate.setText(todo.getDueDate());

        for (int i = 0; i < STATUS_VALUES.length; i++) {
            if (STATUS_VALUES[i].equals(todo.getStatus())) { spStatus.setSelection(i); break; }
        }
        for (int i = 0; i < PRIORITY_VALUES.length; i++) {
            if (PRIORITY_VALUES[i].equals(todo.getPriority())) { spPriority.setSelection(i); break; }
        }
    }

    // ─── Validate and save/update ─────────────────────────────
    private void saveTodo() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        String description = etDescription.getText().toString().trim();
        String dueDate     = etDueDate.getText().toString().trim();
        String status      = STATUS_VALUES[spStatus.getSelectedItemPosition()];
        String priority    = PRIORITY_VALUES[spPriority.getSelectedItemPosition()];

        Todo todo = new Todo(title, description, status, priority, dueDate.isEmpty() ? null : dueDate);

        showLoading(true);
        if (todoId == -1) {
            // CREATE
            RetrofitClient.getInstance().getApi().createTodo(todo)
                    .enqueue(new Callback<ApiResponse<Todo>>() {
                        @Override
                        public void onResponse(Call<ApiResponse<Todo>> call,
                                               Response<ApiResponse<Todo>> response) {
                            showLoading(false);
                            if (response.isSuccessful()) {
                                Toast.makeText(AddEditTodoActivity.this, "Todo added!", Toast.LENGTH_SHORT).show();
                                setResult(RESULT_OK);
                                finish();
                            }
                        }
                        @Override
                        public void onFailure(Call<ApiResponse<Todo>> call, Throwable t) {
                            showLoading(false);
                            Toast.makeText(AddEditTodoActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // UPDATE
            RetrofitClient.getInstance().getApi().updateTodo(todoId, todo)
                    .enqueue(new Callback<ApiResponse<Todo>>() {
                        @Override
                        public void onResponse(Call<ApiResponse<Todo>> call,
                                               Response<ApiResponse<Todo>> response) {
                            showLoading(false);
                            if (response.isSuccessful()) {
                                Toast.makeText(AddEditTodoActivity.this, "Todo updated!", Toast.LENGTH_SHORT).show();
                                setResult(RESULT_OK);
                                finish();
                            }
                        }
                        @Override
                        public void onFailure(Call<ApiResponse<Todo>> call, Throwable t) {
                            showLoading(false);
                            Toast.makeText(AddEditTodoActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    // ─── Date Picker ──────────────────────────────────────────
    private void openDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            String date = String.format("%04d-%02d-%02d", year, month + 1, day);
            etDueDate.setText(date);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!show);
    }

}