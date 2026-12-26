#!/usr/bin/env python3
"""Procedurally synthesises every sound effect and music loop for Downtown Driver.

Only the Python standard library is required. The two music loops are encoded
to Ogg Vorbis with ffmpeg (the script falls back to WAV if ffmpeg is missing).

Usage:  python3 tools/generate_audio.py
Output: assets/audio/*.wav and assets/audio/music_*.ogg
"""
from __future__ import annotations

import array
import math
import os
import random
import shutil
import subprocess
import sys
import tempfile
import wave

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_DIR = os.path.join(ROOT, "assets", "audio")
SFX_RATE = 22050
MUSIC_RATE = 24000
TWO_PI = 2.0 * math.pi


# ----------------------------------------------------------------------
# Low-level helpers
# ----------------------------------------------------------------------
def write_wav(path: str, samples, rate: int) -> None:
    """Write float samples in [-1, 1] as 16-bit mono PCM."""
    pcm = array.array("h")
    peak = 0.0
    for s in samples:
        if abs(s) > peak:
            peak = abs(s)
    gain = 1.0 if peak <= 0.98 else 0.98 / peak
    for s in samples:
        v = max(-1.0, min(1.0, s * gain))
        pcm.append(int(round(v * 32767.0)))
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(rate)
        w.writeframes(pcm.tobytes())


def normalize(samples, target=0.85):
    peak = max(1e-9, max(abs(s) for s in samples))
    return [s * (target / peak) for s in samples]


def fade_edges(samples, rate, ms=4):
    n = len(samples)
    edge = max(1, int(rate * ms / 1000))
    for i in range(min(edge, n)):
        g = i / edge
        samples[i] *= g
        samples[n - 1 - i] *= g
    return samples


def encode_ogg(wav_path: str, ogg_path: str) -> bool:
    ffmpeg = shutil.which("ffmpeg")
    if not ffmpeg:
        return False
    try:
        subprocess.run(
            [ffmpeg, "-y", "-loglevel", "error", "-i", wav_path,
             "-c:a", "libvorbis", "-qscale:a", "4", ogg_path],
            check=True,
        )
        return os.path.exists(ogg_path)
    except Exception as exc:  # pragma: no cover - depends on host ffmpeg
        print(f"  ffmpeg failed ({exc}); keeping WAV instead", file=sys.stderr)
        return False


# ----------------------------------------------------------------------
# Sound effects
# ----------------------------------------------------------------------
def make_click():
    rate = SFX_RATE
    n = int(rate * 0.075)
    out = [0.0] * n
    phase = 0.0
    for i in range(n):
        t = i / rate
        f = 1250.0 - 420.0 * (t / 0.075)
        phase += TWO_PI * f / rate
        env = math.exp(-t * 55.0)
        out[i] = (math.sin(phase) + 0.25 * math.sin(phase * 2.0)) * env * 0.6
    return fade_edges(out, rate, 1), rate


def make_chime():
    """Two-note bright bell used for close passes."""
    rate = SFX_RATE
    dur = 0.62
    n = int(rate * dur)
    out = [0.0] * n
    notes = [(0.0, 987.77, 0.42), (0.11, 1318.51, 0.50)]
    for start, freq, vol in notes:
        s0 = int(start * rate)
        for i in range(s0, n):
            t = (i - s0) / rate
            env = math.exp(-t * 9.5) * min(1.0, t * 400.0)
            v = (math.sin(TWO_PI * freq * t)
                 + 0.35 * math.sin(TWO_PI * freq * 2.0 * t) * math.exp(-t * 18.0)
                 + 0.18 * math.sin(TWO_PI * freq * 3.01 * t) * math.exp(-t * 26.0))
            out[i] += v * env * vol
    return fade_edges(normalize(out, 0.8), rate, 3), rate


