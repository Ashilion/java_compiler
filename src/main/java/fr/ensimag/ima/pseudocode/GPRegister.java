package fr.ensimag.ima.pseudocode;

/**
 * General Purpose Register operand (R0, R1, ... R15).
 * 
 * @author Ensimag
 * @date 01/01/2025
 */
public class GPRegister extends Register {
    /**
     * @return the number of the register, e.g. 12 for R12.
     */
    public int getNumber() {
        return number;
    }

    private int number;

    private boolean isUsedBool;
    public boolean isUsed() {
        return isUsedBool;
    }
    public void setIsUsed(boolean bool) {
        isUsedBool=bool;
    }


    public GPRegister(String name, int number) {
        super(name);
        this.number = number;
        this.isUsedBool = false;
    }
}
