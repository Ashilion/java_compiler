package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.Tree;

import java.util.Comparator;
import java.util.PriorityQueue;

public abstract class CodeGenOptimManager extends CodegenOptim {
    /*
     * Les optimisations liées à la multiplication.
     * On les trie par coût croissant.
     */
    protected PriorityQueue<CodegenOptim> optims = new PriorityQueue<>(
            Comparator.comparingInt(o -> o.cycleCost)
    );

    public CodeGenOptimManager(Tree node, DecacCompiler compiler) {
        super(node, compiler);
    }

    @Override
    public boolean canOptimize() {
        /* Vrai si au moins une optimisation est possible */
        boolean res = false;
        for (CodegenOptim op : optims) {
            res |= op.canOptimize();
        }

        return res;
    }

    @Override
    public boolean perform(DecacCompiler compiler) {
        /* On les essaie de la plus optimale à la moins optimale */
        for (CodegenOptim op : optims) {
            if (op.canOptimize()) {
                return op.perform(compiler);
            }
        }

        return false;
    }
}
