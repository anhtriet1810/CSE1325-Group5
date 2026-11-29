package supplydistribution;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/// backend file

/**
 * Application logic for one map: adding, editing and removing rooms, moving
 * items between rooms, and handling supply requests. The GUI calls these methods; every rule violation is
 * reported as an {@link IllegalArgumentException} with a user-readable message,
 * and nothing is changed when an exception is thrown.
 */
public class RoomManager {
    private final Map map;

    public RoomManager(Map map) {
        this.map = map;
    }

    public Map getMap() {
        return map;
    }

    public List<Room> getRooms() {
        return map.getRooms();
    }

    // ---- rooms --------------------------------------------------------------

    /** Throws if no more rooms can be added (map full, or no free space). */
    public void checkCanAddRoom() {
        if (map.getRoomCount() >= Map.MAX_ROOMS) {
            throw new IllegalArgumentException("The map is full (" + Map.MAX_ROOMS
                    + " rooms maximum). Remove a room first.");
        }
        if (findFreeSlot() == null) {
            throw new IllegalArgumentException("There is no free space left on the map. Move or remove a room first.");
        }
    }

    /** Creates a room in the first free slot on the map and returns it. */
    public Room addRoom(String name, int number, int itemCapacity, int personCapacity) {
        checkCanAddRoom();
        requireUniqueNumber(number, null);
        Point slot = findFreeSlot();
        Room room = new Room(name, number, itemCapacity, personCapacity, slot.x, slot.y);
        map.addRoom(room);
        return room;
    }

    /** Adds an already-positioned room (used when loading a map file). */
    public void placeRoom(Room room) {
        if (map.getRoomCount() >= Map.MAX_ROOMS) {
            throw new IllegalArgumentException("Too many rooms (maximum " + Map.MAX_ROOMS + ").");
        }
        requireUniqueNumber(room.getNumber(), null);
        map.addRoom(room);
    }

    public void editRoom(Room room, String name, int number, int itemCapacity, int personCapacity) {
        requireUniqueNumber(number, room);
        room.update(name, number, itemCapacity, personCapacity);
    }

    /** Removes the room and everything stored in it. */
    public void removeRoom(Room room) {
        map.removeRoom(room);
    }

    /** Suggested number for a new room: one more than the highest number used (at least 101). */
    public int nextRoomNumber() {
        int next = 101;
        for (Room room : map.getRooms()) next = Math.max(next, room.getNumber() + 1);
        return Math.min(next, Room.MAX_NUMBER);
    }

    // ---- items --------------------------------------------------------------

    /**
     * Moves "amount" units of the item at itemIndex in source to target.
     * The destination is filled first, so if it lacks space nothing changes.
     */
    public void moveItem(Room source, int itemIndex, Room target, int amount) {
        if (source == target) {
            throw new IllegalArgumentException("Choose a different destination room.");
        }
        Item item = source.getItems().get(itemIndex);
        if (amount < 1 || amount > item.getQuantity()) {
            throw new IllegalArgumentException("Amount must be between 1 and " + item.getQuantity() + ".");
        }
        target.addItem(new Item(item.getName(), amount, item.getDescription()));
        source.reduceItem(itemIndex, amount);
    }

    // ---- supply requests ----------------------------------------------------

    /** Records a new PENDING request for items to be delivered to a room on this map. */
    public SupplyRequest submitRequest(String requester, int roomNumber, String itemName, int quantity,
                                       String reason) {
        if (map.findRoom(roomNumber) == null) {
            throw new IllegalArgumentException("Room " + roomNumber + " is not on this map.");
        }
        SupplyRequest request = new SupplyRequest(nextRequestId(), requester, roomNumber, itemName, quantity,
                reason, SupplyRequest.Status.PENDING);
        map.addRequest(request);
        return request;
    }

    /** Adds a request read from a map file (its room may since have been removed). */
    public void restoreRequest(SupplyRequest request) {
        for (SupplyRequest existing : map.getRequests()) {
            if (existing.getId() == request.getId()) {
                throw new IllegalArgumentException("Duplicate request id " + request.getId() + ".");
            }
        }
        map.addRequest(request);
    }

    /** Rooms, other than the requesting room, holding enough units of the requested item. */
    public List<Room> possibleSources(SupplyRequest request) {
        List<Room> sources = new ArrayList<>();
        for (Room room : map.getRooms()) {
            if (room.getNumber() == request.getRoomNumber()) continue;
            int index = room.indexOf(request.getItemName());
            if (index >= 0 && room.getItems().get(index).getQuantity() >= request.getQuantity()) {
                sources.add(room);
            }
        }
        return sources;
    }

    /**
     * Fulfills a pending request by moving the requested units from source to the
     * requesting room. Nothing changes (and the request stays PENDING) if this throws.
     */
    public void fulfillRequest(SupplyRequest request, Room source) {
        requirePending(request);
        Room target = map.findRoom(request.getRoomNumber());
        if (target == null) {
            throw new IllegalArgumentException("Room " + request.getRoomNumber()
                    + " is no longer on this map. Deny the request instead.");
        }
        int index = source.indexOf(request.getItemName());
        if (index < 0) {
            throw new IllegalArgumentException("Room " + source.getNumber() + " has no \""
                    + request.getItemName() + "\".");
        }
        moveItem(source, index, target, request.getQuantity());
        request.markFulfilled();
    }

    public void denyRequest(SupplyRequest request) {
        requirePending(request);
        request.markDenied();
    }

    public int pendingRequestCount() {
        int count = 0;
        for (SupplyRequest request : map.getRequests()) {
            if (request.isPending()) count++;
        }
        return count;
    }

    // ---- helpers ------------------------------------------------------------

    private int nextRequestId() {
        int next = 1;
        for (SupplyRequest request : map.getRequests()) next = Math.max(next, request.getId() + 1);
        return next;
    }

    private static void requirePending(SupplyRequest request) {
        if (!request.isPending()) {
            throw new IllegalArgumentException("Request #" + request.getId() + " is already "
                    + request.getStatus() + ".");
        }
    }

    private void requireUniqueNumber(int number, Room ignore) {
        Room other = map.findRoom(number);
        if (other != null && other != ignore) {
            throw new IllegalArgumentException("Room number " + number + " is already used by \""
                    + other.getName() + "\".");
        }
    }

    /** First default grid slot not covered by an existing room, or null if the map is crowded. */
    private Point findFreeSlot() {
        for (int i = 0; i < Map.MAX_ROOMS; i++) {
            Point p = Room.gridSlot(i);
            Rectangle slot = new Rectangle(p.x, p.y, Room.WIDTH, Room.HEIGHT);
            boolean free = true;
            for (Room room : map.getRooms()) {
                if (room.getBounds().intersects(slot)) { free = false; break; }
            }
            if (free) return p;
        }
        return null;
    }
}
