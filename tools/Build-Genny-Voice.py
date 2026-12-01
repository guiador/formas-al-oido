"""Build an offline Spanish voice bank from the user's chosen Genny checkout (not bundled).

Usage: python tools/Build-Genny-Voice.py path/to/genny-checkout
Supports both zero-NumPy/SciPy C-DSP genny-tts 0.2.0+ and original ogomez92/genny checkouts.
Only synthesized PCM, project vocabulary, multi-word phrases and provenance ship.
"""
import argparse
import array
import concurrent.futures
import hashlib
import json
import math
from pathlib import Path
import re
import struct
import subprocess
import sys
import time

ROOT = Path(__file__).resolve().parent.parent
RATE = 16000
PARAMS = {"lang": "es", "voice": "female", "rate": 1.12, "seed": 0}
TEACHER_PARAMS = {"lang": "es", "voice": "crisp_reader", "rate": 1.08, "seed": 0}

PHRASES = [
    ("abre paréntesis", False),
    ("cierra paréntesis", False),
    ("elevado a", False),
    ("al cuadrado", False),
    ("al cubo", False),
    ("igual a", False),
    ("dividido entre", False),
    ("raíz cuadrada de", False),
    ("seno de", False),
    ("coseno de", False),
    ("tangente de", False),
    ("menor o igual que", False),
    ("mayor o igual que", False),
    ("menor que", False),
    ("mayor que", False),
    ("por ciento", False),
    ("signo más", False),
    ("signo menos", False),
    ("signo de multiplicación", False),
    ("signo de división", False),
    ("punto de partida", False),
    ("inicio de grupo", False),
    ("fin de grupo", False),
    ("inicio de fracción", False),
    ("fin de fracción", False),
    ("fin de potencia", False),
    ("opuesto de", False),
    ("fin del opuesto", False),
    ("denominador común", False),
    ("resultado exacto", False),
    ("espacio vacío", False),
    ("un millón", False),
    ("en pausa", False),
    ("recorrido terminado", False),
    ("continuando recorrido", False),
    ("marcador guardado", False),
    ("final del recorrido", False),
    ("centro de la región", False),
    ("esquina del cuadrado", False),
    ("extremo del segmento", False),
    ("vértice de la parábola", False),
    ("punto mínimo", False),
    ("trazo curvo", False),
    ("línea recta", False),
    ("eje vertical ye", False),
    ("eje horizontal equis", False),
    ("sobre el eje equis", False),
    ("sobre el eje ye", False),
    ("superior izquierda", False),
    ("superior derecha", False),
    ("inferior derecha", False),
    ("inferior izquierda", False),
    ("nota", True),
    ("pista", True),
    ("explicación", True),
    ("comentario", True),
    ("anotación", True),
    ("etapa del profesor", True),
    ("no hay anotación guardada para este elemento", True),
    ("este nivel de la anotación está vacío", True),
]


def initialize(source, fork):
    sys.path.insert(0, str(source))
    global synthesize
    if fork:
        from genny_bridge import render as bridge_render
        def _synth(text, raw=False, teacher=False):
            p = dict(TEACHER_PARAMS if teacher else PARAMS)
            return bridge_render(text, p, {}, RATE, raw)
        synthesize = _synth
    else:
        from genny.speech import render_speech
        def _synth(text, raw=False, teacher=False):
            p = dict(PARAMS)
            if teacher:
                p["rate"] = 1.05
            return render_speech(
                None if raw else text, sr=RATE, phonemes=text if raw else None, **p)
        synthesize = _synth


