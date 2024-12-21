package fr.ensimag.deca.codegen;

public class IoError extends AbstractError {
    private static final IoError instance = new IoError();

    private IoError() {
        super("io_error");
    }

    public static IoError getInstance() {
        return instance;
    }

    @Override
    protected String getErrorMessage() {
        return "Error : Input/Output error";
    }
}
