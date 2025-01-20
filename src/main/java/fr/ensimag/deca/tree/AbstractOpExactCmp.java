package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractOpExactCmp extends AbstractOpCmp {

    public AbstractOpExactCmp(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
                           ClassDefinition currentClass) throws ContextualError {
        /*
         * On doit override car on ne compare pas nécessairement que des nombres.
         * Par exemple:
         * toto == null (avec toto une instance d'une classe)
         */

        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);

        /*
         * Donc si on ne compare pas des classes entre elles (ou avec null),
         * on compare forcément des nombres (AbstractBinaryExpr implémente les
         * vérifications nécessaires, d'où le super).
         */
        if (!(leftType.isClassOrNull() && rightType.isClassOrNull())) {
            super.verifyExpr(compiler, localEnv, currentClass);
        }

        setType(compiler.environmentType.BOOLEAN);
        return getType();

    }
}
