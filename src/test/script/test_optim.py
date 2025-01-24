#!/usr/bin/python3

import sys
import subprocess
from pathlib import Path
from concurrent.futures import ProcessPoolExecutor


# output_dir = Path("src/test/deca/milestones/no-obj-lang/output")


def extract_results(text):
    if "Resultats:" not in text:
        return None

    lines = text.split('\n')
    results = []
    in_results = False

    for line in lines:
        line = line.strip()

        if "Resultats:" in line:
            in_results = True
            continue

        if in_results and ("Historique:" in line or not line.startswith("//")):
            break

        if in_results:
            clean_line = line.replace("//", "").strip()
            if clean_line:
                results.append(clean_line)

    return "" if not results else "\n".join(results)


def run_test(deca_file):
    passed_tests = 0
    failed_tests = 0
    skipped_tests = 0

    try:
        # Fichier ass correspondant
        ass_file = Path(deca_file.as_posix()).parent / deca_file.with_suffix(".ass").name
        
        # Compiler le fichier avec la commande decac
        compile_process = subprocess.run(
            ["src/main/bin/decac", str(deca_file), '-O2'],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Verifie qu'il n'y a pas d'erreur a la compilation
        if compile_process.returncode != 0:
            print(f"Compilation failed for {deca_file.name}:")
            print(f"{compile_process.stderr}")
            sys.stdout.flush()
            skipped_tests += 1
            return passed_tests, failed_tests, skipped_tests

        # Executer .ass avec `ima` commande
        ima_process = subprocess.run(
            ["ima", str(ass_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Capturer la sortie de la commande ima
        actual_output = ima_process.stdout

        # Vérifie que la commande ima marche
        if ima_process.returncode != 0:
            print(f"Execution failed for {ass_file.name}:")
            print(f"{ima_process.stderr}")
            sys.stdout.flush()
            failed_tests += 1

            # Supprimer le .ass généré
            ass_file.unlink()
            return passed_tests, failed_tests, skipped_tests

#         # Lire le fichier output
#         expected_file = output_dir / deca_file.with_suffix(".output").name
#         if not expected_file.is_file():
#             # Compare output to "ok" if no expected file exists
#             if actual_output.strip() == "ok":
#                 print(f"{Fore.GREEN}Test passed for {deca_file.name}. Output matches 'ok'.")
#                 passed_tests += 1
#             else:
#                 print(f"{Fore.RED}Test failed for {deca_file.name}.")
#                 print(f"Expected: 'ok'")
#                 print(f"{Fore.YELLOW}Actual: {actual_output}")
#                 failed_tests += 1
#             # Supprimer le .ass généré
#             ass_file.unlink()
#             continue
#
#
#         with expected_file.open("r", encoding="utf-8") as f:
#             expected_output = f.read().strip()

        with open(deca_file, 'r') as f:
            content = f.read()

        expected_val = extract_results(content)

        if expected_val is None:
            if actual_output.strip() == "ok":
                print(f"Test passed for {deca_file.name}. Output matches 'ok'.")
                sys.stdout.flush()
                passed_tests += 1
            else:
                print(f"Test failed for {deca_file.name}.")
                print(f"Expected: 'ok'")
                print(f"Actual: {actual_output}")
                sys.stdout.flush()
                failed_tests += 1



        # Comparer les sorties
        if actual_output.strip() == expected_val:
            print(f"Test passed for {deca_file.name}.")
            sys.stdout.flush()
            passed_tests += 1
        else:
            print(f"Test failed for {deca_file.name}.")
            print(f"Expected:")
            print(f"{expected_val}")
            print(f"Actual:")
            print(f"{actual_output}")
            sys.stdout.flush()
            failed_tests += 1

        # Supprimer le .ass généré
        ass_file.unlink()

    except Exception as e:
        print(f"Error during testing for {deca_file}: {e}")
        skipped_tests += 1

    return passed_tests, failed_tests, skipped_tests



if __name__ == '__main__':
    valid_dir = Path("src/test/deca/codegen/valid")
    if not valid_dir.is_dir():
        print(f"Error: {valid_dir} does not exist.")
        exit(1)

    to_run = valid_dir.rglob("*.deca")
    with ProcessPoolExecutor() as executor:
        results = list(executor.map(run_test, to_run))
    
    passed_tests = skipped_tests = failed_tests = 0
    for res in results:
        p, f, s = res
        passed_tests += p
        failed_tests += f
        skipped_tests += s
    
    print("\n" + "="*80)
    print(f"Tests passed: {passed_tests}")
    print(f"Tests failed: {failed_tests}")
    print(f"Tests skipped: {skipped_tests}")
    print("="*80)