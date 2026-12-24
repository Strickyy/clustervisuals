#!/usr/bin/env python3
"""The sources use Fabric "intermediary" names (class_310, method_1551...).
This writes a mappings jar in which the development names are the intermediary names."""
import io, re, sys, urllib.request, zipfile

version = "1.21.11"
url = f"https://maven.fabricmc.net/net/fabricmc/intermediary/{version}/intermediary-{version}-v2.jar"
jar = zipfile.ZipFile(io.BytesIO(urllib.request.urlopen(url).read()))
lines = jar.read("mappings/mappings.tiny").decode().splitlines()
header = lines[0].split("\t")
assert header[3:5] == ["official", "intermediary"], header

classes = {p[1]: p[2] for p in (l.split("\t") for l in lines[1:]) if p[0] == "c"}

def remap(desc):
    return re.sub(r"L([^;]+);", lambda m: "L" + classes.get(m.group(1), m.group(1)) + ";", desc)

out = ["tiny\t2\t0\tintermediary\tnamed"]
for line in lines[1:]:
    p = line.split("\t")
    if p[0] == "c":
        out.append(f"c\t{p[2]}\t{p[2]}")
    elif len(p) >= 5 and p[0] == "" and p[1] in ("m", "f"):
        out.append(f"\t{p[1]}\t{remap(p[2])}\t{p[4]}\t{p[4]}")

with zipfile.ZipFile(sys.argv[1], "w") as z:
    z.writestr("mappings/mappings.tiny", "\n".join(out) + "\n")
