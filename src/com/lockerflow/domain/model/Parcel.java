package com.lockerflow.domain.model;

public class Parcel {
    private final String trackingId;
    private final String recipientName;

    public Parcel(String trackingId, String recipientName) {
        this.trackingId = trackingId;
        this.recipientName = recipientName;
    }

    public String getTrackingId() {
        return trackingId;
    }

    public String getRecipientName() {
        return recipientName;
    }

    @Override
    public String toString() {
        return "Paquete [" + trackingId + "] para " + recipientName;
    }
}
