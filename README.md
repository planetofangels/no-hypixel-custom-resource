# i wont update this, there are alternatives
tho you could still use this for other stuff
this does the same thing, just without having to set every texture manually
https://github.com/skies-starred/Detexturify

# hypixel no resources

client side fabric mod for 26.2. stops servers from forcing their resource pack on you and lets you swap item textures yourself.

i made it for hypixel skyblock since the server wants to force it, tho it works everywhere.

note that this may not be allowed tho this does fake a loading and accept which the server sees so it is basically invisible.


## what it does

- server tries to push a pack -> the mod fakes accepting + loading it so it never downloads and required packs cant kick you
- items the server reskins drop back to their normal vanilla model instead of showing missing texture
- note that this does not fall back EVERYTHING to vanilla, it was made for skyblock in general so it only gets the vanilla items and tooltips

## showcase
<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/5fa9c7f5-64f0-498d-b6f7-f19ae4a43000" />


## clickgui

press `0` ingame to open it.

type part of an items name in "item name contains", pick whatever you want from the item grid, hit add rule. now anything with that name shows up as the item you picked. example: "spirit sceptre" -> allium makes every spirit sceptre look like a allium. (like on the old skyblock on vanilla)

your rules are in the list on the left, click one to delete it. all of this is client side, nothing gets sent to the server. saved to `config/hypixel-no-resources.json`.

## requirements

- minecraft 26.2
- fabric loader 0.19.3+
- fabric api
- java 25

## build:

```
export JAVA_HOME=/path/to/jdk25
./gradlew build
```

jar shows up in `build/libs/`.

~~## License~~
~~Licensed under CC BY-NC 4.0. You may use, modify, and share it for non-commercial purposes, provided you give appropriate credit. See LICENSE for details.~~
