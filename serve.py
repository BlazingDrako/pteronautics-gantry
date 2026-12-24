#!/usr/bin/env python3
"""Runs Pteronautics Gantry on this computer: python3 serve.py, then open http://localhost:8790
The browser's Java runtime reads the engine in pieces, so this server answers HTTP Range requests (Python's own does not)."""
import http.server, os, re, sys
class H(http.server.SimpleHTTPRequestHandler):
    protocol_version = 'HTTP/1.1'
    extensions_map = {**http.server.SimpleHTTPRequestHandler.extensions_map, '.js': 'text/javascript', '.jar': 'application/java-archive', '.woff2': 'font/woff2'}
    def end_headers(self):
        self.send_header('Accept-Ranges', 'bytes'); self.send_header('Cache-Control', 'no-cache'); super().end_headers()
    def do_GET(self):
        m = re.fullmatch(r'bytes=(\d*)-(\d*)', self.headers.get('Range', '')); p = self.translate_path(self.path)
        if not m or not os.path.isfile(p) or m[1] == m[2] == '': return super().do_GET()
        n = os.path.getsize(p); a = int(m[1]) if m[1] else max(0, n - int(m[2])); b = min(int(m[2]) if m[1] and m[2] else n - 1, n - 1)
        if a > b: self.send_response(416); self.send_header('Content-Range', f'bytes */{n}'); self.send_header('Content-Length', '0'); return self.end_headers()
        with open(p, 'rb') as f: f.seek(a); d = f.read(b - a + 1)
        self.send_response(206); self.send_header('Content-Type', self.guess_type(p)); self.send_header('Content-Range', f'bytes {a}-{b}/{n}'); self.send_header('Content-Length', str(len(d))); self.end_headers(); self.wfile.write(d)
    def log_message(self, *a): pass
if __name__ == '__main__':
    os.chdir(os.path.dirname(os.path.abspath(__file__))); port = int(os.environ.get('PORT') or (sys.argv[1] if len(sys.argv) > 1 else 8790))
    print(f'Pteronautics Gantry: http://localhost:{port}'); http.server.ThreadingHTTPServer(('127.0.0.1', port), H).serve_forever()
