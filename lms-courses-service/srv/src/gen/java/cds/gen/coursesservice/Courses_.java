package cds.gen.coursesservice;

import com.sap.cds.ql.CdsName;
import com.sap.cds.ql.ElementRef;
import com.sap.cds.ql.StructuredType;
import com.sap.cds.ql.cqn.CqnPredicate;
import java.lang.String;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.function.Function;
import javax.annotation.processing.Generated;

/**
 * Aspect to capture changes by user and name
 *
 * See https://cap.cloud.sap/docs/cds/common#aspect-managed
 */
@CdsName("CoursesService.Courses")
@Generated("cds-maven-plugin")
public interface Courses_ extends StructuredType<Courses_> {
  String ID = "ID";

  String CDS_NAME = "CoursesService.Courses";

  @CdsName(ID)
  ElementRef<String> ID();

  ElementRef<Instant> createdAt();

  ElementRef<String> createdBy();

  ElementRef<Instant> modifiedAt();

  ElementRef<String> modifiedBy();

  ElementRef<String> title();

  ElementRef<String> description();

  ElementRef<BigDecimal> price();

  ElementRef<BigDecimal> coinsPaid();

  CourseSettings_ settings();

  CourseSettings_ settings(Function<CourseSettings_, CqnPredicate> filter);

  Lessons_ lessons();

  Lessons_ lessons(Function<Lessons_, CqnPredicate> filter);

  CoursesTexts_ texts();

  CoursesTexts_ texts(Function<CoursesTexts_, CqnPredicate> filter);

  CoursesTexts_ localized();

  CoursesTexts_ localized(Function<CoursesTexts_, CqnPredicate> filter);
}
