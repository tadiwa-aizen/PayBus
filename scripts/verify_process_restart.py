"""Verify the sample shop survives an actual force-stop on a development emulator.

Run after MerchantFlowTest#saleReceiptRestartAndCashup, before Gradle uninstalls
the test app. Only emulator serials are accepted. No device data is cleared.
"""
import argparse
from contextlib import closing
from pathlib import Path
import sqlite3
import subprocess
import tempfile


parser = argparse.ArgumentParser()
parser.add_argument("--adb", required=True)
parser.add_argument("--serial", default="emulator-5554")
args = parser.parse_args()
if not args.serial.startswith("emulator-"):
    raise SystemExit("This check is restricted to a development emulator.")


def adb(*parts, check=True):
    return subprocess.run([args.adb, "-s", args.serial, *parts], capture_output=True, check=check)


def snapshot():
    adb("shell", "am", "force-stop", "zw.co.paybus")
    with tempfile.TemporaryDirectory(prefix="paybus-restart-") as directory:
        for suffix in ("", "-wal"):
            result = adb("exec-out", "run-as", "zw.co.paybus", "cat", "databases/paybus.db" + suffix, check=False)
            if result.returncode == 0:
                Path(directory, "paybus.db" + suffix).write_bytes(result.stdout)
        with closing(sqlite3.connect(Path(directory, "paybus.db"))) as db:
            return {
                "events": db.execute("SELECT id,hash FROM events ORDER BY seq").fetchall(),
                "balances": db.execute("SELECT * FROM balances ORDER BY account").fetchall(),
                "stock": db.execute("SELECT id,stock FROM products ORDER BY id").fetchall(),
                "credit": db.execute("SELECT id,amount FROM credits ORDER BY id").fetchall(),
                "sales": db.execute("SELECT count(*) FROM events WHERE type='sale'").fetchone()[0],
                "cashups": db.execute("SELECT count(*) FROM events WHERE type='cash_up'").fetchone()[0],
            }


before = snapshot()
assert before["sales"] == 1 and before["cashups"] == 1, "Run the sample checkout/cash-up test first"
adb("shell", "am", "start", "-W", "-n", "zw.co.paybus/.MainActivity")
after = snapshot()
assert before == after, "Persistent records changed across process restart"
assert sum(value for _, value in after["balances"]) == 0
adb("shell", "am", "start", "-W", "-n", "zw.co.paybus/.MainActivity")
print(f"PASS: {len(after['events'])} events, one sale, one cash-up, balances, stock and customer credit survived force-stop and restart.")
