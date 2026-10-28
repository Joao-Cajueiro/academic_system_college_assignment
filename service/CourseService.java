package service;

import model.Course;
import repository.CourseRepository;

public class CourseService {
    public ServiceResult<Void> registerCourse(CourseRepository courseRepository,
            String name,
            String code,
            int studyLoad) {
        if (courseRepository.hasCourseCode(code)) {
            return new ServiceResult<>(false, "Course code already exists", null);
        }

        Course course = new Course(name, code, studyLoad);
        try {
            courseRepository.addCourse(course);
            return new ServiceResult<>(true, "Course registered successfully", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Course> getCourse(CourseRepository courseRepository, String code) {
        try {
            Course course = courseRepository.getCourseByCode(code);
            return new ServiceResult<>(true, "Course found successfully", course);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }
}
