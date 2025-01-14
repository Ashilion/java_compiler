package fr.ensimag.deca.codegen.labels;

import fr.ensimag.ima.pseudocode.Label;

public class WhileLabelManager {
    private int condCount = 0;
    private int endCount = 0;

    public Label getCondLabel() {
        String name = "while_cond_" + condCount++;
        return new Label(name);
    }

    public Label getEndLabel() {
        String name = "while_end_" + endCount++;
        return new Label(name);
    }
}
