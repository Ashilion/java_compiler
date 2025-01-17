package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import org.apache.commons.lang.Validate;

import java.io.PrintStream;

public class DeclField extends AbstractDeclField{

    final private AbstractIdentifier type;
    final private AbstractIdentifier varName;
    private AbstractInitialization initialization;
    final private Visibility visibility;

    public DeclField(AbstractIdentifier type, AbstractIdentifier varName, AbstractInitialization initialization, Visibility visibility) {
        Validate.notNull(type);
        Validate.notNull(varName);
        Validate.notNull(initialization);
        this.type = type;
        this.varName = varName;
        this.initialization = initialization;
        this.visibility = visibility;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print(String.valueOf(this.visibility).equalsIgnoreCase("public") ? "" :String.valueOf(this.visibility).toLowerCase() );
        s.print(" ");
        type.decompile(s);
        s.print(" ");
        varName.decompile(s);
        if (this.initialization.exists()){
            s.print(" = ");
            initialization.decompile(s);
        }
        s.print(";");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrintChildren(s, prefix);
        varName.prettyPrintChildren(s, prefix);
        initialization.prettyPrintChildren(s, prefix);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        type.iterChildren(f);
        varName.iterChildren(f);
        initialization.iterChildren(f);
    }

    @Override
    protected void verifyDeclFieldMembers(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        Visibility visibility = this.visibility;

        Type fieldType = type.verifyType(compiler);
        if (fieldType == null || fieldType.isVoid()) {
            throw new ContextualError("A field cannot have no type or void type", getLocation());
        }

        SymbolTable.Symbol fieldSymbol = this.varName.getName();

        ClassDefinition parentClass = currentClass.getSuperClass();
        while (parentClass != null) {
            ExpDefinition parentDef = parentClass.getMembers().get(fieldSymbol);

            if (parentDef!=null && !parentDef.isField()) {
                throw new ContextualError(
                        "Field '" + fieldSymbol.getName() + "' is already defined in a parent class and is not a field",
                        getLocation()
                );
            }

            parentClass = parentClass.getSuperClass();
        }

    }


    @Override
    protected void verifyDeclFieldBody(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        /* On créé la définition de l'attribut */
        Type declaredType = type.verifyType(compiler);
        EnvironmentExp localEnv = currentClass.getMembers();

        if(declaredType.isVoid()){
            throw new ContextualError("Type of variable cannot be void",this.getLocation());
        }
        FieldDefinition def = new FieldDefinition(declaredType, getLocation(), visibility, currentClass, currentClass.getTotalNumberOfFields() + 1);
        varName.setDefinition(def);

        /* On vérifie l'initialisation */
        initialization.verifyInitialization(compiler, declaredType, localEnv, currentClass);

        /* Pour les warnings */
        if (!initialization.exists()){
            if(declaredType.isInt()) {
                IntLiteral val = new IntLiteral(0);
                val.verifyExpr(compiler, localEnv, currentClass);
                initialization = new Initialization(val);
                initialization.setLocation(this.getLocation());
            }
            else if(declaredType.isFloat()) {
                FloatLiteral val = new FloatLiteral(0);
                val.verifyExpr(compiler, localEnv, currentClass);
                initialization = new Initialization(val);
                initialization.setLocation(this.getLocation());
            }
            else if(declaredType.isClass()) {
                Null val = new Null();
                val.setType(declaredType);
                initialization = new Initialization(val);
                initialization.setLocation(this.getLocation());
            }
            else{
                throw new DecacInternalError(
                        "La variable "+ this.varName.getName()+" n'est pas de meme type que " + declaredType.getName()
                        + " et cela n'a pas été détecté avant");
            }
            initialization.verifyInitialization(compiler, declaredType, localEnv, currentClass);
        }

        /*
         * On essaie d'ajouter la variable au contexte courant en vérifiant qu'une variable du même nom
         * n'y est pas déjà déclarée.
         */
        try {
            localEnv.declare(varName.getName(), def);
            currentClass.incNumberOfFields();
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError(
                    "L'attribut " + varName.getName() + " est déjà déclaré !",
                    getLocation()
            );
        }
    }

    @Override
    public void codeGenInit(DecacCompiler compiler) {
        initialization.codeGenInitialization(compiler);
        GPRegister reg = compiler.getRegisterManager().popRegister();
        compiler.addInstruction(new LOAD(new RegisterOffset(-2, Register.LB), Register.R0));
        compiler.addInstruction(new STORE(reg, new RegisterOffset(this.varName.getFieldDefinition().getIndex(), Register.R0)));
        compiler.getRegisterManager().switchPoppedRegisters();
    }
}
