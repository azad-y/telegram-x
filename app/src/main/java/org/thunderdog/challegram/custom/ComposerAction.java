package org.thunderdog.challegram.custom;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import org.thunderdog.challegram.R;

/** What the buttons on the sides of the message input can open */
public final class ComposerAction {
  public static final int NONE = 0;
  public static final int EMOJI = 1;
  public static final int STICKERS = 2;
  public static final int GIFS = 3;
  public static final int ATTACH = 4;
  public static final int PHOTOS = 5;
  public static final int FILE = 6;
  public static final int LOCATION = 7;

  public static final int COUNT = 8;

  private ComposerAction () { }

  public static @StringRes int nameRes (int action) {
    switch (action) {
      case EMOJI: return R.string.ComposerEmoji;
      case STICKERS: return R.string.ComposerStickers;
      case GIFS: return R.string.ComposerGifs;
      case ATTACH: return R.string.ComposerAttach;
      case PHOTOS: return R.string.ComposerPhotos;
      case FILE: return R.string.ComposerFile;
      case LOCATION: return R.string.ComposerLocation;
      default: return R.string.ComposerNone;
    }
  }

  public static @DrawableRes int iconRes (int action) {
    switch (action) {
      case EMOJI: return R.drawable.baseline_emoticon_outline_24;
      case STICKERS: return R.drawable.deproko_baseline_stickers_24;
      case GIFS: return R.drawable.deproko_baseline_gif_24;
      case ATTACH: return R.drawable.deproko_baseline_attach_26;
      case PHOTOS: return R.drawable.baseline_image_24;
      case FILE: return R.drawable.baseline_insert_drive_file_24;
      case LOCATION: return R.drawable.baseline_location_on_24;
      default: return 0;
    }
  }
}
