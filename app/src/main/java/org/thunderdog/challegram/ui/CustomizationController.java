package org.thunderdog.challegram.ui;

import android.content.Context;
import android.view.View;
import android.widget.Toast;

import org.thunderdog.challegram.R;
import org.thunderdog.challegram.component.base.SettingView;
import org.thunderdog.challegram.core.Lang;
import org.thunderdog.challegram.security.ApiCredentials;
import org.thunderdog.challegram.telegram.Tdlib;
import org.thunderdog.challegram.tool.UI;
import org.thunderdog.challegram.util.JalaliCalendar;
import org.thunderdog.challegram.v.CustomRecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Settings of the additions of this fork */
public class CustomizationController extends RecyclerViewController<Void> implements View.OnClickListener {
  private SettingsAdapter adapter;

  public CustomizationController (Context context, Tdlib tdlib) {
    super(context, tdlib);
  }

  @Override
  public int getId () {
    return R.id.controller_customization;
  }

  @Override
  public CharSequence getName () {
    return Lang.getString(R.string.Customization);
  }

  @Override
  protected void onCreateView (Context context, CustomRecyclerView recyclerView) {
    adapter = new SettingsAdapter(this) {
      @Override
      protected void setValuedSetting (ListItem item, SettingView view, boolean isUpdate) {
        if (item.getId() == R.id.btn_calendarType) {
          view.setData(Lang.getString(JalaliCalendar.isEnabled() ? R.string.CalendarJalali : R.string.CalendarGregorian));
        }
      }
    };
    List<ListItem> items = new ArrayList<>();
    items.add(new ListItem(ListItem.TYPE_SHADOW_TOP));
    items.add(new ListItem(ListItem.TYPE_SETTING, R.id.btn_chatCustomization, R.drawable.baseline_forum_24, R.string.CustomizationChats));
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
      items.add(new ListItem(ListItem.TYPE_SEPARATOR));
      items.add(new ListItem(ListItem.TYPE_VALUED_SETTING_COMPACT, R.id.btn_calendarType, R.drawable.baseline_date_range_24, R.string.CalendarType));
    }
    if (ApiCredentials.isStored(context)) {
      items.add(new ListItem(ListItem.TYPE_SEPARATOR));
      items.add(new ListItem(ListItem.TYPE_SETTING, R.id.btn_removeApiCredentials, R.drawable.baseline_delete_24, R.string.ApiCredentialsRemove));
    }
    items.add(new ListItem(ListItem.TYPE_SHADOW_BOTTOM));
    adapter.setItems(items, false);
    recyclerView.setAdapter(adapter);
  }

  @Override
  public void onClick (View v) {
    final int viewId = v.getId();
    if (viewId == R.id.btn_chatCustomization) {
      navigateTo(new ChatCustomizationController(context, tdlib));
    } else if (viewId == R.id.btn_calendarType) {
      showOptions(Lang.getString(R.string.CalendarType), new int[] {R.id.btn_calendarJalali, R.id.btn_calendarGregorian}, new String[] {Lang.getString(R.string.CalendarJalali), Lang.getString(R.string.CalendarGregorian)}, null, null, (itemView, id) -> {
        JalaliCalendar.setEnabled(id == R.id.btn_calendarJalali);
        Lang.clearDateFormats();
        adapter.updateValuedSettingById(R.id.btn_calendarType);
        UI.showToast(R.string.CalendarChanged, Toast.LENGTH_LONG);
        return true;
      });
    } else if (viewId == R.id.btn_removeApiCredentials) {
      showConfirm(Lang.getString(R.string.ApiCredentialsRemoveConfirm), Lang.getString(R.string.ApiCredentialsRemove), () -> {
        ApiCredentials.delete(context);
        UI.showToast(R.string.ApiCredentialsRemoved, Toast.LENGTH_LONG);
      });
    }
  }
}
