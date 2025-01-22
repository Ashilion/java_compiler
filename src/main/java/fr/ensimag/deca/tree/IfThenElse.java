package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import org.apache.commons.lang.Validate;

/**
 * Full if/else if/else statement.
 *
 * @author gl52
 * @date 01/01/2025
 */
public class IfThenElse extends AbstractInst {
    
    private AbstractExpr condition;
    private final ListInst thenBranch;
    private ListInst elseBranch;

    public void setElseBranch(ListInst elseBranch) {
        Validate.notNull(elseBranch);
        this.elseBranch = elseBranch;
    }

    public ListInst getElseBranch() {
        return this.elseBranch;
    }


    public IfThenElse(AbstractExpr condition, ListInst thenBranch, ListInst elseBranch) {
        Validate.notNull(condition);
        Validate.notNull(thenBranch);
        Validate.notNull(elseBranch);
        this.condition = condition;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }
    
    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        Type type  = condition.verifyExpr(compiler, localEnv, currentClass);
        if(type != compiler.environmentType.BOOLEAN){
            throw new ContextualError("L’expression évaluée dans la condition du if doit-être de type booléen", getLocation());
        }
        thenBranch.verifyListInst(compiler, localEnv, currentClass, returnType);
        elseBranch.verifyListInst(compiler, localEnv, currentClass, returnType);

    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        Location pos = this.getLocation();
        Label elseLabel = new Label("END_IF"+pos.toStringEscape());
        Label finLabel = new Label("FIN"+pos.toStringEscape());
        condition.codeGenInst(compiler);
        compiler.addInstruction(new CMP(0, compiler.getRegisterManager().popRegister()));
        compiler.getRegisterManager().switchPoppedRegisters();
        compiler.addInstruction(new BEQ(elseLabel));
        thenBranch.codeGenListInst(compiler);
        compiler.addInstruction(new BRA(finLabel));
        compiler.addLabel(elseLabel);
        elseBranch.codeGenListInst(compiler);
        compiler.addLabel(finLabel);
    }

    @Override
    public void optimizeBasic(DecacCompiler compiler) {
        compiler.getBasicOptimManager().setInBranch();
        /* Constant folding */
        AbstractExpr cond = condition.tryConstantFolding(compiler);
        compiler.getBasicOptimManager().setInBranch();
        if (cond == null) return;

        this.condition = cond;
        thenBranch.optimizeBasic(compiler);
        elseBranch.optimizeBasic(compiler);
        compiler.getBasicOptimManager().outOfBranch();
    }


    @Override
    public ListInst deadCodeRemoval(DecacCompiler compiler) {
        /* Si la condition n'est pas connue à la compilation, on ne peut rien faire */
        if (!condition.isKnownValue()) return null;

        /* Le check est fait au dessus */
        @SuppressWarnings("unchecked")
        KnownValue<Boolean> condVal = (KnownValue<Boolean>) condition;

        return condVal.getValue() ? thenBranch : elseBranch;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("if (");
        condition.decompile(s);
        s.println(") {");
        s.indent();
        thenBranch.decompile(s);
        s.unindent();
        s.print("} else {");
        s.println();
        s.indent();
        elseBranch.decompile(s);
        s.unindent();
        if (s.isLastLine()) s.print("}");
        else s.println("}");
    }

    @Override
    protected
    void iterChildren(TreeFunction f) {
        condition.iter(f);
        thenBranch.iter(f);
        elseBranch.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        condition.prettyPrint(s, prefix, false);
        thenBranch.prettyPrint(s, prefix, false);
        elseBranch.prettyPrint(s, prefix, true);
    }
}
