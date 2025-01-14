package fr.ensimag.deca.codegen.labels;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.Label;

public class IfLabelManager {
    private int elseCount = 0;
    private int endCount = 0;

    public Label getElseLabel() {
        String name = "if_elsebranch_" + elseCount++;

        return new Label(name);
    }

    public Label getEndLabel() {
        String name = "if_end_" + endCount++;
        return new Label(name);
    }
}
