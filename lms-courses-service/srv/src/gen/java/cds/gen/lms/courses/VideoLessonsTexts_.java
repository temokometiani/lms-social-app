package cds.gen.lms.courses;

import com.sap.cds.ql.CdsName;
import com.sap.cds.ql.ElementRef;
import com.sap.cds.ql.StructuredType;
import java.lang.String;
import javax.annotation.processing.Generated;

@CdsName("lms.courses.VideoLessons.texts")
@Generated("cds-maven-plugin")
public interface VideoLessonsTexts_ extends StructuredType<VideoLessonsTexts_> {
  String ID = "ID";

  String CDS_NAME = "lms.courses.VideoLessons.texts";

  ElementRef<String> locale();

  @CdsName(ID)
  ElementRef<String> ID();

  ElementRef<String> title();
}
