package com.xuecheng.content.api;

import com.xuecheng.content.model.dto.CourseTeacherDto;
import com.xuecheng.content.model.po.CourseTeacher;
import com.xuecheng.content.service.CourseTeacherService;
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
        Long companyId = 1232141425L;
        return courseTeacherService.addCourseTeacher(courseTeacherDto,companyId);
    }

    @ApiOperation("删除师资")
    @DeleteMapping("/courseTeacher/course/{courseId}/{teacherId}")
    public void delete(@PathVariable("courseId") Long couseId,@PathVariable("teacherId") Long teacherId){
        Long companyId = 1232141425L;
        courseTeacherService.deleteCourseTeacher(couseId,teacherId,companyId);
    }



}
