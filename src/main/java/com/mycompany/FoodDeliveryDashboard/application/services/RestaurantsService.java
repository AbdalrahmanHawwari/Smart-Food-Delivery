package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.RestaurantsException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.RestaurantsRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service class managing business logic and operations for Restaurants in the Food Delivery Dashboard application.
 * Handles CRUD operations, manual mode overrides, search filtering, and background scheduled tasks
 * for automatically updating restaurant operational modes (Open/Closed) based on schedules.
 * 
 * @author Abdalrahman Hawwari
 */
public class RestaurantsService {

    /** Logger instance for tracking service events, background mode updates, and errors. */
    private static final Logger LOGGER = Logger.getLogger(RestaurantsService.class.getName());
    
    /** Interval in seconds for the background scheduled task to refresh restaurant modes. */
    private static final long REFRESH_SECONDS = 5L;

    /** Repository instance for restaurant data persistence. */
    private final RestaurantsRepository repository;
    
    /** Thread-safe map tracking manual mode overrides and their next scheduled transition times per restaurant. */
    private final Map<Integer, ManualOverride> manualOverrides = new ConcurrentHashMap<Integer, ManualOverride>();
    
    /** Scheduled executor service running background mode update checks. */
    private ScheduledExecutorService scheduler;

    /**
     * Constructs a new RestaurantsService.
     * Validates that the provided repository is not null.
     *
     * @param repository The RestaurantsRepository instance.
     * @throws IllegalArgumentException if repository is null.
     */
    public RestaurantsService(RestaurantsRepository repository) {
        if (repository == null) throw new IllegalArgumentException("RestaurantsRepository cannot be null.");
        this.repository = repository;
    }

    /**
     * Adds a new restaurant after validating its fields, calculating its initial operational mode,
     * and setting its initial status to Active.
     *
     * @param name        Restaurant name.
     * @param location    Restaurant location.
     * @param city        City name.
     * @param openingTime Opening time.
     * @param closingTime Closing time.
     * @return The generated unique ID of the newly added restaurant.
     * @throws RestaurantsException if field validation fails.
     */
    public int addRestaurant(String name, String location, String city,
            LocalTime openingTime, LocalTime closingTime) {
        validateRestaurantFields(name, location, city, openingTime, closingTime);
        LocalTime now = LocalTime.now();
        Restaurants restaurant = new Restaurants(
                name, location, city, openingTime, closingTime);
        // An added restaurant starts active, and its mode follows its schedule.
        Restaurants normalized = new Restaurants(
                0, restaurant.getRestaurantsName(), restaurant.getLocation(), restaurant.getCity(),
                openingTime, closingTime, "Active",
                Restaurants.calculateMode(openingTime, closingTime, now));
        return repository.add(normalized);
    }

    /**
     * Updates an existing restaurant record, recalculating its mode based on its schedule
     * (or setting it to Closed if inactive) and clearing any active manual override.
     *
     * @param id          Restaurant ID.
     * @param name        Restaurant name.
     * @param location    Restaurant location.
     * @param city        City name.
     * @param openingTime Opening time.
     * @param closingTime Closing time.
     * @throws RestaurantsException if ID is invalid, restaurant not found, or validation fails.
     */
    public void updateRestaurant(int id, String name, String location, String city,
            LocalTime openingTime, LocalTime closingTime) {
        if (id <= 0) throw new RestaurantsException("Invalid restaurant ID.");
        validateRestaurantFields(name, location, city, openingTime, closingTime);
        Restaurants existing = findRequired(id);
        String status = existing.getRestaurantStatus();
        String mode = "Inactive".equalsIgnoreCase(status)
                ? "Closed"
                : Restaurants.calculateMode(openingTime, closingTime, LocalTime.now());
        repository.update(new Restaurants(id, name, location, city,
                openingTime, closingTime, status, mode));
        manualOverrides.remove(id);
    }

    /**
     * Deletes a restaurant by its ID and clears any associated manual override.
     *
     * @param id Restaurant ID.
     */
    public void deleteRestaurant(int id) {
        requireId(id);
        repository.delete(id);
        manualOverrides.remove(id);
    }

