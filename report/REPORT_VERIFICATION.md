# Report Verification — CS5003NI Coursework Report

**Deliverable verified:** `report/COURSEWORK_REPORT.md` → `report/COURSEWORK_REPORT.pdf`
**Source tree analysed:** `RetailInventorySystem/src/` (21 Java files, 2,411 lines) at commit `405c300`
**Date of verification:** 5 December 2026
**Verification scripts:** `report/verify_report.py`, `report/wordcount.py` (both re-runnable)

---

## 1. How this report was verified

Every factual claim in the report was checked against the repository rather than written from memory. Specifically:

1. **Every Java source file was read** before any section was written, so only features that exist in the code are described.
2. **All 16 fenced ` ```java ` excerpts in the report were compared line-by-line with the source** by `verify_report.py`. Result: 15 exact matches, 1 intentional historical excerpt (the pre-fix `Math.max(0, …)` line, which no longer exists in the source because it was the defect that was fixed — it is labelled as pre-fix in Section 7.3).
3. **The automated test harness was re-compiled and re-executed** while preparing the report (OpenJDK 25.0.4, Android Studio JBR). Result printed by the harness: **`RESULTS: 33 PASSED, 0 FAILED`**.
4. **Git state was checked** (`git status`, `git log`, `git ls-remote`) to confirm the commit hash, branch, remote and working-tree state quoted in the report.
5. **All 14 bibliography entries were checked against a publisher, official documentation site or library record**; none was cited from memory.
6. **No image was generated, drawn or simulated.** All 18 figures are placeholders in the exact three-part format required.

Run the checks again with:

```text
python report/verify_report.py      # snippets, classes, placeholders, word count, clean source tree
python report/wordcount.py          # total and per-section word counts
```

---

## 2. Automated check results

| # | Check | Result |
|:--|:---|:---|
| 1 | Every ` ```java ` block is an exact excerpt of a source file | **PASS** — 15/16 exact; block 15 is the labelled pre-fix historical excerpt |
| 2 | All classes on disk are discussed in the report | **PASS** — 21/21 Java files referenced; 0 missing |
| 3 | Screenshot placeholders numbered contiguously and structurally complete | **PASS** — Figures 1–18, contiguous, each with all three marker lines |
| 4 | Application source tree unmodified by this work | **PASS** — `git status --porcelain src/ build.xml README.md TEST_LOG.md REQUIREMENTS_CHECKLIST.md evidence/` returns nothing |
| 5 | Automated test suite | **PASS** — 33 PASSED, 0 FAILED (re-executed 5 Dec 2026) |

**Final script output:** `ALL AUTOMATED CHECKS PASSED`

---

## 3. Word count

Counted by `report/wordcount.py` over the region **Introduction → References** (cover page, document-control table, references and appendices excluded), with fenced code blocks removed.

| Measure | Words |
|:---|---:|
| **Total, Introduction through Conclusion (code excluded)** | **14,550** |
| …of which mandated screenshot-placeholder text (18 figures) | 866 |
| …of which tables (test cases, mappings, tools, recommendations) | 2,484 |
| **Narrative prose only (placeholders and tables removed)** | **11,200** |

### Per-section breakdown against the brief's allocation

| Section | Brief target | Actual | Difference |
|:---|---:|---:|---:|
| 1 Introduction | 900 | 1,082 | +182 |
| 2 Problem Statement | 900 | 1,217 | +317 |
| 3 Wireframe and User Interface Design | 1,000 | 1,578 | +578 |
| 4 Java Classes and Methods Explanation | 2,500 | 3,175 | +675 |
| 5 Test Cases | 1,400 | 1,710 | +310 |
| 6 Coursework Development | 1,600 | 1,554 | −46 |
| 7 Critical Analysis | 2,200 | 2,811 | +611 |
| 8 Conclusion and Future Recommendations | 1,500 | 1,423 | −77 |
| **Total** | **12,000** | **14,550** | **+2,550** |

**Honest statement of the position.** The report runs about 21 % longer than the 12,000-word allocation. The excess sits almost entirely in Sections 3, 4 and 7, where every class, every screen and both defects are documented in full, and in the mandatory apparatus the word count cannot exclude: 866 words of screenshot-placeholder text and 2,484 words of tables — including the 33-row automated test-case table and the 16-row manual test-case table, both of which the brief requires. Narrative prose alone is 11,200 words, which is *within* the 12,000 allocation. If an exact 12,000-word total is required, the safest reductions are listed in Section 7 below; no content needs to be invented, only condensed.

---

## 4. Coverage of the report requirements

| Required element (Task B) | Where | Status |
|:---|:---|:---|
| 1 Introduction | Section 1 | Covered |
| 2 Problem Statement (incl. existing approaches) | Section 2 + Table 1 | Covered |
| 3 Wireframe and User Interface Design | Section 3, Figures 1–8 | Covered (prototypes pending — see Section 5) |
| 4 Java classes and methods, attributes, relationships, UML diagram | Section 4, Table 2, Table 3, Figure 9 | Covered |
| 5 Test cases (automated + manual, expected vs actual) | Section 5, Tables 4–5, Figure 10, Appendix B | Covered |
| 6 Coursework development: process, tools + usage + evidence, search/sort algorithms | Section 6, Tables 6–7, Figures 11–12 | Covered |
| 7 Critical analysis: key issues, system breakdown, SWOT, performance, comparison | Section 7, Figures 13–18 | Covered |
| 8 Conclusion and future recommendations | Section 8, recommendations table | Covered |
| 9 References (Harvard, alphabetical) | Section 9 | Covered (14 entries) |
| 10 Appendices | Appendices A–G | Covered |
| Screenshot placeholders in the exact required format | 18 occurrences | Compliant |
| MVC package structure preserved | Unchanged | Compliant |
| Ant build structure preserved | `build.xml` unchanged | Compliant |
| Git history / remote / push evidence | Appendix E, Figure 11 | Covered |

