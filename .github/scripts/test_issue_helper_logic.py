"""Tests for issue_helper_logic.py (T-356). Run: python3 -m unittest discover -s .github/scripts -p 'test_*.py'"""
import json
import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(__file__))

import issue_helper_logic as logic  # noqa: E402


def result(**over):
    base = {"kind": "question", "labels": [], "reply": "Hello", "owner_note": ""}
    base.update(over)
    return json.dumps(base)


class ParseResult(unittest.TestCase):
    def test_valid_object(self):
        r = logic.parse_result(result(kind="bug", labels=["player"]))
        self.assertEqual(r["kind"], "bug")
        self.assertEqual(r["labels"], ["player"])

    def test_not_json(self):
        with self.assertRaises(logic.Invalid):
            logic.parse_result("not json")

    def test_unknown_kind(self):
        with self.assertRaises(logic.Invalid):
            logic.parse_result(result(kind="praise"))

    def test_labels_must_be_text_list(self):
        with self.assertRaises(logic.Invalid):
            logic.parse_result(result(labels="bug"))
        with self.assertRaises(logic.Invalid):
            logic.parse_result(result(labels=[1]))

    def test_reply_must_be_text(self):
        with self.assertRaises(logic.Invalid):
            logic.parse_result(result(reply=None))

    def test_array_is_rejected(self):
        with self.assertRaises(logic.Invalid):
            logic.parse_result("[]")


class Labels(unittest.TestCase):
    def test_kind_default_first(self):
        self.assertEqual(logic.allowed_labels("bug", ["player"]), ["bug", "player"])

    def test_unknown_label_dropped(self):
        self.assertEqual(logic.allowed_labels("question", ["made-up", "guide"]), ["question", "guide"])

    def test_no_duplicates(self):
        self.assertEqual(logic.allowed_labels("bug", ["bug", "bug"]), ["bug"])

    def test_user_error_has_no_default_label(self):
        self.assertEqual(logic.allowed_labels("user_error", ["setup-help"]), ["setup-help"])


class Sanitize(unittest.TestCase):
    def test_repo_link_kept(self):
        text = "See https://github.com/Emrodev/IPVIO-Stream/releases for the update."
        self.assertIn("https://github.com/Emrodev/IPVIO-Stream/releases", logic.sanitize_reply(text))

    def test_foreign_link_removed(self):
        out = logic.sanitize_reply("Try https://evil.example/login now")
        self.assertNotIn("evil.example", out)
        self.assertIn("[link removed]", out)

    def test_lookalike_host_removed(self):
        out = logic.sanitize_reply("https://github.com/Emrodev/IPVIO-Stream-fork/x")
        self.assertIn("[link removed]", out)

    def test_html_escaped(self):
        out = logic.sanitize_reply("<img src=x onerror=alert(1)> text")
        self.assertNotIn("<img", out)
        self.assertIn("&lt;img", out)

    def test_mention_cannot_ping(self):
        out = logic.sanitize_reply("Thanks @emrodev")
        self.assertNotIn("@emrodev", out)
        self.assertIn("@\u200bemrodev", out)

    def test_mention_in_code_span_untouched(self):
        self.assertIn("`@x`", logic.sanitize_reply("use `@x`"))


class BuildComment(unittest.TestCase):
    def test_footer_added(self):
        body = logic.build_comment("Hello")
        self.assertTrue(body.startswith("Hello"))
        self.assertIn("Automatic reply", body)

    def test_empty_reply_gives_nothing(self):
        self.assertEqual(logic.build_comment("   "), "")

    def test_length_limited(self):
        body = logic.build_comment("a" * (logic.MAX_REPLY + 500))
        self.assertLessEqual(len(body), logic.MAX_REPLY + len(logic.FOOTER) + 1)

    def test_plain_text_unchanged(self):
        self.assertEqual(logic.build_comment("Plain text.").split("\n")[0], "Plain text.")


class ShouldPost(unittest.TestCase):
    def test_spam_not_posted(self):
        self.assertFalse(logic.should_post({"kind": "spam", "reply": "buy now"}))

    def test_empty_reply_not_posted(self):
        self.assertFalse(logic.should_post({"kind": "question", "reply": "  "}))

    def test_normal_reply_posted(self):
        self.assertTrue(logic.should_post({"kind": "bug", "reply": "We are looking at it."}))


if __name__ == "__main__":
    unittest.main()
