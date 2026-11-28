/*
 * SPDX-FileCopyrightText: 2026 Paranoid Android
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.system

import android.app.settings.SettingsEnums
import android.content.Context
import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.SwitchPreferenceCompat
import com.android.settings.R
import com.android.settings.dashboard.DashboardFragment
import com.android.settings.search.BaseSearchIndexProvider
import com.android.settings.system.ShadePanelsPreferenceController.Companion.isDualShadeAvailable
import com.android.settings.system.ShadePanelsPreferenceController.Companion.isDualShadeEnabled
import com.android.settings.system.ShadePanelsPreferenceController.Companion.setDualShadeEnabled
import com.android.settingslib.search.SearchIndexable
import com.android.settingslib.widget.SliderPreference

@SearchIndexable
class QuickSettingsStyleFragment : DashboardFragment(), Preference.OnPreferenceChangeListener {

    private var brightnessVisibilityPref: ListPreference? = null
    private var brightnessRoundPref: SwitchPreferenceCompat? = null
    private var brightnessBottomPref: SwitchPreferenceCompat? = null
    private var autoBrightnessButtonPref: SwitchPreferenceCompat? = null
    private var dualShadePref: SwitchPreferenceCompat? = null
    private var circularTilesPref: SwitchPreferenceCompat? = null
    private var circularSizePref: SliderPreference? = null
    private var accentFillPref: SwitchPreferenceCompat? = null
    private var spacingHorizontalPref: SliderPreference? = null
    private var spacingVerticalPref: SliderPreference? = null

    override fun getMetricsCategory(): Int = SettingsEnums.PAGE_VISIBLE

    override fun getLogTag(): String = TAG

    override fun getPreferenceScreenResId(): Int = R.xml.aospa_quick_settings_style

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        super.onCreatePreferences(savedInstanceState, rootKey)

        brightnessVisibilityPref = findPreference(Settings.System.QS_SHOW_BRIGHTNESS)
        brightnessRoundPref = findPreference(Settings.System.QS_BRIGHTNESS_SLIDER_ROUND)
        brightnessBottomPref = findPreference(Settings.System.QS_BRIGHTNESS_POSITION_BOTTOM)
        autoBrightnessButtonPref = findPreference(Settings.System.QS_SHOW_AUTO_BRIGHTNESS_BUTTON)
        dualShadePref = findPreference(Settings.Secure.DUAL_SHADE)
        circularTilesPref = findPreference(Settings.System.QS_TILES_CIRCULAR)
        circularSizePref = findPreference(Settings.System.QS_TILES_CIRCULAR_SIZE)
        accentFillPref = findPreference(Settings.System.QS_TILE_ACCENT_FILL)
        spacingHorizontalPref = findPreference(Settings.System.QS_TILE_SPACING_H)
        spacingVerticalPref = findPreference(Settings.System.QS_TILE_SPACING_V)

        dualShadePref?.isVisible = isDualShadeAvailable(requireContext())

        listOf(
                brightnessVisibilityPref,
                brightnessRoundPref,
                brightnessBottomPref,
                autoBrightnessButtonPref,
                dualShadePref,
                circularTilesPref,
                circularSizePref,
                accentFillPref,
                spacingHorizontalPref,
                spacingVerticalPref,
            )
            .forEach { it?.onPreferenceChangeListener = this }

        syncFromSystemSettings()
    }

    override fun onResume() {
        super.onResume()
        syncFromSystemSettings()
    }

    private fun syncFromSystemSettings() {
        val resolver = requireContext().contentResolver
        val brightnessVis =
            Settings.System.getIntForUser(
                    resolver,
                    Settings.System.QS_SHOW_BRIGHTNESS,
                    1,
                    UserHandle.USER_CURRENT,
                )
                .coerceIn(0, 2)
        brightnessVisibilityPref?.value = brightnessVis.toString()
        updateBrightnessDependents(brightnessVis != 0)

        brightnessRoundPref?.isChecked =
            getSystemBool(Settings.System.QS_BRIGHTNESS_SLIDER_ROUND, false)
        brightnessBottomPref?.isChecked =
            getSystemBool(Settings.System.QS_BRIGHTNESS_POSITION_BOTTOM, false)
        autoBrightnessButtonPref?.isChecked =
            getSystemBool(Settings.System.QS_SHOW_AUTO_BRIGHTNESS_BUTTON, true)

        val circularEnabled = getSystemBool(Settings.System.QS_TILES_CIRCULAR, false)
        circularTilesPref?.isChecked = circularEnabled
        val circularSize =
            Settings.System.getIntForUser(
                    resolver,
                    Settings.System.QS_TILES_CIRCULAR_SIZE,
                    72,
                    UserHandle.USER_CURRENT,
                )
                .coerceIn(72, 80)
        circularSizePref?.apply {
            isEnabled = circularEnabled
            setValue(circularSize)
            summary = getString(R.string.qs_tile_size_dp_summary, circularSize)
        }

        accentFillPref?.isChecked = getSystemBool(Settings.System.QS_TILE_ACCENT_FILL, false)
        if (isDualShadeAvailable(requireContext())) {
            dualShadePref?.isChecked = resolver.isDualShadeEnabled()
        }

        syncSpacingSlider(spacingHorizontalPref, Settings.System.QS_TILE_SPACING_H)
        syncSpacingSlider(spacingVerticalPref, Settings.System.QS_TILE_SPACING_V)
    }

    private fun syncSpacingSlider(slider: SliderPreference?, key: String) {
        val raw =
            Settings.System.getIntForUser(
                requireContext().contentResolver,
                key,
                0,
                UserHandle.USER_CURRENT,
            )
        val displayVal = if (raw > 0) raw.coerceIn(4, 24) else 8
        slider?.apply {
            setValue(displayVal)
            summary =
                if (raw == 0) getString(R.string.qs_tile_spacing_default_summary)
                else getString(R.string.qs_tile_size_dp_summary, displayVal)
        }
    }

    private fun updateBrightnessDependents(visible: Boolean) {
        brightnessRoundPref?.isEnabled = visible
        brightnessBottomPref?.isEnabled = visible
        autoBrightnessButtonPref?.isEnabled = visible
    }

    private fun getSystemBool(key: String, default: Boolean): Boolean {
        return Settings.System.getIntForUser(
            requireContext().contentResolver,
            key,
            if (default) 1 else 0,
            UserHandle.USER_CURRENT,
        ) == 1
    }

    private fun putSystemInt(key: String, value: Int) {
        Settings.System.putIntForUser(
            requireContext().contentResolver,
            key,
            value,
            UserHandle.USER_CURRENT,
        )
    }

    override fun onPreferenceChange(preference: Preference, newValue: Any?): Boolean {
        when (preference.key) {
            Settings.Secure.DUAL_SHADE -> {
                val enabled = newValue as? Boolean ?: return false
                requireContext().contentResolver.setDualShadeEnabled(enabled)
            }
            Settings.System.QS_SHOW_BRIGHTNESS -> {
                val value = (newValue as? String)?.toIntOrNull()?.coerceIn(0, 2) ?: return false
                putSystemInt(Settings.System.QS_SHOW_BRIGHTNESS, value)
                updateBrightnessDependents(value != 0)
            }
            Settings.System.QS_BRIGHTNESS_SLIDER_ROUND,
            Settings.System.QS_BRIGHTNESS_POSITION_BOTTOM,
            Settings.System.QS_SHOW_AUTO_BRIGHTNESS_BUTTON,
            Settings.System.QS_TILE_ACCENT_FILL -> {
                val enabled = newValue as? Boolean ?: return false
                putSystemInt(preference.key, if (enabled) 1 else 0)
            }
            Settings.System.QS_TILES_CIRCULAR -> {
                val enabled = newValue as? Boolean ?: return false
                putSystemInt(Settings.System.QS_TILES_CIRCULAR, if (enabled) 1 else 0)
                circularSizePref?.isEnabled = enabled
            }
            Settings.System.QS_TILES_CIRCULAR_SIZE -> {
                val size = (newValue as? Int)?.coerceIn(72, 80) ?: return false
                putSystemInt(Settings.System.QS_TILES_CIRCULAR_SIZE, size)
                circularSizePref?.summary = getString(R.string.qs_tile_size_dp_summary, size)
            }
            Settings.System.QS_TILE_SPACING_H,
            Settings.System.QS_TILE_SPACING_V -> {
                val dp = (newValue as? Int)?.coerceIn(4, 24) ?: return false
                putSystemInt(preference.key, dp)
                preference.summary = getString(R.string.qs_tile_size_dp_summary, dp)
            }
            else -> return false
        }
        return true
    }

    companion object {
        private const val TAG = "QuickSettingsStyle"

        @JvmField
        val SEARCH_INDEX_DATA_PROVIDER: BaseSearchIndexProvider =
            object : BaseSearchIndexProvider(R.xml.aospa_quick_settings_style) {
                override fun isPageSearchEnabled(context: Context): Boolean = true

                override fun getNonIndexableKeys(context: Context): MutableList<String> {
                    val keys = super.getNonIndexableKeys(context)
                    if (!isDualShadeAvailable(context)) {
                        keys.add(Settings.Secure.DUAL_SHADE)
                    }
                    return keys
                }
            }
    }
}
