package com.smk.rolesmodelservice.service;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.exception_handling.exception.SecurityException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtMarshallerService {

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
                    .subject(jwtDto.userId().toString())
                    .claim("username", jwtDto.username())
                    .claim("privileges", jwtDto.privileges())
                    .claim("namespaceNames", jwtDto.namespaceNames())
                    .issueTime(Date.from(jwtDto.createdAt().toInstant().truncatedTo(ChronoUnit.SECONDS)))
                    .expirationTime(Date.from(jwtDto.expiresAt().toInstant().truncatedTo(ChronoUnit.SECONDS)))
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
            throw new SecurityException("Ошибка сериализации JWT");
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
                throw new SecurityException("Неверная структура JWT");

            // Извлечение клеймов
            JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();

            // Создаем и возвращаем JwtDto
            return new JwtDto(
                    UUID.fromString(claimsSet.getSubject()), // userId
                    claimsSet.getStringClaim("username"),
                    claimsSet.getStringListClaim("privileges").stream().map(UUID::fromString).toList(),
                    claimsSet.getStringListClaim("namespaceNames"),
                    claimsSet.getIssueTime().toInstant().atZone(ZonedDateTime.now().getZone()).truncatedTo(ChronoUnit.SECONDS),
                    claimsSet.getExpirationTime().toInstant().atZone(ZonedDateTime.now().getZone()).truncatedTo(ChronoUnit.SECONDS)
            );
        } catch (ParseException | JOSEException e) {
            throw new SecurityException("Ошибка десериализации JWT");
        }
    }

}
