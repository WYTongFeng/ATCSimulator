package ccp_assignment;

import java.util.concurrent.CountDownLatch;

// Implement Comparable to define priority
public class Airplane extends Thread implements Comparable<Airplane> {
    private int planeId;
    private Airport airport;
    private ATC atc;
    private boolean isEmergency;
    private Statistics stats;
    
    // A thread-safe signal. It starts at 1, and the plane waits until it hits 0.
    private CountDownLatch permissionToLand = new CountDownLatch(1);

    public Airplane(int planeId, Airport airport, ATC atc, boolean isEmergency, Statistics stats) {
        this.planeId = planeId;
        this.airport = airport;
        this.atc = atc;
        this.isEmergency = isEmergency;
        this.setName("Thread-Plane-" + planeId);
        this.stats = stats;
    }

    public int getPlaneId() {
        return this.planeId;
    }
    
    // The ATC calls this to let the plane know it can land
    public void grantPermission() {
        permissionToLand.countDown(); 
    }

    // This is how the Priority Queue sorts the planes!
    @Override
    public int compareTo(Airplane other) {
        // If this is an emergency and the other isn't, this plane jumps ahead
        if (this.isEmergency && !other.isEmergency) return -1;
        // If the other is an emergency and this isn't, this plane moves back
        if (!this.isEmergency && other.isEmergency) return 1;
        // Otherwise, treat them equally
        return 0; 
    }

    @Override
    public void run() {
        try {
            if (isEmergency) {
                System.out.println(this.getName() + ": EMERGENCY FUEL SHORTAGE! Requesting immediate landing.");
            } else {
                System.out.println(this.getName() + ": Requesting permission to land.");
            }
            
            long enqueueTime = System.currentTimeMillis();
            
            // 1. Ask the ATC for permission to land
            atc.requestLanding(this);
            
            // 2. Wait in the sky until ATC signals the CountDownLatch
            permissionToLand.await();
            
            // Calculate wait time and update stats
            long waitTime = System.currentTimeMillis() - enqueueTime;
            stats.waitTimes.add(waitTime);
            stats.planesServed.incrementAndGet();
            
            // We will just assume it's a full flight for simplicity.
            stats.passengersBoarded.addAndGet(50);
            
            // 3. Land using the runway (same code as Phase 2)
            airport.runway.lock();
            try {
                System.out.println(this.getName() + ": Landing on the runway.");
                Thread.sleep(500); 
            } finally {
                airport.runway.unlock(); 
            }

            airport.gates.acquire();
            System.out.println(this.getName() + ": Docked at a gate.");
            
            // 4. Concurrent Tasks: Passengers and Cleaning/Supplies
            Thread passengerTask = new Thread(() -> {
                System.out.println(Thread.currentThread().getName() + " for Plane " + planeId + ": Passengers disembarking and new passengers embarking.");
                try { Thread.sleep(600); } catch (InterruptedException e) {} // Simulating time taken
            });
            passengerTask.setName("Thread-PassengerTask-" + planeId);

            Thread cleaningTask = new Thread(() -> {
                System.out.println(Thread.currentThread().getName() + " for Plane " + planeId + ": Cleaning aircraft and refilling supplies.");
                try { Thread.sleep(400); } catch (InterruptedException e) {}
            });
            cleaningTask.setName("Thread-CleaningTask-" + planeId);

            // Start the concurrent tasks
            passengerTask.start();
            cleaningTask.start();

            // 5. Exclusive Task: Refuelling (Happens while passengers/cleaning are ongoing)
            airport.refuelTruck.lock();
            try {
                System.out.println(Thread.currentThread().getName() + ": Refuelling truck connected. Refuelling...");
                Thread.sleep(500); // Simulate refuelling time
            } finally {
                airport.refuelTruck.unlock();
                System.out.println(Thread.currentThread().getName() + ": Refuelling truck disconnected.");
            }

            // VERY IMPORTANT: The plane cannot leave the gate until passengers and cleaning are done!
            passengerTask.join();
            cleaningTask.join();

            airport.gates.release();
            
            // 6. Leave the gate and use runway to take off [cite: 34]
            System.out.println(Thread.currentThread().getName() + ": Undocked. Coasting to runway for take-off.");
            
            airport.runway.lock();
            try {
                System.out.println(Thread.currentThread().getName() + ": Taking off.");
                Thread.sleep(500);
            } finally {
                airport.runway.unlock();
            }

            // 7. Free up space at the airport for the next plane [cite: 32]
            airport.groundCapacity.release();
            System.out.println(Thread.currentThread().getName() + ": Has left the airport airspace.");

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}