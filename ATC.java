package ccp_assignment;

import java.util.concurrent.PriorityBlockingQueue;

public class ATC extends Thread {
    private PriorityBlockingQueue<Airplane> landingQueue;
    private Airport airport;

    public ATC(Airport airport) {
        this.setName("Thread-ATC");
        this.airport = airport;
        this.landingQueue = new PriorityBlockingQueue<>(); 
    }

    // Planes call this to join the holding pattern in the sky
    public void requestLanding(Airplane plane) {
        landingQueue.offer(plane);
        System.out.println(Thread.currentThread().getName() + ": Added to ATC landing queue.");
    }

    @Override
    public void run() {
        try {
            while (true) { // ATC works continuously
                // 1. Take the highest priority plane from the queue (waits if empty)
                Airplane nextPlane = landingQueue.take();
                
                // 2. Wait until there is space on the ground (Max 3)
                airport.groundCapacity.acquire();
                
                // 3. Signal the plane that it is cleared to land
                System.out.println(this.getName() + ": Cleared Plane " + nextPlane.getPlaneId() + " for landing.");
                nextPlane.grantPermission(); 
            }
        } catch (InterruptedException e) {
            System.out.println("ATC simulation ended.");
        }
    }
}
