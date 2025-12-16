package com.auction.web.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.util.logging.Logger;

/**
 * Checks OAuth configuration on startup and logs warnings if credentials are missing
 */
@Configuration
public class OAuthConfigChecker {

    private static final Logger LOGGER = Logger.getLogger(OAuthConfigChecker.class.getName());

    @Value("${spring.security.oauth2.client.registration.google.client-id:}")
    private String googleClientId;

    @Value("${spring.security.oauth2.client.registration.google.client-secret:}")
    private String googleClientSecret;

    @Value("${spring.security.oauth2.client.registration.github.client-id:}")
    private String githubClientId;

    @Value("${spring.security.oauth2.client.registration.github.client-secret:}")
    private String githubClientSecret;

    @PostConstruct
    public void checkOAuthConfig() {
        boolean googleConfigured = googleClientId != null && !googleClientId.trim().isEmpty() 
            && !googleClientId.equals("your-google-client-id")
            && !googleClientId.equals("disabled");
        boolean githubConfigured = githubClientId != null && !githubClientId.trim().isEmpty()
            && !githubClientId.equals("your-github-client-id")
            && !githubClientId.equals("disabled");

        LOGGER.info("=== OAuth Configuration Status ===");
        
        if (googleConfigured) {
            LOGGER.info("✓ Google OAuth: Configured");
        } else {
            LOGGER.warning("⚠ Google OAuth: NOT CONFIGURED");
            LOGGER.warning("  To enable Google OAuth:");
            LOGGER.warning("  1. Go to https://console.cloud.google.com/");
            LOGGER.warning("  2. Create OAuth 2.0 credentials");
            LOGGER.warning("  3. Set redirect URI: http://localhost:8080/login/oauth2/code/google");
            LOGGER.warning("  4. Set GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET environment variables");
            LOGGER.warning("     OR update application.properties");
        }

        if (githubConfigured) {
            LOGGER.info("✓ GitHub OAuth: Configured");
        } else {
            LOGGER.warning("⚠ GitHub OAuth: NOT CONFIGURED");
            LOGGER.warning("  To enable GitHub OAuth:");
            LOGGER.warning("  1. Go to https://github.com/settings/developers");
            LOGGER.warning("  2. Create a new OAuth App");
            LOGGER.warning("  3. Set callback URL: http://localhost:8080/login/oauth2/code/github");
            LOGGER.warning("  4. Set GITHUB_CLIENT_ID and GITHUB_CLIENT_SECRET environment variables");
            LOGGER.warning("     OR update application.properties");
        }

        if (!googleConfigured && !githubConfigured) {
            LOGGER.warning("");
            LOGGER.warning("⚠ OAuth is not configured. Users will see 'OAuth client was not found' errors.");
            LOGGER.warning("  See OAUTH_SETUP_GUIDE.md for detailed setup instructions.");
        }
    }
}

