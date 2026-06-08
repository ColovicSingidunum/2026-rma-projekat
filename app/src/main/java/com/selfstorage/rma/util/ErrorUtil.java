package com.selfstorage.rma.util;

import com.google.gson.Gson;
import com.selfstorage.rma.data.remote.dto.ApiError;

import retrofit2.Response;

/**
 * Čita poruku o grešci iz neuspelog Retrofit odgovora, koristeći rezervnu poruku
 * kada telo ne može da se parsira.
 */
public final class ErrorUtil {

    private static final Gson GSON = new Gson();

    private ErrorUtil() {
    }

    public static String messageFrom(Response<?> response, String fallback) {
        if (response.errorBody() == null) {
            return fallback;
        }
        try {
            ApiError error = GSON.fromJson(response.errorBody().charStream(), ApiError.class);
            if (error != null && error.message != null && !error.message.isEmpty()) {
                return error.message;
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }
}