def make_crash():
    rate = SFX_RATE
    dur = 1.05
    n = int(rate * dur)
    rng = random.Random(77)
    out = [0.0] * n
    # Filtered noise crunch + metallic partials + low thump.
    lp = 0.0
    lp2 = 0.0
    for i in range(n):
        t = i / rate
        white = rng.uniform(-1.0, 1.0)
        cutoff = 0.55 * math.exp(-t * 7.0) + 0.06
        lp += (white - lp) * cutoff
        lp2 += (lp - lp2) * 0.35
        env = math.exp(-t * 4.6)
        crunch = lp2 * 3.2 * env
        scrape = math.sin(TWO_PI * 183.0 * t + 2.0 * math.sin(TWO_PI * 31.0 * t)) * math.exp(-t * 9.0) * 0.28
        thump_f = 95.0 * math.exp(-t * 5.0) + 34.0
        thump = math.sin(TWO_PI * (34.0 * t + (95.0 - 34.0) * (1.0 - math.exp(-t * 5.0)) / 5.0)) * math.exp(-t * 7.5) * 0.85
        out[i] = crunch + scrape + thump
        if t < 0.02:
            out[i] += white * 0.8 * (1.0 - t / 0.02)
    # A brief glassy tinkle tail.
    for start, freq, vol in [(0.06, 2310.0, 0.16), (0.13, 3140.0, 0.10), (0.21, 2760.0, 0.07)]:
        s0 = int(start * rate)
        for i in range(s0, min(n, s0 + int(0.3 * rate))):
            t = (i - s0) / rate
            out[i] += math.sin(TWO_PI * freq * t) * math.exp(-t * 22.0) * vol
    return fade_edges(normalize(out, 0.92), rate, 4), rate


def make_engine_loop():
    """2 second seamless loop. Runtime pitch-shifting turns this into the engine note."""
    rate = SFX_RATE
    dur = 2.0
    n = int(rate * dur)
    out = [0.0] * n
    # Frequencies are multiples of 0.5 Hz so the loop is numerically seamless.
    base = 76.0
    harmonics = [(1, 0.55), (2, 0.34), (3, 0.22), (4, 0.15), (5, 0.08),
                 (0.5, 0.28), (6, 0.10), (8, 0.06), (10, 0.035)]
    for i in range(n):
        t = i / rate
        v = 0.0
        for mult, amp in harmonics:
            v += amp * math.sin(TWO_PI * base * mult * t + (0.37 if mult % 2 else 0.0) * mult)
        # Half-order firing pulse and a gentle 12.5 Hz lope.
        lope = 0.86 + 0.14 * math.sin(TWO_PI * 12.5 * t)
        pulse = 0.72 + 0.28 * (0.5 + 0.5 * math.sin(TWO_PI * 38.0 * t))
        out[i] = v * lope * pulse
    return normalize(out, 0.72), rate


def make_scrape_loop():
    rate = SFX_RATE
    dur = 1.0
    n = int(rate * dur)
    rng = random.Random(1234)
    out = [0.0] * n
    partials = []
    for k in range(36):
        freq = rng.uniform(1500.0, 5200.0)
        freq = round(freq)  # integer Hz => whole cycles over the 1 s loop
        partials.append((freq, rng.uniform(0.4, 1.0), rng.uniform(0.0, TWO_PI)))
    for i in range(n):
        t = i / rate
        v = 0.0
        for freq, amp, ph in partials:
            v += amp * math.sin(TWO_PI * freq * t + ph)
        mod = 0.55 + 0.45 * math.sin(TWO_PI * 37.0 * t) * math.sin(TWO_PI * 5.0 * t + 0.7)
        out[i] = v * mod
    return normalize(out, 0.55), rate


# ----------------------------------------------------------------------
# Music synthesis
# ----------------------------------------------------------------------
class LoopBuffer:
    """Mono loop buffer; events wrap around the end so the loop is seamless."""

    def __init__(self, rate: int, seconds: float):
        self.rate = rate
        self.n = int(round(rate * seconds))
        self.data = [0.0] * self.n

    def add_note(self, start_s, dur_s, tone_fn, vol=1.0):
        s0 = int(round(start_s * self.rate)) % self.n
        length = int(round(dur_s * self.rate))
        rate = self.rate
        data = self.data
        n = self.n
        for j in range(length):
            idx = s0 + j
            if idx >= n:
                idx -= n
            data[idx] += tone_fn(j / rate, dur_s) * vol


