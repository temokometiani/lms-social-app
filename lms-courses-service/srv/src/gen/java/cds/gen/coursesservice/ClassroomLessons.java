package cds.gen.coursesservice;

import com.sap.cds.CdsData;
import com.sap.cds.Struct;
import com.sap.cds.ql.CdsName;
import java.lang.Integer;
import java.lang.Object;
import java.lang.String;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.processing.Generated;

/**
 * Aspect to capture changes by user and name
 *
 * See https://cap.cloud.sap/docs/cds/common#aspect-managed
 */
@CdsName("CoursesService.ClassroomLessons")
@Generated("cds-maven-plugin")
public interface ClassroomLessons extends CdsData {
  String ID = "ID";

  String CREATED_AT = "createdAt";

  String CREATED_BY = "createdBy";

  String MODIFIED_AT = "modifiedAt";

  String MODIFIED_BY = "modifiedBy";

  String COURSE = "course";

  String COURSE_ID = "course_ID";

  String TITLE = "title";

  String DURATION = "duration";

  String LOCATION = "location";

  String ROOM = "room";

  String CAPACITY = "capacity";

  String TEXTS = "texts";

  String LOCALIZED = "localized";

  @CdsName(ID)
  String getId();

  @CdsName(ID)
  void setId(String id);

  Instant getCreatedAt();

  void setCreatedAt(Instant createdAt);

  /**
   * Canonical user ID
   */
  String getCreatedBy();

  /**
   * Canonical user ID
   */
  void setCreatedBy(String createdBy);

  Instant getModifiedAt();

  void setModifiedAt(Instant modifiedAt);

  /**
   * Canonical user ID
   */
  String getModifiedBy();

  /**
   * Canonical user ID
   */
  void setModifiedBy(String modifiedBy);

  Courses getCourse();

  void setCourse(Map<String, ?> course);

  @CdsName(COURSE_ID)
  String getCourseId();

  @CdsName(COURSE_ID)
  void setCourseId(String courseId);

  String getTitle();

  void setTitle(String title);

  Integer getDuration();

  void setDuration(Integer duration);

  String getLocation();

  void setLocation(String location);

  String getRoom();

  void setRoom(String room);

  Integer getCapacity();

  void setCapacity(Integer capacity);

  List<ClassroomLessonsTexts> getTexts();

  void setTexts(List<? extends Map<String, ?>> texts);

  ClassroomLessonsTexts getLocalized();

  void setLocalized(Map<String, ?> localized);

  ClassroomLessons_ ref();

  static ClassroomLessons create() {
    return Struct.create(ClassroomLessons.class);
  }

  static ClassroomLessons of(Map<String, Object> map) {
    return Struct.access(map).as(ClassroomLessons.class);
  }

  static ClassroomLessons create(String id) {
    Map<String, Object> keys = new HashMap<>();
    keys.put(ID, id);
    return Struct.access(keys).as(ClassroomLessons.class);
  }
}
