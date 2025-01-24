package fr.ensimag.ima.pseudocode;

import java.io.PrintStream;

/**
 * IMA instruction.
 *
 * @author Ensimag
 * @date 01/01/2025
 */
public abstract class Instruction {
    /*
     * Cout de l'instruction sans prendre en compte les éventuels arguments.
     * Pour les instructions ou ce coût peut changer (par exemple Bcc), on
     * met le coût le + haut (pour Bcc on met donc 5 et pas 4).
     */
    public static final int BASE_COST = 0;

    String getName() {
        return this.getClass().getSimpleName();
    }
    abstract void displayOperands(PrintStream s);
    void display(PrintStream s) {
        s.print(getName());
        displayOperands(s);
    }
}
