package repository;

import java.util.HashMap;
import java.util.Map;

import model.Course;

public class CourseRepository {
    private final Map<String, Course> courses = new HashMap<>();

    public void addCourse(Course course) {
        if (courses.containsKey(course.getCode())) {
            throw new IllegalArgumentException("Course code already exists");
        } else {
            courses.put(course.getCode(), course);
        }
    }

    public Course getCourseByCode(String code) {
        if (!courses.containsKey(code)) {
            throw new IllegalArgumentException("Course code was not found");
        } else {
            return courses.get(code);
        }
    }

    public boolean hasCourseCode(String code) {
        return courses.containsKey(code);
    }

    public Map<String, Course> getCourses() {
        return Map.copyOf(this.courses);
    }
}
