package com.studpeerbackend.rest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.io.UnsupportedEncodingException;


@Slf4j
@Order(101)
@Component
public class LoggingHttpRequestFilter extends OncePerRequestFilter {

    private static final int MAX_PAYLOAD_SIZE = 5120;
    private static final String UNKNOWN = "[unknown]";

    private final AntPathMatcher matcher = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !logger.isDebugEnabled();
    }

    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        request = new ContentCachingRequestWrapper(request);
        response = new ContentCachingResponseWrapper(response);
        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.put("duration", String.valueOf(System.currentTimeMillis() - startTime));
            log(request, response);
            updateResponse(response);
        }
    }

    private void log(HttpServletRequest request, HttpServletResponse response) {
        String uri = request.getRequestURI();

        String msg = "Http invocation: " +
                "\nstatus = " + response.getStatus() +
                "\ncontent type = " + request.getContentType() + "; " +
                "\nmethod = " + request.getMethod() +
                "\nuri = " + uri +
                "\nquery string = " + request.getQueryString() +
                "\nrequest body = " + getRequestPayload(request) +
                "\nresponse body = " + getResponsePayload(response);

        logger.debug(msg);
    }

    private String getRequestPayload(HttpServletRequest request) {
        var wrapper = WebUtils.getNativeRequest(request, ContentCachingRequestWrapper.class);
        if (wrapper != null) {
            return getTextPayload(wrapper.getContentAsByteArray(), wrapper.getCharacterEncoding());
        }
        return UNKNOWN;

    }

    private String getResponsePayload(HttpServletResponse response) {
        var wrapper = WebUtils.getNativeResponse(response, ContentCachingResponseWrapper.class);
        if (wrapper != null) {
            return getTextPayload(wrapper.getContentAsByteArray(), wrapper.getCharacterEncoding());
        }
        return UNKNOWN;
    }

    private String getTextPayload(byte[] buf, String textEncoding) {
        if (buf.length > 0) {
            int length = Math.min(buf.length, MAX_PAYLOAD_SIZE);
            try {
                return new String(buf, 0, length, textEncoding);
            } catch (UnsupportedEncodingException ex) {
                logger.warn("Error occurred while encoding payload", ex);
            }
        }
        return UNKNOWN;
    }

    private void updateResponse(HttpServletResponse response) {
        try {
            var responseWrapper = WebUtils.getNativeResponse(response, ContentCachingResponseWrapper.class);
            responseWrapper.copyBodyToResponse();
        } catch (Exception ex) {
            logger.warn("Error occurred while updating response", ex);
        }
    }
}
