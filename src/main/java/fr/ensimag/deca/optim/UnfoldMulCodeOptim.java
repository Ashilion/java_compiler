package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.KnownValue;
import fr.ensimag.deca.tree.Multiply;
import fr.ensimag.ima.pseudocode.DVal;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateFloat;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.instructions.ADD;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.OPP;

public class UnfoldMulCodeOptim extends OpArithCodeOptim {
    private int knownValue;
    private boolean isPowerOf2;
    private boolean isNegative;
    private boolean isFloat = false;

    /*
     * Coût normal d'une multiplication entre une valeur n
     * connue et une sous-expression x inconnue à la compilation.
     * Le code est le suivant:
     * ; Générer la sous-expression x dans Rm
     * ; MUL #n, Rm
     *
     * Donc 20 cycles pour le MUL et 2 pour le #n
     */
    private static final int DFT_COST = 22;

    protected UnfoldMulCodeOptim(Multiply node, DecacCompiler compiler) {
        super(node, compiler);

        /* Pour calculer le coût */
        canOptimize();
    }

    @Override
    public boolean canOptimize() {
        /* Activée avec -O2 minimum */
        if (compiler.getCompilerOptions().getOptimLevel() < 2) return false;

        KnownValue<?> known = (KnownValue<?>) getKnownChild();

        /* Aucun des deux noeuds fils n'est connu, impossible d'optimiser */
        if (getKnownChild() == null) return false;

        /* Si c'est un float, on regarde si c'est également un int */;
        if (known.isFloat()) {
            float tmp = (float) known.getValue();
            isFloat = true;

            /* On essaie de convertir, si c'est impossible on ne peut pas optimiser */
            if (tmp == (int) tmp) knownValue = (int) tmp;
            else return false;
        } else knownValue = (int) known.getValue();

        /*
         * Les calculs des couts sont expliqués dans la documentation de l'extension,
         * section [ToDo: mettre le numéro de la section finale]
         */

        /* Si n est négatif on fait comme s'il était positif puis on inverse le
         * signe du résultat
         */
        int additional_cost = 0;
        if (knownValue < 0) {
            isNegative = true;
            knownValue = -knownValue;
            additional_cost = 2;    // Pour le OPP qui coûte 2 cycles
        }

        int w = Integer.bitCount(knownValue);
        int msb = Integer.SIZE - Integer.numberOfLeadingZeros(knownValue) - 1;
        this.isPowerOf2 = w == 1;

        /* Si c'est une puissance de 2: msb SHL */
        if (this.isPowerOf2) cycleCost = 2 * msb + additional_cost;
        else {
            /* Sinon cela dépend de si un registre est disponible ou non */
            additional_cost += compiler.getRegisterManager().countAvailableRegisters() > 1 ? 0 : 6;
            cycleCost = 2 * (w + msb + 1) + additional_cost;
        }

        return cycleCost < DFT_COST;
    }

    @Override
    public boolean perform(DecacCompiler compiler) {
        if (!canOptimize()) return false;

        compiler.addComment(
                "début de l'optimisation MUL to ADDs pour x * " + knownValue
        );

        GPRegister resReg = null;
        if (!this.isPowerOf2) {
            resReg = compiler.getRegisterManager().getAvailableRegister();

            DVal zero;
            if (isFloat) zero = new ImmediateFloat(0f);
            else zero = new ImmediateInteger(0);

            compiler.addInstruction(new LOAD(zero, resReg), "res = 0");
        }

        /* On génère le code pour la sous-expression inconnue */
        getOpArithNode().codeGenChild(getUnknownChild(), compiler);

        /*
         * Il ne faut pas pop si c'est une puissance de 2.
         * En effet, on travaille directement sur le registre contenant
         * la valeur de x dans ce cas là.
         */
        GPRegister xReg;
        if (this.isPowerOf2) xReg = compiler.getRegisterManager().peekRegister();
        else xReg = compiler.getRegisterManager().popRegister();

        /* Pour les commentaires seulement */
        int i = 1;
        String xVal = "x";

        /* On fast-exp x jusqu'au premier bit à 1 */
        int n = knownValue;
        while ((n & 1) == 0) {
            i <<= 1;
            xVal = i + "x";
            /*
             * On utilise des ADD plutot que des SHL pour la compatibilité avec les float.
             * Les deux ont de toute manière le même coût.
             */
            compiler.addInstruction(new ADD(xReg, xReg), "x = " + xVal);
            n >>= 1;
        }

        /* Si c'est une puissance de 2, plus rien à faire */
        if (this.isPowerOf2) {
            /* On change le signe si nécessaire */
            if (this.isNegative) compiler.addInstruction(new OPP(xReg, xReg));
            compiler.addComment("fin de l'optimisation MUL to ADDs pour x * " + knownValue);
            return true;
        }

        /* Coeur de l'algorithme */
        while (n > 0) {
            if ((n & 1) == 1) {
                compiler.addInstruction(new ADD(xReg, resReg), "res += " + xVal);
            }

            i <<= 1;
            xVal = i + "x";
            compiler.addInstruction(new ADD(xReg, xReg), "x = " + xVal);
            n >>= 1;
        }

        /* Changement du signe si nécessaire */
        if (this.isNegative) compiler.addInstruction(new OPP(resReg, resReg));
        compiler.addComment("fin de l'optimisation MUL to ADDs pour x * " + knownValue);

        /* On libère le registre utilisé si nécessaire */
        compiler.getRegisterManager().switchPoppedRegisters();

        return true;
    }
}
