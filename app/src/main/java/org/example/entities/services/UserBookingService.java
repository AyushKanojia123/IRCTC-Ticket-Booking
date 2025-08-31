package org.example.entities.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import org.example.entities.Train;
import org.example.entities.User;
import org.example.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserBookingService {

    private ObjectMapper objectMapper = new ObjectMapper();
    private List<User> userList = new ArrayList<>();
    private User user;

    private final String USER_FILE_PATH = "app/src/main/java/ticket/booking/localDb/users.json";

    // Constructor when user is provided
    public UserBookingService(User user) throws IOException {
        this.user = user;
        loadUserListFromFile();
    }

    // Default constructor
    public UserBookingService() throws IOException {
        loadUserListFromFile();
    }

    public UserBookingService(boolean User) {
    }

    /**
     * Loads the user list from the JSON file safely.
     */
    private void loadUserListFromFile() throws IOException {
        File usersFile = new File(USER_FILE_PATH);

        // If file doesn't exist, create an empty one
        if (!usersFile.exists()) {
            usersFile.getParentFile().mkdirs();
            usersFile.createNewFile();
            objectMapper.writeValue(usersFile, new ArrayList<User>());
            this.userList = new ArrayList<>();
            return;
        }

        // If file is empty, initialize with an empty list
        if (usersFile.length() == 0) {
            this.userList = new ArrayList<>();
            return;
        }

        // Read existing data
        try {
            this.userList = objectMapper.readValue(usersFile, new TypeReference<List<User>>() {});
        } catch (IOException e) {
            this.userList = new ArrayList<>(); // fallback to empty list
        }
    }

    /**
     * Saves the user list to the JSON file.
     */
    private void saveUserListToFile() throws IOException {
        File usersFile = new File(USER_FILE_PATH);
        objectMapper.writeValue(usersFile, userList);
    }

    /**
     * Login validation.
     */
    public Boolean loginUser() {
        Optional<User> foundUser = userList.stream()
                .filter(user1 -> user1.getName().equals(user.getName())
                        && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword()))
                .findFirst();
        return foundUser.isPresent();
    }

    /**
     * Registers a new user.
     */
    public Boolean signUp(User user1) {
        try {
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }

    /**
     * Fetch bookings for the logged-in user.
     */
    public void fetchBookings() {
        Optional<User> userFetched = userList.stream()
                .filter(user1 -> user1.getName().equals(user.getName())
                        && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword()))
                .findFirst();

        if (userFetched.isPresent()) {
            userFetched.get().printTickets();
        } else {
            System.out.println("No bookings found.");
        }
    }

    /**
     * Cancels a booking for the logged-in user.
     */
    public Boolean cancelBooking(String ticketId) {
        if (ticketId == null || ticketId.isEmpty()) {
            System.out.println("Ticket ID cannot be null or empty.");
            return Boolean.FALSE;
        }

        boolean removed = user.getTicketsBooked()
                .removeIf(ticket -> ticket.getTicketId().equals(ticketId));

        if (removed) {
            try {
                saveUserListToFile();
            } catch (IOException e) {
                System.out.println("Error while saving updated data!");
            }
            System.out.println("Ticket with ID " + ticketId + " has been canceled.");
            return Boolean.TRUE;
        } else {
            System.out.println("No ticket found with ID " + ticketId);
            return Boolean.FALSE;
        }
    }

    /**
     * Fetches trains based on source and destination.
     */
    public List<Train> getTrains(String source, String destination) {
        try {
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source, destination);
        } catch (IOException ex) {
            return new ArrayList<>();
        }
    }

    /**
     * Fetch seats from a train.
     */
    public List<List<Integer>> fetchSeats(Train train) {
        return train.getSeats();
    }

    /**
     * Books a train seat.
     */
    public Boolean bookTrainSeat(Train train, int row, int seat) {
        try {
            TrainService trainService = new TrainService();
            List<List<Integer>> seats = train.getSeats();

            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
                if (seats.get(row).get(seat) == 0) {
                    seats.get(row).set(seat, 1);
                    train.setSeats(seats);
                    trainService.addTrain(train);
                    return true;
                } else {
                    return false; // Seat is already booked
                }
            } else {
                return false; // Invalid row or seat index
            }
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }
}
