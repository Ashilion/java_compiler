package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.RegisterManager;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.Definition;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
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
    public AbstractLValue getLeftOperand() {
        // The cast succeeds by construction, as the leftOperand has been set
        // as an AbstractLValue by the constructor.
        return (AbstractLValue)super.getLeftOperand();
    }

    public Assign(AbstractLValue leftOperand, AbstractExpr rightOperand) {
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
        if (!idType.sameType(expType)) {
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
        /* On génère la partie droite */
        getRightOperand().codeGenInst(compiler);

        /* On stocke à l'adresse de la l-value */
        RegisterManager regManager = compiler.getRegisterManager();
        GPRegister reg = isExpr ? regManager.peekRegister() : regManager.popRegister();
        compiler.addInstruction(new STORE(
                reg,
                getLeftOperand().getAdress()
        ));
        compiler.getRegisterManager().switchPoppedRegisters();
    }


    @Override
    protected String getOperatorName() {
        return "=";
    }

}
