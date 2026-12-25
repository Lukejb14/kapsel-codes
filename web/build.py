"""Baut die Web-Version nach _site/: dieselbe index.html wie in der Android-App plus die Ergänzungen aus web/."""
import json, pathlib, shutil

root = pathlib.Path(__file__).resolve().parent.parent
src, web, out = root / "app/src/main/assets", root / "web", root / "_site"
shutil.rmtree(out, ignore_errors=True)
shutil.copytree(src, out)
shutil.copytree(web / "icons", out / "icons")
for f in ("web.js", "manifest.webmanifest"):
    shutil.copy(web / f, out / f)

HEAD = """<link rel="manifest" href="manifest.webmanifest">
<link rel="icon" type="image/png" href="icons/icon-192.png">
<link rel="apple-touch-icon" href="icons/icon-180.png">
<meta name="apple-mobile-web-app-title" content="Cocktail Pods">
<meta name="description" content="Print replacement lids with working barcodes for cocktail capsule machines. Unofficial hobby project.">
<style>@media (pointer:coarse){input[type=text],input[type=search],select,textarea{font-size:16px!important}}</style>
</head>"""
html = (out / "index.html").read_text(encoding="utf-8")
for tag, new in (("</head>", HEAD), ("</body>", '<script src="web.js"></script>\n</body>')):
    if html.count(tag) != 1:
        raise SystemExit(f"{tag} kommt in index.html nicht genau einmal vor")
    html = html.replace(tag, new)
(out / "index.html").write_text(html, encoding="utf-8")

files = ["./"] + sorted(p.relative_to(out).as_posix() for p in out.rglob("*") if p.is_file() and p.name != "index.html")
(out / "sw.js").write_text((web / "sw.js").read_text(encoding="utf-8").replace("__FILES__", json.dumps(files)), encoding="utf-8")
print(len(files), "Dateien in", out)
