package island;

public abstract class Predator extends Animal {

    protected Predator(Species species) {
        super(species);
    }

    @Override
    public void eat() {
        island.feed(this);
    }
}