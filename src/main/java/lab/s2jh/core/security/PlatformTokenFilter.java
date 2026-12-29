package lab.s2jh.core.security;

import lab.s2jh.core.util.JsonUtils;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.module.auth.entity.User;
import lab.s2jh.module.auth.entity.User.AuthTypeEnum;
import lab.s2jh.module.auth.service.UserService;
import lab.s2jh.orbita.interceptor.CrossDomainInterceptor;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.IncorrectCredentialsException;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.filter.authc.AuthenticatingFilter;
import org.apache.shiro.web.filter.authc.FormAuthenticationFilter;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class PlatformTokenFilter extends AuthenticatingFilter {
    public static final String KEY_ACCESS_TOKEN = "ACCESS-TOKEN";
    public static final String SHIRO_ERR_CODE = "errcode";
    private UserService userService;

    @Override
    protected AuthenticationToken createToken(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        String accessToken = httpServletRequest.getHeader(KEY_ACCESS_TOKEN);
        String type = httpServletRequest.getHeader("ACCESS-TYPE");

        if (StringUtils.isBlank(accessToken)) {
            accessToken = httpServletRequest.getParameter(KEY_ACCESS_TOKEN);
        }
        if (StringUtils.isBlank(type)) {
            type = httpServletRequest.getParameter("ACCESS-TYPE");
        }

        if (StringUtils.isNotBlank(type)) {
            return new BearerAuthenticationToken(AuthTypeEnum.SYS, accessToken);
        }

        return new BearerAuthenticationToken(AuthTypeEnum.SYS, accessToken);
    }

    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        HttpServletResponse httpServletResponse = (HttpServletResponse) response;

        String accessToken = httpServletRequest.getHeader(KEY_ACCESS_TOKEN);
        if (StringUtils.isBlank(accessToken)) {
            accessToken = httpServletRequest.getParameter(KEY_ACCESS_TOKEN);
        }
        if (StringUtils.isNotBlank(accessToken)) {
            return executeLogin(request, response);
        }
        request.setAttribute(FormAuthenticationFilter.DEFAULT_ERROR_KEY_ATTRIBUTE_NAME,
                new AuthenticationException("用户登陆已过期，请重新登陆"));
        request.setAttribute(PlatformTokenFilter.SHIRO_ERR_CODE, "用户登陆已过期");

        httpServletResponse.setHeader("Access-Control-Allow-Origin", httpServletRequest.getHeader("Origin"));
        httpServletResponse.setHeader("Access-Control-Allow-Headers", CrossDomainInterceptor.ALL_HEADERS);
        httpServletResponse.setHeader("Access-Control-Allow-Credentials", "true");
        httpServletResponse.setCharacterEncoding("UTF-8");
        httpServletResponse.setContentType("text/html;charset=utf-8");
        httpServletResponse.getWriter().print(JsonUtils.writeValueAsString(OperationResult.buildUnauthResult()));

        return false;
    }

    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    protected boolean executeLogin(ServletRequest request, ServletResponse response) throws Exception {
        BearerAuthenticationToken token = (BearerAuthenticationToken) createToken(request, response);
        try {
            Subject subject = getSubject(request, response);
            subject.login(token);
            return onLoginSuccess(token, subject, request, response);
        } catch (AuthenticationException e) {
            return onLoginFailure(token, e, request, response);
        }

    }

    @Override
    protected boolean onLoginFailure(AuthenticationToken token, AuthenticationException e, ServletRequest request,
                                     ServletResponse response) {
        setFailureAttribute(request, new IncorrectCredentialsException("用户登陆已过期，请重新登陆"));
        request.setAttribute(PlatformTokenFilter.SHIRO_ERR_CODE, "用户登陆已过期");
        return true;
    }

    @Override
    protected boolean onLoginSuccess(AuthenticationToken token, Subject subject, ServletRequest request,
                                     ServletResponse response) throws Exception {
        BearerAuthenticationToken bearToken = (BearerAuthenticationToken) token;
        User authAccount = userService.findBySysAccessToken(bearToken.getAccessToken());
        AuthUserDetails authUserDetails = AuthContextHolder.getAuthUserDetails();
        authUserDetails.setAccessToken(authAccount.getAccessToken());
        return super.onLoginSuccess(token, subject, request, response);
    }

    protected void setFailureAttribute(ServletRequest request, AuthenticationException ae) {
        // 写入认证异常对象用于错误显示
        request.setAttribute(FormAuthenticationFilter.DEFAULT_ERROR_KEY_ATTRIBUTE_NAME, ae);
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }
}
