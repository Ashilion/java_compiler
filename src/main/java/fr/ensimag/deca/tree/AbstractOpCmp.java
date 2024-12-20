package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractOpCmp extends AbstractBinaryExpr {

    public AbstractOpCmp(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {

        super.verifyExpr(compiler, localEnv, currentClass);
        setType(compiler.environmentType.BOOLEAN);
        return getType();

    }

    //TODO factoriser : même chose que codeGen de opArith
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
        compiler.addInstruction(new CMP(new RegisterOffset(0, GPRegister.SP), GPRegister.R1));

        // Chaque classe fille implémentera sa partie spécifique

    }

}
