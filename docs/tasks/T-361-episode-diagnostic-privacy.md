# T-361 – Episode diagnostic privacy

Episode diagnostics formerly printed up to five characters from any suffix after the final dot. A URL query, fragment or provider-defined suffix could influence the resulting text. XtreamLogic now reads the filename and recognises only known video extensions. Counts and request behavior are unchanged.

XtreamLogicTest covers valid extensions, queries, fragments, extensionless URLs and unknown suffixes. All 15 tests in the class passed locally on current `dev`. See B-411 and T231.
