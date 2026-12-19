#!/usr/bin/env python3
import argparse
import hashlib
import json
import zipfile
from pathlib import Path


def save(path, data):
    with path.open("xb") as output:
        output.write(data)


def repeated(path, token, size, prefix=b"", suffix=b""):
    remaining = size - len(prefix) - len(suffix)
    if remaining < 0:
        raise ValueError("Fixture too small")
    block = token * max(1, 65536 // len(token))
    with path.open("xb") as output:
        output.write(prefix)
        while remaining:
            count = min(remaining, len(block))
            output.write(block[:count])
            remaining -= count
        output.write(suffix)


def digest(path):
    sha = hashlib.sha256()
    with path.open("rb") as stream:
        while True:
            block = stream.read(65536)
            if not block:
                break
            sha.update(block)
    return sha.hexdigest()


def epub(path, version):
    container = (
        '<?xml version="1.0"?>'
        '<container xmlns="urn:oasis:names:tc:opendocument:xmlns:container" version="1.0">'
        '<rootfiles><rootfile full-path="OEBPS/book.opf" '
        'media-type="application/oebps-package+xml"/></rootfiles></container>'
    )
    package = (
        '<package xmlns="http://www.idpf.org/2007/opf" version="' + version + '" '
        'unique-identifier="id"><metadata xmlns:dc="http://purl.org/dc/elements/1.1/">'
        '<dc:identifier id="id">porto-fixture</dc:identifier>'
        '<dc:title>Porto synthetic book</dc:title><dc:language>en</dc:language>'
        '</metadata><manifest><item id="c" href="chapter.xhtml" '
        'media-type="application/xhtml+xml"/></manifest>'
        '<spine><itemref idref="c"/></spine></package>'
    )
    chapter = (
        '<!DOCTYPE html><html xmlns="http://www.w3.org/1999/xhtml">'
        '<head><title>Fixture</title></head><body>'
        '<h1>Chapter one</h1><p>Offline reading fixture.</p>'
        '<table><tr><td>A</td><td>B</td></tr></table></body></html>'
    )
    with zipfile.ZipFile(path, "x") as archive:
        for name, text in (
            ("mimetype", "application/epub+zip"),
            ("META-INF/container.xml", container),
            ("OEBPS/book.opf", package),
            ("OEBPS/chapter.xhtml", chapter),
        ):
            info = zipfile.ZipInfo(name, (2026, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_STORED
            archive.writestr(info, text.encode("utf-8"))


def pdf(path, count, mixed=False):
    objects = []
    page_ids = [4 + index * 2 for index in range(count)]
    kids = " ".join(str(value) + " 0 R" for value in page_ids)
    objects.append(b"<< /Type /Catalog /Pages 2 0 R >>")
    objects.append(
        ("<< /Type /Pages /Count " + str(count) + " /Kids [" + kids + "] >>").encode()
    )
    objects.append(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>")
    for index, page_id in enumerate(page_ids):
        size = "842 595" if mixed and index % 2 else "595 842"
        page = (
            "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + size + "] "
            "/Resources << /Font << /F1 3 0 R >> >> "
            "/Contents " + str(page_id + 1) + " 0 R >>"
        )
        stream = (
            "BT /F1 16 Tf 50 500 Td (Porto synthetic page "
            + str(index + 1) + ") Tj ET"
        ).encode()
        objects.append(page.encode())
        objects.append(
            b"<< /Length " + str(len(stream)).encode()
            + b" >>\nstream\n" + stream + b"\nendstream"
        )
    with path.open("xb") as output:
        output.write(b"%PDF-1.4\n%\xe2\xe3\xcf\xd3\n")
        offsets = [0]
        for index, body in enumerate(objects, 1):
            offsets.append(output.tell())
            output.write(str(index).encode() + b" 0 obj\n")
            output.write(body + b"\nendobj\n")
        position = output.tell()
        output.write(("xref\n0 " + str(len(offsets)) + "\n").encode())
        output.write(b"0000000000 65535 f \n")
        for offset in offsets[1:]:
            output.write(("%010d 00000 n \n" % offset).encode())
        trailer = (
            "trailer\n<< /Size " + str(len(offsets))
            + " /Root 1 0 R >>\nstartxref\n" + str(position) + "\n%%EOF\n"
        )
        output.write(trailer.encode())


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("directory", type=Path)
    parser.add_argument("--large", action="store_true")
    args = parser.parse_args()

    root = args.directory.expanduser().resolve()
    root.mkdir(parents=True, exist_ok=False)

    sample = "\u041f\u043e\u0440\u0442\u043e: \u0442\u0435\u0441\u0442"
    save(root / "small.txt", b"Porto\nOffline fixture\n")
    save(root / "legacy.txt", sample.encode("windows-1251"))
    save(root / "utf16le.txt", b"\xff\xfe" + sample.encode("utf-16le"))
    save(root / "utf16be.txt", b"\xfe\xff" + sample.encode("utf-16be"))
    save(root / "boundary.txt", b"a" * 8191 + sample.encode("utf-8"))
    save(root / "crlf.txt", b"first\r\n\r\nlast")
    save(root / "quotes.csv", b'name,value\r\n"a,b","1,2"\r\n')
    save(root / "sample.md", b"# Porto\n\nA **document**.\n\n|A|B|\n|---|---|\n|1|2|\n\n    code\n")
    save(root / "broken.pdf", b"%PDF-1.7\ntruncated")
    save(root / "disguised.pdf", b"\x89PNG\r\n\x1a\n")
    save(root / "binary.txt", b"\x00\x01\x02\x03" * 500)
    save(root / "spreadsheet.csv", b"\xd0\xcf\x11\xe0\xa1\xb1\x1a\xe1")
    save(root / "book.fb2", (
        '<?xml version="1.0" encoding="windows-1251"?>'
        '<FictionBook><body><section><title><p>Porto</p></title>'
        '<p>' + sample + '</p></section></body></FictionBook>'
    ).encode("windows-1251"))

    epub(root / "book2.epub", "2.0")
    epub(root / "book3.epub", "3.0")
    pdf(root / "sample.pdf", 10)
    pdf(root / "mixed.pdf", 16, mixed=True)

    if args.large:
        mib = 1024 * 1024
        repeated(root / "single-10m.txt", b"x", 10 * mib)
        repeated(root / "single-50m.json", b"x", 50 * mib, b'{"text":"', b'"}')
        repeated(
            root / "legacy-200m.csv",
            (sample + ";123;456\r\n").encode("windows-1251"),
            200 * mib,
        )
        pdf(root / "long-1000.pdf", 1000, mixed=True)

    entries = []
    for path in sorted(root.iterdir()):
        entries.append({
            "file": path.name,
            "bytes": path.stat().st_size,
            "sha256": digest(path),
        })
        print("[ created ]", path.name, path.stat().st_size)

    save(
        root / "manifest.json",
        (json.dumps(entries, indent=2, ensure_ascii=True) + "\n").encode("ascii"),
    )
    print("[ ready ]", root)


if __name__ == "__main__":
    main()
