package com.smk.rolesmodelservice.configuration;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jose.crypto.RSAEncrypter;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.text.ParseException;

@Configuration
public class NimbusJoseConfig {

    @Bean public JWSAlgorithm jwsAlgorithm() {
        return JWSAlgorithm.RS256;
    }

    @Bean public JWEAlgorithm jweAlgorithm() {
        return JWEAlgorithm.RSA_OAEP_256;
    }

    @Bean public EncryptionMethod encryptionMethod() {
        return EncryptionMethod.A256CBC_HS512;
    }

    @Bean public JWEEncrypter jweEncrypter(@Qualifier("rsaKey") RSAKey rsaKey) throws JOSEException {
        return new RSAEncrypter(rsaKey);
    }

    @Bean public JWEDecrypter jweDecrypter(@Qualifier("rsaKey") RSAKey rsaKey) throws JOSEException {
        return new RSADecrypter(rsaKey);
    }

    @Bean public RSAKey rsaKey() throws JOSEException {
        try {
            ClassPathResource resource = new ClassPathResource("rsa-JWK.json");
            String keyJson = new String(resource.getInputStream().readAllBytes());
            return RSAKey.parse(keyJson);
        } catch (IOException e) {
            throw new JOSEException("Failed to read RSA JWK from resource", e);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }
}
