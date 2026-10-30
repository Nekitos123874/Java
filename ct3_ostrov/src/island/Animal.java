package island;

import java.util.concurrent.ThreadLocalRandom;

public abstract class Animal {

    protected final Species species;

    protected volatile boolean alive = true;

    protected double hunger = 0;

    protected int ticksWithoutFullMeal = 0;

    protected int x;
    protected int y;

    protected Island island;

    protected Animal(Species species) {
        this.species = species;
    }

    public Species getSpecies() {
        return species;
    }

    public boolean isAlive() {
        return alive;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    // Размещение животного на острове
    void place(Island island, int x, int y) {
        this.island = island;
        this.x = x;
        this.y = y;
    }

    // Питание
    public void eat() {
        island.feed(this);
    }

    // Размножение
    public void reproduce() {
        island.tryReproduce(this);
    }

    // Выбор направления движения
    public void chooseMovementDirection() {

        if (species.speed <= 0) {
            return;
        }

        int steps = ThreadLocalRandom.current().nextInt(species.speed + 1);

        for (int i = 0; i < steps; i++) {

            int direction = ThreadLocalRandom.current().nextInt(4);

            int nx = x;
            int ny = y;

            if (direction == 0) {
                nx++;
            } else if (direction == 1) {
                nx--;
            } else if (direction == 2) {
                ny++;
            } else {
                ny--;
            }

            if (island.move(this, nx, ny)) {
                x = nx;
                y = ny;
            }
        }
    }

    // Один цикл жизни животного
    public void takeTurn() {

        if (!alive) {
            return;
        }

        hunger = 0;

        eat();

        if (!alive) {
            return;
        }

        if (hunger >= species.foodNeeded) {
            ticksWithoutFullMeal = 0;
        } else {
            ticksWithoutFullMeal++;
        }

        if (ticksWithoutFullMeal >= Config.STARVATION_TICKS) {
            island.kill(this);
            return;
        }

        chooseMovementDirection();

        reproduce();
    }
}