package com.academicplanner.repository;
import java.util.List; import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param;
import com.academicplanner.model.Course;
public interface CourseRepository extends JpaRepository<Course,Long>{
 Optional<Course> findByCodeIgnoreCase(String code); boolean existsByCodeIgnoreCase(String code);
 @Query("select c from Course c where lower(c.code) like lower(concat('%',:q,'%')) or lower(c.title) like lower(concat('%',:q,'%')) or lower(coalesce(c.description,'')) like lower(concat('%',:q,'%')) or lower(c.category) like lower(concat('%',:q,'%')) order by c.code")
 List<Course> search(@Param("q") String q);
 List<Course> findByActiveTrueOrderByCodeAsc();
}
