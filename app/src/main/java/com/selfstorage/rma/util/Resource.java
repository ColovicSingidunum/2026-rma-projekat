package com.selfstorage.rma.util;

/**
 * Omotač za stanje asinhrone operacije: status uz opcione podatke, poruku o
 * grešci i zastavicu da li podaci dolaze iz keša.
 *
 * @param <T> tip podataka koji se obavija
 */
public class Resource<T> {

    /** Moguća stanja jednog {@link Resource}. */
    public enum Status { LOADING, SUCCESS, ERROR }

    public final Status status;
    public final T data;
    public final String message;
    public final boolean fromCache;

    private Resource(Status status, T data, String message, boolean fromCache) {
        this.status = status;
        this.data = data;
        this.message = message;
        this.fromCache = fromCache;
    }

    public static <T> Resource<T> loading() {
        return new Resource<>(Status.LOADING, null, null, false);
    }

    public static <T> Resource<T> success(T data) {
        return new Resource<>(Status.SUCCESS, data, null, false);
    }

    public static <T> Resource<T> success(T data, boolean fromCache) {
        return new Resource<>(Status.SUCCESS, data, null, fromCache);
    }

    public static <T> Resource<T> error(String message) {
        return new Resource<>(Status.ERROR, null, message, false);
    }

    public static <T> Resource<T> error(String message, T data) {
        return new Resource<>(Status.ERROR, data, message, false);
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }
}
