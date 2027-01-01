# Receives the frames of render.html: POST /f?n saves frame n, /log prints, /done ends.
import http.server, os, sys, threading
OUT = sys.argv[2]; os.makedirs(OUT, exist_ok=True)
class H(http.server.SimpleHTTPRequestHandler):
    def log_message(self, *a): pass
    def do_POST(self):
        body = self.rfile.read(int(self.headers.get("Content-Length", 0)))
        path, _, q = self.path.partition("?")
        if path == "/f":
            open(f"{OUT}/{int(q):05d}.png", "wb").write(body)
        elif path == "/log":
            print(body.decode(), flush=True)
        elif path == "/done":
            print("done", flush=True); threading.Thread(target=self.server.shutdown).start()
        self.send_response(200); self.send_header("Access-Control-Allow-Origin", "*"); self.end_headers()
os.chdir(os.path.dirname(os.path.abspath(__file__)))
http.server.ThreadingHTTPServer(("127.0.0.1", int(sys.argv[1])), H).serve_forever()
