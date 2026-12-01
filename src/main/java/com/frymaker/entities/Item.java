package com.frymaker.entities;

/**
 * Anything the player can carry. Items are immutable: "salting" fries produces a new
 * {@link CookedFries} value rather than changing the old one.
 *
 * The sealed hierarchy lets stations use exhaustive {@code switch} / {@code instanceof}
 * checks, and the compiler flags every place to update when a new item is added.
 *
 * <pre>
 * Potato --chop x3--> CutFries --fryer--> CookedFries(doneness) --salt--> CookedFries(salted)
 *                                         CookedFries --box--> FryBox(size, doneness, salted)
 * </pre>
 */
public sealed interface Item permits Potato, CutFries, CookedFries, FryBox {

    /** Short human-readable name, shown in the "Holding:" bar. */
    String describe();
}
