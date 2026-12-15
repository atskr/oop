/** Lightweight checks for the assignment; no external test library is needed. */
public class PetriTests {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    public static void main(String[] args) {
        constructorAndAccessors();
        microbeBehavior();
        dishBehavior();
        System.out.println("\npassed: " + passed + " | failed: " + failed);
    }

    private static void constructorAndAccessors() {
        Microbe m = new Microbe("Ada", "E. coli", 70, 1.5);
        check("constructor stores name", m.getName().equals("Ada"));
        check("constructor stores species", m.getSpecies().equals("E. coli"));
        check("constructor stores energy and size", m.getEnergy() == 70 && m.getSize() == 1.5);
        check("new microbe starts in generation one and alive", m.getGeneration() == 1 && m.isAlive());

        Microbe defaults = new Microbe("   ", null);
        check("blank name and null species use defaults", defaults.getName().equals("microbe")
                && defaults.getSpecies().equals("unknown"));
        check("two-argument constructor uses standard energy and size",
                defaults.getEnergy() == 50 && defaults.getSize() == 1.0);
        Microbe invalid = new Microbe(null, " ", 101, 0.49);
        check("invalid constructor values use defaults", invalid.getName().equals("microbe")
                && invalid.getSpecies().equals("unknown") && invalid.getEnergy() == 50 && invalid.getSize() == 1.0);

        Microbe bounds = new Microbe("Bounds", "test", 0, 0.5);
        check("minimum energy and size are accepted", bounds.getEnergy() == 0 && bounds.getSize() == 0.5);
        Microbe maximum = new Microbe("Maximum", "test", 100, 10.0);
        check("maximum energy and size are accepted", maximum.getEnergy() == 100 && maximum.getSize() == 10.0);
    }

    private static void microbeBehavior() {
        Microbe m = new Microbe("A", "sp", 40, 1.0);
        check("setName accepts a nonblank name", m.setName("New") && m.getName().equals("New"));
        check("setName rejects blank without changing value", !m.setName("  ") && m.getName().equals("New"));
        check("setSize accepts an in-range size", m.setSize(2.0) && m.getSize() == 2.0);
        check("setSize rejects out-of-range size", !m.setSize(10.1) && m.getSize() == 2.0);
        check("setSize rejects NaN", !m.setSize(Double.NaN) && m.getSize() == 2.0);

        check("eat adds positive food", m.eat(10) && m.getEnergy() == 50);
        check("eat caps energy at 100", m.eat(Integer.MAX_VALUE) && m.getEnergy() == 100);
        check("eat rejects zero food", !m.eat(0) && m.getEnergy() == 100);
        check("eat rejects negative food", !m.eat(-1) && m.getEnergy() == 100);
        check("metabolism rounds size times three upward", m.metabolism() == 6);
        m.live();
        check("live subtracts metabolism", m.getEnergy() == 94 && m.isAlive());

        Microbe threshold = new Microbe("Threshold", "sp", 80, 0.5);
        check("division threshold of 80 is inclusive", threshold.canDivide());
        Microbe daughter = threshold.divide();
        check("division halves parent energy", threshold.getEnergy() == 40);
        check("daughter inherits species, size and half energy", daughter != null
                && daughter.getSpecies().equals("sp") && daughter.getSize() == 0.5 && daughter.getEnergy() == 40);
        check("daughter name and generation advance", daughter != null
                && daughter.getName().equals("Threshold-g2") && daughter.getGeneration() == 2);
        check("microbe below division threshold cannot divide", threshold.divide() == null);

        Microbe exhausted = new Microbe("Gone", "sp", 2, 1.0);
        exhausted.live();
        check("live clamps energy to zero and marks death", exhausted.getEnergy() == 0 && !exhausted.isAlive());
        check("dead microbe cannot eat", !exhausted.eat(20) && exhausted.getEnergy() == 0);
        exhausted.live();
        check("dead microbe remains unchanged", exhausted.getEnergy() == 0);
        check("dead microbe cannot divide", !exhausted.canDivide() && exhausted.divide() == null);
    }

    private static void dishBehavior() {
        PetriDish dish = new PetriDish("Lab", 4);
        check("dish stores label and capacity", dish.getLabel().equals("Lab") && dish.getCapacity() == 4);
        check("dish begins empty at tick zero", dish.getCount() == 0 && dish.getTickNumber() == 0);
        PetriDish fallback = new PetriDish(" ", 0);
        check("dish normalizes invalid label and capacity", fallback.getLabel().equals("dish")
                && fallback.getCapacity() == 10);
        check("dish accepts capacity endpoints", new PetriDish("one", 1).getCapacity() == 1
                && new PetriDish("hundred", 100).getCapacity() == 100);

        Microbe first = new Microbe("First", "sp", 90, 1.0);
        Microbe second = new Microbe("Second", "sp", 30, 1.0);
        Microbe doomed = new Microbe("Doomed", "sp", 0, 10.0);
        check("dish adds microbes", dish.add(first) && dish.add(second) && dish.add(doomed)
                && dish.getCount() == 3);
        check("get returns a microbe only for a valid occupied index", dish.get(0) == first
                && dish.get(-1) == null && dish.get(3) == null);
        dish.feedAll(5);
        check("feedAll feeds living microbes and dead ones remain unchanged",
                first.getEnergy() == 95 && second.getEnergy() == 35 && doomed.getEnergy() == 5);
        check("tick advances once and adds a daughter", dish.tick() == 1 && dish.getTickNumber() == 1
                && dish.getCount() == 4);
        check("countAlive excludes a dead microbe", dish.countAlive() == 3);
        check("strongest returns the first living microbe on a tie", dish.strongest() == first);
        check("average energy uses living microbes only",
                Math.abs(dish.averageEnergy() - (124.0 / 3.0)) < 0.0001);
        check("full dish rejects null and additional microbes", !dish.add(null)
                && !dish.add(new Microbe("Extra", "sp")));
        check("removeDead compacts living microbes in order", dish.removeDead() == 1
                && dish.getCount() == 3 && dish.get(0) == first && dish.get(1) == second);
        check("removing dead leaves no gap and frees capacity", dish.get(2) != null
                && dish.add(new Microbe("After", "sp")) && dish.getCount() == 4);

        PetriDish empty = new PetriDish("Empty", 1);
        check("empty dish has no strongest microbe and zero average", empty.strongest() == null
                && empty.averageEnergy() == 0.0);
        check("report string includes counts and one-decimal average", empty.toString().contains("0/1 microbes")
                && empty.toString().contains("avg energy 0.0"));
    }
}

