package com.example.lms.featureflags.service;

import java.util.function.Supplier;

public interface FeatureFlagsService {

    boolean isEnabled(String key);

    default void ifEnabledOrElse(
            String key,
            Runnable enabledAction,
            Runnable disabledAction
    ) {
        if (isEnabled(key)) {
            enabledAction.run();
        } else {
            disabledAction.run();
        }
    }

    default <T> T ifEnabledOrElse(
            String key,
            Supplier<T> enabledAction,
            Supplier<T> disabledAction
    ) {
        return isEnabled(key) ? enabledAction.get() : disabledAction.get();
    }
}