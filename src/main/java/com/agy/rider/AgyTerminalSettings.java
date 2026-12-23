package com.agy.rider;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@State(
        name = "AgyTerminalSettings",
        storages = @Storage("AgyTerminalSettings.xml")
)
public final class AgyTerminalSettings implements PersistentStateComponent<AgyTerminalSettings.State> {

    public static final class State {
        public String wtPath = "";
        public String pwshPath = "";
        public String wtProfile = "";
        public String agyCommand = "agy";
        public boolean openInNewTab = false;
        public boolean keepShellOpen = true;
    }

    private State state = new State();

    public static @NotNull AgyTerminalSettings getInstance() {
        return ApplicationManager.getApplication().getService(AgyTerminalSettings.class);
    }

    @Override
    public @NotNull State getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull State state) {
        this.state = state;
    }
}
