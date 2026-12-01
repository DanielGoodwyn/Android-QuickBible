package com.quickbible.quickbible;

import android.app.Application;
import com.google.firebase.database.FirebaseDatabase;

public final class QuickBibleApplication extends Application {
    @Override public void onCreate() {
        super.onCreate();
        FirebaseDatabase.getInstance().setPersistenceEnabled(true);
    }
}
