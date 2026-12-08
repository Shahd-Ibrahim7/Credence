#!/usr/bin/env python3
"""Adds a name/ID comment at the top of every .java file under src/. Safe to run twice."""
import sys, pathlib
if len(sys.argv) != 3:
    sys.exit('usage: python tools/add_headers.py "Your Name" "Your ID"')
marker = "// Student: "
header = f"{marker}{sys.argv[1]} | ID: {sys.argv[2]}\n"
count = 0
for p in pathlib.Path('src').rglob('*.java'):
    raw = p.read_bytes()
    text = raw.decode('utf-8')
    if text.startswith(marker):
        continue
    crlf = '\r\n' in text
    h = header.replace('\n', '\r\n') if crlf else header
    p.write_bytes((h + text).encode('utf-8'))
    count += 1
print(f"Header added to {count} files.")
