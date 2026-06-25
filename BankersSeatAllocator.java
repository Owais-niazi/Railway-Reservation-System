import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

public class BankersSeatAllocator {
    private final int totalSleeper;
    private final int totalAc;
    private final int totalFirstClass;

    private int availableSleeper;
    private int availableAc;
    private int availableFirstClass;

    // This allocator uses a simplified Banker's algorithm idea to keep bookings safe.
    // It checks if it can accept this request without causing a deadlock.
    public BankersSeatAllocator(int totalSleeper, int totalAc, int totalFirstClass) {
        this.totalSleeper = totalSleeper;
        this.totalAc = totalAc;
        this.totalFirstClass = totalFirstClass;
        this.availableSleeper = totalSleeper;
        this.availableAc = totalAc;
        this.availableFirstClass = totalFirstClass;
    }

    public synchronized boolean exceedsCapacity(BookingRequest request) {
        return request.sleeper > totalSleeper
                || request.ac > totalAc
                || request.firstClass > totalFirstClass;
    }

    // Check if this request can be granted without leaving the system in an unsafe state.
    // It looks ahead at pending requests and simulates resource allocation.
    public synchronized boolean allocateIfSafe(BookingRequest request, Collection<BookingRequest> pendingRequests) {
        if (request.getTotalSeats() == 0) {
            return true;
        }

        if (!hasEnoughResources(request)) {
            return false;
        }

        int workSleeper = availableSleeper - request.sleeper;
        int workAc = availableAc - request.ac;
        int workFirstClass = availableFirstClass - request.firstClass;

        List<BookingRequest> remaining = new ArrayList<>(pendingRequests);
        return isSafeState(workSleeper, workAc, workFirstClass, remaining);
    }

    private boolean hasEnoughResources(BookingRequest request) {
        return request.sleeper <= availableSleeper
                && request.ac <= availableAc
                && request.firstClass <= availableFirstClass;
    }

    private boolean isSafeState(int workSleeper, int workAc, int workFirstClass,
                                List<BookingRequest> pendingRequests) {
        boolean progress;
        while (!pendingRequests.isEmpty()) {
            progress = false;
            Iterator<BookingRequest> iterator = pendingRequests.iterator();
            while (iterator.hasNext()) {
                BookingRequest next = iterator.next();
                if (next.sleeper <= workSleeper
                        && next.ac <= workAc
                        && next.firstClass <= workFirstClass) {
                    workSleeper += next.sleeper;
                    workAc += next.ac;
                    workFirstClass += next.firstClass;
                    iterator.remove();
                    progress = true;
                }
            }
            if (!progress) {
                return false;
            }
        }
        return true;
    }

    public synchronized void allocate(BookingRequest request) {
        availableSleeper -= request.sleeper;
        availableAc -= request.ac;
        availableFirstClass -= request.firstClass;
    }

    public synchronized String getAvailableSummary() {
        return String.format("Available seats - Sleeper: %d, AC: %d, FirstClass: %d",
                availableSleeper, availableAc, availableFirstClass);
    }
}
