
DROP VIEW IF EXISTS localized_fr_CoursesService_VideoLessons;
DROP VIEW IF EXISTS localized_de_CoursesService_VideoLessons;
DROP VIEW IF EXISTS localized_fr_CoursesService_ClassroomLessons;
DROP VIEW IF EXISTS localized_de_CoursesService_ClassroomLessons;
DROP VIEW IF EXISTS localized_fr_CoursesService_Lessons;
DROP VIEW IF EXISTS localized_de_CoursesService_Lessons;
DROP VIEW IF EXISTS localized_fr_CoursesService_Courses;
DROP VIEW IF EXISTS localized_de_CoursesService_Courses;
DROP VIEW IF EXISTS localized_fr_lms_courses_VideoLessons;
DROP VIEW IF EXISTS localized_de_lms_courses_VideoLessons;
DROP VIEW IF EXISTS localized_fr_lms_courses_ClassroomLessons;
DROP VIEW IF EXISTS localized_de_lms_courses_ClassroomLessons;
DROP VIEW IF EXISTS localized_fr_lms_courses_Lessons;
DROP VIEW IF EXISTS localized_de_lms_courses_Lessons;
DROP VIEW IF EXISTS localized_fr_lms_courses_Courses;
DROP VIEW IF EXISTS localized_de_lms_courses_Courses;
DROP VIEW IF EXISTS localized_CoursesService_VideoLessons;
DROP VIEW IF EXISTS localized_CoursesService_ClassroomLessons;
DROP VIEW IF EXISTS localized_CoursesService_Lessons;
DROP VIEW IF EXISTS localized_CoursesService_Courses;
DROP VIEW IF EXISTS localized_lms_courses_VideoLessons;
DROP VIEW IF EXISTS localized_lms_courses_ClassroomLessons;
DROP VIEW IF EXISTS localized_lms_courses_Lessons;
DROP VIEW IF EXISTS localized_lms_courses_Courses;
DROP VIEW IF EXISTS CoursesService_VideoLessons_texts;
DROP VIEW IF EXISTS CoursesService_ClassroomLessons_texts;
DROP VIEW IF EXISTS CoursesService_Lessons_texts;
DROP VIEW IF EXISTS CoursesService_Courses_texts;
DROP VIEW IF EXISTS CoursesService_VideoLessons;
DROP VIEW IF EXISTS CoursesService_ClassroomLessons;
DROP VIEW IF EXISTS CoursesService_Lessons;
DROP VIEW IF EXISTS CoursesService_CourseSettings;
DROP VIEW IF EXISTS CoursesService_Courses;
DROP TABLE IF EXISTS lms_courses_VideoLessons_texts;
DROP TABLE IF EXISTS lms_courses_ClassroomLessons_texts;
DROP TABLE IF EXISTS lms_courses_Lessons_texts;
DROP TABLE IF EXISTS lms_courses_Courses_texts;
DROP TABLE IF EXISTS lms_courses_VideoLessons;
DROP TABLE IF EXISTS lms_courses_ClassroomLessons;
DROP TABLE IF EXISTS lms_courses_Lessons;
DROP TABLE IF EXISTS lms_courses_CourseSettings;
DROP TABLE IF EXISTS lms_courses_Courses;

CREATE TABLE lms_courses_Courses (
  ID NVARCHAR(36) NOT NULL,
  createdAt TIMESTAMP_TEXT,
  createdBy NVARCHAR(255),
  modifiedAt TIMESTAMP_TEXT,
  modifiedBy NVARCHAR(255),
  title NVARCHAR(255),
  description NVARCHAR(2000),
  price DECIMAL(15, 2),
  coinsPaid DECIMAL(15, 2),
  PRIMARY KEY(ID)
);


CREATE TABLE lms_courses_CourseSettings (
  ID NVARCHAR(36) NOT NULL,
  createdAt TIMESTAMP_TEXT,
  createdBy NVARCHAR(255),
  modifiedAt TIMESTAMP_TEXT,
  modifiedBy NVARCHAR(255),
  course_ID NVARCHAR(36),
  startDate DATE_TEXT,
  endDate DATE_TEXT,
  isPublic BOOLEAN DEFAULT FALSE,
  PRIMARY KEY(ID)
);


