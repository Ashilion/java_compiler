package fr.ensimag.deca.codegen.labels;

public class LabelManager {
    IfLabelManager ifLabels = new IfLabelManager();
    WhileLabelManager whileLabels = new WhileLabelManager();
    OpBoolLabelManager opBoolLabels = new OpBoolLabelManager();

    public IfLabelManager getIfLabels() {
        return ifLabels;
    }

    public OpBoolLabelManager getOpBoolLabels() {
        return opBoolLabels;
    }

    public WhileLabelManager getWhileLabels() {
        return whileLabels;
    }
}