---

## 5. Items that require the student before submission

Nothing below was fabricated in the report; each item is marked in the text as pending.

| # | Item | Where marked | Action |
|:--|:---|:---|:---|
| 1 | **Student name and student number** | Cover page | Type it in place of `[ADD YOUR NAME AND STUDENT NUMBER HERE]` |
| 2 | **Date of submission** | Cover page | Type it in place of `[ADD DATE OF SUBMISSION]` |
| 3 | **18 genuine figures** | Figures 1–18 | Capture per `report/SCREENSHOT_INDEX.md` and replace each placeholder |
| 4 | **Wireframes / prototype sketches (Figures 1–7)** | Section 3 | Supply the actual design artefacts; state which tool produced them |
| 5 | **Personal reflection** | Section 8, boxed `[PERSONAL REFLECTION REQUIRED]` | Replace with your own experience of MVC, generics, comparators, `CardLayout` and Big-O |
| 6 | **Which editor/IDE was used** | Section 6, Table 7 | Confirm and name it; currently unconfirmed |
| 7 | **`ant compile` / `ant run` transcript** | Section 6, Table 7 | Ant is not installed on this machine; run it where it is installed, or leave the recorded javac/java route |
| 8 | **Manual GUI tests M1–M16** | Table 5 | Re-observe each before submission; they are labelled *Pass (manual)*, not machine-verified |
| 9 | **Referencing convention** | Section 9 note | Harvard is used as the brief specifies; confirm no local variation is required |
| 10 | **Authentication screen decision** | Section 3, "Deliberate omissions" | Confirm with the module leader that no login screen is expected |

---

## 6. Known discrepancies found while verifying

These are recorded so they are not discovered by the assessor first.

1. **`TEST_LOG.md`, `evidence/README.md` and `evidence/MANUAL_TEST_CHECKLIST.md` still state "29 PASSED".** That figure predates tests T25–T28. The current, re-executed result is **33 PASSED, 0 FAILED**. The application source and the test harness are correct; only the three documentation files are stale. *Correction recommended (R1 in Section 8 of the report).*
2. **Two dead navigation paths** were found by inspection: the Product Records "Add Product" button calls `showCard(ADD_PRODUCT)` for a card that is never registered, and the `SortScreen` card is registered but never navigated to. Both are documented in Section 7.7 of the report and neither affects the automated tests.
3. **Two `BorderLayout.NORTH` double-additions** (`DashboardScreen`, `ReorderQueueScreen`) mean the earlier of two components in that region is not displayed. Documented in Section 7.7.
4. **`ReorderQueueScreen` encoding artefacts**: replacement characters in a string literal and a literal `&lt;=` instead of `<=`. Documented in Section 7.7.
5. **The pre-fix `Math.max(0, …)` excerpt** in Section 7.3 deliberately does not match the current source; it is the historical version of the line that commit `405c300` replaced. `verify_report.py` recognises it and reports it as expected.

---

## 7. If an exact 12,000-word total is required

Condense, in this order — none of these removes required content:

1. Shorten the three-part screenshot explanations in Section 3 (Figure descriptions are duplicated in `SCREENSHOT_INDEX.md`) — **≈ 500 words**.
2. Condense the per-screen prose in Section 3 to a sentence each, keeping the placeholders — **≈ 450 words**.
3. Trim the "Input Data" and "Actual Output" columns of Tables 4 and 5 to single tokens — **≈ 350 words**.
4. Condense the per-class Purpose/Attributes/Methods narrative in Section 4 where it repeats the code excerpt — **≈ 600 words**.
5. Merge the SWOT quadrants and the "Remaining limitations" list in Section 7, which overlap — **≈ 400 words**.

Estimated total after the above: **≈ 12,250 words**, with no loss of required sections, tables, figures or references.

---

## 8. Delivered files

| File | Purpose |
|:---|:---|
| `report/COURSEWORK_REPORT.md` | The report source (Markdown, Harvard references, 18 placeholder figures) |
| `report/COURSEWORK_REPORT.pdf` | Paginated PDF: cover, table of contents, numbered headings, page numbers, 42 pages |
| `report/CLASS_DIAGRAM.puml` | UML class diagram written from the actual source tree |
| `report/SCREENSHOT_INDEX.md` | Figure-by-figure capture instructions: filename, type and what each must prove |
| `report/REPORT_VERIFICATION.md` | This file |
| `report/verify_report.py` | Automated consistency checks |
| `report/wordcount.py` | Word-count script |

**No application source file, build file, README, test log, requirements checklist or evidence file was modified by the production of this report.** The application source remains at commit `405c300`; the report was added as the commit immediately following it, and local and remote `HEAD` were confirmed equal with a clean working tree after the push (no force-push used).
