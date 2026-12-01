package com.petdiary.controller;

import com.petdiary.exception.BizException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * 统一处理业务异常，避免把堆栈直接抛给用户
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ModelAndView handleBiz(BizException e) {
        ModelAndView mv = new ModelAndView("error/message");
        mv.addObject("message", e.getMessage());
        return mv;
    }
}
