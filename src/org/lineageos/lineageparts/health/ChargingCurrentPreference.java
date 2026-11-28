/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.lineageparts.health;

import android.content.ContentResolver;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;

import androidx.preference.PreferenceViewHolder;

import com.android.settingslib.widget.SliderPreference;

import com.google.android.material.slider.LabelFormatter;
import com.google.android.material.slider.Slider;

import lineageos.providers.LineageSettings;

import org.lineageos.lineageparts.R;

public class ChargingCurrentPreference extends SliderPreference
        implements Slider.OnSliderTouchListener {
    private static final String TAG = ChargingCurrentPreference.class.getSimpleName();

    private static final float STEP = 0.5f;

    private Slider mSlider;
    private TextView mValue;

    private final ContentResolver mContentResolver;

    // Device maximum, in amperes, aligned to the slider step
    private final float mMaxAmps;

    public ChargingCurrentPreference(final Context context, final AttributeSet attrs) {
        super(context, attrs);

        mContentResolver = context.getContentResolver();
        int maxMilliAmps = context.getResources().getInteger(
                R.integer.config_chargingCurrentLimitMaxMilliAmps);
        mMaxAmps = Math.round((maxMilliAmps / 1000f) / STEP) * STEP;
    }

    public boolean isAvailable() {
        return mMaxAmps > 0f;
    }

    @Override
    public void onBindViewHolder(final PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        mValue = (TextView) holder.findViewById(android.R.id.summary);
        mValue.setVisibility(View.VISIBLE);

        mSlider = (Slider) holder.findViewById(R.id.slider);
        mSlider.addOnSliderTouchListener(this);
        mSlider.setLabelBehavior(LabelFormatter.LABEL_FLOATING);
        mSlider.setStepSize(STEP);
        mSlider.setTickVisible(false);
        mSlider.setValueFrom(0f);
        mSlider.setValueTo(mMaxAmps);

        float curr = alignToStep(getSettingAmps());
        mSlider.setValue(curr);
        updateValue(curr);
    }

    @Override
    public void onStartTrackingTouch(final Slider slider) {
    }

    @Override
    public void onStopTrackingTouch(final Slider slider) {
        final float amps = slider.getValue();
        setSettingAmps(amps);
        updateValue(amps);
    }

    public void setValue(final float amps) {
        final float v = alignToStep(amps);
        if (mSlider != null) {
            mSlider.setValue(v);
        }
        updateValue(v);
    }

    // Stored value is microamperes; UI works in amperes
    public float getSettingAmps() {
        int ua = LineageSettings.System.getInt(mContentResolver,
                LineageSettings.System.CHARGING_CURRENT_LIMIT, 0);
        return ua / 1000000f;
    }

    private void setSettingAmps(final float amps) {
        int ua = Math.round(amps * 1000000f);
        LineageSettings.System.putInt(mContentResolver,
                LineageSettings.System.CHARGING_CURRENT_LIMIT, ua);
    }

    private float alignToStep(final float amps) {
        float v = Math.round(amps / STEP) * STEP;
        if (v < 0f) {
            v = 0f;
        }
        if (v > mMaxAmps) {
            v = mMaxAmps;
        }
        return v;
    }

    private void updateValue(final float amps) {
        if (mValue == null) {
            return;
        }
        if (amps <= 0f) {
            mValue.setText(getContext().getString(
                    R.string.charging_current_limit_off_summary));
        } else {
            mValue.setText(getContext().getString(
                    R.string.charging_current_limit_summary, amps));
        }
    }
}
