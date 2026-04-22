namespace lms.courses;

using { cuid, managed } from '@sap/cds/common';

entity Courses : cuid, managed {
  title       : localized String(255);
  description : localized String(2000);
  price       : Decimal(15,2);
  coinsPaid   : Decimal(15,2);

  settings    : Composition of one CourseSettings
                  on settings.course = $self;

  lessons     : Composition of many Lessons
                  on lessons.course = $self;
}

entity CourseSettings : cuid, managed {
  course      : Association to one Courses;
  startDate   : Date;
  endDate     : Date;
  isPublic    : Boolean default false;
}

entity Lessons : cuid, managed {
  course      : Association to one Courses;
  title       : localized String(255);
  duration    : Integer;
}

entity ClassroomLessons : Lessons {
  location    : String(255);
  room        : String(100);
  capacity    : Integer;
}

entity VideoLessons : Lessons {
  url         : String(2048);
}