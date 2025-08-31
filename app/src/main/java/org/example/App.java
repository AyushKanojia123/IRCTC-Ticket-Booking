package org.example;

import org.example.entities.Train;
import org.example.entities.User;
import org.example.entities.services.UserBookingService;
import org.example.util.UserServiceUtil;

import java.io.IOException;
import java.util.*;

public class App {

    public static void main(String[] args) {
        System.out.println("Running Train Booking System");
        Scanner scanner = new Scanner(System.in);
        int option = 0;
        UserBookingService userBookingService = null;

        // Initialize UserBookingService safely
        try {
            userBookingService = new UserBookingService();
        } catch (IOException ex) {
            System.out.println("Error initializing booking service: " + ex.getMessage());
            ex.printStackTrace();
            System.out.println("Starting with an empty booking service...");
            userBookingService = new UserBookingService(true); // fallback empty data
        }

        Train trainSelectedForBooking = null;

        // Main menu loop
        while (option != 7) {
            System.out.println("\nChoose an option:");
            System.out.println("1. Sign up");
            System.out.println("2. Login");
            System.out.println("3. Fetch Bookings");
            System.out.println("4. Search Trains");
            System.out.println("5. Book a Seat");
            System.out.println("6. Cancel my Booking");
            System.out.println("7. Exit the App");

            // Handle invalid input safely
            try {
                option = Integer.parseInt(scanner.next());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
                continue;
            }

            switch (option) {
                case 1:
                    System.out.println("Enter the username to signup:");
                    String nameToSignUp = scanner.next();
                    System.out.println("Enter the password to signup:");
                    String passwordToSignUp = scanner.next();
                    User userToSignup = new User(
                            nameToSignUp,
                            passwordToSignUp,
                            UserServiceUtil.hashPassword(passwordToSignUp),
                            new ArrayList<>(),
                            UUID.randomUUID().toString()
                    );
                    userBookingService.signUp(userToSignup);
                    break;

                case 2:
                    System.out.println("Enter the username to login:");
                    String nameToLogin = scanner.next();
                    System.out.println("Enter the password to login:");
                    String passwordToLogin = scanner.next();
                    User userToLogin = new User(
                            nameToLogin,
                            passwordToLogin,
                            UserServiceUtil.hashPassword(passwordToLogin),
                            new ArrayList<>(),
                            UUID.randomUUID().toString()
                    );
                    try {
                        userBookingService = new UserBookingService(userToLogin);
                    } catch (IOException ex) {
                        System.out.println("Error logging in: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                    break;

                case 3:
                    System.out.println("Fetching your bookings...");
                    userBookingService.fetchBookings();
                    break;

                case 4:
                    System.out.println("Enter your source station:");
                    String source = scanner.next();
                    System.out.println("Enter your destination station:");
                    String dest = scanner.next();
                    List<Train> trains = userBookingService.getTrains(source, dest);

                    if (trains.isEmpty()) {
                        System.out.println("No trains found for this route.");
                        break;
                    }

                    int index = 1;
                    for (Train t : trains) {
                        System.out.println(index + ". Train ID: " + t.getTrainId());
                        for (Map.Entry<String, String> entry : t.getStationTimes().entrySet()) {
                            System.out.println("   Station: " + entry.getKey() + " | Time: " + entry.getValue());
                        }
                        index++;
                    }

                    System.out.println("Select a train by typing 1, 2, 3...");
                    int selectedIndex = scanner.nextInt() - 1;

                    if (selectedIndex < 0 || selectedIndex >= trains.size()) {
                        System.out.println("Invalid train selection!");
                    } else {
                        trainSelectedForBooking = trains.get(selectedIndex);
                        System.out.println("Train " + trainSelectedForBooking.getTrainId() + " selected.");
                    }
                    break;

                case 5:
                    if (trainSelectedForBooking == null) {
                        System.out.println("Please search and select a train first.");
                        break;
                    }

                    System.out.println("Available seats:");
                    List<List<Integer>> seats = userBookingService.fetchSeats(trainSelectedForBooking);
                    for (List<Integer> row : seats) {
                        for (Integer val : row) {
                            System.out.print(val + " ");
                        }
                        System.out.println();
                    }

                    System.out.println("Enter the row number:");
                    int row = scanner.nextInt();
                    System.out.println("Enter the column number:");
                    int col = scanner.nextInt();

                    System.out.println("Booking your seat...");
                    Boolean booked = userBookingService.bookTrainSeat(trainSelectedForBooking, row, col);

                    if (booked.equals(Boolean.TRUE)) {
                        System.out.println("Seat booked successfully! Enjoy your journey.");
                    } else {
                        System.out.println("Seat already booked. Try another one.");
                    }
                    break;

                case 6:
                    System.out.println("Enter booking ID to cancel:");
                    String bookingId = scanner.next();
                    boolean cancelled = userBookingService.cancelBooking(bookingId);
                    if (cancelled) {
                        System.out.println("Booking cancelled successfully.");
                    } else {
                        System.out.println("Invalid booking ID or cancellation failed.");
                    }
                    break;

                case 7:
                    System.out.println("Exiting Train Booking System...");
                    break;

                default:
                    System.out.println("Invalid option! Please choose between 1 and 7.");
                    break;
            }
        }

        scanner.close();
    }
}
