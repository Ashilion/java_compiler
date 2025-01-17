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

    public boolean isCorrectCallSignature(Signature callSignature) {
        if (args.size() != callSignature.args.size()) return false;

        for (int i = 0; i < args.size(); i++) {
            Type t = args.get(i);
            if (!t.canBeAssignedWith(callSignature.args.get(i))) return false;
        }

        return true;
    }
}
