package org.thunderdog.challegram.custom;

import android.net.Uri;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Takes previews of some websites from mirrors which give Telegram better ones.
 * Only the preview changes, the text of the message stays as typed.
 */
public final class LinkPreviewFixer {
  private static final Pattern URL = Pattern.compile("https?://[^\\s<>()]+", Pattern.CASE_INSENSITIVE);

  private LinkPreviewFixer () { }

  public static void apply (TdApi.LinkPreviewOptions options, @Nullable String text) {
    if (!CustomPrefs.fixLinkPreviews() || options.isDisabled || text == null || (options.url != null && !options.url.isEmpty())) {
      return;
    }
    Matcher matcher = URL.matcher(text);
    if (!matcher.find()) {
      return;
    }
    Uri uri = Uri.parse(matcher.group());
    String host = uri.getHost();
    String mirror = host != null ? mirrorOf(host.toLowerCase(Locale.US)) : null;
    if (mirror != null) {
      options.url = uri.buildUpon().authority(mirror).build().toString();
    }
  }

  private static @Nullable String mirrorOf (String host) {
    switch (host) {
      case "twitter.com":
      case "x.com":
      case "mobile.twitter.com":
      case "mobile.x.com":
        return "fxtwitter.com";
      case "bsky.app":
        return "fxbsky.app";
      case "tiktok.com":
      case "www.tiktok.com":
      case "m.tiktok.com":
        return "tnktok.com";
      case "reddit.com":
      case "www.reddit.com":
      case "old.reddit.com":
      case "m.reddit.com":
        return "rxddit.com";
      case "pixiv.net":
      case "www.pixiv.net":
        return "phixiv.net";
      default:
        return null;
    }
  }
}
