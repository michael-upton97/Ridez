package com.ridez.demo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    @Autowired
    private CarService carService;

    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE;

    /**
     * Reserve a car - requires car ID, customer ID, daily rate, start date and number of days
     * Example: /api/cars/reserve/1?customerId=100&dailyRate=50.0&start=2026-04-20&days=5
     */
    @PostMapping("/reserve/{id}")
    public ResponseEntity<RentalResponse> reserveCar(
            @PathVariable Long id,
            @RequestParam Long customerId,
            @RequestParam Double dailyRate,
            @RequestParam String start,
            @RequestParam Integer days) {
        
        LocalDate startDate = LocalDate.parse(start, dateFormatter);
        LocalDate endDate = startDate.plusDays(days);
        
        return carService.reserveCar(id, customerId, dailyRate, startDate, endDate);
    }

    /**
     * Search for available cars by type and date range
     * Example: /api/cars/search?types=SEDAN,SUV&start=2026-04-20&days=5
     * If types is omitted, returns all available cars
     */
    @GetMapping("/search")
    public List<Car> searchCars(
            @RequestParam(value = "types", required = false) String types,
            @RequestParam String start,
            @RequestParam Integer days) {
        
        List<String> typesList;
        if (types == null || types.isEmpty()) {
            // Return all types if not specified
            typesList = List.of("SEDAN", "SUV", "VAN");
        } else {
            typesList = List.of(types.split(","));
        }
        
        LocalDate startDate = LocalDate.parse(start, dateFormatter);
        LocalDate endDate = startDate.plusDays(days);
        
        return carService.searchCars(typesList, startDate, endDate);
    }

    /**
     * Search for any available car of a specific type
     * Example: /api/cars/searchFirst/SEDAN?start=2026-04-20&days=5
     */
    @GetMapping("/searchFirst/{type}")
    public ResponseEntity<Car> searchCarByType(
            @PathVariable String type,
            @RequestParam String start,
            @RequestParam Integer days) {
        
        LocalDate startDate = LocalDate.parse(start, dateFormatter);
        LocalDate endDate = startDate.plusDays(days);
        
        Car car = carService.searchAnyCarByType(type, startDate, endDate);
        if (car == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(car);
    }

    /**
     * Automatically reserve the first available car of a specific type
     * Example: /api/cars/reserve-by-type/SEDAN?customerId=100&dailyRate=50.0&start=2026-04-20&days=5
     */
    @PostMapping("/reserve-by-type/{type}")
    public ResponseEntity<RentalResponse> reserveCarByType(
            @PathVariable String type,
            @RequestParam Long customerId,
            @RequestParam Double dailyRate,
            @RequestParam String start,
            @RequestParam Integer days) {
        
        LocalDate startDate = LocalDate.parse(start, dateFormatter);
        LocalDate endDate = startDate.plusDays(days);
        
        // Find an available car of the specified type
        Car car = carService.searchAnyCarByType(type, startDate, endDate);
        if (car == null) {
            return ResponseEntity.notFound().build();
        }
        
        // Reserve the found car
        return carService.reserveCar(car.getId(), customerId, dailyRate, startDate, endDate);
    }
}
