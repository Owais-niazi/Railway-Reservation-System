# Railway Reservation System

## Introduction

This project is a Railway Reservation System developed in Java. It demonstrates concepts such as client-server communication, multithreading, priority scheduling, and safe resource allocation. Users can send booking requests through a client application, while the server processes and manages reservations.

## Features

* Client-server communication using sockets
* Multi-threaded request handling
* VIP booking priority support
* Safe seat allocation
* Simple console-based interface

## Files Included

### RailwayServer.java

Handles incoming booking requests from clients.

### RailwayClient.java

Allows users to connect to the server and submit booking requests.

### BookingRequest.java

Stores customer and booking information.

### BookingManager.java

Manages booking requests and processes them using threads.

### BankersSeatAllocator.java

Checks seat availability and ensures safe allocation.

### eh.java

Simple calculator program (not part of the railway reservation system).

## Requirements

* Java JDK 17 or later
* Any Java IDE (VS Code, IntelliJ IDEA, Eclipse, etc.)

## Compilation

Open a terminal in the project folder and run:

```bash
javac *.java
```

## Running the Project

### Step 1: Start the Server

```bash
java RailwayServer
```

### Step 2: Start the Client

Open another terminal and run:

```bash
java RailwayClient
```

Enter the required booking details when prompted.

## Sample Input

```text
Customer Name: Alice
VIP Booking: Yes
Sleeper Seats: 1
AC Seats: 0
First Class Seats: 0
```

## Sample Output

```text
Booking Confirmed
```

Other possible outputs:

```text
Request Denied: Seats not available
```

```text
Booking Failed: Unsafe seat allocation
```

## Concepts Used

* Java Sockets
* Multithreading
* Priority Queue
* Object Serialization
* Banker's Algorithm
* Exception Handling

## Conclusion

This project provides a basic implementation of a railway reservation system while demonstrating important Java, Networking, and Operating System concepts in a simple and practical way.
