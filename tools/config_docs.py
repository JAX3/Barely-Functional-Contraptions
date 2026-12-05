"""Writes the config documentation from the code, so it can't drift from it.

    python3 tools/config_docs.py

Reads src/main/java/.../config/ModConfigs.java (every section and option, with its comment, default and range) and the
labels in lang/en_us.json, and writes:

    docs/CONFIGURATION.md                          every option, by file and section
    docs/barelyfunctionalcontraptions-synced.toml  the synced file with every option at its default
    docs/barelyfunctionalcontraptions-client.toml  the client file likewise
"""
import json
import os
import re

ROOT = os.path.join(os.path.dirname(__file__), "..")
SRC = os.path.join(ROOT, "src", "main", "java", "com", "jax3", "barelyfunctionalcontraptions", "config", "ModConfigs.java")
LANG = os.path.join(ROOT, "src", "main", "resources", "assets", "barelyfunctionalcontraptions", "lang", "en_us.json")
DOCS = os.path.join(ROOT, "docs")
PREFIX = "barelyfunctionalcontraptions.configuration."


def statements(body):
    """Splits Java code into statements at top-level semicolons, minding strings and brackets."""
    out, cur, depth, i = [], "", 0, 0
    while i < len(body):
        ch = body[i]
        if ch == '"':
            j = i + 1
            while body[j] != '"':
                j += 2 if body[j] == "\\" else 1
            cur += body[i:j + 1]
            i = j + 1
            continue
        if ch in "([{":
            depth += 1
        elif ch in ")]}":
            depth -= 1
        if ch == ";" and depth == 0:
            out.append(cur.strip())
            cur = ""
        else:
            cur += ch
        i += 1
    return out


def strings(text):
    return [json.loads('"' + s + '"') for s in re.findall(r'"((?:[^"\\]|\\.)*)"', text)]


def top_args(text):
    """The top-level comma-separated arguments of a call's argument list."""
    args, cur, depth = [], "", 0
    i = 0
    while i < len(text):
        ch = text[i]
        if ch == '"':
            j = i + 1
            while text[j] != '"':
                j += 2 if text[j] == "\\" else 1
            cur += text[i:j + 1]
            i = j + 1
            continue
        if ch in "([{":
            depth += 1
        elif ch in ")]}":
            depth -= 1
        if ch == "," and depth == 0:
            args.append(cur.strip())
            cur = ""
        else:
            cur += ch
        i += 1
    if cur.strip():
        args.append(cur.strip())
    return args


def value(expr):
    """A Java default or bound as a TOML value."""
    expr = re.sub(r"\s+", " ", expr.strip())
    if expr.startswith("List.of("):
        return json.dumps(strings(expr))
    if expr in ("Integer.MAX_VALUE",):
        return str(2 ** 31 - 1)
    if expr in ("true", "false") or expr.startswith('"'):
        return expr
    num = expr.replace("_", "").rstrip("DdFf")
    if "*" in num:
        a, b = num.split("*")
        return str(int(a) * int(b))
    return num


def parse(block):
    """[(section key, section comment, [(key, translation, comment, default, (min, max) or None)])]"""
    sections, current = [], ("", "", [])
    for st in statements(block):
        push = re.search(r'\.push\("(\w+)"\)$', st)
        if push:
            current = (push.group(1), " ".join(strings(re.search(r"b\.comment\(([\s\S]*?)\)\s*\.translation", st).group(1))), [])
            sections.append(current)
            continue
        if st == "b.pop()":
            current = ("", "", [])
            continue
        m = re.search(r'\.translation\("([^"]+)"\)\s*\.(define\w*)\(([\s\S]*)\)$', st)
        if not m:
            continue
        com = re.search(r"b\.comment\(([\s\S]*?)\)\s*\.translation", st)
        args = top_args(m.group(3))
        rng = (value(args[2]), value(args[3])) if m.group(2) == "defineInRange" else None
        option = (json.loads(args[0]), m.group(1), strings(com.group(1)) if com else [], value(args[1]), rng)
        if not current[0] and (not sections or sections[-1][0]):
            sections.append(current)
        current[2].append(option)
    return sections


