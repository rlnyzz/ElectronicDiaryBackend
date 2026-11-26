package diary.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {
    private String secretBase64;
    private String issuer = "electronic-diary";
    private long accessMinutes = 15;
    private long refreshDays = 14;

    public String getSecretBase64() { return secretBase64; }
    public void setSecretBase64(String secretBase64) { this.secretBase64 = secretBase64; }
    public String getIssuer() { return issuer; }
    public void setIssuer(String issuer) { this.issuer = issuer; }
    public long getAccessMinutes() { return accessMinutes; }
    public void setAccessMinutes(long accessMinutes) { this.accessMinutes = accessMinutes; }
    public long getRefreshDays() { return refreshDays; }
    public void setRefreshDays(long refreshDays) { this.refreshDays = refreshDays; }
}