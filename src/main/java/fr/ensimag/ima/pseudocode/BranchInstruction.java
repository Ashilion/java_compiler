package fr.ensimag.ima.pseudocode;

/**
 *
 * @author Ensimag
 * @date 01/01/2025
 */
public class BranchInstruction extends UnaryInstruction {
    public static final int BASE_COST = 5;
    public BranchInstruction(Label op) {
        super(op);
    }

}
