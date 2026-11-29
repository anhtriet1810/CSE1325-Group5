package supplydistribution;

/// backend file

/**
 * A request, made by any user, for some units of an item to be delivered to a room.
 * A request starts PENDING; a Faculty/Admin user then fulfills it (which moves
 * the items, see {@link RoomManager#fulfillRequest}) or denies it.
 */
public class SupplyRequest {
    public enum Status { PENDING, FULFILLED, DENIED }

    public static final int MAX_REASON = 200;

    private final int id;
    private final String requester;
    private final int roomNumber;
    private final String itemName;
    private final int quantity;
    private final String reason;
    private Status status;

    /** Creates a request; throws IllegalArgumentException if any value is invalid. */
    public SupplyRequest(int id, String requester, int roomNumber, String itemName, int quantity,
                         String reason, Status status) {
        String cleanItem = itemName == null ? "" : itemName.trim();
        String cleanReason = reason == null ? "" : reason.trim();
        if (cleanItem.isEmpty()) {
            throw new IllegalArgumentException("Enter the item you need.");
        }
        if (cleanItem.length() > Item.MAX_NAME) {
            throw new IllegalArgumentException("Item name must be at most " + Item.MAX_NAME + " characters.");
        }
        if (quantity < 1 || quantity > Item.MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + Item.MAX_QUANTITY + ".");
        }
        if (cleanReason.length() > MAX_REASON) {
            throw new IllegalArgumentException("Reason must be at most " + MAX_REASON + " characters.");
        }
        if (requester == null || requester.trim().isEmpty()) {
            throw new IllegalArgumentException("A request must have a requester.");
        }
        this.id = id;
        this.requester = requester.trim();
        this.roomNumber = roomNumber;
        this.itemName = cleanItem;
        this.quantity = quantity;
        this.reason = cleanReason;
        this.status = status == null ? Status.PENDING : status;
    }

    public int getId() { return id; }
    public String getRequester() { return requester; }
    public int getRoomNumber() { return roomNumber; }
    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public String getReason() { return reason; }
    public Status getStatus() { return status; }

    public boolean isPending() {
        return status == Status.PENDING;
    }

    // Package-private: only RoomManager decides when a request is fulfilled or denied.
    void markFulfilled() {
        status = Status.FULFILLED;
    }

    void markDenied() {
        status = Status.DENIED;
    }

    @Override
    public String toString() {
        return "#" + id + " [" + status + "] " + quantity + " x " + itemName + " -> Room " + roomNumber
                + " (by " + requester + ")" + (reason.isEmpty() ? "" : " - " + reason);
    }
}
