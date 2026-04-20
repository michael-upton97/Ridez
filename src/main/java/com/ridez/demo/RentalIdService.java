package com.ridez.demo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;


/***
 * Ideally this service would have a more secure and robust way of generating rental IDs, such as using UUIDs.
 */
public class RentalIdService {
    private final Map<String, CarRental> rentalMap = new HashMap<>();
    private final Random random = new Random();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    public String generateAndStoreRentalId(CarRental carRental) {
        String randomPart = String.format("%06d", random.nextInt(1000000));
        String datePart = LocalDate.now().format(DATE_FORMATTER);
        String rentalId = randomPart.concat(datePart);

        rentalMap.put(rentalId, carRental);
        carRental.setRentalId(rentalId);

        return rentalId;
    }

    public CarRental getRental(String rentalId) {
        return rentalMap.get(rentalId);
    }

    // At the moment this method is not used, but it could be useful for cleaning up old rentals if data retention size becomes an issue.
    public void removeRental(String rentalId) {
        rentalMap.remove(rentalId);
    }
}
