"""The hour-long test (smoke_test.py) without a stick: python3 -m unittest test_smoke_test (in this folder)."""
import tempfile, time, unittest
from unittest import mock

import smoke_test as st
import speed_compare as sc
import safeset
import tv_e2e as e2e
from test_speed_compare import DICTS, FakeStick


class Smoke(unittest.TestCase):
    def test_rounds_run_until_the_time_is_over_and_give_a_result(self):
        fake = FakeStick()
        fake.apps[st.PKG] = {"step": "home"}
        real = (e2e.Tv.adb, time.time, time.sleep, safeset.STEPS)
        clock = [time.time()]
        try:
            e2e.Tv.adb = lambda tv, *a, **k: fake.adb(tv, *a, **k)
            time.time = lambda: clock.__setitem__(0, clock[0] + 0.05) or clock[0]
            time.sleep = lambda s: clock.__setitem__(0, clock[0] + s)
            tv = safeset.Guard("x", tempfile.mkdtemp(), st.PKG)
            w = safeset.Walk(tv, sc.label_table(DICTS))
            tv.launch()
            state, out = {}, tempfile.mkdtemp()
            with mock.patch.object(sc, "say", lambda t: None):
                rounds = st.run_rounds(w, out, time.time() + 1800, state)
        finally:
            e2e.Tv.adb, time.time, time.sleep, safeset.STEPS = real
        self.assertGreater(rounds, 1)
        self.assertIn("F05", state)
        text = st.report(state, out, rounds)
        self.assertIn("| F05 Restart |", text)
        for args in fake.calls:
            self.assertNotRegex(" ".join(args), r"uninstall|pm clear|install -r")

    def test_the_report_counts_failures_and_crashes(self):
        state = {"F04": [{"title": "TV guide", "result": "FAIL", "why": "http://x.invalid/a", "log": "boom"}]}
        text = st.report(state, tempfile.mkdtemp(), 1)
        self.assertIn("not responding': 1.", text)
        self.assertIn("| F04 TV guide | 0 | 1 | 0 |", text)
        self.assertNotIn("x.invalid", text)


if __name__ == "__main__":
    unittest.main()
