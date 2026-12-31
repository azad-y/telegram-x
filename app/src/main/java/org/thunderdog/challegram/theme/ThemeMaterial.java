package org.thunderdog.challegram.theme;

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
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      if (base.isDark()) {
        fillDark(UI.getContext());
      } else {
        fillLight(UI.getContext());
      }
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
