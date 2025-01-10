package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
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
            throw new ContextualError("L’expression évaluée dans la condition du while doit-être de type booléen", getLocation());
        }
        body.verifyListInst(compiler, localEnv, currentClass, returnType);
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        Location pos = getLocation();
        Label condLabel = new Label("CONDITION"+pos.toStringEscape());
        Label finWhileLabel = new Label("FIN_WHILE"+pos.toStringEscape());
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

        /* Constant folding */
        AbstractExpr cond = condition.tryConstantFolding();
        if (cond == null) return;

        this.condition = cond;

        /* ToDo: dead-code removal ici */
    }


    @Override
    public void decompile(IndentPrintStream s) {
        s.print("while (");
        getCondition().decompile(s);
        s.println(") {");
        s.indent();
        getBody().decompile(s);
        s.unindent();
        s.println("}");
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
