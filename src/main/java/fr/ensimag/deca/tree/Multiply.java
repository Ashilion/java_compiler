package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.OverflowError;
import fr.ensimag.deca.optim.MulCodeOptimManager;
import fr.ensimag.ima.pseudocode.BinaryInstructionDValToReg;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.MUL;

import java.util.function.BiFunction;

/**
 * @author gl52
 * @date 01/01/2025
 */
public class Multiply extends AbstractOpArith {
    public Multiply(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On essaie d'optimiser la génération de code */
        MulCodeOptimManager codeOptim = new MulCodeOptimManager(this, compiler);
        if (codeOptim.canOptimize() && codeOptim.perform(compiler)) return;

        /* Sinon on génère le code normalement: */

        /* On génère le code pour les opérandes droites et gauches */
        super.codeGenInst(compiler);

        // partie de droite le plus récent - libéré
        GPRegister rightReg = compiler.getRegisterManager().popRegister();
        // partie de gauche ou le resultat sera stocké - reste utilisé
        GPRegister leftReg = compiler.getRegisterManager().peekRegister();

        compiler.addInstruction(new MUL(rightReg,leftReg));
        if(getType().isFloat()){
            compiler.getErrorManager().addBOV(OverflowError.getInstance(), compiler);
        }
        compiler.getRegisterManager().switchPoppedRegisters();

    }

    @Override
    protected String getOperatorName() {
        return "*";
    }

    @Override
    public BiFunction<Integer, Integer, KnownValue<Integer>> getOperationInt() {
        return (a, b) -> new KnownValue<Integer>(a * b);
    }

    @Override
    public BiFunction<Float, Float, KnownValue<Float>> getOperationFloat() {
        return (a, b) -> new KnownValue<Float>(a * b);
    }

    /* On check avec le isKnownValue */
    @SuppressWarnings("unchecked")
    @Override       // Optimisation spécifique a Multiply, donc on override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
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


        replaceIfKnown(compiler);

        /* Cas où seulement la valeur de la partie de gauche est connue */
        if (leftVal != null) {
            /* Cas où la partie de gauche est =0: la valeur sera donc 0*/
            if (leftVal.getValue().doubleValue()==0){
                return new KnownValue<>(0);
            }
            /* Cas où la partie de gauche est =1: la valeur sera donc celle de droite*/
            if (leftVal.getValue().doubleValue()==1){
                return getRightOperand();
            }



        }
        /* Cas où seulement la valeur de la partie de droite est connue */
        if (rightVal != null) {
            /* Cas où la partie de droite est =0: la valeur sera donc 0 */
            if (rightVal.getValue().doubleValue()==0){
                return new KnownValue<>(0);
            }
            /* Cas où la partie de droite est =1: la valeur sera donc celle de gauche*/
            if (rightVal.getValue().doubleValue()==1) {
                return getLeftOperand();
            }




        }

        if (getLeftOperand().tryConstantFolding(compiler) != null) {
            /* On remplace à gauche par la partie connue */
            replaceChildWith(getLeftOperand(), getLeftOperand().tryConstantFolding(compiler));
        }

        if (getRightOperand().tryConstantFolding(compiler) != null) {
            replaceChildWith(getRightOperand(), getRightOperand().tryConstantFolding(compiler));
        }

        if ((getLeftOperand().tryConstantFolding(compiler)!= null) && (getRightOperand().tryConstantFolding(compiler) != null)) {
            return applyOp(leftVal, rightVal);
        }