def source_signature(checkout):
    """Hash actual synthesis sources and loaded native binary, not just upstream HEAD."""
    fork = (checkout/"app/src/main/python/genny_bridge.py").is_file()
    source = checkout/"app/src/main/python" if fork else checkout
    initialize(source, fork)
    files = sorted((source/"genny").glob("*.py"))
    cmudict = source/"genny/data/cmudict.txt.gz"
    if cmudict.is_file():
        files.append(cmudict)
    revision_file = checkout/"revision.txt"
    if fork:
        for extra in ("genny_bridge.py", "genny_engine.py", "spanish_r.py", "spanish_text.py"):
            candidate = source/extra
            if candidate.is_file():
                files.append(candidate)
        metadata = json.loads((checkout/"app/src/main/assets/upstream.json").read_text(encoding="utf-8-sig"))
        revision = metadata["revision"]
        from genny_bridge import _init_native_dsp
        native = _init_native_dsp()
        if native is not None:
            files.append(Path(native._name).resolve())
    else:
        native = None
        revision = revision_file.read_text().strip() if revision_file.exists() else subprocess.check_output(
            ["git", "-C", str(checkout), "rev-parse", "HEAD"], text=True).strip()
    hashes = {}
    for p in files:
        try:
            key = p.relative_to(source).as_posix()
        except ValueError:
            key = p.name
        hashes[key] = hashlib.sha256(p.read_bytes()).hexdigest()
    signature = {
        "revision": revision,
        "files": hashes,
        "fork_spanish_r": fork,
        "zero_numpy_engine": (source/"genny_engine.py").is_file(),
        "native_dsp": native is not None,
        "sample_rate": RATE,
        "params": PARAMS,
        "teacher_params": TEACHER_PARAMS,
        "phrases_count": len(PHRASES),
        "generator_sha256": hashlib.sha256(Path(__file__).read_bytes()).hexdigest(),
    }
    return source, fork, signature


