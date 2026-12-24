package tn.iit.stages.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresIn,
        UserInfoDTO user
) {
    public AuthResponse(String token, long expiresIn, UserInfoDTO user) {
        this(token, "Bearer", expiresIn, user);
    }
}
