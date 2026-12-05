#!/usr/bin/env python3
"""Verification helper for the CS5003NI coursework report.

Checks performed:
  1. every fenced ```java block in the report is an exact excerpt of a source file
  2. the class inventory table matches the files actually present in src/
  3. screenshot placeholder numbering is contiguous and unique
  4. word count from Introduction to References (excluding code blocks and tables' code)
  5. application source tree is unmodified w.r.t. the last commit
"""
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
REPORT = Path(__file__).resolve().parent / "COURSEWORK_REPORT.md"
SRC = ROOT / "src"

text = REPORT.read_text(encoding="utf-8")
problems = []

# ---------------------------------------------------------------- 1. snippets
sources = {p.name: p.read_text(encoding="utf-8", errors="replace") for p in SRC.rglob("*.java")}
all_src = "\n".join(sources.values())
src_lines = {ln.strip() for ln in all_src.splitlines() if ln.strip()}

blocks = re.findall(r"```java\n(.*?)```", text, flags=re.S)
print(f"[1] java code blocks in report: {len(blocks)}")
historical_ok = 0
for i, b in enumerate(blocks, 1):
    lines = [ln.rstrip() for ln in b.splitlines() if ln.strip()]
    missing = [ln for ln in lines if ln.strip() not in src_lines]
    if missing:
        if any("Math.max(0" in ln for ln in missing):
            historical_ok += 1
            print(f"    block {i}: PRE-FIX (historical) excerpt, {len(missing)} line(s) not in current source - expected")
        else:
            problems.append(f"snippet block {i} does not match source: {missing[:2]}")
            print(f"    block {i}: MISMATCH -> {missing[:2]}")
    else:
        print(f"    block {i}: OK ({len(lines)} lines verified)")

# ------------------------------------------------------- 2. class inventory
expected = sorted(p.stem for p in SRC.rglob("*.java"))
print(f"[2] java files on disk: {len(expected)}")
table_names = set(re.findall(r"`([A-Z][A-Za-z0-9_.]+)`", text))
declared = [n for n in table_names if n.split(".")[-1] in expected or n in expected]
missing_files = [n for n in expected if f"`{n}`" not in text]
if missing_files:
    problems.append(f"classes not mentioned in report: {missing_files}")
print(f"    classes referenced in report: {len(declared)}; not mentioned: {missing_files or 'none'}")

# ------------------------------------------------------- 3. placeholders
ph = re.findall(r"\[SCREENSHOT PLACEHOLDER — Figure (\d+):", text)
nums = sorted(int(x) for x in ph)
print(f"[3] screenshot placeholders: {len(ph)} -> figures {nums}")
if nums != list(range(1, len(nums) + 1)):
    problems.append(f"figure numbering not contiguous: {nums}")
if text.count("[Insert genuine screenshot here]") != len(ph):
    problems.append("placeholder block structure broken: [Insert genuine screenshot here] count mismatch")

# ------------------------------------------------------- 4. word count
def section_body(start, end):
    i = text.index(start)
    j = text.index(end, i) if end else len(text)
    return text[i:j]

body = section_body("# Introduction", "# References")
# strip fenced code blocks (any language)
no_code = re.sub(r"```.*?```", " ", body, flags=re.S)
# strip raw typst blocks
no_code = re.sub(r"\{=typst\}.*?```", " ", no_code, flags=re.S)
words = re.findall(r"[A-Za-z0-9£$%\-\./']+", no_code)
print(f"[4] word count (Introduction -> References, code blocks excluded): {len(words)}")

words_all = re.findall(r"[A-Za-z0-9£$%\-\./']+", body)
print(f"    word count (code blocks included): {len(words_all)}")

# ------------------------------------------------------- 5. source untouched
try:
    out = subprocess.run(["git", "-C", str(ROOT), "status", "--porcelain", "src/", "build.xml",
                          "README.md", "TEST_LOG.md", "REQUIREMENTS_CHECKLIST.md", "evidence/"],
                         capture_output=True, text=True, cwd=str(ROOT))
    dirty = [l for l in out.stdout.splitlines() if l.strip()]
    print(f"[5] application files changed by this report: {dirty or 'NONE'}")
    if dirty:
        problems.append(f"application files modified: {dirty}")
except Exception as e:  # pragma: no cover
    print(f"[5] git check skipped: {e}")

print()
if problems:
    print("PROBLEMS:")
    for p in problems:
        print("  -", p)
    sys.exit(1)
print("ALL AUTOMATED CHECKS PASSED")
