package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.INT;

/**
 * Conversion of a float into an int. Used for explicit conversions.
 * 
 * @author gl52
 * @date 06/01/2025
 */

// ToDo: ne pas le supprimer on en aura besoin pour (int) x avec x float
public class ConvInt extends AbstractUnaryExpr {
    public ConvInt(AbstractExpr operand) {
        super(operand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) {

        /* Ne fonctionne que sur des expressions entières */
        if (!getOperand().getType().isFloat()) {
            /* erreur interne */
            throw new DecacInternalError(
                    "appel d'un cast implicite sur autre chose qu'un float"
            );
        }
        setType(compiler.environmentType.INT);

        return getType();
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* Il suffit de générer l'expression et de la convertir */
        getOperand().codeGenInst(compiler);

        /* On convertit la valeur de l'ACC */
        GPRegister register = compiler.getRegisterManager().peekRegister();
        compiler.addInstruction(new INT(register,register));
    }


    @Override
    protected String getOperatorName() {
        return "/* conv int */";
    }

}
