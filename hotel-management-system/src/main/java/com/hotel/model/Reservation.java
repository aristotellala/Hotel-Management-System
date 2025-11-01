package com.hotel.model;

import java.time.LocalDate;


public class Reservation {
    private int id;
    private int roomId;
    private int clientId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double totalPrice;

    public Reservation() {
    }

    public Reservation(int id, int roomId, int clientId, LocalDate checkIn, LocalDate checkOut, double totalPrice) {
        this.id = id;
        this.roomId = roomId;
        this.clientId = clientId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalPrice = totalPrice;
    }

    public int getId() {

        return id;
    }

    public void setId(int id) {

        this.id = id;
    }

    public int getRoomId() {

        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public LocalDate getCheckIn() {

        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {

        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut() {

        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut) {

        this.checkOut = checkOut;
    }

    public double getTotalPrice() {

        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {

        this.totalPrice = totalPrice;
    }

    @Override
    public String toString() {
        return String.format("Reservation{id=%d, roomId=%d, clientId=%d, checkIn=%s, checkOut=%s, totalPrice=%.2f}",
                id, roomId, clientId, checkIn, checkOut, totalPrice);
    }
}