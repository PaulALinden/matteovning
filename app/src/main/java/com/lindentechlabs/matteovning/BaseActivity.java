package com.lindentechlabs.matteovning;

import android.app.Activity;
import android.os.Bundle;

/** Gemensam bas: rutat-papper-bakgrund för alla skärmar. */
abstract class BaseActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new GridPaperDrawable(this));
    }
}
