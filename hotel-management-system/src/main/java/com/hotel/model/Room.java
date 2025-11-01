package com.hotel.model;


public class Room {
    private int id;
    private String number;
    private String type;
    private int capacity;
    private double price;
    private boolean available;

    public Room() {
    }

    public Room(int id, String number, String type, int capacity, double price, boolean available) {
        this.id = id;
        this.number = number;
        this.type = type;
        this.capacity = capacity;
        this.price = price;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return String.format("Room{id=%d, number='%s', type='%s', capacity=%d, price=%.2f, available=%b}",
                id, number, type, capacity, price, available);
    }
}