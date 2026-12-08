package com.xuecheng.content.api;

import com.xuecheng.content.model.dto.CourseTeacherDto;
import com.xuecheng.content.model.po.CourseTeacher;
import com.xuecheng.content.service.CourseTeacherService;
import com.xuecheng.content.util.SecurityUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(value = "师资管理接口" ,tags = "师资管理接口")
@RestController
public class CourseTeacherController {

    @Autowired
    CourseTeacherService courseTeacherService;

    @ApiOperation("查询师资列表")
    @GetMapping("/courseTeacher/list/{courseId}")
    public List<CourseTeacherDto> list(@PathVariable("courseId") Long courseId){
        return courseTeacherService.selectCourseTeacherDtoList(courseId);
    }

    @ApiOperation("添加/修改师资")
    @PostMapping("/courseTeacher")
    public CourseTeacher addorupdate(@RequestBody CourseTeacherDto courseTeacherDto){
        SecurityUtil.XcUser user = SecurityUtil.getUser();
        Long companyId = Long.valueOf(user.getCompanyId());
        return courseTeacherService.addCourseTeacher(courseTeacherDto,companyId);
    }

    @ApiOperation("删除师资")
    @DeleteMapping("/courseTeacher/course/{courseId}/{teacherId}")
    public void delete(@PathVariable("courseId") Long couseId,@PathVariable("teacherId") Long teacherId){
        SecurityUtil.XcUser user = SecurityUtil.getUser();
        Long companyId = Long.valueOf(user.getCompanyId());
        courseTeacherService.deleteCourseTeacher(couseId,teacherId,companyId);
    }



}
