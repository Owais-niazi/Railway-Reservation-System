import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;

public class BookingManager {
    private static final int MAX_ATTEMPTS = 5;

    private final BankersSeatAllocator allocator;
    private final PriorityBlockingQueue<BookingTask> bookingQueue;
    private final ExecutorService workers;

    // The manager keeps a queue of booking tasks and worker threads to process them.
    // VIP requests can jump ahead because BookingRequest implements priority ordering.
    public BookingManager(BankersSeatAllocator allocator, int workerCount) {
        this.allocator = allocator;
        this.bookingQueue = new PriorityBlockingQueue<>();
        this.workers = Executors.newFixedThreadPool(workerCount);
        for (int i = 0; i < workerCount; i++) {
            workers.submit(this::processBookings);
        }
    }

    // Submit a new booking request and return a future that will hold the server answer.
    public Future<String> submitRequest(BookingRequest request) {
        CompletableFuture<String> response = new CompletableFuture<>();
        BookingTask task = new BookingTask(request, response);
        bookingQueue.offer(task);
        return response;
    }

    public void shutdown() {
        workers.shutdownNow();
    }

    // This worker loop takes requests from the queue and tries to allocate seats.
    // It uses the banker allocator to check safety before confirming.
    private void processBookings() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                BookingTask task = bookingQueue.take();
                if (allocator.exceedsCapacity(task.request)) {
                    task.complete(String.format("Request denied: requested seats exceed total capacity. %s", task.request));
                    continue;
                }

                List<BookingRequest> pending = getPendingRequests();
                if (allocator.allocateIfSafe(task.request, pending)) {
                    allocator.allocate(task.request);
                    String response = String.format(
                            "Booking confirmed for %s. %s. %s",
                            task.request.customerName,
                            task.request,
                            allocator.getAvailableSummary());
                    task.complete(response);
                } else {
                    task.incrementAttempts();
                    if (task.getAttempts() >= MAX_ATTEMPTS) {
                        task.complete(String.format(
                                "Booking failed: unable to allocate seats safely after %d attempts. %s",
                                MAX_ATTEMPTS, task.request));
                    } else {
                        // Requeue the request and retry later if it is not safe yet.
                        bookingQueue.offer(task);
                        TimeUnit.MILLISECONDS.sleep(150);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private List<BookingRequest> getPendingRequests() {
        List<BookingRequest> pending = new ArrayList<>();
        for (BookingTask task : bookingQueue) {
            pending.add(task.request);
        }
        return Collections.unmodifiableList(pending);
    }

    private static class BookingTask implements Comparable<BookingTask> {
        private final BookingRequest request;
        private final CompletableFuture<String> future;
        private int attempts;

        BookingTask(BookingRequest request, CompletableFuture<String> future) {
            this.request = request;
            this.future = future;
            this.attempts = 0;
        }

        void complete(String message) {
            future.complete(message);
        }

        void incrementAttempts() {
            attempts++;
        }

        int getAttempts() {
            return attempts;
        }

        @Override
        public int compareTo(BookingTask other) {
            return this.request.compareTo(other.request);
        }
    }
}
