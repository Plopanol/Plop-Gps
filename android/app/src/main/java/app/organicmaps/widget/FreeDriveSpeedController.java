package app.organicmaps.widget;

import android.location.Location;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import app.organicmaps.R;
import app.organicmaps.sdk.Framework;
import app.organicmaps.sdk.util.StringUtils;
import app.organicmaps.sdk.widgets.speedlimit.Mode;
import app.organicmaps.sdk.widgets.speedlimit.SpeedLimitView;
import app.organicmaps.util.ThemeUtils;
import app.organicmaps.util.UiUtils;
import app.organicmaps.util.WindowInsetUtils;

/// Shows the current speed in a panel styled like the navigation one, and the road speed limit
/// at the top end, when not navigating.
public class FreeDriveSpeedController
{
  @NonNull
  private final View mFrame;
  @NonNull
  private final View mSpeedContainer;
  @NonNull
  private final TextView mSpeedValue;
  @NonNull
  private final TextView mSpeedUnits;
  @NonNull
  private final SpeedLimitView mSpeedLimit;

  public FreeDriveSpeedController(@NonNull View root)
  {
    mFrame = root.findViewById(R.id.free_drive_panel);
    mSpeedContainer = mFrame.findViewById(R.id.free_drive_speed_container);
    mSpeedValue = mFrame.findViewById(R.id.free_drive_speed_value);
    mSpeedUnits = mFrame.findViewById(R.id.free_drive_speed_units);
    mSpeedLimit = root.findViewById(R.id.free_drive_speed_limit);

    final int endMargin = root.getResources().getDimensionPixelSize(R.dimen.nav_menu_end_margin);
    ViewCompat.setOnApplyWindowInsetsListener(mFrame, WindowInsetUtils.endMarginListener(endMargin));

    // Below the track recording status button, which sits in the top end corner.
    final int padding = root.getResources().getDimensionPixelSize(R.dimen.nav_frame_padding);
    final int topOffset = root.getResources().getDimensionPixelSize(R.dimen.map_button_size) + 2 * padding;
    ViewCompat.setOnApplyWindowInsetsListener(mSpeedLimit, (v, windowInsets) -> {
      final Insets insets =
          windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
      final boolean isRtl = v.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
      final ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
      lp.topMargin = insets.top + topOffset;
      lp.setMarginEnd((isRtl ? insets.left : insets.right) + padding);
      v.setLayoutParams(lp);
      return windowInsets;
    });
  }

  public void update(@NonNull Location location)
  {
    UiUtils.show(mFrame);

    final float speed = location.hasSpeed() ? location.getSpeed() : 0;
    final Pair<String, String> speedAndUnits = StringUtils.nativeFormatSpeedAndUnits(speed);
    mSpeedValue.setText(speedAndUnits.first);
    mSpeedUnits.setText(speedAndUnits.second);

    final double speedLimitMps = Framework.nativeGetFreeDriveSpeedLimitMps();
    final boolean exceeded = speedLimitMps > 0 && speed > speedLimitMps;
    final int textColor = exceeded ? ContextCompat.getColor(mFrame.getContext(), R.color.white_primary)
                                   : ThemeUtils.getColor(mFrame.getContext(), android.R.attr.textColorPrimary);
    mSpeedValue.setTextColor(textColor);
    mSpeedUnits.setTextColor(textColor);
    mSpeedContainer.setActivated(exceeded);

    if (speedLimitMps > 0)
    {
      mSpeedLimit.setSpeedLimit(StringUtils.nativeFormatSpeed(speedLimitMps));
      mSpeedLimit.setMode(exceeded ? Mode.Alert : Mode.Normal);
      UiUtils.show(mSpeedLimit);
    }
    else
      UiUtils.hide(mSpeedLimit);
  }

  public void hide()
  {
    UiUtils.hide(mFrame, mSpeedLimit);
  }
}
