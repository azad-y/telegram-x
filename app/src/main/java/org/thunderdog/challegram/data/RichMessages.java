package org.thunderdog.challegram.data;

import org.drinkless.tdlib.TdApi;
import org.thunderdog.challegram.R;
import org.thunderdog.challegram.core.Lang;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Rich messages: their blocks are converted to the ones the instant view can render,
 * and to a plain text preview for the chat.
 */
public final class RichMessages {
  public static final String OPEN_LINK = "tgx-rich://open";

  private static final int PREVIEW_MAX_LENGTH = 1500;

  private RichMessages () { }

  // Instant View blocks. The result is a copy, so the reader may change it freely

  public static TdApi.PageBlock[] prepare (TdApi.PageBlock[] blocks) {
    TdApi.PageBlock[] out = new TdApi.PageBlock[blocks.length];
    for (int i = 0; i < blocks.length; i++) {
      out[i] = prepare(blocks[i]);
    }
    return out;
  }

  private static TdApi.PageBlock prepare (TdApi.PageBlock block) {
    switch (block.getConstructor()) {
      case TdApi.PageBlockSectionHeading.CONSTRUCTOR: {
        TdApi.PageBlockSectionHeading heading = (TdApi.PageBlockSectionHeading) block;
        if (heading.size <= 2) {
          TdApi.PageBlockHeader header = new TdApi.PageBlockHeader();
          header.header = heading.text;
          return header;
        }
        TdApi.PageBlockSubheader subheader = new TdApi.PageBlockSubheader();
        subheader.subheader = heading.text;
        return subheader;
      }
      case TdApi.PageBlockThinking.CONSTRUCTOR:
        return paragraph(((TdApi.PageBlockThinking) block).text);
      case TdApi.PageBlockMathematicalExpression.CONSTRUCTOR: {
        TdApi.PageBlockPreformatted preformatted = new TdApi.PageBlockPreformatted();
        preformatted.text = plain(((TdApi.PageBlockMathematicalExpression) block).expression);
        preformatted.language = "";
        return preformatted;
      }
      case TdApi.PageBlockExpandableBlockQuote.CONSTRUCTOR: {
        TdApi.PageBlockExpandableBlockQuote expandable = (TdApi.PageBlockExpandableBlockQuote) block;
        TdApi.PageBlockBlockQuote quote = new TdApi.PageBlockBlockQuote();
        quote.blocks = prepare(expandable.blocks);
        quote.credit = expandable.credit != null ? expandable.credit : plain("");
        return quote;
      }
      case TdApi.PageBlockDocument.CONSTRUCTOR: {
        TdApi.PageBlockDocument document = (TdApi.PageBlockDocument) block;
        List<TdApi.RichText> texts = new ArrayList<>();
        texts.add(new TdApi.RichTextBold(plain("📎 " + document.document.fileName)));
        if (document.caption != null) {
          texts.add(plain("\n"));
          texts.add(document.caption.text);
        }
        return paragraph(new TdApi.RichTexts(texts.toArray(new TdApi.RichText[0])));
      }
      case TdApi.PageBlockButtonRow.CONSTRUCTOR: {
        List<TdApi.RichText> texts = new ArrayList<>();
        for (TdApi.InlineButton button : ((TdApi.PageBlockButtonRow) block).buttons) {
          if (!texts.isEmpty()) {
            texts.add(plain("  |  "));
          }
          if (button.type.getConstructor() == TdApi.InlineKeyboardButtonTypeUrl.CONSTRUCTOR) {
            TdApi.RichTextUrl url = new TdApi.RichTextUrl();
            url.text = button.text;
            url.url = ((TdApi.InlineKeyboardButtonTypeUrl) button.type).url;
            texts.add(url);
          } else {
            texts.add(button.text);
          }
        }
        return paragraph(new TdApi.RichTexts(texts.toArray(new TdApi.RichText[0])));
      }
      case TdApi.PageBlockCover.CONSTRUCTOR:
      case TdApi.PageBlockTitle.CONSTRUCTOR:
      case TdApi.PageBlockSubtitle.CONSTRUCTOR:
      case TdApi.PageBlockAuthorDate.CONSTRUCTOR:
      case TdApi.PageBlockKicker.CONSTRUCTOR:
      case TdApi.PageBlockHeader.CONSTRUCTOR:
      case TdApi.PageBlockSubheader.CONSTRUCTOR:
      case TdApi.PageBlockParagraph.CONSTRUCTOR:
      case TdApi.PageBlockPreformatted.CONSTRUCTOR:
      case TdApi.PageBlockChatLink.CONSTRUCTOR:
      case TdApi.PageBlockFooter.CONSTRUCTOR:
      case TdApi.PageBlockBlockQuote.CONSTRUCTOR:
      case TdApi.PageBlockPullQuote.CONSTRUCTOR:
      case TdApi.PageBlockList.CONSTRUCTOR:
      case TdApi.PageBlockTable.CONSTRUCTOR:
      case TdApi.PageBlockDetails.CONSTRUCTOR:
      case TdApi.PageBlockDivider.CONSTRUCTOR:
      case TdApi.PageBlockAnimation.CONSTRUCTOR:
      case TdApi.PageBlockPhoto.CONSTRUCTOR:
      case TdApi.PageBlockMap.CONSTRUCTOR:
      case TdApi.PageBlockVideo.CONSTRUCTOR:
      case TdApi.PageBlockRelatedArticles.CONSTRUCTOR:
      case TdApi.PageBlockCollage.CONSTRUCTOR:
      case TdApi.PageBlockSlideshow.CONSTRUCTOR:
      case TdApi.PageBlockAudio.CONSTRUCTOR:
      case TdApi.PageBlockVoiceNote.CONSTRUCTOR:
      case TdApi.PageBlockAnchor.CONSTRUCTOR:
      case TdApi.PageBlockEmbedded.CONSTRUCTOR:
      case TdApi.PageBlockEmbeddedPost.CONSTRUCTOR:
        return (TdApi.PageBlock) copy(block);
      default:
        return paragraph(new TdApi.RichTextItalic(plain(Lang.getString(R.string.UnsupportedMessage))));
    }
  }

