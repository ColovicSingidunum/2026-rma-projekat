package com.selfstorage.rma.data.remote;

import com.selfstorage.rma.data.remote.dto.AuthResponse;
import com.selfstorage.rma.data.remote.dto.ChangePasswordRequest;
import com.selfstorage.rma.data.remote.dto.ExtendRequest;
import com.selfstorage.rma.data.remote.dto.LoginRequest;
import com.selfstorage.rma.data.remote.dto.ProfileResponse;
import com.selfstorage.rma.data.remote.dto.RegisterRequest;
import com.selfstorage.rma.data.remote.dto.RentalRequest;
import com.selfstorage.rma.data.remote.dto.RentalResponse;
import com.selfstorage.rma.data.remote.dto.ReservationRequest;
import com.selfstorage.rma.data.remote.dto.ReservationResponse;
import com.selfstorage.rma.data.remote.dto.UnitResponse;
import com.selfstorage.rma.data.remote.dto.UnitTypeResponse;
import com.selfstorage.rma.data.remote.dto.UpdateProfileRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Retrofit servis koji deklariše REST krajnje tačke na bekendu.
 */
public interface ApiService {

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest body);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest body);

    @PUT("api/auth/changepassword")
    Call<Void> changePassword(@Body ChangePasswordRequest body);

    @GET("api/auth/me")
    Call<ProfileResponse> getProfile();

    @PUT("api/auth/me")
    Call<ProfileResponse> updateProfile(@Body UpdateProfileRequest body);

    @GET("api/unit-types")
    Call<List<UnitTypeResponse>> getUnitTypes();

    @GET("api/unit-types/{id}")
    Call<UnitTypeResponse> getUnitType(@Path("id") long id);

    @GET("api/units")
    Call<List<UnitResponse>> getUnits(@Query("typeId") Long typeId, @Query("status") String status);

    @GET("api/units/{id}")
    Call<UnitResponse> getUnit(@Path("id") long id);

    @POST("api/reservations")
    Call<ReservationResponse> createReservation(@Body ReservationRequest body);

    @GET("api/reservations/mine")
    Call<List<ReservationResponse>> getMyReservations();

    @POST("api/reservations/{id}/cancel")
    Call<Void> cancelReservation(@Path("id") long id);

    @POST("api/rentals")
    Call<RentalResponse> createRental(@Body RentalRequest body);

    @GET("api/rentals/mine")
    Call<List<RentalResponse>> getMyRentals();

    @PUT("api/rentals/{id}/extend")
    Call<RentalResponse> extendRental(@Path("id") long id, @Body ExtendRequest body);

    @POST("api/rentals/{id}/terminate")
    Call<RentalResponse> terminateRental(@Path("id") long id);
}
