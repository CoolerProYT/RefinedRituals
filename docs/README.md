# Refined Rituals wiki

The wiki is made with VitePress. To run it on your computer:

```bash
cd docs
npm install
npm run dev
```

`npm run build` makes the final site in `.vitepress/dist`.

Both commands first run `npm run sync`. It copies the recipes, config options, wait times and textures from the mod, and draws `public/logo.svg` from the Ritual Assembler texture. Git ignores those files, so don't edit them by hand.

The 3D block on the home page is `.vitepress/theme/components/BlockModel.vue`. Vanilla item icons come from `https://storage.googleapis.com/coolerpromc/textures/minecraft/`. The Refined Storage textures are in `public/refinedstorage`. They are from [Refined Storage](https://github.com/refinedmods/refinedstorage2) by Refined Mods, under the MIT license.

If a recipe uses an item without a texture, `npm run sync` stops and tells you which one.

The site is built for `/RefinedRituals/`. For a custom domain, set `DOCS_BASE=/` first.
