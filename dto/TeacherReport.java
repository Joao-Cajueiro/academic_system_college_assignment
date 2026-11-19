package dto;

import model.Teacher;

public class TeacherReport {
    private final String name;
    private final String specialty;
    private final String specialtyCode;
    private final String registration;

    public TeacherReport(Teacher teacher) {
        this.name = teacher.getName();
        this.specialty = teacher.getSpecialty().getName();
        this.specialtyCode = teacher.getSpecialty().getCode();
        this.registration = teacher.getRegistration();
    }

    public String getName() {
        return name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public String getSpecialtyCode() {
        return specialtyCode;
    }

    public String getRegistration() {
        return registration;
    }
}
