package fr.ensimag.deca;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import fr.ensimag.ima.pseudocode.Register;
import org.apache.log4j.Logger;

/**
 * Main class for the command-line Deca compiler.
 *
 * @author gl52
 * @date 01/01/2025
 */
public class DecacMain {
    private static Logger LOG = Logger.getLogger(DecacMain.class);
    
    public static void main(String[] args) {
        // example log4j message.
        LOG.info("Decac compiler started");
        boolean error = false;
        final CompilerOptions options = new CompilerOptions();
        try {
            options.parseArgs(args);
        } catch (CLIException e) {
            System.err.println("Error during option parsing:\n"
                    + e.getMessage());
            options.displayUsage();
            System.exit(1);
        }
        if (options.getPrintBanner()) {
            System.out.println("------------------------------------------------------");
            System.out.println("|            GROUPE DE TD 10 - GROUPE 52             |");
            System.out.println("|Compose de :                                        |");
            System.out.println("|          EUZEBY Raphael (Chef de Projet)           |");
            System.out.println("|        AROCK Elodie (Responsable des suivis)       |");
            System.out.println("|      HAVET Leonard (Responsable des reunions)      |");
            System.out.println("|         LEGRAND Hugo (Responsable Qualite)         |");
            System.out.println("|       SEDKAOUI Mathis (Responsable Technique)      |");
            System.out.println("------------------------------------------------------");
            System.exit(0);
        }
        if (options.getSourceFiles().isEmpty()) {
            options.displayUsage();
        }
        Register.setup(options.getRegisters());
        LOG.info("le nombre de registre est fixé à "+options.getRegisters());
        if (options.getParallel()) {
            ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
            List<Future<Boolean>> futures = new ArrayList<>();

            try {
                for (File source : options.getSourceFiles()) {
                    Future<Boolean> future = executor.submit(() -> {
                        LOG.info("Thread lancé : " + Thread.currentThread().getName());
                        DecacCompiler compiler = new DecacCompiler(options, source);
                        return compiler.compile();
                    });
                    futures.add(future);
                }

                for (Future<Boolean> future : futures) {
                    try {
                        if (future.get()) {
                            error = true;
                        }
                    } catch (ExecutionException e) {
                        LOG.error("Erreur lors de la compilation : " + e.getCause());
                        error = true;
                    }
                }

                if (error) {
                    LOG.error("Compilation échouée pour un ou plusieurs fichiers.");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                LOG.error("La compilation a été interrompue.");
            } finally {
                executor.shutdown();
            }
        } else {
            for (File source : options.getSourceFiles()) {
                DecacCompiler compiler = new DecacCompiler(options, source);
                if (compiler.compile()) {
                    error = true;
                }
            }
        }
        System.exit(error ? 1 : 0);
    }
}
