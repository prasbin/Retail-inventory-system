import re
from pathlib import Path

t = Path("report/COURSEWORK_REPORT.md").read_text(encoding="utf-8")
i = t.index("# Introduction")
j = t.index("# References")
body = t[i:j]

# strip fenced code blocks (any language)
no_code = re.sub(r"```.*?```", " ", body, flags=re.S)

# strip the three-part screenshot placeholder blocks
ph = re.sub(
    r"\[SCREENSHOT PLACEHOLDER — Figure \d+: [^\]]*\]\s*\n\s*\n"
    r"\[Insert genuine screenshot here\]\s*\n\s*\n"
    r"\[Explanation of what the screenshot should demonstrate: [^\]]*\]",
    " ", no_code, flags=re.S)

no_tables = "\n".join(l for l in ph.splitlines() if not l.strip().startswith("|"))


def wc(s):
    return len(re.findall(r"[A-Za-z0-9£$%\-./']+", s))


print(f"TOTAL  Introduction -> References (code excluded) : {wc(no_code)}")
print(f"  minus screenshot placeholder blocks             : {wc(ph)}")
print(f"  minus placeholders and tables                   : {wc(no_tables)}")
print(f"  (placeholder text: {wc(no_code) - wc(ph)}, table text: {wc(ph) - wc(no_tables)})")
print()

# per-section breakdown, code blocks excluded
sections = re.split(r"(?m)^(?=# )", body)
print("Per-section word counts (code blocks excluded):")
tot = 0
for s in sections:
    m = re.match(r"# (.+)", s)
    if not m:
        continue
    name = m.group(1).strip()
    n = wc(re.sub(r"```.*?```", " ", s, flags=re.S))
    tot += n
    print(f"  {n:6d}  # {name}")
print(f"  {tot:6d}  TOTAL")
