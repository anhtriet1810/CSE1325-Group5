import supplydistribution.*;

/**
 * Application entry. Default path launches the Swing UI.
 * Pass {@code --demo} for a short console run of the model classes (no GUI).
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            runModelDemo();
            return;
        }
        UserInterface.UserInterfaceAppears();
    }

    /** Console demo of the same RoomManager / Room / Item classes the GUI uses. */
    private static void runModelDemo() {
        RoomManager manager = new RoomManager(new Map());
        Room lab = manager.addRoom("Hardware Lab", 101, 20, 25);
        Room storage = manager.addRoom("Storage Closet", 102, 50, 2);

        lab.addItem(new Item("Rolling Chair", 15, "Office chairs"));

        System.out.println(manager.getMap());
        System.out.println("Lab items before transfer: " + lab.totalQuantity());
        manager.moveItem(lab, lab.indexOf("Rolling Chair"), storage, 5);
        System.out.println("Lab items after transfer: " + lab.totalQuantity());
        System.out.println("Storage items after transfer: " + storage.totalQuantity());
    }
}
