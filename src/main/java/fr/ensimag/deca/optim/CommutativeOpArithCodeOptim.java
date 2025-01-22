package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.AbstractExpr;
import fr.ensimag.deca.tree.AbstractOpArith;
import fr.ensimag.deca.tree.KnownValue;
import fr.ensimag.ima.pseudocode.*;


public class CommutativeOpArithCodeOptim extends ConstantOpCodeOptim {
    private Number knownValue;
    private Class<? extends BinaryInstructionDValToReg> cls;

    protected CommutativeOpArithCodeOptim(AbstractOpArith node, DecacCompiler compiler) {
        super(node, compiler);

        /* Pour calculer le coût */
        canOptimize();
    }

    protected void putKnownInRightNode() {
        AbstractExpr tmp;
        AbstractExpr known = getKnownChild();
        AbstractExpr unknown = getUnknownChild();

        if (known == null) return;

        /* Rien à faire */
        if (known == getOpArithNode().getRightOperand()) return;
        else {
            tmp = unknown;
            getOpArithNode().replaceChildWith(unknown, known);
            getOpArithNode().replaceChildWith(known, tmp);
        }
    }


    @Override
    public boolean canOptimize() {
        /* Activée avec -O1 minimum */
        if (compiler.getCompilerOptions().getOptimLevel() < 1) return false;

        KnownValue<?> known = (KnownValue<?>) getKnownChild();

        /* Aucun des deux noeuds fils n'est connu, impossible d'optimiser */
        if (known == null) return false;

        /*
         * Si la valeur connue n'est pas à droite, on la met à droite.
         * Le reste de la logique est implémenté dans ConstantOpCodeOptim
         */
        putKnownInRightNode();

        return super.canOptimize();
    }
}
