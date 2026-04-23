package cds.gen.coursesservice;

import com.sap.cds.ql.CdsName;
import com.sap.cds.ql.ElementRef;
import com.sap.cds.ql.StructuredType;
import com.sap.cds.ql.cqn.CqnPredicate;
import java.lang.Integer;
import java.lang.String;
import java.time.Instant;
import java.util.function.Function;
import javax.annotation.processing.Generated;

/**
 * Aspect to capture changes by user and name
 *
 * See https://cap.cloud.sap/docs/cds/common#aspect-managed
 */
@CdsName("CoursesService.ClassroomLessons")
@Generated("cds-maven-plugin")
public interface ClassroomLessons_ extends StructuredType<ClassroomLessons_> {
  String ID = "ID";

  String COURSE_ID = "course_ID";

  String CDS_NAME = "CoursesService.ClassroomLessons";

  @CdsName(ID)
  ElementRef<String> ID();

  ElementRef<Instant> createdAt();

  ElementRef<String> createdBy();

  ElementRef<Instant> modifiedAt();

  ElementRef<String> modifiedBy();

  Courses_ course();

  Courses_ course(Function<Courses_, CqnPredicate> filter);

  @CdsName(COURSE_ID)
  ElementRef<String> course_ID();

  ElementRef<String> title();

  ElementRef<Integer> duration();

  ElementRef<String> location();

  ElementRef<String> room();

  ElementRef<Integer> capacity();

  ClassroomLessonsTexts_ texts();

  ClassroomLessonsTexts_ texts(Function<ClassroomLessonsTexts_, CqnPredicate> filter);

  ClassroomLessonsTexts_ localized();

  ClassroomLessonsTexts_ localized(Function<ClassroomLessonsTexts_, CqnPredicate> filter);
}
