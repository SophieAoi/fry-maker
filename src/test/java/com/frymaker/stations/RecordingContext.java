package com.frymaker.stations;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Test double: remembers popups and earnings instead of drawing them. */
final class RecordingContext implements StationContext {

    final List<String> popups = new ArrayList<>();
    int earned;

    @Override
    public void popup(String text, int x, int y, Color color) {
        popups.add(text);
    }

    @Override
    public void earn(int amount, int x, int y) {
        earned += amount;
    }

    String lastPopup() {
        return popups.isEmpty() ? null : popups.getLast();
    }
}
