package ccp_assignment;

public class ATCSimulator {
    public static void main(String[] args) {
        Airport apAirport = new Airport();
        ATC atc = new ATC(apAirport);
        Statistics stats = new Statistics();
        
        atc.start(); // Start the ATC thread
        System.out.println("MainThread: ATC Simulation Started.");
        
        // Array to keep track of our plane threads
        Thread[] planes = new Thread[6];

        for (int i = 0; i < 6; i++) { 
            boolean isEmergency = (i == 2); // Plane 3 is the emergency
            
            // Pass the stats object into the plane!
            planes[i] = new Airplane(i + 1, apAirport, atc, isEmergency, stats);
            planes[i].start();
            
            try {
                Thread.sleep(1000); // New plane arrives every 1 second
            } catch (InterruptedException e) {}
        }

        // Wait for all 6 planes to finish their entire lifecycle
        for (int i = 0; i < 6; i++) {
            try {
                planes[i].join(); 
            } catch (InterruptedException e) {}
        }

        // Once all planes are done, print the final report!
        stats.printFinalReport(apAirport);
        
        // Optional: Force stop the ATC thread since its while(true) loop runs forever
        atc.interrupt(); 
    }
}
