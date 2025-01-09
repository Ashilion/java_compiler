package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import org.apache.commons.lang.Validate;

import java.io.PrintStream;

public class DeclMethod extends AbstractDeclMethod{
    final private AbstractIdentifier returnType;
    final private AbstractIdentifier methodName;
    final private ListParam listParam;

    private final ListDeclVar declVariables;
    private final ListInst inst;

    public DeclMethod(AbstractIdentifier returnType, AbstractIdentifier methodName,ListParam listParam, ListDeclVar declVariables, ListInst insts) {
        Validate.notNull(returnType);
        Validate.notNull(methodName);
        this.returnType = returnType;
        this.methodName = methodName;
        this.listParam = listParam;
        this.declVariables = declVariables;
        this.inst = insts;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        returnType.decompile(s);
        s.print(" ");
        methodName.decompile(s);
        s.print("(");
        listParam.decompile(s);
        s.println(") {");
        s.indent();
        declVariables.decompile(s);
        inst.decompile(s);
        s.unindent();
        s.println("}");

    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        returnType.prettyPrintChildren(s, prefix);
        methodName.prettyPrintChildren(s, prefix);
        listParam.prettyPrintChildren(s, prefix);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected void verifyDeclMethod(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void codeGenDeclMethod(DecacCompiler compiler) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
