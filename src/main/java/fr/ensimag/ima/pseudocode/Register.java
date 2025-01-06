package fr.ensimag.ima.pseudocode;

/**
 * Register operand (including special registers like SP).
 * 
 * @author Ensimag
 * @date 01/01/2025
 */
public class Register extends DVal {
    private String name;
    protected Register(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }

    /**
     * Global Base register
     */
    public static final Register GB = new Register("GB");
    /**
     * Local Base register
     */
    public static final Register LB = new Register("LB");
    /**
     * Stack Pointer
     */
    public static final Register SP = new Register("SP");
    /**
     * General Purpose Registers. Array is private because Java arrays cannot be
     * made immutable, use getR(i) to access it.
     */
    private static GPRegister[] R = initRegisters();
    /**
     * General Purpose Registers
     */
    public static GPRegister getR(int i) {
        return R[i];
    }
    /**
     * Convenience shortcut for R[0]
     */
    public static final GPRegister R0 = R[0];
    /**
     * Convenience shortcut for R[1]
     */
    public static final GPRegister R1 = R[1];

    public static void setup(int nbrRegistres){
        R = initRegisters(nbrRegistres);
    }

    static private GPRegister[] initRegisters() {
        GPRegister [] res = new GPRegister[16];
        for (int i = 0; i <= 15; i++) {
            res[i] = new GPRegister("R" + i, i);
        }
        return res;
    }
    static private GPRegister[] initRegisters(int nbrRegistre) {
        GPRegister [] res = new GPRegister[nbrRegistre];
        for (int i = 0; i <= nbrRegistre-1; i++) {
            res[i] = new GPRegister("R" + i, i);
        }
        return res;
    }

    public GPRegister getRegister() {
        for (GPRegister reg : R) {
            if(!reg.isUsed()){
                reg.setIsUsed(true);
                return reg;
            }
        }
        // soit on retourne NULL
        return null;
        // soit on push nous meme et on retourne le registre
//        GPRegister R2 = getR(2);
//        R2.setIsUsed(true); // inutile normalement
//        return R2;
        // ou alors on trouve nous meme le plus ancien et on le push
    }
}
