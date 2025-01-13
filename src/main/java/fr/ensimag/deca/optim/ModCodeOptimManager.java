package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.Modulo;

public class ModCodeOptimManager extends CodeGenOptimManager {
    public ModCodeOptimManager(Modulo node, DecacCompiler compiler) {
        super(node, compiler);

        optims.add(new ConstantOpCodeOptim(node, compiler));
        optims.add(new ModBy2CodeOptim(node, compiler));
    }
}