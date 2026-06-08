package com.selfstorage.rma.data.remote;

import android.content.Context;

import com.selfstorage.rma.util.SessionManager;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Pravi konfigurisanu Retrofit instancu i kešira je, i izlaže {@link ApiService}.
 */
public final class RetrofitClient {

    private static final String BASE_URL = "http://192.168.0.12:8080/";

    private static ApiService apiService;

    private RetrofitClient() {
    }

    public static synchronized ApiService getApi(Context context) {
        if (apiService == null) {
            SessionManager session = SessionManager.getInstance(context);
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(new AuthInterceptor(session))
                    .addInterceptor(logging)
                    .build();
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            apiService = retrofit.create(ApiService.class);
        }
        return apiService;
    }
}
