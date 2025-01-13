package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.*;

import java.util.function.BiFunction;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Or extends AbstractOpBool {

    public Or(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected String getOperatorName() {
        return "||";
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère le code pour les opérandes droites et gauches */
        Location pos = this.getLocation();
        Label returnFalse = new Label("RETURN_FALSE"+pos.toStringEscape());
        Label firstFalse = new Label("FIRST_FALSE"+pos.toStringEscape());
        Label finOR = new Label("FIN_OR"+pos.toStringEscape());
        BooleanLiteral trueLiteral = new BooleanLiteral(true);
        BooleanLiteral falseLiteral = new BooleanLiteral(false);

        this.getLeftOperand().codeGenInst(compiler);
        compiler.addInstruction(new CMP(0, compiler.getRegisterManager().popRegister()));
        compiler.addInstruction(new BEQ(firstFalse)); // si le premier dans le ou est faux on test le 2e
        compiler.getRegisterManager().switchPoppedRegisters();

        // si c'est vrai on met 1 dans R1 pui on termine
        compiler.addInstruction(new LOAD(1, compiler.getRegisterManager().peekRegister()));
        compiler.addInstruction(new BRA(finOR));

        // on teste le 2e opérande
        compiler.addLabel(firstFalse);
        this.getRightOperand().codeGenInst(compiler);
        compiler.addInstruction(new CMP(0, compiler.getRegisterManager().popRegister()));
        compiler.addInstruction(new BEQ(returnFalse)); // si le deuxieme est faux on ret faux
        compiler.getRegisterManager().switchPoppedRegisters();

        compiler.addInstruction(new LOAD(1, compiler.getRegisterManager().peekRegister()));
        compiler.addInstruction(new BRA(finOR));

        compiler.addLabel(returnFalse);
        compiler.addInstruction(new LOAD(0, compiler.getRegisterManager().peekRegister()));

        compiler.addLabel(finOR);
    }

    /*
     * On peut suppress les warning car on utilse isKnownValue() avant de cast.
     * Donc on est sûr qu'ils sont des KnownValue.
     */
    @SuppressWarnings("unchecked")
    @Override       // Optimisation spécifique au ORR, donc on override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {

        //ToDo: Cas général, a overide le equals surement
        if (getLeftOperand().equals(getRightOperand())){ // x||x=x
            return getRightOperand();
        }
        AbstractExpr left = getLeftOperand().tryConstantFolding(compiler);
        AbstractExpr right = getRightOperand().tryConstantFolding(compiler);

        KnownValue<Boolean> leftVal = null;
        KnownValue<Boolean> rightVal = null;

        if (left != null && left.isKnownValue()) leftVal = (KnownValue<Boolean>) left;
        if (right != null && right.isKnownValue()) rightVal = (KnownValue<Boolean>) right;

        /* Si on connait les deux valeurs */
        if (leftVal != null && rightVal != null) {
            return applyOp(leftVal, rightVal);
        }

        /* Cas où seulement la valeur de la partie de gauche est connue */
        if (leftVal != null) {
            /* Cas où la partie de gauche est vraie: le or en entier est vraie */
            if (leftVal.getValue()) {
                return new KnownValue<>(true);
            }

            /* Dans le cas où left vaut false, on replace le noeud OR par le noeud de droite */
            return getRightOperand();
        }

        /* Cas où seulement la valeur de la partie de droite est connue */
        if (rightVal != null) {
            /* Cas où la partie de droite est vraie: le or sera vrai */
            if (rightVal.getValue()) {
                return new KnownValue<>(true);
            }

            /* Dans le cas où right vaut false, on replace le noeud OR par le noeud de gauche */
            return getLeftOperand();
        }

        if (left != null) {
            /* On remplace à gauche par la partie connue */
            replaceChildWith(getLeftOperand(), left);
        }

        if (right != null) {
            replaceChildWith(getRightOperand(), right);
        }

        /* On ne peut remplacer tout le noeud */
        return null;
    }

    @Override
    public BiFunction<Boolean, Boolean, KnownValue<Boolean>> getOperationBool() {
        return (a, b) -> new KnownValue<Boolean>(a || b);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Or comp = (Or) obj;
        if (getOperatorName().equals(comp.getOperatorName())) {
            return ((this.getLeftOperand().equals(comp.getLeftOperand()) && //d=d et g=g ou d=g et g=d
                    this.getRightOperand().equals(comp.getRightOperand()) || (this.getRightOperand().equals(comp.getLeftOperand()) &&
                    this.getLeftOperand().equals(comp.getRightOperand()))));
        }
        return false;
    }

}
