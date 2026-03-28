package com.xuecheng.content.service;

import com.xuecheng.content.model.dto.BindTeachplanMediaDto;
import com.xuecheng.content.model.dto.SaveTeachplanDto;
import com.xuecheng.content.model.dto.TeachplanDto;
import com.xuecheng.content.model.po.TeachplanMedia;

import java.util.List;

public interface TeachplanService {

    /**
     * @description 课程计划查询
     * @param courseId 课程id
     * @return java.util.List<com.xuecheng.content.model.dto.TeachplanDto>
     * @author Mr.M
     * @date 2022/10/5 9:05
     */
    public List<TeachplanDto> findTeachplanTree(long courseId);

    /**
     * @description 新增或修改课程计划
     * @param teachplanDto 课程计划信息
     * @return void
     * @author Mr.M
     * @date 2022/10/5 9:05
     */
    public void saveTeachplan(SaveTeachplanDto teachplanDto);

    /**
     * @description 删除课程计划
     * @param id 课程计划id
     * @return void
     * @author Mr.M
     * @date 2022/10/5 9:05
     */
    void deleteTeachplanById(Long id);

    /**
     * @description 上移课程计划
     * @param id 课程计划id
     * @return void
     * @author Mr.M
     * @date 2022/10/5 9:05
     */
    void moveupTeachplan(Long id);

    /**
     * @description 下移课程计划
     * @param id 课程计划id
     * @return void
     * @author Mr.M
     * @date 2022/10/5 9:05
     */
    void movedownTeachplan(Long id);

    /**
     * @description 课程计划和媒资信息绑定
     * @param bindTeachplanMediaDto 绑定信息
     * @return com.xuecheng.content.model.po.TeachplanMedia
     * @author Mr.M
     * @date 2022/10/5 9:05
     */
    TeachplanMedia associationMedia(BindTeachplanMediaDto bindTeachplanMediaDto);

    /**
     * @description 解绑课程计划媒资
     * @param teachplanId 课程计划id
     * @param mediaId 媒资文件id
     * @return void
     * @author Mr.M
     * @date 2022/10/5 9:05
     */
    void deleteTeachplanMedia(Long teachplanId, String mediaId);
}
