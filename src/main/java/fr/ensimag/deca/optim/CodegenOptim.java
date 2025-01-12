package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.Tree;

/**
 * Représente une optimisation réalisée au niveau du codegen
 */
public abstract class CodegenOptim {
    protected Tree node;

    /* Coût en cycle ima */
    protected int cycleCost;
    protected DecacCompiler compiler;

    public CodegenOptim(Tree node, DecacCompiler compiler) {
        this.node = node;
        this.compiler = compiler;
    }

    public int getCycleCost() {
        return cycleCost;
    }

    public abstract boolean canOptimize();
    public abstract boolean perform(DecacCompiler compiler);
}
