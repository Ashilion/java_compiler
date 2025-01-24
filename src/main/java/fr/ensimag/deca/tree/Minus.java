package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.OverflowError;
import fr.ensimag.deca.context.FloatType;
import fr.ensimag.deca.context.IntType;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.deca.optim.MinusCodeOptimManager;
import fr.ensimag.ima.pseudocode.BinaryInstructionDValToReg;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.SUB;

import java.util.function.BiFunction;

/**
 * @author gl52
 * @date 01/01/2025
 */
public class Minus extends AbstractOpArith {
    public Minus(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On essaie d'optimiser la génération de code */
        MinusCodeOptimManager codeOptim = new MinusCodeOptimManager(this, compiler);
        if (codeOptim.canOptimize() && codeOptim.perform(compiler)) return;

        /* On génère le code pour les opérandes droites et gauches */
        super.codeGenInst(compiler);

        // partie de droite le plus récent - libéré
        GPRegister rightReg = compiler.getRegisterManager().popRegister();
        // partie de gauche ou le resultat sera stocké - reste utilisé
        GPRegister leftReg = compiler.getRegisterManager().peekRegister();

        compiler.addInstruction(new SUB(rightReg, leftReg));
        if (getType().isFloat()) {
            compiler.getErrorManager().addBOV(OverflowError.getInstance(), compiler);
        }
        compiler.getRegisterManager().switchPoppedRegisters();
    }


    @Override
    protected String getOperatorName() {
        return "-";
    }

    @Override
    public BiFunction<Integer, Integer, KnownValue<Integer>> getOperationInt() {
        return (a, b) -> new KnownValue<Integer>(a - b);
    }

    @Override
    public BiFunction<Float, Float, KnownValue<Float>> getOperationFloat() {
        return (a, b) -> new KnownValue<Float>(a - b);
    }

    /* On check avec le isKnownValue */
    @SuppressWarnings("unchecked")
    @Override       // Optimisation spécifique au Minus, donc on override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {

        //ToDo: Cas général, a overide le equals surement
        if (getLeftOperand().equals(getRightOperand())){ // x-x=0
            return new KnownValue<Number>(0);
        }

        this.multMoinsX();

        AbstractExpr left = getLeftOperand().tryConstantFolding(compiler);
        AbstractExpr right = getRightOperand().tryConstantFolding(compiler);

        KnownValue<Number> leftVal = null;
        KnownValue<Number> rightVal = null;

        if (left != null && left.isKnownValue()) leftVal = (KnownValue<Number>) left;
        if (right != null && right.isKnownValue()) rightVal = (KnownValue<Number>) right;

        /* Si on connait les deux valeurs */
        if (leftVal != null && rightVal != null) {
            return applyOp(leftVal, rightVal);
        }



        /* Cas où seulement la valeur de la partie de droite est connue */
        if (rightVal != null) {
            /* Cas où la partie de droite est =0: la valeur sera donc celle de gauche */
            if (rightVal.getValue().doubleValue() == 0) {
                return getLeftOperand();
            }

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
    public Class<? extends BinaryInstructionDValToReg> getImaInstructionClass() {
        return SUB.class;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Minus comp = (Minus) obj;
        if (getOperatorName().equals(comp.getOperatorName())) {
            return ((this.getLeftOperand().equals(comp.getLeftOperand()) && //d=d et g=g ou d=g et g=d
                    this.getRightOperand().equals(comp.getRightOperand()) || (this.getRightOperand().equals(comp.getLeftOperand()) &&
                    this.getLeftOperand().equals(comp.getRightOperand()))));
        }
        return false;
    }

    public void multMoinsX() {

        if (getLeftOperand() instanceof Multiply && ((Multiply) getLeftOperand()).contained(getRightOperand()) != null) { // Si sous forme (n*x)+x
            Multiply mult;
            AbstractExpr X;
            mult=(Multiply) getLeftOperand();
            X= getRightOperand();
            boolean isFloat;
            if (((Multiply) mult.contained(X)).getRightOperand().contained(X) != null) {
                isFloat = ((Multiply) mult.contained(X)).getRightOperand().getType().isFloat();
            } else {
                isFloat = ((Multiply) mult.contained(X)).getLeftOperand().getType().isFloat();
            }
            mult.replaceBy1(X);
            Minus coeff;
            SymbolTable tmp = new SymbolTable();
            IntType intType = new IntType(tmp.create("int"));
            FloatType floatType = new FloatType(tmp.create("float"));
            Type res;
            if (isFloat) {
                coeff = new Minus(mult, new KnownValue<>(1.0f));
                res=floatType;
            } else {
                coeff = new Minus(mult, new KnownValue<>(1));
                res=intType;
            }
            Multiply nouv = new Multiply(coeff, (X));// (dd + g)*dg
            nouv.setType(res);
            this.replaceChildWith(mult, nouv);
            this.replaceChildWith(X, new KnownValue<>(0));
        }
        if (getRightOperand() instanceof Multiply && ((Multiply) getRightOperand()).contained(getLeftOperand()) != null) {//Si sous forme x+(n*x)
            Multiply mult;

            AbstractExpr X;
            mult=(Multiply) getRightOperand();
            X= getLeftOperand();
            boolean isFloat;
            if (((Multiply) mult.contained(X)).getRightOperand().contained(X) != null) {
                isFloat = ((Multiply) mult.contained(X)).getRightOperand().getType().isFloat();
            } else {
                isFloat = ((Multiply) mult.contained(X)).getLeftOperand().getType().isFloat();
            }
            mult.replaceBy1(X);
            Minus coeff;
            SymbolTable tmp = new SymbolTable();
            IntType intType = new IntType(tmp.create("int"));
            FloatType floatType = new FloatType(tmp.create("float"));
            Type res;
            if (isFloat) {
                coeff = new Minus(new KnownValue<>(1.0f), mult);
                res=floatType;
            } else {
                coeff = new Minus(new KnownValue<>(1), mult);
                res=intType;
            }

            Multiply nouv = new Multiply(coeff, (X));// (dd + g)*dg
            nouv.setType(res);
            this.replaceChildWith(X, nouv);
            this.replaceChildWith(mult, new KnownValue<>(0));
        }


    }


}
