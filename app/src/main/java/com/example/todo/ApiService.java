package com.example.todo;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    @GET("api/todos")
    Call<ApiResponse<List<Todo>>> getAllTodos();

    @GET("api/todos/{id}")
    Call<ApiResponse<Todo>> getTodoById(@Path("id") int id);

    @POST("api/todos")
    Call<ApiResponse<Todo>> createTodo(@Body Todo todo);

    @PUT("api/todos/{id}")
    Call<ApiResponse<Todo>> updateTodo(@Path("id") int id, @Body Todo todo);

    @DELETE("api/todos/{id}")
    Call<ApiResponse<Void>> deleteTodo(@Path("id") int id);
}