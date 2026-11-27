import supplydistribution.*;

/**
 * Backend test suite for Group 5 — Room Supply Distribution System
 * Tests Item, Room, Map, RoomManager, ItemManager, MapFileIO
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

    public static void main(String[] args) {

        // ================================================================
        System.out.println("\n=== Item Tests ===");

        Item chair = new Item("Chair", 10, "Office chair");
        check("getName returns correct value", chair.getName().equals("Chair"));
        check("getQuantity returns correct value", chair.getQuantity() == 10);
        check("getDescription returns correct value", chair.getDescription().equals("Office chair"));
        check("toString includes name", chair.toString().contains("Chair"));

        // Edge: null name defaults to Unnamed
        Item nullName = new Item(null, 5, "desc");
        check("null name defaults to Unnamed", nullName.getName().equals("Unnamed"));

        // Edge: empty name defaults to Unnamed
        Item emptyName = new Item("", 5, "desc");
        check("empty name defaults to Unnamed", emptyName.getName().equals("Unnamed"));

        // Edge: name too long defaults to Unnamed
        String longName = "A".repeat(61);
        Item longNameItem = new Item(longName, 5, "desc");
        check("name over 60 chars defaults to Unnamed", longNameItem.getName().equals("Unnamed"));

        // Edge: negative quantity defaults to 0
        Item negQty = new Item("Table", -5, "desc");
        check("negative quantity defaults to 0", negQty.getQuantity() == 0);

        // Edge: quantity over MAX defaults to MAX
        Item maxQty = new Item("Table", 2_000_000, "desc");
        check("quantity over MAX defaults to MAX", maxQty.getQuantity() == Item.MAX_QUANTITY);

        // Edge: null description defaults to "No description"
        Item nullDesc = new Item("Pen", 1, null);
        check("null description defaults to No description", nullDesc.getDescription().equals("No description"));

        // withQuantity returns copy with new qty
        Item copy = chair.withQuantity(3);
        check("withQuantity returns new item with correct qty", copy.getQuantity() == 3);
        check("withQuantity original unchanged", chair.getQuantity() == 10);

        // equals
        Item chair2 = new Item("Chair", 10, "Office chair");
        check("equals same item returns true", chair.equals(chair2));
        check("equals different item returns false", !chair.equals(nullName));

        // ================================================================
        System.out.println("\n=== ItemManager Tests ===");

        ItemManager im = new ItemManager();
        Item desk = im.createItem("Desk", 5, "Wooden desk");
        check("createItem returns item (not null)", desk != null);
        check("createItem correct name", desk.getName().equals("Desk"));

        im.addItem(desk);
        check("addItem adds to list", im.getItems().size() == 1);

        // Add same name again — quantities should merge
        Item desk2 = new Item("desk", 3, "another desk"); // lowercase name
        im.addItem(desk2);
        check("addItem merges duplicate name (case-insensitive)", im.getItems().size() == 1);
        check("merged quantity is correct", im.getItems().get(0).getQuantity() == 8);

        // deleteItem
        Item pen = new Item("Pen", 2, "Blue pen");
        im.addItem(pen);
        check("addItem adds new item", im.getItems().size() == 2);
        im.deleteItem(pen);
        check("deleteItem removes item", im.getItems().size() == 1);

        // deleteItem non-existent (should just print error, not crash)
        im.deleteItem(pen); // already removed
        check("deleteItem non-existent does not crash", true);

        // ================================================================
        System.out.println("\n=== Room Tests ===");

        Room lab = new Room(101, "Lab", "Lab", 25, 20, 10, 20);
        check("getRoomNumber correct", lab.getRoomNumber() == 101);
        check("getName correct", lab.getName().equals("Lab"));
        check("getItemCap correct", lab.getItemCap() == 20);
        check("getCurrentItemCount starts at 0", lab.getCurrentItemCount() == 0);

        Item chairs = new Item("Chair", 5, "rolling");
        lab.addItem(chairs);
        check("addItem increases count", lab.getCurrentItemCount() == 5);

        // Add same item again — should merge
        Item moreChairs = new Item("Chair", 3, "rolling");
        lab.addItem(moreChairs);
        check("addItem merges duplicate items", lab.getCurrentItemCount() == 8);
        check("item list stays at 1 entry after merge", lab.getItems().size() == 1);

        // Try to exceed item capacity
        Item tooMany = new Item("Table", 15, "big table");
        boolean threw = false;
        try {
            lab.addItem(tooMany); // 8 + 15 = 23 > 20
        } catch (IllegalStateException e) {
            threw = true;
        }
        check("addItem throws when capacity exceeded", threw);
        check("count unchanged after failed add", lab.getCurrentItemCount() == 8);

        // removeItem by object
        Item chairRef = lab.getItems().get(0);
        lab.removeItem(chairRef);
        check("removeItem by object removes it", lab.getItems().size() == 0);
        check("count is 0 after removal", lab.getCurrentItemCount() == 0);

        // removeItem by name and qty
        lab.addItem(new Item("Pen", 10, "blue"));
        Item removed = lab.removeItem("pen", 4); // case-insensitive
        check("removeItem by name case-insensitive works", removed != null);
        check("removeItem partial qty leaves remainder", lab.getCurrentItemCount() == 6);

        // removeItem full qty removes entry
        lab.removeItem("Pen", 6);
        check("removeItem full qty removes item from list", lab.getItems().size() == 0);

        // removeItem non-existent throws
        boolean threwNotFound = false;
        try {
            lab.removeItem("Ghost", 1);
        } catch (IllegalArgumentException e) {
            threwNotFound = true;
        }
        check("removeItem non-existent throws IllegalArgumentException", threwNotFound);

        // Negative capacity in constructor throws
        boolean threwNegCap = false;
        try {
            Room bad = new Room(999, "Bad", "Lab", -1, 10, 0, 0);
        } catch (IllegalArgumentException e) {
            threwNegCap = true;
        }
        check("Room constructor throws on negative capacity", threwNegCap);

        // ================================================================
        System.out.println("\n=== Map Tests ===");

        Map map = new Map("Campus", 100, 100);
        check("Map name in toString", map.toString().contains("Campus"));
        check("Map starts with 0 rooms", map.getRoomList().size() == 0);

        // Invalid map dimensions
        boolean threwMapSize = false;
        try {
            Map small = new Map("Tiny", 5, 5); // below MIN_SIZE of 10
        } catch (IllegalArgumentException e) {
            threwMapSize = true;
        }
        check("Map throws on dimensions below minimum", threwMapSize);

        // ================================================================
        System.out.println("\n=== RoomManager Tests ===");

        Map campus = new Map("Campus", 200, 200);
        RoomManager rm = new RoomManager(campus);

        Room r1 = new Room(101, "Lab", "Lab", 20, 50, 10, 10);
        Room r2 = new Room(102, "Storage", "Storage", 5, 100, 50, 50);
        rm.addRoom(r1);
        rm.addRoom(r2);
        check("addRoom adds two rooms", campus.getRoomList().size() == 2);

        // Duplicate room number throws
        boolean threwDupe = false;
        try {
            Room r3 = new Room(101, "Duplicate", "Lab", 10, 10, 20, 20);
            rm.addRoom(r3);
        } catch (IllegalArgumentException e) {
            threwDupe = true;
        }
        check("addRoom throws on duplicate room number", threwDupe);

        // Room outside map boundaries throws
        boolean threwBounds = false;
        try {
            Room outside = new Room(103, "Outside", "Lab", 10, 10, 300, 300);
            rm.addRoom(outside);
        } catch (IllegalArgumentException e) {
            threwBounds = true;
        }
        check("addRoom throws when room is outside map bounds", threwBounds);

        // removeRoom
        rm.removeRoom(r2);
        check("removeRoom removes room", campus.getRoomList().size() == 1);

        // moveItem
        r1.addItem(new Item("Chair", 20, "rolling"));
        Room r4 = new Room(104, "Office", "Office", 10, 50, 30, 30);
        rm.addRoom(r4);
        rm.moveItem(new Item("Chair", 20, "rolling"), 5, r1, r4);
        check("moveItem reduces source count", r1.getCurrentItemCount() == 15);
        check("moveItem increases destination count", r4.getCurrentItemCount() == 5);

        // moveItem 0 quantity throws
        boolean threwZeroMove = false;
        try {
            rm.moveItem(new Item("Chair", 20, "rolling"), 0, r1, r4);
        } catch (IllegalArgumentException e) {
            threwZeroMove = true;
        }
        check("moveItem throws on quantity 0", threwZeroMove);

        // moveItem exceeds destination capacity throws
        boolean threwDestFull = false;
        try {
            rm.moveItem(new Item("Chair", 20, "rolling"), 50, r1, r4); // r4 cap is 50, already has 5
        } catch (IllegalStateException e) {
            threwDestFull = true;
        }
        check("moveItem throws when destination would overflow", threwDestFull);

        // editRoom
        rm.editRoom(r1, "New Lab", "Research", 30, 60);
        check("editRoom updates name", r1.getName().equals("New Lab"));
        check("editRoom updates type", r1.getType().equals("Research"));
        check("editRoom updates personCap", r1.getPersonCap() == 30);

        // editRoom capacity smaller than current items throws
        boolean threwEditCap = false;
        try {
            rm.editRoom(r1, "Lab", "Lab", 10, 1); // r1 has 15 items
        } catch (IllegalArgumentException e) {
            threwEditCap = true;
        }
        check("editRoom throws when new itemCap < current item count", threwEditCap);

        // ================================================================
        System.out.println("\n=== Summary ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
    }
}
