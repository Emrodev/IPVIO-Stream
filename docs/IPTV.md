# IPTV sources (loading)

Only the parts that were checked against the code are listed here. Everything else about playlist sources is described in `ARCHITECTURE.md`; unknown details are not listed.

## Xtream loading: parallel requests (T-273)

- `XtreamApi.verify` reads `max_connections` from `user_info` (text or number; missing, zero or unreadable = unknown). `XtreamWorkersLogic.workers` turns it into 1 to 3 parallel requests, 3 when unknown (same rule as the reference app).
- `XtreamApi.write`: the channels run on the calling thread, movies and series on a pool of `workers - 1` threads. With one connection the pool is absent and movies and series are fetched after the channels. A semaphore with `workers` permits holds every list request, so the per-category requests and the kind requests together never exceed the limit.
- Per-category path (content choice, at most 60 categories kept per kind): rounds of up to `workers` categories; the first of a round is read straight into the list, the others into buffers on helper threads, handed over in the original order. A failed category request is asked again at most twice (pauses 0.4 s and 1.2 s), only while none of its entries has arrived.
- A part that fails in parallel is asked again alone (unchanged).
- Diagnostics: one line "Xtream: N parallel requests, max_connections M, K refused or repeated" per load. Numbers only.
- Open: the field name `max_connections` is the standard Xtream one and **unverified** against our providers; load time not measured (TECH-DEBT row 29).
