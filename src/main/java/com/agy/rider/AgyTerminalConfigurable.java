package com.agy.rider;

import com.intellij.openapi.options.Configurable;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBTextField;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Objects;

public final class AgyTerminalConfigurable implements Configurable {

    private JPanel rootPanel;
    private JBTextField wtPathField;
    private JBTextField pwshPathField;
    private JBTextField wtProfileField;
    private JBTextField agyCommandField;
    private JBCheckBox openInNewTabCheckBox;
    private JBCheckBox keepShellOpenCheckBox;

    @Override
    public @Nls(capitalization = Nls.Capitalization.Title) String getDisplayName() {
        return "Agy Terminal";
    }

    @Override
    public @Nullable JComponent createComponent() {
        rootPanel = new JPanel(new GridBagLayout());

        wtPathField = new JBTextField();
        wtPathField.getEmptyText().setText("Auto-detect wt.exe");

        pwshPathField = new JBTextField();
        pwshPathField.getEmptyText().setText("Auto-detect pwsh.exe (PowerShell 7)");

        wtProfileField = new JBTextField();
        wtProfileField.getEmptyText().setText("Optional Windows Terminal profile (e.g. PowerShell)");

        agyCommandField = new JBTextField();
        agyCommandField.getEmptyText().setText("agy");

        openInNewTabCheckBox = new JBCheckBox("Open as a new tab in existing Windows Terminal window (-w 0)");
        keepShellOpenCheckBox = new JBCheckBox("Keep PowerShell 7 open after agy exits (-NoExit)");

        int row = 0;
        addLabeledField(row++, "Windows Terminal (wt.exe):", wtPathField);
        addLabeledField(row++, "PowerShell 7 (pwsh.exe):", pwshPathField);
        addLabeledField(row++, "Windows Terminal profile:", wtProfileField);
        addLabeledField(row++, "Command to run:", agyCommandField);
        addCheckboxRow(row++, openInNewTabCheckBox);
        addCheckboxRow(row++, keepShellOpenCheckBox);

        GridBagConstraints filler = new GridBagConstraints();
        filler.gridx = 0;
        filler.gridy = row;
        filler.gridwidth = 2;
        filler.weightx = 1.0;
        filler.weighty = 1.0;
        filler.fill = GridBagConstraints.BOTH;
        rootPanel.add(new JPanel(), filler);

        reset();
        return rootPanel;
    }

    private void addLabeledField(int row, String labelText, JBTextField field) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(4, 0, 4, 12);
        rootPanel.add(new JBLabel(labelText), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1.0;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(4, 0, 4, 0);
        rootPanel.add(field, fieldConstraints);
    }

    private void addCheckboxRow(int row, JBCheckBox checkBox) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.gridwidth = 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(6, 0, 2, 0);
        rootPanel.add(checkBox, constraints);
    }

    @Override
    public boolean isModified() {
        AgyTerminalSettings.State state = AgyTerminalSettings.getInstance().getState();
        return !Objects.equals(wtPathField.getText().trim(), nullToEmpty(state.wtPath))
                || !Objects.equals(pwshPathField.getText().trim(), nullToEmpty(state.pwshPath))
                || !Objects.equals(wtProfileField.getText().trim(), nullToEmpty(state.wtProfile))
                || !Objects.equals(agyCommandField.getText().trim(), nullToEmpty(state.agyCommand))
                || openInNewTabCheckBox.isSelected() != state.openInNewTab
                || keepShellOpenCheckBox.isSelected() != state.keepShellOpen;
    }

    @Override
    public void apply() {
        AgyTerminalSettings.State state = AgyTerminalSettings.getInstance().getState();
        state.wtPath = wtPathField.getText().trim();
        state.pwshPath = pwshPathField.getText().trim();
        state.wtProfile = wtProfileField.getText().trim();
        String cmd = agyCommandField.getText().trim();
        state.agyCommand = cmd.isEmpty() ? "agy" : cmd;
        state.openInNewTab = openInNewTabCheckBox.isSelected();
        state.keepShellOpen = keepShellOpenCheckBox.isSelected();
    }

    @Override
    public void reset() {
        AgyTerminalSettings.State state = AgyTerminalSettings.getInstance().getState();
        wtPathField.setText(nullToEmpty(state.wtPath));
        pwshPathField.setText(nullToEmpty(state.pwshPath));
        wtProfileField.setText(nullToEmpty(state.wtProfile));
        agyCommandField.setText(state.agyCommand == null || state.agyCommand.isBlank() ? "agy" : state.agyCommand);
        openInNewTabCheckBox.setSelected(state.openInNewTab);
        keepShellOpenCheckBox.setSelected(state.keepShellOpen);
    }

    @Override
    public void disposeUIResources() {
        rootPanel = null;
        wtPathField = null;
        pwshPathField = null;
        wtProfileField = null;
        agyCommandField = null;
        openInNewTabCheckBox = null;
        keepShellOpenCheckBox = null;
    }

    private static String nullToEmpty(@Nullable String value) {
        return value == null ? "" : value;
    }
}
