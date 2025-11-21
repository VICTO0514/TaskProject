package controller;

import java.sql.SQLException;
import java.util.Optional;

import enums.Role;
import model.Project;
import model.User;
import model.WorkSpace;
import service.OrganizationService;
import service.UserService;
import view.AuthView;
import view.RegistrationView;

public class AuthController {

    private final UserService userService;
    private final OrganizationService orgService;
    private final AuthView authView;
    private final RegistrationView regView;
    private final WorkspaceController workspaceController;
    private final ProjectController projectController;
    private final TaskController taskController;
    private final DashboardController dashboardController;

    public AuthController(UserService userService, OrganizationService orgService, AuthView authView,RegistrationView regView, WorkspaceController workspaceController,
                          ProjectController projectController, TaskController taskController,DashboardController dashboardController) {
        this.userService = userService;
        this.orgService = orgService;
        this.authView = authView;
        this.regView = regView;
        this.workspaceController = workspaceController;
        this.projectController = projectController;
        this.taskController = taskController;
        this.dashboardController = dashboardController;
    }

    public Optional<User> showAuthMenu() {
        while (true) {
            authView.showMenu();
            String choice = authView.promptOption();

            switch (choice) {
                case "1": {
                    Optional<User> u = handleLogin();
                    if (u.isPresent()) {
                        User user = u.get();

                        if (user.getRole() == Role.USER && user.getOrganizationId() == 0) {
                            System.out.println("\n--- Welcome " + user.getUsername() + " ---");

                            boolean backFromWorkspace = false;
                            while (!backFromWorkspace) {
                                Optional<WorkSpace> workspaceOpt = workspaceController.showMenu(user);
                                if (workspaceOpt.isPresent()) {
                                    WorkSpace workspace = workspaceOpt.get();

                                    boolean backFromProject = false;
                                    while (!backFromProject) {
                                        Optional<Project> projectOpt = projectController.showMenu(user, workspace);
                                        if (projectOpt.isPresent()) {
                                            Project project = projectOpt.get();
                                            taskController.showMenu(user, project);
                                        }
                                        else {
                                            backFromProject = true;
                                        }
                                    }
                                }
                                else {
                                    backFromWorkspace = true;
                                }
                            }
                        }
                        else {
                            try {
                                dashboardController.showDashboard(user);
                            }
                            catch (Exception e) {
                                authView.showError(e.getMessage());
                            }
                        }
                    }
                    break;
                }
                case "2":
                    RegistrationController regController = new RegistrationController(userService, orgService, regView);
                    regController.showRegistrationMenu();
                    break;
                case "0":
                    authView.showExit();
                    return Optional.empty();
                default:
                    authView.showError("Invalid option");
            }
        }
    }

    private Optional<User> handleLogin() {
        try {
            String email = authView.promptEmail().trim().toLowerCase();
            String password = authView.promptPassword().trim();

            Optional<User> userOpt = userService.login(email, password);
            if (userOpt.isPresent()) {
                authView.showLoginSuccess();
                return userOpt;
            } 
            else {
                if (userService.findByEmail(email).isEmpty()) {
                    authView.showNoEmail();
                } else {
                    authView.showInvalidCredentials();
                }
                return Optional.empty();
            }
        } 
        catch (SQLException e) {
            authView.showError(e.getMessage());
            return Optional.empty();
        }
    }
}
