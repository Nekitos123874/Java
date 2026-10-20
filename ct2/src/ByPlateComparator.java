import java.util.Comparator;

// Часть Д
class ByPlateComparator implements Comparator<Vehicle> {
    @Override
    public int compare(Vehicle v1, Vehicle v2) {
        return v1.plateNumber.compareTo(v2.plateNumber);
    }
}