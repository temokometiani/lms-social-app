package cds.gen.coursesservice;

import com.sap.cds.ql.CdsName;
import com.sap.cds.ql.ElementRef;
import com.sap.cds.ql.StructuredType;
import java.lang.String;
import javax.annotation.processing.Generated;

@CdsName("CoursesService.Courses.texts")
@Generated("cds-maven-plugin")
public interface CoursesTexts_ extends StructuredType<CoursesTexts_> {
  String ID = "ID";

  String CDS_NAME = "CoursesService.Courses.texts";

  ElementRef<String> locale();

  @CdsName(ID)
  ElementRef<String> ID();

  ElementRef<String> title();

  ElementRef<String> description();
}
