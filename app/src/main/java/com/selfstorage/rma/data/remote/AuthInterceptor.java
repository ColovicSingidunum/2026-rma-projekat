package com.selfstorage.rma.data.remote;

import androidx.annotation.NonNull;

import com.selfstorage.rma.util.SessionEvents;
import com.selfstorage.rma.util.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * OkHttp interceptor koji dodaje JWT token na zahteve i odjavljuje korisnika na 401/403.
 */
public class AuthInterceptor implements Interceptor {

    private final SessionManager session;

    public AuthInterceptor(SessionManager session) {
        this.session = session;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();
        String path = original.url().encodedPath();
        boolean loginOrRegister = path.contains("/api/auth/login") || path.contains("/api/auth/register");
        String token = session.getToken();
        if (token == null || loginOrRegister) {
            return chain.proceed(original);
        }
        Request authed = original.newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();
        Response response = chain.proceed(authed);
        if (response.code() == 401 || response.code() == 403) {
            session.clear();
            SessionEvents.getInstance().notifyExpired();
        }
        return response;
    }
}
