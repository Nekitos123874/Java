package island;

public enum Species {

    WOLF("Волк", "🐺", 50, 30, 3, 8, true),
    BOA("Удав", "🐍", 15, 30, 1, 3, true),
    FOX("Лиса", "🦊", 8, 30, 2, 2, true),
    BEAR("Медведь", "🐻", 500, 5, 2, 80, true),
    EAGLE("Орел", "🦅", 6, 20, 3, 1, true),

    HORSE("Лошадь", "🐎", 400, 20, 4, 60, false),
    DEER("Олень", "🦌", 300, 20, 4, 50, false),
    RABBIT("Кролик", "🐇", 2, 150, 2, 0.45, false),
    MOUSE("Мышь", "🐁", 0.05, 500, 1, 0.01, false),
    GOAT("Коза", "🐐", 60, 140, 3, 10, false),
    SHEEP("Овца", "🐑", 70, 140, 3, 15, false),
    BOAR("Кабан", "🐗", 400, 50, 2, 50, false),
    BUFFALO("Буйвол", "🐃", 700, 10, 3, 100, false),
    DUCK("Утка", "🦆", 1, 200, 4, 0.15, false),
    CATERPILLAR("Гусеница", "🐛", 0.01, 1000, 0, 0, false),

    PLANT("Растения", "🌿", 1, 200, 0, 0, false);

    public final String title;
    public final String icon;
    public final double weight;
    public final int maxPerCell;
    public final int speed;
    public final double foodNeeded;
    public final boolean predator;

    Species(
            String title,
            String icon,
            double weight,
            int maxPerCell,
            int speed,
            double foodNeeded,
            boolean predator
    ) {
        this.title = title;
        this.icon = icon;
        this.weight = weight;
        this.maxPerCell = maxPerCell;
        this.speed = speed;
        this.foodNeeded = foodNeeded;
        this.predator = predator;
    }
}