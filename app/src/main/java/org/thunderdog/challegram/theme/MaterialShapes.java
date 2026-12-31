package org.thunderdog.challegram.theme;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.thunderdog.challegram.tool.Paints;
import org.thunderdog.challegram.tool.Screen;

public final class MaterialShapes {
  private MaterialShapes () { }

  /** Message input background: a rounded field detached from the edges. Flat filling for other themes. */
  public static Drawable composerBackground () {
    return new Drawable() {
      private final RectF rect = new RectF();

      @Override
      public void draw (@NonNull Canvas c) {
        c.drawRect(getBounds(), Paints.fillingPaint(Theme.fillingColor()));
        if (ThemeMaterial.isActive()) {
          rect.set(getBounds());
          rect.inset(Screen.dp(6f), Screen.dp(4f));
          final float radius = Math.min(rect.height() / 2f, Screen.dp(22f));
          c.drawRoundRect(rect, radius, radius, Paints.fillingPaint(Theme.getColor(ColorId.fillingPressed)));
        }
      }

      @Override
      public void setAlpha (int alpha) { }

      @Override
      public void setColorFilter (@Nullable ColorFilter colorFilter) { }

      @Override
      @SuppressWarnings("deprecation")
      public int getOpacity () {
        return PixelFormat.UNKNOWN;
      }
    };
  }
}
