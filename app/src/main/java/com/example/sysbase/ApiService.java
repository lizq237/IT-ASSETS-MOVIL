package com.example.sysbase;

import java.util.List;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {

    // Ruta de inicio de sesión
    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest request);

    // Obtener la lista de activos asignados al empleado
    @GET("employee/assets")
    Call<List<Asset>> getEmployeeAssets(@Header("Authorization") String token);

    // Levantar un ticket/reporte en formato Multipart
    @Multipart
    @POST("employee/tickets")
    Call<TicketResponse> createTicket(
            @Header("Authorization") String token,
            @Part("asset_id") RequestBody assetId,
            @Part("title") RequestBody title,
            @Part("description") RequestBody description,
            @Part("priority") RequestBody priority,
            @Part MultipartBody.Part image
    );

    @POST("employee/fcm-token")
    Call<Void> registerDevice(@Header("Authorization") String token,
                              @Body java.util.Map<String, String> data);

    @POST("logout")
    Call<Void> logout(@Header("Authorization") String token);

    @GET("employee/tickets/{id}")
    Call<TicketItem> getTicket(@Header("Authorization") String token, @Path("id") String id);

    // Obtener los tickets del empleado autenticado
    @GET("employee/tickets")
    Call<List<TicketItem>> getEmployeeTickets(@Header("Authorization") String token);

    // Agregar comentario / respuesta a un ticket
    @POST("tickets/{id}/comments")
    Call<CommentResponse> addTicketComment(
            @Header("Authorization") String token,
            @Path("id") String ticketId,
            @Body CommentRequest body
    );
}
