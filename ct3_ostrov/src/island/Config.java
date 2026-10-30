package island;

import java.util.EnumMap;
import java.util.Map;

public final class Config {

    private Config() {
    }

    // Размер острова
    public static final int WIDTH = 20;
    public static final int HEIGHT = 10;

    // Продолжительность одного такта в миллисекундах
    public static final long TICK_MILLIS = 1000;

    // Максимальное количество тактов
    public static final int MAX_TICKS = 100;

    // Через сколько тактов без еды животное погибает
    public static final int STARVATION_TICKS = 3;

    // Растения
    public static final int INITIAL_PLANTS_PER_CELL = 2;
    public static final int MAX_PLANTS_PER_CELL = 200;
    public static final int PLANT_GROWTH_PER_CELL = 1;

    // Количество детёнышей
    public static final int DEFAULT_OFFSPRING = 1;

    // Начальная численность животных
    public static final Map<Species, Integer> INITIAL_COUNTS =
            new EnumMap<>(Species.class);

    static {
        INITIAL_COUNTS.put(Species.WOLF, 4);
        INITIAL_COUNTS.put(Species.BOA, 2);
        INITIAL_COUNTS.put(Species.FOX, 3);
        INITIAL_COUNTS.put(Species.BEAR, 1);
        INITIAL_COUNTS.put(Species.EAGLE, 2);

        INITIAL_COUNTS.put(Species.HORSE, 3);
        INITIAL_COUNTS.put(Species.DEER, 3);
        INITIAL_COUNTS.put(Species.RABBIT, 8);
        INITIAL_COUNTS.put(Species.MOUSE, 8);
        INITIAL_COUNTS.put(Species.GOAT, 3);
        INITIAL_COUNTS.put(Species.SHEEP, 3);
        INITIAL_COUNTS.put(Species.BOAR, 2);
        INITIAL_COUNTS.put(Species.BUFFALO, 1);
        INITIAL_COUNTS.put(Species.DUCK, 4);
        INITIAL_COUNTS.put(Species.CATERPILLAR, 10);
    }
}