def hz(midi: float) -> float:
    return 440.0 * (2.0 ** ((midi - 69.0) / 12.0))


def tone_saw(freq, attack=0.004, decay=6.0, harmonics=6, detune=0.0):
    phases = [TWO_PI * freq * (1.0 + detune * (k - 1)) for k in range(1, harmonics + 1)]

    def fn(t, dur):
        env = min(1.0, t / attack) * math.exp(-t * decay)
        v = 0.0
        for k, ph in enumerate(phases, start=1):
            v += math.sin(ph * t) / k
        return v * env
    return fn


def tone_square(freq, attack=0.003, decay=7.0, harmonics=5):
    def fn(t, dur):
        env = min(1.0, t / attack) * math.exp(-t * decay)
        v = 0.0
        for k in range(1, harmonics * 2, 2):
            v += math.sin(TWO_PI * freq * k * t) / k
        return v * env
    return fn


def tone_bell(freq, attack=0.005, decay=4.0):
    def fn(t, dur):
        env = min(1.0, t / attack) * math.exp(-t * decay)
        return (math.sin(TWO_PI * freq * t)
                + 0.3 * math.sin(TWO_PI * freq * 2.01 * t) * math.exp(-t * 8.0)
                + 0.12 * math.sin(TWO_PI * freq * 4.0 * t) * math.exp(-t * 14.0)) * env
    return fn


def tone_pad(freqs, attack=0.35, release=0.5, dur=2.0):
    def fn(t, note_dur):
        env = min(1.0, t / attack)
        rel = max(0.0, (t - (note_dur - release)) / release)
        env *= max(0.0, 1.0 - rel) ** 1.5
        v = 0.0
        for f, amp in freqs:
            v += amp * (math.sin(TWO_PI * f * t)
                        + 0.3 * math.sin(TWO_PI * f * 2.002 * t + 0.5) * math.exp(-t * 1.5))
        return v * env
    return fn


def tone_bass(freq, decay=5.0):
    def fn(t, dur):
        env = min(1.0, t / 0.006) * math.exp(-t * decay)
        v = math.sin(TWO_PI * freq * t) + 0.35 * math.sin(TWO_PI * freq * 2.0 * t) \
            + 0.12 * math.sin(TWO_PI * freq * 3.0 * t)
        return v * env
    return fn


def add_kick(buf, start_s, vol=1.0):
    def fn(t, dur):
        env = math.exp(-t * 20.0)
        # Pitch sweep 130 Hz -> 46 Hz.
        phase = TWO_PI * (46.0 * t + (130.0 - 46.0) * (1.0 - math.exp(-t * 26.0)) / 26.0)
        return math.sin(phase) * env
    buf.add_note(start_s, 0.32, fn, 0.95 * vol)
    # Click transient.
    buf.add_note(start_s, 0.012, lambda t, d: math.sin(TWO_PI * 1900.0 * t) * math.exp(-t * 240.0), 0.22 * vol)


def add_snare(buf, start_s, rng, vol=1.0):
    noise = [rng.uniform(-1.0, 1.0) for _ in range(int(buf.rate * 0.2))]

    def fn(t, dur):
        env = math.exp(-t * 22.0)
        idx = int(t * buf.rate)
        n = noise[idx % len(noise)]
        body = math.sin(TWO_PI * 185.0 * t) * math.exp(-t * 32.0) * 0.5
        return (n * 0.75 + body) * env
    buf.add_note(start_s, 0.22, fn, 0.42 * vol)


def add_hat(buf, start_s, rng, vol=1.0, open_hat=False):
    dur = 0.16 if open_hat else 0.055
    noise = [rng.uniform(-1.0, 1.0) for _ in range(int(buf.rate * 0.18))]
    decay = 22.0 if open_hat else 75.0

    def fn(t, d):
        idx = int(t * buf.rate)
        n = noise[idx % len(noise)]
        # Crude high-pass: alternate-sample difference.
        prev = noise[(idx + 1) % len(noise)]
        return (n - prev) * 0.7 * math.exp(-t * decay)
    buf.add_note(start_s, dur, fn, (0.22 if open_hat else 0.17) * vol)


