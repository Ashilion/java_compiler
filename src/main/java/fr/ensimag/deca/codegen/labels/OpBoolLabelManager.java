package fr.ensimag.deca.codegen.labels;

import fr.ensimag.ima.pseudocode.Label;

public class OpBoolLabelManager {
    private int trueCount = 0;
    private int falseCount = 0;
    private int endCount = 0;

    public Label getTrueLabel() {
        String name = "load_true_" + trueCount++;
        return new Label(name);
    }

    public Label getFalseLabel() {
        String name = "load_false_" + falseCount++;
        return new Label(name);
    }

    public Label getEndLabel() {
        String name = "op_bool_end_" + endCount++;
        return new Label(name);
    }
}
