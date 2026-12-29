package org.thunderdog.challegram.ui;

import org.drinkless.tdlib.TdApi;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/** Swaps the texts of an instant view between the original and a translation. Inline formatting is not kept. */
final class InstantViewTranslation {
  private static final class Slot {
    final Object owner;
    final Field field;
    final TdApi.RichText original;
    final String text;
    TdApi.RichText translated;

    Slot (Object owner, Field field, TdApi.RichText original, String text) {
      this.owner = owner;
      this.field = field;
      this.original = original;
      this.text = text;
    }
  }

  private final List<Slot> slots = new ArrayList<>();

  InstantViewTranslation (TdApi.WebPageInstantView instantView) {
    collect(instantView);
  }

  private void collect (Object object) {
    if (object instanceof Object[]) {
      for (Object item : (Object[]) object) {
        collect(item);
      }
      return;
    }
    if (!(object instanceof TdApi.Object)) {
      return;
    }
    // Code stays as it is
    if (object instanceof TdApi.PageBlockPreformatted) {
      return;
    }
    for (Field field : object.getClass().getFields()) {
      if (Modifier.isStatic(field.getModifiers())) {
        continue;
      }
      try {
        Object value = field.get(object);
        if (value instanceof TdApi.RichText) {
          StringBuilder b = new StringBuilder();
          appendText((TdApi.RichText) value, b);
          if (b.toString().trim().length() > 0) {
            slots.add(new Slot(object, field, (TdApi.RichText) value, b.toString()));
          }
        } else {
          collect(value);
        }
      } catch (IllegalAccessException e) {
        throw new AssertionError(e);
      }
    }
  }

  private static void appendText (TdApi.RichText richText, StringBuilder b) {
    if (richText instanceof TdApi.RichTextPlain) {
      b.append(((TdApi.RichTextPlain) richText).text);
      return;
    }
    for (Field field : richText.getClass().getFields()) {
      if (Modifier.isStatic(field.getModifiers())) {
        continue;
      }
      try {
        Object value = field.get(richText);
        if (value instanceof TdApi.RichText) {
          appendText((TdApi.RichText) value, b);
        } else if (value instanceof TdApi.RichText[]) {
          for (TdApi.RichText child : (TdApi.RichText[]) value) {
            appendText(child, b);
          }
        }
      } catch (IllegalAccessException e) {
        throw new AssertionError(e);
      }
    }
  }

  List<String> texts () {
    List<String> texts = new ArrayList<>(slots.size());
    for (Slot slot : slots) {
      texts.add(slot.text);
    }
    return texts;
  }

  void setTranslations (List<String> translations) {
    for (int i = 0; i < slots.size() && i < translations.size(); i++) {
      slots.get(i).translated = new TdApi.RichTextPlain(translations.get(i));
    }
  }

  void apply (boolean translated) {
    for (Slot slot : slots) {
      try {
        slot.field.set(slot.owner, translated && slot.translated != null ? slot.translated : slot.original);
      } catch (IllegalAccessException e) {
        throw new AssertionError(e);
      }
    }
  }
}
