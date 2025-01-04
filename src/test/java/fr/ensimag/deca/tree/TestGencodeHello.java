package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestGencodeHello {
    public static AbstractProgram initTest1() {
        ListInst linst = new ListInst();
        AbstractProgram source =
                new Program(
                        new ListDeclClass(),
                        new Main(new ListDeclVar(),linst));
        ListExpr lexp1 = new ListExpr(), lexp2 = new ListExpr();
        linst.add(new Print(false,lexp1));
        linst.add(new Println(false,lexp2));
        lexp1.add(new StringLiteral("\"Hello \""));
        lexp2.add(new StringLiteral("\"everybody !\""));
        return source;
    }

    public static String gencodeSource(AbstractProgram source) {
        DecacCompiler compiler = new DecacCompiler(null,null);
        source.codeGenProgram(compiler);
        return compiler.displayIMAProgram();
    }

    @Test
    public void testGenCode() {
        AbstractProgram source = initTest1();
        System.out.println("---- From the following Abstract Syntax Tree ----");
        source.prettyPrint(System.out);
        System.out.println("---- We generate the following assembly code ----");
        String result = gencodeSource(source);
        System.out.println(result);
        assertEquals("; Main program\n" +
                        "; Beginning of main instructions:\n" +
                        "	WSTR \"Hello \"\n" +
                        "	WSTR \"everybody !\"\n" +
                        "	WNL\n" +
                        "	HALT\n",
                result);
    }

}
