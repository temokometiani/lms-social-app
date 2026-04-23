using { lms.courses as db } from '../db/schema';

service CoursesService {

  @requires: 'User'
  entity Courses as projection on db.Courses;

  @requires: 'User'
  entity CourseSettings as projection on db.CourseSettings;

  @requires: 'User'
  @cds.redirection.target
  entity Lessons as projection on db.Lessons;

  @requires: 'Manager'
  entity ClassroomLessons as projection on db.ClassroomLessons;

  @requires: 'Admin'
  entity VideoLessons as projection on db.VideoLessons;
}