package cds.gen.lms.courses;

import com.sap.cds.ql.CdsName;
import com.sap.cds.ql.ElementRef;
import com.sap.cds.ql.StructuredType;
import java.lang.String;
import javax.annotation.processing.Generated;

@CdsName("lms.courses.Courses.texts")
@Generated("cds-maven-plugin")
public interface CoursesTexts_ extends StructuredType<CoursesTexts_> {
  String ID = "ID";

  String CDS_NAME = "lms.courses.Courses.texts";

  ElementRef<String> locale();

  @CdsName(ID)
  ElementRef<String> ID();

  ElementRef<String> title();

  ElementRef<String> description();
}
