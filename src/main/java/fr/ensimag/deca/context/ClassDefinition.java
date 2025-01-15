package fr.ensimag.deca.context;

import fr.ensimag.deca.tree.Location;
import fr.ensimag.ima.pseudocode.Label;
import org.apache.commons.lang.Validate;

import java.util.LinkedList;
import java.util.List;

/**
 * Definition of a class.
 *
 * @author gl52
 * @date 01/01/2025
 */
public class ClassDefinition extends TypeDefinition {
    private int numberOfFields = 0;
    private int numberOfMethods = 0;
    private final EnvironmentExp members;
    private final ClassDefinition superClass;
    private Label initLabel;


    private Label currentEndMethodLabel;
    /*
     * La liste de TOUTES les méthodes de la classe.
     * Contient donc les méthodes héritées et les méthodes spécifiques
     * de la classe.
     *
     * Par exemple:
     * class A {
     *  private int x;
     *
     *  public int getX() {
     *      return x;
     *  }
     *
     *  public void sayHello() {
     *      println("Hello");
     *  }
     * }
     *
     * class B extends A {
     *  private int y;
     *
     *  public int getY() {
     *      return y;
     *  }
     *
     *  public void sayHello() {
     *      println("Hello from B");
     *  }
     *
     * On aura allMethod de A qui est:
     * [Object.equals, A.getX, A.sayHello]
     *
     * Et pour B:
     * [Object.equals, A.getX, B.sayHello, B.getY]
     */
    LinkedList<MethodDefinition> allMethods;

    public Label getInitLabel() {
        return initLabel;
    }

    public void setInitLabel(Label initLabel) {
        this.initLabel = initLabel;
    }

    public Label getCurrentEndMethodLabel() {
        return currentEndMethodLabel;
    }

    public void setCurrentEndMethodLabel(Label currentEndMethodLabel) {
        this.currentEndMethodLabel = currentEndMethodLabel;
    }
    public void setNumberOfFields(int numberOfFields) {
        this.numberOfFields = numberOfFields;
    }

    public int getNumberOfFields() {
        return numberOfFields;
    }

    public int getTotalNumberOfFields() {
        if (superClass == null) return this.numberOfFields;

        return superClass.getTotalNumberOfFields() + this.numberOfFields;
    }

    public void incNumberOfFields() {
        this.numberOfFields++;
    }

    public int getNumberOfMethods() {
        return numberOfMethods;
    }

    public void setNumberOfMethods(int n) {
        Validate.isTrue(n >= 0);
        numberOfMethods = n;
    }

    public int incNumberOfMethods() {
        numberOfMethods++;
        return numberOfMethods;
    }

    @Override
    public boolean isClass() {
        return true;
    }

    @Override
    public ClassType getType() {
        // Cast succeeds by construction because the type has been correctly set
        // in the constructor.
        return (ClassType) super.getType();
    };

    public ClassDefinition getSuperClass() {
        return superClass;
    }


    public EnvironmentExp getMembers() {
        return members;
    }

    public ClassDefinition(ClassType type, Location location, ClassDefinition superClass) {
        super(type, location);
        EnvironmentExp parent;

        /* On initialisera à celles de la classe parent à la passe 2 */
        this.allMethods = new LinkedList<>();
        if (superClass != null) {
            parent = superClass.getMembers();
        } else {
            /* Cas où on est dans object */
            parent = null;
        }
        members = new EnvironmentExp(parent);
        this.superClass = superClass;
    }

    public void setParentAllMethods(LinkedList<MethodDefinition> allMethods) {
        this.allMethods = new LinkedList<>(allMethods);
    }

    public LinkedList<MethodDefinition> getAllMethods() {
        return allMethods;
    }
    
}
