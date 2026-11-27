import supplydistribution.*;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Tests MapFileIO save/load round-trip using the actual API (RoomView-based)
 */
public class TestFileIO {

    static int passed = 0;
    static int failed = 0;

    static void check(String name, boolean cond) {
        if (cond) { System.out.println("  PASS: " + name); passed++; }
        else       { System.out.println("  FAIL: " + name); failed++; }
    }

    public static void main(String[] args) throws Exception {

        System.out.println("\n=== MapFileIO Round-Trip Tests ===");

        // Build RoomView list (the format MapFileIO actually works with)
        RoomView r1 = new RoomView("Science Lab", 101, 50, 30, 10, 10);
        r1.addItem(new Item("Microscope", 10, "High-power optical"));
        r1.addItem(new Item("Beaker", 25, "Glass 500ml"));

        RoomView r2 = new RoomView("Main Storage", 102, 200, 5, 100, 100);
        r2.addItem(new Item("Chair", 50, "Rolling office chair"));

        List<RoomView> rooms = new java.util.ArrayList<>();
        rooms.add(r1);
        rooms.add(r2);

        // Save
        Path savePath = Paths.get("/tmp/group5repo/test-save.txt");
        MapFileIO.save(savePath, rooms);
        check("save creates file", savePath.toFile().exists());

        // Load
        List<RoomView> loaded = MapFileIO.load(savePath);
        check("load returns non-null list", loaded != null);
        check("room count round-trips", loaded.size() == 2);

        // Find rooms by number
        RoomView loadedLab = null, loadedStore = null;
        for (RoomView rv : loaded) {
            if (rv.getNumber() == 101) loadedLab = rv;
            if (rv.getNumber() == 102) loadedStore = rv;
        }

        check("room 101 found", loadedLab != null);
        check("room 101 name round-trips", loadedLab != null && "Science Lab".equals(loadedLab.getName()));
        check("room 101 itemCapacity round-trips", loadedLab != null && loadedLab.getItemCapacity() == 50);
        check("room 101 personCapacity round-trips", loadedLab != null && loadedLab.getPersonCapacity() == 30);
        check("room 101 x round-trips", loadedLab != null && loadedLab.getX() == 10);
        check("room 101 y round-trips", loadedLab != null && loadedLab.getY() == 10);

        check("room 101 has 2 items", loadedLab != null && loadedLab.getItems().size() == 2);
        boolean hasMicroscope = false, hasBeaker = false;
        if (loadedLab != null) {
            for (Item item : loadedLab.getItems()) {
                if ("Microscope".equals(item.getName()) && item.getQuantity() == 10) hasMicroscope = true;
                if ("Beaker".equals(item.getName()) && item.getQuantity() == 25) hasBeaker = true;
            }
        }
        check("Microscope round-trips with correct qty", hasMicroscope);
        check("Beaker round-trips with correct qty", hasBeaker);

        check("room 102 found", loadedStore != null);
        check("room 102 name round-trips", loadedStore != null && "Main Storage".equals(loadedStore.getName()));
        check("room 102 has 1 item", loadedStore != null && loadedStore.getItems().size() == 1);
        boolean hasChair = loadedStore != null &&
                !loadedStore.getItems().isEmpty() &&
                "Chair".equals(loadedStore.getItems().get(0).getName()) &&
                loadedStore.getItems().get(0).getQuantity() == 50;
        check("Chair round-trips with correct qty", hasChair);

        // Test item with & and spaces in name/description
        RoomView r3 = new RoomView("Room With Spaces", 201, 20, 10, 5, 5);
        r3.addItem(new Item("Item & More", 3, "Desc with & chars"));
        List<RoomView> rooms2 = new java.util.ArrayList<>();
        rooms2.add(r3);
        Path savePath2 = Paths.get("/tmp/group5repo/test-special.txt");
        MapFileIO.save(savePath2, rooms2);
        List<RoomView> loaded2 = MapFileIO.load(savePath2);
        check("special chars save/load works", loaded2 != null && !loaded2.isEmpty());
        if (loaded2 != null && !loaded2.isEmpty()) {
            RoomView lr = loaded2.get(0);
            check("room name with spaces round-trips", "Room With Spaces".equals(lr.getName()));
            check("item name with & round-trips",
                !lr.getItems().isEmpty() && "Item & More".equals(lr.getItems().get(0).getName()));
        }

        // Test loading an existing saved map from the repo
        Path existingMap = Paths.get("/tmp/group5repo/Saved Maps/test-map.txt");
        if (existingMap.toFile().exists()) {
            List<RoomView> repoMap = MapFileIO.load(existingMap);
            check("existing test-map.txt loads without error", repoMap != null);
            check("existing test-map.txt has at least 1 room", repoMap != null && !repoMap.isEmpty());
            System.out.println("    (test-map.txt has " + (repoMap != null ? repoMap.size() : 0) + " rooms)");
        } else {
            System.out.println("  SKIP: test-map.txt not found in Saved Maps/");
        }

        System.out.println("\n=== Summary ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
    }
}
