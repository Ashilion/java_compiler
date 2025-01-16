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
    private int changement;
    public Plus(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
        this.changement=0;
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
            return twoX(compiler);
        }
        if (getLeftOperand() instanceof Multiply && ((Multiply)getLeftOperand()).Contained(getRightOperand())!=null){ // Si sous forme (n*x)+x
            this.multPlusX((Multiply)getLeftOperand(),getRightOperand()); // Alors on a (n+1) *x
        }
        if (getRightOperand() instanceof Multiply && ((Multiply)getRightOperand()).Contained(getLeftOperand())!=null){//Si sous forme x+(n*x)
            this.multPlusX((Multiply)getRightOperand(),getLeftOperand()); // Alors on a (n+1) *x
        }

        AbstractExpr left = getLeftOperand().tryConstantFolding(compiler); //constant folding a gauche
        AbstractExpr right = getRightOperand().tryConstantFolding(compiler);//constant folding a droite

        KnownValue<Number> leftVal = null;
        KnownValue<Number> rightVal = null;

        if (left != null && left.isKnownValue()) leftVal = (KnownValue<Number>) left; //definit la valeur a gauche si elle est connue
        if (right != null && right.isKnownValue()) rightVal = (KnownValue<Number>) right; //definit la valeur a droite si elle est connue


        if (rightVal != null) {
            /* Cas où la partie de droite est =0: la valeur sera donc celle de gauche */
            if (rightVal.getValue().doubleValue() == 0) {
                return getLeftOperand();
            }}
        if (leftVal != null) {
            /* Cas où la partie de gauche est =0: la valeur sera donc celle de droite */
            if (leftVal.getValue().doubleValue() == 0) {
                return getRightOperand();
            }}
        /* Si on connait les deux valeurs */
        if (leftVal != null && rightVal != null) {
            return applyOp(leftVal, rightVal);
        }

        replaceIfKnown(compiler); //remplace les branches droites ou gauches si elles sont connues

        MultXMultTotal(compiler); // Resoud la sommes de multiplication

        plusCommutation(compiler);


           if(this.changement==1){
               this.changement=0;
               this.tryConstantFolding(compiler);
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

    public void multPlusX(Multiply mult,AbstractExpr X){
        boolean isFloat ;
        if (((Multiply)mult.Contained(X)).getRightOperand().Contained(X)!=null){
            isFloat =((Multiply)mult.Contained(X)).getRightOperand().getType().isFloat();
        }
        else{
            isFloat =((Multiply)mult.Contained(X)).getLeftOperand().getType().isFloat();
        }
        mult.replaceBy1(X);
        Plus coeff;
        if (isFloat )
        {
            coeff = new Plus(new KnownValue<>(1.0f), mult);
        }
        else{
            coeff = new Plus(new KnownValue<>(1), mult);
        }
        Multiply nouv = new Multiply(coeff, (X));// (dd + g)*dg
        this.replaceChildWith(mult, nouv);
        this.replaceChildWith(X, new KnownValue<>(0));
        this.changement=1;


    }

    public AbstractExpr twoX (DecacCompiler compiler){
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

    public void replaceIfKnown(DecacCompiler compiler){
        if (getLeftOperand().tryConstantFolding(compiler)!= null) { // si gauche connue

            /* On remplace à gauche par la partie connue */
            replaceChildWith(getLeftOperand(), getLeftOperand().tryConstantFolding(compiler));

        }

        if (getRightOperand().tryConstantFolding(compiler) != null) {
            replaceChildWith(getRightOperand(), getRightOperand().tryConstantFolding(compiler));

        }


    }

    public void MultXMult(Multiply coe , AbstractExpr X , AbstractExpr CoteX ,DecacCompiler compiler){
        coe.replaceBy1( X);// On remplace dg a gauche par 1
        Plus coeff = new Plus(CoteX, coe);
        Multiply nouv = new Multiply(coeff, X);// (dd + g)*dg
        nouv.tryConstantFolding(compiler);
        this.replaceChildWith(getLeftOperand(), nouv);
        this.replaceChildWith(getRightOperand(), new KnownValue<>(0));
    }

    public void MultXMultTotal(DecacCompiler compiler){
        if (getRightOperand() instanceof Multiply && getLeftOperand() instanceof Multiply) { //Verifie si c'est une somme de 2 multiplication
            if (getLeftOperand().Contained(((Multiply) getRightOperand()).getLeftOperand()) != null) { // Si celle de gauche contient dg
                MultXMult((Multiply) getLeftOperand(),((Multiply) getRightOperand()).getLeftOperand(),((Multiply) getRightOperand()).getRightOperand(),compiler);
                this.changement=1;
            } else if (getLeftOperand().Contained(((Multiply) getRightOperand()).getRightOperand()) != null) {// Si celle de gauche contient dd
                MultXMult((Multiply) getLeftOperand(),((Multiply) getRightOperand()).getRightOperand(),((Multiply) getRightOperand()).getLeftOperand(),compiler);
                this.changement=1;
            } else if (getRightOperand().Contained(((Multiply) getLeftOperand()).getLeftOperand()) != null) {
                MultXMult((Multiply) getRightOperand(),((Multiply) getLeftOperand()).getLeftOperand(),((Multiply) getLeftOperand()).getRightOperand(),compiler);
                this.changement=1;
            } else if (getRightOperand().Contained(((Multiply) getLeftOperand()).getRightOperand()) != null) {
                MultXMult((Multiply) getRightOperand(),((Multiply) getLeftOperand()).getRightOperand(),((Multiply) getLeftOperand()).getLeftOperand(),compiler);
                this.changement=1;
            }
        }
    }

    public void plusCommutation(DecacCompiler compiler){
        AbstractExpr left = getLeftOperand().tryConstantFolding(compiler); //constant folding a gauche
        AbstractExpr right = getRightOperand().tryConstantFolding(compiler);//constant folding a droite

        KnownValue<Number> leftVal = null;
        KnownValue<Number> rightVal = null;
        /* Cas où seulement la valeur de la partie de gauche est connue */
        if (leftVal != null) {
            if (getRightOperand() instanceof Plus){ // si la partie inconnue est une addition
                if (((Plus) getRightOperand()).getRightOperand().tryConstantFolding(compiler)==null){ //on test une commutation
                    this.replaceChildWith(getLeftOperand(),((Plus) getRightOperand()).getRightOperand());
                    getRightOperand().replaceChildWith(((Plus) getRightOperand()).getRightOperand(), left);
                    this.changement=1;
                    if (getRightOperand().tryConstantFolding(compiler)==null) { //on test une autre commutation
                        AbstractExpr nouv = getLeftOperand();
                        this.replaceChildWith(getLeftOperand(),((Plus) getRightOperand()).getLeftOperand());
                        getRightOperand().replaceChildWith(((Plus) getRightOperand()).getLeftOperand(), nouv);
                    }
                } else if (((Plus) getRightOperand()).getLeftOperand().tryConstantFolding(compiler)==null) {//on test une commutation
                    this.replaceChildWith(getLeftOperand(),((Plus) getRightOperand()).getLeftOperand());
                    getRightOperand().replaceChildWith(((Plus) getRightOperand()).getLeftOperand(), left);
                    this.changement=1;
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

            if (getLeftOperand() instanceof Plus){// si la partie inconnue est une addition
                if (((Plus) getLeftOperand()).getRightOperand().tryConstantFolding(compiler)==null){//on test une commutation
                    this.replaceChildWith(getRightOperand(),((Plus) getLeftOperand()).getRightOperand());
                    getLeftOperand().replaceChildWith(((Plus) getLeftOperand()).getRightOperand(), right);
                    this.changement=1;
                    if (getLeftOperand().tryConstantFolding(compiler)==null) {//on test une autre  commutation
                        AbstractExpr nouv = getRightOperand();
                        this.replaceChildWith(getRightOperand(),((Plus) getLeftOperand()).getLeftOperand());
                        getLeftOperand().replaceChildWith(((Plus) getLeftOperand()).getLeftOperand(), nouv);

                    }
                } else if (((Plus) getLeftOperand()).getLeftOperand().tryConstantFolding(compiler)==null) {//on test une commutation
                    this.replaceChildWith(getRightOperand(),((Plus) getLeftOperand()).getLeftOperand());
                    getLeftOperand().replaceChildWith(((Plus) getLeftOperand()).getLeftOperand(), right);
                    this.changement=1;
                    if (getLeftOperand().tryConstantFolding(compiler)==null) {//on test une  autre commutation
                        AbstractExpr nouv = getRightOperand();
                        this.replaceChildWith(getRightOperand(),((Plus) getLeftOperand()).getRightOperand());
                        getLeftOperand().replaceChildWith(((Plus) getLeftOperand()).getRightOperand(), nouv);

                    }
                }
            }

        }
    }
}
