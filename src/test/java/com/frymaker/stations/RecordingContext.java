package com.frymaker.stations;

import com.frymaker.audio.Sfx;
import com.frymaker.customers.ServeOutcome;
import com.frymaker.ui.Effect;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Test double: remembers popups, sounds, effects and serve outcomes instead of playing them. */
final class RecordingContext implements StationContext {

    final List<String> popups = new ArrayList<>();
    final List<ServeOutcome> outcomes = new ArrayList<>();
    final List<Sfx> sounds = new ArrayList<>();
    final List<Effect> effects = new ArrayList<>();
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

    @Override
    public void play(Sfx sfx) {
        sounds.add(sfx);
    }

    @Override
    public void effect(Effect effect, int x, int y) {
        effects.add(effect);
    }

    String lastPopup() {
        return popups.isEmpty() ? null : popups.getLast();
    }
}
