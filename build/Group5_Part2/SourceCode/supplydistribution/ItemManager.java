package supplydistribution;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/// backend file

/**
 * The list of items stored in one room. Item names are unique inside a list
 * (compared ignoring case): adding an item whose name already exists combines
 * the quantities. Capacity rules belong to {@link Room}, not to this class.
 */
public class ItemManager {
    private final List<Item> items = new ArrayList<>();

    /** Read-only view of the items, in the order they were added. */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    public int size() {
        return items.size();
    }

    public Item get(int index) {
        return items.get(index);
    }

    /** Sum of the quantities of every item. */
    public int totalQuantity() {
        int total = 0;
        for (Item item : items) total += item.getQuantity();
        return total;
    }

    /** Index of the item with this name (ignoring case), or -1 if there is none. */
    public int indexOf(String itemName) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getName().equalsIgnoreCase(itemName)) return i;
        }
        return -1;
    }

    /** Adds an item; if one with the same name exists, the quantities are combined. */
    public void addItem(Item item) {
        int existing = indexOf(item.getName());
        if (existing >= 0) {
            Item old = items.get(existing);
            items.set(existing, old.withQuantity(old.getQuantity() + item.getQuantity()));
        } else {
            items.add(item);
        }
    }

    /** Replaces the item at index. Throws if another item already uses the new name. */
    public void replaceItem(int index, Item updated) {
        int other = indexOf(updated.getName());
        if (other >= 0 && other != index) {
            throw new IllegalArgumentException("This room already has an item named \"" + updated.getName() + "\".");
        }
        items.set(index, updated);
    }

    public void removeItem(int index) {
        items.remove(index);
    }

    /** Removes "amount" units of the item at index; the item disappears when none are left. */
    public void reduceItem(int index, int amount) {
        Item item = items.get(index);
        if (amount < 1 || amount > item.getQuantity()) {
            throw new IllegalArgumentException("Amount must be between 1 and " + item.getQuantity() + ".");
        }
        if (amount == item.getQuantity()) {
            items.remove(index);
        } else {
            items.set(index, item.withQuantity(item.getQuantity() - amount));
        }
    }
}
