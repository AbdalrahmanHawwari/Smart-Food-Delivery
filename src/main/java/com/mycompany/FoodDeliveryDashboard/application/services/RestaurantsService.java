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

public class RestaurantsService {

    private static final Logger LOGGER = Logger.getLogger(RestaurantsService.class.getName());
    private static final long REFRESH_SECONDS = 5L;

    private final RestaurantsRepository repository;
    private final Map<Integer, ManualOverride> manualOverrides = new ConcurrentHashMap<Integer, ManualOverride>();
    private ScheduledExecutorService scheduler;

    public RestaurantsService(RestaurantsRepository repository) {
        if (repository == null) throw new IllegalArgumentException("RestaurantsRepository cannot be null.");
        this.repository = repository;
    }

    /** Legacy signature retained but precise coordinates are now mandatory for new restaurants. */
    public int addRestaurant(String name, String location, String city,
            LocalTime openingTime, LocalTime closingTime) {
        throw new RestaurantsException("Exact restaurant coordinates are required. Enter latitude and longitude.");
    }

    public int addRestaurant(String name, String location, String city,
            Double latitude, Double longitude,
            LocalTime openingTime, LocalTime closingTime) {
        validateRestaurantFields(name, location, city, latitude, longitude, openingTime, closingTime);
        String mode = Restaurants.calculateMode(openingTime, closingTime, LocalTime.now());
        Restaurants restaurant = new Restaurants(0, name, location, city,
                latitude, longitude, openingTime, closingTime, "Active", mode);
        return repository.add(restaurant);
    }

    /** Legacy signature retained but precise coordinates are now mandatory for updates. */
    public void updateRestaurant(int id, String name, String location, String city,
            LocalTime openingTime, LocalTime closingTime) {
        throw new RestaurantsException("Exact restaurant coordinates are required. Enter latitude and longitude.");
    }

    public void updateRestaurant(int id, String name, String location, String city,
            Double latitude, Double longitude,
            LocalTime openingTime, LocalTime closingTime) {
        if (id <= 0) throw new RestaurantsException("Invalid restaurant ID.");
        validateRestaurantFields(name, location, city, latitude, longitude, openingTime, closingTime);
        Restaurants existing = findRequired(id);
        String status = existing.getRestaurantStatus();
        String mode = "Inactive".equalsIgnoreCase(status)
                ? "Closed"
                : Restaurants.calculateMode(openingTime, closingTime, LocalTime.now());
        repository.update(new Restaurants(id, name, location, city,
                latitude, longitude, openingTime, closingTime, status, mode));
        manualOverrides.remove(id);
    }

    public void deleteRestaurant(int id) {
        requireId(id);
        repository.delete(id);
        manualOverrides.remove(id);
    }

    public void deactivateRestaurant(int id) {
        requireId(id);
        repository.deactivate(id);
        manualOverrides.remove(id);
    }

    public void reactivateRestaurant(int id) {
        requireId(id);
        Restaurants existing = findRequired(id);
        String mode = Restaurants.calculateMode(
                existing.getOpeningTime(), existing.getClosingTime(), LocalTime.now());
        repository.updateStatus(id, "Active", mode);
        manualOverrides.remove(id);
    }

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

    public List<RestaurantsDTO> getAllRestaurants() {
        return toDTOs(repository.findAll());
    }

    public List<RestaurantsDTO> searchRestaurants(Integer id, String name, String status) {
        if (id != null && id <= 0) throw new RestaurantsException("Restaurant ID must be positive.");
        return toDTOs(repository.search(id, name, status));
    }

    public List<RestaurantsDTO> getAvailableRestaurants() {
        return toDTOs(repository.findActiveAndOpen());
    }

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

    public synchronized void stopAutomaticModeUpdates() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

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

    private List<RestaurantsDTO> toDTOs(List<Restaurants> restaurants) {
        List<RestaurantsDTO> result = new ArrayList<RestaurantsDTO>();
        if (restaurants != null) {
            for (Restaurants restaurant : restaurants) result.add(new RestaurantsDTO(restaurant));
        }
        return result;
    }

    private Restaurants findRequired(int id) {
        Optional<Restaurants> restaurant = repository.findById(id);
        if (!restaurant.isPresent()) throw new RestaurantsException("Restaurant with ID " + id + " was not found.");
        return restaurant.get();
    }

    private void requireId(int id) {
        if (id <= 0) throw new RestaurantsException("Invalid restaurant ID.");
    }

    private void validateRestaurantFields(String name, String location, String city,
            Double latitude, Double longitude,
            LocalTime openingTime, LocalTime closingTime) {
        if (name == null || name.trim().isEmpty()) throw new RestaurantsException("Restaurant name is required.");
        if (location == null || location.trim().isEmpty()) throw new RestaurantsException("Location is required.");
        if (city == null || city.trim().isEmpty()) throw new RestaurantsException("City is required.");
        if (latitude == null || longitude == null) throw new RestaurantsException("Exact latitude and longitude are required.");
        if (latitude.isNaN() || latitude.isInfinite() || latitude < -90.0 || latitude > 90.0) {
            throw new RestaurantsException("Latitude must be between -90 and 90.");
        }
        if (longitude.isNaN() || longitude.isInfinite() || longitude < -180.0 || longitude > 180.0) {
            throw new RestaurantsException("Longitude must be between -180 and 180.");
        }
        if (openingTime == null || closingTime == null) throw new RestaurantsException("Opening and closing times are required.");
    }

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

    private static final class ManualOverride {
        private final String mode;
        private final LocalDateTime nextTransition;

        private ManualOverride(String mode, LocalDateTime nextTransition) {
            this.mode = mode;
            this.nextTransition = nextTransition;
        }
    }
}
