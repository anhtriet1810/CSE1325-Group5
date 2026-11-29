package supplydistribution;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/// backend file

public class ItemManager {
    private ArrayList<Item> items;

    // constructor
    public ItemManager() {
        items = new ArrayList<Item>();
    }

    /**
     * Adds an item to the list. If an item with the same name already exists
     * (case-insensitive), quantities are merged instead of replacing the entry.
     * Throws IllegalArgumentException if the merged quantity would go above
     * Item.MAX_QUANTITY (the existing item is left unchanged in that case).
     */
    public void addItem(Item item) {
        for (Item i : items) {
            if (i.getName().equalsIgnoreCase(item.getName())) {
                i.setQuantity(i.getQuantity() + item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    // creates a new Item object, does not add it to the Item arrayList.
    public Item createItem(String name, int quantity, String description) {
        return new Item(name, quantity, description);
    }

    // removes an Item from the Item arrayList.
    // throws IllegalArgumentException if the item is not in the list
    public void deleteItem(Item item) {
        items.remove(indexOfExisting(item));
    }

    // replaces the given item with a new item built from the given values.
    // throws IllegalArgumentException if the item is not in the list, the new
    // values are invalid, or another item already uses the new name
    public void editItem(Item item, String name, int quantity, String description) {
        editItem(item, createItem(name, quantity, description));
    }

    // replaces the given item with newItem.
    // throws IllegalArgumentException if the item is not in the list or another
    // item already uses newItem's name
    public void editItem(Item item, Item newItem) {
        int index = indexOfExisting(item);
        if (nameTakenByOther(newItem.getName(), index)) {
            throw new IllegalArgumentException(
                    "An item named \"" + newItem.getName() + "\" already exists in this room.");
        }
        items.set(index, newItem);
    }

    // returns a read-only view of the items; use the methods above to change them
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    // ---- helpers -----------------------------------------------------------

    // returns the position of the item in the list.
    // throws IllegalArgumentException if the item is not in the list
    private int indexOfExisting(Item item) {
        int index = items.indexOf(item);
        if (index < 0) {
            String name = item == null ? "(none)" : item.getName();
            throw new IllegalArgumentException("Item \"" + name + "\" is not in this room.");
        }
        return index;
    }

    // true if an item other than the one at skipIndex already uses this name
    // (case-insensitive)
    private boolean nameTakenByOther(String name, int skipIndex) {
        for (int i = 0; i < items.size(); i++) {
            if (i != skipIndex && items.get(i).getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}