CREATE TABLE lms_courses_Lessons (
  ID NVARCHAR(36) NOT NULL,
  createdAt TIMESTAMP_TEXT,
  createdBy NVARCHAR(255),
  modifiedAt TIMESTAMP_TEXT,
  modifiedBy NVARCHAR(255),
  course_ID NVARCHAR(36),
  title NVARCHAR(255),
  duration INTEGER,
  PRIMARY KEY(ID)
);


CREATE TABLE lms_courses_ClassroomLessons (
  ID NVARCHAR(36) NOT NULL,
  createdAt TIMESTAMP_TEXT,
  createdBy NVARCHAR(255),
  modifiedAt TIMESTAMP_TEXT,
  modifiedBy NVARCHAR(255),
  course_ID NVARCHAR(36),
  title NVARCHAR(255),
  duration INTEGER,
  location NVARCHAR(255),
  room NVARCHAR(100),
  capacity INTEGER,
  PRIMARY KEY(ID)
);


CREATE TABLE lms_courses_VideoLessons (
  ID NVARCHAR(36) NOT NULL,
  createdAt TIMESTAMP_TEXT,
  createdBy NVARCHAR(255),
  modifiedAt TIMESTAMP_TEXT,
  modifiedBy NVARCHAR(255),
  course_ID NVARCHAR(36),
  title NVARCHAR(255),
  duration INTEGER,
  url NVARCHAR(2048),
  PRIMARY KEY(ID)
);


CREATE TABLE lms_courses_Courses_texts (
  locale NVARCHAR(14) NOT NULL,
  ID NVARCHAR(36) NOT NULL,
  title NVARCHAR(255),
  description NVARCHAR(2000),
  PRIMARY KEY(locale, ID)
);


CREATE TABLE lms_courses_Lessons_texts (
  locale NVARCHAR(14) NOT NULL,
  ID NVARCHAR(36) NOT NULL,
  title NVARCHAR(255),
  PRIMARY KEY(locale, ID)
);


CREATE TABLE lms_courses_ClassroomLessons_texts (
  locale NVARCHAR(14) NOT NULL,
  ID NVARCHAR(36) NOT NULL,
  title NVARCHAR(255),
  PRIMARY KEY(locale, ID)
);


CREATE TABLE lms_courses_VideoLessons_texts (
  locale NVARCHAR(14) NOT NULL,
  ID NVARCHAR(36) NOT NULL,
  title NVARCHAR(255),
  PRIMARY KEY(locale, ID)
);


CREATE VIEW CoursesService_Courses AS SELECT
  Courses_0.ID,
  Courses_0.createdAt,
  Courses_0.createdBy,
  Courses_0.modifiedAt,
  Courses_0.modifiedBy,
  Courses_0.title,
  Courses_0.description,
  Courses_0.price,
  Courses_0.coinsPaid
FROM lms_courses_Courses AS Courses_0;


CREATE VIEW CoursesService_CourseSettings AS SELECT
  CourseSettings_0.ID,
  CourseSettings_0.createdAt,
  CourseSettings_0.createdBy,
  CourseSettings_0.modifiedAt,
  CourseSettings_0.modifiedBy,
  CourseSettings_0.course_ID,
  CourseSettings_0.startDate,
  CourseSettings_0.endDate,
  CourseSettings_0.isPublic
FROM lms_courses_CourseSettings AS CourseSettings_0;


CREATE VIEW CoursesService_Lessons AS SELECT
  Lessons_0.ID,
  Lessons_0.createdAt,
  Lessons_0.createdBy,
  Lessons_0.modifiedAt,
  Lessons_0.modifiedBy,
  Lessons_0.course_ID,
  Lessons_0.title,
  Lessons_0.duration
FROM lms_courses_Lessons AS Lessons_0;


CREATE VIEW CoursesService_ClassroomLessons AS SELECT
  ClassroomLessons_0.ID,
  ClassroomLessons_0.createdAt,
  ClassroomLessons_0.createdBy,
  ClassroomLessons_0.modifiedAt,
  ClassroomLessons_0.modifiedBy,
  ClassroomLessons_0.course_ID,
  ClassroomLessons_0.title,
  ClassroomLessons_0.duration,
  ClassroomLessons_0.location,
  ClassroomLessons_0.room,
  ClassroomLessons_0.capacity