  private static TdApi.RichText plain (String text) {
    return new TdApi.RichTextPlain(text);
  }

  private static TdApi.PageBlockParagraph paragraph (TdApi.RichText text) {
    TdApi.PageBlockParagraph paragraph = new TdApi.PageBlockParagraph();
    paragraph.text = text;
    return paragraph;
  }

  // Copies blocks and their containers. Texts, photos and files are shared
  private static Object copy (Object object) {
    if (object instanceof TdApi.PageBlockListItem) {
      TdApi.PageBlockListItem item = (TdApi.PageBlockListItem) copyFields(object);
      if (item.hasCheckbox) {
        item.label = item.isChecked ? "☑" : "☐";
      }
      return item;
    }
    if (object instanceof TdApi.PageBlockCaption ||
      object instanceof TdApi.PageBlockRelatedArticle ||
      object instanceof TdApi.PageBlockTableCell ||
      object instanceof TdApi.PageBlock) {
      return copyFields(object);
    }
    if (object instanceof Object[]) {
      Object[] array = (Object[]) object;
      Object[] out = (Object[]) Array.newInstance(array.getClass().getComponentType(), array.length);
      for (int i = 0; i < array.length; i++) {
        out[i] = array[i] instanceof TdApi.PageBlock ? prepare((TdApi.PageBlock) array[i]) : copy(array[i]);
      }
      return out;
    }
    return object;
  }

  private static Object copyFields (Object object) {
    try {
      Object out = object.getClass().getConstructor().newInstance();
      // Empty cells of tables are meant to stay without a text
      boolean fillEmpty = !(object instanceof TdApi.PageBlockTableCell);
      for (Field field : object.getClass().getFields()) {
        if (Modifier.isStatic(field.getModifiers())) {
          continue;
        }
        Object value = field.get(object);
        if (value == null && fillEmpty) {
          if (field.getType() == TdApi.RichText.class) {
            value = plain("");
          } else if (field.getType() == TdApi.PageBlockCaption.class) {
            value = new TdApi.PageBlockCaption(plain(""), plain(""));
          }
        }
        if (value instanceof TdApi.PageBlock) {
          value = prepare((TdApi.PageBlock) value);
        } else if (value != null) {
          value = copy(value);
        }
        field.set(out, value);
      }
      return out;
    } catch (ReflectiveOperationException e) {
      throw new AssertionError(e);
    }
  }

  // Text shown in the chat

  public static TdApi.FormattedText toText (TdApi.RichMessage message) {
    StringBuilder out = new StringBuilder();
    List<TdApi.TextEntity> entities = new ArrayList<>();
    appendBlocks(prepare(message.blocks), out, entities);
    boolean cut = out.length() > PREVIEW_MAX_LENGTH;
    if (cut) {
      int end = PREVIEW_MAX_LENGTH;
      if (Character.isHighSurrogate(out.charAt(end - 1))) {
        end--;
      }
      out.setLength(end);
      out.append('…');
    }
    int length = out.length();
    List<TdApi.TextEntity> result = new ArrayList<>(entities.size() + 1);
    for (TdApi.TextEntity entity : entities) {
      int end = Math.min(entity.offset + entity.length, cut ? length - 1 : length);
      if (end > entity.offset) {
        entity.length = end - entity.offset;
        result.add(entity);
      }
    }
    return new TdApi.FormattedText(out.toString(), sort(result));
  }

