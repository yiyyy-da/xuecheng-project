package com.xuecheng.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.content.mapper.CourseBaseMapper;
import com.xuecheng.content.mapper.CourseTeacherMapper;
import com.xuecheng.content.model.dto.CourseTeacherDto;
import com.xuecheng.content.model.po.CourseBase;
import com.xuecheng.content.model.po.CourseTeacher;
import com.xuecheng.content.service.CourseTeacherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class CourseTeacherimpl implements CourseTeacherService {
    @Autowired
    private CourseTeacherMapper courseTeacherMapper;
    @Autowired
    private CourseBaseMapper courseBaseMapper;


    @Override
    public List<CourseTeacherDto> selectCourseTeacherDtoList(Long courseId) {

        // 根据课程id查询课程-教师关系表
        List<CourseTeacher> courseTeachers = courseTeacherMapper.selectList(
                new LambdaQueryWrapper<CourseTeacher>()
                        .eq(CourseTeacher::getCourseId, courseId)
        );

        // 将PO对象转换为DTO对象
        List<CourseTeacherDto> courseTeacherDtos = new ArrayList<>();
        for (CourseTeacher courseTeacher : courseTeachers) {
            CourseTeacherDto dto = new CourseTeacherDto();
            BeanUtils.copyProperties(courseTeacher, dto);
            courseTeacherDtos.add(dto);
        }

        return courseTeacherDtos;
    }

    @Override
    public CourseTeacher addCourseTeacher(CourseTeacherDto courseTeacherDto,Long companyId) {
        if(courseTeacherDto ==null){
            XueChengPlusException.cast("添加的课程信息为空");
        }

        //查询到课程id
        CourseBase courseBase = courseBaseMapper.selectById(courseTeacherDto.getCourseId());
        if(courseBase == null){
            XueChengPlusException.cast("课程不存在");
        }
        //校验是否本课程机构
        if(!courseBase.getCompanyId().equals(companyId)){
            XueChengPlusException.cast("只允许向本机构添加老师");
        }


        CourseTeacher courseTeacher = courseTeacherMapper.selectById(courseTeacherDto.getId());
            if(courseTeacher == null){
                //将DTO对象转换为PO对象，并添加入数据库
                courseTeacher = new CourseTeacher();
                BeanUtils.copyProperties(courseTeacherDto, courseTeacher);
                //新增操作
                courseTeacher.setCreateDate(LocalDateTime.now());
                courseTeacherMapper.insert(courseTeacher);
            }
            else {
                //将DTO对象转换为PO对象，并添加入数据库
                BeanUtils.copyProperties(courseTeacherDto, courseTeacher);
                courseTeacher.setCreateDate(LocalDateTime.now());
                //修改操作
                courseTeacherMapper.updateById(courseTeacher);
            }
            return courseTeacherMapper.selectById(courseTeacher.getId());
    }

    @Override
    public void deleteCourseTeacher(Long couseId, Long teacherId, Long companyId) {
        //判空
        if(couseId == null || teacherId == null){
            XueChengPlusException.cast("课程id或教师id为空");
        }
        //查看是否是本机构的课程
        CourseBase courseBase = courseBaseMapper.selectById(couseId);
        if(courseBase == null){
            XueChengPlusException.cast("课程不存在");
        }
        if(!courseBase.getCompanyId().equals(companyId)){
            XueChengPlusException.cast("不能删除其他机构的老师");
        }
        courseTeacherMapper.deleteById(teacherId);

    }


}
