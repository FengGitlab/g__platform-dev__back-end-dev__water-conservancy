package lab.s2jh.support.web;

import com.google.common.collect.Maps;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.cons.GlobalConstant;
import lab.s2jh.core.exception.ServiceException;
import lab.s2jh.core.security.AuthContextHolder;
import lab.s2jh.core.security.AuthUserDetails;
import lab.s2jh.core.security.JcaptchaFormAuthenticationFilter;
import lab.s2jh.core.web.captcha.ImageCaptchaServlet;
import lab.s2jh.core.web.filter.WebAppContextInitFilter;
import lab.s2jh.core.web.util.ServletUtils;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.module.auth.entity.User;
import lab.s2jh.module.auth.service.UserService;
import lab.s2jh.module.sys.entity.NotifyMessage.NotifyMessagePlatformEnum;
import lab.s2jh.module.sys.service.NotifyMessageService;
import lab.s2jh.module.sys.service.SmsVerifyCodeService;
import lab.s2jh.module.sys.service.UserMessageService;
import lab.s2jh.module.sys.service.UserProfileDataService;
import lab.s2jh.support.service.DynamicConfigService;
import lab.s2jh.support.service.SmsService;
import lab.s2jh.support.service.SmsService.SmsMessageTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.filter.authc.FormAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Controller
public class IndexController {

    private static final String TEMP_PHOTO_FILE_PATH = "/temp/photo/";

    @Autowired
    private UserService userService;

    @Autowired
    private SmsVerifyCodeService smsVerifyCodeService;

    @Autowired
    private DynamicConfigService dynamicConfigService;

    @Autowired
    private NotifyMessageService notifyMessageService;

    @Autowired
    private UserMessageService userMessageService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private UserProfileDataService userProfileDataService;

