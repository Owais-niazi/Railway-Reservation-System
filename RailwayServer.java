import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class RailwayServer {
    private static final int PORT = 9090;

    public static void main(String[] args) {
        BankersSeatAllocator allocator = new BankersSeatAllocator(10, 6, 4);
        BookingManager bookingManager = new BookingManager(allocator, 3);
        ExecutorService clientPool = Executors.newCachedThreadPool();

        // Start the server socket and accept client connections forever.
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Railway Reservation Server started on port " + PORT);
            System.out.println("Available resources: " + allocator.getAvailableSummary());

            while (true) {
                Socket clientSocket = serverSocket.accept();
                clientPool.submit(() -> handleClient(clientSocket, bookingManager));
            }
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            clientPool.shutdownNow();
            bookingManager.shutdown();
        }
    }

    private static void handleClient(Socket clientSocket, BookingManager bookingManager) {
        // Each client connection is handled in its own thread.
        try (Socket socket = clientSocket;
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            BookingRequest request = (BookingRequest) in.readObject();
            System.out.println("Received request: " + request);
            Future<String> result = bookingManager.submitRequest(request);
            String response = result.get(30, TimeUnit.SECONDS);
            out.writeObject(response);
            out.flush();
            System.out.println("Response sent: " + response);
        } catch (Exception e) {
            System.err.println("Client handler error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
