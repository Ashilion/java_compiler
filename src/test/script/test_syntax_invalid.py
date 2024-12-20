#!/usr/bin/python3

import subprocess
from pathlib import Path
from colorama import Fore, Style, init

# initialise colorama
init(autoreset=True)


invalid_dir = Path("src/test/deca/syntax/invalid")  # Change this path if necessary


expected_errors_count = 0
unexpected_success_count = 0
skipped_tests = 0


if not invalid_dir.is_dir():
    print(f"{Fore.RED}Error: The directory {invalid_dir} does not exist.")
    exit(1)

# parcourir tous les fichiers .deca
for deca_file in invalid_dir.glob("*.deca"):
    try:
        # Execute the command
        result = subprocess.run(
            ["src/test/script/launchers/test_synt", str(deca_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Check for expected errors
        if result.returncode != 0 or "Exception" in result.stderr:
            print(f"{Fore.GREEN}Expected error detected for {deca_file.name}.")
            expected_errors_count += 1
        else:
            print(f"{Fore.RED}Unexpected success for {deca_file.name}!")
            unexpected_success_count += 1

    except Exception as e:
        print(f"{Fore.RED}Unexpected error while testing {deca_file.name}: {e}")
        skipped_tests += 1

# Display summary
print("\n" + "="*80)
print(f"{Fore.GREEN}Tests with expected errors: {expected_errors_count}")
print(f"{Fore.RED}Unexpected successes: {unexpected_success_count}")
print(f"{Fore.YELLOW}Skipped tests: {skipped_tests}")
print("="*80)