package supplydistribution;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;

/// backend file

/**
 * One room on the building map: its details, its position on the map, and the
 * items stored in it. All changes are validated; if a method throws
 * {@link IllegalArgumentException}, the room is left unchanged.
 */
public class Room {
    // Size of a room's rectangle on the map, in pixels.
    public static final int WIDTH = 150;
    public static final int HEIGHT = 100;

    // Value limits.
    public static final int MAX_NAME = 40;
    public static final int MAX_NUMBER = 99_999;
    public static final int MAX_CAPACITY = 1_000_000;

    private String name;
    private int number;
    private int itemCapacity;
    private int personCapacity;
    private int x;
    private int y;
    private final ItemManager inventory = new ItemManager();

    public Room(String name, int number, int itemCapacity, int personCapacity, int x, int y) {
        update(name, number, itemCapacity, personCapacity);
        moveTo(x, y);
    }

    /** Position of the n-th default slot (4 columns x 4 rows), used for auto-placement. */
    public static Point gridSlot(int index) {
        return new Point(15 + (index % 4) * 175, 15 + (index / 4) * 120);
    }

    /** Changes the room's details after validating them. Nothing changes if it throws. */
    public void update(String newName, int newNumber, int newItemCapacity, int newPersonCapacity) {
        String cleanName = newName == null ? "" : newName.trim();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Room name cannot be empty.");
        }
        if (cleanName.length() > MAX_NAME) {
            throw new IllegalArgumentException("Room name must be at most " + MAX_NAME + " characters.");
        }
        if (newNumber < 0 || newNumber > MAX_NUMBER) {
            throw new IllegalArgumentException("Room number must be between 0 and " + MAX_NUMBER + ".");
        }
        if (newItemCapacity < 0 || newItemCapacity > MAX_CAPACITY) {
            throw new IllegalArgumentException("Item capacity must be between 0 and " + MAX_CAPACITY + ".");
        }
        if (newPersonCapacity < 0 || newPersonCapacity > MAX_CAPACITY) {
            throw new IllegalArgumentException("Person capacity must be between 0 and " + MAX_CAPACITY + ".");
        }
        if (newItemCapacity < totalQuantity()) {
            throw new IllegalArgumentException("Item capacity cannot be less than the "
                    + totalQuantity() + " units already stored in this room.");
        }
        name = cleanName;
        number = newNumber;
        itemCapacity = newItemCapacity;
        personCapacity = newPersonCapacity;
    }

    /** Moves the room, keeping its whole rectangle inside the map. */
    public void moveTo(int newX, int newY) {
        x = Math.max(0, Math.min(newX, Map.WIDTH - WIDTH));
        y = Math.max(0, Math.min(newY, Map.HEIGHT - HEIGHT));
    }

    // ---- items --------------------------------------------------------------

    public List<Item> getItems() {
        return inventory.getItems();
    }

    public int totalQuantity() {
        return inventory.totalQuantity();
    }

    public int remainingCapacity() {
        return itemCapacity - totalQuantity();
    }

    /** Index of the item with this name (ignoring case), or -1. */
    public int indexOf(String itemName) {
        return inventory.indexOf(itemName);
    }

    /** Adds an item if it fits; a same-named item has its quantity increased instead. */
    public void addItem(Item item) {
        if (item.getQuantity() > remainingCapacity()) {
            throw new IllegalArgumentException("Not enough capacity in room " + number
                    + " (" + remainingCapacity() + " units free, " + item.getQuantity() + " needed).");
        }
        inventory.addItem(item);
    }

    /** Replaces the item at index (used by Edit Item), checking capacity and duplicate names. */
    public void replaceItem(int index, Item updated) {
        Item old = inventory.get(index);
        if (totalQuantity() - old.getQuantity() + updated.getQuantity() > itemCapacity) {
            throw new IllegalArgumentException("That quantity exceeds this room's item capacity.");
        }
        inventory.replaceItem(index, updated);
    }

    public void removeItem(int index) {
        inventory.removeItem(index);
    }

    /** Removes "amount" units of the item at index; the item disappears if none are left. */
    public void reduceItem(int index, int amount) {
        inventory.reduceItem(index, amount);
    }

    // ---- getters ------------------------------------------------------------

    public String getName() { return name; }
    public int getNumber() { return number; }
    public int getItemCapacity() { return itemCapacity; }
    public int getPersonCapacity() { return personCapacity; }
    public int getX() { return x; }
    public int getY() { return y; }

    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    @Override
    public String toString() {
        return number + " - " + name;
    }
}