FROM lms_courses_ClassroomLessons AS ClassroomLessons_0;


CREATE VIEW CoursesService_VideoLessons AS SELECT
  VideoLessons_0.ID,
  VideoLessons_0.createdAt,
  VideoLessons_0.createdBy,
  VideoLessons_0.modifiedAt,
  VideoLessons_0.modifiedBy,
  VideoLessons_0.course_ID,
  VideoLessons_0.title,
  VideoLessons_0.duration,
  VideoLessons_0.url
FROM lms_courses_VideoLessons AS VideoLessons_0;


CREATE VIEW CoursesService_Courses_texts AS SELECT
  texts_0.locale,
  texts_0.ID,
  texts_0.title,
  texts_0.description
FROM lms_courses_Courses_texts AS texts_0;


CREATE VIEW CoursesService_Lessons_texts AS SELECT
  texts_0.locale,
  texts_0.ID,
  texts_0.title
FROM lms_courses_Lessons_texts AS texts_0;


CREATE VIEW CoursesService_ClassroomLessons_texts AS SELECT
  texts_0.locale,
  texts_0.ID,
  texts_0.title
FROM lms_courses_ClassroomLessons_texts AS texts_0;


CREATE VIEW CoursesService_VideoLessons_texts AS SELECT
  texts_0.locale,
  texts_0.ID,
  texts_0.title
FROM lms_courses_VideoLessons_texts AS texts_0;


CREATE VIEW localized_lms_courses_Courses AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  coalesce(localized_1.title, L_0.title) AS title,
  coalesce(localized_1.description, L_0.description) AS description,
  L_0.price,
  L_0.coinsPaid
