package supplydistribution;

/// backend file

public class Item {
    // fields
    public static final int MAX_NAME = 60;
    public static final int MAX_DESCRIPTION = 200;
    public static final int MAX_QUANTITY = 1_000_000;

    // instance variables
    private String name;
    private int quantity;
    private String description;

    // constructor
    public Item(String name, int quantity, String description) {
        setName(name);
        setQuantity(quantity);
        setDescription(description);
    }

    // get and set methods for name
    public String getName() {
        return name;
    }

    // sets the name of the item, defaults to "Unnamed" if the given name is empty,
    // null, or too long.
    public void setName(String name) {
        String trimmedName = name != null ? name.trim() : null;
        if (trimmedName == null || trimmedName.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        } else if (trimmedName.length() > MAX_NAME) {
            throw new IllegalArgumentException(String.format("Item name must be %s characters or less.", MAX_NAME));
        } else {
            this.name = trimmedName;
        }
    }

    // get and set methods for quantity
    public int getQuantity() {
        return quantity;
    }

    // sets the quantity of the item, defaults to 0 if the value is too low, or
    // MAX_QUANTITY if the value is too high
    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        } else if (quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException(String.format("Quantity cannot exceed %s.", MAX_QUANTITY));
        } else {
            this.quantity = quantity;
        }
    }

    // get and set methods for description
    public String getDescription() {
        return description;
    }

    // sets the description of the item, defaults to "No description" if null,
    // empty, or too long
    public void setDescription(String description) {
        if (description == null || description.isEmpty()) {
            this.description = "No description";
        } else if (description.length() > MAX_DESCRIPTION) {
            throw new IllegalArgumentException(
                    String.format("Description must be %s characters or less.", MAX_DESCRIPTION));
        } else {
            this.description = description;
        }
    }

    // helper methods

    /** Returns a copy of this item with a different quantity. */
    public Item withQuantity(int newQuantity) {
        return new Item(name, newQuantity, description);
    }

    // toString() and equals()
    @Override
    public String toString() {
        return "Item{" +
                "name='" + name + '\'' +
                ", quantity=" + quantity +
                ", description='" + description + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Item item = (Item) obj;
        return quantity == item.quantity &&
                name.equals(item.name) &&
                description.equals(item.description);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(name, quantity, description);
    }

}