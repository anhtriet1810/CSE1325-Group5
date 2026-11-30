package supplydistribution;

import java.awt.Rectangle;
import java.util.List;

/// backend file

/**
 * A room on the map. It knows its own details, its position on the map and the
 * items stored in it, and it enforces its own rules (valid name and number,
 * item capacity). Rules that involve other rooms, such as unique room numbers,
 * are checked by RoomManager.
 */
public class Room {
    // size of a room on the map, in pixels
    public static final int WIDTH = 150;
    public static final int HEIGHT = 100;

    // value limits
    public static final int MAX_NAME = 40;
    public static final int MAX_NUMBER = 99_999;
    public static final int MAX_CAPACITY = 1_000_000;

    private String name;
    private int number;
    private int itemCapacity;
    private int personCapacity;
    private int x;
    private int y;
    private final ItemManager itemManager = new ItemManager();

    // throws IllegalArgumentException if any value is invalid (see update)
    public Room(String name, int number, int itemCapacity, int personCapacity, int x, int y) {
        update(name, number, itemCapacity, personCapacity);
        moveTo(x, y);
    }

    /**
     * Changes the room's details. All values are checked first, so nothing
     * changes if this throws IllegalArgumentException.
     */
    public void update(String newName, int newNumber, int newItemCapacity, int newPersonCapacity) {
        String cleanName = newName == null ? "" : newName.trim();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Room name cannot be empty.");
        }
        if (cleanName.length() > MAX_NAME) {
            throw new IllegalArgumentException("Room name must be " + MAX_NAME + " characters or fewer.");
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
        if (newItemCapacity < getTotalQuantity()) {
            throw new IllegalArgumentException("Item capacity cannot be less than the "
                    + getTotalQuantity() + " units already stored in this room.");
        }
        name = cleanName;
        number = newNumber;
        itemCapacity = newItemCapacity;
        personCapacity = newPersonCapacity;
    }

    /** Moves the room, keeping it fully inside the map. */
    public void moveTo(int newX, int newY) {
        x = Math.max(0, Math.min(newX, Map.WIDTH - WIDTH));
        y = Math.max(0, Math.min(newY, Map.HEIGHT - HEIGHT));
    }

    // ---- items --------------------------------------------------------------

    /** Read-only view of the items; change them through the methods below. */
    public List<Item> getItems() {
        return itemManager.getItems();
    }

    public int getTotalQuantity() {
        int total = 0;
        for (Item item : getItems()) {
            total += item.getQuantity();
        }
        return total;
    }

    public int getRemainingCapacity() {
        return itemCapacity - getTotalQuantity();
    }

    /** Returns the item with this name (ignoring case), or null if the room has none. */
    public Item findItem(String itemName) {
        for (Item item : getItems()) {
            if (item.getName().equalsIgnoreCase(itemName)) return item;
        }
        return null;
    }

    /**
     * Adds an item. If the room already has an item with that name (ignoring
     * case), the quantities are combined.
     * throws IllegalArgumentException if the room does not have enough free capacity
     */
    public void addItem(Item item) {
        if (item.getQuantity() > getRemainingCapacity()) {
            throw new IllegalArgumentException("Not enough capacity in room " + number + " ("
                    + getRemainingCapacity() + " units free, " + item.getQuantity() + " needed).");
        }
        itemManager.addItem(item);
    }

    /**
     * Replaces the item at index with an edited version (used by Edit Item).
     * throws IllegalArgumentException if the new quantity does not fit or
     * another item already has the new name
     */
    public void replaceItem(int index, Item updated) {
        Item old = getItems().get(index);
        if (getTotalQuantity() - old.getQuantity() + updated.getQuantity() > itemCapacity) {
            throw new IllegalArgumentException("That quantity exceeds this room's item capacity.");
        }
        itemManager.editItem(old, updated);
    }

    public void removeItem(int index) {
        itemManager.deleteItem(getItems().get(index));
    }

    /**
     * Removes some units of the item at index; the item is removed completely
     * when none are left.
     * throws IllegalArgumentException if amount is not between 1 and the item's quantity
     */
    public void reduceItem(int index, int amount) {
        Item item = getItems().get(index);
        if (amount < 1 || amount > item.getQuantity()) {
            throw new IllegalArgumentException("Amount must be between 1 and " + item.getQuantity() + ".");
        }
        if (amount == item.getQuantity()) {
            itemManager.deleteItem(item);
        } else {
            itemManager.editItem(item, item.withQuantity(item.getQuantity() - amount));
        }
    }

    // ---- getters ------------------------------------------------------------

    public String getName() { return name; }
    public int getNumber() { return number; }
    public int getItemCapacity() { return itemCapacity; }
    public int getPersonCapacity() { return personCapacity; }
    public int getX() { return x; }
    public int getY() { return y; }

    /** The area this room covers on the map (used for drawing and clicking). */
    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    @Override
    public String toString() {
        return number + " - " + name;
    }
}
