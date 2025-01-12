package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.ima.pseudocode.instructions.STORE;

/**
 * Assignment, i.e. lvalue = expr.
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Assign extends AbstractBinaryExpr {

    @Override
    public AbstractIdentifier getLeftOperand() {
        // The cast succeeds by construction, as the leftOperand has been set
        // as an AbstractIdentifier by the constructor.
        return (AbstractIdentifier)super.getLeftOperand();
    }

    public Assign(AbstractIdentifier leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        /* On vérifie que le symbole est déclaré. */
        Type idType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);

        /* Cast implicit si nécessaire */
        getRightOperand().verifyExpr(compiler, localEnv, currentClass);
        Type.implicitCastIfNeeded(this, getRightOperand(), idType, compiler, localEnv, currentClass);

        /* Cast si c'est un int float */
        if ((getRightOperand().getType().isFloat() && idType.isInt())){
            ConvInt newChild = new ConvInt(getRightOperand());
            newChild.verifyExpr(compiler, localEnv, currentClass);
            this.replaceChildWith(getRightOperand(), newChild);
        }

        /* Car il a potentiellement changé à cause du cast implicite */
        Type expType = getRightOperand().getType();

        /* On vérifie que les types matchent */
        if (!idType.sameType(expType)) {
            throw new ContextualError(
                    "Le type de l'expression ne correspond pas à celui de l'identifiant "
                    + " (" + idType + " <- " + expType + ")",
                    getLocation()
            );
        }
        setType(idType);

        /* La valeur est modifiée */
        getLeftOperand().getExpDefinition().setModified(true);

        /*
         * La variable n'est pas utilisée, même dans le cas d'une affectation dans
         * une expression. En effet, dans le code suivant:
         * int x = 7;
         * int y = x = 7;
         *
         * dans y = x = 7, ça n'est pas x qui est évalué mais le 7
         */

        return getType();
    }

    @Override
    public KnownValue<?> applyOp(AbstractExpr leftVal, AbstractExpr rightVal) {
        throw new DecacInternalError(
                "[constant-folding] Pas d'opérateur pour le assign"
        );
    }

    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
                           ClassDefinition currentClass, Type returnType) throws ContextualError {
        verifyExpr(compiler, localEnv, currentClass);
        /*
         * Le verifyExpr va augmenter le compteur d'utilisation de
         * la variable, alors qu'en réalité une affectation n'est pas une
         * utilisation.
         * On le décrémente donc pour annuler cette modification.
         */
        getLeftOperand().getExpDefinition().removeUsage();
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère la partie droite */
        getRightOperand().codeGenInst(compiler);

        /* On stocke à l'adresse de la l-value */
        compiler.addInstruction(new STORE(
                compiler.getRegisterManager().popRegister(),
                getLeftOperand().getAdress()
        ));
        compiler.getRegisterManager().switchPoppedRegisters();
    }

    @Override
    public void optimizeBasic(DecacCompiler compiler) {
        /*
         * Si on est dans une branche, cela veut dire qu'on ne peut plus
         * considérer la variable comme connue.
         */
        if (compiler.getBasicOptimManager().isInBranch()) {
            getLeftOperand().getExpDefinition().setConstantValue(null);
        }

        /* Constant folding */
        AbstractExpr right = getRightOperand().tryConstantFolding(compiler);
        if (right == null) {
            getLeftOperand().getExpDefinition().setConstantValue(null);
            return;
        }

        setRightOperand(right);

        /*
         * On vérifie que la valeur de droite est connue.
         * On vérifie également que l'on est pas dans une branche (if ou while)
         */
        if (!right.isKnownValue() || !getLeftOperand().getDefinition().isExpression()) return;
        if (compiler.getBasicOptimManager().isInBranch()) return;

        getLeftOperand().getExpDefinition().setConstantValue((KnownValue<?>) right);
    }

    @Override
    public ListInst deadCodeRemoval(DecacCompiler compiler) {
        if (!getLeftOperand().getDefinition().isExpression()) return null;

        ExpDefinition def = getLeftOperand().getExpDefinition();

        /* On doit supprimer l'instruction donc liste vide */
        return !def.isUsed() ? new ListInst() : null;
    }


    @Override
    protected String getOperatorName() {
        return "=";
    }

}
