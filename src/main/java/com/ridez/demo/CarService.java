package com.ridez.demo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class CarService {

    private static final Object LOCK_OBJECT = new Object();
    private static final RentalIdService idService = new RentalIdService();

    private static final HashMap<Long, Car> INVENTORY = new HashMap<>();

    //This implementation limits us to only allowing one rental per car per day, but it is simple and efficient for this demo. 
    //In a real application, we would likely want to allow multiple rentals per car per day and handle overlapping rentals more robustly.
    private static final TreeMap<LocalDate, List<CarRental>> CALENDAR = new TreeMap<>();

    public CarService() {
        // Initialize inventory with sample data
        // In a real application, this would be populated by and endpoint to add cars to the inventory.
        
        // SEDAN vehicles
        INVENTORY.put(1L, new Car(1L, CarType.SEDAN, "Toyota", "Camry", 2020));
        INVENTORY.put(4L, new Car(4L, CarType.SEDAN, "Honda", "Accord", 2021));
        INVENTORY.put(7L, new Car(7L, CarType.SEDAN, "BMW", "3 Series", 2022));
        INVENTORY.put(10L, new Car(10L, CarType.SEDAN, "Nissan", "Altima", 2020));
        
        // SUV vehicles
        INVENTORY.put(2L, new Car(2L, CarType.SUV, "Ford", "Explorer", 2021));
        INVENTORY.put(5L, new Car(5L, CarType.SUV, "Chevrolet", "Tahoe", 2020));
        INVENTORY.put(8L, new Car(8L, CarType.SUV, "Toyota", "4Runner", 2022));
        INVENTORY.put(11L, new Car(11L, CarType.SUV, "Jeep", "Cherokee", 2021));
        
        // VAN vehicles
        INVENTORY.put(3L, new Car(3L, CarType.VAN, "Honda", "Odyssey", 2019));
        INVENTORY.put(6L, new Car(6L, CarType.VAN, "Chrysler", "Pacifica", 2021));
        INVENTORY.put(9L, new Car(9L, CarType.VAN, "Toyota", "Sienna", 2020));
        INVENTORY.put(12L, new Car(12L, CarType.VAN, "Kia", "Carnival", 2022));
    }

    public ResponseEntity<RentalResponse> reserveCar(long id, long customerId, double dailyRate, LocalDate start, LocalDate end) {
        // Synchronized block to ensure thread safety when reserving a car
        synchronized (LOCK_OBJECT) {
            Car c = INVENTORY.get(id);
            if (c == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            if (isCarAvailable(id, start, end)) {
                // create a new CarRental object
                CarRental rental = new CarRental(c, customerId, dailyRate, start, end);

                // store the rental in the calendar
                for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                    CALENDAR.computeIfAbsent(date, k -> new ArrayList<>()).add(rental);
                }

                // Generate rental ID and create response
                String rentalId = idService.generateAndStoreRentalId(rental);
                RentalResponse response = new RentalResponse(rentalId, c.getId(), customerId, "Car reserved successfully");
                
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            }

            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    public List<Car> searchCars(List<String> types, LocalDate start, LocalDate end) {
        List<CarType> carTypes = new ArrayList<>();

        // Convert string types to CarType enums, ignoring invalid types
        for (String type : types) {
            try {
                carTypes.add(CarType.valueOf(type.toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                // Ignore invalid car types
            }
        }

        return listAvailableCarsByType(carTypes, start, end);
    }

    public Car searchAnyCarByType(String type, LocalDate start, LocalDate end) {
        CarType carType;
        try {
            carType = CarType.valueOf(type.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null; // Invalid car type
        }

        return getAnyCarByType(carType, start, end);
    }

    //_________________CAR QUERIES__________________________________

    private boolean isCarAvailable(Long id, LocalDate start, LocalDate end) {
        return !(getReservedCars(start, end).contains(INVENTORY.get(id)));
    }
    
    private Car getAnyCarByType(CarType type, LocalDate start, LocalDate end) {
        List<Car> availableCars = listAvailableCarsByType(List.of(type), start, end);
        if (availableCars.isEmpty()) {
            return null;
        }
        return availableCars.get(0);
    }

    private List<Car> listAvailableCarsByType(List<CarType> types, LocalDate start, LocalDate end) {
        return INVENTORY.values().stream()
                .filter(car -> types.contains(car.getType()) && !getReservedCars(start, end).contains(car))
                .toList();
    }

    private Set<Car> getReservedCars(LocalDate start, LocalDate end) {
        Set<Car> reservedCars = new HashSet<>(); //we use a set to avoid duplicates as we are looking at multiple days
        
        CALENDAR.keySet().stream()
                .filter(key -> key.isAfter(start) && !key.isAfter(end))
                .forEach(key -> reservedCars.addAll(
                    CALENDAR.get(key).stream()
                        .map(CarRental::getCar)
                        .toList()
                ));

        return reservedCars;
    }

}
