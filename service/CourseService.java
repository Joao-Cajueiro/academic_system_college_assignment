package service;

import model.Course;
import repository.CourseRepository;

public class CourseService {
    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public ServiceResult<Void> registerCourse(String name,
            String code,
            int studyLoad) {
        if (this.courseRepository.hasCourseCode(code)) {
            return new ServiceResult<>(false, "Course code already exists", null);
        }

        Course course = new Course(name, code, studyLoad);
        try {
            this.courseRepository.addCourse(course);
            return new ServiceResult<>(true, "Course registered successfully", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Course> getCourse(String code) {
        try {
            Course course = this.courseRepository.getCourseByCode(code);
            return new ServiceResult<>(true, "Course found successfully", course);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }
}
