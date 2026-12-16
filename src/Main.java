/**
 * Runs a small simulation: one dish, a few microbes of different species, ten ticks.
 * Food is given for the first ticks only, so the colony grows first and starves later.
 */
public class Main {
    private static final String MY_NAME = "Altynbek";
    private static final int TICKS = 10;
    private static final int FEED_TICKS = 4;
    private static final int PORTION = 12;

    public static void main(String[] args) {
        System.out.println("=== Validation ===");
        Microbe invalid = new Microbe("", "E.coli", 500, -3);
        System.out.println("Invalid input -> " + invalid);
        System.out.println("setName(\"   \") -> " + invalid.setName("   "));
        System.out.println("setSize(NaN)  -> " + invalid.setSize(Double.NaN));
        System.out.println("eat(-5)       -> " + invalid.eat(-5));
        System.out.println("Unchanged     -> " + invalid);
        System.out.println();

        PetriDish dish = new PetriDish("Dish A", 12);
        dish.add(new Microbe(MY_NAME, "E.coli", 70, 1.0));
        dish.add(new Microbe("Tiny", "E.coli", 49, 0.5));
        dish.add(new Microbe("Yeasty", "S.cerevisiae", 85, 1.5));
        dish.add(new Microbe("Spore", "B.subtilis", 75, 2.0));
        dish.add(new Microbe("Giant", "B.subtilis", 60, 6.0));
        dish.add(invalid);

        dish.printReport();

        for (int t = 1; t <= TICKS; t++) {
            System.out.println();
            if (t <= FEED_TICKS) {
                dish.feedAll(PORTION);
                System.out.println("Fed every microbe " + PORTION + " energy");
            } else {
                System.out.println("No food this tick");
            }
            int born = dish.tick();
            System.out.println("Tick " + dish.getTickNumber() + ": " + born + " daughter(s) added");
            dish.printReport();
            int removed = dish.removeDead();
            if (removed > 0) {
                System.out.println("removeDead(): " + removed + " removed, " + dish.getCount() + " left");
            }
        }

        System.out.println();
        System.out.println("=== Final ===");
        System.out.println(dish);
        Microbe best = dish.strongest();
        System.out.println("Strongest: " + (best == null ? "none" : best.toString()));
        System.out.printf("Average energy: %.1f%n", dish.averageEnergy());
    }
}
