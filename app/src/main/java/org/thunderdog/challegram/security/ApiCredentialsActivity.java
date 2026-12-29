package org.thunderdog.challegram.security;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.thunderdog.challegram.R;

public class ApiCredentialsActivity extends Activity {
  /** Replaces values that the server rejected. TDLib takes them only once, so the app is closed. */
  public static final String EXTRA_REPLACE = "replace";

  private boolean replace;

  @Override
  protected void onCreate (Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
    replace = getIntent().getBooleanExtra(EXTRA_REPLACE, false);
    setTitle(R.string.ApiCredentialsTitle);

    final int padding = (int) (24 * getResources().getDisplayMetrics().density);
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(padding, padding, padding, padding);
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      layout.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
    }

    TextView info = new TextView(this);
    info.setText(replace ? R.string.ApiCredentialsRejected : R.string.ApiCredentialsInfo);
    layout.addView(info);

    EditText apiId = input(R.string.ApiCredentialsId, InputType.TYPE_CLASS_NUMBER, 10);
    EditText apiHash = input(R.string.ApiCredentialsHash, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, 32);
    layout.addView(apiId);
    layout.addView(apiHash);

    Button save = new Button(this);
    save.setText(R.string.ApiCredentialsSave);
    save.setOnClickListener(v -> {
      String id = apiId.getText().toString().trim();
      String hash = apiHash.getText().toString().trim().toLowerCase(java.util.Locale.US);
      if (!ApiCredentials.isValid(id, hash)) {
        Toast.makeText(this, R.string.ApiCredentialsInvalid, Toast.LENGTH_LONG).show();
      } else if (!ApiCredentials.save(this, id, hash)) {
        Toast.makeText(this, R.string.ApiCredentialsSaveFailed, Toast.LENGTH_LONG).show();
      } else if (replace) {
        Toast.makeText(this, R.string.ApiCredentialsReopen, Toast.LENGTH_LONG).show();
        finishAffinity();
        v.postDelayed(() -> android.os.Process.killProcess(android.os.Process.myPid()), 500);
      } else {
        finish();
      }
    });
    layout.addView(save);

    ScrollView scrollView = new ScrollView(this);
    scrollView.setFitsSystemWindows(true);
    scrollView.addView(layout);
    setContentView(scrollView);
  }

  private EditText input (int hint, int inputType, int maxLength) {
    EditText editText = new EditText(this);
    editText.setHint(hint);
    editText.setInputType(inputType);
    editText.setImeOptions(EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
    editText.setFilters(new InputFilter[] {new InputFilter.LengthFilter(maxLength)});
    editText.setTextDirection(View.TEXT_DIRECTION_LTR);
    editText.setSaveEnabled(false);
    return editText;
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