    /**
     * Deactivates a restaurant, setting its status to Inactive and mode to Closed,
     * and clears any associated manual override.
     *
     * @param id Restaurant ID.
     */
    public void deactivateRestaurant(int id) {
        requireId(id);
        repository.deactivate(id);
        manualOverrides.remove(id);
    }

    /**
     * Reactivates a restaurant, recalculating its mode based on its current schedule
     * and clearing any manual override.
     *
     * @param id Restaurant ID.
     */
    public void reactivateRestaurant(int id) {
        requireId(id);
        Restaurants existing = findRequired(id);
        String mode = Restaurants.calculateMode(
                existing.getOpeningTime(), existing.getClosingTime(), LocalTime.now());
        repository.updateStatus(id, "Active", mode);
        manualOverrides.remove(id);
    }

    /**
     * Sets a manual override for a restaurant's operational mode (Open/Closed).
     * Validates that inactive restaurants cannot be opened, and calculates the next scheduled transition
     * time until which the manual override remains active.
     *
     * @param id   Restaurant ID.
     * @param mode Desired mode ("Open" or "Closed").
     * @throws RestaurantsException if ID is invalid, restaurant not found, or inactive restaurant tried to open.
     */
    public void setRestaurantMode(int id, String mode) {
        requireId(id);
        String normalizedMode;
        try {
            normalizedMode = Restaurants.normalizeMode(mode);
        } catch (IllegalArgumentException ex) {
            throw new RestaurantsException(ex.getMessage(), ex);
        }

        Restaurants restaurant = findRequired(id);
        if ("Inactive".equalsIgnoreCase(restaurant.getRestaurantStatus())
                && "Open".equals(normalizedMode)) {
            throw new RestaurantsException("An inactive restaurant cannot be opened. Reactivate it first.");
        }

        repository.updateMode(id, "Inactive".equalsIgnoreCase(restaurant.getRestaurantStatus())
                ? "Closed" : normalizedMode);

        if ("Inactive".equalsIgnoreCase(restaurant.getRestaurantStatus())) {
            manualOverrides.remove(id);
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextTransition = nextScheduledTransition(
                restaurant.getOpeningTime(), restaurant.getClosingTime(), now);
        manualOverrides.put(id, new ManualOverride(normalizedMode, nextTransition));
    }

    /**
     * Retrieves all restaurants in the system mapped to Data Transfer Objects (DTOs).
     *
     * @return List of RestaurantsDTO objects.
     */
    public List<RestaurantsDTO> getAllRestaurants() {
        return toDTOs(repository.findAll());
    }

    /**
     * Searches for restaurants based on optional filters (ID, Name, and Status) mapped to DTOs.
     *
     * @param id     Optional restaurant ID.
     * @param name   Optional restaurant name keyword.
     * @param status Optional restaurant status.
     * @return List of matching RestaurantsDTO objects.
     */
    public List<RestaurantsDTO> searchRestaurants(Integer id, String name, String status) {
        if (id != null && id <= 0) throw new RestaurantsException("Restaurant ID must be positive.");
        return toDTOs(repository.search(id, name, status));
    }

    /**
     * Retrieves all active and open restaurants available for customers mapped to DTOs.
     *
     * @return List of available RestaurantsDTO objects.
     */
    public List<RestaurantsDTO> getAvailableRestaurants() {
        return toDTOs(repository.findActiveAndOpen());
    }

    /**
     * Starts the background scheduled executor service to periodically refresh restaurant modes.
     */
    public synchronized void startAutomaticModeUpdates() {
        if (scheduler != null && !scheduler.isShutdown()) return;
        scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "restaurant-mode-scheduler");
            thread.setDaemon(true);
            return thread;
        });
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                refreshAutomaticModes();
            } catch (RuntimeException ex) {
                LOGGER.log(Level.SEVERE, "Automatic restaurant mode update failed.", ex);
            }
        }, 0, REFRESH_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * Stops the background scheduled executor service.
     */
    public synchronized void stopAutomaticModeUpdates() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

    /**
     * Evaluates all restaurants against their schedules and active manual overrides,
     * updating their operational modes in the database when transitions occur.
     */
    public void refreshAutomaticModes() {
        LocalDateTime now = LocalDateTime.now();
        List<Restaurants> restaurants = repository.findAll();
        for (Restaurants restaurant : restaurants) {
            int id = restaurant.getRestaurantsId();
            if ("Inactive".equalsIgnoreCase(restaurant.getRestaurantStatus())) {
                manualOverrides.remove(id);
                if (!"Closed".equalsIgnoreCase(restaurant.getRestaurantMode())) {
                    repository.updateMode(id, "Closed");
                }
                continue;
            }

            ManualOverride override = manualOverrides.get(id);
            if (override != null && now.isBefore(override.nextTransition)) {
                if (!override.mode.equalsIgnoreCase(restaurant.getRestaurantMode())) {
                    repository.updateMode(id, override.mode);
                }
                continue;
            }
            if (override != null) manualOverrides.remove(id);

            String scheduledMode = Restaurants.calculateMode(
                    restaurant.getOpeningTime(), restaurant.getClosingTime(), now.toLocalTime());
            if (!scheduledMode.equalsIgnoreCase(restaurant.getRestaurantMode())) {
                repository.updateMode(id, scheduledMode);
            }
        }
    }

    /**
     * Converts a list of Restaurants domain entities to a list of RestaurantsDTOs.
     *
     * @param restaurants List of restaurants.
     * @return List of RestaurantsDTOs.
     */
    private List<RestaurantsDTO> toDTOs(List<Restaurants> restaurants) {
        List<RestaurantsDTO> result = new ArrayList<RestaurantsDTO>();
        if (restaurants != null) {
            for (Restaurants restaurant : restaurants) result.add(new RestaurantsDTO(restaurant));
        }
        return result;
    }

    /**
     * Finds a required restaurant entity by ID or throws an exception if not found.
     *
     * @param id Restaurant ID.
     * @return The Restaurants entity.
     * @throws RestaurantsException if the restaurant is not found.
     */
    private Restaurants findRequired(int id) {
        Optional<Restaurants> restaurant = repository.findById(id);
        if (!restaurant.isPresent()) throw new RestaurantsException("Restaurant with ID " + id + " was not found.");
        return restaurant.get();
    }

    /**
     * Validates that a restaurant ID is positive.
     *
     * @param id Restaurant ID.
     * @throws RestaurantsException if ID <= 0.
     */
    private void requireId(int id) {
        if (id <= 0) throw new RestaurantsException("Invalid restaurant ID.");
    }

    /**
     * Validates required restaurant fields.
     *
     * @param name        Restaurant name.
     * @param location    Location.
     * @param city        City.
     * @param openingTime Opening time.
     * @param closingTime Closing time.
     * @throws RestaurantsException if any required field is missing or null.
     */
    private void validateRestaurantFields(String name, String location, String city,
            LocalTime openingTime, LocalTime closingTime) {
        if (name == null || name.trim().isEmpty()) throw new RestaurantsException("Restaurant name is required.");
        if (location == null || location.trim().isEmpty()) throw new RestaurantsException("Location is required.");
        if (city == null || city.trim().isEmpty()) throw new RestaurantsException("City is required.");
        if (openingTime == null || closingTime == null) throw new RestaurantsException("Opening and closing times are required.");
    }

    /**
     * Calculates the next scheduled transition timestamp (opening or closing time) given current time and schedule.
     *
     * @param opening Opening time.
     * @param closing Closing time.
     * @param now     Current LocalDateTime.
     * @return LocalDateTime representing the next transition moment.
     */
    private LocalDateTime nextScheduledTransition(
            LocalTime opening, LocalTime closing, LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        LocalTime current = now.toLocalTime();
        if (opening.equals(closing)) return today.plusDays(1).atStartOfDay();

        if (opening.isBefore(closing)) {
            if (current.isBefore(opening)) return today.atTime(opening);
            if (current.isBefore(closing)) return today.atTime(closing);
            return today.plusDays(1).atTime(opening);
        }

        // Overnight schedule.
        if (!current.isBefore(opening)) return today.plusDays(1).atTime(closing);
        if (current.isBefore(closing)) return today.atTime(closing);
        return today.atTime(opening);
    }

    /**
     * Private static helper class storing manual override mode and expiration transition time.
     */
    private static final class ManualOverride {
        private final String mode;
        private final LocalDateTime nextTransition;

        private ManualOverride(String mode, LocalDateTime nextTransition) {
            this.mode = mode;
            this.nextTransition = nextTransition;
        }
    }
}