package org.thunderdog.challegram.ui;

import android.content.Context;
import android.content.res.Configuration;
import android.view.View;

import org.thunderdog.challegram.R;
import org.thunderdog.challegram.component.base.SettingView;
import org.thunderdog.challegram.core.Lang;
import org.thunderdog.challegram.custom.ComposerAction;
import org.thunderdog.challegram.custom.CustomPrefs;
import org.thunderdog.challegram.telegram.Tdlib;
import org.thunderdog.challegram.theme.ThemeId;
import org.thunderdog.challegram.theme.ThemeManager;
import org.thunderdog.challegram.unsorted.Settings;
import org.thunderdog.challegram.v.CustomRecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Color theme and message input, in the manner of the chat settings of MonoGram */
public class ChatCustomizationController extends RecyclerViewController<Void> implements View.OnClickListener {
  private static final int[] ACCENT_NAMES = {R.string.AccentDefault, R.string.AccentMonogram, R.string.AccentSakura, R.string.AccentOcean, R.string.AccentForest};
  private static final int[] INPUT_NAMES = {R.string.InputStyleClassic, R.string.InputStyleMaterial, R.string.InputStyleIos};

  private SettingsAdapter adapter;

  public ChatCustomizationController (Context context, Tdlib tdlib) {
    super(context, tdlib);
  }

  @Override
  public int getId () {
    return R.id.controller_chatCustomization;
  }

  @Override
  public CharSequence getName () {
    return Lang.getString(R.string.CustomizationChats);
  }

  @Override
  protected void onCreateView (Context context, CustomRecyclerView recyclerView) {
    adapter = new SettingsAdapter(this) {
      @Override
      protected void setValuedSetting (ListItem item, SettingView view, boolean isUpdate) {
        final int itemId = item.getId();
        if (itemId == R.id.btn_colorTheme) {
          view.setData(Lang.getString(colorThemeName()));
        } else if (itemId == R.id.btn_accentColor) {
          view.setData(Lang.getString(ACCENT_NAMES[clamp(CustomPrefs.accent(), ACCENT_NAMES.length)]));
        } else if (itemId == R.id.btn_inputStyle) {
          view.setData(Lang.getString(INPUT_NAMES[clamp(CustomPrefs.inputStyle(), INPUT_NAMES.length)]));
        } else if (itemId == R.id.btn_inputLeft) {
          view.setData(Lang.getString(ComposerAction.nameRes(CustomPrefs.leftAction())));
        } else if (itemId == R.id.btn_inputRight) {
          view.setData(Lang.getString(ComposerAction.nameRes(CustomPrefs.rightAction())));
        } else if (itemId == R.id.btn_dynamicColor) {
          view.getToggler().setRadioEnabled(CustomPrefs.dynamicColor(), isUpdate);
        } else if (itemId == R.id.btn_sendByEnter) {
          view.getToggler().setRadioEnabled(Settings.instance().needSendByEnter(), isUpdate);
        } else if (itemId == R.id.btn_fixLinkPreviews) {
          view.getToggler().setRadioEnabled(CustomPrefs.fixLinkPreviews(), isUpdate);
        }
      }
    };

    List<ListItem> items = new ArrayList<>();
    items.add(new ListItem(ListItem.TYPE_HEADER, 0, 0, R.string.CustomizationColorTheme));
    items.add(new ListItem(ListItem.TYPE_SHADOW_TOP));
    items.add(new ListItem(ListItem.TYPE_VALUED_SETTING_COMPACT, R.id.btn_colorTheme, 0, R.string.CustomizationColorTheme));
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
      items.add(new ListItem(ListItem.TYPE_SEPARATOR_FULL));
      items.add(new ListItem(ListItem.TYPE_RADIO_SETTING, R.id.btn_dynamicColor, 0, R.string.DynamicColor));
    }
    items.add(new ListItem(ListItem.TYPE_SEPARATOR_FULL));
    items.add(new ListItem(ListItem.TYPE_VALUED_SETTING_COMPACT, R.id.btn_accentColor, 0, R.string.AccentColor));
    items.add(new ListItem(ListItem.TYPE_SHADOW_BOTTOM));
    items.add(new ListItem(ListItem.TYPE_DESCRIPTION, 0, 0, R.string.AccentColorInfo));

    items.add(new ListItem(ListItem.TYPE_HEADER, 0, 0, R.string.CustomizationInputBar));
    items.add(new ListItem(ListItem.TYPE_SHADOW_TOP));
    items.add(new ListItem(ListItem.TYPE_VALUED_SETTING_COMPACT, R.id.btn_inputStyle, 0, R.string.InputStyle));
    items.add(new ListItem(ListItem.TYPE_SEPARATOR_FULL));
    items.add(new ListItem(ListItem.TYPE_VALUED_SETTING_COMPACT, R.id.btn_inputLeft, 0, R.string.InputLeftButton));
    items.add(new ListItem(ListItem.TYPE_SEPARATOR_FULL));
    items.add(new ListItem(ListItem.TYPE_VALUED_SETTING_COMPACT, R.id.btn_inputRight, 0, R.string.InputRightButton));
    items.add(new ListItem(ListItem.TYPE_SEPARATOR_FULL));
    items.add(new ListItem(ListItem.TYPE_RADIO_SETTING, R.id.btn_sendByEnter, 0, R.string.SendByEnter));
    items.add(new ListItem(ListItem.TYPE_SEPARATOR_FULL));
    items.add(new ListItem(ListItem.TYPE_RADIO_SETTING, R.id.btn_fixLinkPreviews, 0, R.string.FixLinkPreviews));
    items.add(new ListItem(ListItem.TYPE_SHADOW_BOTTOM));
    items.add(new ListItem(ListItem.TYPE_DESCRIPTION, 0, 0, R.string.FixLinkPreviewsInfo));

