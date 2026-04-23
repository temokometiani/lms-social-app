using { lms.courses as db } from '../db/schema';

service CoursesService {
  entity Courses as projection on db.Courses;
  entity CourseSettings as projection on db.CourseSettings;

  @cds.redirection.target
  entity Lessons as projection on db.Lessons;

  entity ClassroomLessons as projection on db.ClassroomLessons;
  entity VideoLessons as projection on db.VideoLessons;
}