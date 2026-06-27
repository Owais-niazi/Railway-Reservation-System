import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Random;
import java.util.Scanner;

/*
 Simple client: minimal prompts, sends a BookingRequest object, and prints server reply.
*/
public class SimpleRailwayClient {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Host [localhost]: ");
            String host = sc.nextLine().trim(); if (host.isEmpty()) host = "localhost";
            System.out.print("Port [9090]: ");
            String p = sc.nextLine().trim(); int port = p.isEmpty() ? 9090 : Integer.parseInt(p);

            System.out.print("Name: "); String name = sc.nextLine().trim(); if (name.isEmpty()) name = "Guest";
            System.out.print("VIP (y/n): "); boolean vip = sc.nextLine().trim().equalsIgnoreCase("y");
            int sleeper = promptInt(sc, "Sleeper");
            int ac = promptInt(sc, "AC");
            int firstClass = promptInt(sc, "FirstClass");

            BookingRequest r = new BookingRequest(new Random().nextInt(1_000_000), name, vip, sleeper, ac, firstClass);

            try (Socket socket = new Socket(host, port);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {
                out.writeObject(r); out.flush();
                String resp = (String) in.readObject();
                System.out.println("Server response: " + resp);
            }
        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }

    private static int promptInt(Scanner sc, String label) {
        while (true) {
            System.out.print(label + ": ");
            String s = sc.nextLine().trim();
            try { int v = Integer.parseInt(s); if (v >= 0) return v; } catch (Exception ignored) {}
            System.out.println("Enter a non-negative integer.");
        }
    }
}
