package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;

public class BasicOptimManager {
    private DecacCompiler compiler;

    /*
     * Permet de savoir si on est dans une branche (dans un if ou
     * un while).
     * Car la manière dont on gère la ré-assignation des variables
     * n'utilise pas un vrai data-flow analysis dans les optimisations
     * basiques.
     */
    private int branchDepth = 0;

    private int nbDeclVarRemoved = 0;

    public BasicOptimManager(DecacCompiler compiler) {
        this.compiler = compiler;
    }

    public void removeDeclVar() {
        nbDeclVarRemoved++;
    }

    public int getNbDeclVarRemoved() {
        return nbDeclVarRemoved;
    }

    public boolean isInBranch() {
        return branchDepth > 0;
    }

    public void setInBranch() {
        branchDepth++;
    }

    public void outOfBranch() {
        branchDepth--;
    }
}
