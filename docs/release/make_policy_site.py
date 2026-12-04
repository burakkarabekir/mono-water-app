import argparse
import html
import re
from pathlib import Path

SOURCE = Path(__file__).parent / "privacy-policy.md"

LANGUAGES = {
    "English": ("en", "index.html", "Türkçe", "tr/"),
    "Türkçe": ("tr", "tr/index.html", "English", "../"),
}

PAGE = """<!doctype html>
<html lang="{lang}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title}</title>
<style>
:root {{ color-scheme: light dark; }}
body {{ margin: 0; font: 17px/1.6 -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
  background: #EEF6F8; color: #0F2A35; }}
main {{ max-width: 40rem; margin: 0 auto; padding: 3rem 1.25rem 4rem; }}
h1 {{ font-size: 1.6rem; line-height: 1.25; margin: 0 0 1.5rem; }}
a {{ color: #083F56; }}
nav {{ margin-bottom: 2rem; }}
@media (prefers-color-scheme: dark) {{
  body {{ background: #14181B; color: #E6ECEE; }}
  a {{ color: #8FD3EC; }}
}}
</style>
</head>
<body>
<main>
<nav><a href="{other_href}" lang="{other_lang}">{other_name}</a></nav>
<h1>{title}</h1>
{body}
</main>
</body>
</html>
"""


def inline(text):
    escaped = html.escape(text, quote=False)
    return re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", escaped)


def sections(markdown):
    parts = re.split(r"^## (.+)$", markdown, flags=re.MULTILINE)
    return {parts[i].strip(): parts[i + 1].strip() for i in range(1, len(parts), 2)}


def render(name, text, replacements):
    lang, _, other_name, other_href = LANGUAGES[name]
    for placeholder, value in replacements.items():
        text = text.replace(placeholder, value)
    leftover = re.search(r"\[[^\]]+\]", text)
    if leftover:
        raise SystemExit(f"unfilled placeholder in {name}: {leftover.group(0)}")
    paragraphs = [p.strip() for p in text.split("\n\n") if p.strip()]
    title = paragraphs[0].strip("*")
    body = "\n".join(f"<p>{inline(p)}</p>" for p in paragraphs[1:])
    other_lang = "tr" if lang == "en" else "en"
    return PAGE.format(
        lang=lang, title=html.escape(title), body=body,
        other_name=other_name, other_href=other_href, other_lang=other_lang,
    )


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--publisher", required=True)
    parser.add_argument("--contact", required=True)
    parser.add_argument("--date-en", required=True)
    parser.add_argument("--date-tr", required=True)
    parser.add_argument("--out", required=True, type=Path)
    args = parser.parse_args()

    replacements = {
        "[publisher name]": args.publisher,
        "[yayıncı adı]": args.publisher,
        "[contact address]": args.contact,
        "[iletişim adresi]": args.contact,
        "[date of publication]": args.date_en,
        "[yayın tarihi]": args.date_tr,
    }
    found = sections(SOURCE.read_text(encoding="utf-8"))
    for name, (_, target, _, _) in LANGUAGES.items():
        path = args.out / target
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(render(name, found[name], replacements), encoding="utf-8")
        print(path)


if __name__ == "__main__":
    main()
