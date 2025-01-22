package fr.ensimag.ima.pseudocode.instructions;

import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.UnaryInstruction;

/**
 * @author Ensimag
 * @date 01/01/2025
 */
public class PEA extends UnaryInstruction {
    public static final int BASE_COST = 4;

    public PEA(DAddr operand) {
        super(operand);
    }

}
