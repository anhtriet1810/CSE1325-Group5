package supplydistribution;

import java.awt.Point;
import java.awt.Rectangle;

/// backend file

/**
 * Applies the rules that involve more than one room: the room limit, unique
 * room numbers, finding free space on the map, and moving items between rooms.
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

    public void editRoom(Room room, String name, int number, int itemCapacity, int personCapacity) {
        requireUniqueNumber(number, room);
        room.update(name, number, itemCapacity, personCapacity);
    }

    public void removeRoom(Room room) {
        map.removeRoom(room);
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

    // ---- helpers ------------------------------------------------------------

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
