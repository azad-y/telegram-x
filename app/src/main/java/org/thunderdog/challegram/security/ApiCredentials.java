package org.thunderdog.challegram.security;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.thunderdog.challegram.Log;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Telegram API credentials entered by the user, encrypted with a key that never leaves Android Keystore.
 * Values that were read once stay in memory until the process ends, even after {@link #delete}.
 */
public final class ApiCredentials {
  public static final class Value {
    public final int apiId;
    public final String apiHash;

    private Value (int apiId, String apiHash) {
      this.apiId = apiId;
      this.apiHash = apiHash;
    }
  }

  private static final String KEYSTORE = "AndroidKeyStore";
  private static final String KEY_ALIAS = "tgx_api_credentials";
  private static final String PREFS = "api_credentials";
  private static final String PREF_DATA = "data";
  private static final String TRANSFORMATION = "AES/GCM/NoPadding";
  private static final Pattern HASH = Pattern.compile("^[0-9a-f]{32}$");

  private static Value cached;
  private static final List<Runnable> pending = new ArrayList<>();

  private ApiCredentials () { }

  private static SharedPreferences prefs (Context context) {
    return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
  }

  @Nullable
  public static Value get (@NonNull Context context) {
    final Value value;
    final List<Runnable> listeners;
    synchronized (ApiCredentials.class) {
      if (cached == null) {
        cached = load(context);
      }
      value = cached;
      if (value == null || pending.isEmpty()) {
        return value;
      }
      listeners = new ArrayList<>(pending);
      pending.clear();
    }
    for (Runnable listener : listeners) {
      listener.run();
    }
    return value;
  }

  /** Runs the callback once credentials become available, immediately if they already are. */
  public static void whenAvailable (@NonNull Context context, @NonNull Runnable callback) {
    synchronized (ApiCredentials.class) {
      pending.add(callback);
    }
    get(context);
  }

  public static boolean isStored (@NonNull Context context) {
    return prefs(context).contains(PREF_DATA);
  }

  public static boolean isValid (@Nullable String apiId, @Nullable String apiHash) {
    if (apiId == null || apiHash == null || !HASH.matcher(apiHash).matches()) {
      return false;
    }
    try {
      return Integer.parseInt(apiId) > 0;
    } catch (NumberFormatException e) {
      return false;
    }
  }

  public static boolean save (@NonNull Context context, @NonNull String apiId, @NonNull String apiHash) {
    if (!isValid(apiId, apiHash)) {
      return false;
    }
    synchronized (ApiCredentials.class) {
      try {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, keyForSaving());
        byte[] encrypted = cipher.doFinal((apiId + ":" + apiHash).getBytes(StandardCharsets.UTF_8));
        String data = Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP) + ":" + Base64.encodeToString(encrypted, Base64.NO_WRAP);
        if (!prefs(context).edit().putString(PREF_DATA, data).commit()) {
          return false;
        }
        cached = new Value(Integer.parseInt(apiId), apiHash);
      } catch (Exception e) {
        Log.e("Cannot save API credentials", e);
        return false;
      }
    }
    get(context); // notify those waiting
    return true;
  }

  public static synchronized void delete (@NonNull Context context) {
    prefs(context).edit().remove(PREF_DATA).commit();
    try {
      keyStore().deleteEntry(KEY_ALIAS);
    } catch (Exception e) {
      Log.e("Cannot delete the key of API credentials", e);
    }
  }

  private static KeyStore keyStore () throws Exception {
    KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
    keyStore.load(null);
    return keyStore;
  }

  private static SecretKey keyForSaving () throws Exception {
    KeyStore keyStore = keyStore();
    if (keyStore.containsAlias(KEY_ALIAS)) {
      try {
        SecretKey key = (SecretKey) keyStore.getKey(KEY_ALIAS, null);
        if (key != null) {
          Cipher.getInstance(TRANSFORMATION).init(Cipher.ENCRYPT_MODE, key);
          return key;
        }
      } catch (KeyPermanentlyInvalidatedException e) {
        Log.e("Key of API credentials is invalidated", e);
      }
      // Only reached when the user saves new values, so nothing of value is lost
      keyStore.deleteEntry(KEY_ALIAS);
    }
    KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE);
    generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
      .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
      .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
      .setKeySize(256)
      .build());
    return generator.generateKey();
  }

  // Stored data is removed only if it can never be read again. Other errors may pass later.
  @Nullable
  private static Value load (Context context) {
    if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.M) {
      return null;
    }
    String data = prefs(context).getString(PREF_DATA, null);
    if (data == null) {
      return null;
    }
    final byte[] iv, encrypted;
    try {
      int i = data.indexOf(':');
      iv = Base64.decode(data.substring(0, i), Base64.NO_WRAP);
      encrypted = Base64.decode(data.substring(i + 1), Base64.NO_WRAP);
      if (iv.length != 12 || encrypted.length <= 16) {
        throw new IllegalArgumentException();
      }
    } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
      Log.e("Stored API credentials are corrupted", e);
      delete(context);
      return null;
    }
    try {
      KeyStore keyStore = keyStore();
      if (!keyStore.containsAlias(KEY_ALIAS)) {
        delete(context);
        return null;
      }
      SecretKey key = (SecretKey) keyStore.getKey(KEY_ALIAS, null);
      if (key == null) {
        return null;
      }
      Cipher cipher = Cipher.getInstance(TRANSFORMATION);
      cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
      String[] parts = new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8).split(":", 2);
      if (parts.length != 2 || !isValid(parts[0], parts[1])) {
        delete(context);
        return null;
      }
      return new Value(Integer.parseInt(parts[0]), parts[1]);
    } catch (KeyPermanentlyInvalidatedException | AEADBadTagException e) {
      Log.e("Stored API credentials cannot be decrypted anymore", e);
      delete(context);
    } catch (Exception e) {
      Log.e("Cannot read API credentials for now", e);
    }
    return null;
  }
}
