package fr.ensimag.deca.codegen;

import fr.ensimag.deca.DecacCompiler;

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
        for (AbstractError error : setUsedErrors) {
            error.genCode(compiler);
        }
    }
}
