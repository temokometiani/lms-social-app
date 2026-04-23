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
@CdsName("CoursesService.VideoLessons")
@Generated("cds-maven-plugin")
public interface VideoLessons_ extends StructuredType<VideoLessons_> {
  String ID = "ID";

  String COURSE_ID = "course_ID";

  String CDS_NAME = "CoursesService.VideoLessons";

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

  ElementRef<String> url();

  VideoLessonsTexts_ texts();

  VideoLessonsTexts_ texts(Function<VideoLessonsTexts_, CqnPredicate> filter);

  VideoLessonsTexts_ localized();

  VideoLessonsTexts_ localized(Function<VideoLessonsTexts_, CqnPredicate> filter);
}
