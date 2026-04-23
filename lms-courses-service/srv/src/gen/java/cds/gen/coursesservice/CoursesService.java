package cds.gen.coursesservice;

import com.sap.cds.ql.CdsName;
import com.sap.cds.services.cds.ApplicationService;
import com.sap.cds.services.cds.CqnService;
import com.sap.cds.services.cds.RemoteService;
import com.sap.cds.services.draft.DraftService;
import javax.annotation.processing.Generated;

@Generated("cds-maven-plugin")
@CdsName(CoursesService_.CDS_NAME)
public interface CoursesService extends CqnService {
  interface Application extends ApplicationService, CoursesService {
  }

  interface Remote extends RemoteService, CoursesService {
  }

  interface Draft extends DraftService, CoursesService {
  }
}
