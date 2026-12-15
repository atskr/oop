/** Demonstrates the Petri dish simulation. */
public class Main {
    public static void main(String[] args) {
        PetriDish dish = new PetriDish("Petri Dish A", 12);

        Microbe namedMicrobe = new Microbe("Erkebulan", "E. coli", 100, 0.5);
        dish.add(namedMicrobe);
        dish.add(new Microbe("Bob", "E. coli", 100, 1.0));
        dish.add(new Microbe("Tiny", "B. subtilis", 65, 0.5));
        dish.add(new Microbe("Swift", "S. aureus", 35, 10.0));
        dish.add(new Microbe("Mellow", "B. subtilis", 55, 2.0));

        Microbe invalidInput = new Microbe("", "E. coli", 500, -3);
        System.out.println("Invalid input replaced with defaults:");
        System.out.println("  " + invalidInput);
        dish.add(invalidInput);

        System.out.println("\nInitial dish:");
        dish.printReport();

        for (int tick = 1; tick <= 8; tick++) {
            if (tick == 4) {
                System.out.println("\nFeeding the surviving microbes at tick " + tick + ".");
                dish.feedAll(5);
            }
            int daughters = dish.tick();
            System.out.println("\nTick " + tick + ": " + daughters + " daughter(s) added.");
            dish.printReport();
            int removed = dish.removeDead();
            if (removed > 0) {
                System.out.println("Removed " + removed + " dead microbe(s).");
            }
        }

        System.out.println("\nFinal dish: " + dish);
        Microbe strongest = dish.strongest();
        System.out.println("Strongest: " + (strongest == null ? "none" : strongest));
        System.out.printf(java.util.Locale.ROOT, "Average living energy: %.1f%n", dish.averageEnergy());
    }
}

