package com.xuecheng.content.feignclient;

import com.xuecheng.content.model.po.CourseIndex;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "search",fallbackFactory = SearchServiceClientFallbackFactory.class)
public interface SearchServiceClient {


    @PostMapping("/search/index/course")
    public Boolean add(@RequestBody CourseIndex courseIndex);

    @DeleteMapping("/search/index/course/{courseId}")
    public Boolean del(@PathVariable("courseId") Long courseId);


}
