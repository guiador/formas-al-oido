"""Verify the generated bank against the unified zero-NumPy/C-DSP Genny 0.2.0 fork.

Run with standard Python (no NumPy/SciPy required):
    python tools/tests/check_genny_fork.py ../genny-tts
"""
import array
import hashlib
import importlib.util
import json
import math
from pathlib import Path
import statistics
import struct
import sys
import time
from unittest.mock import patch
import wave

ROOT = Path(__file__).resolve().parents[2]
spec = importlib.util.spec_from_file_location("bank_builder", ROOT/"tools/Build-Genny-Voice.py")
builder = importlib.util.module_from_spec(spec)
spec.loader.exec_module(builder)
source, fork, signature = builder.source_signature(Path(sys.argv[1]).resolve())
assert fork and signature["native_dsp"] and signature["zero_numpy_engine"], (
    "This check requires the unified zero-NumPy genny-tts 0.2.0 fork and its compiled C DSP"
)
import genny_bridge as bridge
import genny_engine as engine

metadata = json.loads((ROOT/"core/assets/voice/genny-es.json").read_text(encoding="utf-8"))
assert metadata["synthesis"] == signature, "Bank provenance differs from the current source"
raw = (ROOT/"core/assets/voice/genny-es.bin").read_bytes()
assert hashlib.sha256(raw).hexdigest() == metadata["bank_sha256"]
magic, rate, count = struct.unpack_from(">4sii", raw)
assert magic == b"GNV1" and rate == builder.RATE and count == metadata["entries"]
words = {}
offset = 12
for _ in range(count):
    size, = struct.unpack_from(">H", raw, offset)
    offset += 2
    key = raw[offset:offset+size].decode("utf-8")
    offset += size
    size, = struct.unpack_from(">i", raw, offset)
    offset += 4
    words[key] = raw[offset:offset+size]
    offset += size
assert offset == len(raw)

for word in ("tres", "raíz", "cuatro", "sobre", "@r", "y"):
    expected_pcm = builder.render((word, word[1:].upper() if word.startswith("@") else word, False))[1]
    assert expected_pcm == words[word], word

for phrase_key, phrase_text, is_teacher in (
    ("#igual a", "igual a", False),
    ("#elevado a", "elevado a", False),
    ("#raíz cuadrada de", "raíz cuadrada de", False),
    ("#nota", "nota", True),
):
    assert phrase_key in words, f"Missing phrase in bank: {phrase_key}"
    assert builder.render((phrase_key, phrase_text, is_teacher))[1] == words[phrase_key], phrase_key

# Measure C DSP vs Pure-Python fallback on non-fricated and R/RR phrases without NumPy/SciPy
text = "Pero, perro. Caro, carro. Tres, comer."
voiced_text = "La mano mala."
params = dict(builder.PARAMS)
measurements = {}
signals = {}

# 1. Native C DSP timing
bridge.render(text, params, {}, rate)  # warm-up
c_timings = []
for _ in range(5):
    start = time.perf_counter()
    sig_c = bridge.render(text, params, {}, rate)
    c_timings.append((time.perf_counter() - start) * 1000)
measurements["native_c"] = round(statistics.median(c_timings), 3)
signals["native_c"] = [float(v) for v in sig_c]
voiced_c = [float(v) for v in bridge.render(voiced_text, params, {}, rate)]

# 2. Pure-Python fallback timing (with _NATIVE_DSP disabled)
with patch.object(engine, "_NATIVE_DSP", None), patch.object(engine, "_NATIVE_DSP_TRIED", True):
    bridge.render(text, params, {}, rate)  # warm-up
    py_timings = []
    for _ in range(5):
        start = time.perf_counter()
        sig_py = bridge.render(text, params, {}, rate)
        py_timings.append((time.perf_counter() - start) * 1000)
    measurements["python_fallback"] = round(statistics.median(py_timings), 3)
    signals["python_fallback"] = [float(v) for v in sig_py]
    voiced_py = [float(v) for v in bridge.render(voiced_text, params, {}, rate)]

assert len(voiced_c) == len(voiced_py)
max_voiced_error = max(abs(a - b) for a, b in zip(voiced_c, voiced_py))
assert max_voiced_error < 1e-10, f"C DSP vs Python fallback divergence: {max_voiced_error}"

out = ROOT/"core/tests/out"
out.mkdir(parents=True, exist_ok=True)
for name, signal in (("fork", signals["native_c"]), ("fallback", signals["python_fallback"])):
    pcm = array.array("h", (int(max(-1.0, min(1.0, v)) * 24000.0) for v in signal))
    if sys.byteorder != "little":
        pcm.byteswap()
    with wave.open(str(out/f"genny-r-{name}.wav"), "wb") as wav:
        wav.setnchannels(1)
        wav.setsampwidth(2)
        wav.setframerate(rate)
        wav.writeframes(pcm.tobytes())

report = {
    "revision": signature["revision"],
    "zero_numpy_engine": True,
    "bank_entries": count,
    "bank_words": metadata["words"],
    "bank_phrases": metadata["phrases"],
    "bank_matches_fork": True,
    "host_median_ms": measurements,
    "speedup": round(measurements["python_fallback"] / measurements["native_c"], 2),
    "max_voiced_sample_error": max_voiced_error,
    "scope": "Host synthesis only (zero-NumPy C DSP vs pure-Python fallback); not Android latency or perceptual intelligibility.",
}
(out/"genny-fork-checks.json").write_text(json.dumps(report, indent=2)+"\n", encoding="utf-8")
print(json.dumps(report, indent=2))
