package com.ridez.demo;

import java.time.LocalDate;

public class CarRental {
    private String rentalId;
    private final Car car;
    private final long customerId;
    private final double dailyRate;
    private final LocalDate startDate;
    private final LocalDate endDate;

    /**
     * Constructs a new CarRental instance.
     *
     * @param car       the car being rented
     * @param customerId the ID of the customer renting the car
     * @param dailyRate the daily rental rate
     * @param startDate the start date of the rental
     * @param endDate   the end date of the rental
     */
    public CarRental(Car car, long customerId, double dailyRate, LocalDate startDate, LocalDate endDate) {
        this.rentalId = null;
        this.car = car;
        this.customerId = customerId;
        this.dailyRate = dailyRate;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getRentalId() {
        return rentalId;
    }

    public void setRentalId(String rentalId) {
        this.rentalId = rentalId;
    }

    public Car getCar() {
        return car;
    }

    public long getCustomerId() {
        return customerId;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public double calculateTotalCost() {
        long days = endDate.toEpochDay() - startDate.toEpochDay();
        return days * dailyRate;
    }
}