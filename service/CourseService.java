package service;

import model.Course;
import model.InPersonCourse;
import model.OnlineCourse;
import repository.CourseRepository;

public class CourseService {
    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public ServiceResult<Course> registerInPersonCourse(
            String name,
            String code,
            int studyLoad,
            String classroom) {
        return registerCourse(new InPersonCourse(name, code, studyLoad, classroom));
    }

    public ServiceResult<Course> registerOnlineCourse(
            String name,
            String code,
            int studyLoad,
            String platform) {
        return registerCourse(new OnlineCourse(name, code, studyLoad, platform));
    }

    private ServiceResult<Course> registerCourse(Course course) {
        if (this.courseRepository.hasCourseCode(course.getCode())) {
            return new ServiceResult<>(false, "O código do curso já está cadastrado.", null);
        }

        try {
            this.courseRepository.addCourse(course);
            return new ServiceResult<>(true, "Curso cadastrado com sucesso.", course);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Course> getCourse(String code) {
        try {
            Course course = this.courseRepository.getCourseByCode(code);
            return new ServiceResult<>(true, "Curso encontrado com sucesso.", course);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }
}
