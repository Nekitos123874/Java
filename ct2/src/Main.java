import java.util.*;

public static void main(String[] args) {

    // Часть Б
    List<Vehicle> fleet = new ArrayList<>();

    fleet.add(new Car("А123БВ77", 2500, 5));
    fleet.add(new Motorcycle("М456ОР77", 1200, 600));
    fleet.add(new Truck("Т789КХ77", 5000, 10));
    fleet.add(new Car("В111АА77", 3000, 7));
    fleet.add(new Motorcycle("К222ММ77", 1500, 1000));

    System.out.println("Автопарк");

    // Часть Ж
    for (Vehicle vehicle : fleet) {
        System.out.println(vehicle);
    }

    System.out.println("\nАренда на 10 дней");

    for (Vehicle vehicle : fleet) {
        System.out.println(vehicle.plateNumber + ": " + vehicle.calculateRentalCost(10) + " ₽");

        if (vehicle instanceof Insurable) {
            Insurable insured = (Insurable) vehicle;
            System.out.println("Страховка: " + insured.getInsuranceFee() + " ₽");
        }
    }

    // Часть В
    System.out.println("\nПроверка номеров");

    Set<String> uniquePlates = new HashSet<>();

    for (Vehicle vehicle : fleet) {
        uniquePlates.add(vehicle.plateNumber);
    }

    if (uniquePlates.size() == fleet.size()) {
        System.out.println("Дубликатов номеров нет");
    } else {
        System.out.println("Обнаружены дубликаты номеров");
    }

    // Поиск автомобиля по номеру
    Map<String, Vehicle> byPlate = new HashMap<>();

    for (Vehicle vehicle : fleet) {
        byPlate.put(vehicle.plateNumber, vehicle);
    }

    System.out.println("\nПоиск по номеру");
    Vehicle found = byPlate.get("А123БВ77");

    if (found != null) {
        System.out.println("Найден: " + found);
    } else {
        System.out.println("Автомобиль не найден");
    }

    // Часть Г
    System.out.println("\nПроверка Hashset");
    Set<Vehicle> vehicleSet = new HashSet<>();

    vehicleSet.add(new Car("А555АА77", 2000, 5));
    vehicleSet.add(new Car("А555АА77", 4000, 7));

    System.out.println("Размер HashSet: " + vehicleSet.size());

    System.out.println("\nОчередь на обслуживание");
    Queue<Vehicle> serviceQueue = new LinkedList<>();

    serviceQueue.offer(fleet.get(0));
    serviceQueue.offer(fleet.get(2));
    serviceQueue.offer(fleet.get(1));

    while (!serviceQueue.isEmpty()) {
        Vehicle vehicle = serviceQueue.poll();
        System.out.println("Обслуживается: " + vehicle);
    }

    // Часть Д
    System.out.println("\nСортировка по цене");
    Collections.sort(fleet);

    for (Vehicle vehicle : fleet) {
        System.out.println(vehicle);
    }


    System.out.println("\nСортировка по номеру");
    Collections.sort(fleet, new ByPlateComparator());

    for (Vehicle vehicle : fleet) {
        System.out.println(vehicle);
    }

    // Часть E
    System.out.println("\nСамый дешевый");
    Vehicle cheapest = findCheapest(fleet, Comparator.comparingDouble(v -> v.dailyRate));
    System.out.println(cheapest);
}

// Часть Е
public static <T> T findCheapest(List<T> list, Comparator<T> comparator) {

    if (list.isEmpty()) {
        return null;
    }

    T cheapest = list.get(0);

    for (T item : list) {
        if (comparator.compare(item, cheapest) < 0) {
            cheapest = item;
        }
    }

    return cheapest;
}