    adapter.setItems(items, false);
    recyclerView.setAdapter(adapter);
  }

  private static int clamp (int value, int length) {
    return value >= 0 && value < length ? value : 0;
  }

  private static int colorThemeName () {
    final int themeId = ThemeManager.instance().currentTheme(false).getId();
    if (themeId != ThemeId.MATERIAL_LIGHT && themeId != ThemeId.MATERIAL_DARK) {
      return R.string.ColorThemeOther;
    }
    if (Settings.instance().getNightMode() == Settings.NIGHT_MODE_SYSTEM) {
      return R.string.ColorThemeSystem;
    }
    return themeId == ThemeId.MATERIAL_DARK ? R.string.ColorThemeDark : R.string.ColorThemeLight;
  }

  @Override
  public void onClick (View v) {
    final int viewId = v.getId();
    if (viewId == R.id.btn_colorTheme) {
      showOptions(Lang.getString(R.string.CustomizationColorTheme), new int[] {R.id.btn_colorThemeSystem, R.id.btn_colorThemeLight, R.id.btn_colorThemeDark}, new String[] {Lang.getString(R.string.ColorThemeSystem), Lang.getString(R.string.ColorThemeLight), Lang.getString(R.string.ColorThemeDark)}, null, null, (itemView, id) -> {
        setColorTheme(id);
        adapter.updateValuedSettingById(R.id.btn_colorTheme);
        return true;
      });
    } else if (viewId == R.id.btn_accentColor) {
      chooseValue(R.string.AccentColor, ACCENT_NAMES, value -> {
        CustomPrefs.setAccent(value);
        if (value != CustomPrefs.ACCENT_DEFAULT) {
          // A chosen accent wins over the colors of the wallpaper
          CustomPrefs.setDynamicColor(false);
          adapter.updateValuedSettingById(R.id.btn_dynamicColor);
        }
        ThemeManager.instance().notifyColorsChanged();
        adapter.updateValuedSettingById(R.id.btn_accentColor);
      });
    } else if (viewId == R.id.btn_dynamicColor) {
      CustomPrefs.setDynamicColor(adapter.toggleView(v));
      ThemeManager.instance().notifyColorsChanged();
    } else if (viewId == R.id.btn_inputStyle) {
      chooseValue(R.string.InputStyle, INPUT_NAMES, value -> {
        CustomPrefs.setInputStyle(value);
        adapter.updateValuedSettingById(R.id.btn_inputStyle);
      });
    } else if (viewId == R.id.btn_inputLeft) {
      final int[] names = actionNames();
      // The left button is always there, so "Nothing" is not offered
      chooseValue(R.string.InputLeftButton, java.util.Arrays.copyOfRange(names, ComposerAction.EMOJI, names.length), value -> {
        CustomPrefs.setLeftAction(value + ComposerAction.EMOJI);
        adapter.updateValuedSettingById(R.id.btn_inputLeft);
      });
    } else if (viewId == R.id.btn_inputRight) {
      chooseValue(R.string.InputRightButton, actionNames(), value -> {
        CustomPrefs.setRightAction(value);
        adapter.updateValuedSettingById(R.id.btn_inputRight);
      });
    } else if (viewId == R.id.btn_sendByEnter) {
      Settings.instance().setNeedSendByEnter(adapter.toggleView(v));
    } else if (viewId == R.id.btn_fixLinkPreviews) {
      CustomPrefs.setFixLinkPreviews(adapter.toggleView(v));
    }
  }

  private static int[] actionNames () {
    int[] names = new int[ComposerAction.COUNT];
    for (int i = 0; i < names.length; i++) {
      names[i] = ComposerAction.nameRes(i);
    }
    return names;
  }

  private interface ValueListener {
    void onValue (int value);
  }

  private void chooseValue (int titleRes, int[] nameResources, ValueListener listener) {
    final int[] allIds = {R.id.btn_choice0, R.id.btn_choice1, R.id.btn_choice2, R.id.btn_choice3, R.id.btn_choice4, R.id.btn_choice5, R.id.btn_choice6, R.id.btn_choice7};
    final int[] ids = new int[nameResources.length];
    final String[] titles = new String[nameResources.length];
    for (int i = 0; i < ids.length; i++) {
      ids[i] = allIds[i];
      titles[i] = Lang.getString(nameResources[i]);
    }
    showOptions(Lang.getString(titleRes), ids, titles, null, null, (itemView, id) -> {
      for (int i = 0; i < ids.length; i++) {
        if (ids[i] == id) {
          listener.onValue(i);
        }
      }
      return true;
    });
  }

  private void setColorTheme (int choice) {
    final boolean isSystem = choice == R.id.btn_colorThemeSystem;
    final boolean dark = isSystem ?
      (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES :
      choice == R.id.btn_colorThemeDark;
    final int target = dark ? ThemeId.MATERIAL_DARK : ThemeId.MATERIAL_LIGHT;

    Settings.instance().setAutoNightMode(Settings.NIGHT_MODE_NONE);
    // Remember the other Material theme first, for the system to switch to it
    tdlib.settings().setGlobalTheme(dark ? ThemeId.MATERIAL_LIGHT : ThemeId.MATERIAL_DARK);
    if (!ThemeManager.instance().changeGlobalTheme(tdlib, ThemeManager.instance().getTheme(target), true, null)) {
      tdlib.settings().setGlobalTheme(target); // it is already shown
    }
    if (isSystem) {
      Settings.instance().setAutoNightMode(Settings.NIGHT_MODE_SYSTEM);
    }
  }
}
