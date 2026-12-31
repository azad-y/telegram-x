package org.thunderdog.challegram.theme;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.thunderdog.challegram.tool.Paints;
import org.thunderdog.challegram.tool.Screen;
import org.thunderdog.challegram.ui.ListItem;
import org.thunderdog.challegram.ui.SettingsAdapter;

import java.util.List;

/**
 * Draws the groups of a settings list (items between a top and a bottom shadow) as Material 3 cards.
 */
public final class MaterialCardDecoration extends RecyclerView.ItemDecoration {
  private final SettingsAdapter adapter;
  private final Path path = new Path();
  private final RectF rect = new RectF();

  public MaterialCardDecoration (SettingsAdapter adapter) {
    this.adapter = adapter;
  }

  private static boolean isEdge (int viewType) {
    return viewType == ListItem.TYPE_SHADOW_TOP || viewType == ListItem.TYPE_SHADOW_BOTTOM;
  }

  private int positionOf (RecyclerView parent, View view) {
    final int position = parent.getChildAdapterPosition(view);
    return position >= 0 && position < adapter.getItems().size() ? position : -1;
  }

  private boolean isInCard (int position) {
    final List<ListItem> items = adapter.getItems();
    if (isEdge(items.get(position).getViewType())) {
      return false;
    }
    for (int i = position - 1; i >= 0; i--) {
      final int viewType = items.get(i).getViewType();
      if (isEdge(viewType)) {
        return viewType == ListItem.TYPE_SHADOW_TOP;
      }
    }
    return false;
  }

  @Override
  public void getItemOffsets (@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
    final int position = positionOf(parent, view);
    if (position != -1 && ThemeMaterial.isActive() && isInCard(position)) {
      outRect.left = outRect.right = Screen.dp(12f);
    }
  }

  @Override
  public void onDraw (@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
    if (!ThemeMaterial.isActive()) {
      return;
    }
    for (int i = 0; i < parent.getChildCount(); i++) {
      final View view = parent.getChildAt(i);
      final int position = positionOf(parent, view);
      if (position != -1 && isInCard(position)) {
        final float top = view.getTop() + view.getTranslationY();
        final float bottom = view.getBottom() + view.getTranslationY();
        c.drawRect(0, top, parent.getWidth(), bottom, Paints.fillingPaint(Theme.backgroundColor()));
        c.drawRect(view.getLeft(), top, view.getRight(), bottom, Paints.fillingPaint(Theme.fillingColor()));
      }
    }
  }

  @Override
  public void onDrawOver (@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
    if (!ThemeMaterial.isActive()) {
      return;
    }
    final List<ListItem> items = adapter.getItems();
    for (int i = 0; i < parent.getChildCount(); i++) {
      final View view = parent.getChildAt(i);
      final int position = positionOf(parent, view);
      if (position == -1) {
        continue;
      }
      final float top = view.getTop() + view.getTranslationY();
      final float bottom = view.getBottom() + view.getTranslationY();
      final int viewType = items.get(position).getViewType();
      if (isEdge(viewType)) {
        // Shadows and separator lines around a card turn into a plain gap
        c.drawRect(0, top, parent.getWidth(), bottom, Paints.fillingPaint(Theme.backgroundColor()));
      } else if (isInCard(position)) {
        final boolean first = position > 0 && items.get(position - 1).getViewType() == ListItem.TYPE_SHADOW_TOP;
        final boolean last = position + 1 < items.size() && items.get(position + 1).getViewType() == ListItem.TYPE_SHADOW_BOTTOM;
        if (first || last) {
          // Paint over the parts of the row that lie outside of the rounded corners
          final float radius = Screen.dp(20f);
          rect.set(view.getLeft(), first ? top : top - radius, view.getRight(), last ? bottom : bottom + radius);
          path.reset();
          path.addRoundRect(rect, radius, radius, Path.Direction.CW);
          path.addRect(view.getLeft(), top, view.getRight(), bottom, Path.Direction.CW);
          path.setFillType(Path.FillType.EVEN_ODD);
          final int saveCount = c.save();
          c.clipRect(view.getLeft(), top, view.getRight(), bottom);
          c.drawPath(path, Paints.fillingPaint(Theme.backgroundColor()));
          c.restoreToCount(saveCount);
        }
      }
    }
  }
}
