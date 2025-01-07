package fr.ensimag.deca.codegen;

public class CastError extends AbstractError {
    private static final CastError instance = new CastError();
    private CastError() {
        super("cast_error");
    }

    public static CastError getInstance() {
        return instance;
    }

    @Override
    protected String getErrorMessage() {
        return "Cast error occured";
    }
}
