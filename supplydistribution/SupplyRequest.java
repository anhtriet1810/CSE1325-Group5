package supplydistribution;

/// backend file

/**
 * A request for supplies to be delivered to a room. Any user can submit one;
 * Faculty and Admin fulfill it (stock is moved in from another room) or deny it.
 * RoomManager creates requests and changes their status, so those methods are
 * package-private.
 */
public class SupplyRequest {
    public static final int MAX_REASON = 200;

    private final int id;
    private final String requestedBy;
    private int roomNumber;
    private final String itemName;
    private final int quantity;
    private final String reason;
    private RequestStatus status;

    // throws IllegalArgumentException if any value is invalid
    public SupplyRequest(int id, String requestedBy, int roomNumber, String itemName,
                         int quantity, String reason, RequestStatus status) {
        if (id < 1) {
            throw new IllegalArgumentException("Request number must be 1 or more.");
        }
        if (requestedBy == null || requestedBy.isBlank()) {
            throw new IllegalArgumentException("A request must say who made it.");
        }
        if (roomNumber < 0 || roomNumber > Room.MAX_NUMBER) {
            throw new IllegalArgumentException("Room number must be between 0 and " + Room.MAX_NUMBER + ".");
        }
        String cleanItem = itemName == null ? "" : itemName.trim();
        if (cleanItem.isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        if (cleanItem.length() > Item.MAX_NAME) {
            throw new IllegalArgumentException("Item name must be " + Item.MAX_NAME + " characters or fewer.");
        }
        if (quantity < 1 || quantity > Item.MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + Item.MAX_QUANTITY + ".");
        }
        String cleanReason = reason == null ? "" : reason.trim();
        if (cleanReason.length() > MAX_REASON) {
            throw new IllegalArgumentException("Reason must be " + MAX_REASON + " characters or fewer.");
        }
        if (status == null) {
            throw new IllegalArgumentException("A request must have a status.");
        }
        this.id = id;
        this.requestedBy = requestedBy.trim();
        this.roomNumber = roomNumber;
        this.itemName = cleanItem;
        this.quantity = quantity;
        this.reason = cleanReason;
        this.status = status;
    }

    // ---- getters ------------------------------------------------------------

    public int getId() { return id; }
    public String getRequestedBy() { return requestedBy; }
    public int getRoomNumber() { return roomNumber; }
    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public String getReason() { return reason; }
    public RequestStatus getStatus() { return status; }

    public boolean isPending() {
        return status == RequestStatus.PENDING;
    }

    // ---- changes (package-private: only RoomManager calls these) -------------

    // used when the room is renumbered, so the request follows its room
    void setRoomNumber(int newNumber) {
        roomNumber = newNumber;
    }

    // throws IllegalArgumentException if the request is no longer pending
    void markFulfilled() {
        requirePending();
        status = RequestStatus.FULFILLED;
    }

    // throws IllegalArgumentException if the request is no longer pending
    void markDenied() {
        requirePending();
        status = RequestStatus.DENIED;
    }

    // throws IllegalArgumentException if the request was already fulfilled or denied
    void requirePending() {
        if (!isPending()) {
            throw new IllegalArgumentException("Request #" + id + " is already "
                    + status.name().toLowerCase() + ".");
        }
    }

    @Override
    public String toString() {
        return "#" + id + " [" + status + "] " + quantity + " x " + itemName
                + " for room " + roomNumber + " (by " + requestedBy + ")"
                + (reason.isEmpty() ? "" : " - " + reason);
    }
}
