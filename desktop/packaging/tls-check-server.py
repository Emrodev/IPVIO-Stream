#!/usr/bin/env python3
"""Installer check (T-486): serves a short silent MP3 over HTTPS, port 8443 with leaf.pem, port 8444 with self.pem.

Usage: tls-check-server.py <folder with leaf.pem, leaf.key, self.pem, self.key>
"""
import ssl
import sys
import threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

# Silent MP3 (MPEG-1 layer III, 128 kbit/s, 44.1 kHz: 417 bytes a frame, about 5 s). MP3 and not WAV: MediaMP's published
# libraries read no WAV.
SOUND = (b"\xff\xfb\x90\x64" + bytes(413)) * 200


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        self.send_response(200)
        self.send_header("Content-Type", "audio/mpeg")
        self.send_header("Content-Length", str(len(SOUND)))
        self.end_headers()
        self.wfile.write(SOUND)


def serve(port, folder, name):
    server = ThreadingHTTPServer(("127.0.0.1", port), Handler)
    context = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    context.load_cert_chain(folder / f"{name}.pem", folder / f"{name}.key")
    server.socket = context.wrap_socket(server.socket, server_side=True)
    threading.Thread(target=server.serve_forever, daemon=True).start()


if __name__ == "__main__":
    where = Path(sys.argv[1])
    serve(8443, where, "leaf")
    serve(8444, where, "self")
    threading.Event().wait()
