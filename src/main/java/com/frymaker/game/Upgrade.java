package com.frymaker.game;

/** Things to buy in the shop between days. Each can be bought once. */
public enum Upgrade {
    SHARP_KNIFE("Sharp knife", "Chop potatoes in 2 clicks", 15),
    TIP_JAR("Tip jar", "Tips go up to $3", 20),
    HOT_OIL("Hotter oil", "Fries cook 25% faster", 25),
    COMFY_LINE("Comfy line", "Customers wait 25% longer", 30),
    KETCHUP("Ketchup", "New menu item! Orders with it pay +$1", 35);

    private final String title;
    private final String description;
    private final int price;

    Upgrade(String title, String description, int price) {
        this.title = title;
        this.description = description;
        this.price = price;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public int price() {
        return price;
    }
}
