package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.RegisterManager;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.DecacCompiler;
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
        // as an AbstractIdentifier by the constructor.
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
        getRightOperand().verifyExpr(compiler, localEnv, currentClass);
        Type.implicitCastIfNeeded(this, getRightOperand(), idType, compiler, localEnv, currentClass);

        /* Car il a potentiellement changé à cause du cast implicite */
        Type expType = getRightOperand().getType();

        /* On vérifie que les types matchent */
        if (!idType.canBeAssignedWith(expType)) {
            throw new ContextualError(
                    "Expression's type doesn't match the identifier's type "
                    + " (" + idType + " receives " + expType + ")",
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
