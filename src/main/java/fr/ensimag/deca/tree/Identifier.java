package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.NullDerefError;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;

/**
 * Deca Identifier
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Identifier extends AbstractIdentifier {
    
    @Override
    protected void checkDecoration() {
        if (getDefinition() == null) {
            throw new DecacInternalError("Identifier " + this.getName() + " has no attached Definition");
        }
    }

    @Override
    boolean isAffectable() {
        return true;
    }

    @Override
    public Definition getDefinition() {
        return definition;
    }

    /**
     * Like {@link #getDefinition()}, but works only if the definition is a
     * ClassDefinition.
     * 
     * This method essentially performs a cast, but throws an explicit exception
     * when the cast fails.
     * 
     * @throws DecacInternalError
     *             if the definition is not a class definition.
     */
    @Override
    public ClassDefinition getClassDefinition() {
        try {
            return (ClassDefinition) definition;
        } catch (ClassCastException e) {
            throw new DecacInternalError(
                    "Identifier "
                            + getName()
                            + " is not a class identifier, you can't call getClassDefinition on it");
        }
    }

    /**
     * Like {@link #getDefinition()}, but works only if the definition is a
     * MethodDefinition.
     * 
     * This method essentially performs a cast, but throws an explicit exception
     * when the cast fails.
     * 
     * @throws DecacInternalError
     *             if the definition is not a method definition.
     */
    @Override
    public MethodDefinition getMethodDefinition() {
        try {
            return (MethodDefinition) definition;
        } catch (ClassCastException e) {
            throw new DecacInternalError(
                    "Identifier "
                            + getName()
                            + " is not a method identifier, you can't call getMethodDefinition on it");
        }
    }

    /**
     * Like {@link #getDefinition()}, but works only if the definition is a
     * FieldDefinition.
     * 
     * This method essentially performs a cast, but throws an explicit exception
     * when the cast fails.
     * 
     * @throws DecacInternalError
     *             if the definition is not a field definition.
     */
    @Override
    public FieldDefinition getFieldDefinition() {
        try {
            return (FieldDefinition) definition;
        } catch (ClassCastException e) {
            throw new DecacInternalError(
                    "Identifier "
                            + getName()
                            + " is not a field identifier, you can't call getFieldDefinition on it");
        }
    }

    /**
     * Like {@link #getDefinition()}, but works only if the definition is a
     * VariableDefinition.
     * 
     * This method essentially performs a cast, but throws an explicit exception
     * when the cast fails.
     * 
     * @throws DecacInternalError
     *             if the definition is not a field definition.
     */
    @Override
    public VariableDefinition getVariableDefinition() {
        try {
            return (VariableDefinition) definition;
        } catch (ClassCastException e) {
            throw new DecacInternalError(
                    "Identifier "
                            + getName()
                            + " is not a variable identifier, you can't call getVariableDefinition on it");
        }
    }

    /**
     * Like {@link #getDefinition()}, but works only if the definition is a ExpDefinition.
     * 
     * This method essentially performs a cast, but throws an explicit exception
     * when the cast fails.
     * 
     * @throws DecacInternalError
     *             if the definition is not a field definition.
     */
    @Override
    public ExpDefinition getExpDefinition() {
        try {
            return (ExpDefinition) definition;
        } catch (ClassCastException e) {
            throw new DecacInternalError(
                    "Identifier "
                            + getName()
                            + " is not a Exp identifier, you can't call getExpDefinition on it");
        }
    }

    @Override
    public void setDefinition(Definition definition) {
        this.definition = definition;
    }

    @Override
    public Symbol getName() {
        return name;
    }

    private Symbol name;


    public Identifier(Symbol name) {
        Validate.notNull(name);
        this.name = name;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        /* On vérifie qu'il existe */
        ExpDefinition def = localEnv.get(name);
        if (def == null) {
                throw new ContextualError(
                        "Identifier " + name + " is not declared.",
                        getLocation()
                );
        }
        setDefinition(def);
        setType(def.getType());

        /* verifyExpr ne sera appelé que lorsque l'identifier est utilisé dans une expression, donc utilisé */
        def.addUsage();

        return getType();
    }

    /**
     * Implements non-terminal "type" of [SyntaxeContextuelle] in the 3 passes
     * @param compiler contains "env_types" attribute
     */
    @Override
    public Type verifyType(DecacCompiler compiler) throws ContextualError {
        Definition d = getDefinition();
        if (d == null) {
            d=compiler.environmentType.getTypeDefinition(name);
            if (d == null) {
                throw new ContextualError("Type not declared",this.getLocation());
            }

            setDefinition(d);
        }
        setType(d.getType());
        return getType();
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {

        /* On charge la variable à partir de son adresse calculée */
        if (!definition.isExpression()) {
            throw new DecacInternalError("Identifier " + getName() + " is not an expression");
        }

        else if (definition.isVariable()) {
            Logger.getLogger(DecacCompiler.class).info("Identifier " + getName() + " is a var");
            int offset = getVariableDefinition().getOffset();
            GPRegister reg = compiler.getRegisterManager().getAvailableRegister();
            compiler.addInstruction(new LOAD(new RegisterOffset(offset, Register.LB), reg));
        }
        else if(definition.isParam()){
            Logger.getLogger(DecacCompiler.class).info("Identifier " + getName() + " is a param");
            ParamDefinition pd = (ParamDefinition) definition;
            int offset = pd.getOffset();
            GPRegister reg = compiler.getRegisterManager().getAvailableRegister();
            compiler.addInstruction(new LOAD(new RegisterOffset(offset, Register.LB), reg));
        }
        else if(definition.isField()){
            Logger.getLogger(DecacCompiler.class).info("Identifier " + getName() + " is a field");

            int offset = getFieldDefinition().getIndex();
            RegisterOffset self = new RegisterOffset(-2, Register.LB);
            GPRegister reg = compiler.getRegisterManager().getAvailableRegister();

            compiler.addInstruction(new LOAD(self, reg));
            RegisterOffset fieldAdr = new RegisterOffset(offset, reg);
            compiler.addInstruction(new LOAD(fieldAdr, reg));
        }
        else{
            throw new DecacInternalError("Identifier " + getName() + " is a ?? (not field, nor var, nor param)");

        }
    }

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        if (!definition.isExpression()) return null;

        /*
         * Si on est dans une branche (while ou if) et que la variable est
         * modifié au cours du programme, alors on ne retourne pas sa
         * valeur calculée (car les optimisations basiques ne font pas de
         * vrai data-flow analysis).
         */
        boolean inBranch = compiler.getBasicOptimManager().isInBranch();
        if (inBranch && getExpDefinition().isModified()) return null;

        /*
         * Si on connait la valeur actuelle de la variable, on peut
         * remplacer la variable par sa valeur.
         * getConstantValue() renvoie null si on ne connait pas la
         * valeur de la variable.
         *
         * On ne compte pas l'utilisation de la variable puisqu'on
         * la remplace par sa valeur directement
         */
        KnownValue<?> res = getExpDefinition().getConstantValue();
        if (res != null) getExpDefinition().removeUsage();
        return getExpDefinition().getConstantValue();
    }

    @Override
    public DAddr getAdress() {
        if (definition.isVariable()) {
            /*
             * Pour connaître la bonne adresse :
             * On utilise l'offset que l'on a calculé lors de l'étape B.
             * Il représente le décalage par rapport à la local-base du bloc courant.
             */
            VariableDefinition varDef = getVariableDefinition();
            return new RegisterOffset(varDef.getOffset(), Register.LB);
        } else if (definition.isParam()) {
            ParamDefinition paramDef = (ParamDefinition) definition;
            return new RegisterOffset(paramDef.getOffset(), Register.LB);
        } else if (definition.isField()) {
            return new RegisterOffset(-2, Register.LB);
        }
        throw new DecacInternalError("getAdress() pour " + definition.getNature() + " pas implémenté");
    }

    @Override
    public void gencodeAdress(DecacCompiler compiler) {
        DAddr objAdr = getAdress();

        GPRegister tempReg = compiler.getRegisterManager().getAvailableRegister();
        compiler.addInstruction(new LOAD(objAdr, tempReg));
        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new CMP(new NullOperand(), tempReg));
            compiler.getErrorManager().addBEQ(NullDerefError.getInstance(), compiler);
        }
    }


    private Definition definition;


    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print(name.toString());
    }

    @Override
    String prettyPrintNode() {
        return "Identifier (" + getName() + ")";
    }

    @Override
    protected void prettyPrintType(PrintStream s, String prefix) {
        Definition d = getDefinition();
        if (d != null) {
            s.print(prefix);
            s.print("definition: ");
            s.print(d);
            s.println();
        }
    }

}
