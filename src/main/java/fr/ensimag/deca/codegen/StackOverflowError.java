package fr.ensimag.deca.codegen;

public class StackOverflowError extends AbstractError {
    private static final StackOverflowError instance = new StackOverflowError();

    private StackOverflowError() {
        super("stack_overflow_error");
    }

    public static StackOverflowError getInstance() {
        return instance;
    }

    @Override
    protected String getErrorMessage() {
        return "Error : Stack overflow error";
    }
}