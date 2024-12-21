package fr.ensimag.deca.codegen;

public class DivisionByZeroError extends AbstractError {
    private static final DivisionByZeroError instance = new DivisionByZeroError();

    private DivisionByZeroError() {
        super("div_by_zero");
    }

    public static DivisionByZeroError getInstance() {
        return instance;
    }

    @Override
    protected String getErrorMessage() {
        return "Error : Division by zero";
    }
}
