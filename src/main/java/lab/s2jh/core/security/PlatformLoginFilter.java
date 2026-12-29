package lab.s2jh.core.security;

import lab.s2jh.core.security.SourceUsernamePasswordToken.AuthSourceEnum;
import lab.s2jh.core.util.DateUtils;
import lab.s2jh.core.util.UidUtils;
import lab.s2jh.module.auth.entity.User;
import lab.s2jh.module.auth.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.UnknownAccountException;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.filter.authc.FormAuthenticationFilter;
import org.joda.time.DateTime;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;

public class PlatformLoginFilter extends FormAuthenticationFilter {

    /**
     * 记录用户输入的用户名信息，用于登录界面回显
     */
    public static final String KEY_AUTH_USERNAME_VALUE = "auth_username_value";

    private UserService userService;

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    private boolean isMobileAppAccess(ServletRequest request) {
        // 获取设备ID标识
        String uuid = request.getParameter("uuid");
        return StringUtils.isNotBlank(uuid);
    }

    protected AuthenticationToken createToken(String username, String password, ServletRequest request,
                                              ServletResponse response) {
        boolean rememberMe = isRememberMe(request);
        String host = getHost(request);
        SourceUsernamePasswordToken token = new SourceUsernamePasswordToken(username, password, rememberMe, host);
        String source = request.getParameter("source");
        // 获取设备ID标识
        String uuid = request.getParameter("uuid");
        token.setUuid(uuid);
        if (StringUtils.isNotBlank(source)) {
            token.setSource(Enum.valueOf(AuthSourceEnum.class, source));
        } else {
            if (isMobileAppAccess(request)) {
                token.setSource(AuthSourceEnum.P);
            }
        }
        return token;
    }


    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        return executeLogin(request, response);
    }

    @Override
    protected boolean executeLogin(ServletRequest request, ServletResponse response) throws Exception {
        SourceUsernamePasswordToken token = (SourceUsernamePasswordToken) createToken(request, response);
        try {
            String username = getUsername(request);
            // 写入登录账号名称用于回显
            request.setAttribute(KEY_AUTH_USERNAME_VALUE, username);
            User authAccount = userService.findByAuthTypeAndAuthUid(User.AuthTypeEnum.SYS, username);

            if (authAccount != null) {
                Subject subject = getSubject(request, response);
                subject.login(token);
                return onLoginSuccess(token, subject, request, response);
            } else {
                return onLoginFailure(token, new UnknownAccountException("登录账号或密码不正确"), request, response);
            }
        } catch (AuthenticationException e) {
            return onLoginFailure(token, e, request, response);
        }
    }

    @Override
    protected boolean onLoginFailure(AuthenticationToken token, AuthenticationException e, ServletRequest request,
                                     ServletResponse response) {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        httpServletRequest.setAttribute("identification", e);
        return super.onLoginFailure(token, e, request, response);
    }

    @Override
    protected boolean onLoginSuccess(AuthenticationToken token, Subject subject, ServletRequest request,
                                     ServletResponse response) throws Exception {

        SourceUsernamePasswordToken sourceUsernamePasswordToken = (SourceUsernamePasswordToken) token;
        User authAccount = userService.findByAuthTypeAndAuthUid(User.AuthTypeEnum.SYS,
                sourceUsernamePasswordToken.getUsername());

        Date now = DateUtils.currentDate();

        // 更新Access Token，并设置半年后过期
        if (StringUtils.isBlank(authAccount.getAccessToken()) || authAccount.getAccessTokenExpireTime().before(now)) {
            authAccount.setAccessToken(UidUtils.UID());
            authAccount.setAccessTokenExpireTime(new DateTime(DateUtils.currentDate()).plusMonths(6).toDate());
            userService.save(authAccount);
        }

        AuthUserDetails authUserDetails = AuthContextHolder.getAuthUserDetails();
        authUserDetails.setAccessToken(authAccount.getAccessToken());
        return true;
    }

    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) {
        // TODO Auto-generated method stub
        return false;
    }

}
