package com.frymaker.stations;

import com.frymaker.customers.ServeOutcome;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Test double: remembers popups and serve outcomes instead of drawing them. */
final class RecordingContext implements StationContext {

    final List<String> popups = new ArrayList<>();
    final List<ServeOutcome> outcomes = new ArrayList<>();
    int earned;

    @Override
    public void popup(String text, int x, int y, Color color) {
        popups.add(text);
    }

    @Override
    public void served(ServeOutcome outcome) {
        outcomes.add(outcome);
        earned += outcome.payment();
    }

    String lastPopup() {
        return popups.isEmpty() ? null : popups.getLast();
    }
}
