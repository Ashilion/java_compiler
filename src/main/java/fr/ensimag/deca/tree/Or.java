package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.*;
import org.antlr.v4.runtime.atn.SemanticContext;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Or extends AbstractOpBool {

    public Or(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected String getOperatorName() {
        return "||";
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère le code pour les opérandes droites et gauches */
        Location pos = this.getLocation();
        Label returnFalse = new Label("RETURN_FALSE"+pos.toStringEscape());
        Label firstFalse = new Label("FIRST_FALSE"+pos.toStringEscape());
        Label finOR = new Label("FIN_OR"+pos.toStringEscape());
        BooleanLiteral trueLiteral = new BooleanLiteral(true);
        BooleanLiteral falseLiteral = new BooleanLiteral(false);

        this.getLeftOperand().codeGenInst(compiler);
        compiler.addInstruction(new CMP(0, compiler.getRegisterManager().popRegister()));
        compiler.addInstruction(new BEQ(firstFalse)); // si le premier dans le ou est faux on test le 2e
        compiler.getRegisterManager().switchPoppedRegisters();

        // si c'est vrai on met 1 dans R1 pui on termine
        compiler.addInstruction(new LOAD(1, compiler.getRegisterManager().peekRegister()));
        compiler.addInstruction(new BRA(finOR));

        // on teste le 2e opérande
        compiler.addLabel(firstFalse);
        this.getRightOperand().codeGenInst(compiler);
        compiler.addInstruction(new CMP(0, compiler.getRegisterManager().popRegister()));
        compiler.addInstruction(new BEQ(returnFalse)); // si le deuxieme est faux on ret faux
        compiler.getRegisterManager().switchPoppedRegisters();

        compiler.addInstruction(new LOAD(1, compiler.getRegisterManager().peekRegister()));
        compiler.addInstruction(new BRA(finOR));

        compiler.addLabel(returnFalse);
        compiler.addInstruction(new LOAD(0, compiler.getRegisterManager().peekRegister()));

        compiler.addLabel(finOR);
    }

}
