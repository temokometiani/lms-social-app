package cds.gen.coursesservice;

import com.sap.cds.ql.CdsName;
import com.sap.cds.ql.ElementRef;
import com.sap.cds.ql.StructuredType;
import java.lang.String;
import javax.annotation.processing.Generated;

@CdsName("CoursesService.ClassroomLessons.texts")
@Generated("cds-maven-plugin")
public interface ClassroomLessonsTexts_ extends StructuredType<ClassroomLessonsTexts_> {
  String ID = "ID";

  String CDS_NAME = "CoursesService.ClassroomLessons.texts";

  ElementRef<String> locale();

  @CdsName(ID)
  ElementRef<String> ID();

  ElementRef<String> title();
}
