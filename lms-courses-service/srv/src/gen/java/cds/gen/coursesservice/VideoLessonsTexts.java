package cds.gen.coursesservice;

import com.sap.cds.CdsData;
import com.sap.cds.Struct;
import com.sap.cds.ql.CdsName;
import java.lang.Object;
import java.lang.String;
import java.util.Map;
import javax.annotation.processing.Generated;

@CdsName("CoursesService.VideoLessons.texts")
@Generated("cds-maven-plugin")
public interface VideoLessonsTexts extends CdsData {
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

  VideoLessonsTexts_ ref();

  static VideoLessonsTexts create() {
    return Struct.create(VideoLessonsTexts.class);
  }

  static VideoLessonsTexts of(Map<String, Object> map) {
    return Struct.access(map).as(VideoLessonsTexts.class);
  }
}
