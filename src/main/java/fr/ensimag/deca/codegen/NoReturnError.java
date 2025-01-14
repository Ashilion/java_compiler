package fr.ensimag.deca.codegen;

public class NoReturnError extends AbstractError {
    private static final NoReturnError instance = new NoReturnError();

    private NoReturnError() {
        super("no_return_error");
    }

    public static NoReturnError getInstance() {
        return instance;
    }

    @Override
    protected String getErrorMessage() {
        return "Non void method ended without return";
    }
}
