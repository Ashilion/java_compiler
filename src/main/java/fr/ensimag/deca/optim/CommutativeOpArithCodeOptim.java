package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.AbstractExpr;
import fr.ensimag.deca.tree.AbstractOpArith;

public abstract class CommutativeOpArithCodeOptim extends OpArithCodeOptim{
    public CommutativeOpArithCodeOptim(AbstractOpArith node, DecacCompiler compiler) {
        super(node, compiler);
    }

    protected void swapChildren() {
        AbstractOpArith opArith = getOpArithNode();
        AbstractExpr left = opArith.getLeftOperand();
        AbstractExpr right = opArith.getRightOperand();

        opArith.replaceChildWith(left, right);
        opArith.replaceChildWith(right, left);
    }
}
