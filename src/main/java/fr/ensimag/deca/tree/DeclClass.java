package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.LabelOperand;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LEA;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import java.io.PrintStream;

/**
 * Declaration of a class (<code>class name extends superClass {members}<code>).
 * 
 * @author gl52
 * @date 01/01/2025
 */
public class DeclClass extends AbstractDeclClass {
    public DeclClass(AbstractIdentifier className, AbstractIdentifier superClass, ClassBody body) {
        super(className, superClass, body);
    }


    @Override
    public void decompile(IndentPrintStream s) {
        s.print("class ");
        className.decompile(s);
        s.print(" extends ");
        superClass.decompile(s);
        s.println(" {");
        s.indent();
        body.decompile(s);
        s.unindent();
        s.println("}");
    }

    @Override
    protected void verifyClass(DecacCompiler compiler) throws ContextualError {
        TypeDefinition superClassTypeDef = compiler.environmentType.getTypeDefinition(superClass.getName());
        if(superClassTypeDef == null) {
            throw new ContextualError("The extended class does not exist", getLocation());
        }
        if(!superClassTypeDef.isClass()){
            throw new ContextualError("Cannot extend not object type", getLocation());
        }
        ClassDefinition superClassDef = (ClassDefinition)superClassTypeDef;
        superClass.setDefinition(superClassDef);

        ClassType declaredType = new ClassType(className.getName() ,getLocation(),superClassDef);
        className.setDefinition(declaredType.getDefinition());
        try{
            compiler.environmentType.declareClass(declaredType.getName(), declaredType.getDefinition());
        }catch(EnvironmentType.DoubleClassDefException e){
            throw new ContextualError(
                    "The class " + className.getName() + " is already declared !",
                    getLocation()
            );
        }

    }

    @Override
        protected void verifyClassMembers(DecacCompiler compiler)
            throws ContextualError {
        body.verifyClassMembers(compiler,this.className.getClassDefinition());
    }
    
    @Override
    protected void verifyClassBody(DecacCompiler compiler) throws ContextualError {
        body.verifyClassBody(compiler,this.className.getClassDefinition());
    }


    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        className.prettyPrint(s, prefix, false);
        superClass.prettyPrint(s, prefix, false);
        body.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        className.iterChildren(f);
        superClass.iterChildren(f);
        body.iterChildren(f);
    }

}
