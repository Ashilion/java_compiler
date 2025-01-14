package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.labels.LabelManager;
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
        LabelManager lblMngr = compiler.getLabelManager();
        Label returnTrue = lblMngr.getOpBoolLabels().getTrueLabel();
        Label finOR = lblMngr.getOpBoolLabels().getEndLabel();

        this.getLeftOperand().codeGenInst(compiler);
        compiler.addInstruction(new CMP(1, compiler.getRegisterManager().popRegister()));

        /* Si le premier est vrai, inutile d'évaluer le deuxième */
        compiler.addInstruction(new BEQ(returnTrue));
        compiler.getRegisterManager().switchPoppedRegisters();

        // Sinon on teste le deuxième
        this.getRightOperand().codeGenInst(compiler);
        compiler.addInstruction(new CMP(1, compiler.getRegisterManager().popRegister()));
        compiler.addInstruction(new BEQ(returnTrue)); // si le deuxieme est vrai, on return true
        compiler.getRegisterManager().switchPoppedRegisters();

        // Si on arrive ici, l'expr est fausse
        compiler.addInstruction(new LOAD(0, compiler.getRegisterManager().peekRegister()));
        compiler.addInstruction(new BRA(finOR));

        compiler.addLabel(returnTrue);
        compiler.addInstruction(new LOAD(1, compiler.getRegisterManager().peekRegister()));

        compiler.addLabel(finOR);
    }

}
