package com.ridez.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CarServiceTests {

	private CarService carService;

	private LocalDate start;
	private LocalDate end;

	@BeforeEach
	void setUp() {
		// Create fresh instance for each test (note: static fields in CarService may persist)
		carService = new CarService();
		
		// Set up test date range
		start = LocalDate.of(2026, 4, 20);
		end = LocalDate.of(2026, 4, 25);
	}

	// ==================== Reserve Car Tests ====================

	@Test
	void testReserveCarSuccessfully() {
		ResponseEntity<RentalResponse> response = carService.reserveCar(1L, 100L, 50.0, start, end);
		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertNotNull(response.getBody());
		assertNotNull(response.getBody().getRentalId());
		assertEquals(1L, response.getBody().getCarId());
		assertEquals(100L, response.getBody().getCustomerId());
		assertEquals("Car reserved successfully", response.getBody().getMessage());
	}

	@Test
	void testReserveCarNotFound() {
		ResponseEntity<RentalResponse> response = carService.reserveCar(999L, 100L, 50.0, start, end);
		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertNull(response.getBody());
	}

	@Test
	void testReserveCarAlreadyReserved() {
		// First reservation should succeed
		ResponseEntity<RentalResponse> response1 = carService.reserveCar(1L, 100L, 50.0, start, end);
		assertEquals(HttpStatus.CREATED, response1.getStatusCode());

		// Second reservation during overlapping period should fail
		ResponseEntity<RentalResponse> response2 = carService.reserveCar(1L, 101L, 50.0, 
			LocalDate.of(2026, 4, 21),
			LocalDate.of(2026, 4, 27));
		
		assertEquals(HttpStatus.NOT_FOUND, response2.getStatusCode());
		assertNull(response2.getBody());
	}

	@Test
	void testReserveCarAfterReservedPeriod() {
		// First reservation
		carService.reserveCar(1L, 100L, 50.0, start, end);

		// Try to reserve after first reservation period (non-overlapping should succeed)
		LocalDate afterStart = LocalDate.of(2026, 4, 26);
		LocalDate afterEnd = LocalDate.of(2026, 4, 28);
		
		ResponseEntity<RentalResponse> response = carService.reserveCar(1L, 102L, 50.0, afterStart, afterEnd);
		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertNotNull(response.getBody());
	}

	// ==================== Search Cars Tests ====================

	@Test
	void testSearchCarsByType() {
		List<Car> results = carService.searchCars(List.of("SEDAN"), start, end);
		assertNotNull(results);
		assertTrue(results.stream().allMatch(car -> car.getType() == CarType.SEDAN));
	}

	@Test
	void testSearchCarsByMultipleTypes() {
		List<Car> results = carService.searchCars(List.of("SEDAN", "SUV"), start, end);
		assertNotNull(results);
		assertTrue(results.stream().allMatch(car -> car.getType() == CarType.SEDAN || car.getType() == CarType.SUV));
	}

	@Test
	void testSearchCarsWithInvalidType() {
		List<Car> results = carService.searchCars(List.of("INVALID_TYPE"), start, end);
		assertNotNull(results);
		assertTrue(results.isEmpty());
	}

	@Test
	void testSearchCarsEmptyList() {
		List<Car> results = carService.searchCars(List.of(), start, end);
		assertNotNull(results);
		assertTrue(results.isEmpty());
	}

	@Test
	void testSearchCarsAvailableAfterReservation() {
		// Reserve car 1 (SEDAN)
		carService.reserveCar(1L, 100L, 50.0, start, end);

		// Search for SEDAN in same period - should not include car 1
		List<Car> results = carService.searchCars(List.of("SEDAN"), start, end);
		assertFalse(results.stream().anyMatch(car -> car.getId() == 1L));
	}

	@Test
	void testSearchCarsInDifferentDateRange() {
		// Reserve car 1 for one period
		carService.reserveCar(1L, 100L, 50.0, start, end);

		// Search in a different, non-overlapping period
		LocalDate otherStart = LocalDate.of(2026, 5, 1);
		LocalDate otherEnd = LocalDate.of(2026, 5, 5);
		
		List<Car> results = carService.searchCars(List.of("SEDAN"), otherStart, otherEnd);
		assertTrue(results.stream().anyMatch(car -> car.getId() == 1L));
	}

	// ==================== Search Any Car By Type Tests ====================

	@Test
	void testSearchAnyCarByType() {
		Car result = carService.searchAnyCarByType("SEDAN", start, end);
		assertNotNull(result);
		assertEquals(CarType.SEDAN, result.getType());
	}

	@Test
	void testSearchAnyCarByInvalidType() {
		Car result = carService.searchAnyCarByType("INVALID_TYPE", start, end);
		assertNull(result);
	}

	@Test
	void testSearchAnyCarByTypeNotAvailable() {
		// Reserve all available SEDANs (in this case, car 1 is the only SEDAN initialized)
		carService.reserveCar(1L, 100L, 50.0, start, end);

		// Try to search for SEDAN in same period
		Car result = carService.searchAnyCarByType("SEDAN", start, end);
		assertNull(result);
	}

	@Test
	void testSearchAnyCarByTypeAvailable() {
		// Reserve car 1 (SEDAN)
		carService.reserveCar(1L, 100L, 50.0, start, end);

		// Search in different time period - should find a SEDAN (would return car 1 since it's available then)
		LocalDate otherStart = LocalDate.of(2026, 5, 1);
		LocalDate otherEnd = LocalDate.of(2026, 5, 5);
		
		Car result = carService.searchAnyCarByType("SEDAN", otherStart, otherEnd);
		assertNotNull(result);
		assertEquals(CarType.SEDAN, result.getType());
	}

	// ==================== Edge Case Tests ====================

	@Test
	void testReserveSameCarMultipleDifferentPeriods() {
		// First reservation
		ResponseEntity<RentalResponse> response1 = carService.reserveCar(1L, 100L, 50.0, start, end);
		assertEquals(HttpStatus.CREATED, response1.getStatusCode());

		// Second reservation in distant future
		LocalDate futureStart = LocalDate.of(2026, 6, 1);
		LocalDate futureEnd = LocalDate.of(2026, 6, 5);
		
		ResponseEntity<RentalResponse> response2 = carService.reserveCar(1L, 101L, 50.0, futureStart, futureEnd);
		assertEquals(HttpStatus.CREATED, response2.getStatusCode());
		assertNotNull(response2.getBody());
	}

	@Test
	void testSearchAllAvailableCars() {
		List<Car> results = carService.searchCars(List.of("SEDAN", "SUV", "VAN"), start, end);
		assertNotNull(results);
		assertEquals(3, results.size()); // Should have all 3 sample cars
	}

	@Test
	void testSearchCarsWithMixedValidInvalid() {
		List<Car> results = carService.searchCars(List.of("SEDAN", "INVALID", "SUV"), start, end);
		assertNotNull(results);
		assertTrue(results.stream().allMatch(car -> car.getType() == CarType.SEDAN || car.getType() == CarType.SUV));
	}

	@Test
	void testSearchCarsByTypeReturnsCorrectType() {
		List<Car> sedanResults = carService.searchCars(List.of("SEDAN"), start, end);
		List<Car> suvResults = carService.searchCars(List.of("SUV"), start, end);
		List<Car> vanResults = carService.searchCars(List.of("VAN"), start, end);

		assertTrue(sedanResults.stream().allMatch(car -> car.getType() == CarType.SEDAN));
		assertTrue(suvResults.stream().allMatch(car -> car.getType() == CarType.SUV));
		assertTrue(vanResults.stream().allMatch(car -> car.getType() == CarType.VAN));
	}
}
