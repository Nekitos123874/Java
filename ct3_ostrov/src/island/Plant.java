package island;

public final class Plant {

    private int amount;

    public Plant(int amount) {
        this.amount = Math.max(0, amount);
    }

    public synchronized int getAmount() {
        return amount;
    }

    // Животное съедает часть растений
    public synchronized int eat(int requested) {
        int taken = Math.min(Math.max(0, requested), amount);

        amount -= taken;

        return taken;
    }

    // Рост растений
    public synchronized void grow(int amount, int max) {
        this.amount = Math.min(max, this.amount + amount);
    }
}