  public static TdApi.FormattedText withOpenButton (TdApi.FormattedText text) {
    String label = Lang.getString(R.string.RichMessageOpen);
    String prefix = text.text.isEmpty() ? "" : text.text + "\n\n";
    List<TdApi.TextEntity> entities = new ArrayList<>();
    for (TdApi.TextEntity entity : text.entities) {
      entities.add(entity);
    }
    entities.add(new TdApi.TextEntity(prefix.length(), label.length(), new TdApi.TextEntityTypeTextUrl(OPEN_LINK)));
    entities.add(new TdApi.TextEntity(prefix.length(), label.length(), new TdApi.TextEntityTypeBold()));
    return new TdApi.FormattedText(prefix + label, sort(entities));
  }

  private static TdApi.TextEntity[] sort (List<TdApi.TextEntity> entities) {
    Collections.sort(entities, (a, b) -> a.offset != b.offset ? Integer.compare(a.offset, b.offset) : Integer.compare(b.length, a.length));
    return entities.toArray(new TdApi.TextEntity[0]);
  }

  private static void newBlock (StringBuilder out) {
    if (out.length() > 0) {
      out.append(out.charAt(out.length() - 1) == '\n' ? "\n" : "\n\n");
    }
  }

  private static void appendBlocks (TdApi.PageBlock[] blocks, StringBuilder out, List<TdApi.TextEntity> entities) {
    for (TdApi.PageBlock block : blocks) {
      if (out.length() > PREVIEW_MAX_LENGTH) {
        return;
      }
      appendBlock(block, out, entities);
    }
  }

  private static void appendParagraph (TdApi.RichText text, boolean bold, StringBuilder out, List<TdApi.TextEntity> entities) {
    if (text == null) {
      return;
    }
    StringBuilder b = new StringBuilder();
    List<TdApi.TextEntity> own = new ArrayList<>();
    appendText(text, b, own);
    if (b.toString().trim().isEmpty()) {
      return;
    }
    newBlock(out);
    int start = out.length();
    for (TdApi.TextEntity entity : own) {
      entity.offset += start;
      entities.add(entity);
    }
    out.append(b);
    if (bold) {
      entities.add(new TdApi.TextEntity(start, b.length(), new TdApi.TextEntityTypeBold()));
    }
  }

  private static void appendBlock (TdApi.PageBlock block, StringBuilder out, List<TdApi.TextEntity> entities) {
    switch (block.getConstructor()) {
      case TdApi.PageBlockTitle.CONSTRUCTOR:
        appendParagraph(((TdApi.PageBlockTitle) block).title, true, out, entities);
        break;
      case TdApi.PageBlockSubtitle.CONSTRUCTOR:
        appendParagraph(((TdApi.PageBlockSubtitle) block).subtitle, false, out, entities);
        break;
      case TdApi.PageBlockHeader.CONSTRUCTOR:
        appendParagraph(((TdApi.PageBlockHeader) block).header, true, out, entities);
        break;
      case TdApi.PageBlockSubheader.CONSTRUCTOR:
        appendParagraph(((TdApi.PageBlockSubheader) block).subheader, true, out, entities);
        break;
      case TdApi.PageBlockKicker.CONSTRUCTOR:
        appendParagraph(((TdApi.PageBlockKicker) block).kicker, true, out, entities);
        break;
      case TdApi.PageBlockParagraph.CONSTRUCTOR:
        appendParagraph(((TdApi.PageBlockParagraph) block).text, false, out, entities);
        break;
      case TdApi.PageBlockPreformatted.CONSTRUCTOR:
        appendParagraph(((TdApi.PageBlockPreformatted) block).text, false, out, entities);
        break;
      case TdApi.PageBlockFooter.CONSTRUCTOR:
        appendParagraph(((TdApi.PageBlockFooter) block).footer, false, out, entities);
        break;
      case TdApi.PageBlockPullQuote.CONSTRUCTOR:
        appendParagraph(((TdApi.PageBlockPullQuote) block).text, false, out, entities);
        break;
      case TdApi.PageBlockBlockQuote.CONSTRUCTOR:
        appendBlocks(((TdApi.PageBlockBlockQuote) block).blocks, out, entities);
        break;
      case TdApi.PageBlockDetails.CONSTRUCTOR:
        appendParagraph(((TdApi.PageBlockDetails) block).header, true, out, entities);
        break;
      case TdApi.PageBlockCover.CONSTRUCTOR:
        appendBlock(((TdApi.PageBlockCover) block).cover, out, entities);
        break;
      case TdApi.PageBlockList.CONSTRUCTOR:
        for (TdApi.PageBlockListItem item : ((TdApi.PageBlockList) block).items) {
          StringBuilder b = new StringBuilder();
          List<TdApi.TextEntity> own = new ArrayList<>();
          appendBlocks(item.blocks, b, own);
          if (out.length() > 0) {
            out.append('\n');
          }
          out.append(item.label == null || item.label.isEmpty() ? "•" : item.label).append(' ');
          for (TdApi.TextEntity entity : own) {
            entity.offset += out.length();
            entities.add(entity);
          }
          out.append(b);
        }
        break;
      case TdApi.PageBlockPhoto.CONSTRUCTOR:
        appendCaption(((TdApi.PageBlockPhoto) block).caption, out, entities);
        break;
      case TdApi.PageBlockVideo.CONSTRUCTOR:
        appendCaption(((TdApi.PageBlockVideo) block).caption, out, entities);
        break;
      case TdApi.PageBlockAnimation.CONSTRUCTOR:
        appendCaption(((TdApi.PageBlockAnimation) block).caption, out, entities);
        break;
      case TdApi.PageBlockAudio.CONSTRUCTOR:
        appendCaption(((TdApi.PageBlockAudio) block).caption, out, entities);
        break;
      case TdApi.PageBlockCollage.CONSTRUCTOR:
        appendCaption(((TdApi.PageBlockCollage) block).caption, out, entities);
        break;
      case TdApi.PageBlockSlideshow.CONSTRUCTOR:
        appendCaption(((TdApi.PageBlockSlideshow) block).caption, out, entities);
        break;
    }
  }

