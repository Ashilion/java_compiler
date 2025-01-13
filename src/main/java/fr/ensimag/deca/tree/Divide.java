package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.DivisionByZeroError;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.BinaryInstructionDValToReg;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.DIV;
import fr.ensimag.ima.pseudocode.instructions.QUO;

import java.util.function.BiFunction;


/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Divide extends AbstractOpArith {
    public Divide(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère le code pour les opérandes droites et gauches */
        super.codeGenInst(compiler);

        // partie de droite le plus récent - libéré
        GPRegister rightReg = compiler.getRegisterManager().popRegister();
        // partie de gauche ou le resultat sera stocké - reste utilisé
        GPRegister leftReg = compiler.getRegisterManager().peekRegister();

        /*
         * On prend en compte le fait d'avoir 2 instructions en fonction
         * du type des opérandes.
         * Contrairement à verifyExpr, il n'y aura rien à changer ici
         * lorsqu'on aura les cast car le type de l'expression sera correct.
         */
        if (getType().isInt()) {
            compiler.addInstruction(new QUO(rightReg, leftReg));
        } else {
            compiler.addInstruction(new DIV(rightReg, leftReg));
        }
        compiler.getErrorManager().addBOV(DivisionByZeroError.getInstance(), compiler);
        compiler.getRegisterManager().switchPoppedRegisters();
    }

    @Override
    protected String getOperatorName() {
        return "/";
    }

    @Override
    public BiFunction<Integer, Integer, KnownValue<Integer>> getOperationInt() {
        return (a, b) -> new KnownValue<Integer>(a / b);
    }

    @Override
    public BiFunction<Float, Float, KnownValue<Float>> getOperationFloat() {
        return (a, b) -> new KnownValue<Float>(a / b);
    }

    /* On check avec le isKnownValue */
    @SuppressWarnings("unchecked")
    @Override       // Optimisation spécifique au Plus, donc on override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {

        if (getRightOperand().Contained(getLeftOperand())!=null){
            Multiply rempl= (Multiply) getRightOperand().Contained(getLeftOperand());
            if (rempl.getRightOperand().Contained(getLeftOperand())!=null){
                if (rempl.getLeftOperand().getType().isFloat()){
                    rempl.replaceChildWith(rempl.getRightOperand(), new FloatLiteral(1.0f));
                }
                else{
                    rempl.replaceChildWith(rempl.getRightOperand(), new IntLiteral(1));
                }
            }
            else{
                if (rempl.getRightOperand().getType().isFloat()){
                    rempl.replaceChildWith(rempl.getRightOperand(), new FloatLiteral(1.0f));
                }
                else{
                    rempl.replaceChildWith(rempl.getLeftOperand(), new IntLiteral(1));
                }
            }

            if (rempl.getLeftOperand().getType().isFloat()){
                this.replaceChildWith(getLeftOperand(), new FloatLiteral(1.0f));
            }
            else{
                this.replaceChildWith(getLeftOperand(), new IntLiteral(1));
            }

        }

        if (getLeftOperand().equals(getRightOperand())){ // x/x=1
            return new KnownValue<Number>(1);
        }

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
            /* Cas où la partie de droite est =1: la valeur sera donc celle de gauche */
            if (rightVal.getValue().doubleValue()==1) {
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

    /* cf. getImaInstructionClass, car dépend du type des opérandes */
    private Class<? extends BinaryInstructionDValToReg> imaInst = DIV.class;

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
                           ClassDefinition currentClass) throws ContextualError {

        Type res = super.verifyExpr(compiler, localEnv, currentClass);
        if (res.isInt()) imaInst = QUO.class;
        else if (res.isFloat()) imaInst = DIV.class;

        return res;
    }

    @Override
    public Class<? extends BinaryInstructionDValToReg> getImaInstructionClass() {
        return imaInst;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Divide comp = (Divide) obj;
        if (getOperatorName().equals(comp.getOperatorName())) {
            return (this.getLeftOperand().equals(comp.getLeftOperand()) && //d=d et g=g
                    this.getRightOperand().equals(comp.getRightOperand()));
        }
        return false;
    }
}
