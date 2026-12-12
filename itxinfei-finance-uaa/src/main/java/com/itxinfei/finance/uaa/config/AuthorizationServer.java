package com.itxinfei.finance.uaa.config;

import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.itxinfei.finance.uaa.domain.UnifiedUserDetails;
import com.itxinfei.finance.uaa.oauth.PasswordGrantAuthenticationConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.InMemoryOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.JwtGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2AccessTokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2RefreshTokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;

/**
 * Spring Authorization Server 配置（替代 spring-security-oauth2 的 @EnableAuthorizationServer）。
 *
 * <p>客户端存储改为 JDBC（FR-129 AC1），密钥以 BCrypt 密文落库（AC2）；
 * 客户端清单统一定义在 {@link RegisteredClients}，初始数据由
 * {@link RegisteredClientSeedRunner} 启动时写入。
 */
@Configuration
public class AuthorizationServer {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /**
     * 密码模式授权类型（OAuth 2.1 已废弃，Spring Authorization Server 1.x 未内置，
     * 本项目通过自定义扩展点实现，见 com.itxinfei.finance.uaa.oauth 包）。
     */
    public static final AuthorizationGrantType PASSWORD_GRANT_TYPE =
            PasswordGrantAuthenticationConverter.PASSWORD_GRANT_TYPE;

    /**
     * 注册客户端仓库：JDBC 实现，存储于 {@code oauth2_registered_client}（SAS 1.5 标准表结构）。
     *
     * @param jdbcTemplate JDBC 模板（数据源由 Apollo 命名空间 micro_service.spring-boot-druid 提供）
     * @return 客户端仓库
     */
    @Bean
    public RegisteredClientRepository registeredClientRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcRegisteredClientRepository(jdbcTemplate);
    }

    @Bean
    public TokenSettings tokenSettings() {
        return RegisteredClients.tokenSettings();
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder()
                .issuer("http://localhost:53020")
                .build();
    }

    /**
     * 授权记录服务。
     *
     * <p>SAS 1.5.0 不再随 jar 提供 Spring Boot 自动配置（无 AutoConfiguration.imports/spring.factories），
     * 必须显式声明，否则 LogoutController 等依赖 {@code OAuth2AuthorizationService} 的组件无法启动。
     * 令牌撤销由 Redis 黑名单承担，这里仅需保存未过期授权会话，内存实现足够。
     */
    @Bean
    public OAuth2AuthorizationService authorizationService() {
        return new InMemoryOAuth2AuthorizationService();
    }

    /**
     * JWT 编码器：SAS 的 {@link JwtGenerator} 需要 Spring Security 的 {@link JwtEncoder}，
     * 这里用 nimbus 的 JWK 源适配。
     *
     * @param jwkSource 签名密钥源（JWTConfig#jwkSource）
     * @return JWT 编码器
     */
    @Bean
    public JwtEncoder jwtEncoder(JWKSource<SecurityContext> jwkSource) {
        return new NimbusJwtEncoder(jwkSource);
    }

    /**
     * 令牌生成器：access token 走 JWT（携带统一用户声明），其余授权凭据使用不透明令牌。
     *
     * @param jwtEncoder JWT 编码器（jwtEncoder bean）
     * @return 组合式令牌生成器
     */
    @Bean
    public OAuth2TokenGenerator<?> tokenGenerator(JwtEncoder jwtEncoder) {
        JwtGenerator jwtGenerator = new JwtGenerator(jwtEncoder);
        jwtGenerator.setJwtCustomizer(jwtTokenCustomizer());
        return new DelegatingOAuth2TokenGenerator(jwtGenerator,
                new OAuth2AccessTokenGenerator(), new OAuth2RefreshTokenGenerator());
    }

    /**
     * 将统一用户信息（手机号、租户、部门、权限等）写入 JWT，供资源服务器透传
     */
    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> jwtTokenCustomizer() {
        return (context) -> {
            if (org.springframework.security.oauth2.server.authorization.OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                Authentication principal = context.getPrincipal();
                if (principal != null && principal.getPrincipal() instanceof UnifiedUserDetails) {
                    UnifiedUserDetails user = (UnifiedUserDetails) principal.getPrincipal();
                    context.getClaims().claims(claims -> {
                        claims.put("mobile", user.getMobile());
                        claims.put("tenant_id", user.getTenantId());
                        claims.put("department_id", user.getDepartmentId());
                        claims.put("user_authorities", user.getUserAuthorities());
                        claims.put("payload", user.getPayload());
                    });
                }
            }
        };
    }
}
