package ui;

import java.util.Optional;

import model.Admin;
import service.ClassGroupService;
import service.ReportService;

public class AdminMenu extends BaseMenu {
    private final Admin admin;

    protected AdminMenu(Admin user, ReportService reportService, ClassGroupService classGroupService) {
        super(reportService, classGroupService, Optional.empty());
        this.admin = user;
    }

    protected void run() {
        // TODO: Implement Admin functionalities
    }
}
