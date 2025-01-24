package fr.ensimag.deca.context;

import fr.ensimag.deca.tree.Location;

/**
 * Definition of a variable.
 *
 * @author gl52
 * @date 01/01/2025
 */
public class VariableDefinition extends ExpDefinition {
    /* Décalage depuis la local-base du contexte contenant la variable */
    private int offset;
    private boolean offsetSet = false;
    public VariableDefinition(Type type, Location location) {
        super(type, location);
    }

    public void setOffset(int offset) {
        this.offset = offset;
        offsetSet = true;
    }

    public int getOffset() {
        return offset;
    }

    public boolean hasOffset() {
        return offsetSet;
    }

    @Override
    public boolean isVariable() {
        return true;
    }

    @Override
    public String getNature() {
        return "variable";
    }

    @Override
    public boolean isExpression() {
        return true;
    }
}
