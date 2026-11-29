package supplydistribution;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/// backend file

/**
 * The building map: the rooms on it and the supply requests made for them.
 * The map has a fixed size in pixels. Rooms and requests are changed only
 * through {@link RoomManager}, which enforces the rules (unique room numbers,
 * maximum number of rooms, request validation).
 */
public class Map {
    public static final int WIDTH = 720;
    public static final int HEIGHT = 500;
    public static final int MAX_ROOMS = 16;

    private final List<Room> rooms = new ArrayList<>();
    private final List<SupplyRequest> requests = new ArrayList<>();

    /** Read-only view of the rooms, in drawing order (last = drawn on top). */
    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public int getRoomCount() {
        return rooms.size();
    }

    /** Read-only view of every supply request, oldest first. */
    public List<SupplyRequest> getRequests() {
        return Collections.unmodifiableList(requests);
    }

    /** The room with this number, or null. */
    public Room findRoom(int number) {
        for (Room room : rooms) {
            if (room.getNumber() == number) return room;
        }
        return null;
    }

    /** The top-most room containing the point, or null. */
    public Room roomAt(int px, int py) {
        for (int i = rooms.size() - 1; i >= 0; i--) {
            if (rooms.get(i).getBounds().contains(px, py)) return rooms.get(i);
        }
        return null;
    }

    // Package-private: only RoomManager changes the room list.
    void addRoom(Room room) {
        rooms.add(room);
    }

    void removeRoom(Room room) {
        rooms.remove(room);
    }

    void addRequest(SupplyRequest request) {
        requests.add(request);
    }

    @Override
    public String toString() {
        return "Map [" + WIDTH + "x" + HEIGHT + "] Rooms: " + rooms.size() + " Requests: " + requests.size();
    }
}
