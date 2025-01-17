package fr.ensimag.deca.codegen.labels;

public class LabelManager {
    private final IfLabelManager ifLabels = new IfLabelManager();
    private final WhileLabelManager whileLabels = new WhileLabelManager();
    private final OpBoolLabelManager opBoolLabels = new OpBoolLabelManager();
    private final CastLabelManager castLabels = new CastLabelManager();

    public IfLabelManager getIfLabels() {
        return ifLabels;
    }

    public OpBoolLabelManager getOpBoolLabels() {
        return opBoolLabels;
    }

    public WhileLabelManager getWhileLabels() {
        return whileLabels;
    }

    public CastLabelManager getCastLabels() {
        return castLabels;
    }
}
