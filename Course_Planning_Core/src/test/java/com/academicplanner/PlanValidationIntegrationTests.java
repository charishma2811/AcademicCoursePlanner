package com.academicplanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import com.academicplanner.model.AcademicPlan;
import com.academicplanner.model.AppUser;
import com.academicplanner.model.CompletedCourse;
import com.academicplanner.model.Course;
import com.academicplanner.model.PlanItem;
import com.academicplanner.model.Prerequisite;
import com.academicplanner.model.StudentProfile;
import com.academicplanner.repository.AcademicPlanRepository;
import com.academicplanner.repository.AppUserRepository;
import com.academicplanner.repository.CompletedCourseRepository;
import com.academicplanner.repository.CourseRepository;
import com.academicplanner.repository.PrerequisiteRepository;
import com.academicplanner.repository.StudentProfileRepository;
import com.academicplanner.service.PlanService;

@SpringBootTest
@Transactional
class PlanValidationIntegrationTests {
    @Autowired AppUserRepository users;
    @Autowired StudentProfileRepository students;
    @Autowired CourseRepository courses;
    @Autowired PrerequisiteRepository prerequisites;
    @Autowired CompletedCourseRepository completed;
    @Autowired AcademicPlanRepository plans;
    @Autowired PlanService planService;

    private StudentProfile student;
    private Course foundation;
    private AcademicPlan plan;
    private UsernamePasswordAuthenticationToken authentication;

    @BeforeEach
    void setup() {
        AppUser user = new AppUser();
        user.setFullName("Validation Student");
        user.setEmail("validation@student.edu");
        user.setPassword("encoded-password");
        user.setRole("STUDENT");
        users.save(user);

        student = new StudentProfile();
        student.setUser(user);
        student.setRegistrationNumber("VAL001");
        student.setProgram("B.Tech CSE");
        student.setCurrentSemester(2);
        students.save(student);

        foundation = course("CS100", "Programming Foundations", 4, "BOTH");
        Course advanced = course("CS200", "Advanced Algorithms", 4, "BOTH");

        Prerequisite prerequisite = new Prerequisite();
        prerequisite.setCourse(advanced);
        prerequisite.setPrerequisiteCourse(foundation);
        prerequisite.setMinimumGrade("C");
        prerequisites.save(prerequisite);

        plan = new AcademicPlan();
        plan.setStudent(student);
        plan.setTitle("Validation Roadmap");
        PlanItem item = new PlanItem();
        item.setPlan(plan);
        item.setCourse(advanced);
        item.setSemesterNumber(2);
        plan.getItems().add(item);
        plans.save(plan);

        authentication = new UsernamePasswordAuthenticationToken(user.getEmail(), null);
    }

    @Test
    void reportsMissingPrerequisite() {
        Map<String, Object> result = planService.validate(authentication, plan.getId());
        assertFalse((Boolean) result.get("valid"));
        @SuppressWarnings("unchecked")
        var issues = (java.util.List<Map<String, Object>>) result.get("issues");
        assertTrue(issues.stream().anyMatch(issue -> "MISSING_PREREQUISITE".equals(issue.get("type"))));
    }

    @Test
    void completedCourseSatisfiesPrerequisite() {
        CompletedCourse record = new CompletedCourse();
        record.setStudent(student);
        record.setCourse(foundation);
        record.setGrade("A");
        record.setCompletedOn(LocalDate.now());
        completed.save(record);

        Map<String, Object> result = planService.validate(authentication, plan.getId());
        assertTrue((Boolean) result.get("valid"));
    }

    private Course course(String code, String title, int credits, String offered) {
        Course course = new Course();
        course.setCode(code);
        course.setTitle(title);
        course.setDescription(title);
        course.setCredits(credits);
        course.setCategory("CORE");
        course.setLevel(200);
        course.setOfferedSemesters(offered);
        course.setDepartment("Computer Science");
        return courses.save(course);
    }
}
