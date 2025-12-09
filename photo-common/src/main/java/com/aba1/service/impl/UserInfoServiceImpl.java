package com.aba1.service.impl;

import com.aba1.component.EsSearchComponent;
import com.aba1.component.RedisComponent;
import com.aba1.entity.config.AppConfig;
import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.enums.PageSize;
import com.aba1.entity.enums.SexTypeEnum;
import com.aba1.entity.po.UserInfo;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.query.UserInfoQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.vo.RegisterLoginByCodeVO;
import com.aba1.exception.BusinessException;
import com.aba1.mappers.UserInfoMapper;
import com.aba1.service.UserInfoService;
import com.aba1.utils.CopyTools;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * 用户表 业务接口实现
 */
@Service("userInfoService")
public class UserInfoServiceImpl implements UserInfoService {

    @Resource
    private AppConfig appConfig;

    @Resource
    private UserInfoMapper<UserInfo, UserInfoQuery> userInfoMapper;

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private EsSearchComponent esSearchComponent;
    public List<UserInfo> findListByParam(UserInfoQuery param) {
        return this.userInfoMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(UserInfoQuery param) {
        return this.userInfoMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<UserInfo> findListByPage(UserInfoQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<UserInfo> list = this.findListByParam(param);
        PaginationResultVO<UserInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(UserInfo bean) {
        return this.userInfoMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<UserInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.userInfoMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<UserInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.userInfoMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(UserInfo bean, UserInfoQuery param) {
        StringTools.checkParam(param);
        return this.userInfoMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(UserInfoQuery param) {
        StringTools.checkParam(param);
        return this.userInfoMapper.deleteByParam(param);
    }

    /**
     * 根据UserId获取对象
     */
    @Override
    public UserInfo getUserInfoByUserId(Integer userId) {
        return this.userInfoMapper.selectByUserId(userId);
    }

    /**
     * 根据UserId修改
     */
    @Override
    public Integer updateUserInfoByUserId(UserInfo bean, Integer userId) {
        return this.userInfoMapper.updateByUserId(bean, userId);
    }

    /**
     * 根据UserId删除
     */
    @Override
    public Integer deleteUserInfoByUserId(Integer userId) {
        return this.userInfoMapper.deleteByUserId(userId);
    }

    /**
     * 根据Phone获取对象
     */
    @Override
    public UserInfo getUserInfoByPhone(String phone) {
        return this.userInfoMapper.selectByPhone(phone);
    }

    /**
     * 根据Phone修改
     */
    @Override
    public Integer updateUserInfoByPhone(UserInfo bean, String phone) {
        return this.userInfoMapper.updateByPhone(bean, phone);
    }

    /**
     * 根据Phone删除
     */
    @Override
    public Integer deleteUserInfoByPhone(String phone) {
        return this.userInfoMapper.deleteByPhone(phone);
    }

    @Override
    public TokenUserInfoDto login(String phone, String password, String ip) {
        UserInfo userInfo = this.getUserInfoByPhone(phone);
        if (userInfo == null || !userInfo.getPassword().equals(password)) {
            throw new BusinessException("账号或密码错误");
        }
        UserInfo updateUserInfo = new UserInfo();
        updateUserInfo.setUserId(userInfo.getUserId());
        updateUserInfo.setLastLoginIp(ip);
        updateUserInfo.setLastLoginTime(new Date());
        this.userInfoMapper.updateByUserId(updateUserInfo, userInfo.getUserId());
        TokenUserInfoDto tokenUserInfoDto = CopyTools.copy(userInfo, TokenUserInfoDto.class);
        tokenUserInfoDto.setIpAddress(ip);
        redisComponent.saveTokenInfo(tokenUserInfoDto);
        return tokenUserInfoDto;
    }

    @Override
    public void logout() {

    }

    @Override
    public void register(String phone) {
        UserInfo userInfo = new UserInfo();
        userInfo.setNickName("用户" + phone.substring(7));
        userInfo.setAvatar(appConfig.getDefaultAvatar());
        userInfo.setPhone(phone);
        userInfo.setSex(SexTypeEnum.UNKNOWN.getCode());
        userInfo.setPersonIntroduction("TA还没有设置个性签名");
        this.userInfoMapper.insert(userInfo);

        UserInfo registeredUser = this.getUserInfoByPhone(phone);
        if (registeredUser != null) {
            esSearchComponent.syncUserToEs(registeredUser);
        }
    }

    @Override
    public void verifyCode(String phone, String checkCode) {
        //校验短信验证码
        String code = redisComponent.getMessageCode(phone);
        if (!checkCode.equals(code)) {
            throw new BusinessException("短信验证码错误");
        }
        //清除短信验证码
        redisComponent.cleanMessageCode(phone);
    }

    @Override
    public RegisterLoginByCodeVO registerLoginByCode(String phone, String ip) {
        //如果是第一次登录，注册账号
        boolean firstLoginFlag = false;
        UserInfo userInfo = this.getUserInfoByPhone(phone);
        if (userInfo == null) {
            this.register(phone);
            firstLoginFlag = true;
        }
        //登录账号
        UserInfo updateUserInfo = new UserInfo();
        //重新获取注册用户信息
        userInfo = this.getUserInfoByPhone(phone);
        updateUserInfo.setUserId(userInfo.getUserId());
        //获取密码，当密码为空时，也应当把flag置为true
        if (StringUtils.isEmpty(userInfo.getPassword())) {
            firstLoginFlag = true;
        }
        updateUserInfo.setLastLoginIp(ip);
        updateUserInfo.setLastLoginTime(new Date());
        this.userInfoMapper.updateByUserId(updateUserInfo, userInfo.getUserId());
        TokenUserInfoDto tokenUserInfoDto = CopyTools.copy(userInfo, TokenUserInfoDto.class);
        tokenUserInfoDto.setIpAddress(ip);
        RegisterLoginByCodeVO registerLoginByCodeVO = new RegisterLoginByCodeVO();
        registerLoginByCodeVO.setTokenUserInfoDto(tokenUserInfoDto);
        registerLoginByCodeVO.setFirstLoginFlag(firstLoginFlag);
        redisComponent.saveTokenInfo(tokenUserInfoDto);
        return registerLoginByCodeVO;
    }
}