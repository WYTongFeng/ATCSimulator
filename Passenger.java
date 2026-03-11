package ccp_assignment;

public class Passenger implements Runnable {
    private int passengerId;
    private String planeName;
    private boolean isBoarding; // true for boarding, false for disembarking

    public Passenger(int passengerId, String planeName, boolean isBoarding) {
        this.passengerId = passengerId;
        this.planeName = planeName;
        this.isBoarding = isBoarding;
    }

    @Override
    public void run() {
        if (isBoarding) {
            System.out.println(Thread.currentThread().getName() + ": I'm boarding " + planeName);
        } else {
            System.out.println(Thread.currentThread().getName() + ": I'm disembarking from " + planeName);
        }
    }
}
