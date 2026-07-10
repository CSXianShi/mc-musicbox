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

## Songs in v1.0.4

1. `supernatural` - supernatural / Ariana Grande
2. `yes_and` - yes, and? / Ariana Grande
3. `maggots_for_brains` - maggots for brains / Olivia Rodrigo
4. `ss26` - SS26 / Charli xcx
5. `everything_romantic_caroline` - Everything is romantic featuring caroline polachek / Charli xcx & Caroline Polachek
6. `past_life` - past life / Ariana Grande
7. `hate_that_i_made_you_love_me` - hate that i made you love me / Ariana Grande
8. `the_cure` - the cure / Olivia Rodrigo
9. `wink_wink` - Wink Wink / Charli xcx
10. `lose_my_mind` - Lose My Mind (feat. Doja Cat) / Don Toliver
11. `drive` - Drive / Ed Sheeran
12. `just_keep_watching` - Just Keep Watching / Tate McRae
13. `messy` - Messy / ROSE
14. `main_theme_eu4` - Main Theme (From the Europa Universalis IV Soundtrack) / Andreas Waldetoft
15. `deep_space_travels` - Deep Space Travels / Andreas Waldetoft
16. `main_theme_allies` - Main Theme: Allies / Andreas Waldetoft
17. `operation_barbarossa` - Operation Barbarossa / Andreas Waldetoft

## Resource pack

The server must provide a resource pack containing sound events under the `music` namespace.

Current pack URL used by the server:

```text
https://gh-proxy.com/https://raw.githubusercontent.com/CSXianShi/mc-music/77bcfd0058e8e54ae53dcbf0d8356378a9998b4c/musicpack.zip
```

SHA1:

```text
6042f6113c742470ba6855b4a77ba2c0d790a66e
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

### v1.0.4

- Expanded the playlist to 17 songs with Andreas Waldetoft's four current top tracks on Deezer.

### v1.0.3

- Expanded the playlist to 13 songs, adding Wink Wink and four tracks from F1 The Album.

### v1.0.2

- Changed playback command volume/range from `1` to `100000` so long music remains audible when players move away from the original play position.
