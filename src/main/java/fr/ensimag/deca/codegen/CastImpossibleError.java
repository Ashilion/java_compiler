package fr.ensimag.deca.codegen;

public class CastImpossibleError extends AbstractError {
    private static final CastImpossibleError instance = new CastImpossibleError();

    private CastImpossibleError() {
        super("cast_impossible");
    }

    public static CastImpossibleError getInstance() {
        return instance;
    }

    @Override
    protected String getErrorMessage() {
        return "Error while trying to perform cast";
    }
}
