# MusicBox

A lightweight Bukkit/Purpur music queue plugin for Minecraft servers using a server resource pack.

## Commands

Players:

```mcfunction
/music list
/music play <number|id>
/music queue
/music now
```

OP/admin:

```mcfunction
/music skip
/music stop
```

Only `/music` is registered for normal use. Bukkit may still expose the namespaced fallback `/musicbox:music`.

## Songs in v1.0.1

1. `supernatural` - supernatural / Ariana Grande
2. `yes_and` - yes, and? / Ariana Grande
3. `maggots_for_brains` - maggots for brains / Olivia Rodrigo
4. `ss26` - SS26 / Charli xcx
5. `everything_romantic_caroline` - Everything is romantic featuring caroline polachek / Charli xcx & Caroline Polachek
6. `past_life` - past life / Ariana Grande
7. `hate_that_i_made_you_love_me` - hate that i made you love me / Ariana Grande
8. `the_cure` - the cure / Olivia Rodrigo

## Resource pack

The server must provide a resource pack containing sound events under the `music` namespace.

Current pack URL used by the server:

```text
https://cdn.jsdelivr.net/gh/CSXianShi/mc-music@74f55e03316d862a76b4b8aa00b71b1214d57028/musicpack.zip
```

SHA1:

```text
7162eedc95fb80bc01dbd30a6d0cb107809eaf7f
```

## Build

Compile against Purpur/Paper/Bukkit API for Minecraft 1.21.x:

```powershell
javac --release 21 -encoding UTF-8 -cp "<purpur-api-and-libraries>" -d build/classes src/com/xianshi/musicbox/MusicBoxPlugin.java
Copy-Item plugin.yml build/classes/plugin.yml
jar cMf MusicBox.jar -C build/classes .
```

## Install

Copy `MusicBox.jar` into the server `plugins/` directory and restart the server.

## Changelog

### v1.0.2

- Changed playback command volume/range from `1` to `100000` so long music remains audible when players move away from the original play position.
