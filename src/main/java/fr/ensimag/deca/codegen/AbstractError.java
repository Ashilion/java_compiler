package fr.ensimag.deca.codegen;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.ERROR;
import fr.ensimag.ima.pseudocode.instructions.WNL;
import fr.ensimag.ima.pseudocode.instructions.WSTR;

public abstract class AbstractError {
    private final Label label;

    protected AbstractError(String labelName) {
        this.label = new Label(labelName);
    }

    /*
    Quand on va get le label pour le placer dans un BOV, cela va considérer l'erreur comme utilisé et on l'ajoutera a la fin du code
     */
    public Label getLabel(DecacCompiler compiler) {
        compiler.getErrorManager().registerError(this);
        return label;
    }

    protected abstract String getErrorMessage();

    public void genCode(DecacCompiler compiler) {
        compiler.addLabel(label);
        compiler.addInstruction(new WSTR("Error: " + getErrorMessage()));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());
    }
}
