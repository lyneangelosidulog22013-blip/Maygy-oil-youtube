# Margy Oil YouTube Patches (Morphe 2.9.2 Ready)

Full Morphe patch repository pre-wired on top of the official **`MorpheApp/morphe-patches-template`** (`software.morphe.patches:2.3.1` / `morphe-patcher:2.9.2`) targeting **YouTube `21.35.448`**.

## What Happens When You Build It
1. **Build locally:**
   ```bash
   ./gradlew buildAndroid
   ```
   Output `.mpp` appears in `patches/build/libs/patches-*.mpp`.
2. **Or push to GitHub:**
   Create a repo from GitHub, push this folder to the `dev` branch with `feat: add Margy Oil UI patch`, and the included GitHub Actions workflow builds and releases the `.mpp` for you automatically.
3. **Load in Morphe Manager:**
   - Local: **Sources → Local patch bundle** → pick the `.mpp`
   - GitHub: **Sources → Add source** → paste your repo URL (enable pre-releases)
   - Select **YouTube `21.35.448`**, toggle **Margy Oil UI** on, and tap **Patch**.

feat: add margy oil patch
