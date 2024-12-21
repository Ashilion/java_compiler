package fr.ensimag.deca.codegen;

import fr.ensimag.deca.DecacCompiler;

import java.util.HashSet;
import java.util.Set;

public class ErrorRegister {
    private static final ErrorRegister instance = new ErrorRegister();
    private final Set<AbstractError> setUsedErrors;

    private ErrorRegister() {
        this.setUsedErrors = new HashSet<>();
    }

    public static ErrorRegister getInstance() {
        return instance;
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
