package hongik.blockchain.dachain.common;

import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.spec.ECGenParameterSpec;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 개발 환경 점검용 테스트. 프로젝트 로직이 아니라
 * 필요한 알고리즘이 이 JDK와 라이브러리 조합에서 사용 가능한지만 확인한다.
 */
class EnvironmentCheckTest {

    @Test
    @DisplayName("JDK에서 SHA-256을 사용할 수 있다")
    void sha256IsAvailable() throws Exception {

        assertNotNull(MessageDigest.getInstance("SHA-256"));
    }

    @Test
    @DisplayName("Bouncy Castle로 secp256k1 키 쌍을 생성할 수 있다")
    void secp256k1IsAvailableViaBouncyCastle() throws Exception {

        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC", new BouncyCastleProvider());
        generator.initialize(new ECGenParameterSpec("secp256k1"));

        assertNotNull(generator.generateKeyPair());
    }

    @Test
    @DisplayName("JDK에 내장된 ML-DSA로 키 쌍을 생성할 수 있다")
    void mlDsaIsBuiltIntoJdk() throws Exception {

        assertNotNull(KeyPairGenerator.getInstance("ML-DSA-44").generateKeyPair());
    }
}
