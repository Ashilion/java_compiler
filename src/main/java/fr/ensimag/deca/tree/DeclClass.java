package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;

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

    public void addMember(SymbolTable.Symbol name, MethodDefinition method) throws EnvironmentExp.DoubleDefException {
        className.getClassDefinition().addMember(name, method);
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
            throw new ContextualError(
                    "The extended class (" + superClass.getName() + ") does not exist",
                    getLocation()
            );
        }
        if(!superClassTypeDef.isClass()){
            throw new ContextualError(
                    "Cannot extend non-object type (" + superClass.getName() + ")",
                    getLocation()
            );
        }
        ClassDefinition superClassDef = (ClassDefinition)superClassTypeDef;
        superClass.setDefinition(superClassDef);

        ClassType declaredType = new ClassType(className.getName() ,getLocation(),superClassDef);
        className.setDefinition(declaredType.getDefinition());
        declaredType.getDefinition().setInitLabel(new Label(className.getName() + ".init"));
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
        ClassDefinition selfDef = this.className.getClassDefinition();
        selfDef.setParentAllMethods(selfDef.getSuperClass().getAllMethods());
        body.verifyClassMembers(compiler, selfDef);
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

    @Override
    protected void codeGenMethodTable(DecacCompiler compiler){
        compiler.addComment("construction de la table des méthode de " + className.getName());

        // Adresse de la super class
        if(superClass == null){
            compiler.addInstruction(new LOAD(new NullOperand(), Register.R0));
        }
        else{
            int superIndex = superClass.getClassDefinition().getIndex();
            RegisterOffset offsetSuperclass = new RegisterOffset(superIndex, Register.GB);
            compiler.addInstruction(new LEA(offsetSuperclass, Register.R0));
        }
        RegisterOffset offset = new RegisterOffset(this.className.getDefinition().getIndex(), Register.GB);
        compiler.addInstruction(new STORE(Register.R0,offset));

        // Méthode:

        /* On commence à 1 car le 0 est l'addresse de la super class (cf. ci-dessus) */
        int compteur = 1;
        for (MethodDefinition m : className.getClassDefinition().getAllMethods() ){
            //label de chaque methode
            int methodIndex = this.className.getDefinition().getIndex() + compteur;
            m.setOffsetTable(compteur);
            RegisterOffset methodOffset = new RegisterOffset(methodIndex, Register.GB);
            compiler.addInstruction(new LOAD(new LabelOperand(m.getLabel()), Register.R0));
            compiler.addInstruction(new STORE(Register.R0, methodOffset));
            compteur++;
        }
    }

    public void codeGenInitMethode(DecacCompiler compiler){
        compiler.addLabel(this.className.getClassDefinition().getInitLabel());
        // hum... super class  => Object est nul ?

        if(superClass != null && this.superClass.getClassDefinition().getSuperClass() != null){
            /* On doit charger la self ref car BSR va augmenter la pile */
            RegisterOffset self = new RegisterOffset(-2, Register.LB);
            GPRegister reg = Register.R0;
            compiler.addInstruction(new LOAD(self, reg));

            /* Pour l'instant très couteux */
            compiler.addInstruction(new PUSH(reg));
            compiler.getTstoManager().addPush(3);
            compiler.addInstruction(new BSR(this.superClass.getClassDefinition().getInitLabel()));
            compiler.addInstruction(new SUBSP(1));
            compiler.getTstoManager().addPop(3);
        }
        compiler.getRegisterManager().contextSwitchStart();
        body.codeGenInit(compiler);
        compiler.getRegisterManager().contextSwitchEnd();
        body.codeGenMethods(compiler);
    }

}
