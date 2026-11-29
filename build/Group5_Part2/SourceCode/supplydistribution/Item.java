package supplydistribution;

import java.util.Objects;

/// backend file

/**
 * A kind of supply (for example "Chair") and how many units of it there are.
 * Every setter validates its input and throws {@link IllegalArgumentException}
 * with a user-readable message, so the GUI can show the message in a dialog.
 */
public class Item {
    //fields
    public static final int MAX_NAME = 60;
    public static final int MAX_DESCRIPTION = 200;
    public static final int MAX_QUANTITY = 1_000_000;

    //instance variables
    private String name;
    private int quantity;
    private String description;

    //constructor
    public Item(String name, int quantity, String description) {
        setName(name);
        setQuantity(quantity);
        setDescription(description);
    }

    //get and set methods for name
    public String getName() {
        return name;
    }

    /** Sets the name (surrounding spaces are removed). Throws if it is blank or too long. */
    public void setName(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        if (clean.length() > MAX_NAME) {
            throw new IllegalArgumentException("Item name must be at most " + MAX_NAME + " characters.");
        }
        this.name = clean;
    }

    //get and set methods for quantity
    public int getQuantity() {
        return quantity;
    }

    /** Sets the quantity. Throws if it is negative or above {@link #MAX_QUANTITY}. */
    public void setQuantity(int quantity) {
        if (quantity < 0 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 0 and " + MAX_QUANTITY + ".");
        }
        this.quantity = quantity;
    }

    //get and set methods for description
    public String getDescription() {
        return description;
    }

    /** Sets the description; blank becomes "No description". Throws if it is too long. */
    public void setDescription(String description) {
        String clean = description == null ? "" : description.trim();
        if (clean.length() > MAX_DESCRIPTION) {
            throw new IllegalArgumentException("Description must be at most " + MAX_DESCRIPTION + " characters.");
        }
        this.description = clean.isEmpty() ? "No description" : clean;
    }

    //helper methods

    /** Returns a copy of this item with a different quantity. */
    public Item withQuantity(int newQuantity) {
        return new Item(name, newQuantity, description);
    }

    //toString(), equals() and hashCode()
    @Override
    public String toString() {
        return "Item{" +
                "name='" + name + '\'' +
                ", quantity=" + quantity +
                ", description='" + description + '\'' +
                '}';
    }

    /** Two items are equal when name, quantity and description all match. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Item)) return false;
        Item other = (Item) o;
        return quantity == other.quantity && name.equals(other.name) && description.equals(other.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, quantity, description);
    }
}
