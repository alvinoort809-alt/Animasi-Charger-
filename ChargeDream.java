package com.techcharge.app;

import android.service.dreams.DreamService;

public class ChargeDream extends DreamService {
    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setFullscreen(true);
        setInteractive(false);
        setContentView(Web.create(this, new Web.Bridge(this), true));
    }
}
