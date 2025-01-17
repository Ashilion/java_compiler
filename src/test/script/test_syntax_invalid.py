#!/usr/bin/python3

import subprocess
from pathlib import Path
import sys
from concurrent.futures import ProcessPoolExecutor


def run_test(deca_file):
    expected_errors_count = 0
    unexpected_success_count = 0
    skipped_tests = 0

    try:
        # Executer la commande
        result = subprocess.run(
            ["src/test/script/launchers/test_synt", str(deca_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Test du résultat de la commande
        if result.returncode != 0 or "Exception" in result.stderr:
            print(f"Expected error detected for {deca_file.name}.")
            sys.stdout.flush()
            expected_errors_count += 1
        else:
            print(f"Unexpected success for {deca_file.name}!")
            sys.stdout.flush()
            unexpected_success_count += 1

    except Exception as e:
        print(f"Unexpected error while testing {deca_file.name}: {e}")
        skipped_tests += 1

    return expected_errors_count, unexpected_success_count, skipped_tests


    

if __name__ == '__main__':
    invalid_dir = Path("src/test/deca/syntax/invalid")
    if not invalid_dir.is_dir():
        print(f"Error: The directory {invalid_dir} does not exist.")
        exit(1)
    
    to_run = invalid_dir.rglob("*.deca")
    with ProcessPoolExecutor() as executor:
        results = list(executor.map(run_test, to_run))
    
    passed_tests = skipped_tests = failed_tests = 0
    for res in results:
        p, f, s = res
        passed_tests += p
        failed_tests += f
        skipped_tests += s

    # Afficher résumé
    print("\n" + "="*80)
    print(f"Tests with expected errors: {passed_tests}")
    print(f"Unexpected successes: {failed_tests}")
    print(f"=Skipped tests: {skipped_tests}")
    print("="*80)