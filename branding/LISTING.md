# Thorough Ender Storage listing kit: CurseForge

Everything you need to fill in the CurseForge project form. Files are in `branding/icon/` and `branding/banners/`.

## Project fields

| Field | CurseForge |
|---|---|
| Project ID | TBD (set `CURSEFORGE_PROJECT` in `.github/workflows/release.yml` once created) |
| Name | Thorough Ender Storage |
| Slug / URL | `thoroughenderstorage` |
| Icon / logo | `icon/icon_512.png` (square, 512x512) |
| Class | Mods |
| Main category | Storage |
| More categories | Utility & QoL, Magic |
| Loaders | Fabric, Forge, NeoForge (one universal JAR per loader covering `1.21.1`–`26.3`) |
| Game versions | 1.21.1, 26.1.2, 26.2, 26.3 |
| Environment | Client and server |
| License | MIT |
| Source | https://github.com/ItMeCasey/ThoroughEnderStorage |
| Issues | https://github.com/ItMeCasey/ThoroughEnderStorage/issues |
| Wiki | https://itmecasey.com/wiki/thoroughenderstorage/ |

### One-line description

> Tiered Ender Chests, any-fluid Ender Tanks, and synced Auto-Pickup Ender Bags with 3-color frequency codes and Public, Personal, and Team scopes.

Use it for the CurseForge summary, social posts, and the top of the description.

### Gallery

| File | Use |
|---|---|
| `banners/features.png` (1920x1080) | First gallery image (4-panel in-game showcase) |
| `banners/social.png` (1280x640) | GitHub social preview (Settings > Social preview) & second gallery image |
| `banners/banner.png` (800x150, saved at 2x) | Top of CurseForge & README description |
| `banners/h_*.png` (800x46, saved at 2x) | Section headers inside CurseForge & README |

### Description

The CurseForge description is in [`curseforge/DESCRIPTION.md`](../curseforge/DESCRIPTION.md). Paste it with the description type set to **Markdown**. Its images load from GitHub, so push `branding/` first.

## Checklist

1. Push `branding/` to GitHub (`ItMeCasey/ThoroughEnderStorage`) so the description images load.
2. Create the CurseForge project with `icon/icon_512.png` as the logo and record the Project ID above.
3. Set `banners/social.png` as the GitHub repository social preview.
4. Set `CURSEFORGE_TOKEN` in GitHub repo secrets before tagging a release.
