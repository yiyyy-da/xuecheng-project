package com.xuecheng.content.service;

import com.xuecheng.content.model.dto.CourseTeacherDto;
import com.xuecheng.content.model.po.CourseTeacher;

import java.util.List;

public interface CourseTeacherService {

    List<CourseTeacherDto> selectCourseTeacherDtoList(Long courseId);

    CourseTeacher addCourseTeacher(CourseTeacherDto courseTeacherDto,Long companyId);


    void deleteCourseTeacher(Long couseId, Long teacherId, Long companyId);
}
