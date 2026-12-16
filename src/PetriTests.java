/**
 * Checks for Microbe and PetriDish: normal cases, boundary cases and invalid input.
 * Run with: java -cp out PetriTests
 */
public class PetriTests {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS  " + name); }
        else           { failed++; System.out.println("FAIL  " + name); }
    }

    public static void main(String[] args) {
        System.out.println("=== Normal ===");
        normalCases();
        System.out.println();
        System.out.println("=== Boundary ===");
        boundaryCases();
        System.out.println();
        System.out.println("=== Invalid ===");
        invalidCases();

        System.out.println();
        System.out.println("passed: " + passed + ", failed: " + failed);
    }

    private static void normalCases() {
        Microbe m = new Microbe("Bob", "E.coli", 60, 2.0);
        check("constructor keeps valid values",
                m.getName().equals("Bob") && m.getSpecies().equals("E.coli")
                        && m.getEnergy() == 60 && m.getSize() == 2.0);
        check("new microbe is generation 1 and alive", m.getGeneration() == 1 && m.isAlive());

        Microbe shortOne = new Microbe("Short", "Yeast");
        check("short constructor gives energy 50, size 1.0",
                shortOne.getEnergy() == 50 && shortOne.getSize() == 1.0);

        check("eat(10) adds 10 energy", m.eat(10) && m.getEnergy() == 70);
        check("metabolism of size 1.0 is 3", new Microbe("a", "b", 50, 1.0).metabolism() == 3);
        check("metabolism of size 1.5 is 5", new Microbe("a", "b", 50, 1.5).metabolism() == 5);
        check("metabolism of size 2.0 is 6", m.metabolism() == 6);

        m.live();
        check("live() burns metabolism", m.getEnergy() == 64 && m.isAlive());

        Microbe bob = new Microbe("Bob", "E.coli", 90, 1.0);
        Microbe daughter = bob.divide();
        check("divide() at 90: parent keeps 45", bob.getEnergy() == 45);
        check("divide() daughter: name, species, energy, size, generation",
                daughter != null && daughter.getName().equals("Bob-g2")
                        && daughter.getSpecies().equals("E.coli") && daughter.getEnergy() == 45
                        && daughter.getSize() == 1.0 && daughter.getGeneration() == 2);
        check("setName(\"Alice\") changes the name", bob.setName("Alice") && bob.getName().equals("Alice"));
        check("setSize(3.5) changes the size", bob.setSize(3.5) && bob.getSize() == 3.5);

        PetriDish dish = new PetriDish("Lab", 5);
        dish.add(new Microbe("A", "E.coli", 40, 1.0));
        dish.add(new Microbe("B", "E.coli", 70, 1.0));
        dish.add(new Microbe("C", "Yeast", 55, 1.0));
        check("add() increases count", dish.getCount() == 3);
        check("get(1) returns the second microbe", dish.get(1).getName().equals("B"));
        check("strongest() picks the most energy", dish.strongest().getName().equals("B"));
        check("averageEnergy() of 40, 70, 55 is 55.0", dish.averageEnergy() == 55.0);

        dish.feedAll(5);
        check("feedAll(5) feeds everyone", dish.get(0).getEnergy() == 45 && dish.get(2).getEnergy() == 60);

        PetriDish growing = new PetriDish("Grow", 5);
        growing.add(new Microbe("Big", "E.coli", 90, 1.0));
        int added = growing.tick();
        check("tick() divides a microbe with 87 energy after live()",
                added == 1 && growing.getCount() == 2 && growing.get(0).getEnergy() == 43
                        && growing.get(1).getName().equals("Big-g2"));
        check("tick() increases tickNumber", growing.getTickNumber() == 1);
    }

    private static void boundaryCases() {
        Microbe zero = new Microbe("Zero", "E.coli", 0, 1.0);
        check("energy 0 is valid and the microbe is still alive", zero.getEnergy() == 0 && zero.isAlive());
        zero.live();
        check("energy 0 microbe dies on its first live()", !zero.isAlive() && zero.getEnergy() == 0);

        Microbe full = new Microbe("Full", "E.coli", 100, 10.0);
        check("energy 100 and size 10.0 are accepted", full.getEnergy() == 100 && full.getSize() == 10.0);
        check("size 0.5 is accepted", new Microbe("a", "b", 50, 0.5).getSize() == 0.5);

        Microbe hungry = new Microbe("H", "E.coli", 95, 1.0);
        hungry.eat(20);
        check("energy is capped at 100", hungry.getEnergy() == 100);

        Microbe greedy = new Microbe("G", "E.coli", 50, 1.0);
        check("eat(Integer.MAX_VALUE) does not overflow",
                greedy.eat(Integer.MAX_VALUE) && greedy.getEnergy() == 100);

        Microbe exact = new Microbe("E", "E.coli", 3, 1.0);
        exact.live();
        check("energy exactly 0 after live() means dead", exact.getEnergy() == 0 && !exact.isAlive());

        Microbe at80 = new Microbe("Eighty", "E.coli", 80, 1.0);
        Microbe at79 = new Microbe("Seventy-nine", "E.coli", 79, 1.0);
        check("canDivide() is true at 80 and false at 79", at80.canDivide() && !at79.canDivide());
        Microbe odd = new Microbe("Odd", "E.coli", 81, 1.0);
        Microbe oddChild = odd.divide();
        check("divide() at 81: both get 40", odd.getEnergy() == 40 && oddChild.getEnergy() == 40);

        PetriDish one = new PetriDish("One", 1);
        check("capacity 1 is accepted", one.getCapacity() == 1);
        check("capacity 100 is accepted", new PetriDish("Max", 100).getCapacity() == 100);
        one.add(new Microbe("Solo", "E.coli"));
        check("add() into a full dish returns false", !one.add(new Microbe("Extra", "E.coli")) && one.getCount() == 1);

        PetriDish tie = new PetriDish("Tie", 3);
        tie.add(new Microbe("First", "E.coli", 60, 1.0));
        tie.add(new Microbe("Second", "E.coli", 60, 1.0));
        check("strongest() returns the first one on a tie", tie.strongest().getName().equals("First"));

        PetriDish fullDish = new PetriDish("Full", 1);
        fullDish.add(new Microbe("Parent", "E.coli", 90, 1.0));
        int born = fullDish.tick();
        check("full dish: daughter is lost but parent still halves",
                born == 0 && fullDish.getCount() == 1 && fullDish.get(0).getEnergy() == 43);

        PetriDish gaps = new PetriDish("Gaps", 5);
        gaps.add(new Microbe("Alive1", "E.coli", 50, 1.0));
        gaps.add(new Microbe("Dead1", "E.coli", 0, 1.0));
        gaps.add(new Microbe("Alive2", "E.coli", 50, 1.0));
        gaps.add(new Microbe("Dead2", "E.coli", 0, 1.0));
        gaps.add(new Microbe("Alive3", "E.coli", 50, 1.0));
        gaps.tick();
        int removed = gaps.removeDead();
        check("removeDead() removes 2 and keeps the order with no gaps",
                removed == 2 && gaps.getCount() == 3
                        && gaps.get(0).getName().equals("Alive1")
                        && gaps.get(1).getName().equals("Alive2")
                        && gaps.get(2).getName().equals("Alive3")
                        && gaps.get(3) == null);

        PetriDish empty = new PetriDish("Empty", 3);
        check("empty dish: strongest() is null and average is 0.0",
                empty.strongest() == null && empty.averageEnergy() == 0.0);
    }

    private static void invalidCases() {
        Microbe bad = new Microbe("", "E.coli", 500, -3);
        check("blank name becomes \"microbe\"", bad.getName().equals("microbe"));
        check("energy 500 becomes 50", bad.getEnergy() == 50);
        check("size -3 becomes 1.0", bad.getSize() == 1.0);

        Microbe nulls = new Microbe(null, null, -1, Double.NaN);
        check("null name and species get defaults",
                nulls.getName().equals("microbe") && nulls.getSpecies().equals("unknown"));
        check("energy -1 becomes 50 and size NaN becomes 1.0",
                nulls.getEnergy() == 50 && nulls.getSize() == 1.0);
        check("spaces-only species becomes \"unknown\"",
                new Microbe("x", "   ", 50, 1.0).getSpecies().equals("unknown"));
        check("size 10.1 becomes 1.0", new Microbe("x", "y", 50, 10.1).getSize() == 1.0);

        Microbe m = new Microbe("Keep", "E.coli", 50, 2.0);
        check("setName(null) is rejected", !m.setName(null) && m.getName().equals("Keep"));
        check("setName(\"  \") is rejected", !m.setName("  ") && m.getName().equals("Keep"));
        check("setSize(0.4) is rejected", !m.setSize(0.4) && m.getSize() == 2.0);
        check("setSize(NaN) is rejected", !m.setSize(Double.NaN) && m.getSize() == 2.0);
        check("eat(0) and eat(-5) are rejected", !m.eat(0) && !m.eat(-5) && m.getEnergy() == 50);

        Microbe dead = new Microbe("Dead", "E.coli", 1, 1.0);
        dead.live();
        check("dead microbe cannot eat", !dead.eat(10) && dead.getEnergy() == 0);
        dead.live();
        check("live() on a dead microbe changes nothing", dead.getEnergy() == 0 && !dead.isAlive());
        check("dead microbe cannot divide", dead.divide() == null);
        check("divide() below 80 returns null", m.divide() == null && m.getEnergy() == 50);

        PetriDish noLabel = new PetriDish("  ", 0);
        check("blank label becomes \"dish\" and capacity 0 becomes 10",
                noLabel.getLabel().equals("dish") && noLabel.getCapacity() == 10);
        check("capacity 101 becomes 10", new PetriDish(null, 101).getCapacity() == 10);
        check("add(null) is rejected", !noLabel.add(null) && noLabel.getCount() == 0);
        noLabel.add(new Microbe("Only", "E.coli"));
        check("get() outside 0..count-1 returns null",
                noLabel.get(-1) == null && noLabel.get(1) == null && noLabel.get(50) == null);
    }
}
