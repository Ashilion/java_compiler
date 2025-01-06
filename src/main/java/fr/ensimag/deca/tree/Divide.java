package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.DivisionByZeroError;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BOV;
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
        compiler.addInstruction(new BOV(DivisionByZeroError.getInstance().getLabel(compiler)));
        compiler.addInstruction(new SUBSP(1));
    }

    @Override
    protected String getOperatorName() {
        return "/";
    }

}
