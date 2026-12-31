# Arch

Fork enxuto, 100% offline e otimizado do RetroArch para **Android TV** (`armeabi-v7a`, também compatível com TVs ARM 64-bit).

- **Pacote:** `com.mazokazorb.arch`
- **Versão:** `1.0.0` (`versionCode 1`)
- **Idioma:** Português do Brasil (`pt-BR`)
- **Interface:** Ozone (tema padrão Cinza Escuro `gray_dark`), apenas ícones puros de navegação/UI

## Vídeo padrão

- **Escala inteira:** Ativada (`video_scale_integer = "true"`)
- **Eixo da escala inteira:** Y (`video_scale_integer_axis = "0"`)
- **Dimensionamento da escala inteira:** Inteligente / Smart (`video_scale_integer_scaling = "2"`)

## Atalhos padrão (Controle Bluetooth/USB)

- **Start + Select:** Abrir Menu Rápido
- **L2 (`104`):** Retroceder (Rewind compilado com `-DHAVE_REWIND`, ativado por padrão, buffer 20 MB, granularidade 2)
- **R2 (`105`):** Acelerar (Fast Forward segurando)
- **L3 (`106`):** Salvar estado (Save State)
- **R3 (`107`):** Carregar estado (Load State)

## Onde encontrar Retroceder no menu

**Configurações → Controle de quadros → Retroceder** (e também no **Menu Rápido** dentro de jogos suportados).

## Recursos principais

- **6 núcleos integrados (leves e offline):**
  - FBNeo (CPS-1 / CPS-2 / CPS-3 / Neo Geo) — Rewind/savestate `deterministic`
  - MAME 2003-Plus (Arcade) — savestate `basic` (varia por jogo; sem rewind garantido)
  - Snes9x 2005 Plus (SNES) — Rewind/savestate `deterministic`
  - gpSP (GBA) — Rewind/savestate `deterministic`
  - Gambatte (GB / GBC) — Rewind/savestate `deterministic`
  - FCEUmm (NES) — Rewind/savestate `deterministic`
- **16 arquivos de BIOS embutidos** em `assets/system/` (incluindo `neogeo.zip` com Uni-BIOS + 15 BIOS extras de arcade).
- **4 shaders CRT/leves** (`zfast-crt`, `crt-pi`, `scanline`, `sharp-bilinear-simple`).
- **220 perfis de controles Bluetooth e USB** em `assets/autoconfig/android/`.
- **Isolamento total de pastas:** `/storage/emulated/0/Arch/` (`roms`, `saves`, `states`, `screenshots`, `config`) e arquivo `arch.cfg`.
- **Remoção de módulos inúteis em TV:** sem permissões de internet, microfone, câmera ou localização; entradas de **Gravação**, **MIDI**, **Câmera** e **Localização** removidas dos menus e de Drivers.

## Estrutura deste repositório

- `arch_apk/`: projeto Android completo (Java, `AndroidManifest.xml`, `res/`, `assets/`, `jniLibs/`).
- `patches/arch_retroarch.patch`: diff exato aplicado ao código-fonte do RetroArch (`platform_unix.c`, `encoding_crc32.c`, `menu_displaylist.c`, `msg_hash.c`, `Android.mk` com `-DHAVE_REWIND`, `Application.mk`).
- `patches/modified_files/`: cópias dos arquivos C/Makefile modificados para referência rápida.

## Como compilar o APK

1. Configure o Android SDK (API 35) e JDK 17.
2. (Opcional, para recompilar `libretroarch-activity.so`) Aplique `patches/arch_retroarch.patch` em um clone do RetroArch, compile com NDK `26.3.11579264` em `pkg/android/phoenix-common/` e copie `libs/armeabi-v7a/libretroarch-activity.so` para `arch_apk/app/src/main/jniLibs/armeabi-v7a/`.
3. Dentro de `arch_apk/`, execute:
   ```bash
   gradle assembleRelease
   ```

## Licença

Baseado no [RetroArch](https://github.com/libretro/RetroArch) (GPL-3.0).
