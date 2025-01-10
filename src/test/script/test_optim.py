#!/usr/bin/python3

import sys
import subprocess
from pathlib import Path
from concurrent.futures import ProcessPoolExecutor



def run_test(deca_file):
    passed_tests = skipped_tests = failed_tests = 0
    try:
        src_file = str(deca_file)
        ass_file = src_file.removesuffix(".deca") + ".ass"

        # On compile le fichier avec decac sans optimisation
        subprocess.run(
            ["src/main/bin/decac", src_file],
            capture_output=True
        )

        # On l'exécute
        no_optim_result = subprocess.run(
            ["ima", ass_file],
            capture_output=True
        )

        no_optim_output = no_optim_result.stdout

        # Idem mais en activant toutes les optimisations disponibles
        subprocess.run(
            ["src/main/bin/decac", "-O3", src_file],
            capture_output=True
        )

        # On l'exécute
        optim_result = subprocess.run(
            ["ima", ass_file],
            capture_output=True
        )

        # On vérifie que les outputs correspondent.
        # Les optimisations ne doivent PAS changer les résultats du programme
        optim_output = optim_result.stdout

        if optim_output == no_optim_output:
            print(f"Test passed for {deca_file.name}. Output matches")
            sys.stdout.flush()
            passed_tests+=1
        else:
            print(f"Test failed for {deca_file.name}.")
            print(f"Normal: {no_optim_output}")
            print(f"with -O3: {optim_output}")

            failed_tests+=1
            sys.stdout.flush()

    except Exception as e:
        print(f"Error during testing for {deca_file}: {e}")
        skipped_tests += 1
    

    return passed_tests, failed_tests, skipped_tests


if __name__ == '__main__':
    valid_dir = Path("src/test/deca/codegen/valid")

    if not valid_dir.is_dir():
        print(f"Error: {valid_dir} does not exist.")
        exit(1)

    to_run = valid_dir.glob("*.deca")
    with ProcessPoolExecutor() as executor:
        results = list(executor.map(run_test, to_run))

    passed_tests = skipped_tests = failed_tests = 0
    for res in results:
        p, f, s = res
        passed_tests += p
        failed_tests += f
        skipped_tests += s


    # Display summary
    w = 80
    print("\n" + "="*w)
    print(f"Tests passed for optimisations: {passed_tests}")
    print(f"Tests failed for optimisations: {failed_tests}")
    print("="*w)