package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

import java.io.PrintStream;

public class KnownValue<T> extends AbstractExpr {
    private final T value;
    public KnownValue(T value) {
        this.value = value;

        /*
         * Cette SymbolTable sert simplement à créer les symboles pour
         * pouvoir "décorer" la KnownValue.
         * En effet, la passe d'optimisation se déroule après l'étape B,
         * et les KnownValue sont créés à ce moment là.
         * Il faut quand même les décorer pour le codegen (la décoration
         * se limite à set le bon type).
         *
         * Pour pouvoir avoir le type, il faut un symbol, qui ne peut-être
         * créé que via une SymbolTable. Cette solution n'est pas très
         * élégante mais ne pose aucun problème. Je ne veux pas modifier le
         * fonctionnement de la table des symboles juste pour cette classe.
         */
        SymbolTable tmp = new SymbolTable();
        IntType intType = new IntType(tmp.create("int"));
        FloatType floatType = new FloatType(tmp.create("float"));
        BooleanType booleanType = new BooleanType(tmp.create("boolean"));
        NullType nullType = new NullType(tmp.create("null"));

        Type res;
        if (isInt()) res = intType;
        else if (isFloat()) res = floatType;
        else if (isBoolean()) res = booleanType;
        else if (isNull()) res = nullType;
        else throw new DecacInternalError("Unknown KnownValue type: " + value);

        setType(res);
    }

    public T getValue() {
        return value;
    }

    public boolean isInt() {
        /* Pas le choix d'utiliser instanceof */
        return value instanceof Integer;
    }

    public boolean isFloat() {
        return value instanceof Float;
    }

    public boolean isBoolean() {
        return value instanceof Boolean;
    }

    public boolean isNull() {
        return value == null;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
                           ClassDefinition currentClass) {
        /*
         * Ne sera jamais executée car le verifyProgram est fait
         * avant les optimisations.
         */
        return null;
    }


    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* ToDo: rendre + propre */
        if (isBoolean()) {
            new BooleanLiteral((Boolean) value).codeGenInst(compiler);
        } else if (isFloat()) {
            new FloatLiteral((Float) value).codeGenInst(compiler);
        } else if (isInt()) {
            new IntLiteral((Integer) value).codeGenInst(compiler);
        } else if (isNull()) {
            GPRegister reg = compiler.getRegisterManager().getAvailableRegister();
            compiler.addInstruction(new LOAD(new NullOperand(), reg));
        }
    }


    @Override
    public boolean isKnownValue() {
        return true;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof KnownValue) {
            KnownValue<?> other = (KnownValue<?>) obj;
            return value.equals(other.value);
        }
        return false;
    }


    @Override
    public void decompile(IndentPrintStream s) {
        if (value == null) s.print("null");
        else s.print(value.toString());
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {

    }

    @Override
    protected void iterChildren(TreeFunction f) {

    }

    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {return this;}
}
