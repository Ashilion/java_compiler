package fr.ensimag.deca.codegen;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.BSR;

import java.util.HashSet;
import java.util.Set;

public class ErrorManager {

    private final Set<AbstractError> setUsedErrors;

    public ErrorManager() {
        this.setUsedErrors = new HashSet<>();
    }

    public void registerError(AbstractError error) {
        setUsedErrors.add(error);
    }

    public void generateAllErrors(DecacCompiler compiler) {
        if (compiler.getCompilerOptions().getNoCheck()) return;
        if (setUsedErrors.isEmpty()) return;

        if(!setUsedErrors.isEmpty()) {
            compiler.addComment("Execution errors");
            for (AbstractError error : setUsedErrors) {
                error.genCode(compiler);
            }
        }
    }

    public void addBOV(AbstractError error, DecacCompiler compiler) {
        if (compiler.getCompilerOptions().getNoCheck()) return;

        compiler.addInstruction(new BOV(error.getLabel(compiler)));
    }

    public void addBRA(AbstractError error, DecacCompiler compiler) {
        if (compiler.getCompilerOptions().getNoCheck()) return;

        compiler.addInstruction(new BRA(error.getLabel(compiler)));
    }

    public void addBEQ(AbstractError error, DecacCompiler compiler) {
        if (compiler.getCompilerOptions().getNoCheck()) return;

        compiler.addInstruction(new BEQ(error.getLabel(compiler)));
    }

    public void addBOV(AbstractError error, DecacCompiler compiler, int index) {
        if (compiler.getCompilerOptions().getNoCheck()) return;

        compiler.insertInstruction(new BOV(error.getLabel(compiler)), index);
    }
}