def make_music_drive():
    """Upbeat 8-bar synthwave loop at 120 BPM (16 seconds)."""
    rate = MUSIC_RATE
    bpm = 120.0
    beat = 60.0 / bpm
    bars = 8
    buf = LoopBuffer(rate, bars * 4 * beat)
    rng = random.Random(4242)

    # Am | F | C | G | Am | F | C | G
    chords = [
        (57, [57, 60, 64]),  # Am
        (53, [53, 57, 60]),  # F
        (48, [48, 52, 55]),  # C
        (55, [55, 59, 62]),  # G
        (57, [57, 60, 64]),
        (53, [53, 57, 60]),
        (48, [48, 52, 55]),
        (55, [55, 59, 62]),
    ]
    for bar, (root, triad) in enumerate(chords):
        bar_start = bar * 4 * beat
        # Pad chord (sustained whole bar).
        pad_notes = [(hz(m + (12 if i == 0 else 0)), 0.30 if i else 0.42) for i, m in enumerate(triad)]
        buf.add_note(bar_start, 4 * beat, tone_pad(pad_notes, attack=0.25, release=0.45, dur=4 * beat), 0.34)
        # Bass: driving eighth notes with an octave pop on the last eighth.
        for e in range(8):
            note = root - 12 + (12 if e == 7 else 0)
            buf.add_note(bar_start + e * beat * 0.5, beat * 0.5, tone_bass(hz(note), decay=4.5), 0.52)
        # Arpeggio: 16th note plucks cycling up and down the chord tones.
        pattern = [0, 1, 2, 1, 0, 2, 1, 2, 0, 1, 2, 1, 2, 0, 1, 2]
        for s in range(16):
            degree = pattern[s]
            octave = 12 if (s % 8) >= 4 else 0
            note = triad[degree] + 12 + octave
            vol = 0.26 if s % 4 else 0.30
            buf.add_note(bar_start + s * beat * 0.25, beat * 0.25,
                         tone_square(hz(note), attack=0.003, decay=8.5, harmonics=4), vol)
        # Lead motif on the second half of every two bars.
        if bar in (3, 7):
            motif = [(0.0, 76), (0.5, 79), (0.75, 81), (1.5, 79), (2.0, 76), (2.5, 74), (3.0, 72)]
            for offset, midi in motif:
                buf.add_note(bar_start + offset * beat, beat * 0.7,
                             tone_saw(hz(midi + 12), attack=0.01, decay=3.2, harmonics=5, detune=0.003), 0.20)
        # Drums.
        for b in range(4):
            t = bar_start + b * beat
            if b in (0, 2):
                add_kick(buf, t, 1.0)
            if b == 2:
                add_kick(buf, t + beat * 0.5, 0.55)
            if b in (1, 3):
                add_snare(buf, t, rng, 1.0)
            add_hat(buf, t, rng, 1.0, open_hat=(b == 3))
            add_hat(buf, t + beat * 0.5, rng, 0.75)
            add_hat(buf, t + beat * 0.75, rng, 0.45)
    return normalize(buf.data, 0.82), rate


