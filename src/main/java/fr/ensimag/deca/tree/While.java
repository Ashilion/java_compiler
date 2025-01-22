package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.labels.LabelManager;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.Label;
import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import org.apache.commons.lang.Validate;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class While extends AbstractInst {
    private AbstractExpr condition;
    private ListInst body;

    public AbstractExpr getCondition() {
        return condition;
    }

    public ListInst getBody() {
        return body;
    }

    public While(AbstractExpr condition, ListInst body) {
        Validate.notNull(condition);
        Validate.notNull(body);
        this.condition = condition;
        this.body = body;
    }

    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        Type type  = condition.verifyExpr(compiler, localEnv, currentClass);
        if(!type.isBoolean()){
            throw new ContextualError("Condition must be a boolean", getLocation());
        }
        body.verifyListInst(compiler, localEnv, currentClass, returnType);
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        LabelManager lblMngr = compiler.getLabelManager();

        Label condLabel = lblMngr.getWhileLabels().getCondLabel();
        Label finWhileLabel = lblMngr.getWhileLabels().getEndLabel();
        compiler.addLabel(condLabel);
        condition.codeGenInst(compiler);
        compiler.addInstruction(new CMP(0, compiler.getRegisterManager().popRegister()));
        compiler.addInstruction(new BEQ(finWhileLabel));
        compiler.getRegisterManager().switchPoppedRegisters();
        body.codeGenListInst(compiler);
        compiler.addInstruction(new BRA(condLabel));
        compiler.addLabel(finWhileLabel);
    }

    @Override
    public void optimizeBasic(DecacCompiler compiler) {
        /* Constant folding */
        compiler.getBasicOptimManager().setInBranch();
        AbstractExpr cond = condition.tryConstantFolding(compiler);
        body.optimizeBasic(compiler);
        compiler.getBasicOptimManager().outOfBranch();

        if (cond == null) return;
        this.condition = cond;
    }

    @Override
    public ListInst deadCodeRemoval(DecacCompiler compiler) {
        /* Si la condition n'est pas connue à la compilation, on ne peut rien faire */
        if (!condition.isKnownValue()) return null;

        /* Le check est fait au dessus */
        @SuppressWarnings("unchecked")
        KnownValue<Boolean> condVal = (KnownValue<Boolean>) condition;

        if (condVal.getValue()) {
            /* ToDo: lever warning, boucle infinie */
            return null;
        }

        /* On supprime tout le while, donc liste vide */
        return new ListInst();
    }


    @Override
    public void decompile(IndentPrintStream s) {
        s.print("while (");
        getCondition().decompile(s);
        s.println(") {");
        s.indent();
        getBody().decompile(s);
        s.unindent();
        if (s.isLastLine()) s.print("}");
        else s.println("}");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        condition.iter(f);
        body.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        condition.prettyPrint(s, prefix, false);
        body.prettyPrint(s, prefix, true);
    }

}
