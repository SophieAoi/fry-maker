package com.frymaker.customers;

/** The result of handing a box to the front customer. {@code payment} is 0 unless the order was right. */
public record ServeOutcome(Customer customer, ServeResult result, int payment) {}
