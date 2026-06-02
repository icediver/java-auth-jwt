package ru.coffeecoder.auth.domain.utils;

import io.jsonwebtoken.Claims;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.coffeecoder.auth.domain.JwtAuthentication;
import ru.coffeecoder.user.repository.entity.UserRole;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JwtUtils {


    public static JwtAuthentication generate(Claims claims) {
       final JwtAuthentication jwtInfoToken = new JwtAuthentication();
       String roleName = claims.get("role", String.class);
       if (roleName != null) {
           jwtInfoToken.setRole(UserRole.valueOf(roleName));
       }
       jwtInfoToken.setFirstName(claims.get("firstName", String.class));
       jwtInfoToken.setUsername(claims.getSubject());
       return jwtInfoToken;
   }


}