def _trim_and_pack_pcm16(signal, key):
    samples = [float(v) for v in signal]
    n = len(samples)
    if not n or not all(math.isfinite(v) for v in samples):
        raise ValueError(f"Invalid audio for {key}")
    first = -1
    last = -1
    for i, v in enumerate(samples):
        if abs(v) > 0.001:
            if first < 0:
                first = i
            last = i
    if first >= 0:
        start = max(0, first - 80)
        end = min(n, last + 81)
        samples = samples[start:end]
        n = len(samples)
    fade = min(64, n // 2)
    if fade > 1:
        denom = float(fade - 1)
        for i in range(fade):
            w = i / denom
            samples[i] *= w
            samples[n - 1 - i] *= w
    pcm = array.array("h", (int(max(-1.0, min(1.0, v)) * 24000.0) for v in samples))
    if sys.byteorder != "little":
        pcm.byteswap()
    return pcm.tobytes()


def render(entry):
    key, text = entry[0], entry[1]
    teacher = bool(entry[2]) if len(entry) > 2 else False
    if key == "y":
        signal = synthesize("I1", raw=True, teacher=False)
    else:
        signal = synthesize(text, raw=False, teacher=teacher)
    return key, _trim_and_pack_pcm16(signal, key)


def _safe_cache_name(key):
    if key.startswith("#"):
        digest = hashlib.sha256(key.encode("utf-8")).hexdigest()[:16]
        slug = re.sub(r"[^a-záéíóúüñ0-9]+", "_", key[1:])[:32].strip("_")
        return f"_phrase_{slug}_{digest}.pcm"
    return f"{key}.pcm"


def collect_entries():
    words = set()
    for folder in ("core/src", "android/src", "windows/src"):
        for path in (ROOT/folder).rglob("*"):
            if path.suffix not in (".java", ".cs"):
                continue
            for literal in re.findall(r'"((?:[^"\\]|\\.)*)"', path.read_text(encoding="utf-8")):
                words.update(re.findall("[a-záéíóúüñ]+", literal.lower()))
    words.update(re.findall("[a-záéíóúüñ]+", (ROOT/"core/assets/vision/labels.tsv").read_text(encoding="utf-8").lower()))
    for fao in (ROOT/"core/assets/teaching").glob("*.fao"):
        words.update(re.findall("[a-záéíóúüñ]+", fao.read_text(encoding="utf-8").lower()))
    words.update((
        "veintiún millón millones mil billón billones dieciséis veintidós veintitrés veintiséis "
        "kilómetro kilómetros centímetro centímetros milímetro milímetros kilogramo kilogramos "
        "miligramo miligramos mililitro mililitros hercio hercios kilohercio kilohercios "
        "megahercio megahercios gigahercio gigahercios kilobyte kilobytes megabyte megabytes "
        "gigabyte gigabytes terabyte terabytes euro euros dólar dólares página páginas "
        "número etcétera señor señora doctor doctora usted ustedes artículo capítulo "
        "aproximadamente arroba numeral"
    ).split())
    for phrase_text, _ in PHRASES:
        words.update(re.findall("[a-záéíóúüñ]+", phrase_text.lower()))
    # Exclude vowelless format/regex tokens (like "hh" from "yyyyMMdd-HHmm") unless it is the conjunction "y".
    entries = [
        (word, word, False)
        for word in sorted(words)
        if len(word) <= 30 and (word == "y" or re.search("[aeiouáéíóúü]", word))
    ]
    entries += [("@"+letter, letter.upper(), False) for letter in "abcdefghijklmnñopqrstuvwxyz"]
    seen_phrases = set()
    for phrase_text, is_teacher in PHRASES:
        norm = " ".join(re.findall("[a-záéíóúüñ]+", phrase_text.lower()))
        key = "#" + norm
        if norm and key not in seen_phrases:
            seen_phrases.add(key)
            entries.append((key, phrase_text, is_teacher))
    return entries


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("checkout", type=Path)
    parser.add_argument("--workers", type=int, default=4)
    args = parser.parse_args()
    if not 1 <= args.workers <= 16:
        parser.error("--workers must be between 1 and 16")
    source, fork, signature = source_signature(args.checkout.resolve())
    entries = collect_entries()
    fingerprint = hashlib.sha256(json.dumps(signature, sort_keys=True).encode()).hexdigest()
    cache = ROOT/"tools/tts-cache/words"/fingerprint
    cache.mkdir(parents=True, exist_ok=True)
    pending = [entry for entry in entries if not (cache/_safe_cache_name(entry[0])).exists()]
    start = time.monotonic()
    if pending:
        with concurrent.futures.ProcessPoolExecutor(
                max_workers=args.workers,
                initializer=initialize,
                initargs=(source, fork)) as pool:
            for count, (key, pcm) in enumerate(pool.map(render, pending), 1):
                (cache/_safe_cache_name(key)).write_bytes(pcm)
                if count % 100 == 0 or count == len(pending):
                    print(f"Genny: {count}/{len(pending)} entradas nuevas, {time.monotonic()-start:.1f}s", flush=True)
    target = ROOT/"core/assets/voice"
    target.mkdir(parents=True, exist_ok=True)
    bank = target/"genny-es.bin"
    temporary = target/"genny-es.bin.tmp"
    with temporary.open("wb") as output:
        output.write(b"GNV1"+struct.pack(">ii", RATE, len(entries)))
        for key, _, _ in entries:
            encoded = key.encode("utf-8")
            pcm = (cache/_safe_cache_name(key)).read_bytes()
            output.write(struct.pack(">H", len(encoded))+encoded+struct.pack(">i", len(pcm))+pcm)
    if bank.exists() and hashlib.sha256(temporary.read_bytes()).digest() == hashlib.sha256(bank.read_bytes()).digest():
        temporary.unlink()
    else:
        for attempt in range(6):
            try:
                temporary.replace(bank)
                break
            except PermissionError:
                if attempt == 5:
                    raise
                time.sleep(.2 * 2**attempt)
    phrase_count = sum(1 for k, _, _ in entries if k.startswith("#"))
    word_count = sum(1 for k, _, _ in entries if not k.startswith("#") and not k.startswith("@"))
    provenance = {
        "source": "https://github.com/ogomez92/genny",
        "revision": signature["revision"],
        "speech_sha256": signature["files"]["genny/speech.py"],
        "engine_sha256": signature["files"].get("genny_engine.py", ""),
        "sample_rate": RATE,
        "voice": "female",
        "teacher_voice": TEACHER_PARAMS["voice"],
        "language": "es",
        "entries": len(entries),
        "words": word_count,
        "phrases": phrase_count,
        "bank_sha256": hashlib.sha256(bank.read_bytes()).hexdigest(),
        "fallback": "Unknown words are spelled using Spanish letter names.",
        "synthesis": signature,
        "cache_fingerprint": fingerprint,
    }
    (target/"genny-es.json").write_text(json.dumps(provenance, ensure_ascii=False, indent=2)+"\n", encoding="utf-8")
    print(f"Genny: {bank.stat().st_size} bytes, {len(entries)} entradas ({word_count} palabras, {phrase_count} frases continuas)", flush=True)


if __name__ == "__main__":
    main()
