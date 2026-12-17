package com.quanlyquy.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

/** Hiển thị trang lỗi thân thiện thay cho trang lỗi mặc định. */
@ControllerAdvice
public class GlobalExceptionHandler_24133033 {

    @ExceptionHandler(NotFoundException_24133033.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView notFound(NotFoundException_24133033 ex) {
        return errorPage("Không tìm thấy", ex.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public ModelAndView tooLarge(HttpServletRequest request) {
        return errorPage("Ảnh quá lớn", "Ảnh minh chứng tối đa 5 MB. Vui lòng quay lại và chọn ảnh nhỏ hơn.");
    }

    private ModelAndView errorPage(String title, String message) {
        ModelAndView mav = new ModelAndView("error-page");
        mav.addObject("errorTitle", title);
        mav.addObject("errorMessage", message);
        return mav;
    }
}
