package supplydistribution;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/// backend file

/**
 * Applies the rules that involve more than one room: the room limit, unique
 * room numbers, finding free space on the map, moving items between rooms,
 * and supply requests.
 * Every method throws IllegalArgumentException with a user-readable message
 * when a rule is broken, and changes nothing in that case.
 */
public class RoomManager {
    private final Map map;

    public RoomManager(Map map) {
        this.map = map;
    }

    public Map getMap() {
        return map;
    }

    // ---- rooms --------------------------------------------------------------

    /**
     * Throws if a new room cannot be added: the map already holds the maximum
     * number of rooms, or there is no free spot to put it. The GUI calls this
     * before showing the Add Room form.
     */
    public void checkCanAddRoom() {
        if (map.getRoomCount() >= Map.MAX_ROOMS) {
            throw new IllegalArgumentException("The map is full (" + Map.MAX_ROOMS
                    + " rooms maximum). Remove a room first.");
        }
        findFreeSlot();
    }

    /** Creates a room, places it in the first free spot on the map and returns it. */
    public Room addRoom(String name, int number, int itemCapacity, int personCapacity) {
        checkCanAddRoom();
        requireUniqueNumber(number, null);
        Point slot = findFreeSlot();
        Room room = new Room(name, number, itemCapacity, personCapacity, slot.x, slot.y);
        map.addRoom(room);
        return room;
    }

    /** Adds a room that already has a position (used when loading a saved map). */
    public void placeRoom(Room room) {
        if (map.getRoomCount() >= Map.MAX_ROOMS) {
            throw new IllegalArgumentException("Too many rooms (maximum " + Map.MAX_ROOMS + ").");
        }
        requireUniqueNumber(room.getNumber(), null);
        map.addRoom(room);
    }

    /** Changes a room's details. Requests for the room follow it if its number changes. */
    public void editRoom(Room room, String name, int number, int itemCapacity, int personCapacity) {
        requireUniqueNumber(number, room);
        int oldNumber = room.getNumber();
        room.update(name, number, itemCapacity, personCapacity);
        if (oldNumber != number) {
            for (SupplyRequest request : map.getRequests()) {
                if (request.getRoomNumber() == oldNumber) request.setRoomNumber(number);
            }
        }
    }

    /** Removes a room and its items. Its pending supply requests are denied. */
    public void removeRoom(Room room) {
        map.removeRoom(room);
        for (SupplyRequest request : map.getRequests()) {
            if (request.isPending() && request.getRoomNumber() == room.getNumber()) {
                request.markDenied();
            }
        }
    }

    /** Number of pending supply requests for this room (shown before removing it). */
    public int countPendingRequests(Room room) {
        int count = 0;
        for (SupplyRequest request : map.getRequests()) {
            if (request.isPending() && request.getRoomNumber() == room.getNumber()) count++;
        }
        return count;
    }

    /** Suggested number for a new room: one more than the highest number in use. */
    public int nextRoomNumber() {
        int next = 101;
        for (Room room : map.getRooms()) {
            next = Math.max(next, room.getNumber() + 1);
        }
        return Math.min(next, Room.MAX_NUMBER);
    }

    // ---- items --------------------------------------------------------------

    /**
     * Moves some (or all) units of the item at itemIndex in source to target.
     * The target is filled first: if it does not have room, nothing changes.
     */
    public void moveItem(Room source, int itemIndex, Room target, int amount) {
        if (source == target) {
            throw new IllegalArgumentException("Choose a different room to move the item to.");
        }
        Item item = source.getItems().get(itemIndex);
        if (amount < 1 || amount > item.getQuantity()) {
            throw new IllegalArgumentException("Amount must be between 1 and " + item.getQuantity() + ".");
        }
        target.addItem(new Item(item.getName(), amount, item.getDescription()));
        source.reduceItem(itemIndex, amount);
    }

    // ---- supply requests ----------------------------------------------------

