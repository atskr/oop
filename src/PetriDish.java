import java.util.Locale;

/** A fixed-capacity dish that advances its microbes one tick at a time. */
public class PetriDish {
    private final String label;
    private final Microbe[] slots;
    private int count;
    private int tickNumber;

    public PetriDish(String label, int capacity) {
        this.label = label == null || label.isBlank() ? "dish" : label;
        int validCapacity = capacity >= 1 && capacity <= 100 ? capacity : 10;
        this.slots = new Microbe[validCapacity];
        this.count = 0;
        this.tickNumber = 0;
    }

    public String getLabel() {
        return label;
    }

    public int getCount() {
        return count;
    }

    public int getTickNumber() {
        return tickNumber;
    }

    public int getCapacity() {
        return slots.length;
    }

    public boolean add(Microbe microbe) {
        if (microbe == null || count >= slots.length) {
            return false;
        }
        slots[count] = microbe;
        count++;
        return true;
    }

    public Microbe get(int index) {
        if (index < 0 || index >= count) {
            return null;
        }
        return slots[index];
    }

    public void feedAll(int portion) {
        for (int i = 0; i < count; i++) {
            slots[i].eat(portion);
        }
    }

    public int tick() {
        tickNumber++;
        int before = count;

        for (int i = 0; i < before; i++) {
            slots[i].live();
        }
        for (int i = 0; i < before; i++) {
            Microbe daughter = slots[i].divide();
            if (daughter != null) {
                add(daughter);
            }
        }
        return count - before;
    }

    public int countAlive() {
        int aliveCount = 0;
        for (int i = 0; i < count; i++) {
            if (slots[i].isAlive()) {
                aliveCount++;
            }
        }
        return aliveCount;
    }

    public Microbe strongest() {
        Microbe strongest = null;
        for (int i = 0; i < count; i++) {
            Microbe microbe = slots[i];
            if (microbe.isAlive() && (strongest == null || microbe.getEnergy() > strongest.getEnergy())) {
                strongest = microbe;
            }
        }
        return strongest;
    }

    public double averageEnergy() {
        int aliveCount = 0;
        long energyTotal = 0;
        for (int i = 0; i < count; i++) {
            if (slots[i].isAlive()) {
                aliveCount++;
                energyTotal += slots[i].getEnergy();
            }
        }
        return aliveCount == 0 ? 0.0 : (double) energyTotal / aliveCount;
    }

    public int removeDead() {
        int oldCount = count;
        int kept = 0;
        for (int i = 0; i < oldCount; i++) {
            if (slots[i].isAlive()) {
                slots[kept] = slots[i];
                kept++;
            }
        }
        for (int i = kept; i < oldCount; i++) {
            slots[i] = null;
        }
        count = kept;
        return oldCount - kept;
    }

    public void printReport() {
        System.out.println("--- " + label + " | tick " + tickNumber + " | " + countAlive()
                + " alive / " + count + " in dish (capacity " + slots.length + ") ---");
        for (int i = 0; i < count; i++) {
            System.out.println("  " + slots[i]);
        }
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s: %d/%d microbes, %d alive, avg energy %.1f",
                label, count, slots.length, countAlive(), averageEnergy());
    }
}

