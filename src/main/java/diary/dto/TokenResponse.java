package diary.dto;

public class TokenResponse {
    private String accessToken;
    private String refreshToken;
    private String email;
    private boolean temporaryPassword;

    public TokenResponse(String accessToken, String refreshToken, String email, boolean temporaryPassword) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.email = email;
        this.temporaryPassword = temporaryPassword;
    }
    
    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public String getEmail() { return email; }
    public boolean isTemporaryPassword() { return temporaryPassword; }
}