  private static void appendCaption (TdApi.PageBlockCaption caption, StringBuilder out, List<TdApi.TextEntity> entities) {
    if (caption != null) {
      appendParagraph(caption.text, false, out, entities);
    }
  }

  private static void appendText (TdApi.RichText text, StringBuilder out, List<TdApi.TextEntity> entities) {
    final int start = out.length();
    TdApi.TextEntityType type = null;
    switch (text.getConstructor()) {
      case TdApi.RichTextPlain.CONSTRUCTOR:
        out.append(((TdApi.RichTextPlain) text).text);
        return;
      case TdApi.RichTexts.CONSTRUCTOR:
        for (TdApi.RichText child : ((TdApi.RichTexts) text).texts) {
          appendText(child, out, entities);
        }
        return;
      case TdApi.RichTextCustomEmoji.CONSTRUCTOR:
        out.append(((TdApi.RichTextCustomEmoji) text).alternativeText);
        return;
      case TdApi.RichTextMathematicalExpression.CONSTRUCTOR:
        out.append(((TdApi.RichTextMathematicalExpression) text).expression);
        return;
      case TdApi.RichTextButton.CONSTRUCTOR:
        appendText(((TdApi.RichTextButton) text).button.text, out, entities);
        return;
      case TdApi.RichTextBold.CONSTRUCTOR:
        type = new TdApi.TextEntityTypeBold();
        break;
      case TdApi.RichTextItalic.CONSTRUCTOR:
        type = new TdApi.TextEntityTypeItalic();
        break;
      case TdApi.RichTextUnderline.CONSTRUCTOR:
        type = new TdApi.TextEntityTypeUnderline();
        break;
      case TdApi.RichTextStrikethrough.CONSTRUCTOR:
        type = new TdApi.TextEntityTypeStrikethrough();
        break;
      case TdApi.RichTextSpoiler.CONSTRUCTOR:
        type = new TdApi.TextEntityTypeSpoiler();
        break;
      case TdApi.RichTextFixed.CONSTRUCTOR:
        type = new TdApi.TextEntityTypeCode();
        break;
      case TdApi.RichTextUrl.CONSTRUCTOR:
        type = new TdApi.TextEntityTypeTextUrl(((TdApi.RichTextUrl) text).url);
        break;
    }
    // Every other kind of text keeps its content in the "text" field
    try {
      Object child = text.getClass().getField("text").get(text);
      if (child instanceof TdApi.RichText) {
        appendText((TdApi.RichText) child, out, entities);
      }
    } catch (NoSuchFieldException ignored) {
      // Anchors and icons have no text
    } catch (IllegalAccessException e) {
      throw new AssertionError(e);
    }
    if (type != null && out.length() > start) {
      entities.add(new TdApi.TextEntity(start, out.length() - start, type));
    }
  }
}
