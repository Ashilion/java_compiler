package fr.ensimag.deca.context;

import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.Location;
import org.apache.commons.lang.Validate;

/**
 * Type defined by a class.
 *
 * @author gl52
 * @date 01/01/2025
 */
public class ClassType extends Type {
    
    protected ClassDefinition definition;
    
    public ClassDefinition getDefinition() {
        return this.definition;
    }
            
    @Override
    public ClassType asClassType(String errorMessage, Location l) {
        return this;
    }

    @Override
    public boolean isClass() {
        return true;
    }

    @Override
    public boolean isClassOrNull() {
        return true;
    }

    /**
     * Standard creation of a type class.
     */
    public ClassType(Symbol className, Location location, ClassDefinition superClass) {
        super(className);
        this.definition = new ClassDefinition(this, location, superClass);
    }

    /**
     * Creates a type representing a class className.
     * (To be used by subclasses only)
     */
    protected ClassType(Symbol className) {
        super(className);
    }
    

    @Override
    public boolean sameType(Type otherType) {
        return getName().equals(otherType.getName());
    }

    @Override
    public boolean canBeAssignedWith(Type otherType) {
        if (!otherType.isClassOrNull()) return false;
        if (otherType.isNull()) return true;

        return sameType(otherType) || ((ClassType) otherType).isSubClassOf(this);
    }

    /**
     * Return true if potentialSuperClass is a superclass of this class.
     */
    public boolean isSubClassOf(ClassType potentialSuperClass) {
        ClassDefinition def=this.definition;
        ClassDefinition parent = def.getSuperClass();
        if(def==potentialSuperClass.getDefinition()){
            return true;
        }
        while (parent!=null){
            if(parent==potentialSuperClass.getDefinition()){
                return true;
            }
            parent=parent.getSuperClass();
        }

        return false;
    }


}
