import java.io.Serializable;

// This class holds one booking request sent from the client to the server.
// It is serializable so we can send it over the network using object streams.
public class BookingRequest implements Comparable<BookingRequest>, Serializable {
    private static final long serialVersionUID = 1L;

    public final int requestId;
    public final String customerName;
    public final boolean vip;
    public final int sleeper;
    public final int ac;
    public final int firstClass;
    public final long timestamp;

    public BookingRequest(int requestId, String customerName, boolean vip, int sleeper, int ac, int firstClass) {
        this.requestId = requestId;
        this.customerName = customerName;
        this.vip = vip;
        this.sleeper = sleeper;
        this.ac = ac;
        this.firstClass = firstClass;
        this.timestamp = System.currentTimeMillis();
    }

    public int getTotalSeats() {
        return sleeper + ac + firstClass;
    }

    // Priority ordering for booking requests.
    // VIP requests go first, then earlier requests, then lower request id.
    @Override
    public int compareTo(BookingRequest other) {
        if (this.vip && !other.vip) {
            return -1;
        }
        if (!this.vip && other.vip) {
            return 1;
        }
        int timeComparison = Long.compare(this.timestamp, other.timestamp);
        if (timeComparison != 0) {
            return timeComparison;
        }
        return Integer.compare(this.requestId, other.requestId);
    }

    @Override
    public String toString() {
        return String.format("BookingRequest[id=%d, customer=%s, vip=%s, sleeper=%d, ac=%d, first=%d]",
                requestId, customerName, vip, sleeper, ac, firstClass);
    }
}
