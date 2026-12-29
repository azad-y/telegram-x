package org.thunderdog.challegram.security;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.thunderdog.challegram.R;
import org.thunderdog.challegram.tool.Fonts;

import java.util.Locale;

// Layout follows CredentialsSetupScreen of Monogram
public class ApiCredentialsActivity extends Activity {
  /** Replaces values that the server rejected. TDLib takes them only once, so the app is closed. */
  public static final String EXTRA_REPLACE = "replace";

  private static final String API_PORTAL_URL = "https://my.telegram.org/apps";

  private boolean replace;
  private int primary, onPrimary, surface, onSurface, onSurfaceVariant, outline, errorColor;
  private TextView errorView;

  @Override
  protected void onCreate (Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
    replace = getIntent().getBooleanExtra(EXTRA_REPLACE, false);
    initColors();

    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(dp(24), dp(24), dp(24), dp(24));
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      layout.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
    }

    add(layout, text(R.string.ApiCredentialsTitle, 28, onSurface));
    add(layout, text(replace ? R.string.ApiCredentialsRejected : R.string.ApiCredentialsInfo, 14, onSurfaceVariant));

    TextView portal = textButton(R.string.ApiCredentialsOpenPortal);
    portal.setOnClickListener(v -> {
      try {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(API_PORTAL_URL)));
      } catch (android.content.ActivityNotFoundException e) {
        Toast.makeText(this, API_PORTAL_URL, Toast.LENGTH_LONG).show();
      }
    });
    add(layout, portal, LinearLayout.LayoutParams.WRAP_CONTENT);

    EditText apiId = input(R.string.ApiCredentialsId, InputType.TYPE_CLASS_NUMBER, 10);
    apiId.setImeOptions(EditorInfo.IME_ACTION_NEXT | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
    add(layout, apiId);

    EditText apiHash = input(R.string.ApiCredentialsHash, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, 32);
    apiHash.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
    apiHash.setSaveEnabled(false); // never goes to the saved state of the activity
    apiHash.setTransformationMethod(PasswordTransformationMethod.getInstance()); // setSingleLine() removed it
    apiHash.setPadding(dp(16), dp(16), dp(96), dp(16));

    TextView toggle = textButton(R.string.ApiCredentialsShow);
    toggle.setOnClickListener(v -> {
      boolean show = apiHash.getTransformationMethod() instanceof PasswordTransformationMethod;
      int selection = apiHash.getSelectionEnd();
      apiHash.setTransformationMethod(show ? HideReturnsTransformationMethod.getInstance() : PasswordTransformationMethod.getInstance());
      apiHash.setSelection(Math.max(0, selection));
      toggle.setText(show ? R.string.ApiCredentialsHide : R.string.ApiCredentialsShow);
    });
    FrameLayout hashLayout = new FrameLayout(this);
    hashLayout.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    hashLayout.addView(apiHash, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
    hashLayout.addView(toggle, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.RIGHT | Gravity.CENTER_VERTICAL));
    add(layout, hashLayout);

    errorView = text(R.string.ApiCredentialsInvalid, 14, errorColor);
    errorView.setVisibility(View.GONE);
    add(layout, errorView);
    add(layout, text(R.string.ApiCredentialsPrivacy, 12, onSurfaceVariant));

    TextView save = textButton(R.string.ApiCredentialsSave);
    save.setTextColor(onPrimary);
    save.setMinHeight(dp(48));
    GradientDrawable pill = shape(primary, 24);
    save.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(onPrimary, 0x33)), pill, null));
    save.setOnClickListener(v -> {
      String id = apiId.getText().toString().trim();
      String hash = apiHash.getText().toString().trim().toLowerCase(Locale.US);
      if (!ApiCredentials.isValid(id, hash)) {
        showError(R.string.ApiCredentialsInvalid);
      } else if (!ApiCredentials.save(this, id, hash)) {
        showError(R.string.ApiCredentialsSaveFailed);
      } else if (replace) {
        save.setEnabled(false);
        Toast.makeText(this, R.string.ApiCredentialsReopen, Toast.LENGTH_LONG).show();
        finishAffinity();
        v.postDelayed(() -> android.os.Process.killProcess(android.os.Process.myPid()), 500);
      } else {
        finish();
      }
    });
    add(layout, save);

    TextWatcher hideError = new TextWatcher() {
      @Override
      public void beforeTextChanged (CharSequence s, int start, int count, int after) { }
      @Override
      public void onTextChanged (CharSequence s, int start, int before, int count) {
        errorView.setVisibility(View.GONE);
      }
      @Override
      public void afterTextChanged (Editable s) { }
    };
    apiId.addTextChangedListener(hideError);
    apiHash.addTextChangedListener(hideError);

    ScrollView scrollView = new ScrollView(this);
    scrollView.setFitsSystemWindows(true);
    scrollView.setBackgroundColor(surface);
    scrollView.addView(layout);
    setContentView(scrollView);
  }

  private void initColors () {
    boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    primary = dark ? 0xFFA4C8FF : 0xFF005DB8;
    onPrimary = dark ? 0xFF00315D : Color.WHITE;
    surface = dark ? 0xFF111418 : 0xFFF8F9FF;
    onSurface = dark ? 0xFFE1E2E8 : 0xFF191C20;
    onSurfaceVariant = dark ? 0xFFC3C6CF : 0xFF43474E;
    outline = dark ? 0xFF8D9199 : 0xFF73777F;
    errorColor = dark ? 0xFFFFB4AB : 0xFFBA1A1A;

    Window window = getWindow();
    window.getDecorView().setBackgroundColor(surface);
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      window.setStatusBarColor(surface);
      if (!dark) {
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
      }
    }
  }

  private int dp (int value) {
    return Math.round(value * getResources().getDisplayMetrics().density);
  }

  private static int withAlpha (int color, int alpha) {
    return (color & 0x00ffffff) | (alpha << 24);
  }

  private GradientDrawable shape (int color, int radius) {
    GradientDrawable drawable = new GradientDrawable();
    drawable.setColor(color);
    drawable.setCornerRadius(dp(radius));
    return drawable;
  }

  private void add (LinearLayout layout, View view) {
    add(layout, view, LinearLayout.LayoutParams.MATCH_PARENT);
  }

  private void add (LinearLayout layout, View view, int width) {
    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, LinearLayout.LayoutParams.WRAP_CONTENT);
    if (layout.getChildCount() > 0) {
      params.topMargin = dp(16);
    }
    layout.addView(view, params);
  }

  private TextView text (int res, int size, int color) {
    TextView view = new TextView(this);
    view.setText(res);
    view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
    view.setTextColor(color);
    view.setTypeface(Fonts.getRobotoRegular());
    return view;
  }

  private TextView textButton (int res) {
    TextView view = text(res, 14, primary);
    view.setTypeface(Fonts.getRobotoMedium());
    view.setGravity(Gravity.CENTER);
    view.setMinHeight(dp(40));
    view.setPadding(dp(12), dp(8), dp(12), dp(8));
    view.setClickable(true);
    view.setFocusable(true);
    view.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(primary, 0x33)), null, shape(Color.WHITE, 24)));
    return view;
  }

  private EditText input (int hint, int inputType, int maxLength) {
    EditText editText = new EditText(this);
    editText.setHint(hint);
    editText.setInputType(inputType);
    editText.setSingleLine(true);
    editText.setFilters(new InputFilter[] {new InputFilter.LengthFilter(maxLength)});
    editText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
    editText.setTextColor(onSurface);
    editText.setTypeface(Fonts.getRobotoRegular());
    editText.setHintTextColor(onSurfaceVariant);
    editText.setTextDirection(View.TEXT_DIRECTION_LTR);

    GradientDrawable focused = shape(Color.TRANSPARENT, 4);
    focused.setStroke(dp(2), primary);
    GradientDrawable normal = shape(Color.TRANSPARENT, 4);
    normal.setStroke(dp(1), outline);
    StateListDrawable background = new StateListDrawable();
    background.addState(new int[] {android.R.attr.state_focused}, focused);
    background.addState(new int[0], normal);
    editText.setBackground(background);
    editText.setPadding(dp(16), dp(16), dp(16), dp(16));
    return editText;
  }

  private void showError (int res) {
    errorView.setText(res);
    errorView.setVisibility(View.VISIBLE);
  }

  @Override
  public void onBackPressed () {
    if (replace) {
      finish();
    } else {
      moveTaskToBack(true);
    }
  }
}
