package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.AbstractExpr;
import fr.ensimag.deca.tree.AbstractOpArith;

public abstract class OpArithCodeOptim extends CodegenOptim {
    public OpArithCodeOptim(AbstractOpArith node, DecacCompiler compiler) {
        super(node, compiler);
    }

    /**
     * @return Le noeud OpArith concerné par l'optimisation
     */
    protected AbstractOpArith getOpArithNode() {
        /* On peut cast car le constructeur impose un OpArith */
        return (AbstractOpArith) this.node;
    }

    /**
     * @return Le noeud fils dont la valeur est connue à la compilation, null
     * si aucun des deux ne l'est
     */
    protected AbstractExpr getKnownChild() {
        AbstractOpArith opArithNode = getOpArithNode();
        AbstractExpr left = opArithNode.getLeftOperand();
        AbstractExpr right = opArithNode.getRightOperand();

        if (left.isKnownValue()) return left;
        if (right.isKnownValue()) return right;

        return null;
    }

    /**
     * @return Le noeud fils dont la valeur est inconnue à la compilation, null
     * si les deux le sont.
     */
    protected AbstractExpr getUnknownChild() {
        AbstractExpr knownChild = getKnownChild();
        if (knownChild == null) return null;

        AbstractExpr left = getOpArithNode().getLeftOperand();
        AbstractExpr right = getOpArithNode().getRightOperand();

        return left == knownChild ? right : left;
    }
}
