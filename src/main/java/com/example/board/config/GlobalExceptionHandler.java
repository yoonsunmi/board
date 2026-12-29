package com.example.board.config;

import com.example.board.dto.request.BoardPageRequest;
import com.example.board.enums.ErrorCode;
import com.example.board.exception.BoardException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BoardException.class)
    public ModelAndView handleBoardException(BoardException e) {
        ErrorCode errorCode = e.getErrorCode();

        ModelAndView mav = new ModelAndView("error");

        HttpStatus status = switch (errorCode) {
            case PAGE_NOT_FOUND, BOARD_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
        };

        mav.setStatus(status);
        mav.addObject("status", status.value());
        mav.addObject("message", errorCode.getMessage());

        return mav;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ModelAndView handleTypeMismatchException() {
        return handleBoardException(new BoardException(ErrorCode.INVALID_REQUEST));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidationException(MethodArgumentNotValidException e) {
        if (e.getBindingResult().getTarget() instanceof BoardPageRequest) {
            return handleBoardException(new BoardException(ErrorCode.INVALID_REQUEST));
        }

        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.badRequest().body(errors);
    }

}
