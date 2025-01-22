package fr.ensimag.ima.pseudocode.instructions;

import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.UnaryInstructionToReg;

/**
 *
 * @author Ensimag
 * @date 01/01/2025
 */
public class SOV extends UnaryInstructionToReg {
    public static final int BASE_COST = 3;

    public SOV(GPRegister op) {
        super(op);
    }

}
