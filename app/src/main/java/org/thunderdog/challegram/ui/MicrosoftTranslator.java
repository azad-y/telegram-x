package org.thunderdog.challegram.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;
import org.thunderdog.challegram.Log;
import org.thunderdog.challegram.unsorted.AppContext;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/** Azure AI Translator with the key of the user, stored encrypted with Android Keystore. */
final class MicrosoftTranslator {
  private static final String KEY_ALIAS = "tgx_microsoft_translator";
  private static final int MAX_ITEMS = 50, MAX_CHARS = 40000;

  private static SharedPreferences prefs () {
    return AppContext.get().getSharedPreferences("microsoft_translator", Context.MODE_PRIVATE);
  }

  private static SecretKey secretKey () throws Exception {
    KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
    keyStore.load(null);
    if (keyStore.containsAlias(KEY_ALIAS)) {
      return (SecretKey) keyStore.getKey(KEY_ALIAS, null);
    }
    KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
    generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
      .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
      .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
      .build());
    return generator.generateKey();
  }

  static boolean save (String key, String region) {
    try {
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(Cipher.ENCRYPT_MODE, secretKey());
      byte[] data = cipher.doFinal(key.getBytes(StandardCharsets.UTF_8));
      prefs().edit()
        .putString("iv", Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP))
        .putString("key", Base64.encodeToString(data, Base64.NO_WRAP))
        .putString("region", region)
        .apply();
      return true;
    } catch (Exception e) {
      Log.e("Cannot save the key of Microsoft Translator", e);
      return false;
    }
  }

  @Nullable
  private static String key () {
    String iv = prefs().getString("iv", null), data = prefs().getString("key", null);
    if (iv == null || data == null) {
      return null;
    }
    try {
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(Cipher.DECRYPT_MODE, secretKey(), new GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP)));
      return new String(cipher.doFinal(Base64.decode(data, Base64.NO_WRAP)), StandardCharsets.UTF_8);
    } catch (Exception e) {
      Log.e("Cannot read the key of Microsoft Translator", e);
      return null;
    }
  }

  static boolean hasKey () {
    return key() != null;
  }

  /** Blocking. */
  static List<String> translate (List<String> texts, String toLanguage) throws Exception {
    String key = key(), region = prefs().getString("region", "");
    if (key == null) {
      throw new IOException("No key");
    }
    OkHttpClient client = new OkHttpClient();
    List<String> out = new ArrayList<>(texts.size());
    int i = 0;
    while (i < texts.size()) {
      JSONArray body = new JSONArray();
      int chars = 0;
      while (i < texts.size() && body.length() < MAX_ITEMS && (body.length() == 0 || chars + texts.get(i).length() <= MAX_CHARS)) {
        chars += texts.get(i).length();
        body.put(new JSONObject().put("Text", texts.get(i++)));
      }
      Request.Builder request = new Request.Builder()
        .url("https://api.cognitive.microsofttranslator.com/translate?api-version=3.0&to=" + toLanguage)
        .header("Ocp-Apim-Subscription-Key", key)
        .post(RequestBody.create(MediaType.parse("application/json; charset=utf-8"), body.toString()));
      if (region.length() > 0) {
        request.header("Ocp-Apim-Subscription-Region", region);
      }
      try (Response response = client.newCall(request.build()).execute()) {
        if (!response.isSuccessful() || response.body() == null) {
          throw new IOException("Microsoft Translator: HTTP " + response.code());
        }
        JSONArray result = new JSONArray(response.body().string());
        for (int j = 0; j < result.length(); j++) {
          out.add(result.getJSONObject(j).getJSONArray("translations").getJSONObject(0).getString("text"));
        }
      }
    }
    return out;
  }
}
