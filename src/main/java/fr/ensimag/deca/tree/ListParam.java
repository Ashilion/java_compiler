package fr.ensimag.deca.tree;

import fr.ensimag.deca.tools.IndentPrintStream;

public class ListParam extends TreeList<Param> {


    @Override
    public void decompile(IndentPrintStream s) {
        int i = 0;
        int size = getList().size();
        for (Param p : getList()){
            p.decompile(s);
            if (i++ < size -1 ) s.print(", ");
        }
    }
}
