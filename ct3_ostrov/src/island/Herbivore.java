package island;

public abstract class Herbivore extends Animal {

    protected Herbivore(Species species) {
        super(species);
    }

    @Override
    public void eat() {
        island.feed(this);
    }
}