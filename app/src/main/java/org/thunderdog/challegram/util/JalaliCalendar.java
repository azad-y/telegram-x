package org.thunderdog.challegram.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import org.thunderdog.challegram.unsorted.AppContext;

import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** Persian (Jalali) calendar for dates shown to the user, taken from ICU of the system (Android 7+). */
public final class JalaliCalendar {
  private static final String PREF_ENABLED = "jalali";
  private static Boolean enabled;

  private JalaliCalendar () { }

  private static SharedPreferences prefs () {
    return AppContext.get().getSharedPreferences("local_features", Context.MODE_PRIVATE);
  }

  public static synchronized boolean isEnabled () {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
      return false;
    }
    if (enabled == null) {
      enabled = prefs().getBoolean(PREF_ENABLED, true);
    }
    return enabled;
  }

  public static synchronized void setEnabled (boolean value) {
    enabled = value;
    prefs().edit().putBoolean(PREF_ENABLED, value).apply();
  }

  public static Locale locale (Locale base) {
    if (!isEnabled() || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
      return base;
    }
    return new Locale.Builder().setLocale(base).setUnicodeLocaleKeyword("ca", "persian").build();
  }

  /** {year, month starting from 1, day} of the calendar in use. */
  public static int[] fields (long timeInMillis) {
    if (isEnabled() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      android.icu.util.Calendar c = android.icu.util.Calendar.getInstance(
        android.icu.util.TimeZone.getTimeZone(java.util.TimeZone.getDefault().getID()),
        new Locale.Builder().setLanguage("fa").setRegion("IR").setUnicodeLocaleKeyword("ca", "persian").build()
      );
      c.setTimeInMillis(timeInMillis);
      return new int[] {c.get(android.icu.util.Calendar.YEAR), c.get(android.icu.util.Calendar.MONTH) + 1, c.get(android.icu.util.Calendar.DAY_OF_MONTH)};
    }
    Calendar c = Calendar.getInstance();
    c.setTimeInMillis(timeInMillis);
    return new int[] {c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)};
  }

  public static int year (Calendar c) {
    return fields(c.getTimeInMillis())[0];
  }

  public static boolean isThisYear (long time, TimeUnit unit) {
    return fields(unit.toMillis(time))[0] == fields(System.currentTimeMillis())[0];
  }

  public static boolean isSameMonth (int date1, int date2) {
    int[] a = fields(TimeUnit.SECONDS.toMillis(date1));
    int[] b = fields(TimeUnit.SECONDS.toMillis(date2));
    return a[0] == b[0] && a[1] == b[1];
  }
}