def make_music_menu():
    """Mellow 8-bar sunset loop at 96 BPM (20 seconds)."""
    rate = MUSIC_RATE
    bpm = 96.0
    beat = 60.0 / bpm
    bars = 8
    buf = LoopBuffer(rate, bars * 4 * beat)
    rng = random.Random(9696)

    # Cmaj7 | Am7 | Fmaj7 | G7 | Cmaj7 | Am7 | Fmaj7 | G7
    chords = [
        (48, [60, 64, 67, 71]),
        (45, [57, 60, 64, 67]),
        (41, [53, 57, 60, 64]),
        (43, [55, 59, 62, 65]),
        (48, [60, 64, 67, 71]),
        (45, [57, 60, 64, 67]),
        (41, [53, 57, 60, 64]),
        (43, [55, 59, 62, 65]),
    ]
    melody = [
        (0, 76, 1.5), (1.5, 79, 0.5), (2, 83, 1.0), (3, 81, 1.0),
        (4, 79, 1.5), (5.5, 76, 0.5), (6, 72, 1.0), (7, 74, 0.6), (7.5, 76, 0.5),
        (8, 77, 1.5), (9.5, 81, 0.5), (10, 84, 1.0), (11, 81, 1.0),
        (12, 79, 1.5), (13.5, 77, 0.5), (14, 74, 1.0), (15, 76, 1.0),
        (16, 79, 1.0), (17, 76, 0.5), (17.5, 79, 0.5), (18, 84, 1.5), (19.5, 83, 0.5),
        (20, 81, 1.0), (21, 79, 0.5), (21.5, 76, 0.5), (22, 72, 1.0), (23, 74, 1.0),
        (24, 77, 1.5), (25.5, 76, 0.5), (26, 72, 1.0), (27, 74, 1.0),
        (28, 71, 2.0), (30, 74, 1.0), (31, 79, 1.0),
    ]
    for bar, (root, chord) in enumerate(chords):
        bar_start = bar * 4 * beat
        pad = [(hz(m), 0.26) for m in chord]
        pad.append((hz(root + 12), 0.34))
        buf.add_note(bar_start, 4 * beat, tone_pad(pad, attack=0.45, release=0.8, dur=4 * beat), 0.30)
        # Gentle bass: root on beat 1 and 3, fifth on beat 4.
        buf.add_note(bar_start, beat * 1.6, tone_bass(hz(root), decay=2.2), 0.50)
        buf.add_note(bar_start + 2 * beat, beat * 1.4, tone_bass(hz(root), decay=2.4), 0.40)
        buf.add_note(bar_start + 3.5 * beat, beat * 0.5, tone_bass(hz(root + 7), decay=4.0), 0.28)
        # Soft percussion.
        for b in range(4):
            t = bar_start + b * beat
            add_kick(buf, t, 0.62 if b in (0, 2) else 0.36)
            add_hat(buf, t + beat * 0.5, rng, 0.45)
            if b in (1, 3):
                add_snare(buf, t, rng, 0.32)
    for offset, midi, dur in melody:
        buf.add_note(offset * beat, dur * beat,
                     tone_bell(hz(midi), attack=0.012, decay=2.6), 0.30)
        # Soft octave shimmer.
        buf.add_note(offset * beat, dur * beat,
                     tone_bell(hz(midi + 12), attack=0.02, decay=3.4), 0.09)
    return normalize(buf.data, 0.80), rate


# ----------------------------------------------------------------------
# Entry point
# ----------------------------------------------------------------------
def main() -> int:
    os.makedirs(OUT_DIR, exist_ok=True)

    effects = {
        "click.wav": make_click(),
        "chime.wav": make_chime(),
        "crash.wav": make_crash(),
        "engine_loop.wav": make_engine_loop(),
        "scrape_loop.wav": make_scrape_loop(),
    }
    for name, (samples, rate) in effects.items():
        path = os.path.join(OUT_DIR, name)
        write_wav(path, samples, rate)
        print(f"wrote {name}: {len(samples) / rate:.2f}s @ {rate} Hz")

    music = {
        "music_drive": make_music_drive(),
        "music_menu": make_music_menu(),
    }
    with tempfile.TemporaryDirectory() as tmp:
        for name, (samples, rate) in music.items():
            wav_path = os.path.join(tmp, name + ".wav")
            write_wav(wav_path, samples, rate)
            ogg_path = os.path.join(OUT_DIR, name + ".ogg")
            if encode_ogg(wav_path, ogg_path):
                print(f"wrote {name}.ogg: {len(samples) / rate:.2f}s @ {rate} Hz")
                fallback = os.path.join(OUT_DIR, name + ".wav")
                if os.path.exists(fallback):
                    os.remove(fallback)
            else:
                fallback = os.path.join(OUT_DIR, name + ".wav")
                shutil.copyfile(wav_path, fallback)
                print(f"wrote {name}.wav (fallback): {len(samples) / rate:.2f}s @ {rate} Hz")
    return 0


if __name__ == "__main__":
    sys.exit(main())
