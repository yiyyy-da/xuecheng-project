package com.xuecheng.checkcode.service.impl;

import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.checkcode.model.CheckCodeParamsDto;
import com.xuecheng.checkcode.model.CheckCodeResultDto;
import com.xuecheng.checkcode.service.AbstractCheckCodeService;
import com.xuecheng.checkcode.service.CheckCodeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.regex.Pattern;

/**
 * @description 邮件验证码（本地模拟：验证码打印到控制台日志，不接真实邮件通道）
 * @date 2022/9/29 16:16
 */
@Slf4j
@Service("EmailCheckCodeService")
public class EmailCheckCodeServiceImpl extends AbstractCheckCodeService implements CheckCodeService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w-]+(\\.[\\w-]+)+$");

    @Resource(name = "NumberLetterCheckCodeGenerator")
    @Override
    public void setCheckCodeGenerator(CheckCodeGenerator checkCodeGenerator) {
        this.checkCodeGenerator = checkCodeGenerator;
    }

    @Resource(name = "UUIDKeyGenerator")
    @Override
    public void setKeyGenerator(KeyGenerator keyGenerator) {
        this.keyGenerator = keyGenerator;
    }

    @Resource(name = "RedisCheckCodeStore")
    @Override
    public void setCheckCodeStore(CheckCodeStore checkCodeStore) {
        this.checkCodeStore = checkCodeStore;
    }

    @Override
    public CheckCodeResultDto generate(CheckCodeParamsDto checkCodeParamsDto) {
        String email = checkCodeParamsDto.getParam1();
        if (StringUtils.isBlank(email) || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new XueChengPlusException("邮箱格式不正确");
        }
        GenerateResult generate = generate(checkCodeParamsDto, 6, "checkcode:", 600);
        //本地开发模拟发信：验证码打印到控制台，从日志中取码填入表单
        log.info("【邮件验证码-本地模拟】收件人: {}，验证码: {}，10分钟内有效", email, generate.getCode());
        CheckCodeResultDto checkCodeResultDto = new CheckCodeResultDto();
        checkCodeResultDto.setKey(generate.getKey());
        return checkCodeResultDto;
    }
}
