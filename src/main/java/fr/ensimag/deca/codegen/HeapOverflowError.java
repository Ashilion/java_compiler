package fr.ensimag.deca.codegen;

public class HeapOverflowError extends AbstractError {
    private static final HeapOverflowError instance = new HeapOverflowError();

    private HeapOverflowError() {
        super("heap_overflow_error");
    }

    public static HeapOverflowError getInstance() {
        return instance;
    }

    @Override
    protected String getErrorMessage() {
        return "Heap overflow error";
    }
}
