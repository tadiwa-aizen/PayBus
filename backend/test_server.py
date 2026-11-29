import hashlib
import json
import os
import tempfile
import unittest
import threading
import http.client
from http.server import ThreadingHTTPServer
from server import EventStore, make_handler


def event(id="sale-1", seq=1, previous="GENESIS", debit=100, credit=100):
    payload = json.dumps({"journal": [{"account": "Cash USD", "debit": debit, "credit": 0}, {"account": "Sales", "debit": 0, "credit": credit}]}, separators=(",", ":"))
    e = {"id": id, "seq": seq, "previous": previous, "type": "sale", "time": 1, "actor": "Owner", "payload": payload}
    e["hash"] = hashlib.sha256(f'{previous}|{id}|sale|1|Owner|{payload}'.encode()).hexdigest()
    return e


class ServerTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = EventStore(os.path.join(self.tmp.name, "events.db"))

    def tearDown(self):
        self.tmp.cleanup()

    def send(self, *events):
        return self.store.accept({"device": "test", "events": list(events)})

    def test_retry_is_idempotent(self):
        e = event()
        self.assertEqual(self.send(e), [e["id"]])
        self.assertEqual(self.send(e), [e["id"]])

    def test_conflicting_id_rejected(self):
        self.send(event())
        with self.assertRaises(ValueError):
            self.send(event(debit=200, credit=200))

    def test_out_of_order_rejected(self):
        with self.assertRaises(ValueError):
            self.send(event(seq=2))

    def test_tampering_rejected(self):
        e = event()
        e["actor"] = "Changed"
        with self.assertRaises(ValueError):
            self.send(e)

    def test_unbalanced_rejected(self):
        with self.assertRaises(ValueError):
            self.send(event(debit=101))

    def test_batch_rolls_back_on_invalid_tail(self):
        e = event()
        with self.assertRaises(ValueError):
            self.send(e, event("sale-2", 2, e["hash"], debit=101))
        self.assertEqual(self.send(event(debit=200, credit=200)), ["sale-1"])

    def test_chain_survives_reopen(self):
        e = event()
        self.send(e)
        self.store = EventStore(self.store.path)
        self.assertEqual(self.send(event("sale-2", 2, e["hash"])), ["sale-2"])

    def test_http_auth_and_repeated_response_bodies(self):
        server = ThreadingHTTPServer(("127.0.0.1", 0), make_handler(self.store, "test-token"))
        thread = threading.Thread(target=server.serve_forever, daemon=True)
        thread.start()
        connection = http.client.HTTPConnection("127.0.0.1", server.server_port, timeout=5)
        try:
            body = json.dumps({"device": "test", "events": [event()]})
            connection.request("POST", "/v1/sync", body, {"Content-Type": "application/json"})
            response = connection.getresponse()
            self.assertEqual(response.status, 401)
            response.read()
            for _ in range(3):
                connection.request("POST", "/v1/sync", body, {"Content-Type": "application/json", "Authorization": "Bearer test-token"})
                response = connection.getresponse()
                self.assertEqual(response.status, 200)
                self.assertEqual(json.loads(response.read()), {"accepted": ["sale-1"]})
        finally:
            connection.close()
            server.shutdown()
            server.server_close()
            thread.join()


if __name__ == "__main__":
    unittest.main()
