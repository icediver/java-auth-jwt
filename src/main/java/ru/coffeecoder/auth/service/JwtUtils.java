package ru.coffeecoder.auth.service;

import io.jsonwebtoken.Claims;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.coffeecoder.auth.domain.JwtAuthentication;
import ru.coffeecoder.auth.entity.UserRole;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JwtUtils {


    public static JwtAuthentication generate(Claims claims) {
       final JwtAuthentication jwtInfoToken = new JwtAuthentication();
       jwtInfoToken.setRoles(getRoles(claims));
       jwtInfoToken.setFirstName(claims.get("firstName", String.class));
       jwtInfoToken.setUsername(claims.getSubject());
       return jwtInfoToken;
   }

   private static Set<UserRole> getRoles(Claims claims) {
       final List<String> roles = claims.get("roles", List.class);
       return roles.stream()
               .map(UserRole :: valueOf)
               .collect(Collectors.toSet());
   }
}