FROM (lms_courses_Courses AS L_0 LEFT JOIN lms_courses_Courses_texts AS localized_1 ON localized_1.ID = L_0.ID AND localized_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_lms_courses_Lessons AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  L_0.course_ID,
  coalesce(localized_1.title, L_0.title) AS title,
  L_0.duration
FROM (lms_courses_Lessons AS L_0 LEFT JOIN lms_courses_Lessons_texts AS localized_1 ON localized_1.ID = L_0.ID AND localized_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_lms_courses_ClassroomLessons AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  L_0.course_ID,
  coalesce(localized_1.title, L_0.title) AS title,
  L_0.duration,
  L_0.location,
  L_0.room,
  L_0.capacity
FROM (lms_courses_ClassroomLessons AS L_0 LEFT JOIN lms_courses_ClassroomLessons_texts AS localized_1 ON localized_1.ID = L_0.ID AND localized_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_lms_courses_VideoLessons AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  L_0.course_ID,
  coalesce(localized_1.title, L_0.title) AS title,
  L_0.duration,
  L_0.url
FROM (lms_courses_VideoLessons AS L_0 LEFT JOIN lms_courses_VideoLessons_texts AS localized_1 ON localized_1.ID = L_0.ID AND localized_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_CoursesService_Courses AS SELECT
  Courses_0.ID,
  Courses_0.createdAt,
  Courses_0.createdBy,
  Courses_0.modifiedAt,
  Courses_0.modifiedBy,
  Courses_0.title,
  Courses_0.description,
  Courses_0.price,
  Courses_0.coinsPaid
FROM localized_lms_courses_Courses AS Courses_0;


CREATE VIEW localized_CoursesService_Lessons AS SELECT
  Lessons_0.ID,
  Lessons_0.createdAt,
  Lessons_0.createdBy,
  Lessons_0.modifiedAt,
  Lessons_0.modifiedBy,
  Lessons_0.course_ID,
  Lessons_0.title,
  Lessons_0.duration
FROM localized_lms_courses_Lessons AS Lessons_0;


CREATE VIEW localized_CoursesService_ClassroomLessons AS SELECT
  ClassroomLessons_0.ID,
  ClassroomLessons_0.createdAt,
  ClassroomLessons_0.createdBy,
  ClassroomLessons_0.modifiedAt,
  ClassroomLessons_0.modifiedBy,
  ClassroomLessons_0.course_ID,
  ClassroomLessons_0.title,
  ClassroomLessons_0.duration,
  ClassroomLessons_0.location,
  ClassroomLessons_0.room,
  ClassroomLessons_0.capacity
FROM localized_lms_courses_ClassroomLessons AS ClassroomLessons_0;


CREATE VIEW localized_CoursesService_VideoLessons AS SELECT
  VideoLessons_0.ID,
  VideoLessons_0.createdAt,
  VideoLessons_0.createdBy,
  VideoLessons_0.modifiedAt,
  VideoLessons_0.modifiedBy,
  VideoLessons_0.course_ID,
  VideoLessons_0.title,
  VideoLessons_0.duration,
  VideoLessons_0.url
FROM localized_lms_courses_VideoLessons AS VideoLessons_0;


CREATE VIEW localized_de_lms_courses_Courses AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  coalesce(localized_de_1.title, L_0.title) AS title,
  coalesce(localized_de_1.description, L_0.description) AS description,
  L_0.price,
  L_0.coinsPaid
FROM (lms_courses_Courses AS L_0 LEFT JOIN lms_courses_Courses_texts AS localized_de_1 ON localized_de_1.ID = L_0.ID AND localized_de_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_fr_lms_courses_Courses AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  coalesce(localized_fr_1.title, L_0.title) AS title,
  coalesce(localized_fr_1.description, L_0.description) AS description,
  L_0.price,
  L_0.coinsPaid
FROM (lms_courses_Courses AS L_0 LEFT JOIN lms_courses_Courses_texts AS localized_fr_1 ON localized_fr_1.ID = L_0.ID AND localized_fr_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_de_lms_courses_Lessons AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  L_0.course_ID,
  coalesce(localized_de_1.title, L_0.title) AS title,
  L_0.duration
FROM (lms_courses_Lessons AS L_0 LEFT JOIN lms_courses_Lessons_texts AS localized_de_1 ON localized_de_1.ID = L_0.ID AND localized_de_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_fr_lms_courses_Lessons AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  L_0.course_ID,
  coalesce(localized_fr_1.title, L_0.title) AS title,
  L_0.duration
FROM (lms_courses_Lessons AS L_0 LEFT JOIN lms_courses_Lessons_texts AS localized_fr_1 ON localized_fr_1.ID = L_0.ID AND localized_fr_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_de_lms_courses_ClassroomLessons AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  L_0.course_ID,
  coalesce(localized_de_1.title, L_0.title) AS title,
  L_0.duration,
  L_0.location,
  L_0.room,
  L_0.capacity
FROM (lms_courses_ClassroomLessons AS L_0 LEFT JOIN lms_courses_ClassroomLessons_texts AS localized_de_1 ON localized_de_1.ID = L_0.ID AND localized_de_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_fr_lms_courses_ClassroomLessons AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  L_0.course_ID,
  coalesce(localized_fr_1.title, L_0.title) AS title,
  L_0.duration,
  L_0.location,
  L_0.room,
  L_0.capacity
FROM (lms_courses_ClassroomLessons AS L_0 LEFT JOIN lms_courses_ClassroomLessons_texts AS localized_fr_1 ON localized_fr_1.ID = L_0.ID AND localized_fr_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_de_lms_courses_VideoLessons AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  L_0.course_ID,
  coalesce(localized_de_1.title, L_0.title) AS title,
  L_0.duration,
  L_0.url
FROM (lms_courses_VideoLessons AS L_0 LEFT JOIN lms_courses_VideoLessons_texts AS localized_de_1 ON localized_de_1.ID = L_0.ID AND localized_de_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_fr_lms_courses_VideoLessons AS SELECT
  L_0.ID,
  L_0.createdAt,
  L_0.createdBy,
  L_0.modifiedAt,
  L_0.modifiedBy,
  L_0.course_ID,
  coalesce(localized_fr_1.title, L_0.title) AS title,
  L_0.duration,
  L_0.url
FROM (lms_courses_VideoLessons AS L_0 LEFT JOIN lms_courses_VideoLessons_texts AS localized_fr_1 ON localized_fr_1.ID = L_0.ID AND localized_fr_1.locale = session_context( '$user.locale' ));


CREATE VIEW localized_de_CoursesService_Courses AS SELECT
  Courses_0.ID,
  Courses_0.createdAt,
  Courses_0.createdBy,
  Courses_0.modifiedAt,
  Courses_0.modifiedBy,
  Courses_0.title,
  Courses_0.description,
  Courses_0.price,
  Courses_0.coinsPaid
FROM localized_de_lms_courses_Courses AS Courses_0;


CREATE VIEW localized_fr_CoursesService_Courses AS SELECT
  Courses_0.ID,
  Courses_0.createdAt,
  Courses_0.createdBy,
  Courses_0.modifiedAt,
  Courses_0.modifiedBy,
  Courses_0.title,
  Courses_0.description,
  Courses_0.price,
  Courses_0.coinsPaid
FROM localized_fr_lms_courses_Courses AS Courses_0;


CREATE VIEW localized_de_CoursesService_Lessons AS SELECT
  Lessons_0.ID,
  Lessons_0.createdAt,
  Lessons_0.createdBy,
  Lessons_0.modifiedAt,
  Lessons_0.modifiedBy,
  Lessons_0.course_ID,
  Lessons_0.title,
  Lessons_0.duration
FROM localized_de_lms_courses_Lessons AS Lessons_0;


CREATE VIEW localized_fr_CoursesService_Lessons AS SELECT
  Lessons_0.ID,
  Lessons_0.createdAt,
  Lessons_0.createdBy,
  Lessons_0.modifiedAt,
  Lessons_0.modifiedBy,
  Lessons_0.course_ID,
  Lessons_0.title,
  Lessons_0.duration
FROM localized_fr_lms_courses_Lessons AS Lessons_0;


CREATE VIEW localized_de_CoursesService_ClassroomLessons AS SELECT
  ClassroomLessons_0.ID,
  ClassroomLessons_0.createdAt,
  ClassroomLessons_0.createdBy,
  ClassroomLessons_0.modifiedAt,
  ClassroomLessons_0.modifiedBy,
  ClassroomLessons_0.course_ID,
  ClassroomLessons_0.title,
  ClassroomLessons_0.duration,
  ClassroomLessons_0.location,
  ClassroomLessons_0.room,
  ClassroomLessons_0.capacity
FROM localized_de_lms_courses_ClassroomLessons AS ClassroomLessons_0;


CREATE VIEW localized_fr_CoursesService_ClassroomLessons AS SELECT
  ClassroomLessons_0.ID,
  ClassroomLessons_0.createdAt,
  ClassroomLessons_0.createdBy,
  ClassroomLessons_0.modifiedAt,
  ClassroomLessons_0.modifiedBy,
  ClassroomLessons_0.course_ID,
  ClassroomLessons_0.title,
  ClassroomLessons_0.duration,
  ClassroomLessons_0.location,
  ClassroomLessons_0.room,
  ClassroomLessons_0.capacity
FROM localized_fr_lms_courses_ClassroomLessons AS ClassroomLessons_0;


CREATE VIEW localized_de_CoursesService_VideoLessons AS SELECT
  VideoLessons_0.ID,
  VideoLessons_0.createdAt,
  VideoLessons_0.createdBy,
  VideoLessons_0.modifiedAt,
  VideoLessons_0.modifiedBy,
  VideoLessons_0.course_ID,
  VideoLessons_0.title,
  VideoLessons_0.duration,
  VideoLessons_0.url
FROM localized_de_lms_courses_VideoLessons AS VideoLessons_0;


CREATE VIEW localized_fr_CoursesService_VideoLessons AS SELECT
  VideoLessons_0.ID,
  VideoLessons_0.createdAt,
  VideoLessons_0.createdBy,
  VideoLessons_0.modifiedAt,
  VideoLessons_0.modifiedBy,
  VideoLessons_0.course_ID,
  VideoLessons_0.title,
  VideoLessons_0.duration,
  VideoLessons_0.url
FROM localized_fr_lms_courses_VideoLessons AS VideoLessons_0;

