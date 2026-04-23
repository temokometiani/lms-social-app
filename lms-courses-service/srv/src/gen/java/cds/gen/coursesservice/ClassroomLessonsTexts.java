package cds.gen.coursesservice;

import com.sap.cds.CdsData;
import com.sap.cds.Struct;
import com.sap.cds.ql.CdsName;
import java.lang.Object;
import java.lang.String;
import java.util.Map;
import javax.annotation.processing.Generated;

@CdsName("CoursesService.ClassroomLessons.texts")
@Generated("cds-maven-plugin")
public interface ClassroomLessonsTexts extends CdsData {
  String LOCALE = "locale";

  String ID = "ID";

  String TITLE = "title";

  /**
   * Type for a language code
   */
  String getLocale();

  /**
   * Type for a language code
   */
  void setLocale(String locale);

  @CdsName(ID)
  String getId();

  @CdsName(ID)
  void setId(String id);

  String getTitle();

  void setTitle(String title);

  ClassroomLessonsTexts_ ref();

  static ClassroomLessonsTexts create() {
    return Struct.create(ClassroomLessonsTexts.class);
  }

  static ClassroomLessonsTexts of(Map<String, Object> map) {
    return Struct.access(map).as(ClassroomLessonsTexts.class);
  }
}
