# T-263 – Large TV guide performance

The guide worker now prepares the visible live channels in one pass. XMLTV exact matching uses a set of IDs and builds normalized ID and display-name indexes on demand. The XML parser skips timestamps and text where the channel cannot use the programme, and skips text for time ranges and entries beyond the per-channel limit.

A JVM benchmark used 20,000 guide IDs and 12,000 playlist channels. It measured median elapsed time and thread allocations across 15 timed calls after warm-up.

| Match scenario | Before | After | Allocated before | Allocated after |
| --- | ---: | ---: | ---: | ---: |
| Exact IDs | 81.56 ms | 1.67 ms | 46.83 MiB | 0.86 MiB |
| Exact IDs with some name matches | 81.29 ms | 47.62 ms | 48.72 MiB | 36.87 MiB |
| Exact IDs with some normalized IDs | 101.38 ms | 29.78 ms | 48.11 MiB | 13.98 MiB |

A separate Android TV emulator loaded 27,000 synthetic playlist entries. Both builds processed the same 160,000-programme guide. The median time on the caller for starting a forced guide reload fell from 28 ms to 4 ms over five runs. The resulting 12,000 channels and 84,000 in-range programmes produced identical cache data apart from the save timestamp.

These are local measurements. Initial import required a category selection and was not timed independently. IPTV providers, physical-device performance and playback are outside this comparison.

On the isolated branch from current `dev`, the EPG matching, cache and override JVM suites passed locally (40 tests, no failures). The behaviour check found 760 markers and none missing. A fresh device run of this branch remains open.

The final optimized test APK launched after an emulator restart. Android reported 632 ms to the first frame in that one cached-catalogue run. A D-pad check moved focus through the menu and opened Settings. One earlier input timeout occurred in the debug run while Gradle was compiling. The trace did not identify what stalled and the optimized smoke test did not reproduce it.
