"""One file per language (added after English and German, which live in build.py and home.py).
A file defines: T (page texts), H (home page texts), FEATS, KEYS, KN (remote keys) and SHOTS (picture labels).
build.py and home.py load them here. The guide texts are in _src/<code>.md. See README.md, "Languages"."""
import importlib, os
HERE = os.path.dirname(os.path.abspath(__file__))
MODS = {f[:-3]: importlib.import_module("lang." + f[:-3]) for f in sorted(os.listdir(HERE)) if f.endswith(".py") and f != "__init__.py"}
