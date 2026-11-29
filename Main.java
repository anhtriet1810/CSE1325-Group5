import supplydistribution.*;

/**
 * Application entry. Default path launches the Swing UI.
 * Pass {@code --demo} for a short backend console smoke check (RoomManager / ItemManager).
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            runBackendDemo();
            return;
        }
        UserInterface.UserInterfaceAppears();
    }

    /** Optional console demo of backend helpers; not used by the GUI. */
    private static void runBackendDemo() {
        RoomManager roomMgr = new RoomManager(new Map());

        Room lab = roomMgr.addRoom("Hardware Lab", 101, 20, 25);
        Room storage = roomMgr.addRoom("Storage Closet", 102, 50, 2);
        lab.addItem(new Item("Rolling Chair", 15, "Office chairs"));

        System.out.println("Lab items before transfer: " + lab.getTotalQuantity());
        roomMgr.moveItem(lab, 0, storage, 5);
        System.out.println("Lab items after transfer: " + lab.getTotalQuantity());
        System.out.println("Storage items after transfer: " + storage.getTotalQuantity());
        System.out.println(roomMgr.getMap());
    }
}
