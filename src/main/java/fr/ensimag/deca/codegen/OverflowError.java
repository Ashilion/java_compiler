package fr.ensimag.deca.codegen;

public class OverflowError extends AbstractError {
    private static final OverflowError instance = new OverflowError();

    private OverflowError() {
        super("overflow_error");
    }

    public static OverflowError getInstance() {
        return instance;
    }

    @Override
    protected String getErrorMessage() {
        return "Error : Number overflow error";
    }
}
