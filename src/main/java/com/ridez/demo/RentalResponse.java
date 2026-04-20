package com.ridez.demo;

/**
 * Data Transfer Object for rental reservation responses.
 * Returned by the reserve endpoint to provide rental details.
 */
public class RentalResponse {
    private final String rentalId;
    private final long carId;
    private final long customerId;
    private final String message;

    /**
     * Constructs a RentalResponse with rental details.
     *
     * @param rentalId   the unique rental ID
     * @param carId      the ID of the reserved car
     * @param customerId the ID of the customer
     * @param message    a descriptive message
     */
    public RentalResponse(String rentalId, long carId, long customerId, String message) {
        this.rentalId = rentalId;
        this.carId = carId;
        this.customerId = customerId;
        this.message = message;
    }

    public String getRentalId() {
        return rentalId;
    }

    public long getCarId() {
        return carId;
    }

    public long getCustomerId() {
        return customerId;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "RentalResponse{" +
                "rentalId='" + rentalId + '\'' +
                ", carId=" + carId +
                ", customerId=" + customerId +
                ", message='" + message + '\'' +
                '}';
    }
}