    /** Creates a pending request for supplies to be delivered to a room. */
    public SupplyRequest submitRequest(String requestedBy, int roomNumber, String itemName,
                                       int quantity, String reason) {
        if (map.findRoom(roomNumber) == null) {
            throw new IllegalArgumentException("Room " + roomNumber + " does not exist.");
        }
        SupplyRequest request = new SupplyRequest(nextRequestId(), requestedBy, roomNumber,
                itemName, quantity, reason, RequestStatus.PENDING);
        map.addRequest(request);
        return request;
    }

    /** Adds a request read from a saved map file. */
    public void placeRequest(SupplyRequest request) {
        if (map.findRequest(request.getId()) != null) {
            throw new IllegalArgumentException("Request #" + request.getId() + " appears twice.");
        }
        map.addRequest(request);
    }

    /**
     * Rooms that could fulfill the request: every other room holding at least
     * the requested quantity of the item.
     * throws IllegalArgumentException if the request is not pending or its room no longer exists
     */
    public List<Room> findSourceRooms(SupplyRequest request) {
        Room target = requireFulfillable(request);
        List<Room> sources = new ArrayList<>();
        for (Room room : map.getRooms()) {
            Item item = room.findItem(request.getItemName());
            if (room != target && item != null && item.getQuantity() >= request.getQuantity()) {
                sources.add(room);
            }
        }
        return sources;
    }

    /**
     * Fulfills a request by moving the requested units from source into the
     * requesting room, then marks it FULFILLED. Nothing changes if this throws.
     */
    public void fulfillRequest(SupplyRequest request, Room source) {
        Room target = requireFulfillable(request);
        if (source == target) {
            throw new IllegalArgumentException("Choose a different room to take the supplies from.");
        }
        Item item = source.findItem(request.getItemName());
        if (item == null) {
            throw new IllegalArgumentException("Room " + source.getNumber() + " has no \""
                    + request.getItemName() + "\".");
        }
        if (item.getQuantity() < request.getQuantity()) {
            throw new IllegalArgumentException("Room " + source.getNumber() + " only has "
                    + item.getQuantity() + " \"" + item.getName() + "\" (" + request.getQuantity() + " requested).");
        }
        moveItem(source, source.getItems().indexOf(item), target, request.getQuantity());
        request.markFulfilled();
    }

    /** Marks a pending request DENIED. */
    public void denyRequest(SupplyRequest request) {
        request.markDenied();
    }

    // ---- helpers ------------------------------------------------------------

    // returns the room the request is for.
    // throws if the request is not pending or that room was removed
    private Room requireFulfillable(SupplyRequest request) {
        request.requirePending();
        Room target = map.findRoom(request.getRoomNumber());
        if (target == null) {
            throw new IllegalArgumentException("Room " + request.getRoomNumber()
                    + " no longer exists. Deny this request instead.");
        }
        return target;
    }

    // one more than the highest request number so far
    private int nextRequestId() {
        int next = 1;
        for (SupplyRequest request : map.getRequests()) {
            next = Math.max(next, request.getId() + 1);
        }
        return next;
    }

    // throws if another room (not "ignore") already uses this number
    private void requireUniqueNumber(int number, Room ignore) {
        Room other = map.findRoom(number);
        if (other != null && other != ignore) {
            throw new IllegalArgumentException("Room number " + number + " is already used by \""
                    + other.getName() + "\".");
        }
    }

    // first spot in a 4 x 4 grid that does not overlap an existing room
    private Point findFreeSlot() {
        for (int i = 0; i < Map.MAX_ROOMS; i++) {
            Point p = new Point(15 + (i % 4) * 175, 15 + (i / 4) * 120);
            Rectangle slot = new Rectangle(p.x, p.y, Room.WIDTH, Room.HEIGHT);
            boolean free = true;
            for (Room room : map.getRooms()) {
                if (room.getBounds().intersects(slot)) {
                    free = false;
                    break;
                }
            }
            if (free) return p;
        }
        throw new IllegalArgumentException("There is no free space on the map. Move or remove a room first.");
    }
}
