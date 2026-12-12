package com.itxinfei.finance.account.service;


import com.itxinfei.finance.account.common.AccountErrorCode;
import com.itxinfei.finance.account.entity.Account;
import com.itxinfei.finance.account.mapper.AccountMapper;
import com.itxinfei.finance.api.account.model.AccountDTO;
import com.itxinfei.finance.api.account.model.AccountLoginDTO;
import com.itxinfei.finance.api.account.model.AccountRegisterDTO;
import com.itxinfei.finance.common.domain.BusinessException;
import com.itxinfei.finance.common.domain.RestResponse;
import com.itxinfei.finance.common.util.PasswordUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {

    @Autowired
    private SmsService smsService;

    @Value("${sms.enable}")
    private Boolean smsEnable;

    @Override
    public RestResponse getSMSCode(String mobile) {
        return smsService.getSMSCode(mobile);
    }

    @Override
    public Integer checkMobile(String mobile, String key, String code) {
        smsService.verifySmsCode(key,code);
        QueryWrapper<Account> wrapper=new QueryWrapper<>();
        //wrapper.eq("mobile",mobile);
        wrapper.lambda().eq(Account::getMobile,mobile);
        long count=count(wrapper);
        return count>0?1:0;
    }

    @Override
    @GlobalTransactional
    public AccountDTO register(AccountRegisterDTO accountRegisterDTO) {
        Account account=new Account();
        account.setUsername(accountRegisterDTO.getUsername());
        account.setMobile(accountRegisterDTO.getMobile());
        account.setPassword(PasswordUtil.generate(accountRegisterDTO.getPassword()));
        if(smsEnable){
            account.setPassword(PasswordUtil.generate(accountRegisterDTO.getMobile()));
        }
        account.setDomain("c");
        if(accountRegisterDTO.getMobile().equals("110")){  //测试用
            throw new RuntimeException("我是故意的");
        }
        save(account);
        return convertAccountEntityToDTO(account);
    }

    /**
     * 确认注册（预留）。资金操作走 Seata AT 模式后，正常提交由全局事务统一完成，本方法无调用场景。
     */
    public void confirmRegister(AccountRegisterDTO registerDTO) {
        log.info("execute confirmRegister");
    }

    /**
     * 注销注册（人工修复/非事务场景手动回滚用）。开启 AT 模式后异常回滚由 undo_log 自动完成，不再依赖此方法。
     */
    public void cancelRegister(AccountRegisterDTO registerDTO) {
        log.info("execute cancelRegister");
        //删除账号
        remove(Wrappers.<Account>lambdaQuery().eq(Account::getUsername,
                registerDTO.getUsername()));
    }

    @Override
    public AccountDTO login(AccountLoginDTO accountLoginDTO) {
        //1.根据用户名和密码进行一次查询
        //2.先根据用户名进行查询，然后再比对密码
        Account account=null;
        if(accountLoginDTO.getDomain().equalsIgnoreCase("c")){
            //如果是c端用户，用户名就是手机号
            account=getAccountByMobile(accountLoginDTO.getMobile());
        }else{
            //如果是b端用户，用户名就是账号
            account=getAccountByUsername(accountLoginDTO.getUsername());
        }
        if(account==null){
            throw  new BusinessException(AccountErrorCode.E_130104);
        }

        AccountDTO accountDTO=convertAccountEntityToDTO(account);
        if(smsEnable){ //如果为true,表示采用短信验证码登录，无需比较密码
            return accountDTO;
        }

        if(PasswordUtil.verify(accountLoginDTO.getPassword(),account.getPassword())){
            return accountDTO;
        }

        throw  new BusinessException(AccountErrorCode.E_130105);
    }

    @Override
    public Long getAccountIdByMobile(String mobile) {
        if (mobile == null || mobile.trim().isEmpty()) {
            return null;
        }
        Account account = getAccountByMobile(mobile);
        return account == null ? null : account.getId();
    }

    private Account getAccountByMobile(String mobile){
        return getOne(new QueryWrapper<Account>().lambda().eq(Account::getMobile,mobile));
    }

    private Account getAccountByUsername(String username){
        return getOne(new QueryWrapper<Account>().lambda().eq(Account::getUsername,username));
    }

    /**
     * entity转为dto
        * @param entity
        * @return
     */
    private AccountDTO convertAccountEntityToDTO(Account entity) {
        if (entity == null) {
            return null;
        }
        AccountDTO dto = new AccountDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}
