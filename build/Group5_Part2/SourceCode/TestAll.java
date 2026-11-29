import supplydistribution.*;

/**
 * Model test suite for Group 5 — Room Supply Distribution System.
 * Tests Item, ItemManager, Room, Map, RoomManager and SupplyRequest: the same classes the GUI uses.
 *
 * Run from the project root:
 *   javac -d out Main.java TestAll.java TestFileIO.java supplydistribution/*.java
 *   java -cp out TestAll
 */
public class TestAll {

    static int passed = 0;
    static int failed = 0;

    static void check(String testName, boolean condition) {
        if (condition) {
            System.out.println("  PASS: " + testName);
            passed++;
        } else {
            System.out.println("  FAIL: " + testName);
            failed++;
        }
    }

    /** True if running the code throws IllegalArgumentException. */
    static boolean throwsIAE(Runnable code) {
        try {
            code.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        testItem();
        testItemManager();
        testRoom();
        testMap();
        testRoomManager();
        testSupplyRequests();

        System.out.println("\n=== Summary ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
        System.exit(failed == 0 ? 0 : 1);
    }

    // ================================================================
    static void testItem() {
        System.out.println("\n=== Item Tests ===");

        Item chair = new Item("Chair", 10, "Office chair");
        check("getName returns correct value", chair.getName().equals("Chair"));
        check("getQuantity returns correct value", chair.getQuantity() == 10);
        check("getDescription returns correct value", chair.getDescription().equals("Office chair"));
        check("toString includes name", chair.toString().contains("Chair"));

        // Invalid names are rejected (they used to become "Unnamed" silently)
        check("null name throws", throwsIAE(() -> new Item(null, 5, "desc")));
        check("empty name throws", throwsIAE(() -> new Item("", 5, "desc")));
        check("blank name throws", throwsIAE(() -> new Item("   ", 5, "desc")));
        check("name over 60 chars throws", throwsIAE(() -> new Item("A".repeat(61), 5, "desc")));
        check("name is trimmed", new Item("  Pencil  ", 1, "x").getName().equals("Pencil"));

        // Invalid quantities are rejected
        check("negative quantity throws", throwsIAE(() -> new Item("Table", -5, "desc")));
        check("quantity over MAX throws", throwsIAE(() -> new Item("Table", 2_000_000, "desc")));

        // Description: blank becomes "No description", too long is rejected
        check("null description defaults to No description",
                new Item("Pen", 1, null).getDescription().equals("No description"));
        check("description over 200 chars throws",
                throwsIAE(() -> new Item("Pen", 1, "d".repeat(Item.MAX_DESCRIPTION + 1))));

        // withQuantity returns copy with new qty
        Item copy = chair.withQuantity(3);
        check("withQuantity returns new item with correct qty", copy.getQuantity() == 3);
        check("withQuantity original unchanged", chair.getQuantity() == 10);

        // equals / hashCode
        Item chair2 = new Item("Chair", 10, "Office chair");
        check("equals same values returns true", chair.equals(chair2));
        check("equal items have equal hashCodes", chair.hashCode() == chair2.hashCode());
        check("equals different item returns false", !chair.equals(new Item("Desk", 10, "Office chair")));
        check("equals(Object) works with a non-Item", !chair.equals("Chair"));
    }

    // ================================================================
    static void testItemManager() {
        System.out.println("\n=== ItemManager Tests ===");

        ItemManager im = new ItemManager();
        im.addItem(new Item("Desk", 5, "Wooden desk"));
        check("addItem adds to list", im.size() == 1);

        im.addItem(new Item("desk", 3, "another desk")); // same name, different case
        check("addItem merges duplicate name (case-insensitive)", im.size() == 1);
        check("merged quantity is correct", im.get(0).getQuantity() == 8);

        im.addItem(new Item("Pen", 2, "Blue pen"));
        check("addItem adds a new item", im.size() == 2);
        check("totalQuantity sums all items", im.totalQuantity() == 10);
        check("indexOf finds item ignoring case", im.indexOf("PEN") == 1);
        check("indexOf returns -1 when missing", im.indexOf("Ghost") == -1);

        check("replaceItem rejects a name used by another item",
                throwsIAE(() -> im.replaceItem(1, new Item("Desk", 2, "x"))));
        im.replaceItem(1, new Item("Marker", 4, "Black"));
        check("replaceItem replaces the item", im.get(1).getName().equals("Marker"));

        im.reduceItem(0, 3);
        check("reduceItem lowers quantity", im.get(0).getQuantity() == 5);
        check("reduceItem rejects too large amount", throwsIAE(() -> im.reduceItem(0, 99)));
        im.reduceItem(0, 5);
        check("reduceItem to zero removes the item", im.size() == 1 && im.indexOf("Desk") == -1);

        im.removeItem(0);
        check("removeItem removes the item", im.size() == 0);

        check("getItems is read-only", throwsUnsupported(() -> im.getItems().add(new Item("X", 1, ""))));
    }

    static boolean throwsUnsupported(Runnable code) {
        try {
            code.run();
            return false;
        } catch (UnsupportedOperationException e) {
            return true;
        }
    }

    // ================================================================
    static void testRoom() {
        System.out.println("\n=== Room Tests ===");

        Room lab = new Room("Lab", 101, 20, 25, 10, 20);
        check("getNumber correct", lab.getNumber() == 101);
        check("getName correct", lab.getName().equals("Lab"));
        check("getItemCapacity correct", lab.getItemCapacity() == 20);
        check("getPersonCapacity correct", lab.getPersonCapacity() == 25);
        check("totalQuantity starts at 0", lab.totalQuantity() == 0);

        lab.addItem(new Item("Chair", 5, "rolling"));
        check("addItem increases count", lab.totalQuantity() == 5);
        lab.addItem(new Item("Chair", 3, "rolling"));
        check("addItem merges duplicate items", lab.totalQuantity() == 8 && lab.getItems().size() == 1);
        check("remainingCapacity correct", lab.remainingCapacity() == 12);

        check("addItem throws when capacity exceeded", throwsIAE(() -> lab.addItem(new Item("Table", 15, "big"))));
        check("count unchanged after failed add", lab.totalQuantity() == 8);

        check("replaceItem throws when capacity exceeded",
                throwsIAE(() -> lab.replaceItem(0, new Item("Chair", 21, "rolling"))));
        lab.replaceItem(0, new Item("Chair", 20, "rolling"));
        check("replaceItem up to capacity works", lab.totalQuantity() == 20);

        lab.reduceItem(0, 4);
        check("reduceItem leaves remainder", lab.totalQuantity() == 16);
        lab.removeItem(0);
        check("removeItem empties the room", lab.getItems().isEmpty());

        // update() validation
        check("empty room name throws", throwsIAE(() -> new Room("  ", 1, 10, 10, 0, 0)));
        check("room name over 40 chars throws", throwsIAE(() -> new Room("R".repeat(41), 1, 10, 10, 0, 0)));
        check("negative room number throws", throwsIAE(() -> new Room("A", -1, 10, 10, 0, 0)));
        check("negative item capacity throws", throwsIAE(() -> new Room("A", 1, -1, 10, 0, 0)));
        check("negative person capacity throws", throwsIAE(() -> new Room("A", 1, 10, -1, 0, 0)));

        lab.addItem(new Item("Pen", 10, "blue"));
        check("item capacity below stored units throws", throwsIAE(() -> lab.update("Lab", 101, 5, 25)));
        check("failed update leaves room unchanged", lab.getItemCapacity() == 20);
        lab.update("  Physics Lab ", 150, 30, 40);
        check("update changes details and trims name",
                lab.getName().equals("Physics Lab") && lab.getNumber() == 150
                        && lab.getItemCapacity() == 30 && lab.getPersonCapacity() == 40);

        // moveTo keeps the room inside the map
        lab.moveTo(-50, 10_000);
        check("moveTo clamps to the map", lab.getX() == 0 && lab.getY() == Map.HEIGHT - Room.HEIGHT);
    }

    // ================================================================
    static void testMap() {
        System.out.println("\n=== Map Tests ===");

        Map map = new Map();
        check("Map starts with 0 rooms", map.getRoomCount() == 0);
        check("findRoom on empty map returns null", map.findRoom(101) == null);

        RoomManager rm = new RoomManager(map);
        Room a = rm.addRoom("A", 101, 10, 10);
        check("findRoom finds by number", map.findRoom(101) == a);
        check("roomAt finds room under a point", map.roomAt(a.getX() + 5, a.getY() + 5) == a);
        check("roomAt returns null on empty space", map.roomAt(Map.WIDTH - 1, Map.HEIGHT - 1) == null);
        check("getRooms is read-only", throwsUnsupported(() -> map.getRooms().clear()));
    }

    // ================================================================
    static void testRoomManager() {
        System.out.println("\n=== RoomManager Tests ===");

        RoomManager rm = new RoomManager(new Map());
        check("nextRoomNumber starts at 101", rm.nextRoomNumber() == 101);

        Room lab = rm.addRoom("Lab", 101, 50, 20);
        Room storage = rm.addRoom("Storage", 102, 100, 5);
        check("addRoom adds two rooms", rm.getRooms().size() == 2);
        check("rooms are placed in different slots", !lab.getBounds().intersects(storage.getBounds()));
        check("nextRoomNumber is one above the highest", rm.nextRoomNumber() == 103);

        check("addRoom throws on duplicate room number", throwsIAE(() -> rm.addRoom("Dup", 101, 10, 10)));
        check("addRoom throws on invalid name", throwsIAE(() -> rm.addRoom("", 103, 10, 10)));
        check("failed adds leave 2 rooms", rm.getRooms().size() == 2);

        check("editRoom throws on number used by another room",
                throwsIAE(() -> rm.editRoom(lab, "Lab", 102, 50, 20)));
        rm.editRoom(lab, "New Lab", 101, 60, 30); // keeping its own number is fine
        check("editRoom updates the room", lab.getName().equals("New Lab") && lab.getItemCapacity() == 60);

        // moveItem
        lab.addItem(new Item("Chair", 20, "rolling"));
        rm.moveItem(lab, 0, storage, 5);
        check("moveItem reduces source count", lab.totalQuantity() == 15);
        check("moveItem increases destination count", storage.totalQuantity() == 5);
        rm.moveItem(lab, 0, storage, 15);
        check("moving all units removes the item from the source", lab.getItems().isEmpty());
        check("destination merges the moved units", storage.getItems().size() == 1 && storage.totalQuantity() == 20);

        check("moveItem throws on quantity 0", throwsIAE(() -> rm.moveItem(storage, 0, lab, 0)));
        check("moveItem throws on same room", throwsIAE(() -> rm.moveItem(storage, 0, storage, 1)));
        Room closet = rm.addRoom("Closet", 103, 3, 1);
        check("moveItem throws when destination would overflow", throwsIAE(() -> rm.moveItem(storage, 0, closet, 4)));
        check("failed move changes nothing", storage.totalQuantity() == 20 && closet.totalQuantity() == 0);

        rm.removeRoom(closet);
        check("removeRoom removes room", rm.getRooms().size() == 2 && rm.getMap().findRoom(103) == null);

        // Map capacity: 16 rooms maximum
        RoomManager full = new RoomManager(new Map());
        for (int i = 0; i < Map.MAX_ROOMS; i++) full.addRoom("R" + i, 200 + i, 10, 10);
        check("map holds " + Map.MAX_ROOMS + " rooms", full.getRooms().size() == Map.MAX_ROOMS);
        check("adding room 17 throws", throwsIAE(full::checkCanAddRoom));
    }

    // ================================================================
    static void testSupplyRequests() {
        System.out.println("\n=== Supply Request Tests ===");

        RoomManager rm = new RoomManager(new Map());
        Room classroom = rm.addRoom("Classroom", 101, 40, 30);
        Room storage = rm.addRoom("Storage", 100, 500, 0);
        Room closet = rm.addRoom("Closet", 102, 50, 1);
        storage.addItem(new Item("Chair", 30, "Plastic chair"));
        closet.addItem(new Item("Chair", 4, "Plastic chair"));

        SupplyRequest r1 = rm.submitRequest("student1", 101, " chair ", 10, "Exam day");
        check("submitRequest creates a PENDING request", r1.isPending() && r1.getId() == 1);
        check("request item name is trimmed", r1.getItemName().equals("chair"));
        check("request is stored on the map", rm.getMap().getRequests().size() == 1);
        check("pendingRequestCount counts it", rm.pendingRequestCount() == 1);

        check("request for a room not on the map throws",
                throwsIAE(() -> rm.submitRequest("student1", 999, "Chair", 1, "")));
        check("request with empty item throws", throwsIAE(() -> rm.submitRequest("student1", 101, "  ", 1, "")));
        check("request with quantity 0 throws", throwsIAE(() -> rm.submitRequest("student1", 101, "Chair", 0, "")));
        check("request with reason over 200 chars throws",
                throwsIAE(() -> rm.submitRequest("s", 101, "Chair", 1, "r".repeat(SupplyRequest.MAX_REASON + 1))));
        check("failed requests are not stored", rm.getMap().getRequests().size() == 1);

        // Only rooms with enough units (and not the requesting room) can supply it
        java.util.List<Room> sources = rm.possibleSources(r1);
        check("possibleSources lists only rooms with enough units", sources.size() == 1 && sources.get(0) == storage);

        check("fulfilling from a room without enough units throws", throwsIAE(() -> rm.fulfillRequest(r1, closet)));
        check("failed fulfill leaves request PENDING", r1.isPending() && closet.totalQuantity() == 4);

        rm.fulfillRequest(r1, storage);
        check("fulfillRequest marks it FULFILLED", r1.getStatus() == SupplyRequest.Status.FULFILLED);
        check("fulfillRequest moves the units", storage.totalQuantity() == 20 && classroom.totalQuantity() == 10);
        check("fulfilled request cannot be fulfilled again", throwsIAE(() -> rm.fulfillRequest(r1, storage)));

        SupplyRequest r2 = rm.submitRequest("student2", 101, "Projector", 1, "");
        check("request ids increase", r2.getId() == 2);
        check("no source for an item nobody has", rm.possibleSources(r2).isEmpty());
        rm.denyRequest(r2);
        check("denyRequest marks it DENIED", r2.getStatus() == SupplyRequest.Status.DENIED);
        check("denied request cannot be denied again", throwsIAE(() -> rm.denyRequest(r2)));
        check("no pending requests remain", rm.pendingRequestCount() == 0);

        // Capacity is still enforced when fulfilling
        SupplyRequest r3 = rm.submitRequest("student1", 101, "Chair", 20, "");
        rm.removeRoom(classroom);
        check("fulfilling for a removed room throws", throwsIAE(() -> rm.fulfillRequest(r3, storage)));
        check("storage unchanged after failed fulfill", storage.totalQuantity() == 20);
    }
}
