package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.RegisterManager;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.STORE;

/**
 * Assignment, i.e. lvalue = expr.
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Assign extends AbstractBinaryExpr {
    /*
     * Pour savoir si l'affectation est une expression ou une
     * instruction.
     * Par exemple:
     * int y;
     * int x;
     *
     * y = x = 7;
     *
     * Ici, x = 7 est une expression, et y = (x = 7) une instruction.
     * x = 7 ne doit pas rendre le registre contenant la valeur de
     * l'affectation pour qu'il puisse être utilisé par l'autre.
     */
    private boolean isExpr = true;

    @Override
    public AbstractIdentifier getLeftOperand() {
        // The cast succeeds by construction, as the leftOperand has been set
        // as an AbstractLValue by the constructor.
        return (AbstractIdentifier)super.getLeftOperand();
    }

    public Assign(AbstractIdentifier leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        /* On vérifie que le symbole est déclaré */
        Type idType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);

        /* Cast implicit si nécessaire */
        Type expType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);
        Type.implicitCastIfNeeded(this, getRightOperand(), idType, compiler, localEnv, currentClass);

        /* Cast si c'est un int float */
//        if ((getRightOperand().getType().isFloat() && idType.isInt())){
//            ConvInt newChild = new ConvInt(getRightOperand());
//            newChild.verifyExpr(compiler, localEnv, currentClass);
//            this.replaceChildWith(getRightOperand(), newChild);
//        }

        /* Car il a potentiellement changé à cause du cast implicite */
        expType = getRightOperand().getType();

        /* On vérifie que les types matchent */
        if (!idType.canBeAssignedWith(expType)) {
            throw new ContextualError(
                    "Le type de l'expression ne correspond pas à celui de l'identifiant "
                    + " (" + idType + " <- " + expType + ")",
                    getLocation()
            );
        }
        setType(idType);

        return getType();
    }

    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
                           ClassDefinition currentClass, Type returnType) throws ContextualError {
        verifyExpr(compiler, localEnv, currentClass);
        isExpr = false;
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On stocke à l'adresse de la l-value */
        RegisterManager regManager = compiler.getRegisterManager();
        AbstractIdentifier leftOperand = getLeftOperand();

        /* Cas des variables et paramètres */
        if (leftOperand.getDefinition().isParam() || leftOperand.getDefinition().isVariable()) {
            /* On génère la partie droite */
            getRightOperand().codeGenInst(compiler);
            GPRegister reg = isExpr ? regManager.peekRegister() : regManager.popRegister();

            compiler.addInstruction(new STORE(reg, leftOperand.getAdress()));
            regManager.switchPoppedRegisters();
            return;
        }

        /* Cas des DotOperation et des fields */
        int fieldIdx;
        GPRegister reg;
        GPRegister adrReg;

        if (leftOperand.isDotOperation()) {
            DotOperationField dotOp = (DotOperationField) getLeftOperand();
            fieldIdx = dotOp.getField().getFieldDefinition().getIndex();
        } else if (leftOperand.getDefinition().isField()) {
            fieldIdx = leftOperand.getFieldDefinition().getIndex();
        } else {
            throw new DecacInternalError("Assign avec lvalue -> " + leftOperand.getName() +
                    " de type: " + leftOperand.getType().getName());
        }

        AbstractIdentifier id = (AbstractIdentifier) leftOperand;

        /*
         * On change l'ordre des opérations en fonction de si l'affectation est:
         * c.x = 3
         * vs
         * c.x = autre_var = ... = 3
         */
        if (isExpr) {
            /* On génère la partie droite */
            getRightOperand().codeGenInst(compiler);
            reg = regManager.peekRegister();

            /* Puis l'adresse de l'objet */
            id.gencodeAdress(compiler);
            adrReg = regManager.popRegister();
        } else {
            /*
             * On commence par l'adresse de l'objet.
             * On ne pop pas car sinon le pop d'après va
             * écraser la valeur (puisque le registre sera marqué comme dispo).
             *
             * On fait le pop en dessous si nécessaire
             */
            id.gencodeAdress(compiler);
            adrReg = regManager.peekRegister();

            /* Puis on génère la partie droite */
            getRightOperand().codeGenInst(compiler);
            reg = regManager.popRegister();
        }

        RegisterOffset fieldAdr = new RegisterOffset(fieldIdx, adrReg);
        compiler.addInstruction(new STORE(reg, fieldAdr));
        regManager.switchPoppedRegisters();

        /* Pop du else qui n'avais pas pu être fait + tôt */
        if (!isExpr) {
            regManager.popRegister();
            regManager.switchPoppedRegisters();
        }
    }


    @Override
    protected String getOperatorName() {
        return "=";
    }

}
