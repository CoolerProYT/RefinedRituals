# Refined Rituals wiki

The wiki is made with VitePress. To run it on your computer:

```bash
cd docs
npm install
npm run dev
```

`npm run build` makes the final site in `.vitepress/dist`.

Both commands first run `npm run sync`. It copies the recipes, config options, wait times and textures from the mod, and draws `public/logo.svg` from the Ritual Assembler texture. Git ignores those files, so don't edit them by hand.

## Minecraft versions

This wiki is for all Minecraft versions of the mod. It is only published from the default branch.

The version, mods, wait times and config options of this branch are read from the mod itself. The other versions are saved in `versions.json`, so update that file when you change them in another branch. If this branch moves to a new Minecraft version, add the old one there first.

`<Versions mod="powah" />` shows the versions that support a mod, and `<Versions only="1.21.1" />` shows the ones you write down.

## Good to know

The 3D block on the home page is `.vitepress/theme/components/BlockModel.vue`. Vanilla item icons come from `https://storage.googleapis.com/coolerpromc/textures/minecraft/`. The Refined Storage textures are in `public/refinedstorage`. They are from [Refined Storage](https://github.com/refinedmods/refinedstorage2) by Refined Mods, under the MIT license.

If a recipe uses an item without a texture, `npm run sync` stops and tells you which one.

The site is built for `/RefinedRituals/`. For a custom domain, set `DOCS_BASE=/` first.
