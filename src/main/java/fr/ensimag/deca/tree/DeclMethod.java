package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.NoReturnError;
import fr.ensimag.deca.context.*;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.instructions.BSR;
import fr.ensimag.ima.pseudocode.instructions.RTS;
import org.apache.commons.lang.Validate;

import java.io.PrintStream;

public class DeclMethod extends AbstractDeclMethod{
    final private AbstractIdentifier returnType;
    final private AbstractIdentifier methodName;

    final private ListParam listParam;
    private final ListDeclVar declVariables;
    private final ListInst inst;

    /* Juste pour le decompile */
    private boolean isAsm = false;

    public ListParam getListParam() {
        return listParam;
    }

    public AbstractIdentifier getReturnType() {
        return returnType;
    }

    public void setAsm() {
        this.isAsm = true;
    }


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
        if (!this.isAsm) s.println(") {");
        else s.println(") ");
        s.indent();
        declVariables.decompile(s);
        inst.decompile(s);
        s.unindent();
        if (!this.isAsm) s.println("}");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        returnType.prettyPrintChildren(s, prefix);
        methodName.prettyPrintChildren(s, prefix);
        listParam.prettyPrintChildren(s, prefix);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        returnType.iterChildren(f);
        methodName.iterChildren(f);
        listParam.iterChildren(f);
    }

    @Override
    protected void verifyDeclMethodMembers(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        Type declaredReturnType = returnType.verifyType(compiler);
        listParam.verifyListParamMembers(compiler);
        EnvironmentExp localEnv = currentClass.getMembers();
        SymbolTable.Symbol methodSymbol = this.methodName.getName();
        if(localEnv.getCurrentLevel(methodSymbol) != null) {
            throw new ContextualError("Cannot redefine method in the same class", getLocation());
        }

        //vérification dans les parents si la methode est redéfinie ou non
        Signature signature = new Signature();
        for(Param p : this.listParam.getList()){
            signature.add(p.getIdentifier().getDefinition().getType());
        }

        ClassDefinition parent = currentClass.getSuperClass();

        //on crée la nouvelle méthode définition
        MethodDefinition methDef = new MethodDefinition(declaredReturnType, getLocation(), signature, currentClass.getNumberOfMethods() );
        methodName.setDefinition(methDef);
        methDef.setLabel(new Label("code."+currentClass.getType().getName().getName()+"."+methodName.getName()));
        methDef.setLabelFin(new Label("fin."+currentClass.getType().getName().getName()+"."+methodName.getName()));
        currentClass.setCurrentEndMethodLabel(methDef.getLabelFin());
        currentClass.incNumberOfMethods();

        ExpDefinition parentDef = parent.getMembers().get(methodSymbol);
        if(parentDef!=null && parentDef.isMethod()){
            //La classe est déja presente dans une classe parente

            //vérification de la signature
            MethodDefinition parentMethDef = (MethodDefinition)parentDef;
            Signature parentSignature = parentMethDef.getSignature();

            if(!signature.equals(parentSignature)){
                throw new ContextualError("Cannot redefine method with a different signature", getLocation());
            }

            //verification type de retour est un sous type du type de retour de la classe main
            if(declaredReturnType.isClass() && parentMethDef.getType().isClass()){
                ClassType parentType = (ClassType)parentMethDef.getType();
                ClassType returnType = (ClassType)declaredReturnType;
                if(!returnType.isSubClassOf(parentType) && !parentMethDef.getType().sameType(declaredReturnType)){
                    throw new ContextualError("Cannot redefine method with a different return type (or a type that isnt a subclass)", getLocation());
                }
            } else if (!parentMethDef.getType().sameType(declaredReturnType)) {
                throw new ContextualError("Cannot redefine method with a different return type", getLocation());
            }

            /* On récupère la position de la méthode dans la classe parent */
            int idxInParent = parent.getAllMethods().indexOf(parentMethDef);
            currentClass.getAllMethods().set(idxInParent, methDef);
        }
        else if(parentDef!=null && parentDef.isField()){
            throw new ContextualError("Cannot define method with the name of a field", getLocation());
        } else {
            /* Cas où la méthode est nouvelle et n'existait pas dans la classe mère */
            currentClass.getAllMethods().addLast(methDef);
        }

        /*
         * On essaie d'ajouter la methode au contexte courant en vérifiant qu'une methode (et field ?) du même nom
         * n'y est pas déjà déclarée.
         */
        try {
            localEnv.declare(methodSymbol, methDef);
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError(
                    "Variable " + methodSymbol.getName() + " is already declared.",
                    getLocation()
            );
        }

    }

    @Override
    protected void verifyDeclMethodBody(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError{
        ExpDefinition parentDef = currentClass.getSuperClass().getMembers().get(this.methodName.getName());
        if(parentDef!=null && parentDef.isField()) throw new ContextualError("Cannot define method with the name of a field", getLocation());
        EnvironmentExp paramEnv = new EnvironmentExp(currentClass.getMembers());
        currentClass.setCurrentEndMethodLabel(methodName.getMethodDefinition().getLabelFin());
        listParam.verifyParameters(compiler, paramEnv);
        declVariables.verifyListDeclVariable(compiler, paramEnv, currentClass);
        inst.verifyListInst(compiler, paramEnv, currentClass, returnType.getType());

    }

    @Override
    public void codeGenDeclMethod(DecacCompiler compiler) {
        compiler.addLabel(this.methodName.getMethodDefinition().getLabel());

        /* Si méthode asm on ne fait rien d'autre que mettre l'assembleur écrit */
        if (this.isAsm) {
            inst.codeGenListInst(compiler);
            return;
        }

        // Sauvegarde des registres
        compiler.getTstoManager().start(compiler);
        compiler.getRegisterManager().contextSwitchStart();
        declVariables.codeGenDeclVar(compiler);
        inst.codeGenListInst(compiler);

        if(!this.methodName.getMethodDefinition().getType().isVoid()){
            compiler.getErrorManager().addBRA(NoReturnError.getInstance(), compiler);
        }
        compiler.addLabel(this.methodName.getMethodDefinition().getLabelFin());
        compiler.getRegisterManager().contextSwitchEnd();
        compiler.addInstruction(new RTS());

        compiler.getTstoManager().genCodeTsto(compiler);

        compiler.getRegisterManager().checkNoLeak(methodName.getName().getName());
    }
}
