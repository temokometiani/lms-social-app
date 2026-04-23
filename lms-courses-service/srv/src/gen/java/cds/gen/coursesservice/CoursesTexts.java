package cds.gen.coursesservice;

import com.sap.cds.CdsData;
import com.sap.cds.Struct;
import com.sap.cds.ql.CdsName;
import java.lang.Object;
import java.lang.String;
import java.util.Map;
import javax.annotation.processing.Generated;

@CdsName("CoursesService.Courses.texts")
@Generated("cds-maven-plugin")
public interface CoursesTexts extends CdsData {
  String LOCALE = "locale";

  String ID = "ID";

  String TITLE = "title";

  String DESCRIPTION = "description";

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

  String getDescription();

  void setDescription(String description);

  CoursesTexts_ ref();

  static CoursesTexts create() {
    return Struct.create(CoursesTexts.class);
  }

  static CoursesTexts of(Map<String, Object> map) {
    return Struct.access(map).as(CoursesTexts.class);
  }
}
