# VexomExtras

Two VexomSMP features in one jar:

- **NoElytraZone** - disables elytra gliding inside a WorldGuard region (default `spawn`).
- **MediaKitKey** - a right-click "Media Kit Key" item with a cooldown (default 1 hour).

## Requirements
- Paper/Spigot 1.20+, Java 17+
- WorldGuard + WorldEdit (optional - only needed for NoElytraZone; without it that module is skipped)

## Build
```bash
mvn clean package
```
Jar: `target/vexomextras.jar` -> drop in `plugins/` and restart.
GitHub Actions builds it on every push to `main` (Actions tab -> run -> Artifacts).

## Commands
| Command | Permission | Does |
|---|---|---|
| `/vexomextras reload` (`/vextras`) | `vexomextras.admin` | Reload config |
| `/noelytrazone reload` | `noelytrazone.admin` | Reload config |
| `/mediakitkey give <player> [amount]` (`/mkk`) | `mediakitkey.admin` | Give key item(s) |
| `/mediakitkey setcontents` | `mediakitkey.admin` | Save your inventory as the kit contents |
| `/mediakitkey reload` | `mediakitkey.admin` | Reload config |

Other permissions: `noelytrazone.bypass` (glide anywhere), `mediakitkey.bypasscooldown` (op by default).

## Config
Settings live under `no-elytra-zone:` and `media-kit-key:` in `config.yml`.
