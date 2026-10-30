package island;

import java.util.ArrayList;
import java.util.List;

public final class Cell {

    private final List<Animal> animals = new ArrayList<>();

    private final Plant plants =
            new Plant(Config.INITIAL_PLANTS_PER_CELL);

    // Получение копии списка животных
    public synchronized List<Animal> animalsSnapshot() {
        return new ArrayList<>(animals);
    }

    // Добавление животного в клетку
    public synchronized boolean add(Animal animal) {

        long count = animals.stream().filter(a -> a.isAlive() && a.getSpecies() == animal.getSpecies()).count();

        if (count >= animal.getSpecies().maxPerCell) {
            return false;
        }

        animals.add(animal);

        return true;
    }

    // Удаление животного из клетки
    public synchronized void remove(Animal animal) {
        animals.remove(animal);
    }
    //Возвращение растений
    public Plant plants() {
        return plants;
    }

    // Подсчёт животных конкретного вида
    public synchronized int count(Species species) {

        return (int) animals.stream().filter(a -> a.isAlive() && a.getSpecies() == species).count();
    }

    // Количество живых животных
    public synchronized int livingCount() {

        return (int) animals.stream().filter(Animal::isAlive).count();
    }
}