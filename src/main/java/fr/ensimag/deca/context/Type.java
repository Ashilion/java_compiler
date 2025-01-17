package fr.ensimag.deca.context;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.*;

/**
 * Deca Type (internal representation of the compiler)
 *
 * @author gl52
 * @date 01/01/2025
 */

public abstract class Type {


    /**
     * True if this and otherType represent the same type (in the case of
     * classes, this means they represent the same class).
     */
    public abstract boolean sameType(Type otherType);

    public boolean canBeAssignedWith(Type otherType) {
        /* Dans le cas général, équivalent à sameType (sauf pour les classes) */
        return sameType(otherType);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Type) {
            Type type = (Type)obj;
            return sameType(type);
        }
        return false;
    }

    private final Symbol name;

    public Type(Symbol name) {
        this.name = name;
    }

    public Symbol getName() {
        return name;
    }

    @Override
    public String toString() {
        return getName().toString();
    }

    public boolean isClass() {
        return false;
    }

    public boolean isInt() {
        return false;
    }

    public boolean isFloat() {
        return false;
    }

    public boolean isBoolean() {
        return false;
    }

    public boolean isVoid() {
        return false;
    }

    public boolean isString() {
        return false;
    }

    public boolean isNull() {
        return false;
    }

    public boolean isClassOrNull() {
        return false;
    }

    /**
     * Réalise un cast implicit int -> float si nécessaire
     * @param parent Le noeud parent du noeud à convertir
     * @param toConvert Le noeud à convertir
     * @param targetType Le type vers lequel convertir le noeud
     * @param compiler
     * @param localEnv
     * @param currentClass
     * @return boolean true si un cast a eu lieu
     */
    public static void implicitCastIfNeeded(Tree parent, AbstractExpr toConvert, Type targetType,
                                            DecacCompiler compiler, EnvironmentExp localEnv,
                                            ClassDefinition currentClass) {
        /* Check pour les nombres */
        if (toConvert.getType().isInt() && targetType.isFloat()) {
            /*
             * Les instructions arithmétiques d'ima ne s'appliquent qu'à des nombres
             * du même type (i.e entier avec entier ou float avec float).
             * Si les expressions n'ont pas le même type, on convertit celle qui est
             * un entier en float.
             *
             * On remplace le noeud concerné par un noed ConvFloat, par exemple:
             *
             *              OpArith                                  OpArith
             *                 │               devient:                 │
             *        ┌────────┴────────┐                      ┌────────┴────────┐
             *        │                 │                      │                 │
             *   Exp(type int)    Exp(type float)           CONVFLOAT      Exp(type float)
             *                                                 │
             *                                            Exp(type int)
             */
            ConvFloat newChild = new ConvFloat(toConvert);
            newChild.verifyExpr(compiler, localEnv, currentClass);
            parent.replaceChildWith(toConvert, newChild);
        }

    }



    /**
     * Returns the same object, as type ClassType, if possible. Throws
     * ContextualError(errorMessage, l) otherwise.
     *
     * Can be seen as a cast, but throws an explicit contextual error when the
     * cast fails.
     */
    public ClassType asClassType(String errorMessage, Location l)
            throws ContextualError {
        throw new ContextualError(errorMessage, l);
    }

}
