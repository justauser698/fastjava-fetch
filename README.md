# fastjava-fetch

<p align="center">
  <strong>A fast, cross-platform terminal system information viewer written in Java with Maven — inspired by <a href="https://github.com/fastfetch-cli/fastfetch">fastfetch</a>.</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-27-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 27" />
  <img src="https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white" alt="Maven" />
  <img src="https://img.shields.io/badge/Platform-Windows%20%7C%20Linux-0078D4?style=flat-square" alt="Windows and Linux" />
  <img src="https://img.shields.io/badge/Powered%20by-OSHI-2EA043?style=flat-square" alt="OSHI" />
</p>

---

## Features

- **OS & Distro ASCII Logos** — Auto-detects Windows and popular Linux distributions (`arch`, `ubuntu`, `debian`, `fedora`, generic `linux`) with brand ANSI colors.
- **Two Output Styles**
  - `classic` *(default)* — `user@host`, dashed underline, bold colored keys, color-coded percentages, and the 16-color terminal palette blocks.
  - `boxed` — Grouped box-drawing sections (`┌─`, `├─`, `└─`) with mini usage bars (`■`/`·`).
- **Rich Cross-Platform Specs** — OS, Host model, Kernel, Uptime, Packages (`choco`/`scoop` on Windows; `pacman`/`dpkg`/`flatpak`/`snap` on Linux), Shell, Displays, DE/WM, Terminal, CPU, GPU, Memory, Swap, Processes, Disks, Battery, Local IPs, and Locale.
- **Windows VT100 & UTF-8 Ready** — Automatically enables ANSI Virtual Terminal processing and UTF-8 output on Windows consoles.
- **Single Executable JAR** — Packaged with `maven-shade-plugin` and `Enable-Native-Access: ALL-UNNAMED` for clean, zero-warning execution on modern JDKs.

---

## Preview

### Classic style (Windows)

```text
/////////////////  /////////////////    user@DESKTOP-3UFRN9Q
/////////////////  /////////////////    --------------------
/////////////////  /////////////////    OS: Windows 11 x86_64
/////////////////  /////////////////    Kernel: 10.0.26300
/////////////////  /////////////////    Uptime: 41 mins
/////////////////  /////////////////    Shell: Windows PowerShell
/////////////////  /////////////////    Display 1: 1920x1080
                                        Display 2: 1920x1080
/////////////////  /////////////////    DE: Fluent
/////////////////  /////////////////    WM: Desktop Window Manager
/////////////////  /////////////////    CPU: AMD Ryzen 5 7600X 6-Core Processor (6C/12T) @ 4.70 GHz
/////////////////  /////////////////    GPU: AMD Radeon RX 7600 XT (15.98 GiB)
/////////////////  /////////////////    Memory: 16.43 GiB / 31.16 GiB (53%)
/////////////////  /////////////////    Swap: 230.01 MiB / 5.00 GiB (4%)
/////////////////  /////////////////    Processes: 261
                                        Disk (C:\): 206.77 GiB / 930.43 GiB (22%) - NTFS
                                        Disk (D:\): 1.47 TiB / 1.86 TiB (79%) - NTFS
                                        Local IP (wireless_32768): 192.168.178.23/24
                                        Locale: en-US
```

### Boxed style (Arch logo)

```text
                  -`                      user@DESKTOP-3UFRN9Q
                 .o+`                     ┌─────────────────────────────────────────────────────────────────────────────────────┐
                `ooo/                     │ OS                         Windows 11 x86_64                                        │
               `+oooo:                    │ Kernel                     10.0.26300                                               │
              `+oooooo:                   │ Uptime                     41 mins                                                  │
              -+oooooo+:                  │ Shell                      Windows PowerShell                                       │
            `/:-:++oooo+:                 │ Display 1                  1920x1080                                                │
           `/++++/+++++++:                ├─────────────────────────────────────────────────────────────────────────────────────┤
          `/++++++++++++++:               │ CPU                        AMD Ryzen 5 7600X 6-Core Processor (6C/12T) @ 4.70 GHz   │
         `/+++ooooooooooooo/`             │ GPU                        AMD Radeon RX 7600 XT (15.98 GiB)                        │
        ./ooosssso++osssssso+`            │ Memory                     ■■■■■·····  16.43 GiB / 31.16 GiB (53%)                  │
       .oossssso-````/ossssss+`           │ Swap                       ··········  230.01 MiB / 5.00 GiB (4%)                   │
      -osssssso.      :ssssssso.          ├─────────────────────────────────────────────────────────────────────────────────────┤
     :osssssss/        osssso+++.         │ Disk (C:\)                 ■■········  206.77 GiB / 930.43 GiB (22%) - NTFS         │
    /ossssssss/        +ssssooo/-         │ Disk (D:\)                 ■■■■■■■■··  1.47 TiB / 1.86 TiB (79%) - NTFS             │
  `/ossssso+/:-        -:/+osssso+-       └─────────────────────────────────────────────────────────────────────────────────────┘
 `+sso+:-`                 `.-/+oso:
`++:.                           `-/+/
.`                                 `/
```

