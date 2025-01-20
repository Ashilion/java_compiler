package fr.ensimag.deca.codegen.labels;

import fr.ensimag.ima.pseudocode.Label;

public class CastLabelManager {
    private int castCount = 0;

    public Label getCastStart() {
        String name = "cast_loop_start_" + ++castCount;
        return new Label(name);
    }

    public Label getCastValid() {
        String name = "cast_valid_" + castCount;
        return new Label(name);
    }
}
