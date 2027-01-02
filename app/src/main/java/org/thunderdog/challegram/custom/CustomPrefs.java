package org.thunderdog.challegram.custom;

import android.content.Context;
import android.content.SharedPreferences;

import org.thunderdog.challegram.unsorted.AppContext;

/**
 * Settings of the additions of this fork. Kept apart from the app's own storage,
 * so merging upstream changes does not run into them.
 */
public final class CustomPrefs {
  public static final int ACCENT_DEFAULT = 0;

  public static final int INPUT_CLASSIC = 0;
  public static final int INPUT_MATERIAL = 1;
  public static final int INPUT_IOS = 2;

  private static volatile int colorGeneration;

  private CustomPrefs () { }

  private static SharedPreferences prefs () {
    return AppContext.get().getSharedPreferences("customization", Context.MODE_PRIVATE);
  }

  /** Grows every time a setting which changes theme colors is changed */
  public static int colorGeneration () {
    return colorGeneration;
  }

  public static boolean dynamicColor () {
    return prefs().getBoolean("dynamic_color", true);
  }

  public static void setDynamicColor (boolean value) {
    prefs().edit().putBoolean("dynamic_color", value).apply();
    colorGeneration++;
  }

  public static int accent () {
    return prefs().getInt("accent", ACCENT_DEFAULT);
  }

  public static void setAccent (int value) {
    prefs().edit().putInt("accent", value).apply();
    colorGeneration++;
  }

  public static int inputStyle () {
    return prefs().getInt("input_style", INPUT_CLASSIC);
  }

  public static void setInputStyle (int value) {
    prefs().edit().putInt("input_style", value).apply();
  }

  public static int leftAction () {
    return prefs().getInt("left_action", ComposerAction.EMOJI);
  }

  public static void setLeftAction (int value) {
    prefs().edit().putInt("left_action", value).apply();
  }

  public static int rightAction () {
    return prefs().getInt("right_action", ComposerAction.ATTACH);
  }

  public static void setRightAction (int value) {
    prefs().edit().putInt("right_action", value).apply();
  }

  /** Off by default: the preview is then made by a third-party website */
  public static boolean fixLinkPreviews () {
    return prefs().getBoolean("fix_link_previews", false);
  }

  public static void setFixLinkPreviews (boolean value) {
    prefs().edit().putBoolean("fix_link_previews", value).apply();
  }
}
