"""Serve the demo banking UI at http://localhost:8000."""
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from pathlib import Path
import os
ROOT = Path(__file__).parent / "app"
os.chdir(ROOT)
print("Northstar Bank demo: http://localhost:8000")
ThreadingHTTPServer(("127.0.0.1", 8000), SimpleHTTPRequestHandler).serve_forever()
