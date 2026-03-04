package com.xuecheng.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.content.mapper.TeachplanMapper;
import com.xuecheng.content.mapper.TeachplanMediaMapper;
import com.xuecheng.content.model.dto.BindTeachplanMediaDto;
import com.xuecheng.content.model.dto.SaveTeachplanDto;
import com.xuecheng.content.model.dto.TeachplanDto;
import com.xuecheng.content.model.po.Teachplan;
import com.xuecheng.content.model.po.TeachplanMedia;
import com.xuecheng.content.service.TeachplanService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class TeachplanServiceImpl implements TeachplanService {

    @Autowired
    TeachplanMapper teachplanMapper;

    @Autowired
    TeachplanMediaMapper teachplanMediaMapper;

    @Override
    public List<TeachplanDto> findTeachplanTree(long courseId) {
        return teachplanMapper.selectTreeNodes(courseId);
    }

    @Override
    public void saveTeachplan(SaveTeachplanDto teachplanDto) {

        // 获取课程计划id
        Long id = teachplanDto.getId();
        if(id ==null){
            //新增
            int count = getTeachplanCount(teachplanDto.getCourseId(), teachplanDto.getParentid());
            Teachplan teachplanNew = new Teachplan();
            teachplanNew.setOrderby(count+1); // 添加排序号
            BeanUtils.copyProperties(teachplanDto,teachplanNew);

            teachplanMapper.insert(teachplanNew);

        }else {
            //修改
            Teachplan teachplan = teachplanMapper.selectById(id);
            BeanUtils.copyProperties(teachplanDto,teachplan);

            teachplanMapper.updateById(teachplan);

        }



    }

    @Transactional
    @Override
    public void deleteTeachplanById(Long id) {

        Teachplan teachplan = teachplanMapper.selectById(id);
        //查询当前课程所有父节点的子节点
        Integer count = teachplanMapper.selectCount(new LambdaQueryWrapper<Teachplan>().eq(Teachplan::getParentid, id));
        if(count >0){
            throw new XueChengPlusException("120409","课程计划信息还有子级信息，无法操作");
        }else{
            //删除课程计划
            teachplanMapper.deleteById(id);
            //删除课程计划媒资
            teachplanMapper.delete(new LambdaQueryWrapper<Teachplan>().eq(Teachplan::getCourseId, id));
        }

    }

    @Override
    public void moveupTeachplan(Long id) {
        Teachplan teachplan = teachplanMapper.selectById(id);
        //查询具有相同父节点的课程计划，并按照排序号排序
        List<Teachplan> teachplanList = teachplanMapper.selectList(
                new LambdaQueryWrapper<Teachplan>()
                        .eq(Teachplan::getCourseId, teachplan.getCourseId())
                        .eq(Teachplan::getParentid, teachplan.getParentid())
                        .orderByAsc(Teachplan::getOrderby));
        //找到当前课程计划在列表中的位置
        int index = teachplanList.indexOf(teachplan);
        if (index > 0) {
            //交换排序号
            Teachplan teachplan1 = teachplanList.get(index - 1);
            int orderby = teachplan1.getOrderby();
            teachplan1.setOrderby(teachplan.getOrderby());
            teachplan.setOrderby(orderby);
            teachplanMapper.updateById(teachplan);
            teachplanMapper.updateById(teachplan1);
        }else{
            XueChengPlusException.cast("没有可交换的计划");
        }

    }

    @Override
    public void movedownTeachplan(Long id) {
        Teachplan teachplan = teachplanMapper.selectById(id);
        //查询具有相同父节点的课程计划，并按照排序号排序
        List<Teachplan> teachplanList = teachplanMapper.selectList(
                new LambdaQueryWrapper<Teachplan>()
                        .eq(Teachplan::getCourseId, teachplan.getCourseId())
                        .eq(Teachplan::getParentid, teachplan.getParentid())
                        .orderByAsc(Teachplan::getOrderby));
        //找到当前课程计划在列表中的位置
        int index = teachplanList.indexOf(teachplan);
        if (index < teachplanList.size()-1) {
            //交换排序号
            Teachplan teachplan1 = teachplanList.get(index + 1);
            int orderby = teachplan1.getOrderby();
            teachplan1.setOrderby(teachplan.getOrderby());
            teachplan.setOrderby(orderby);
            teachplanMapper.updateById(teachplan);
            teachplanMapper.updateById(teachplan1);
        }else{
            XueChengPlusException.cast("没有可交换的课程计划");
        }

    }

    /**
     * 课程计划和媒资信息绑定
     * @param bindTeachplanMediaDto
     */
    @Override
    public TeachplanMedia  associationMedia(BindTeachplanMediaDto bindTeachplanMediaDto) {

        //教学计划id
        Long teachplanId = bindTeachplanMediaDto.getTeachplanId();
        Teachplan teachplan = teachplanMapper.selectById(teachplanId);
        if(teachplan == null){
            XueChengPlusException.cast("教学计划不存在");
        }
        Integer grade = teachplan.getGrade();
        if(grade!=2){
            XueChengPlusException.cast("只允许第二级教学计划绑定媒资文件");
        }
        Long courseId = teachplan.getCourseId();

        //先删除原来该教学计划绑定的媒资
        teachplanMediaMapper.delete(new LambdaQueryWrapper<TeachplanMedia>().eq(TeachplanMedia::getTeachplanId,teachplanId));

        //再添加教学计划与媒资的绑定关系
        TeachplanMedia teachplanMedia = new TeachplanMedia();
        teachplanMedia.setCourseId(courseId);
        teachplanMedia.setTeachplanId(teachplanId);
        teachplanMedia.setMediaFilename(bindTeachplanMediaDto.getFileName());
        teachplanMedia.setMediaId(bindTeachplanMediaDto.getMediaId());
        teachplanMedia.setCreateDate(LocalDateTime.now());
        teachplanMediaMapper.insert(teachplanMedia);

        return teachplanMedia;

    }

    @Override
    public void deleteTeachplanMedia(Long teachplanId, String mediaId) {

        Teachplan teachplan = teachplanMapper.selectById(mediaId);
        if(teachplan == null){
            XueChengPlusException.cast("课程计划不存在");
        }

        teachplanMediaMapper.delete(new LambdaQueryWrapper<TeachplanMedia>().eq(TeachplanMedia::getMediaId,mediaId));


    }

    public int getTeachplanCount(long courseId,long parentId){
      LambdaQueryWrapper<Teachplan> queryWrapper = new LambdaQueryWrapper<>();
      queryWrapper.eq(Teachplan::getCourseId,courseId);
      queryWrapper.eq(Teachplan::getParentid,parentId);
      Integer count = teachplanMapper.selectCount(queryWrapper);
      return count;

  }


}
