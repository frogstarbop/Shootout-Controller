package com.example.shootoutcontroller;

public class ShootoutNoTimerActivity extends ShootoutActivity {
    @Override
    protected int layoutId() { return R.layout.activity_shootout_no_timer; }

    @Override
    protected boolean isTimed() { return false; }
}
