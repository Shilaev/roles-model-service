package com.smk.rolesmodelservice.service.jwt;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.smk.rolesmodelservice.dto.JwtDto.JwtDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.ZonedDateTime;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class JwtMarshaller {

    private final JWEEncrypter jweEncrypter;
    private final JWEDecrypter jweDecrypter;

    private final JWSAlgorithm jwsAlgorithm;
    private final JWEAlgorithm jweAlgorithm;
    private final EncryptionMethod encryptionMethod;
    private final RSAKey rsaKey;

    public String serialize(JwtDto jwtDto) {
        try {
            // Набор клеймов
            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .subject(jwtDto.userId())
                    .claim("username", jwtDto.username())
                    .claim("privileges", jwtDto.privileges())
                    .claim("serviceName", jwtDto.serviceName())
                    .issueTime(Date.from(jwtDto.createdAt().toInstant()))
                    .expirationTime(Date.from(jwtDto.expiresAt().toInstant()))
                    .build();

            // Создаем подписанный JWT
            SignedJWT signedJWT = new SignedJWT(new JWSHeader(jwsAlgorithm), claimsSet);
            signedJWT.sign(new RSASSASigner(rsaKey));

            // Шифруем JWT
            JWEHeader jweHeader = new JWEHeader(jweAlgorithm, encryptionMethod);
            JWEObject jweObject = new JWEObject(jweHeader, new Payload(signedJWT));
            jweObject.encrypt(jweEncrypter);

            return jweObject.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException("Error while serializing JWT", e);
        }
    }

    public JwtDto deserialize(String rowJwt) {
        try {
            // Расшифровываем JWT
            JWEObject jweObject = JWEObject.parse(rowJwt);
            jweObject.decrypt(jweDecrypter);

            // Получаем пописанный JWT
            SignedJWT signedJWT = jweObject.getPayload().toSignedJWT();

            // Проверка подписи
            if (!signedJWT.verify(new RSASSAVerifier(rsaKey)))
                throw new RuntimeException("Invalid JWT signature");

            // Извлечение клеймов
            JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();

            // Создаем и возвращаем JwtDto
            return new JwtDto(
                    claimsSet.getSubject(), // userId
                    claimsSet.getStringClaim("username"),
                    claimsSet.getStringListClaim("privileges"),
                    claimsSet.getStringClaim("serviceName"),
                    claimsSet.getIssueTime().toInstant().atZone(ZonedDateTime.now().getZone()),
                    claimsSet.getExpirationTime().toInstant().atZone(ZonedDateTime.now().getZone())
            );
        } catch (ParseException | JOSEException e) {
            throw new RuntimeException("Error while deserializing JWT", e);
        }
    }

}
