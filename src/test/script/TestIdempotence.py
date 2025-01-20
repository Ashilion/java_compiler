#!/usr/bin/python3

import sys
import subprocess
from pathlib import Path
from concurrent.futures import ProcessPoolExecutor
import tempfile


def run_test(deca_file):
    passed_tests = 0
    failed_tests = 0
    skipped_tests = 0

    passed_tests_ima = 0
    failed_tests_ima = 0
    
    compile_process = subprocess.run(
        ["src/main/bin/decac", "-p", str(deca_file)],
        capture_output=True
    )

    output_file = tempfile.NamedTemporaryFile()
    with open(output_file.name, "w") as f:
        f.write(compile_process.stdout.decode('utf-8'))

    recompile_process = subprocess.run(
        ["src/main/bin/decac", "-p", str(output_file.name)],
        capture_output=True
    )

    if recompile_process.stdout == compile_process.stdout:
        print(f"Test passed for {deca_file.name}. Output matches")
        sys.stdout.flush()
        passed_tests+=1
    else:
        print(f"Test failed for {deca_file.name}.")
        print(f"First: {compile_process.stdout}")
        print(f"Second: {recompile_process.stdout}")
        print(recompile_process.stderr)
        failed_tests+=1
        sys.stdout.flush()

    compile_process_withoutArg = subprocess.run(
        ["src/main/bin/decac", str(deca_file)],
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True
    )


    generated_ass_file = Path(deca_file.as_posix()).parent / f"{deca_file.stem}.ass"
    if not generated_ass_file.exists():
        print(f"Compilation failed for {deca_file.name} (no .ass file created).")
        failed_tests_ima += 1
        return passed_tests, failed_tests, skipped_tests, passed_tests_ima, failed_tests_ima


    recompiled_ass_file = tempfile.NamedTemporaryFile()
    with open(generated_ass_file, "r") as original_ass:
        original_content = original_ass.read()


    with open(recompiled_ass_file.name, "w") as f:
        f.write(original_content)

    recompile_process_withoutArg = subprocess.run(
        ["src/main/bin/decac", str(recompiled_ass_file.name)],
        capture_output=True
    )

    # Comparer les fichiers .ass générés
    with open(generated_ass_file, "r") as original_ass:
        original_content = original_ass.read()
    
    with open(recompiled_ass_file.name, "r") as recompiled_ass:
        recompiled_content = recompiled_ass.read()

    if original_content == recompiled_content:
        print(f"Test passed for {deca_file.name} (without -p). .ass files match.")
        # print(f"{Fore.WHITE}Both: {original_content}")
        passed_tests_ima += 1
    else:
        print(f"Test failed for {deca_file.name} (without -p). .ass files differ.")
        print(f"Original .ass:\n{original_content}")
        print(f"Recompiled .ass:\n{recompiled_content}")
        failed_tests_ima += 1
    
    # try:
        

    # except Exception as e:
    #     print(f"Error during testing for {deca_file}: {e}")
    #     skipped_tests += 1
    
    return passed_tests, failed_tests, skipped_tests, passed_tests_ima, failed_tests_ima



if __name__ == '__main__':
    valid_dir = Path("src/test/deca/codegen/valid")
    if not valid_dir.is_dir():
        print(f"Error: {valid_dir} does not exist.")
        exit(1)

    to_run = valid_dir.rglob("*.deca")
    with ProcessPoolExecutor() as executor:
        results = list(executor.map(run_test, to_run))
    
    passed_tests = skipped_tests = failed_tests = passed_tests_ima = failed_tests_ima = 0
    for res in results:
        p, f, s, pi, fi = res
        passed_tests += p
        failed_tests += f
        skipped_tests += s
        passed_tests_ima += pi
        failed_tests_ima += fi


    print("\n" + "="*80)
    print(f"Tests passed for decompile of the decompiled: {passed_tests}")
    print(f"Tests failed for decompile of the decompiled: {failed_tests}")
    print("="*80)

    print(f"Tests passed for assembly (ima): {passed_tests_ima}")
    print(f"Tests failed for assembly (ima): {failed_tests_ima}")
    print(f"Tests skipped for both (decompile and ima): {skipped_tests}")
    print("="*80)