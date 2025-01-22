package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.instructions.SLT;

import java.util.function.BiFunction;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Lower extends AbstractOpIneq {

    public Lower(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected String getOperatorName() {
        return "<";
    }


    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        super.codeGenInst(compiler);

        compiler.addInstruction(new SLT(compiler.getRegisterManager().peekRegister()));
    }

    @Override
    public BiFunction<Number, Number, KnownValue<Boolean>> getOperationCmp(){
        return (a, b) -> new KnownValue<Boolean>(a.doubleValue() < b.doubleValue());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Lower comp = (Lower) obj;
        if (getOperatorName().equals(comp.getOperatorName())) {
            return ((this.getLeftOperand().equals(comp.getLeftOperand()) && //d=d et g=g
                    this.getRightOperand().equals(comp.getRightOperand())));
        }
        return false;
    }
}
