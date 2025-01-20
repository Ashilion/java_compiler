package fr.ensimag.deca.context;

import java.util.ArrayList;
import java.util.List;

/**
 * Signature of a method (i.e. list of arguments)
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Signature {
    List<Type> args = new ArrayList<Type>();

    public void add(Type t) {
        args.add(t);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Signature) {
            Signature s = (Signature)obj;
            return args.equals(s.args);
        }
        return false;
    }
    public int size() {
        return args.size();
    }

    public List<Type> getList() {
        return args;
    }

    @Override
    public String toString() {
        StringBuilder ret = new StringBuilder();
        for (Type t : args) {
            ret.append(t.toString());
        }
        return ret.toString();
    }
}
