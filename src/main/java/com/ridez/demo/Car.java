package com.ridez.demo;

public class Car {
    private final long id;
    private final CarType type;
    private final String make;
    private final String model;
    private final int year;

    public Car(long id, CarType type, String make, String model, int year) {
        this.id = id;
        this.type = type;
        this.make = make;
        this.model = model;
        this.year = year;
    }

    public long getId() {
        return id;
    }

    public CarType getType() {
        return type;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }
}
