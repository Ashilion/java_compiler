package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.PUSH;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractOpBool extends AbstractBinaryExpr {

    public AbstractOpBool(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);

        /* On vérifie que les expressions sont des nombres */
        if (!leftType.isBoolean()) {
            throw new ContextualError(
                    "L'expression " + getLeftOperand().decompile() + " n'est pas un boolean",
                    getLeftOperand().getLocation()
            );
        }

        if (!rightType.isBoolean()) {
            throw new ContextualError(
                    "L'expression " + getRightOperand().decompile() + " n'est pas un boolean",
                    getRightOperand().getLocation()
            );
        }

        setType(compiler.environmentType.BOOLEAN);
        return compiler.environmentType.BOOLEAN;
    }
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
        getRightOperand().codeGenInst(compiler);
        compiler.addInstruction(new PUSH(GPRegister.R1));
        getLeftOperand().codeGenInst(compiler);

        // Chaque classe fille implémentera sa partie spécifique

    }

}
