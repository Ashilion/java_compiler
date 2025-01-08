package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.DivisionByZeroError;
import fr.ensimag.deca.codegen.ErrorManager;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.DIV;
import fr.ensimag.ima.pseudocode.instructions.QUO;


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

        // partie de droite le plus récent - libéré
        GPRegister rightReg = compiler.getRegisterManager().popRegister();
        // partie de gauche ou le resultat sera stocké - reste utilisé
        GPRegister leftReg = compiler.getRegisterManager().peekRegister();

        /*
         * On prend en compte le fait d'avoir 2 instructions en fonction
         * du type des opérandes.
         * Contrairement à verifyExpr, il n'y aura rien à changer ici
         * lorsqu'on aura les cast car le type de l'expression sera correct.
         */
        if (getType().isInt()) {
            compiler.addInstruction(new QUO(rightReg, leftReg));
        } else {
            compiler.addInstruction(new DIV(rightReg, leftReg));
        }
        compiler.getErrorManager().addBOV(DivisionByZeroError.getInstance(), compiler);
        compiler.getRegisterManager().switchPoppedRegisters();
    }

    @Override
    protected String getOperatorName() {
        return "/";
    }

}
