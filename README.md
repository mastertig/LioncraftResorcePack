# LioncraftResorcePack

LionCraft's shared resource pack for Minecraft Java 26.3. Everyone can make models in Blockbench and submit them for review. Contributors create their own folder directly under `assets/`. That folder is their Minecraft namespace. Shared LionCraft models such as R8-K7 stay under `assets/tiger/`.

## 1. Set up your working copy

1. Fork [LioncraftResorcePack](https://github.com/mastertig/LioncraftResorcePack), then clone **your fork** with GitHub Desktop or Git.
2. Update your fork from LionCraft's `main` before starting a new model. Create a branch such as `alice/lantern`.
3. For your first model, open the cloned repo in File Explorer. Inside `assets/`, **copy the `temp` folder** and rename the copy to a unique lowercase name, such as your GitHub username. Alice ends up with `assets/alice/`. The original `assets/temp/` stays available for the next contributor.
4. Use that same folder for all later models. Save your editable Blockbench projects separately in `working/alice/`.

On Windows, Alice can do the one-time copy from PowerShell at the repo root. Choose a folder name that doesn't already exist.

```powershell
Copy-Item -LiteralPath .\assets\temp -Destination .\assets\alice -Recurse
```

The clone stays unpacked. Keep `pack.mcmeta` and `assets/` next to each other at the repository root.

## 2. Build and export a model

In Blockbench, start a **Java Block/Item** project. Build your model, paint it or import a PNG, and save the editable `.bbmodel` project in your working folder. Use **File → Export → Export Block/Item Model** for the Minecraft JSON. Export or save the PNG separately.

This example adds Alice's lantern as `alice:lantern`. Replace `alice` with your asset folder name and `lantern` with your model name. In your copy, rename `items/item_model_definition_example.json` to `items/lantern.json`, export your model as `models/item/lantern.json`, and save its texture as `textures/item/lantern.png`. Replace the template's `namespace:` references with your own namespace using the examples below. Remove unused example files from **your copy** before committing.

| File | Where it goes |
| --- | --- |
| Editable Blockbench project | `working/alice/lantern.bbmodel` |
| Item definition you create | `assets/alice/items/lantern.json` |
| Model JSON exported from Blockbench | `assets/alice/models/item/lantern.json` |
| PNG texture | `assets/alice/textures/item/lantern.png` |
| Animation timing, only for animated textures | `assets/alice/textures/item/lantern.png.mcmeta` |

Use lowercase names and underscores, such as `workshop_lantern`. Keep your new models in your own asset folder so `alice:lantern` and `bob:lantern` can coexist. Keep existing IDs such as `tiger:r8_k7` when updating shared items.

### Link the item to your model and texture

Save the following as `assets/alice/items/lantern.json`.

```json
{
  "model": {
    "type": "minecraft:model",
    "model": "alice:item/lantern"
  }
}
```

In the **exported model** at `assets/alice/models/item/lantern.json`, set the matching texture entry to `alice:item/lantern`. For example, if Blockbench exported faces that use `"#0"`, use this texture map inside that model.

```json
{
  "textures": {
    "0": "alice:item/lantern",
    "particle": "#0"
  }
}
```

Keep the rest of the exported model, including its geometry. Match the texture key your faces already reference. If a face uses `"#body"`, use `"body"` instead of `"0"`. Resource IDs leave out `assets/`, `textures/`, and file extensions.

For a shelf decoration, use the model's `display.on_shelf` settings. [R8-K7's model](assets/tiger/models/item/r8_k7.json) has a front-facing example. For blinking lights, use a PNG of stacked frames and a matching `.png.mcmeta` file beside it.

## 3. Test the working folder

1. On Windows, you can clone the repo under `%APPDATA%\.minecraft\resourcepacks` so Minecraft can load that same folder. Otherwise, copy the folder there. Check that `pack.mcmeta` is at the top level of the pack folder.
2. Enable the working pack in **Options → Resource Packs**. Use a local Creative world with cheats enabled to try your model. Press **F3 + T** after saving a texture or JSON change.
3. Test with the item ID from your own folder. Alice can use this command.

   ```mcfunction
   /give @s minecraft:stick[minecraft:item_model="alice:lantern",minecraft:custom_name="Workshop Lantern"]
   ```

Check the item in your inventory and in your hand. If it is a shelf decoration, test it on a shelf too. A model assigned to a stick still behaves like a stick.

## 4. Submit it to LionCraft

1. Commit your `.bbmodel`, item definition, exported model, PNG, and any animation timing file to your branch.
2. Push to your fork and open a pull request to [mastertig/LioncraftResorcePack](https://github.com/mastertig/LioncraftResorcePack) on `main`.
3. In the pull request, include the item ID, your test command, a screenshot, and credit for any assets you reused. A maintainer will review it before merging.

Commit the editable files and game assets as normal files. Once LionCraft's publishing workflow and server updater are active on this repo, merged changes are built into the server ZIP and applied automatically.

## If something looks wrong

| What you see | What to check |
| --- | --- |
| The item still looks like a stick | Make sure the pack is enabled and the give command matches the file under your namespace, such as `assets/alice/items/`. |
| Purple and black texture | Check the model ID and its texture IDs, the PNG path, and spelling. |
| The animated texture shows both frames at once | Check that the animation file is named `lantern.png.mcmeta` and sits next to `lantern.png`. |
| The shelf shows the back of the model | Adjust `display.on_shelf.rotation` and reload the pack. |
