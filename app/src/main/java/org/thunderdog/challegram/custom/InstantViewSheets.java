package org.thunderdog.challegram.custom;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import org.thunderdog.challegram.R;
import org.thunderdog.challegram.core.Lang;
import org.thunderdog.challegram.theme.ColorId;
import org.thunderdog.challegram.theme.Theme;
import org.thunderdog.challegram.tool.Fonts;
import org.thunderdog.challegram.tool.Intents;
import org.thunderdog.challegram.tool.Screen;
import org.thunderdog.challegram.tool.UI;

/** Bottom sheets of the reader of instant view articles */
public final class InstantViewSheets {
  private static final int MIN_SIZE = 12;
  private static final int MAX_SIZE = 30;
  private static final int DEFAULT_SIZE = 16;

  public interface ScaleListener {
    void onScaleChosen (float scale);
  }

  private InstantViewSheets () { }

  public static void showTextSize (Context context, float currentScale, String previewText, ScaleListener listener) {
    final Dialog dialog = newSheet(context);
    final LinearLayout content = newContent(context);

    final TextView title = newText(context, 18f, ColorId.text);
    title.setTypeface(Fonts.getRobotoMedium());
    content.addView(title);

    final TextView preview = newText(context, DEFAULT_SIZE, ColorId.text);
    preview.setText(previewText);
    preview.setMaxLines(4);
    preview.setEllipsize(TextUtils.TruncateAt.END);
    preview.setBackground(rounded(Theme.backgroundColor(), 16f));
    preview.setPadding(Screen.dp(16f), Screen.dp(12f), Screen.dp(16f), Screen.dp(12f));

    final SeekBar seekBar = new SeekBar(context);
    seekBar.setMax(MAX_SIZE - MIN_SIZE);
    seekBar.setPadding(Screen.dp(16f), Screen.dp(16f), Screen.dp(16f), Screen.dp(16f));

    final int initialSize = Math.max(MIN_SIZE, Math.min(MAX_SIZE, Math.round(currentScale * DEFAULT_SIZE)));
    final int[] size = {initialSize};
    final Runnable update = () -> {
      title.setText(Lang.getString(R.string.InstantViewTextSize) + "  " + size[0]);
      preview.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size[0]);
    };
    seekBar.setProgress(initialSize - MIN_SIZE);
    update.run();
    seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
      @Override
      public void onProgressChanged (SeekBar bar, int progress, boolean fromUser) {
        size[0] = MIN_SIZE + progress;
        update.run();
      }

      @Override
      public void onStartTrackingTouch (SeekBar bar) { }

      @Override
      public void onStopTrackingTouch (SeekBar bar) { }
    });
    content.addView(seekBar);
    content.addView(preview);

    final LinearLayout buttons = newButtons(context);
    buttons.addView(newButton(context, R.string.InstantViewTextReset, v -> seekBar.setProgress(DEFAULT_SIZE - MIN_SIZE)));
    buttons.addView(newSpace(context));
    buttons.addView(newButton(context, R.string.InstantViewDone, v -> dialog.dismiss()));
    content.addView(buttons);

    // The article is laid out again once, when the sheet is closed
    dialog.setOnDismissListener(d -> {
      if (size[0] != initialSize) {
        listener.onScaleChosen(size[0] / (float) DEFAULT_SIZE);
      }
    });
    show(dialog, content);
  }

  public static void showArticleText (Context context, String text) {
    final Dialog dialog = newSheet(context);
    final LinearLayout content = newContent(context);

    final TextView title = newText(context, 18f, ColorId.text);
    title.setTypeface(Fonts.getRobotoMedium());
    title.setText(Lang.getString(R.string.InstantViewArticleText));
    content.addView(title);

    final TextView body = newText(context, 15f, ColorId.text);
    body.setText(text);
    body.setTextIsSelectable(true);
    final ScrollView scrollView = new ScrollView(context);
    scrollView.addView(body);
    final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Screen.currentHeight() / 2);
    params.topMargin = Screen.dp(12f);
    content.addView(scrollView, params);

    final LinearLayout buttons = newButtons(context);
    buttons.addView(newSpace(context));
    buttons.addView(newButton(context, R.string.Copy, v -> UI.copyText(text, R.string.CopiedText)));
    buttons.addView(newButton(context, R.string.Share, v -> {
      dialog.dismiss();
      Intents.shareText(text);
    }));
    content.addView(buttons);

    show(dialog, content);
  }

  private static Dialog newSheet (Context context) {
    Dialog dialog = new Dialog(context);
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
    return dialog;
  }

  private static void show (Dialog dialog, View content) {
    dialog.setContentView(content);
    Window window = dialog.getWindow();
    if (window != null) {
      window.setBackgroundDrawable(new ColorDrawable(0));
      window.setGravity(Gravity.BOTTOM);
    }
    dialog.show();
    if (window != null) {
      window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
  }

  private static GradientDrawable rounded (int color, float radius) {
    GradientDrawable drawable = new GradientDrawable();
    drawable.setColor(color);
    drawable.setCornerRadius(Screen.dp(radius));
    return drawable;
  }

  private static LinearLayout newContent (Context context) {
    LinearLayout content = new LinearLayout(context);
    content.setOrientation(LinearLayout.VERTICAL);
    GradientDrawable background = rounded(Theme.fillingColor(), 24f);
    final float r = Screen.dp(24f);
    background.setCornerRadii(new float[] {r, r, r, r, 0, 0, 0, 0});
    content.setBackground(background);
    content.setPadding(Screen.dp(20f), Screen.dp(20f), Screen.dp(20f), Screen.dp(16f));
    return content;
  }

  private static LinearLayout newButtons (Context context) {
    LinearLayout buttons = new LinearLayout(context);
    buttons.setOrientation(LinearLayout.HORIZONTAL);
    buttons.setPadding(0, Screen.dp(8f), 0, 0);
    return buttons;
  }

  private static View newSpace (Context context) {
    View view = new View(context);
    view.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
    return view;
  }

  private static TextView newText (Context context, float size, int colorId) {
    TextView view = new TextView(context);
    view.setTypeface(Fonts.getRobotoRegular());
    view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
    view.setTextColor(Theme.getColor(colorId));
    return view;
  }

  private static TextView newButton (Context context, int stringRes, View.OnClickListener onClick) {
    TextView view = newText(context, 16f, ColorId.textLink);
    view.setTypeface(Fonts.getRobotoMedium());
    view.setText(Lang.getString(stringRes));
    view.setPadding(Screen.dp(16f), Screen.dp(10f), Screen.dp(16f), Screen.dp(10f));
    view.setOnClickListener(onClick);
    return view;
  }
}
