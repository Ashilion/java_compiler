package fr.ensimag.deca.context;

import fr.ensimag.deca.DecacCompiler;
import java.util.HashMap;
import java.util.Map;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.Location;

// A FAIRE: étendre cette classe pour traiter la partie "avec objet" de Déca
/**
 * Environment containing types. Initially contains predefined identifiers, more
 * classes can be added with declareClass().
 *
 * @author gl52
 * @date 01/01/2025
 */
public class EnvironmentType {
    public EnvironmentType(DecacCompiler compiler) {
        
        envTypes = new HashMap<Symbol, TypeDefinition>();
        
        Symbol intSymb = compiler.createSymbol("int");
        INT = new IntType(intSymb);
        envTypes.put(intSymb, new TypeDefinition(INT, Location.BUILTIN));

        Symbol floatSymb = compiler.createSymbol("float");
        FLOAT = new FloatType(floatSymb);
        envTypes.put(floatSymb, new TypeDefinition(FLOAT, Location.BUILTIN));

        Symbol voidSymb = compiler.createSymbol("void");
        VOID = new VoidType(voidSymb);
        envTypes.put(voidSymb, new TypeDefinition(VOID, Location.BUILTIN));

        Symbol booleanSymb = compiler.createSymbol("boolean");
        BOOLEAN = new BooleanType(booleanSymb);
        envTypes.put(booleanSymb, new TypeDefinition(BOOLEAN, Location.BUILTIN));

        Symbol stringSymb = compiler.createSymbol("string");
        STRING = new StringType(stringSymb);
        // not added to envTypes, it's not visible for the user.

        Symbol nullSymb = compiler.createSymbol("null");
        NULL = new NullType(nullSymb);
        envTypes.put(nullSymb, new TypeDefinition(NULL, Location.BUILTIN));

        //TODO ajouter la method equals a Object
        Symbol objectSymb = compiler.createSymbol("Object");
        ClassType objectClass = new ClassType(objectSymb, Location.BUILTIN, null);
        envTypes.put(objectSymb, objectClass.getDefinition());

    }

    private final Map<Symbol, TypeDefinition> envTypes;

    public TypeDefinition defOfType(Symbol s) {
        return envTypes.get(s);
    }

    public void verifyType(Symbol s, Location loc) throws ContextualError{
        if (!envTypes.containsKey(s)) {
            throw new ContextualError("Ce type n'existe pas", loc);
        }
    }

    public static class DoubleClassDefException extends Exception {
        private static final long serialVersionUID = -2733379901827316441L;
    }

    public void declareClass(Symbol name, TypeDefinition classTypeDefinition ) throws DoubleClassDefException  {
        // Vérifie si le symbole existe déjà dans l'environnement type
        if (envTypes.containsKey(name)) {
            throw new DoubleClassDefException();
        }
        // Ajoute le symbole dans l'environnement type
        envTypes.put(name, classTypeDefinition);
    }

    public TypeDefinition getTypeDefinition(Symbol s) {
        return  envTypes.get(s);
    }

    public final VoidType    VOID;
    public final IntType     INT;
    public final FloatType   FLOAT;
    public final StringType  STRING;
    public final BooleanType BOOLEAN;
    public final NullType    NULL;
}
