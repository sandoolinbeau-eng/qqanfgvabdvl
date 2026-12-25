# Foundation + Kuro base-finding port (private)

Portable Fabric client mod jar for Minecraft **1.21.11**, Java **21**, Fabric Loader **0.18.4+**, Fabric API **0.141.1+**.

## Contents
- `foundation-game-0.19.0-kuro-base.jar` — modified Foundation mod jar
- `KURO_BASE_PORT_NOTES.md` — implementation and build notes
- `src/` — modified/new Java sources

## Portability audit
- Pure Java/Fabric mod; no external injectors, no JS, no DLL/EXE/SO/dylib natives bundled.
- No OS-specific paths, Android/device-specific APIs, or runtime external scripts.
- Standard config directory from Fabric Loader only.
- Works on any Minecraft Java Edition device/launcher that can run Fabric 1.21.11 with Java 21 (Windows, Linux, macOS, Android launchers such as Pojav/Zalith, etc.).
- Requires the standard Fabric API and Fabric Loader already used by the original Foundation mod.

Use only where you have permission.
