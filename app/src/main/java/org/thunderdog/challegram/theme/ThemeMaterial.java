package org.thunderdog.challegram.theme;

import org.thunderdog.challegram.custom.CustomPrefs;
import android.content.Context;
import android.os.Build;
import android.util.SparseIntArray;

import androidx.annotation.ColorInt;
import androidx.annotation.RequiresApi;
import androidx.core.graphics.ColorUtils;

import org.thunderdog.challegram.tool.UI;

/**
 * Material 3 theme. The base theme holds the baseline colors, on Android 12 and newer
 * they are replaced with the colors of the system palette, taken from the wallpaper.
 */
public final class ThemeMaterial implements ThemeDelegate {
  private final ThemeDelegate base;
  private final SparseIntArray colors = new SparseIntArray();

  public ThemeMaterial (ThemeDelegate base) {
    this.base = base;
  }

  private int generation = -1;

  private void fillColors () {
    generation = CustomPrefs.colorGeneration();
    colors.clear();
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && CustomPrefs.dynamicColor()) {
      if (base.isDark()) {
        fillDark(UI.getContext());
      } else {
        fillLight(UI.getContext());
      }
    } else {
      fillAccent(CustomPrefs.accent());
    }
  }

  // Accent colors of MonoGram: primary and secondary, for light and dark themes
  private static final int[][] ACCENTS = {
    {0x006A8C, 0x77D1F5, 0x4D616C, 0xB5CAD6},
    {0x984061, 0xFFB0CB, 0x765565, 0xE5BDCF},
    {0x006780, 0x65D5F3, 0x4A626B, 0xB1CBD5},
    {0x356A3D, 0x9BD5A0, 0x54634B, 0xBCCCAF}
  };

  private void mix (int baseline, int color, int with, float ratio) {
    colors.put(baseline, ColorUtils.blendARGB(0xff000000 | color, 0xff000000 | with, ratio) & 0x00ffffff);
  }

  private void fillAccent (int accent) {
    if (accent <= CustomPrefs.ACCENT_DEFAULT || accent > ACCENTS.length) {
      return;
    }
    final int[] palette = ACCENTS[accent - 1];
    if (base.isDark()) {
      final int primary = palette[1], secondary = palette[3];
      mix(0xD0BCFF, primary, primary, 0f);
      mix(0x381E72, primary, 0x000000, .65f);
      mix(0x4F378B, primary, 0x000000, .5f);
      mix(0xEADDFF, primary, 0xffffff, .5f);
      mix(0x4A4458, secondary, 0x000000, .6f);
      mix(0xE8DEF8, secondary, 0xffffff, .5f);
    } else {
      final int primary = palette[0], secondary = palette[2];
      mix(0x6750A4, primary, primary, 0f);
      mix(0xEADDFF, primary, 0xffffff, .82f);
      mix(0x21005D, primary, 0x000000, .6f);
      mix(0xE8DEF8, secondary, 0xffffff, .82f);
      mix(0x1D192B, secondary, 0x000000, .7f);
    }
  }

  @RequiresApi(Build.VERSION_CODES.S)
  private void map (Context context, int baseline, int resId) {
    colors.put(baseline, context.getColor(resId) & 0x00ffffff);
  }

  @RequiresApi(Build.VERSION_CODES.S)
  private void fillLight (Context c) {
    map(c, 0x6750A4, android.R.color.system_accent1_600);
    map(c, 0xEADDFF, android.R.color.system_accent1_100);
    map(c, 0x21005D, android.R.color.system_accent1_900);
    map(c, 0xE8DEF8, android.R.color.system_accent2_100);
    map(c, 0x1D192B, android.R.color.system_accent2_900);
    map(c, 0xFEF7FF, android.R.color.system_neutral1_10);
    map(c, 0x1D1B20, android.R.color.system_neutral1_900);
    map(c, 0xF7F2FA, android.R.color.system_neutral2_50);
    map(c, 0xF3EDF7, android.R.color.system_neutral2_50);
    map(c, 0xECE6F0, android.R.color.system_neutral2_100);
    map(c, 0x49454F, android.R.color.system_neutral2_700);
    map(c, 0x79747E, android.R.color.system_neutral2_500);
    map(c, 0xCAC4D0, android.R.color.system_neutral2_200);
  }

  @RequiresApi(Build.VERSION_CODES.S)
  private void fillDark (Context c) {
    map(c, 0xD0BCFF, android.R.color.system_accent1_200);
    map(c, 0x381E72, android.R.color.system_accent1_800);
    map(c, 0x4F378B, android.R.color.system_accent1_700);
    map(c, 0xEADDFF, android.R.color.system_accent1_100);
    map(c, 0x4A4458, android.R.color.system_accent2_700);
    map(c, 0xE8DEF8, android.R.color.system_accent2_100);
    map(c, 0xE6E0E9, android.R.color.system_neutral1_100);
    map(c, 0x1D1B20, android.R.color.system_neutral1_900);
    map(c, 0x211F26, android.R.color.system_neutral1_900);
    map(c, 0x2B2930, android.R.color.system_neutral1_800);
    map(c, 0xCAC4D0, android.R.color.system_neutral2_200);
    map(c, 0x938F99, android.R.color.system_neutral2_400);
    map(c, 0x49454F, android.R.color.system_neutral2_700);
    // The darkest tone of the palette is lighter than a Material 3 surface
    int surface = c.getColor(android.R.color.system_neutral1_900);
    colors.put(0x141218, ColorUtils.blendARGB(surface, 0xff000000, .35f) & 0x00ffffff);
  }

  /** Whether Material 3 shapes should be used: a built-in Material theme or a custom theme based on it. */
  public static boolean isActive () {
    ThemeDelegate theme = ThemeManager.instance().currentTheme();
    return isMaterial(theme.getId()) || isMaterial((int) theme.getProperty(PropertyId.PARENT_THEME));
  }

  private static boolean isMaterial (int themeId) {
    return themeId == ThemeId.MATERIAL_LIGHT || themeId == ThemeId.MATERIAL_DARK;
  }

  @Override
  public int getId () {
    return base.getId();
  }

  @ColorInt
  @Override
  public int getColor (int colorId) {
    if (generation != CustomPrefs.colorGeneration()) {
      fillColors();
    }
    int color = base.getColor(colorId);
    int index = colors.indexOfKey(color & 0x00ffffff);
    return index >= 0 ? (color & 0xff000000) | colors.valueAt(index) : color;
  }

  @Override
  public String getDefaultWallpaper () {
    return base.getDefaultWallpaper();
  }

  @Override
  public float getProperty (int propertyId) {
    return base.getProperty(propertyId);
  }
}
