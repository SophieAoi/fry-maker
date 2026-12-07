package com.frymaker.customers;

/** How a customer reacts to the box they're handed. */
public enum ServeResult {
    PERFECT("Yum!"),
    SOGGY("Soggy!"),
    BURNT("Burnt!"),
    WRONG_SIZE("Wrong size!"),
    WANTED_SALT("No salt?!"),
    NO_SALT_WANTED("Too salty!"),
    WANTED_KETCHUP("Ketchup?!"),
    NO_KETCHUP_WANTED("No ketchup!");

    private final String reaction;

    ServeResult(String reaction) {
        this.reaction = reaction;
    }

    /** What the customer says, shown as a popup above them. */
    public String reaction() {
        return reaction;
    }

    public boolean isSuccess() {
        return this == PERFECT;
    }
}
