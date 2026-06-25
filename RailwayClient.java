import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Random;
import java.util.Scanner;

public class RailwayClient {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 9090;

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {            // Client asks for host and port, but default values are already correct if server is local.            System.out.print("Server host [lo+calhost]: ");
            String host = scanner.nextLine().trim();
            if (host.isEmpty()) {
                host = DEFAULT_HOST;
            }

            System.out.print("Server port [9090]: ");
            String portText = scanner.nextLine().trim();
            int port = portText.isEmpty() ? DEFAULT_PORT : Integer.parseInt(portText);

            System.out.print("Customer name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                name = "Guest";
            }

            System.out.print("VIP booking? (y/n): ");
            boolean vip = scanner.nextLine().trim().equalsIgnoreCase("y");

            // Ask user for requested seat counts.
            int sleeper = promptInt(scanner, "Sleeper seats");
            int ac = promptInt(scanner, "AC seats");
            int firstClass = promptInt(scanner, "First class seats");

            BookingRequest request = new BookingRequest(new Random().nextInt(1_000_000), name, vip, sleeper, ac, firstClass);
            sendBookingRequest(host, port, request);
        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static int promptInt(Scanner scanner, String label) {
        while (true) {
            System.out.print(label + ": ");
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= 0) {
                    return value;
                }
            } catch (NumberFormatException ignore) {
            }
            System.out.println("Please enter a non-negative integer.");
        }
    }

    private static void sendBookingRequest(String host, int port, BookingRequest request) {
        // Connect to the server, send the booking object, and wait for a response string.
        try (Socket socket = new Socket(host, port);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            out.writeObject(request);
            out.flush();
            String serverResponse = (String) in.readObject();
            System.out.println("Server response: " + serverResponse);
        } catch (Exception e) {
            System.err.println("Unable to connect to server: " + e.getMessage());
        }
    }
}
