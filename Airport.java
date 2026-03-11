package ccp_assignment;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class Airport {
    // There can only be 3 airplanes on the airport grounds[cite: 32].
    public final Semaphore groundCapacity = new Semaphore(3, true); 
    
    // There is only 1 runway for all planes[cite: 31].
    public final ReentrantLock runway = new ReentrantLock(true);
    
    // There are 3 gates in total. 
    public final Semaphore gates = new Semaphore(3, true);
    
    // As there is only 1 refuelling truck, this happens exclusively[cite: 47].
    public final ReentrantLock refuelTruck = new ReentrantLock(true);
}