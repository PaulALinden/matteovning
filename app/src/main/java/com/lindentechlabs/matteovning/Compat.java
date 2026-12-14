package com.lindentechlabs.matteovning;

import android.content.Intent;
import android.os.Bundle;
import java.io.Serializable;

/** Små hjälpmetoder som döljer API-skillnader mellan Android-versioner. */
final class Compat {
    private Compat() {}

    @SuppressWarnings({"deprecation", "unchecked"})
    static <T extends Serializable> T serializable(Intent intent, String key) {
        return (T) intent.getSerializableExtra(key);
    }

    @SuppressWarnings({"deprecation", "unchecked"})
    static <T extends Serializable> T serializable(Bundle bundle, String key) {
        return (T) bundle.getSerializable(key);
    }
}
