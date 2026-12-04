![Sprint Indicator](https://imgur.com/11VunzQ.png)

Simple UI element showing whether you're currently sprinting - and now whether you're crouching too. Sprinting uses the
built-in beacon speed-boost icon; crouching uses the built-in slowness icon.

If you play with the left-handed or hotbar attack indicator options, the mod adjusts the UI accordingly so that
everything fits together!

![](https://i.imgur.com/cgZvOzq.png)

<details>
<summary><b>Configuration — <code>sprintindicator.toml</code></b></summary>

Open the settings from ModMenu (Fabric) or the **Config** button on the mods list (NeoForge / Forge). The configuration
file is also directly editable from the `sprintindicator.toml` file in your config folder. Versions prior to Minecraft
1.20.5 require Cloth Config for the in-game config editor.

`sprintEnabled`: `true|false` - Whether to show an icon when sprinting.

`sprintShowWhenActive`: `true|false` - Whether to also show the sprint icon (dimmed) while the sprint key is held or
toggled on but you aren't sprinting.

`crouchEnabled`: `true|false` - Whether to show an icon when crouching.

`offset`: `[x, y]` - An x,y pixel offset for rendering the icons.

`adjustAttackIndicator`: `true|false` - Whether to shift the attack indicator to put the sprint/crouch icons closer to
the hotbar.

</details>

Made for the Minecraft streamer [Linkzzey](https://twitch.tv/linkzzey) over on Twitch!

## Links

<!-- modrinth:only -->
Also on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/sprint-indicator) · [Source on GitHub](https://github.com/Roundaround/mc-sprint-indicator) · [Report an issue](https://github.com/Roundaround/mc-sprint-indicator/issues)
<!-- /modrinth:only -->
<!-- curseforge:only -->
Also on [Modrinth](https://modrinth.com/mod/sprint-indicator) · [Source on GitHub](https://github.com/Roundaround/mc-sprint-indicator) · [Report an issue](https://github.com/Roundaround/mc-sprint-indicator/issues)
<!-- /curseforge:only -->

[![Support me on Ko-fi](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/donate/kofi-singular-alt_vector.svg)](https://ko-fi.com/roundaround)
