package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.Divide;
import fr.ensimag.deca.tree.KnownValue;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.OPP;
import fr.ensimag.ima.pseudocode.instructions.SHR;


public class DivByPow2CodeOptim extends OpArithCodeOptim {
    private int knownValue;
    private boolean isNegative;

    /*
     * Coût normal d'une division entre une sous-expression x inconnue à la
     * compilation et n une valeur connue (x / n).
     * Le code est le suivant:
     * ; Générer la sous-expression x dans Rm
     * ; MUL #n, Rm
     *
     * Donc 20 cycles pour le MUL et 2 pour le #n
     */
    private static final int DFT_COST = 22;

    public DivByPow2CodeOptim(Divide node, DecacCompiler compiler) {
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

        /* Si le noeud inconnu n'est pas entier, impossible d'optimiser */
        if (!getUnknownChild().getType().isInt()) return false;

        /* Si la valeur connue est celle de gauche, impossible d'optimiser */
        if (known == getOpArithNode().getLeftOperand()) return false;

        if (known.isFloat()) {
            /* On regarde si le float représente un entier */
            float tmp = (float) known.getValue();

            /* On essaie de convertir, si c'est impossible on ne peut pas optimiser */
            if (tmp == (int) tmp) knownValue = (int) tmp;
            else return false;
        } else knownValue = (int) known.getValue();

        /* Si n n'est pas une puissance de 2, on ne peut rien faire */
        if (Integer.bitCount(knownValue) != 1) return false;

        /* Si n est négatif on fait comme s'il était positif puis on inverse le
         * signe du résultat
         */
        int additional_cost = 0;
        if (knownValue < 0) {
            isNegative = true;
            knownValue = -knownValue;
            additional_cost = 2;    // Pour le OPP qui coûte 2 cycles
        }

        int msb = Integer.SIZE - Integer.numberOfLeadingZeros(knownValue) - 1;
        cycleCost = 2 * msb + additional_cost;

        return cycleCost < 42;
    }

    @Override
    public boolean perform(DecacCompiler compiler) {
        if (!canOptimize()) return false;

        compiler.addComment(
                "début de l'optimisation DIV BY POW2 pour x / " + knownValue
        );

        /* On génère le code pour la sous-expression inconnue */
        getOpArithNode().codeGenChild(getUnknownChild(), compiler);

        /* On travaille directement sur le résultat -> donc peek et pas pop */
        GPRegister xReg = compiler.getRegisterManager().peekRegister();

        int n = knownValue;
        while (n > 1) {
            compiler.addInstruction(new SHR(xReg));
            n >>= 1;
        }

        /* Changement du signe si nécessaire */
        if (this.isNegative) compiler.addInstruction(new OPP(xReg, xReg));
        compiler.addComment("fin de l'optimisation DIV BY POW2 pour x / " + knownValue);

        return true;
    }
}
