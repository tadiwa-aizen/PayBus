"""Local development event receiver. No payment processing or public deployment."""
import argparse
import hashlib
import hmac
import json
import os
import sqlite3
from contextlib import closing
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer


class EventStore:
    def __init__(self, path):
        self.path = path
        with closing(sqlite3.connect(path)) as db, db:
            db.execute("CREATE TABLE IF NOT EXISTS events(device TEXT NOT NULL, id TEXT NOT NULL, seq INTEGER NOT NULL, hash TEXT NOT NULL, raw TEXT NOT NULL, PRIMARY KEY(device,id), UNIQUE(device,seq))")

    def accept(self, request):
        device = request["device"]
        events = request["events"]
        if not isinstance(device, str) or not 1 <= len(device) <= 100 or not isinstance(events, list) or len(events) > 100:
            raise ValueError("Invalid batch")
        accepted = []
        with closing(sqlite3.connect(self.path, timeout=30)) as db, db:
            db.execute("BEGIN IMMEDIATE")
            for e in events:
                raw = json.dumps(e, sort_keys=True, separators=(",", ":"))
                existing = db.execute("SELECT raw FROM events WHERE device=? AND id=?", (device, e["id"])).fetchone()
                if existing:
                    if existing[0] != raw:
                        raise ValueError("Idempotency conflict")
                    accepted.append(e["id"])
                    continue
                last = db.execute("SELECT seq,hash FROM events WHERE device=? ORDER BY seq DESC LIMIT 1", (device,)).fetchone()
                previous = last[1] if last else "GENESIS"
                seq = last[0] + 1 if last else 1
                if e["previous"] != previous or e["seq"] != seq:
                    raise ValueError("Out of order event")
                content = f'{previous}|{e["id"]}|{e["type"]}|{e["time"]}|{e["actor"]}|{e["payload"]}'
                if hashlib.sha256(content.encode()).hexdigest() != e["hash"]:
                    raise ValueError("Invalid event fingerprint")
                journal = json.loads(e["payload"])["journal"]
                if any(type(x["debit"]) is not int or type(x["credit"]) is not int or x["debit"] < 0 or x["credit"] < 0 or (x["debit"] and x["credit"]) for x in journal):
                    raise ValueError("Invalid journal")
                if sum(x["debit"] - x["credit"] for x in journal) != 0:
                    raise ValueError("Unbalanced journal")
                db.execute("INSERT INTO events VALUES(?,?,?,?,?)", (device, e["id"], seq, e["hash"], raw))
                accepted.append(e["id"])
        return accepted


def make_handler(store, token):
    class Handler(BaseHTTPRequestHandler):
        protocol_version = "HTTP/1.1"
        def do_POST(self):
            if self.path != "/v1/sync":
                self.send_error(404)
                return
            if not hmac.compare_digest(self.headers.get("Authorization", ""), "Bearer " + token):
                self.send_error(401)
                return
            try:
                size = int(self.headers.get("Content-Length", "0"))
                if not 0 < size <= 2_000_000:
                    self.send_error(413)
                    return
                accepted = store.accept(json.loads(self.rfile.read(size)))
                data = json.dumps({"accepted": accepted}).encode()
                self.send_response(200)
                self.send_header("Content-Type", "application/json")
                self.send_header("Content-Length", str(len(data)))
                self.end_headers()
                self.wfile.write(data)
                self.wfile.flush()
            except (ValueError, KeyError, TypeError, sqlite3.IntegrityError):
                self.send_error(409, "Invalid or conflicting event batch")
    return Handler


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--port", type=int, default=8787)
    parser.add_argument("--db", default=os.path.join(os.path.dirname(__file__), "events.db"))
    args = parser.parse_args()
    token = os.environ.get("PAYBUS_SYNC_TOKEN")
    if not token:
        raise SystemExit("Set PAYBUS_SYNC_TOKEN before starting the local server.")
    server = ThreadingHTTPServer(("127.0.0.1", args.port), make_handler(EventStore(args.db), token))
    print(f"Paybus development receiver: http://127.0.0.1:{args.port}", flush=True)
    server.serve_forever()
