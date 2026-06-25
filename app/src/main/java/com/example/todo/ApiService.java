package com.example.todo;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // GET all todos
    @GET("api/todos")
    Call<ApiResponse<List<Todo>>> getAllTodos();

    // GET single todo by ID
    @GET("api/todos/{id}")
    Call<ApiResponse<Todo>> getTodoById(@Path("id") int id);

    // POST create new todo
    @POST("api/todos")
    Call<ApiResponse<Todo>> createTodo(@Body Todo todo);

    // PUT update existing todo
    @PUT("api/todos/{id}")
    Call<ApiResponse<Todo>> updateTodo(@Path("id") int id, @Body Todo todo);

    // DELETE todo
    @DELETE("api/todos/{id}")
    Call<ApiResponse<Void>> deleteTodo(@Path("id") int id);
}
