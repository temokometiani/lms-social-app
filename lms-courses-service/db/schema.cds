namespace lms.courses;

using { cuid, managed } from '@sap/cds/common';

entity Courses : cuid, managed {
  localized title       : String(255);
  description           : String(2000);
  price                 : Decimal(15,2);
  coinsPaid             : Decimal(15,2);

  settings              : Composition of one CourseSettings
                            on settings.course = $self;

  lessons               : Composition of many Lessons
                            on lessons.course = $self;
}

entity CourseSettings : cuid, managed {
  course                : Association to one Courses;
  startDate             : Timestamp;
  endDate               : Timestamp;
  isPublic              : Boolean default false;
}

entity Lessons : cuid, managed {
  course                : Association to one Courses;
  localized title       : String(255);
  duration              : Integer;
  lessonType            : String(30);
}

entity ClassroomLessons : cuid, managed {
  lesson                : Association to one Lessons;
  location              : String(255);
  room                  : String(100);
  capacity              : Integer;
}

entity VideoLessons : cuid, managed {
  lesson                : Association to one Lessons;
  url                   : String(2048);
}