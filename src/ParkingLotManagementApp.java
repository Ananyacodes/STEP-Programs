import java.util.*;

class ParkingSpot {
    String licensePlate;
    long entryTime;
    String status;

    public ParkingSpot() {
        this.licensePlate = null;
        this.entryTime = 0;
        this.status = "EMPTY";
    }
}

class ParkingLot {
    private ParkingSpot[] spots;
    private int capacity;
    private int occupiedCount;
    private int totalProbes;
    private int totalParkOperations;
    private HashMap<Integer, Integer> hourlyOccupancy;

    public ParkingLot(int capacity) {
        this.capacity = capacity;
        this.spots = new ParkingSpot[capacity];
        this.occupiedCount = 0;
        this.totalProbes = 0;
        this.totalParkOperations = 0;
        this.hourlyOccupancy = new HashMap<>();

        for (int i = 0; i < capacity; i++) {
            spots[i] = new ParkingSpot();
        }
    }

    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % capacity;
    }

    public String parkVehicle(String licensePlate) {
        int preferredSpot = hash(licensePlate);
        int probes = 0;

        for (int i = 0; i < capacity; i++) {
            int index = (preferredSpot + i) % capacity;

            if (spots[index].status.equals("EMPTY") || spots[index].status.equals("DELETED")) {
                spots[index].licensePlate = licensePlate;
                spots[index].entryTime = System.currentTimeMillis();
                spots[index].status = "OCCUPIED";
                occupiedCount++;
                totalProbes += probes;
                totalParkOperations++;

                int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
                hourlyOccupancy.put(currentHour, hourlyOccupancy.getOrDefault(currentHour, 0) + 1);

                return "Assigned spot #" + index + " (" + probes + " probes)";
            }

            probes++;
        }

        return "Parking lot full";
    }

    public String exitVehicle(String licensePlate) {
        int preferredSpot = hash(licensePlate);

        for (int i = 0; i < capacity; i++) {
            int index = (preferredSpot + i) % capacity;

            if (spots[index].status.equals("EMPTY")) {
                return "Vehicle not found";
            }

            if (spots[index].status.equals("OCCUPIED") && licensePlate.equals(spots[index].licensePlate)) {
                long exitTime = System.currentTimeMillis();
                long durationMillis = exitTime - spots[index].entryTime;
                double durationHours = durationMillis / (1000.0 * 60 * 60);
                double fee = durationHours * 5.0;

                spots[index].licensePlate = null;
                spots[index].entryTime = 0;
                spots[index].status = "DELETED";
                occupiedCount--;

                return "Spot #" + index + " freed, Duration: "
                        + String.format("%.2f", durationHours) + "h, Fee: $"
                        + String.format("%.2f", fee);
            }
        }

        return "Vehicle not found";
    }

    public String findNearestAvailableSpot() {
        for (int i = 0; i < capacity; i++) {
            if (spots[i].status.equals("EMPTY") || spots[i].status.equals("DELETED")) {
                return "Nearest available spot: #" + i;
            }
        }
        return "No available spots";
    }

    public String getStatistics() {
        double occupancyRate = (occupiedCount * 100.0) / capacity;
        double averageProbes = totalParkOperations == 0 ? 0 : (totalProbes * 1.0) / totalParkOperations;

        int peakHour = -1;
        int maxOccupancy = 0;

        for (Map.Entry<Integer, Integer> entry : hourlyOccupancy.entrySet()) {
            if (entry.getValue() > maxOccupancy) {
                maxOccupancy = entry.getValue();
                peakHour = entry.getKey();
            }
        }

        String peakHourText = peakHour == -1 ? "N/A" : peakHour + "-" + (peakHour + 1) + " PM";

        return "Occupancy: " + String.format("%.1f", occupancyRate) + "%, Avg Probes: "
                + String.format("%.1f", averageProbes) + ", Peak Hour: " + peakHourText;
    }
}

public class ParkingLotManagementApp {

    public static void main(String[] args) {
        ParkingLot parkingLot = new ParkingLot(500);

        System.out.println("parkVehicle(\"ABC-1234\") → " + parkingLot.parkVehicle("ABC-1234"));
        System.out.println("parkVehicle(\"ABC-1235\") → " + parkingLot.parkVehicle("ABC-1235"));
        System.out.println("parkVehicle(\"XYZ-9999\") → " + parkingLot.parkVehicle("XYZ-9999"));

        System.out.println(parkingLot.findNearestAvailableSpot());

        System.out.println("exitVehicle(\"ABC-1234\") → " + parkingLot.exitVehicle("ABC-1234"));

        System.out.println("getStatistics() → " + parkingLot.getStatistics());
    }
}