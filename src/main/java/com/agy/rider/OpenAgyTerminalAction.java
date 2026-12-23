package com.agy.rider;

import com.intellij.notification.Notification;
import com.intellij.notification.NotificationAction;
import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.options.ShowSettingsUtil;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

public final class OpenAgyTerminalAction extends DumbAwareAction {

    private static final String NOTIFICATION_GROUP_ID = "Agy Terminal";

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        boolean enabled = project != null && project.getBasePath() != null && !project.getBasePath().isBlank();
        e.getPresentation().setEnabledAndVisible(enabled);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) {
            return;
        }

        AgyTerminalSettings.State settings = AgyTerminalSettings.getInstance().getState();
        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            try {
                AgyTerminalLauncher.launch(project, settings);
            } catch (AgyTerminalLauncher.LaunchException ex) {
                notifyError(project, ex.getMessage());
            } catch (Exception ex) {
                notifyError(project, "Ошибка запуска Agy Terminal: " + ex.getMessage());
            }
        });
    }

    private static void notifyError(@NotNull Project project, @NotNull String message) {
        Notification notification = NotificationGroupManager.getInstance()
                .getNotificationGroup(NOTIFICATION_GROUP_ID)
                .createNotification("Agy Terminal", message, NotificationType.ERROR);

        notification.addAction(NotificationAction.createSimpleExpiring("Open Settings", () ->
                ShowSettingsUtil.getInstance().showSettingsDialog(project, AgyTerminalConfigurable.class)
        ));
        notification.notify(project);
    }
}
