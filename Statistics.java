package ccp_assignment;

import java.util.Collections;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class Statistics {
    // Thread-safe counters
    public AtomicInteger planesServed = new AtomicInteger(0);
    public AtomicInteger passengersBoarded = new AtomicInteger(0);
    
    // Thread-safe list to store the waiting time of every plane
    public CopyOnWriteArrayList<Long> waitTimes = new CopyOnWriteArrayList<>();

    public void printFinalReport(Airport airport) {
        System.out.println("\n==================================================");
        System.out.println("      ATC MANAGER: FINAL SIMULATION REPORT");
        System.out.println("==================================================");
        
        // Sanity Check: If available permits == 3, it means all 3 gates are empty! [cite: 56]
        boolean allGatesEmpty = (airport.gates.availablePermits() == 3);
        System.out.println("Sanity Check - All gates empty? : " + allGatesEmpty);

        System.out.println("Total Planes Served             : " + planesServed.get()); // 
        System.out.println("Total Passengers Boarded        : " + passengersBoarded.get()); // 

        if (!waitTimes.isEmpty()) {
            long max = Collections.max(waitTimes); // 
            long min = Collections.min(waitTimes); // 
            double avg = waitTimes.stream().mapToLong(val -> val).average().orElse(0.0); // 
            
            System.out.println("Maximum Waiting Time            : " + max + " ms");
            System.out.println("Minimum Waiting Time            : " + min + " ms");
            System.out.println("Average Waiting Time            : " + String.format("%.2f", avg) + " ms");
        }
        System.out.println("==================================================");
    }
}
