package fr.ensimag.deca.tree;



import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.OverflowError;
import fr.ensimag.deca.optim.AddCodeOptimManager;
import fr.ensimag.ima.pseudocode.BinaryInstructionDValToReg;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.ADD;
import net.bytebuddy.dynamic.loading.MultipleParentClassLoader;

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

        if (getLeftOperand().equals(getRightOperand())){ // x+x=2*x
            Multiply nouv;
            if (getLeftOperand().getType().isFloat()){ // si float
                 nouv =new Multiply(new KnownValue<>(2.0f),getRightOperand());
            }
            else{
                nouv =new Multiply(new KnownValue<>(2),getRightOperand()); //si int
            }
            nouv.tryConstantFolding(compiler);
            return nouv;
        }




        AbstractExpr left = getLeftOperand().tryConstantFolding(compiler);
        AbstractExpr right = getRightOperand().tryConstantFolding(compiler);

        KnownValue<Number> leftVal = null;
        KnownValue<Number> rightVal = null;



        if (left != null && left.isKnownValue()) leftVal = (KnownValue<Number>) left;
        if (right != null && right.isKnownValue()) rightVal = (KnownValue<Number>) right;


        if (rightVal != null) {
            /* Cas où la partie de droite est =0: la valeur sera donc celle de gauche */
            if (rightVal.getValue().doubleValue() == 0) {
                System.out.print(5555555);
                return getLeftOperand();
            }}
        /* Si on connait les deux valeurs */
        if (leftVal != null && rightVal != null) {
            return applyOp(leftVal, rightVal);
        }

        if (getLeftOperand().tryConstantFolding(compiler)!= null) {
            /* On remplace à gauche par la partie connue */
            if (getLeftOperand().tryConstantFolding(compiler)!= null) { // ca repart qqu chose??? bizarre
            replaceChildWith(getLeftOperand(), getLeftOperand().tryConstantFolding(compiler));}
        }

        if (getRightOperand().tryConstantFolding(compiler) != null) {
            replaceChildWith(getRightOperand(), getRightOperand().tryConstantFolding(compiler));
        }


        if (getRightOperand() instanceof Multiply && getLeftOperand() instanceof Multiply) { //Verifie que c'est bien deux multiplication
            System.out.print("multiiii");
            if (getLeftOperand().Contained(((Multiply) getRightOperand()).getLeftOperand()) != null) { // Si celle de gauche contient dg

                ((Multiply) getLeftOperand()).replaceBy1(((Multiply) getRightOperand()).getLeftOperand());// On remplace dg a gauche par 1
                Plus coeff = new Plus(((Multiply) getRightOperand()).getRightOperand(), getLeftOperand());
                Multiply nouv = new Multiply(coeff, ((Multiply) getRightOperand()).getLeftOperand());// (dd + g)*dg
                nouv.tryConstantFolding(compiler);
                this.replaceChildWith(getLeftOperand(), nouv);
                this.replaceChildWith(getRightOperand(), new KnownValue<>(0));

            } else if (getLeftOperand().Contained(((Multiply) getRightOperand()).getRightOperand()) != null) {// Si celle de gauche contient dd

                ((Multiply) getLeftOperand()).replaceBy1(((Multiply) getRightOperand()).getRightOperand());// On remplace dd a gauche par 1
                Plus coeff = new Plus(((Multiply) getRightOperand()).getLeftOperand(), getLeftOperand());
                Multiply nouv = new Multiply(coeff, ((Multiply) getRightOperand()).getRightOperand());
                nouv.tryConstantFolding(compiler);
                this.replaceChildWith(getLeftOperand(), nouv);
                this.replaceChildWith(getRightOperand(), new KnownValue<>(0));
            } else if (getRightOperand().Contained(((Multiply) getLeftOperand()).getLeftOperand()) != null) {

                ((Multiply) getRightOperand()).replaceBy1(((Multiply) getLeftOperand()).getLeftOperand());

                Plus coeff = new Plus(((Multiply) getLeftOperand()).getRightOperand(), getRightOperand());
                Multiply nouv = new Multiply(coeff, ((Multiply) getLeftOperand()).getLeftOperand());
                nouv.tryConstantFolding(compiler);
                this.replaceChildWith(getLeftOperand(), nouv);
                this.replaceChildWith(getRightOperand(), new KnownValue<>(0));
            } else if (getRightOperand().Contained(((Multiply) getLeftOperand()).getRightOperand()) != null) {

                ((Multiply) getRightOperand()).replaceBy1(((Multiply) getLeftOperand()).getRightOperand());
                Plus coeff = new Plus(((Multiply) getLeftOperand()).getLeftOperand(), getRightOperand());
                Multiply nouv = new Multiply(coeff, ((Multiply) getLeftOperand()).getRightOperand());
                nouv.tryConstantFolding(compiler);
                this.replaceChildWith(getLeftOperand(), nouv);
                this.replaceChildWith(getRightOperand(), new KnownValue<>(0));
            }

             left = getLeftOperand().tryConstantFolding(compiler);
             right = getRightOperand().tryConstantFolding(compiler);

            leftVal = null;
            rightVal = null;

            if (left != null && left.isKnownValue()) leftVal = (KnownValue<Number>) left;
            if (right != null && right.isKnownValue()) rightVal = (KnownValue<Number>) right;


            /* Cas où seulement la valeur de la partie de gauche est connue */
            if (leftVal != null) {
                /* Cas où la partie de gauche est =0: la valeur sera donc celle de droite*/
                if (leftVal.getValue().doubleValue() == 0 ){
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
            left = getLeftOperand().tryConstantFolding(compiler);
            right = getRightOperand().tryConstantFolding(compiler);

            leftVal = null;
            rightVal = null;

            if (left != null && left.isKnownValue()) leftVal = (KnownValue<Number>) left;
            if (right != null && right.isKnownValue()) rightVal = (KnownValue<Number>) right;
            /* Cas où seulement la valeur de la partie de droite est connue */
            if (rightVal != null) {
                /* Cas où la partie de droite est =0: la valeur sera donc celle de gauche */
                if (rightVal.getValue().doubleValue() == 0) {
                    System.out.print(5555555);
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

            if (getLeftOperand().tryConstantFolding(compiler) != null) {
                /* On remplace à gauche par la partie connue */
                replaceChildWith(getLeftOperand(), getLeftOperand().tryConstantFolding(compiler));
            }

            if (getRightOperand().tryConstantFolding(compiler) != null) {
                replaceChildWith(getRightOperand(), getRightOperand().tryConstantFolding(compiler));
            }


            left = getLeftOperand().tryConstantFolding(compiler);
            right = getRightOperand().tryConstantFolding(compiler);

            leftVal = null;
            rightVal = null;

            if (left != null && left.isKnownValue()) leftVal = (KnownValue<Number>) left;
            if (right != null && right.isKnownValue()) rightVal = (KnownValue<Number>) right;

            if ((getLeftOperand().tryConstantFolding(compiler) != null) && (getRightOperand().tryConstantFolding(compiler) != null)) {
                return applyOp(leftVal, rightVal);
            }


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