        /* On ne peut remplacer tout le noeud */
        return null;
    }

    @Override
    public Class<? extends BinaryInstructionDValToReg> getImaInstructionClass() {
        return MUL.class;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Multiply comp = (Multiply) obj;
        if (getOperatorName().equals(comp.getOperatorName())) {
            return ((this.getLeftOperand().equals(comp.getLeftOperand()) && //d=d et g=g ou d=g et g=d
                    this.getRightOperand().equals(comp.getRightOperand()) || (this.getRightOperand().equals(comp.getLeftOperand()) &&
                    this.getLeftOperand().equals(comp.getRightOperand()))));
        }
        return false;
    }
    @Override
    protected AbstractExpr Contained(AbstractExpr x){
        if (this.equals(x)){
            return this;
        }
        if (this.getRightOperand().Contained(x)!=null){
            if (getRightOperand().Contained(x).equals(x)){
                return this;
            }
            return this.getRightOperand().Contained(x);
        }
        if (this.getLeftOperand().Contained(x)!=null){
            if (getLeftOperand().Contained(x).equals(x)){
                return this;
            }
            return this.getLeftOperand().Contained(x);
        }

        return null;
    }

    public void replaceBy1( AbstractExpr x){ //supose que x est compris dans la mult
        Multiply rempl= (Multiply) this.Contained(x);
        if (rempl.getRightOperand().Contained(x)!=null){
            if (rempl.getLeftOperand().getType().isFloat()){
                rempl.replaceChildWith(rempl.getRightOperand(), new FloatLiteral(1.0f));
            }
            else{
                rempl.replaceChildWith(rempl.getRightOperand(), new IntLiteral(1));
            }
        }
        else{
            if (rempl.getRightOperand().getType().isFloat()){
                rempl.replaceChildWith(rempl.getLeftOperand(), new FloatLiteral(1.0f));
            }
            else{
                rempl.replaceChildWith(rempl.getLeftOperand(), new IntLiteral(1));
            }
        }



    }
    public void multCommutation(DecacCompiler compiler){
        AbstractExpr left = getLeftOperand().tryConstantFolding(compiler);
        AbstractExpr right = getRightOperand().tryConstantFolding(compiler);

        KnownValue<Number> leftVal = null;
        KnownValue<Number> rightVal = null;

        if (left != null && left.isKnownValue()) leftVal = (KnownValue<Number>) left;
        if (right != null && right.isKnownValue()) rightVal = (KnownValue<Number>) right;
        if (rightVal!=null){
            if (getLeftOperand() instanceof Multiply){// si la partie inconnue est une multpilication
                if (((Multiply) getLeftOperand()).getRightOperand().tryConstantFolding(compiler)==null){//on test une commutation
                    this.replaceChildWith(getRightOperand(),((Multiply) getLeftOperand()).getRightOperand());
                    getLeftOperand().replaceChildWith(((Multiply) getLeftOperand()).getRightOperand(), right);
                    if (getLeftOperand().tryConstantFolding(compiler)==null) {//on test une autre  commutation
                        AbstractExpr nouv = getRightOperand();
                        this.replaceChildWith(getRightOperand(),((Multiply) getLeftOperand()).getLeftOperand());
                        getLeftOperand().replaceChildWith(((Multiply) getLeftOperand()).getLeftOperand(), nouv);
                    }
                } else if (((Multiply) getLeftOperand()).getLeftOperand().tryConstantFolding(compiler)==null) {//on test une commutation
                    this.replaceChildWith(getRightOperand(),((Multiply) getLeftOperand()).getLeftOperand());
                    getLeftOperand().replaceChildWith(((Multiply) getLeftOperand()).getLeftOperand(), right);
                    if (getLeftOperand().tryConstantFolding(compiler)==null) {//on test une autre commutation
                        AbstractExpr nouv = getRightOperand();
                        this.replaceChildWith(getRightOperand(),((Multiply) getLeftOperand()).getRightOperand());
                        getLeftOperand().replaceChildWith(((Multiply) getLeftOperand()).getRightOperand(), nouv);
                    }
                }
            }
        }
        if(leftVal!=null){
            if (getRightOperand() instanceof Multiply){ // si la partie inconnue est une multiplication
                if (((Multiply) getRightOperand()).getRightOperand().tryConstantFolding(compiler)==null){ //on test une commutation
                    this.replaceChildWith(getLeftOperand(),((Multiply) getRightOperand()).getRightOperand());
                    getRightOperand().replaceChildWith(((Multiply) getRightOperand()).getRightOperand(), left);
                    if (getRightOperand().tryConstantFolding(compiler)==null) { //on test une autre commutation
                        AbstractExpr nouv = getLeftOperand();
                        this.replaceChildWith(getLeftOperand(),((Multiply) getRightOperand()).getLeftOperand());
                        getRightOperand().replaceChildWith(((Multiply) getRightOperand()).getLeftOperand(), nouv);
                    }
                } else if (((Multiply) getRightOperand()).getLeftOperand().tryConstantFolding(compiler)==null) {//on test une commutation
                    this.replaceChildWith(getLeftOperand(),((Multiply) getRightOperand()).getLeftOperand());
                    getRightOperand().replaceChildWith(((Multiply) getRightOperand()).getLeftOperand(), left);
                    if (getRightOperand().tryConstantFolding(compiler)==null) {//on test une autre commutation
                        AbstractExpr nouv = getLeftOperand();
                        this.replaceChildWith(getLeftOperand(),((Multiply) getRightOperand()).getRightOperand());
                        getRightOperand().replaceChildWith(((Multiply) getRightOperand()).getRightOperand(), nouv);
                    }
                }
            }
        }
    }
}