def main():
    src = open(SRC, encoding="utf-8").read()
    lang = json.load(open(LANG, encoding="utf-8"))
    start = lambda marker: src.index(marker) + len(marker)
    server = src[start("Server(ModConfigSpec.Builder b) {"):src.index("public static final class Client")]
    client = src[start("Client(ModConfigSpec.Builder b) {"):]
    files = [("barelyfunctionalcontraptions-synced.toml", "synced", parse(server)),
             ("barelyfunctionalcontraptions-client.toml", "client", parse(client))]

    md = ["# Barely Functional Contraptions: configuration", "",
          "Written by `tools/config_docs.py` from `ModConfigs.java`; don't edit by hand.", "",
          "The mod has two config files, both editable in game from *Mods → Barely Functional Contraptions → Config*:", "",
          "| File | Where | What |", "|---|---|---|",
          "| `barelyfunctionalcontraptions-synced.toml` | `config/` (on 26.3 a copy in `<world>/syncedconfig/` overrides it for that "
          "world; on 26.1 and 26.2 it's in `<world>/serverconfig/`) | Gameplay and balance. Synced to every client on join, so "
          "windows and JEI show the server's numbers. |",
          "| `barelyfunctionalcontraptions-client.toml` | `config/` | Looks and sounds, for each player. |", "",
          "NeoForge reloads a file when it's saved, and the values are read live, so no restart is needed (JEI shows the values "
          "from when you joined: rejoin to refresh it). Out-of-range values are put back to the default, with a warning in the "
          "log. Copies with every option at its default: [synced](barelyfunctionalcontraptions-synced.toml), "
          "[client](barelyfunctionalcontraptions-client.toml).", "",
          "**Until 1.5.31 there were four files** (`-sheep-synced`, `-mycelial-synced`, `-sheep-client` and `-mycelial-client`). "
          "The first time 1.5.32 or later loads, it copies every setting the new files still have out of the old ones beside "
          "them and renames the old files to `<name>.migrated`. 1.5.32 also made 171 rarely changed options fixed values; "
          "they keep their old defaults and are listed in `config/Tuning.java`.", ""]
    for name, kind, sections in files:
        md += [f"## `{name}`", ""]
        toml = []
        for key, comment, options in sections:
            if key:
                label = lang.get(PREFIX + key, key)
                md += [f"### {label} (`[{key}]`)", "", comment, ""] if comment else [f"### {label} (`[{key}]`)", ""]
                toml += ["#" + line for line in comment.split("\n")] if comment else []
                toml.append(f"[{key}]")
            md += ["| Option | In game | Default | What it does |", "|---|---|---|---|"]
            for opt, tr, lines, default, rng in options:
                label = lang.get(tr, opt)
                text = " ".join(lines).replace("|", "\\|")
                if rng:
                    text += f" Range {rng[0]} to {rng[1]}."
                shown = default if len(default) < 60 else default[:57] + "…"
                md.append(f"| `{opt}` | {label} | `{shown}` | {text} |")
                indent = "\t" if key else ""
                toml += [indent + "#" + line for line in lines]
                if rng:
                    toml += [indent + f"# Default: {default}", indent + f"# Range: {rng[0]} ~ {rng[1]}"]
                toml.append(indent + f"{opt} = {default}")
            md.append("")
            toml.append("")
        with open(os.path.join(DOCS, name), "w", encoding="utf-8") as fh:
            fh.write("\n".join(toml).rstrip("\n") + "\n")
    with open(os.path.join(DOCS, "CONFIGURATION.md"), "w", encoding="utf-8") as fh:
        fh.write("\n".join(md).rstrip("\n") + "\n")
    print("wrote docs/CONFIGURATION.md and the two default config files")


if __name__ == "__main__":
    main()
