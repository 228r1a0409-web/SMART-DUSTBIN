import java.util.Scanner;

/**
 * Simple Smart Dustbin simulation (console).
 * - Capacity is in arbitrary units (e.g. "percent units" or liters).
 * - Simulates a proximity sensor: if an object is within a threshold distance,
 *   the lid opens automatically and you can add trash.
 * - Alerts when the bin is near full or full.
 *
 * This code is intentionally simple and free of compilation errors.
 */
public class SmartDustbin {

    private final int CAPACITY;         // total capacity units
    private int currentLevel;           // current filled units
    private boolean lidOpen;
    private final int PROXIMITY_THRESHOLD; // distance (cm) below which lid opens
    private final int ALERT_THRESHOLD_PERCENT; // percent at which to alert (e.g. 90)

    public SmartDustbin(int capacity, int proximityThreshold, int alertThresholdPercent) {
        this.CAPACITY = capacity;
        this.currentLevel = 0;
        this.lidOpen = false;
        this.PROXIMITY_THRESHOLD = proximityThreshold;
        this.ALERT_THRESHOLD_PERCENT = alertThresholdPercent;
    }

    /** Simulate proximity sensor reading (distance in cm). If object is close enough, open lid. */
    public void detectObject(double distanceCm) {
        if (distanceCm < 0) {
            System.out.println("Invalid distance. Must be non-negative.");
            return;
        }

        if (distanceCm <= PROXIMITY_THRESHOLD) {
            openLid();
            System.out.printf("Object detected at %.1f cm — lid opened.\n", distanceCm);
        } else {
            System.out.printf("Object detected at %.1f cm — too far; lid remains %s.\n",
                    distanceCm, lidOpen ? "open" : "closed");
        }
    }

    /** Open the lid */
    public void openLid() {
        lidOpen = true;
    }

    /** Close the lid */
    public void closeLid() {
        lidOpen = false;
    }

    /**
     * Add trash to the bin. amount must be positive and represents same units as CAPACITY.
     * If lid is closed, this operation will refuse (simulate real device).
     */
    public void addTrash(int amount) {
        if (amount <= 0) {
            System.out.println("Add amount must be positive.");
            return;
        }
        if (!lidOpen) {
            System.out.println("Lid is closed. Move object closer or open lid first.");
            return;
        }

        int spaceLeft = CAPACITY - currentLevel;
        if (spaceLeft <= 0) {
            System.out.println("Bin is already full! Please empty it before adding more.");
            return;
        }

        if (amount >= spaceLeft) {
            currentLevel = CAPACITY;
            System.out.printf("Added %d units — bin is now FULL (overflow prevented).\n", spaceLeft);
        } else {
            currentLevel += amount;
            System.out.printf("Added %d units. Current level: %d/%d.\n", amount, currentLevel, CAPACITY);
        }

        // After adding, close lid automatically (simulated)
        closeLid();
        System.out.println("Lid closed automatically.");

        // Check fullness and alert if needed
        checkAndAlert();
    }

    /** Empties the bin */
    public void emptyBin() {
        currentLevel = 0;
        System.out.println("Bin emptied.");
        // optionally leave lid closed
        closeLid();
    }

    /** Check how full the bin is and print alerts if threshold crossed */
    private void checkAndAlert() {
        double percent = (currentLevel * 100.0) / CAPACITY;
        if (currentLevel >= CAPACITY) {
            System.out.println("ALERT: Bin is FULL. Please empty immediately.");
        } else if (percent >= ALERT_THRESHOLD_PERCENT) {
            System.out.printf("WARNING: Bin is %.0f%% full (>= %d%%). Please empty soon.\n", percent, ALERT_THRESHOLD_PERCENT);
        } else {
            System.out.printf("Bin level: %.0f%% (%d/%d).\n", percent, currentLevel, CAPACITY);
        }
    }

    /** Displays the current status of the bin */
    public void showStatus() {
        double percent = (currentLevel * 100.0) / CAPACITY;
        System.out.println("---- Smart Dustbin Status ----");
        System.out.printf("Capacity     : %d units\n", CAPACITY);
        System.out.printf("Current level: %d units (%.0f%%)\n", currentLevel, percent);
        System.out.printf("Lid is       : %s\n", lidOpen ? "OPEN" : "CLOSED");
        System.out.printf("Proximity threshold: %d cm\n", PROXIMITY_THRESHOLD);
        System.out.println("-------------------------------");
    }

    /** Simple console menu to interact with the bin */
    public static void main(String[] args) {
        // Create a dustbin with capacity 100 units, proximity threshold 15 cm, alert at 90%
        SmartDustbin bin = new SmartDustbin(100, 15, 90);
        Scanner sc = new Scanner(System.in);

        System.out.println("Welcome to the Smart Dustbin simulator!");
        boolean running = true;

        while (running) {
            System.out.println("\nChoose an option:");
            System.out.println("1. Simulate object approach (proximity sensor)");
            System.out.println("2. Add trash (must have lid open)");
            System.out.println("3. Show status");
            System.out.println("4. Empty bin");
            System.out.println("5. Open lid manually");
            System.out.println("6. Close lid manually");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("Please enter a valid option number.");
                continue;
            }

            int choice;
            try {
                choice = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter distance of object in cm (e.g., 10): ");
                    try {
                        double dist = Double.parseDouble(sc.nextLine().trim());
                        bin.detectObject(dist);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid distance.");
                    }
                    break;
                case 2:
                    System.out.print("Enter amount of trash to add (integer units): ");
                    try {
                        int amt = Integer.parseInt(sc.nextLine().trim());
                        bin.addTrash(amt);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid amount.");
                    }
                    break;
                case 3:
                    bin.showStatus();
                    break;
                case 4:
                    bin.emptyBin();
                    break;
                case 5:
                    bin.openLid();
                    System.out.println("Lid opened manually.");
                    break;
                case 6:
                    bin.closeLid();
                    System.out.println("Lid closed manually.");
                    break;
                case 0:
                    running = false;
                    System.out.println("Exiting simulator. Goodbye!");
                    break;
                default:
                    System.out.println("Unknown option. Try again.");
            }
        }

        sc.close();
    }
}
