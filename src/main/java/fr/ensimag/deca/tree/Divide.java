package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.DIV;
import fr.ensimag.ima.pseudocode.instructions.QUO;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Divide extends AbstractOpArith {
    public Divide(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
                           ClassDefinition currentClass) throws ContextualError {
        /*
         * Cas spécifique de la division pour ima: on a 2 instructions distinctes
         * pour la division:
         *  - DIV entre 2 float
         *  - QUO entre 2 int.
         *
         * Pour l'instant, tant qu'on a pas le cast, on vérifie que les 2 opérandes
         * ont le même type.
         *
         * ToDo: convertir le int en float si les types sont différents
         */
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);

        if (!leftType.sameType(rightType)) {
            throw new ContextualError(
                    "les deux opérandes n'ont pas le même type",
                    getLocation()
            );
        }
        setType(leftType);

        return getType();
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère le code pour les opérandes droites et gauches */
        super.codeGenInst(compiler);

        /*
         * On prend en compte le fait d'avoir 2 instructions en fonction
         * du type des opérandes.
         * Contrairement à verifyExpr, il n'y aura rien à changer ici
         * lorsqu'on aura les cast car le type de l'expression sera correct.
         */
        if (getType().isInt()) {
            compiler.addInstruction(new QUO(new RegisterOffset(0, GPRegister.SP), GPRegister.R1));
        } else {
            compiler.addInstruction(new DIV(new RegisterOffset(0, GPRegister.SP), GPRegister.R1));
        }
        compiler.addInstruction(new SUBSP(1), "dépilage");
    }

    @Override
    protected String getOperatorName() {
        return "/";
    }

}