    @RequestMapping(value = "/w/login", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult login(HttpServletRequest request) {
        AuthenticationException e = (AuthenticationException) request
                .getAttribute("identification");
        if (e == null) {
            Subject subject = SecurityUtils.getSubject();
            AuthUserDetails authUserDetails = (AuthUserDetails) subject.getPrincipal();
            return OperationResult.buildSuccessResult(authUserDetails);
        }
        return OperationResult.buildFailureResult("用户名或者密码错误");
    }

    @RequestMapping(value = "/w/logout", method = RequestMethod.GET)
    @ResponseBody
    public OperationResult logout() {
        return OperationResult.buildSuccessResult("注销成功");
    }

    @RequestMapping(value = "/w/image/upload", method = RequestMethod.GET)
    public String imageUploadShow() {
        return "w/imageUpload";
    }

    @RequestMapping(value = "/w/image/upload/temp", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult imageUploadTemp(
            @RequestParam("photo") CommonsMultipartFile photo,
            HttpServletRequest request) {
        if (photo != null && !photo.isEmpty()) {
            try {
                String rootDir = WebAppContextInitFilter.getInitedWebContextRealPath();
                String fileName = UUID.randomUUID() + "_" + photo.getOriginalFilename();
                File dir = new File(rootDir + TEMP_PHOTO_FILE_PATH);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                String photoFilePath = TEMP_PHOTO_FILE_PATH + fileName;
                File photoFile = new File(rootDir + photoFilePath);
                photo.transferTo(photoFile);

                BufferedImage bi = ImageIO.read(photoFile);
                int srcWidth = bi.getWidth(); // 源图宽度
                int srcHeight = bi.getHeight(); // 源图高度

                Map<String, Object> userdata = Maps.newHashMap();
                userdata.put("width", srcWidth);
                userdata.put("height", srcHeight);
                userdata.put("src", photoFilePath);
                return OperationResult.buildSuccessResult("图片上传成功", userdata);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return OperationResult.buildFailureResult("图片上传失败");
    }


    @RequestMapping(value = "/w/image/upload/kind-editor", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> imageUpload(
            HttpServletRequest request,
            @RequestParam("imgFile") CommonsMultipartFile fileUpload) {
        Map<String, Object> retMap = Maps.newHashMap();
        try {
            if (fileUpload != null && !fileUpload.isEmpty()) {
                String path = ServletUtils.writeUploadFile(fileUpload.getInputStream(),
                        fileUpload.getOriginalFilename(),
                        fileUpload.getSize());
                if (StringUtils.isNotBlank(path)) {
                    String imgViewUrlPrefix = ServletUtils.getReadFileUrlPrefix();
                    retMap.put("error", 0);
                    retMap.put("url", imgViewUrlPrefix + path);
                    retMap.put("path", path);
                    return retMap;
                }
            }
        } catch (IOException e) {
            throw new ServiceException("Upload file error", e);
        }
        retMap.put("error", 1);
        retMap.put("message", "图片处理失败");
        return retMap;
    }

    @RequestMapping(value = "/w/file/upload/single", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult singleFileUpload(
            HttpServletRequest request,
            @RequestParam("fileUpload") CommonsMultipartFile fileUpload) {
        try {
            if (fileUpload != null && !fileUpload.isEmpty()) {
                String path = ServletUtils.writeUploadFile(fileUpload.getInputStream(),
                        fileUpload.getOriginalFilename(),
                        fileUpload.getSize());

                if (StringUtils.isNotBlank(path)) {
                    return OperationResult.buildSuccessResult("文件提交成功", path);
                }
            }
        } catch (IOException e) {
            throw new ServiceException("Upload file error", e);
        }
        return OperationResult.buildFailureResult("文件处理失败");
    }

    @RequestMapping(value = "", method = RequestMethod.GET)
    public String defaultIndex() {
        return "w";
    }

    @RequestMapping(value = "/unauthorized", method = RequestMethod.GET)
    public String unauthorizedUrl(HttpServletRequest request, Model model) {
        model.addAttribute("readFileUrlPrefix", ServletUtils.getReadFileUrlPrefix());
        return "error/403";
    }

    @RequiresRoles(AuthUserDetails.ROLE_MGMT_USER)
    @RequestMapping(value = "/admin", method = RequestMethod.GET)
    public String adminIndex(HttpServletRequest request, Model model) {
        model.addAttribute("baiduMapAppkey", dynamicConfigService.getString("baidu_map_appkey"));
        model.addAttribute("buildVersion", dynamicConfigService.getString("build_version"));
        model.addAttribute("buildTimetamp", dynamicConfigService.getString("build_timestamp"));
        User user = AuthContextHolder.findAuthUser();
        model.addAttribute("layoutAttributes", userProfileDataService.findMapDataByUser(user));
        model.addAttribute("readFileUrlPrefix", ServletUtils.getReadFileUrlPrefix());
        model.addAttribute("globalProperties", dynamicConfigService.getAllPrperties());
        return "admin/index";
    }

    @RequiresRoles(AuthUserDetails.ROLE_MGMT_USER)
    @RequestMapping(value = "/admin/", method = RequestMethod.GET)
    public String adminIndexMore(HttpServletRequest request, Model model) {
        return adminIndex(request, model);
    }

    @RequestMapping(value = "/{source}/login", method = RequestMethod.GET)
    public String adminLogin(Model model, @PathVariable("source") String source) {
        model.addAttribute("buildVersion", dynamicConfigService.getString("build_version"));
        model.addAttribute("buildTimetamp", dynamicConfigService.getString("build_timestamp"));
        //自助注册管理账号功能开关
        model.addAttribute("mgmtSignupEnabled", !dynamicConfigService.getBoolean(GlobalConstant.cfg_mgmt_signup_disabled, true));
        return source + "/login";
    }

    /**
     * <h3>APP接口: 登录。</h3>
     *
     * <p>
     * 业务输入参数列表：
     * <ul>
     * <li><b>username</b> 账号</li>
     * <li><b>password</b> 密码</li>
     * <li><b>uuid</b> 设备或应用唯一标识</li>
     * </ul>
     * </p>
     *
     * <p>
     * 业务输出参数列表：
     * <ul>
     * <li><b>token</b> 本次登录的随机令牌Token，目前设定半年有效期。APP取到此token值后存储在本应用持久化，在后续访问或下次重开应用时把此token以HTTP Header形式附在Request信息中：ACCESS-TOKEN={token}</li>
     * </ul>
     * </p>
     *
     * @return {@link OperationResult} 通用标准结构
     */
    @RequestMapping(value = "/app/login", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult appLogin(HttpServletRequest request, Model model) {
        //获取认证异常的类名
        AuthenticationException ae = (AuthenticationException) request.getAttribute(FormAuthenticationFilter.DEFAULT_ERROR_KEY_ATTRIBUTE_NAME);
        if (ae == null) {
            Map<String, Object> datas = Maps.newHashMap();
            datas.put("token", AuthContextHolder.getAuthUserDetails().getAccessToken());
            return OperationResult.buildSuccessResult(datas);
        } else {
            OperationResult result = OperationResult.buildFailureResult(ae.getMessage());
            Boolean captchaRequired = (Boolean) request.getAttribute(JcaptchaFormAuthenticationFilter.KEY_AUTH_CAPTCHA_REQUIRED);
            Map<String, Object> datas = Maps.newHashMap();
            datas.put("captchaRequired", captchaRequired);
            datas.put("captchaImageUrl", WebAppContextInitFilter.getInitedWebContextFullUrl() + "/pub/jcaptcha.servlet");
            result.setData(datas);
            return result;
        }
    }

    /**
     * PC站点方式登录失败，转向登录界面。表单的/login POST请求首先会被Shiro拦截处理，在认证失败之后才会触发调用此方法
     *
     * @param source  登录来源,  @see SourceUsernamePasswordToken.AuthSourceEnum
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/{source}/login", method = RequestMethod.POST)
    public String loginFailure(@PathVariable("source") String source, HttpServletRequest request, Model model) {
        model.addAttribute("buildVersion", dynamicConfigService.getString("build_version"));
        model.addAttribute("buildTimetamp", dynamicConfigService.getString("build_timestamp"));
        //自助注册管理账号功能开关
        model.addAttribute("mgmtSignupEnabled", !dynamicConfigService.getBoolean(GlobalConstant.cfg_mgmt_signup_disabled, true));

        //获取认证异常的类名
        AuthenticationException ae = (AuthenticationException) request.getAttribute(FormAuthenticationFilter.DEFAULT_ERROR_KEY_ATTRIBUTE_NAME);
        if (ae != null) {
            model.addAttribute("error", ae.getMessage());
            return source + "/login";
        } else {
            return "redirect:/" + source;
        }
    }

    /**
     * <h3>APP接口: 发送短信验证码。</h3>
     * <p>从接口会向所有手机号发送短信验证码，但是可能在极端情况通过全局系统参数关闭向开放手机发送短信功能。</p>
     * <p>此接口主要适用于开放式的注册验证码发送功能，如果调用端功能能明确是向已注册用户发送短信，如找回密码功能，则请用/user-sms-code接口</p>
     *
     *
     * <p>
     * 业务输入参数列表：
     * <ul>
     * <li><b>mobile</b> 手机号</li>
     * </ul>
     * </p>
     *
     * @return {@link OperationResult} 通用标准结构
     */
    @RequestMapping(value = "/send-sms-code/{mobile}", method = RequestMethod.GET)
    @ResponseBody
    public OperationResult sendSmsCode(@PathVariable("mobile") String mobile, HttpServletRequest request) {

        String captcha = request.getParameter("code");
        if (StringUtils.isNotBlank(captcha)) {
            boolean result = ImageCaptchaServlet.validateResponse(request, captcha);
            if (!result) {
                return OperationResult.buildFailureResult("图片验证码不正确");
            }
        }

        String code = smsVerifyCodeService.generateSmsCode(request, mobile, false);
        String msg = "您的操作验证码为：" + code + "。请勿向任何人提供您收到的短信验证码。如非本人操作，请忽略本信息。";
        String errorMessage = smsService.sendSMS(msg, mobile, SmsMessageTypeEnum.VerifyCode);
        if (StringUtils.isBlank(errorMessage)) {
            return OperationResult.buildSuccessResult();
        } else {
            return OperationResult.buildFailureResult(errorMessage);
        }
    }

    /**
     * <h3>APP接口: 只会向平台已验证过的手机号发送短信验证码。</h3>
     * <p>此接口主要适用于向已通过短信验证成功注册用户发送短信，如找回密码功能，其他开放注册功能请用/send-sms-code接口</p>
     * <p>
     * 业务输入参数列表：
     * <ul>
     * <li><b>mobile</b> 手机号</li>
     * </ul>
     * </p>
     *
     * @return {@link OperationResult} 通用标准结构
     */
    @RequestMapping(value = "/user-sms-code/{mobile}", method = RequestMethod.GET)
    @ResponseBody
    public OperationResult userSmsCode(@PathVariable("mobile") String mobile, HttpServletRequest request) {
        String code = smsVerifyCodeService.generateSmsCode(request, mobile, true);
        String msg = "您的操作验证码为：" + code + "。请勿向任何人提供您收到的短信验证码。如非本人操作，请忽略本信息。";
        String errorMessage = smsService.sendSMS(msg, mobile, SmsMessageTypeEnum.VerifyCode);
        if (StringUtils.isBlank(errorMessage)) {
            return OperationResult.buildSuccessResult();
        } else {
            return OperationResult.buildFailureResult(errorMessage);
        }
    }

    @MetaData("用户未读公告数目")
    @RequestMapping(value = "/notify-message/count", method = RequestMethod.GET)
    @ResponseBody
    public OperationResult notifyMessageCount(HttpServletRequest request) {
        User user = AuthContextHolder.findAuthUser();
        String platform = request.getParameter("platform");
        if (StringUtils.isBlank(platform)) {
            platform = NotifyMessagePlatformEnum.web_admin.name();
        }

        return OperationResult.buildSuccessResult(notifyMessageService.findCountToRead(user, platform));
    }

    @MetaData("用户未读消息数目")
    @RequestMapping(value = "/user-message/count", method = RequestMethod.GET)
    @ResponseBody
    public OperationResult userMessageCount() {
        User user = AuthContextHolder.findAuthUser();
        if (user != null) {
            return OperationResult.buildSuccessResult(userMessageService.findCountToRead(user));
        } else {
            return OperationResult.buildSuccessResult(0);
        }
    }

}
