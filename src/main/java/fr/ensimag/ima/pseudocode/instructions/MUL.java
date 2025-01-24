package fr.ensimag.ima.pseudocode.instructions;

import fr.ensimag.ima.pseudocode.BinaryInstructionDValToReg;
import fr.ensimag.ima.pseudocode.DVal;
import fr.ensimag.ima.pseudocode.GPRegister;

/**
 * @author Ensimag
 * @date 01/01/2025
 */
public class MUL extends BinaryInstructionDValToReg {
    public static final int BASE_COST = 20;

    public MUL(DVal op1, GPRegister op2) {
        super(op1, op2);
    }
}
