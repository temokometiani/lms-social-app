package cds.gen.coursesservice;

import com.sap.cds.CdsData;
import com.sap.cds.Struct;
import com.sap.cds.ql.CdsName;
import java.lang.Object;
import java.lang.String;
import java.math.BigDecimal;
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
@CdsName("CoursesService.Courses")
@Generated("cds-maven-plugin")
public interface Courses extends CdsData {
  String ID = "ID";

  String CREATED_AT = "createdAt";

  String CREATED_BY = "createdBy";

  String MODIFIED_AT = "modifiedAt";

  String MODIFIED_BY = "modifiedBy";

  String TITLE = "title";

  String DESCRIPTION = "description";

  String PRICE = "price";

  String COINS_PAID = "coinsPaid";

  String SETTINGS = "settings";

  String LESSONS = "lessons";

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

  String getTitle();

  void setTitle(String title);

  String getDescription();

  void setDescription(String description);

  BigDecimal getPrice();

  void setPrice(BigDecimal price);

  BigDecimal getCoinsPaid();

  void setCoinsPaid(BigDecimal coinsPaid);

  @CdsName(SETTINGS)
  CourseSettings getSettings();

  @CdsName(SETTINGS)
  void setSettings(Map<String, ?> settings);

  List<Lessons> getLessons();

  void setLessons(List<? extends Map<String, ?>> lessons);

  List<CoursesTexts> getTexts();

  void setTexts(List<? extends Map<String, ?>> texts);

  CoursesTexts getLocalized();

  void setLocalized(Map<String, ?> localized);

  Courses_ ref();

  static Courses create() {
    return Struct.create(Courses.class);
  }

  static Courses of(Map<String, Object> map) {
    return Struct.access(map).as(Courses.class);
  }

  static Courses create(String id) {
    Map<String, Object> keys = new HashMap<>();
    keys.put(ID, id);
    return Struct.access(keys).as(Courses.class);
  }
}
