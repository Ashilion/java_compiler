package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.ima.pseudocode.BinaryInstructionDValToReg;

import java.util.function.BiFunction;

/**
 * Arithmetic binary operations (+, -, /, ...)
 * 
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractOpArith extends AbstractBinaryExpr {

    public AbstractOpArith(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {

        super.verifyExpr(compiler, localEnv, currentClass);
        setType(getLeftOperand().getType());
        return getType();
    }

    /**
     * Utilisé pour les optimisations, car la visibilité de codeGenInst est en
     * protected (donc pas accessible depuis le package optim).
     * ToDo: changer la signature des codegen en public
     * @param child Le fils pour lequel il faut générer le code
     * @param compiler
     */
    public void codeGenChild(AbstractExpr child, DecacCompiler compiler) {
        child.codeGenInst(compiler);
    }

    public abstract Class<? extends BinaryInstructionDValToReg> getImaInstructionClass();

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /*
         * Le patron est toujours le même pour les opérateurs
         * arithmétiques:
         *  1 - On génère le résultat de l'opérande droit
         *  2 - On l'empile
         *  3 - On génère le résultat de l'opérande gauche
         *  4 - On applique l'opération (donc dans la sous-classe fille)
         */
        getLeftOperand().codeGenInst(compiler);
        getRightOperand().codeGenInst(compiler);

        // Chaque classe fille implémentera sa partie spécifique

    }

    public abstract BiFunction<Integer, Integer, KnownValue<Integer>> getOperationInt();
    public abstract BiFunction<Float, Float, KnownValue<Float>> getOperationFloat();


    @Override
    public KnownValue<?> applyOp(AbstractExpr leftVal, AbstractExpr rightVal) {
        KnownValue<?> left = (KnownValue<?>) leftVal;
        KnownValue<?> right = (KnownValue<?>) rightVal;

        if (left.isInt() && right.isInt()) {
            return getOperationInt().apply((Integer) left.getValue(), (Integer) right.getValue());
        } else if (left.isFloat() || right.isFloat()) {
            return getOperationFloat().apply((Float) left.getValue(), (Float) right.getValue());
        } else {
            throw new DecacInternalError(
                    "[constant-folding] Types incompatibles pour l'addition: "
                            + left.getType() + " + " + right.getType()
            );
        }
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
}
