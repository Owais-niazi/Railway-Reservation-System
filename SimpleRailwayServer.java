import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/*
 SimpleRailwayServer - a trimmed-down server that keeps the same features:
 - multiple booking worker threads
 - Banker's algorithm safety check via BankersSeatAllocator
 - VIP priority supported by comparing requests (uses BookingRequest)
 - simple client-server comms using object streams

 This file intentionally keeps logic short and easy to follow for study.
*/
public class SimpleRailwayServer {
    private static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        // reuse existing allocator sizes; you can change these numbers
        BankersSeatAllocator allocator = new BankersSeatAllocator(10, 6, 4);
        SimpleBookingManager manager = new SimpleBookingManager(allocator, 3);

        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Simple server started on port " + PORT);
            System.out.println(allocator.getAvailableSummary());

            while (true) {
                Socket sock = server.accept();
                // handle each client in its own short-lived thread
                Executors.newSingleThreadExecutor().submit(() -> handleClient(sock, manager));
            }
        }
    }

    private static void handleClient(Socket sock, SimpleBookingManager manager) {
        try (Socket s = sock;
             ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(s.getInputStream())) {

            BookingRequest req = (BookingRequest) in.readObject();
            System.out.println("Server got: " + req);
            Future<String> f = manager.submit(req);
            String resp = f.get(20, TimeUnit.SECONDS);
            out.writeObject(resp);
            out.flush();
            System.out.println("Sent: " + resp);
        } catch (Exception e) {
            System.err.println("Client handler error: " + e.getMessage());
        }
    }

    // Small inner manager that wraps a priority queue and worker threads.
    static class SimpleBookingManager {
        private final java.util.concurrent.PriorityBlockingQueue<ManagerTask> queue = new java.util.concurrent.PriorityBlockingQueue<>();
        private final ExecutorService workers;
        private final BankersSeatAllocator allocator;

        SimpleBookingManager(BankersSeatAllocator allocator, int threads) {
            this.allocator = allocator;
            this.workers = Executors.newFixedThreadPool(threads);
            for (int i = 0; i < threads; i++) workers.submit(this::loop);
        }

        public Future<String> submit(BookingRequest r) {
            java.util.concurrent.CompletableFuture<String> cf = new java.util.concurrent.CompletableFuture<>();
            queue.offer(new ManagerTask(r, cf));
            return cf;
        }

        private void loop() {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    ManagerTask t = queue.take();
                    List<BookingRequest> pending = new ArrayList<>();
                    for (ManagerTask mt : queue) pending.add(mt.request);

                    if (allocator.exceedsCapacity(t.request)) {
                        t.complete("Request denied: requested seats exceed total capacity. " + t.request);
                        continue;
                    }

                    if (allocator.allocateIfSafe(t.request, pending)) {
                        allocator.allocate(t.request);
                        t.complete("Booking confirmed for " + t.request.customerName + ". " + t.request + ". " + allocator.getAvailableSummary());
                    } else {
                        // if not safe, put it back to the queue (simple retry)
                        queue.offer(t);
                        Thread.sleep(100);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        static class ManagerTask implements Comparable<ManagerTask> {
            final BookingRequest request;
            final java.util.concurrent.CompletableFuture<String> fut;

            ManagerTask(BookingRequest r, java.util.concurrent.CompletableFuture<String> fut) {
                this.request = r;
                this.fut = fut;
            }

            void complete(String s) { fut.complete(s); }

            @Override
            public int compareTo(ManagerTask o) {
                return this.request.compareTo(o.request);
            }
        }
    }
}
