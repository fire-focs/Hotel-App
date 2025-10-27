package com.tasks.hotelapp.constants;

public enum ErrorMessages {
    HOTEL_EXISTS("Hotel with this name and address already exists"),
    HOTEL_NOT_FOUND("Hotel not found!"),
    INVALID_HISTOGRAM_PARAMETER("Invalid histogram parameter. Allowed values: brand, city, country, amenities");

    private final String message;

    ErrorMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}