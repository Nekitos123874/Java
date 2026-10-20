import java.util.Objects;
// Часть А
abstract class Vehicle implements Comparable<Vehicle> {
    protected String plateNumber;
    protected double dailyRate;

    public Vehicle(String plateNumber, double dailyRate) {
        this.plateNumber = plateNumber;
        this.dailyRate = dailyRate;
    }
    public abstract double calculateRentalCost(int days);

    @Override
    public String toString() {
        return plateNumber + " — " + dailyRate + " ₽/сутки";
    }

    // Часть Г
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Vehicle)) return false;

        Vehicle other = (Vehicle) obj;
        return Objects.equals(plateNumber, other.plateNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(plateNumber);
    }

    // Часть Д
    @Override
    public int compareTo(Vehicle other) {
        return Double.compare(this.dailyRate, other.dailyRate);
    }
}