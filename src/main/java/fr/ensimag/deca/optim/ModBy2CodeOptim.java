package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.KnownValue;
import fr.ensimag.deca.tree.Modulo;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.*;

public class ModBy2CodeOptim extends OpArithCodeOptim {
    /* 40 cycles pour le REM et 2 pour le #2 */
    private static final int DFT_COST = 42;

    public ModBy2CodeOptim(Modulo node, DecacCompiler compiler) {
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

        /* Si la valeur connue est celle de gauche, impossible d'optimiser */
        if (known == getOpArithNode().getLeftOperand()) return false;

        /* Forcément un int, sinon ContextualError aurait été levée + tôt */
        int knownValue = (int) known.getValue();

        // ToDo: pour les puissances de 2
        /* On vérifie que n = 2 */
        if (knownValue != 2) return false;

        int additionnalCost = 0;
        if (compiler.getRegisterManager().countAvailableRegisters() < 1) {
            /* Si on doit empiler / dépiler un registre */
            additionnalCost = PUSH.BASE_COST + POP.BASE_COST;
        }

        /* cycleCost < DFT_COST toujours vraie */
        cycleCost = SHR.BASE_COST + SHL.BASE_COST + CMP.BASE_COST + SEQ.BASE_COST + additionnalCost;

        return true;
    }

    @Override
    public boolean perform(DecacCompiler compiler) {
        if (!canOptimize()) return false;

        compiler.addComment(
                "début de l'optimisation MOD 2"
        );

        /* On génère le code pour la sous-expression inconnue */
        getOpArithNode().codeGenChild(getUnknownChild(), compiler);
        GPRegister xReg = compiler.getRegisterManager().peekRegister();
        GPRegister tmpReg = compiler.getRegisterManager().getAvailableRegister();

        /* On la sauvegarde dans un registre temporaire */
        compiler.addInstruction(new LOAD(xReg, tmpReg));

        /* x MOD 2 est équivalent à (x / 2) * 2 == x */
        compiler.addInstruction(new SHR(xReg));
        compiler.addInstruction(new SHL(xReg));
        compiler.addInstruction(new CMP(xReg, tmpReg));
        compiler.addInstruction(new SNE(xReg));

        /* Plus besoin de tmp */
        compiler.getRegisterManager().popRegister();
        compiler.getRegisterManager().switchPoppedRegisters();
        compiler.addComment("fin de l'optimisation MOD 2");

        return true;
    }
}
