package com.xuecheng.content.service.impl;

import com.xuecheng.content.mapper.CourseCategoryMapper;
import com.xuecheng.content.model.dto.CourseCategoryTreeDto;
import com.xuecheng.content.service.CourseCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CourseCategoryServiceimpl implements CourseCategoryService {

    @Autowired
    CourseCategoryMapper courseCategoryMapper;

    @Override
    public List<CourseCategoryTreeDto> queryTreeNodes(String id) {


        List<CourseCategoryTreeDto> categoryTreeDtoList = courseCategoryMapper.selectTreeNodes(id);

        //过滤出根节点，并将list 转为map，key为id，value为CourseCategoryTreeDto
        Map<String, CourseCategoryTreeDto> maplist = categoryTreeDtoList.stream().filter(item -> !id.equals(item.getId())).collect(Collectors.toMap(Key -> Key.getId(), Value -> Value, (Key1, key2) -> key2));

        List<CourseCategoryTreeDto> CourseCategoryList = new ArrayList<>();

        categoryTreeDtoList.stream().filter(item ->!id.equals(item.getId())).forEach(
                item -> {
                    if(item.getParentid().equals(id)){
                        CourseCategoryList.add(item);
                    }
                    //找到当前节点的父节点
                    CourseCategoryTreeDto courseCategoryTreeDto = maplist.get(item.getParentid());
                    if(courseCategoryTreeDto!=null){

                        if(courseCategoryTreeDto.getChildrenTreeNodes() ==null){
                            courseCategoryTreeDto.setChildrenTreeNodes(new ArrayList<CourseCategoryTreeDto>());
                        }
                        //下边开始往ChildrenTreeNodes属性中放子节点
                        courseCategoryTreeDto.getChildrenTreeNodes().add(item);
                    }

                }
        );



        return CourseCategoryList;
    }
}
