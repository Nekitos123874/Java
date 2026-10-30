package island;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class Island {

    private final int width;
    private final int height;

    private final Cell[][] cells;

    private final ExecutorService animalPool;

    private final AtomicInteger tick = new AtomicInteger();

    private volatile boolean running = true;

    // Таблица вероятностей питания
    private final Map<Species, Map<Species, Integer>> eating =
            new EnumMap<>(Species.class);

    // Количество детёнышей
    private final Map<Species, Integer> offspring =
            new EnumMap<>(Species.class);

    public Island(int width, int height, int workerThreads) {

        this.width = width;
        this.height = height;

        cells = new Cell[height][width];

        // Создаём клетки острова
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells[y][x] = new Cell();
            }
        }

        // Пул потоков для обработки животных
        animalPool = Executors.newFixedThreadPool(workerThreads);

        // Заполняем таблицу питания
        initEatingTable();

        // Начальное количество детёнышей
        for (Species species : Species.values()) {
            offspring.put(species, Config.DEFAULT_OFFSPRING);
        }
    }

    // Добавление вероятности питания
    private void put(
            Species eater,
            Species food,
            int chance
    ) {
        eating.computeIfAbsent(
                eater,
                key -> new EnumMap<>(Species.class)
        ).put(food, chance);
    }

    // Настройка рациона животных
    private void initEatingTable() {

        // Волк
        put(Species.WOLF, Species.HORSE, 10);
        put(Species.WOLF, Species.DEER, 15);
        put(Species.WOLF, Species.RABBIT, 60);
        put(Species.WOLF, Species.MOUSE, 80);
        put(Species.WOLF, Species.GOAT, 60);
        put(Species.WOLF, Species.SHEEP, 70);
        put(Species.WOLF, Species.BOAR, 15);
        put(Species.WOLF, Species.BUFFALO, 10);
        put(Species.WOLF, Species.DUCK, 40);

        // Удав
        put(Species.BOA, Species.FOX, 15);
        put(Species.BOA, Species.RABBIT, 20);
        put(Species.BOA, Species.MOUSE, 40);
        put(Species.BOA, Species.DUCK, 10);

        // Лиса
        put(Species.FOX, Species.RABBIT, 70);
        put(Species.FOX, Species.MOUSE, 90);
        put(Species.FOX, Species.DUCK, 60);
        put(Species.FOX, Species.CATERPILLAR, 40);

        // Медведь
        put(Species.BEAR, Species.BOA, 80);
        put(Species.BEAR, Species.HORSE, 40);
        put(Species.BEAR, Species.DEER, 80);
        put(Species.BEAR, Species.RABBIT, 80);
        put(Species.BEAR, Species.MOUSE, 90);
        put(Species.BEAR, Species.GOAT, 70);
        put(Species.BEAR, Species.SHEEP, 70);
        put(Species.BEAR, Species.BOAR, 50);
        put(Species.BEAR, Species.BUFFALO, 20);
        put(Species.BEAR, Species.DUCK, 10);

        // Орёл
        put(Species.EAGLE, Species.FOX, 10);
        put(Species.EAGLE, Species.RABBIT, 90);
        put(Species.EAGLE, Species.MOUSE, 90);
        put(Species.EAGLE, Species.DUCK, 80);

        // Мышь и гусеница
        put(Species.MOUSE, Species.CATERPILLAR, 90);

        // Травоядные едят растения
        for (Species species : Species.values()) {
            if (!species.predator && species != Species.PLANT) {
                put(species, Species.PLANT, 100);
            }
        }

        // Утка
        put(Species.DUCK, Species.CATERPILLAR, 90);
    }
    public void seed() {

        ThreadLocalRandom random = ThreadLocalRandom.current();

        // Расставляем животных
        for (Map.Entry<Species, Integer> entry
                : Config.INITIAL_COUNTS.entrySet()) {

            Species species = entry.getKey();
            int count = entry.getValue();

            for (int i = 0; i < count; i++) {

                Animal animal = AnimalFactory.create(species);

                int x = random.nextInt(width);
                int y = random.nextInt(height);

                animal.place(this, x, y);

                cells[y][x].add(animal);
            }
        }
    }

    // Рост растений
    public void growPlants() {

        for (Cell[] row : cells) {
            for (Cell cell : row) {
                cell.plants().grow(
                        Config.PLANT_GROWTH_PER_CELL,
                        Config.MAX_PLANTS_PER_CELL
                );
            }
        }
    }

    public void animalLifeCycle() {

        List<Animal> allAnimals = new ArrayList<>();

        // Собираем животных из всех клеток
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                allAnimals.addAll(cell.animalsSnapshot());
            }
        }

        List<Callable<Void>> tasks = new ArrayList<>();

        // Создаём задачи для живых животных
        for (Animal animal : allAnimals) {

            if (animal.isAlive()) {

                tasks.add(() -> {
                    animal.takeTurn();
                    return null;
                });
            }
        }

        try {
            animalPool.invokeAll(tasks);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public synchronized void feed(Animal eater) {

        if (!eater.alive) {
            return;
        }

        Cell cell = cells[eater.y][eater.x];

        double need = Math.max(
                0,
                eater.species.foodNeeded - eater.hunger
        );

        if (need <= 0) {
            eater.hunger = eater.species.foodNeeded;
            return;
        }

        // Если животное ест растения
        if (!eater.species.predator) {

            int chance = eating
                    .getOrDefault(eater.species, Map.of())
                    .getOrDefault(Species.PLANT, 0);

            if (chance > 0) {

                int requested = (int) Math.ceil(need);

                int eaten = cell.plants().eat(requested);

                eater.hunger += Math.min(need, eaten);
            }
        }

        // Поиск подходящей добычи
        if (eater.hunger < eater.species.foodNeeded) {

            for (Animal prey : cell.animalsSnapshot()) {

                if (prey == eater
                        || !prey.alive
                        || eater.hunger >= eater.species.foodNeeded) {
                    continue;
                }

                int chance = eating
                        .getOrDefault(eater.species, Map.of())
                        .getOrDefault(prey.species, 0);

                // Проверка вероятности поедания
                if (chance > 0
                        && ThreadLocalRandom.current()
                        .nextInt(100) < chance) {

                    double gained = Math.min(
                            eater.species.foodNeeded - eater.hunger,
                            prey.species.weight
                    );

                    kill(prey);

                    eater.hunger += gained;
                }
            }
        }

        eater.hunger = Math.min(
                eater.hunger,
                eater.species.foodNeeded
        );
    }

    public synchronized boolean move(
            Animal animal,
            int nx,
            int ny
    ) {

        // Проверяем границы острова
        if (!animal.alive
                || nx < 0
                || ny < 0
                || nx >= width
                || ny >= height) {
            return false;
        }

        Cell oldCell = cells[animal.y][animal.x];
        Cell newCell = cells[ny][nx];

        // Удаляем из старой клетки
        oldCell.remove(animal);

        // Пытаемся добавить в новую клетку
        if (!newCell.add(animal)) {

            // Если клетка заполнена, возвращаем животное
            oldCell.add(animal);

            return false;
        }

        return true;
    }

    public synchronized void tryReproduce(Animal parent) {

        if (!parent.alive) {
            return;
        }

        Cell cell = cells[parent.y][parent.x];

        // Для размножения нужны две особи одного вида
        if (cell.count(parent.species) < 2) {
            return;
        }

        // Вероятность размножения — 20%
        if (ThreadLocalRandom.current().nextInt(100) >= 20) {
            return;
        }

        int babies = offspring.getOrDefault(
                parent.species,
                Config.DEFAULT_OFFSPRING
        );

        for (int i = 0; i < babies; i++) {

            Animal child = AnimalFactory.create(parent.species);

            child.place(this, parent.x, parent.y);

            cell.add(child);
        }
    }

    public synchronized void kill(Animal animal) {

        if (!animal.alive) {
            return;
        }

        animal.alive = false;

        cells[animal.y][animal.x].remove(animal);
    }

    public int nextTick() {
        return tick.incrementAndGet();
    }

    public int getTick() {
        return tick.get();
    }

    public boolean isRunning() {
        return running;
    }

    public void stop() {
        running = false;
        animalPool.shutdown();
    }

    // Проверяем, остались ли живые животные
    public boolean allAnimalsDead() {

        for (Cell[] row : cells) {
            for (Cell cell : row) {

                if (cell.livingCount() > 0) {
                    return false;
                }
            }
        }

        return true;
    }

    public void printStatistics() {

        Map<Species, Integer> counts =
                new EnumMap<>(Species.class);

        for (Species species : Species.values()) {
            counts.put(species, 0);
        }

        int plants = 0;

        // Подсчитываем растения и животных
        for (Cell[] row : cells) {

            for (Cell cell : row) {

                plants += cell.plants().getAmount();

                for (Animal animal : cell.animalsSnapshot()) {

                    if (animal.isAlive()) {
                        counts.merge(
                                animal.getSpecies(),
                                1,
                                Integer::sum
                        );
                    }
                }
            }
        }

        System.out.println();
        System.out.println("Тakt " + getTick());

        System.out.println("Растения: " + plants);

        for (Species species : Species.values()) {

            if (species != Species.PLANT) {

                System.out.printf(
                        "%-12s %s %d%n",
                        species.title,
                        species.icon,
                        counts.get(species)
                );
            }
        }

        int total = counts.values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

        System.out.println("Всего животных: " + total);
    }
}