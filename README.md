# Railway Reservation System
This repository contains a small Java-based railway reservation demo. It keeps the original learning features but adds a simpler server/client pair for easy testing and study.

Core features kept:

- Multiple booking worker threads
- Banker's-algorithm style safety check for seat allocation
- VIP priority scheduling for bookings
- Client-server communication over sockets

Files of interest:

- `RailwayServer.java` / `RailwayClient.java` — original, more detailed implementation
- `SimpleRailwayServer.java` / `SimpleRailwayClient.java` — new, trimmed-down versions for quick testing
- `BookingRequest.java` — serializable booking object used by both clients and servers
- `BankersSeatAllocator.java` — allocator that performs a safety check before allocation
- `BookingManager.java` — original manager implementation (kept for reference)
- `eh.java` — unrelated calculator example (can be ignored)

Requirements

- Java JDK 17 or newer

Compile

Run this in the project folder:

```bash
javac *.java
```

Quick run (simple server/client)

1) Start the simple server in one terminal:

```bash
java SimpleRailwayServer
```

2) Start the simple client in a second terminal:

```bash
java SimpleRailwayClient
```

Follow the prompts. If the server is local, press Enter to accept defaults for host and port.

Notes

- The `Simple` pair is intended for learning and manual testing. It uses the same `BookingRequest` and the `BankersSeatAllocator` as the main server so behaviour will be consistent.
- You can still run the original `RailwayServer`/`RailwayClient` if you prefer the more feature-complete flow.

If you want, I can also remove the older implementations and keep only the simplified versions — tell me which option you prefer.
