package supplydistribution;
import java.awt.Point;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

/// frontend file

/**
 * Room Supply Distribution System - map file reading and writing.
 *
 * Format (tab-separated, text fields Base64-encoded so they may contain tabs):
 *   ROOM_MAP_V3
 *   ROOM    name  number  itemCapacity  personCapacity  x  y
 *   ITEM    name  quantity  description          (belongs to the ROOM above it)
 *   REQUEST id  requester  roomNumber  itemName  quantity  reason  status
 * V2 files (no REQUEST lines) and V1 files (no positions/quantities) still load.
 */
public final class MapFileIO {
    public static final String FOLDER = "Saved Maps";
    public static final String AUTOSAVE_FILE = "autosave.txt";

    private static final String HEADER_V1 = "ROOM_MAP_V1";
    private static final String HEADER_V2 = "ROOM_MAP_V2";
    private static final String HEADER_V3 = "ROOM_MAP_V3";

    private MapFileIO() { }

    /** Writes the map to a temporary file first, so a failed save never damages an existing file. */
    public static void save(Path file, Map map) throws IOException {
        Path absolute = file.toAbsolutePath();
        if (absolute.getParent() != null) Files.createDirectories(absolute.getParent());
        Path temp = absolute.resolveSibling(absolute.getFileName() + ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write(HEADER_V3);
                writer.newLine();
                for (Room room : map.getRooms()) {
                    writer.write("ROOM\t" + encode(room.getName()) + "\t" + room.getNumber() + "\t"
                            + room.getItemCapacity() + "\t" + room.getPersonCapacity() + "\t"
                            + room.getX() + "\t" + room.getY());
                    writer.newLine();
                    for (Item item : room.getItems()) {
                        writer.write("ITEM\t" + encode(item.getName()) + "\t" + item.getQuantity()
                                + "\t" + encode(item.getDescription()));
                        writer.newLine();
                    }
                }
                for (SupplyRequest r : map.getRequests()) {
                    writer.write("REQUEST\t" + r.getId() + "\t" + encode(r.getRequester()) + "\t"
                            + r.getRoomNumber() + "\t" + encode(r.getItemName()) + "\t" + r.getQuantity()
                            + "\t" + encode(r.getReason()) + "\t" + r.getStatus().name());
                    writer.newLine();
                }
            }
            Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException ex) {
            Files.deleteIfExists(temp);
            throw ex;
        }
    }

    /** Reads a map file. Every room and item goes through the same validation as the GUI. */
    public static Map load(Path file) throws IOException {
        RoomManager manager = new RoomManager(new Map());
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            boolean v3 = HEADER_V3.equals(header);
            boolean v2 = v3 || HEADER_V2.equals(header); // V3 rooms/items are the same as V2
            if (!v2 && !HEADER_V1.equals(header)) {
                throw new IOException("Missing or unknown map header.");
            }
            Room current = null;
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\t", -1);
                try {
                    if (parts[0].equals("ROOM")) {
                        current = parseRoom(parts, v2, manager.getMap().getRoomCount());
                        manager.placeRoom(current);
                    } else if (parts[0].equals("ITEM") && current != null) {
                        current.addItem(parseItem(parts, v2));
                    } else if (parts[0].equals("REQUEST") && v3) {
                        manager.restoreRequest(parseRequest(parts));
                    } else {
                        throw new IllegalArgumentException("Unexpected entry.");
                    }
                } catch (NumberFormatException ex) {
                    throw new IOException("Line " + lineNumber + ": invalid number.");
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Line " + lineNumber + ": " + ex.getMessage());
                }
            }
        }
        return manager.getMap();
    }

    private static Room parseRoom(String[] p, boolean v2, int roomsLoadedSoFar) {
        if (p.length != (v2 ? 7 : 5)) throw new IllegalArgumentException("Wrong number of fields for a room.");
        int number = Integer.parseInt(p[2]);
        int itemCapacity = Integer.parseInt(p[3]);
        int personCapacity = Integer.parseInt(p[4]);
        Point position = Room.gridSlot(roomsLoadedSoFar); // V1 files have no positions
        int x = v2 ? Integer.parseInt(p[5]) : position.x;
        int y = v2 ? Integer.parseInt(p[6]) : position.y;
        return new Room(decode(p[1]), number, itemCapacity, personCapacity, x, y);
    }

    private static Item parseItem(String[] p, boolean v2) {
        if (p.length != (v2 ? 4 : 2)) throw new IllegalArgumentException("Wrong number of fields for an item.");
        int quantity = v2 ? Integer.parseInt(p[2]) : 1;
        if (quantity < 1) throw new IllegalArgumentException("Item quantity must be at least 1.");
        String description = v2 ? decode(p[3]) : "";
        return new Item(decode(p[1]), quantity, description);
    }

    private static SupplyRequest parseRequest(String[] p) {
        if (p.length != 8) throw new IllegalArgumentException("Wrong number of fields for a request.");
        SupplyRequest.Status status;
        try {
            status = SupplyRequest.Status.valueOf(p[7]);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown request status \"" + p[7] + "\".");
        }
        return new SupplyRequest(Integer.parseInt(p[1]), decode(p[2]), Integer.parseInt(p[3]),
                decode(p[4]), Integer.parseInt(p[5]), decode(p[6]), status);
    }

    private static String encode(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String s) {
        return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8);
    }
}
