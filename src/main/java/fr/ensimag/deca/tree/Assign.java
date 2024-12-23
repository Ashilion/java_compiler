package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.Definition;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.STORE;

/**
 * Assignment, i.e. lvalue = expr.
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Assign extends AbstractBinaryExpr {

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
        /* On vérifie que le symbole est déclaré et que les types matchent */
        Type idType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type expType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);

        if (!idType.sameType(expType)) {
            throw new ContextualError(
                    "Le type de l'expression ne correspond pas à celui de l'identifiant",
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
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère la partie droite */
        getRightOperand().codeGenInst(compiler);

        /* On stocke à l'adresse de la l-value */
        compiler.addInstruction(new STORE(
                Register.R1,
                getLeftOperand().getAdress()
        ));
    }


    @Override
    protected String getOperatorName() {
        return "=";
    }

}
