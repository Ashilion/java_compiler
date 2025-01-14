package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.OverflowError;
import fr.ensimag.deca.optim.AddCodeOptimManager;
import fr.ensimag.ima.pseudocode.BinaryInstructionDValToReg;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.ADD;

import java.util.function.BiFunction;

/**
 * @author gl52
 * @date 01/01/2025
 */
public class Plus extends AbstractOpArith {
    public Plus(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On essaie d'optimiser la génération de code */
        AddCodeOptimManager codeOptim = new AddCodeOptimManager(this, compiler);
        if (codeOptim.canOptimize() && codeOptim.perform(compiler)) return;

        /* Sinon on génère le code normalement: */

        /* On génère le code pour les opérandes droites et gauches */
        super.codeGenInst(compiler);

        GPRegister rightReg = compiler.getRegisterManager().popRegister();
        GPRegister leftReg = compiler.getRegisterManager().peekRegister();

        compiler.addInstruction(new ADD(rightReg, leftReg));
        if(getType().isFloat()) {
            compiler.getErrorManager().addBOV(OverflowError.getInstance(), compiler);
        }
        compiler.getRegisterManager().switchPoppedRegisters();
    }

    @Override
    protected String getOperatorName() {
        return "+";
    }

    @Override
    public BiFunction<Integer, Integer, KnownValue<Integer>> getOperationInt() {
        return (a, b) -> new KnownValue<Integer>(a + b);
    }

    @Override
    public BiFunction<Float, Float, KnownValue<Float>> getOperationFloat() {
        return (a, b) -> new KnownValue<Float>(a + b);
    }

    /* On check avec le isKnownValue */
    @SuppressWarnings("unchecked")
    @Override       // Optimisation spécifique au Plus, donc on override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        AbstractExpr left = getLeftOperand().tryConstantFolding(compiler);
        AbstractExpr right = getRightOperand().tryConstantFolding(compiler);

        KnownValue<Number> leftVal = null;
        KnownValue<Number> rightVal = null;

        if (getLeftOperand().equals(getRightOperand())){ // x+x=2*x
            return new Multiply(new KnownValue<>(2),getRightOperand());
        }

        if (left != null && left.isKnownValue()) leftVal = (KnownValue<Number>) left;
        if (right != null && right.isKnownValue()) rightVal = (KnownValue<Number>) right;

        /* Si on connait les deux valeurs */
        if (leftVal != null && rightVal != null) {
            return applyOp(leftVal, rightVal);
        }



        /* Cas où seulement la valeur de la partie de gauche est connue */
        if (leftVal != null) {
            /* Cas où la partie de gauche est =0: la valeur sera donc celle de droite*/
            if (leftVal.getValue().doubleValue()==0) {
                return getRightOperand();
            }
            if (getRightOperand() instanceof Plus){ // si la partie inconnue est une addition
                if (((Plus) getRightOperand()).getRightOperand().tryConstantFolding(compiler)==null){ //on test une commutation
                    this.replaceChildWith(getLeftOperand(),((Plus) getRightOperand()).getRightOperand());
                    getRightOperand().replaceChildWith(((Plus) getRightOperand()).getRightOperand(), left);
                    if (getRightOperand().tryConstantFolding(compiler)==null) { //on test une autre commutation
                        AbstractExpr nouv = getLeftOperand();
                        this.replaceChildWith(getLeftOperand(),((Plus) getRightOperand()).getLeftOperand());
                        getRightOperand().replaceChildWith(((Plus) getRightOperand()).getLeftOperand(), nouv);
                    }
                } else if (((Plus) getRightOperand()).getLeftOperand().tryConstantFolding(compiler)==null) {//on test une commutation
                    this.replaceChildWith(getLeftOperand(),((Plus) getRightOperand()).getLeftOperand());
                    getRightOperand().replaceChildWith(((Plus) getRightOperand()).getLeftOperand(), left);
                    if (getRightOperand().tryConstantFolding(compiler)==null) {//on test une autre commutation
                        AbstractExpr nouv = getLeftOperand();
                        this.replaceChildWith(getLeftOperand(),((Plus) getRightOperand()).getRightOperand());
                        getRightOperand().replaceChildWith(((Plus) getRightOperand()).getRightOperand(), nouv);
                    }
                }
            }

        }
        /* Cas où seulement la valeur de la partie de droite est connue */
        if (rightVal != null) {
            /* Cas où la partie de droite est =0: la valeur sera donc celle de gauche */
            if (rightVal.getValue().doubleValue()==0) {
                return getLeftOperand();
            }
            if (getLeftOperand() instanceof Plus){// si la partie inconnue est une addition
                if (((Plus) getLeftOperand()).getRightOperand().tryConstantFolding(compiler)==null){//on test une commutation
                    this.replaceChildWith(getRightOperand(),((Plus) getLeftOperand()).getRightOperand());
                    getLeftOperand().replaceChildWith(((Plus) getLeftOperand()).getRightOperand(), right);
                    if (getLeftOperand().tryConstantFolding(compiler)==null) {//on test une autre  commutation
                        AbstractExpr nouv = getRightOperand();
                        this.replaceChildWith(getRightOperand(),((Plus) getLeftOperand()).getLeftOperand());
                        getLeftOperand().replaceChildWith(((Plus) getLeftOperand()).getLeftOperand(), nouv);
                    }
                } else if (((Plus) getLeftOperand()).getLeftOperand().tryConstantFolding(compiler)==null) {//on test une commutation
                    this.replaceChildWith(getRightOperand(),((Plus) getLeftOperand()).getLeftOperand());
                    getLeftOperand().replaceChildWith(((Plus) getLeftOperand()).getLeftOperand(), right);
                    if (getLeftOperand().tryConstantFolding(compiler)==null) {//on test une  autre commutation
                        AbstractExpr nouv = getRightOperand();
                        this.replaceChildWith(getRightOperand(),((Plus) getLeftOperand()).getRightOperand());
                        getLeftOperand().replaceChildWith(((Plus) getLeftOperand()).getRightOperand(), nouv);
                    }
                }
            }

        }

        if (getLeftOperand().tryConstantFolding(compiler)!= null) {
            /* On remplace à gauche par la partie connue */
            replaceChildWith(getLeftOperand(), getLeftOperand().tryConstantFolding(compiler));
        }

        if (getRightOperand().tryConstantFolding(compiler) != null) {
            replaceChildWith(getRightOperand(), getRightOperand().tryConstantFolding(compiler));
        }

        /* On ne peut remplacer tout le noeud */
        return null;
    }

    @Override
    public Class<? extends BinaryInstructionDValToReg> getImaInstructionClass() {
        return ADD.class;
    }

    @Override
    public boolean equals(Object obj) {
        System.out.print("rentrée dans equals");
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Plus comp = (Plus) obj;
        if (getOperatorName().equals(comp.getOperatorName())) {
            return ((this.getLeftOperand().equals(comp.getLeftOperand()) && //d=d et g=g ou d=g et g=d
                    this.getRightOperand().equals(comp.getRightOperand()) || (this.getRightOperand().equals(comp.getLeftOperand()) &&
                    this.getLeftOperand().equals(comp.getRightOperand()))));
        }
        return false;
    }

}
