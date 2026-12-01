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

    // sets the name of the item. Leading/trailing spaces are removed so that
    // "Chair " and "Chair" count as the same name.
    // throws IllegalArgumentException if the name is null, blank, or longer than MAX_NAME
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

    // sets the quantity of the item.
    // throws IllegalArgumentException if the quantity is not positive or above MAX_QUANTITY
    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity cannot be negative or zero.");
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

    // sets the description of the item. The description is optional, so a null or
    // blank value is stored as "No description". The text is kept exactly as typed.
    // throws IllegalArgumentException if the description is longer than MAX_DESCRIPTION
    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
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