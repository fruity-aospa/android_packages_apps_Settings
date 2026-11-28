/*
 * Copyright (C) 2026 Paranoid Android
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.applications;

import android.app.ActivityManager;
import android.content.Context;
import android.provider.Settings;

import com.android.settings.R;
import com.android.settings.core.TogglePreferenceController;

/** Controls Settings.Secure.SPOOF_PHOTOS and restarts Google Photos when toggled. */
public class SpoofPhotosPreferenceController extends TogglePreferenceController {

    private static final String PACKAGE_PHOTOS = "com.google.android.apps.photos";

    public SpoofPhotosPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public boolean isChecked() {
        return Settings.Secure.getInt(mContext.getContentResolver(),
                Settings.Secure.SPOOF_PHOTOS, 1) == 1;
    }

    @Override
    public boolean setChecked(boolean isChecked) {
        final boolean updated = Settings.Secure.putInt(mContext.getContentResolver(),
                Settings.Secure.SPOOF_PHOTOS, isChecked ? 1 : 0);
        if (updated) {
            final ActivityManager am = mContext.getSystemService(ActivityManager.class);
            if (am != null) {
                try {
                    am.forceStopPackage(PACKAGE_PHOTOS);
                } catch (Exception ignored) {
                }
            }
        }
        return updated;
    }

    @Override
    public int getSliceHighlightMenuRes() {
        return R.string.menu_key_apps;
    }
}
