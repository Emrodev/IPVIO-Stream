"""Issue helper (T-356): pure rules for the reply. No I/O, no GitHub calls.

Claude only reads the issue and returns JSON. These functions decide what
may be posted: a fixed label list, links only to the project's own GitHub
repository, no @mentions, no raw HTML, a length limit and a footer that
says the reply is automatic. Tested by test_issue_helper_logic.py.
"""
import json
import re

KINDS = ("bug", "user_error", "feature", "question", "duplicate", "not_app", "spam")

# Label name -> (colour, description). Only these labels are ever set.
LABELS = {
    "bug": ("d73a4a", "Something isn't working"),
    "enhancement": ("a2eeef", "New feature or request"),
    "question": ("d876e3", "How do I..."),
    "duplicate": ("cfd3d7", "Already reported"),
    "needs-info": ("fbca04", "Waiting for more details from the reporter"),
    "known-limitation": ("bfdadc", "Device or provider limit, not fixable in the app"),
    "setup-help": ("bfd4f2", "Solved with a setting or on the user's side"),
    "android-tv": ("0e8a16", "Android TV and Google TV"),
    "fire-tv": ("ff9900", "Amazon Fire TV"),
    "phone-tablet": ("1d76db", "Phones and tablets"),
    "playlists": ("c5def5", "Adding and updating playlists"),
    "player": ("c5def5", "Playback, audio, subtitles"),
    "guide": ("c5def5", "TV guide (EPG)"),
    "sports-hub": ("c5def5", "Sports Hub"),
    "drive-backup": ("c5def5", "Google Drive backup and sync"),
}

# The default label per kind (only when the reply did not name labels itself).
KIND_LABEL = {"bug": "bug", "feature": "enhancement", "question": "question", "duplicate": "duplicate"}

MAX_REPLY = 6000
FOOTER = (
    "\n\n---\n<sub>Automatic reply from the issue helper (Claude). "
    "The maintainer reads every issue too.</sub>"
)

# The only place a reply may link to.
ALLOWED_LINK_PREFIX = "https://github.com/emrodev/ipvio-stream"

URL_RE = re.compile(r"https?://[^\s)<>\]]+", re.IGNORECASE)
HTML_TAG_RE = re.compile(r"<(/?)([A-Za-z!][^>]*)>")
MENTION_RE = re.compile(r"(?<![\w`])@([A-Za-z0-9][A-Za-z0-9-]*)")


class Invalid(ValueError):
    """The model's JSON does not have the agreed shape."""


def parse_result(raw):
    """Parse and check the JSON that the model returned. Raises Invalid."""
    try:
        data = json.loads(raw) if isinstance(raw, str) else dict(raw)
    except (TypeError, ValueError) as exc:
        raise Invalid(f"not JSON: {exc}") from exc
    if not isinstance(data, dict):
        raise Invalid("result is not an object")
    kind = data.get("kind")
    if kind not in KINDS:
        raise Invalid(f"unknown kind: {kind!r}")
    reply = data.get("reply", "")
    labels = data.get("labels", [])
    summary = data.get("owner_note", "")
    if not isinstance(reply, str) or not isinstance(summary, str):
        raise Invalid("reply and owner_note must be text")
    if not isinstance(labels, list) or not all(isinstance(x, str) for x in labels):
        raise Invalid("labels must be a list of text")
    return {"kind": kind, "labels": labels, "reply": reply, "owner_note": summary}


def allowed_labels(kind, labels):
    """Labels to set: the model's labels that are on the fixed list, plus the kind's default."""
    chosen = []
    default = KIND_LABEL.get(kind)
    if default:
        chosen.append(default)
    for name in labels:
        if name in LABELS and name not in chosen:
            chosen.append(name)
    return chosen


def _link_ok(url):
    clean = url.rstrip(".,;:!?")
    lower = clean.lower()
    if lower == ALLOWED_LINK_PREFIX or lower.startswith(ALLOWED_LINK_PREFIX + "/") or lower.startswith(
        ALLOWED_LINK_PREFIX + "#"
    ):
        return True
    return False


def sanitize_reply(text):
    """Make the reply safe to post. Drops raw HTML, foreign links and @mentions."""
    out = HTML_TAG_RE.sub(lambda m: m.group(0).replace("<", "&lt;").replace(">", "&gt;"), text)
    out = URL_RE.sub(lambda m: m.group(0) if _link_ok(m.group(0)) else "[link removed]", out)
    out = MENTION_RE.sub(lambda m: "@\u200b" + m.group(1), out)
    return out.strip()


def build_comment(reply):
    """Full comment text: sanitized reply, length limit, footer. Empty string means post nothing."""
    body = sanitize_reply(reply)
    if not body:
        return ""
    if len(body) > MAX_REPLY:
        body = body[: MAX_REPLY - 1].rstrip() + "…"
    return body + FOOTER


def should_post(result):
    """Spam and empty replies get no comment. Everything else does."""
    return result["kind"] != "spam" and bool(result["reply"].strip())