---

## Prerequisites

- **Java 27** (or adjust `<maven.compiler.source>` / `<maven.compiler.target>` in `pom.xml` if building on an older JDK)
- **Apache Maven 3.9+**

---

## Build

Clone the repository and package the shaded JAR:

```bash
git clone https://github.com/<your-username>/fastjava-fetch.git
cd fastjava-fetch
mvn package
```

The executable JAR is generated at:

```text
target/fastjava-fetch.jar
```

Run tests only:

```bash
mvn test
```

---

## Usage

```bash
# Default (auto-detected OS/distro logo, classic style with ANSI colors)
java -jar target/fastjava-fetch.jar

# Boxed layout with grouped sections and mini usage bars
java -jar target/fastjava-fetch.jar --boxed

# Classic layout with mini usage bars
java -jar target/fastjava-fetch.jar --bars

# Choose a specific logo
java -jar target/fastjava-fetch.jar --logo ubuntu
java -jar target/fastjava-fetch.jar --logo arch --boxed

# Hide logo or palette
java -jar target/fastjava-fetch.jar --logo none --no-palette
```

### CLI Options

| Flag | Description |
| :--- | :--- |
| `-l, --logo <name>` | Select logo: `auto`, `windows`, `arch`, `ubuntu`, `debian`, `fedora`, `linux`, `none` |
| `-s, --style <style>` | Output style: `classic` *(default)* or `boxed` |
| `--boxed` | Shortcut for `--style boxed` |
| `--classic` | Shortcut for `--style classic` |
| `--bars` | Show mini usage bars for memory, swap, and disks |
| `--no-color` | Disable ANSI colors *(also respects the `NO_COLOR` env var)* |
| `--no-palette` | Hide the 16-color palette blocks at the bottom |
| `--list-logos` | List all built-in ASCII logos |
| `-h, --help` | Show help message |

---

## Supported Logos

| ID | OS / Distribution | Accent Color |
| :--- | :--- | :--- |
| `windows` | Windows 11 / 10 | Blue |
| `arch` | Arch Linux *(also Manjaro, EndeavourOS)* | Cyan |
| `ubuntu` | Ubuntu *(also Linux Mint, Pop!_OS)* | Orange |
| `debian` | Debian | Red |
| `fedora` | Fedora *(also RHEL, CentOS)* | Blue |
| `linux` | Generic Linux fallback | Yellow |
| `none` | No logo | — |

---

## Optional: Run as a Short Command

### Linux (`~/.bashrc` or `~/.zshrc`)

```bash
alias fastjava='java -jar /path/to/fastjava-fetch/target/fastjava-fetch.jar'
```

### Windows (PowerShell `$PROFILE`)

```powershell
function fastjava { java -jar "C:\path\to\fastjava-fetch\target\fastjava-fetch.jar" @args }
```

---

## Project Structure

```text
src/
├── main/java/org/example/fastfetch/
│   ├── Main.java                       # CLI parser and entry point
│   ├── collector/
│   │   └── SystemCollector.java        # Cross-platform spec collection via OSHI + OS probes
│   ├── logo/
│   │   └── LogoRegistry.java           # Built-in ASCII logos and /etc/os-release detection
│   ├── model/
│   │   ├── InfoLine.java               # Key/value/group/meter record
│   │   └── Logo.java                   # Logo definition record
│   ├── render/
│   │   ├── Ansi.java                   # ANSI helpers and visible-width calculation
│   │   └── FastFetchRenderer.java      # Classic and boxed side-by-side renderer
│   └── util/
│       ├── FormatUtil.java             # Bytes, uptime, frequency, and command helpers
│       └── WindowsConsole.java         # Windows VT100/UTF-8 console setup via JNA
└── test/java/org/example/fastfetch/
    └── FastFetchTest.java              # Unit tests for formatting, ANSI, logos, and renderer
```

---

## Dependencies

- [oshi-core](https://github.com/oshi/oshi) — Cross-platform OS and hardware information library
- [slf4j-nop](https://www.slf4j.org/) — Keeps terminal output clean of logger warnings
- [JUnit 5](https://junit.org/junit5/) — Unit testing

## This was made by ai
The readme the code etc
