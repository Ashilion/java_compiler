package fr.ensimag.deca.context;

import fr.ensimag.deca.tree.KnownValue;
import fr.ensimag.deca.tree.Location;
import fr.ensimag.ima.pseudocode.DAddr;

/**
 * Definition associated to identifier in expressions.
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class ExpDefinition extends Definition {
    /*
     * Décorations qui ne peuvent pas être placées sur le noeud Identifier.
     * En effet, le programme suivant:
     * {
     *     int x = 7;
     *     x = 6;
     *     println(x);
     * }
     *
     * créé 3 noeuds Identifier différents qui représentent tous la même
     * variable. En revanche, la définition est unique, on place donc ces
     * décorations ici.
     *
     * Ces décorations seront utilisées pour les optimisations et les
     * warnings.
     */
    private int nbUsage = 0;
    private boolean modified = false;
    private boolean initialized = false;
    private KnownValue<?> constantValue = null;

    public boolean isUsed() {
        return nbUsage > 0;
    }

    public int getNbUsage() {
        return nbUsage;
    }

    public boolean isModified() {
        return modified;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void addUsage() {
        nbUsage++;
    }

    public void removeUsage() {
        nbUsage--;
    }

    public KnownValue<?> getConstantValue() {
        return constantValue;
    }

    public void setConstantValue(KnownValue<?> constantValue) {
        this.constantValue = constantValue;
    }

    public void setModified(boolean val) {
        modified = val;
    }

    public void setInitialized() {
        initialized = true;
    }

    public void setOperand(DAddr operand) {
        this.operand = operand;
    }

    public DAddr getOperand() {
        return operand;
    }
    private DAddr operand;

    public ExpDefinition(Type type, Location location) {
        super(type, location);
    }

}
