&lt;div align=&quot;center&quot;&gt;

# Arch

**Emulação retrô leve, limpa e 100% offline para Android TV.**

Um fork enxuto do [RetroArch](https://www.google.com/search?q=https%3A%2F%2Fgithub.com%2Flibretro%2FRetroArch) pensado para rodar liso até em Smart TVs e TV Boxes de entrada com **1 GB de RAM** — sem internet, sem bloat e pronto para jogar assim que abre.








&lt;/div&gt;

---

## Por que o Arch existe?

O RetroArch oficial é incrível, mas vem carregado com dezenas de drivers, menus, idiomas e módulos que não fazem sentido em uma TV simples. O **Arch** corta o excesso, empacota só os núcleos leves que realmente importam e já sai configurado para controle e tela grande:

- **Zero bloat:** sem permissões de internet, microfone, câmera ou localização. Entradas mortas como **Gravação**, **MIDI**, **Câmera** e **Localização** foram removidas do código dos menus e da tela de Drivers.
- **Pronto de fábrica:** idioma **pt-BR**, interface **Ozone** no tema **Cinza Escuro** (`gray_dark`), apenas ícones limpos de UI (sem peso extra de packs de consoles).
- **Direto na memória:** **~39 MB** de APK já com núcleos, BIOS, shaders leves e **220 perfis** de controles Bluetooth e USB embutidos.
- **Pastas isoladas:** cria e usa exclusivamente `/storage/emulated/0/Arch/` e `arch.cfg`, sem misturar arquivos com uma instalação comum do RetroArch.

---

## O que vem incluído

### 6 núcleos leves embutidos

| Sistema | Núcleo | Save State | Retroceder (Rewind) |
| :--- | :--- | :---: | :---: |
| Arcade (CPS-1 / CPS-2 / CPS-3 / Neo Geo) | **FBNeo** | Sim (`deterministic`) | Sim |
| Arcade (MAME) | **MAME 2003-Plus** | Básico (`basic`)* | Depende do jogo* |
| Super Nintendo | **Snes9x 2005 Plus** | Sim (`deterministic`) | Sim |
| Game Boy Advance | **gpSP** | Sim (`deterministic`) | Sim |
| Game Boy / Game Boy Color | **Gambatte** | Sim (`deterministic`) | Sim |
| Nintendo (NES) | **FCEUmm** | Sim (`deterministic`) | Sim |

&lt;sub&gt;\* No MAME 2003-Plus, o suporte a save state varia conforme o driver de cada ROM. Quando o jogo rodar nos dois, prefira o **FBNeo** para ter save state e rewind confiáveis.&lt;/sub&gt;

### Extras integrados

- **16 BIOS de arcade** em `assets/system/` (incluindo `neogeo.zip` com Uni-BIOS + 15 BIOS extras).
- **4 shaders leves de passada única** (desligados por padrão para máximo desempenho): `zfast-crt`, `crt-pi`, `scanline` e `sharp-bilinear-simple`.
- **220 perfis de controles Bluetooth e USB** em `assets/autoconfig/android/`.
- **Rewind compilado no binário** (`-DHAVE_REWIND`), ativo por padrão com buffer de **20 MB** e granularidade `2` para poupar RAM e CPU.

---

## Atalhos padrão no controle

Os atalhos funcionam **diretamente** (sem precisar segurar tecla modificadora):

| Botão | Ação |
| :---: | :--- |
| **Start + Select** | Abrir Menu Rápido |
| **L2** | Retroceder (*Rewind*) |
| **R2** *(segurar)* | Acelerar (*Fast Forward*) |
| **L3** | Salvar estado (*Save State*) |
| **R3** | Carregar estado (*Load State*) |

> **Dica:** alguns controles Bluetooth/USB enviam L2/R2 como eixo analógico em vez de botão digital (`104`/`105`). Se algum gatilho não responder, basta remapeá-lo uma vez nas configurações de Entrada.

---

## Configuração padrão de vídeo e áudio

- **Vídeo:** driver `gl` em thread, VSync ligado, **Escala inteira** ativada no **Eixo Y** com dimensionamento **Inteligente (Smart)**.
- **Áudio:** driver `opensl`, latência de `64 ms`, reamostrador `nearest`.
- **Onde encontrar o Rewind no menu:** `Configurações → Controle de quadros → Retroceder` (e também no Menu Rápido dentro de jogos compatíveis).

---

## Estrutura de pastas na TV

Ao conceder permissão de armazenamento, o Arch cria automaticamente:

```text
/storage/emulated/0/Arch/
├── roms/          # Coloque seus jogos aqui (ZIP, 7Z e extensões nativas)
├── saves/         # Saves internos dos jogos (.srm)
├── states/        # Save states
├── screenshots/   # Capturas de tela
└── config/        # Overrides e configurações personalizadas
```

O arquivo principal de configuração fica isolado como `arch.cfg`.

---

## Requisitos de hardware

- **Testado e rodando liso:** Android TV de entrada com **1 GB de RAM**, CPU `armeabi-v7a` e Android 5.0+ (também compatível com TVs ARM 64-bit).
- **Para consoles clássicos (NES, GB/GBC, SNES, GBA):** aparelhos ainda mais modestos dão conta com folga — desligue o *Rewind* se a TV tiver pouca memória livre.

---

## Estrutura deste repositório

```text
.
├── arch_apk/                 # Projeto Android completo (Java, Manifest, res, assets, jniLibs)
├── patches/
│   ├── arch_retroarch.patch  # Diff exato aplicado ao código-fonte do RetroArch
│   └── modified_files/       # Cópias dos arquivos C/Makefile modificados para referência
├── .gitignore
└── README.md
```

### Principais patches aplicados ao RetroArch

- `frontend/drivers/platform_unix.c`: isolamento de pastas (`Arch`, `arch-tmp`, `arch.cfg`).
- `menu/menu_displaylist.c`: remoção de **Gravação**, **MIDI**, **Câmera** e **Localização** dos menus, Privacidade e Drivers.
- `pkg/android/phoenix-common/jni/Android.mk`: habilitação de `-DHAVE_REWIND` no build Android.
- `msg_hash.c`: compilação enxuta mantendo apenas o idioma `pt-BR`.
- `libretro-common/encodings/encoding_crc32.c`: ajuste de compilação para Clang/NDK 26 em ARMv7.

---

## Como compilar

### Pré-requisitos

- **JDK 17**
- **Android SDK** (API 35 / `build-tools 35.0.0`)
- **Gradle 8.9**
- *(Opcional)* **Android NDK `26.3.11579264`** caso queira recompilar `libretroarch-activity.so`

### Build do APK

```bash
cd arch_apk
gradle assembleRelease
```

### Recompilar a biblioteca nativa (opcional)

1. Clone o repositório oficial do RetroArch e aplique `patches/arch_retroarch.patch`.
2. Dentro de `pkg/android/phoenix-common/`, compile com o NDK `26.3.11579264`:
   ```bash
   ndk-build -B -j$(nproc) \
     NDK_PROJECT_PATH="$(pwd)" \
     APP_BUILD_SCRIPT="$(pwd)/jni/Android.mk" \
     NDK_APPLICATION_MK="$(pwd)/jni/Application.mk"
   ```
3. Copie `libs/armeabi-v7a/libretroarch-activity.so` para `arch_apk/app/src/main/jniLibs/armeabi-v7a/`.

---

## Créditos e licença

O **Arch** é um projeto comunitário baseado no [RetroArch](https://www.google.com/search?q=https%3A%2F%2Fgithub.com%2Flibretro%2FRetroArch) e nos núcleos da comunidade **libretro**.

Distribuído sob a licença **GPL-3.0**. Nenhum jogo (ROM) acompanha este repositório.
