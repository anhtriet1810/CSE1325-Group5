package supplydistribution;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/// backend file

/**
 * The building map: a fixed-size area holding up to MAX_ROOMS rooms, plus the
 * supply requests made for those rooms.
 * Only RoomManager adds or removes rooms and requests (those methods are
 * package-private), so the map-wide rules in RoomManager cannot be skipped.
 */
public class Map {
    // size of the map area, in pixels
    public static final int WIDTH = 720;
    public static final int HEIGHT = 500;
    public static final int MAX_ROOMS = 16;

    private final List<Room> rooms = new ArrayList<>();
    private final List<SupplyRequest> requests = new ArrayList<>();

    /** Read-only list of the rooms, in the order they are drawn. */
    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public int getRoomCount() {
        return rooms.size();
    }

    /** Returns the room with this number, or null if there is none. */
    public Room findRoom(int number) {
        for (Room room : rooms) {
            if (room.getNumber() == number) return room;
        }
        return null;
    }

    /** Returns the room at this point, or null. The last room drawn is on top, so it wins. */
    public Room roomAt(int px, int py) {
        for (int i = rooms.size() - 1; i >= 0; i--) {
            if (rooms.get(i).getBounds().contains(px, py)) return rooms.get(i);
        }
        return null;
    }

    /** Read-only list of the supply requests, oldest first. */
    public List<SupplyRequest> getRequests() {
        return Collections.unmodifiableList(requests);
    }

    /** Returns the request with this number, or null if there is none. */
    public SupplyRequest findRequest(int id) {
        for (SupplyRequest request : requests) {
            if (request.getId() == id) return request;
        }
        return null;
    }

    public int getPendingRequestCount() {
        int count = 0;
        for (SupplyRequest request : requests) {
            if (request.isPending()) count++;
        }
        return count;
    }

    // package-private: only RoomManager changes the room and request lists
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
        return "Map [" + WIDTH + "x" + HEIGHT + "] Rooms: " + rooms.size() + "/" + MAX_ROOMS
                + " Requests: " + requests.size() + " (" + getPendingRequestCount() + " pending)";
    }
}
