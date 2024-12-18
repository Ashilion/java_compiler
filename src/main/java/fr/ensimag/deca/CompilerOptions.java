package fr.ensimag.deca;

import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.commons.cli.*;

/**
 * User-specified options influencing the compilation.
 *
 * @author gl52
 * @date 01/01/2025
 */
public class CompilerOptions {
    public static final int QUIET = 0;
    public static final int INFO  = 1;
    public static final int DEBUG = 2;
    public static final int TRACE = 3;
    public int getDebug() {
        return debug;
    }

    public boolean getParallel() {
        return parallel;
    }

    public boolean getPrintBanner() {
        return printBanner;
    }
    
    public List<File> getSourceFiles() {
        return Collections.unmodifiableList(sourceFiles);
    }

    private int debug = 0;
    private boolean parallel = false;
    private boolean printBanner = false;
    private List<File> sourceFiles = new ArrayList<File>();

    
    public void parseArgs(String[] args) throws CLIException {
        // A FAIRE : parcourir args pour positionner les options correctement.
        Logger logger = Logger.getRootLogger();

        /* Parsing des arguments */
        // https://reintech.io/blog/java-command-line-applications-parsing-processing-arguments
        Options options = new Options();
        options.addOption("b", "banner", false, "Bannière indiquant l'équipe");
        options.addOption("p", "parse", false, "Arrête decac après l'étape de" +
                " construction de l'arbre et affiche la décompilation de ce dernier");
        options.addOption("v", "verification", false, "Arrête decac après l'étape" +
                "de validation");
        options.addOption("n", "no-check", false, "Supprime les tests à l'exécution");
        options.addOption("r", "registers", true, "Limite les registres banalisés" +
                " disponibles");
        options.addOption("d", "debug", false, "Active les traces de debug. Cumulable");
        options.addOption("P", "parallel", false, "Lance la compilation en parallèle");
        // ToDo: options exclusives (-p et -v) -> Utiliser GroupOption

        CommandLineParser parser = new DefaultParser();
        try {
            CommandLine cmd = parser.parse(options, args);
            printBanner = cmd.hasOption("b");
            parallel = cmd.hasOption("P");

            /* Liste des fichiers à compiler (= args qui ne sont pas derrière une option) */
            for (String arg : cmd.getArgList()) {
                sourceFiles.add(new File(arg));
            }

            /* Pas trouvé comment faire avec la lib */
            for (String arg : args) {
                if (arg.matches("-d+")) debug += arg.length() - 1;  // -1 pour le '-'
            }

        } catch (ParseException e) {
            String use = "decac [[-p | -v] [-n] [-r X] [-d]* [-P] [-w] <fichier deca>...] | [-b]";
            new HelpFormatter().printHelp(use, options);
            System.exit(1);
        }

        // map command-line debug option to log4j's level.
        switch (getDebug()) {
        case QUIET: break; // keep default
        case INFO:
            logger.setLevel(Level.INFO); break;
        case DEBUG:
            logger.setLevel(Level.DEBUG); break;
        case TRACE:
            logger.setLevel(Level.TRACE); break;
        default:
            logger.setLevel(Level.ALL); break;
        }
        logger.info("Application-wide trace level set to " + logger.getLevel());

        boolean assertsEnabled = false;
        assert assertsEnabled = true; // Intentional side effect!!!
        if (assertsEnabled) {
            logger.info("Java assertions enabled");
        } else {
            logger.info("Java assertions disabled");
        }

        //throw new UnsupportedOperationException("not yet implemented");
    }

    protected void displayUsage() {
        throw new UnsupportedOperationException("not yet implemented");
    }
}
