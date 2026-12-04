# Roundaround's Sprint Indicator

<img src="https://img.shields.io/badge/Loader-Fabric-%23313e51?style=for-the-badge"/>
<img src="https://img.shields.io/badge/MC-1.20.2--1.20.4-%23313e51?style=for-the-badge"/>
<img src="https://img.shields.io/badge/Side-Client-%23313e51?style=for-the-badge"/>

Simple UI element showing whether you're currently sprinting - and whether you're crouching too. Sprinting uses the
built-in beacon speed-boost icon; crouching uses the built-in slowness icon.

If you play with the left-handed or hotbar attack indicator options, the mod adjusts the UI accordingly so that
everything fits together!

## Configuration

Open the settings from ModMenu (requires [Cloth Config](https://modrinth.com/mod/cloth-config)). The configuration file
is also directly editable from the `sprintindicator.toml` file in your config folder.

`sprintEnabled`: `true|false` - Whether to show an icon when sprinting.

`sprintShowWhenActive`: `true|false` - Whether to also show the sprint icon (dimmed) while the sprint key is held or
toggled on but you aren't sprinting.

`crouchEnabled`: `true|false` - Whether to show an icon when crouching.

`offset`: `[x, y]` - An x,y pixel offset for rendering the icons.

`adjustAttackIndicator`: `true|false` - Whether to shift the attack indicator to put the sprint/crouch icons closer to
the hotbar.

## Download

https://modrinth.com/mod/sprint-indicator

## License

This mod is available under the MIT license. Please see the LICENSE file for more info.
