#!/usr/bin/env python3
"""T-760b: copies the website guides into the app, so "Ask IPVIO" answers offline and matches the installed version.

The source is _src/<lang>.md on the branch gh-pages; the copy is app/src/main/assets/guide/<lang>.md. Never edit the copy by hand:
change the guides on the website and run this script again (docs/RELEASE.md).

  .claude/scripts/guide-sync.py                     copy from origin/gh-pages
  .claude/scripts/guide-sync.py --ref <git ref>     copy from another branch or commit
  .claude/scripts/guide-sync.py --check             change nothing, exit 1 when the copy is old (for release checks)

The script reads the ref as it is known locally. Run "git fetch origin gh-pages" first; it prints the commit it used.
"""
import argparse, pathlib, re, subprocess, sys

# The languages that have guides. The same list is GuideLogic.LANGS (GuideLogicTest compares it with the files).
LANGS = ["en", "de", "es", "fr", "it", "pt", "tr", "pl", "nl", "ar"]


def git(*args):
    run = subprocess.run(["git", *args], capture_output=True)
    if run.returncode:
        sys.exit("guide-sync: " + run.stderr.decode(errors="replace").strip())
    return run.stdout


def pages(text):
    """Page names of a guide, in order."""
    return re.findall(r"(?m)^=== ([a-z0-9-]+) \| ", text)


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--ref", default="origin/gh-pages", help="branch or commit that holds _src/<lang>.md")
    p.add_argument("--check", action="store_true", help="only report whether the copy is old")
    a = p.parse_args()
    root = pathlib.Path(git("rev-parse", "--show-toplevel").decode().strip())
    target = root / "app/src/main/assets/guide"
    commit = git("log", "-1", "--format=%h %cs", a.ref, "--").decode().strip()

    # Everything is read and checked before the first file is written, so a bad ref never leaves half a copy
    new = {lang: git("show", f"{a.ref}:_src/{lang}.md") for lang in LANGS}
    want = pages(new["en"].decode("utf-8"))
    if not want:
        sys.exit(f"guide-sync: no pages found in _src/en.md of {a.ref}; did the file format change?")
    for lang, data in new.items():
        if pages(data.decode("utf-8")) != want:
            sys.exit(f"guide-sync: _src/{lang}.md of {a.ref} does not have the same pages as _src/en.md")

    old = [lang for lang in LANGS if not (target / f"{lang}.md").exists() or (target / f"{lang}.md").read_bytes() != new[lang]]
    extra = sorted(f.name for f in target.glob("*") if f.name not in {f"{x}.md" for x in LANGS}) if target.exists() else []
    if extra:
        print("guide-sync: files without a source (remove them by hand): " + ", ".join(extra))
    if a.check:
        if old:
            print(f"guide-sync: the copy differs from {a.ref} ({commit}): {', '.join(old)}. Run .claude/scripts/guide-sync.py")
        else:
            print(f"guide-sync: up to date with {a.ref} ({commit}).")
        sys.exit(1 if old or extra else 0)
    target.mkdir(parents=True, exist_ok=True)
    for lang in old:
        (target / f"{lang}.md").write_bytes(new[lang])
    print(f"guide-sync: {len(old)} of {len(LANGS)} files updated from {a.ref} ({commit}), {len(want)} pages each.")


if __name__ == "__main__":
    main()
