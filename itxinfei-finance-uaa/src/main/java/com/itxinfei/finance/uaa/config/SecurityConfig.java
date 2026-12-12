package com.itxinfei.finance.uaa.config;

import com.itxinfei.finance.uaa.domain.IntegrationUserDetailsAuthenticationHandler;
import com.itxinfei.finance.uaa.domain.IntegrationUserDetailsAuthenticationProvider;
import com.itxinfei.finance.uaa.domain.IntegrationWebAuthenticationDetailsSource;
import com.itxinfei.finance.uaa.oauth.PasswordGrantAuthenticationConverter;
import com.itxinfei.finance.uaa.oauth.PasswordGrantAuthenticationProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

/**
 * Spring Security 过滤链配置（替代 WebSecurityConfigurerAdapter），
 * 集成 Spring Authorization Server 端点与自定义登录认证。
 *
 * 注意：Spring Authorization Server 7.x 已把授权服务器 Configurer 并入 spring-security-config，
 * 包名由 org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers
 * 变为 org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization。
 * 本项目通过 spring-security-bom 统一约束 SAS 7.1.3 与 Security 7.1.3 同版，禁止降级 SAS 到 1.x。
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public IntegrationUserDetailsAuthenticationProvider integrationUserDetailsAuthenticationProvider() {
        return new IntegrationUserDetailsAuthenticationProvider(new IntegrationUserDetailsAuthenticationHandler());
    }

    /**
     * 密码模式授权提供者。
     *
     * <p>Spring Authorization Server 1.x 已移除内置的 password 授权类型（OAuth 2.1 废弃该模式），
     * 而管理后台与移动端仍使用该模式换令牌，故在此注册自定义实现以保持前后端可用。
     *
     * @param tokenGenerator                       令牌生成器（Spring Boot 自动装配）
     * @param authorizationService                 授权记录服务（Spring Boot 自动装配）
     * @param integrationUserDetailsAuthenticationProvider 统一用户认证提供者
     * @return 密码模式授权提供者
     */
    @Bean
    public PasswordGrantAuthenticationProvider passwordGrantAuthenticationProvider(
            OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator,
            OAuth2AuthorizationService authorizationService,
            AuthorizationServerSettings authorizationServerSettings,
            IntegrationUserDetailsAuthenticationProvider integrationUserDetailsAuthenticationProvider) {
        return new PasswordGrantAuthenticationProvider(
                integrationUserDetailsAuthenticationProvider, tokenGenerator, authorizationService, authorizationServerSettings);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   IntegrationWebAuthenticationDetailsSource detailsSource,
                                                   PasswordGrantAuthenticationProvider passwordGrantAuthenticationProvider) throws Exception {
        // 注册自定义认证提供者（供表单登录与密码模式使用）
        http.authenticationProvider(integrationUserDetailsAuthenticationProvider());

        // 应用 Spring Authorization Server 端点（/oauth2/authorize、/oauth2/token、/oauth2/jwks 等）
        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = new OAuth2AuthorizationServerConfigurer();
        http.apply(authorizationServerConfigurer);

        // 注册密码模式自定义授权：请求转换器 + 认证提供者
        // 注意：http.apply() 仅执行 init()，configure() 延迟至 http.build() 时执行，故此处注册仍生效
        authorizationServerConfigurer.tokenEndpoint(tokenEndpoint -> tokenEndpoint
                .accessTokenRequestConverter(new PasswordGrantAuthenticationConverter())
                .authenticationProvider(passwordGrantAuthenticationProvider));

        http.exceptionHandling(exceptions -> exceptions
                .defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/login"),
                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));

        // 授权服务器协议端点前缀（SAS 默认全部挂在 /oauth2 下）：匿名可达 + 关闭 CSRF。
        // 客户端身份由 OAuth2ClientAuthenticationFilter 校验，不依赖表单登录。
        // /error 必须放行：后端异常转发到错误页时若被登录入口拦截会返回 302，掩盖真实错误。
        String[] endpointPrefixes = {"/oauth2/**", "/userinfo", "/connect/register", "/error"};

        http.csrf(csrf -> csrf.ignoringRequestMatchers(endpointPrefixes));

        http.authorizeHttpRequests(authorize -> authorize
                // 授权服务器协议端点必须匿名可达，客户端身份由 OAuth2ClientAuthenticationFilter 校验，
                // 不能走 formLogin 的 302 登录页
                .requestMatchers(endpointPrefixes).permitAll()
                .requestMatchers("/login", "/login.do", "/public/**", "/logout", "/webjars/**", "/v2/**",
                        "/swagger**", "/static/**", "/resources/**", "/druid/**", "/hi",
                        "/confirm_access", "/oauth_error").permitAll()
                .anyRequest().authenticated());

        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login.do")
                .failureUrl("/login?authentication_error=1")
                .defaultSuccessUrl("/oauth2/authorize")
                .usernameParameter("username")
                .passwordParameter("password")
                .authenticationDetailsSource(detailsSource));

        http.logout(logout -> logout
                .logoutUrl("/logout.do")
                .deleteCookies("JSESSIONID")
                .logoutSuccessUrl("/"));

        return http.build();
    }
}