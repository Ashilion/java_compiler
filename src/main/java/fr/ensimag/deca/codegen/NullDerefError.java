package fr.ensimag.deca.codegen;

public class NullDerefError extends AbstractError {
    public static final NullDerefError instance = new NullDerefError();

    private NullDerefError() {
        super("null_deref_error");
    }

    public static NullDerefError getInstance() {
        return instance;
    }

    @Override
    protected String getErrorMessage() {
        return "dereferencement de null";
    }
}
