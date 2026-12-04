/*
 * Copyright (C) 2026 Paranoid Android
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.development;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;

/** Allows screenshots and screen recording of apps that block them. */
public class DisableSecureWindowsPreferenceController
        extends SecureSettingSwitchPreferenceController {

    public DisableSecureWindowsPreferenceController(Context context) {
        super(context, Settings.Secure.DISABLE_SECURE_WINDOWS);
    }

    @Override
    public boolean isAvailable() {
        // WindowManagerService ignores the setting on user builds.
        return Build.IS_DEBUGGABLE;
    }

    @Override
    public String getPreferenceKey() {
        return Settings.Secure.DISABLE_SECURE_WINDOWS;
    }
}
