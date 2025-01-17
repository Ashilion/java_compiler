#!/usr/bin/python3

import subprocess
from pathlib import Path
import sys
from concurrent.futures import ProcessPoolExecutor



def run_test(deca_file):
    success_count = 0
    error_count = 0

    try:
        # On execute le tes de syntax
        result = subprocess.run(
            ["src/test/script/launchers/test_synt", str(deca_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Verification de l'output ou du code de retour du test
        if result.returncode == 0 and "Exception" not in result.stderr:
            print(f"Success: {deca_file.name}")
            sys.stdout.flush()
            success_count += 1
        else:
            print(f"Error in {deca_file.name}:")
            # Afficher seulement une ligne de l'erreur
            first_error_line = result.stderr.strip().splitlines()[0]
            print(f"{first_error_line}")
            sys.stdout.flush()
            error_count += 1

    except Exception as e:
        print(f"Unexpected error while testing {deca_file.name}: {e}")
        error_count += 1
    
    return success_count, error_count


if __name__ == '__main__':
    deca_dir = Path("src/test/deca/syntax/valid")
    # Verification de l'existence du répertoire
    if not deca_dir.is_dir():
        print(f"Error: The directory {deca_dir} does not exist.")
        exit(1)

    to_run = deca_dir.rglob("*.deca")
    with ProcessPoolExecutor() as executor:
        results = list(executor.map(run_test, to_run))
    
    passed_tests = failed_tests = 0
    for res in results:
        p, f = res
        passed_tests += p
        failed_tests += f

    print("\n" + "="*80)
    print(f"Successes: {passed_tests}")
    print(f"Errors: {failed_tests}")
    print("="*80)